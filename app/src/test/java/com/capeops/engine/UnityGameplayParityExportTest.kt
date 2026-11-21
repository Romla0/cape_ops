package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.data.VoidLeague
import com.capeops.engine.model.*
import kotlinx.serialization.json.*
import org.junit.Test
import java.io.File

/** Opt-in golden scenarios execute production reducers, never duplicate their formulas. */
class UnityGameplayParityExportTest {
 private val json=Json { encodeDefaults=true }
 private fun adapt(value: JsonElement): JsonElement = when(value) {
  is JsonArray -> JsonArray(value.map(::adapt))
  is JsonObject -> buildJsonObject {
   value.forEach { (original,v) ->
    val key=mapOf("agencyLevels" to "agency","defeatedDistrictBosses" to "defeated","revealedBosses" to "revealed","bossChallengeDays" to "challengeDays")[original]?:original
    when(original) {
     "agencyLevels","pairs" -> put(key,buildJsonArray { v.jsonObject.forEach { (k,n) -> add(buildJsonObject {put("key",k);put("value",n)}) } })
     "defeatedDistrictBosses","revealedBosses" -> put(key,JsonArray(CityZone.entries.map { JsonPrimitive(JsonPrimitive(it.name) in v.jsonArray) }))
     "bossIntel","bossRepTargets","bossCooldowns","bossChallengeDays" -> put(key,JsonArray(CityZone.entries.map {v.jsonObject[it.name]?:JsonPrimitive(0)}))
     "choiceIndex" -> put(key,if(v==JsonNull)JsonPrimitive(-1)else v)
     "flightDuration","duration","at" -> put(key,if(v==JsonNull)JsonPrimitive(0)else v)
     else -> put(key,adapt(v))
    }
   }
   if("maxSlots" in value) { put("hasChain",value["chain"]!=JsonNull);put("hasBoss",value["boss"]!=JsonNull) }
   if("config" in value)put("hasDilemma",value["dilemma"]!=JsonNull)
   if("pendingDice" in value)put("hasDice",value["pendingDice"]!=JsonNull)
   if("dice" in value)put("hasDice",value["dice"]!=JsonNull)
  }
  else -> value
 }
 @Test fun exportGameplayScenarios() {
  val output=System.getenv("CAPE_OPS_GAMEPLAY_OUTPUT")?:return
  val rows=mutableListOf<JsonElement>()
  fun emit(name:String,action:String,s:ShiftState,c:CampaignState=CampaignEngine.initial(),ids:List<String> = emptyList(),index:Int=0,dt:Double=1.0) {
   val m=s.missions.firstOrNull()
   val result=when(action) {
    "dispatch" -> ShiftSimulator.dispatch(s,m!!.config.id,ids)
    "tick" -> ShiftSimulator.tick(s,dt)
    "resolve" -> ShiftSimulator.resolveDice(s)
    "prepare" -> ShiftSimulator.prepareDice(s,m!!)
    "choose" -> ShiftSimulator.choice(s,index)
    "power" -> SignatureEngine.activate(s,m!!.config.id,ids.single())
    "rest" -> ShiftSimulator.rest(s,ids.single())
    "continue" -> ShiftSimulator.autoContinueStages(s)
    "end" -> com.capeops.engine.ShiftSimulator.endEarly(s)
    else -> s
   }
   val campaign=when(action) {"settleBoss" -> DistrictBossEngine.settle(c,s);"settle" -> CampaignEngine.evening(c,s);else -> c}
   rows+=buildJsonObject {
    put("name",name);put("action",action);put("initial",adapt(json.encodeToJsonElement(s)));put("expected",adapt(json.encodeToJsonElement(result)))
    put("campaign",adapt(json.encodeToJsonElement(c)));put("expectedCampaign",adapt(json.encodeToJsonElement(campaign)))
    put("ids",json.encodeToJsonElement(ids));put("index",index);put("dt",dt)
   }
  }
  val heroes=SeedDatabase.heroes
  val base=SeedDatabase.missions.first().copy(id="parity_call",cityZone=CityZone.GREENWICH,conditions=emptySet(),maxSlots=5)
  fun shift(config:MissionConfig=base,crew:List<Hero> = heroes.take(3),state:MissionState=MissionState.WAITING,random:Long=1)=ShiftState(
   heroes=crew,missions=listOf(Mission(config,0.0,state,remaining=if(state==MissionState.WAITING)config.wait else 1.0,squad=if(state==MissionState.WAITING)emptyList()else crew.map{it.id},dilemmaChecked=true,rageChecked=true)),
   duration=90.0,intakeEndsAt=70.0,pacingVersion=1,rulesVersion=3,random=random,day=4,opening=ShiftOpening(0,0,70.0))
  emit("dispatch_travel_fatigue","dispatch",shift(),ids=heroes.take(3).map{it.id})
  emit("dispatch_conflict","dispatch",shift(crew=heroes.filter{it.temperament in setOf(Temperament.SKEPTIC,Temperament.BERSERKER)}.take(3)),ids=heroes.filter{it.temperament in setOf(Temperament.SKEPTIC,Temperament.BERSERKER)}.take(3).map{it.id})
  emit("dispatch_refusal","dispatch",shift(crew=listOf(heroes.first().copy(fatigue=100))),ids=listOf(heroes.first().id))
  for(condition in listOf(MissionCondition.WATER,MissionCondition.BLACKOUT,MissionCondition.SAND,MissionCondition.HEAVY_LIFTING)) {
   val h=heroes.first{HeroMissionRules.blocked(it,base.copy(conditions=setOf(condition)))!=null}
   emit("dispatch_blocked_$condition","dispatch",shift(base.copy(conditions=setOf(condition)),listOf(h)),ids=listOf(h.id))
  }
  val dispatched=ShiftSimulator.dispatch(shift(),base.id,heroes.take(3).map{it.id})
  emit("travel_arrival","tick",dispatched.copy(missions=dispatched.missions.map{it.copy(remaining=.5)}))
  emit("rest_start","rest",shift(crew=listOf(heroes.first().copy(fatigue=65,statuses=setOf(HeroStatus.FATIGUED)))),ids=listOf(heroes.first().id))
  emit("rest_complete","tick",shift(crew=listOf(heroes.first().copy(fatigue=65,statuses=setOf(HeroStatus.FATIGUED),deployment=DeploymentState.RESTING,timer=.5))))
  for(face in listOf(1,5,9,15,20)) {
   val s=shift(state=MissionState.EXECUTING).copy(pendingDice=DiceCheck(base.id,listOf(face),face,0,10))
   emit("resolve_face_$face","resolve",s)
  }
  emit("prepare_rng_forecast","prepare",shift(state=MissionState.EXECUTING))
  val chain=base.copy(chain=ChainConfig(Stats.of(5,5,5,5,5),critical=StatAxis.INTELLECT,title="Second phase"))
  val staged=shift(chain,state=MissionState.EXECUTING).copy(pendingDice=DiceCheck(base.id,listOf(15),15,0,10))
  emit("phase_success","resolve",staged)
  emit("phase_partial","resolve",staged.copy(pendingDice=staged.pendingDice!!.copy(face=9,faces=listOf(9))))
  emit("phase_auto_continue","continue",ShiftSimulator.resolveDice(staged))
  val dilemma=SeedDatabase.dilemmas.first()
  val choiceState=shift(state=MissionState.EXECUTING).let{s->s.copy(pendingDilemma=base.id,missions=s.missions.map{it.copy(dilemma=dilemma)})}
  emit("dilemma_choose","choose",choiceState)
  for(face in listOf(1,15))emit("dilemma_resolve_$face","resolve",choiceState.copy(pendingDice=DiceCheck(base.id,listOf(face),face,0,10,choiceIndex=0)))
  for(h in heroes) {
   val state=if(h.signature!!.kind==SignatureKind.TELEPORT)MissionState.EN_ROUTE else MissionState.EXECUTING
   var s=shift(crew=listOf(h.copy(deployment=if(state==MissionState.EN_ROUTE)DeploymentState.EN_ROUTE else DeploymentState.EXECUTING,fatigue=45,stress=2,statuses=setOf(HeroStatus.FATIGUED,HeroStatus.STRESSED))),state=state)
   if(h.signature.kind==SignatureKind.PSI_SCAN)s=s.copy(pendingDilemma=base.id,missions=s.missions.map{it.copy(dilemma=dilemma)})
   emit("power_${h.signature.kind}","power",s,ids=listOf(h.id))
  }
  for(seed in listOf(1L,10000L)) {
   val s=dispatched.copy(random=seed,missions=dispatched.missions.map{it.copy(remaining=it.flightDuration!!*.5)})
   emit("interception_seed_$seed","tick",s)
  }
  // Seed 2000 produces a 1 on the first hidden d20, triggering an interception.
  val interceptionStart=dispatched.copy(random=2000L,missions=dispatched.missions.map{it.copy(remaining=it.flightDuration!!*.5)})
  val interception=ShiftSimulator.tick(interceptionStart,1.0)
  check(interception.interceptionUsed) { "Interception escape scenario requires an intercepted squad" }
  emit("interception_escape","tick",interception.copy(assistantNotice=null,missions=interception.missions.filter{it.interception}.map{it.copy(remaining=.5)}))
  val returning=ShiftSimulator.resolveDice(shift(state=MissionState.EXECUTING).copy(pendingDice=DiceCheck(base.id,listOf(15),15,0,10)))
  emit("return_fatigue","tick",returning.copy(missions=returning.missions.map{it.copy(remaining=.5)}))
  val ended=ShiftSimulator.endEarly(shift())
  emit("early_close","end",shift())
  emit("evening_settlement","settle",ended)
  val c=CampaignEngine.initial().copy(day=4,reputation=150,roster=heroes.take(5),active=heroes.take(5).map{it.id})
  val boss=DistrictBossEngine.start(c,CityZone.FINANCIAL)!!
  emit("boss_phase","resolve",boss.copy(pendingDice=DiceCheck(boss.missions.single().config.id,listOf(15),15,0,10)))
  for(kind in listOf("win","loss","retreat","practice")) {
   val s=boss.copy(finished=true,successes=if(kind=="win")1 else 0,cash=200,reputation=160,retreated=kind=="retreat",practice=kind=="practice")
   emit("boss_settle_$kind","settleBoss",s,c)
  }
  File(output).apply{parentFile?.mkdirs();writeText(buildJsonObject{put("source","Android production full-game reducers");put("cases",JsonArray(rows))}.toString())}
  println("Exported ${rows.size} Android gameplay scenarios")
 }
}
