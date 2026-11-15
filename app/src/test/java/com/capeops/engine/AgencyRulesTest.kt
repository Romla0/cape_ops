package com.capeops.engine
import com.capeops.data.*
import com.capeops.engine.model.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import org.junit.Assert.*
import org.junit.Test
class AgencyRulesTest {
 private fun hero(id: String)=SeedDatabase.heroes.first{it.id=="hero_$id"}
 private fun ready(h: List<Hero>,conditions: Set<MissionCondition> = emptySet()): ShiftState {
  val cfg=SeedDatabase.missions[0].copy(maxSlots=5,conditions=conditions)
  return ShiftState(h,listOf(Mission(cfg,0.0)),rulesVersion=3)
 }
 @Test fun newContractIsPoorAndHasThreeWeakCommons(){
  val c=CampaignEngine.initial();assertEquals(0,c.cash);assertEquals(3,c.roster.size)
  assertEquals(c.roster.map{it.id},c.active)
  assertTrue(c.roster.all{it.rarity==Rarity.COMMON && it.level==1 && it.xp==0 && it.stats.values.max()<=3.0})
  assertEquals(1,CityProgress.unlocked(CityProgress.peak(c)).size)
 }
 @Test fun recruitmentLevelsAndRequestedLegendsAreApplied(){
  val levels=mapOf(Rarity.COMMON to 1,Rarity.RARE to 3,Rarity.EPIC to 6,Rarity.LEGENDARY to 9,Rarity.MYTHIC to 9)
  SeedDatabase.heroes.forEach{assertEquals(levels[it.rarity],it.level);assertEquals((it.level-1)*30,it.xp);assertNotNull(HeroStories.get(it.id))}
  listOf("paladin_lux","titan_rex","cryo_valkyrie","arachnid_stealth").forEach{assertEquals(Rarity.LEGENDARY,hero(it).rarity)}
 }
 @Test fun legacyOwnedHeroKeepsProgressAndMigratesRarityOnlyOnce(){
  val old=hero("paladin_lux").copy(catalogVersion=0,rarity=Rarity.RARE,level=4,xp=95,statPoints=2,stats=Stats.all(7.0))
  val next=HeroRules.upgrade(old);assertEquals(old.stats,next.stats);assertEquals(2,next.statPoints);assertEquals(9,next.level)
  assertEquals(Rarity.LEGENDARY,next.rarity);assertEquals(next,HeroRules.upgrade(next))
 }
 @Test fun moreThanFiveCannotStartAndOneCan(){
  val c=CampaignEngine.initial();assertEquals(1,ShiftSimulator.start(c.copy(active=c.active.take(1))).heroes.size)
  val many=c.copy(roster=SeedDatabase.heroes.take(6),active=SeedDatabase.heroes.take(6).map{it.id})
  assertTrue(runCatching{ShiftSimulator.start(many)}.isFailure)
 }
 @Test fun environmentalBlockIsEnforcedAndDoesNotSpendFatigue(){
  for((id,condition) in listOf("granite" to MissionCondition.WATER,"cyber_owl" to MissionCondition.BLACKOUT,"chronos_rex" to MissionCondition.SAND,"arachnid_stealth" to MissionCondition.HEAVY_LIFTING)){
   val h=hero(id);val s=ready(listOf(h),setOf(condition));assertEquals(s,ShiftSimulator.dispatch(s,s.missions[0].config.id,listOf(h.id)))
   assertTrue(DispatchAdvice.candidates(s,s.missions[0],emptyList()).isEmpty())
  }
 }
 @Test fun wetRoadDisablesVoltSpeedAndSignature(){
  val h=hero("volt_runner");val s=ready(listOf(h),setOf(MissionCondition.WET_SURFACE));val sent=ShiftSimulator.dispatch(s,s.missions[0].config.id,listOf(h.id))
  assertFalse(SignatureEngine.canUse(sent,sent.missions[0],sent.heroes[0]))
  assertTrue(TravelMath.duration(listOf(h),District.PORT,mission=s.missions[0].config)>TravelMath.duration(listOf(h),District.PORT))
 }
 @Test fun fatigueLowersSuccessAndCanRefuseAtomically(){
  val h=hero("volt_runner");val s=ready(listOf(h.copy(fatigue=100),hero("whisper"))).copy(random=0)
  val cfg=s.missions[0].config
  assertTrue(RadarMath.calculate(listOf(h.copy(fatigue=100)),cfg).percent<RadarMath.calculate(listOf(h),cfg).percent)
  val next=ShiftSimulator.dispatch(s,cfg.id,s.heroes.map{it.id})
  assertEquals(MissionState.WAITING,next.missions[0].state);assertNotNull(next.assistantNotice)
  assertEquals(DeploymentState.RESTING,next.heroes[0].deployment);assertEquals(DeploymentState.READY,next.heroes[1].deployment)
  assertEquals(next,ShiftSimulator.tick(next,.1))
 }
 @Test fun restRecoversAndArachnidTiresFaster(){
  val normal=hero("volt_runner");val spider=hero("arachnid_stealth")
  assertTrue(HeroMissionRules.fatigueCost(spider)>HeroMissionRules.fatigueCost(normal))
  var s=ShiftSimulator.rest(ready(listOf(normal.copy(fatigue=70))),normal.id)
  repeat(450){s=ShiftSimulator.tick(s,.1)}
  assertEquals(10,s.heroes[0].fatigue);assertEquals(DeploymentState.READY,s.heroes[0].deployment)
 }
 @Test fun interceptionPausesPersistsAndCannotReceiveReinforcements(){
  val crew=listOf(hero("volt_runner").copy(perks=emptySet()),hero("whisper"))
  var s=ready(crew).copy(random=2000,day=3);s=ShiftSimulator.dispatch(s,s.missions[0].config.id,listOf(crew[0].id))
  repeat(100){s=ShiftSimulator.tick(s,.1)}
  assertTrue(s.interceptionUsed);assertNotNull(s.assistantNotice);assertEquals(1,s.events.count{it.type==ShiftEventType.HERO_INTERCEPTED})
  assertEquals(s,Json.decodeFromString<ShiftState>(Json.encodeToString(s)))
  assertEquals(s,ShiftSimulator.tick(s,.1));assertEquals(s,ShiftSimulator.dispatch(s,s.missions[0].config.id,listOf(crew[1].id)))
  s=s.copy(assistantNotice=null);repeat(500){s=ShiftSimulator.tick(s,.1)}
  assertEquals(1,s.events.count{it.type==ShiftEventType.HERO_INTERCEPTED})
 }
 @Test fun aegisCannotExceedThreeDifferentMissions(){
  val h=hero("aegis_prime").copy(deploymentsToday=3);val s=ready(listOf(h))
  assertEquals(s,ShiftSimulator.dispatch(s,s.missions[0].config.id,listOf(h.id)))
 }
 @Test fun blazeHasTwoChargesAndArachnidHasWallAbility(){
  val h=hero("blaze_fist");var s=ready(listOf(h)).let{it.copy(missions=it.missions.map{m->m.copy(state=MissionState.EXECUTING,squad=listOf(h.id))})}
  s=SignatureEngine.activate(s,s.missions[0].config.id,h.id);assertFalse(s.heroes[0].signatureUsed)
  s=SignatureEngine.activate(s,s.missions[0].config.id,h.id);assertTrue(s.heroes[0].signatureUsed)
  assertEquals(s,SignatureEngine.activate(s,s.missions[0].config.id,h.id))
  val spider=hero("arachnid_stealth");var a=ready(listOf(spider)).let{it.copy(missions=it.missions.map{m->m.copy(state=MissionState.EXECUTING,squad=listOf(spider.id))})}
  a=SignatureEngine.activate(a,a.missions[0].config.id,spider.id)
  assertEquals(0.0,ShiftSimulator.config(a.missions[0]).requirements[StatAxis.AGILITY],0.0)
 }
 @Test fun injuredSelectedHeroCanBeBenchedButNotSelectedAgainUntilRecovered(){
  val c=CampaignEngine.initial().let{it.copy(roster=it.roster.mapIndexed{i,h->if(i==0)h.copy(statuses=setOf(HeroStatus.INJURED))else h})}
  val id=c.roster[0].id;val reserved=BaseEngine.active(c,id)
  assertFalse(id in reserved.active);assertEquals(reserved,BaseEngine.active(reserved,id))
  val early=CampaignEngine.evening(reserved,ShiftSimulator.endEarly(ShiftSimulator.start(reserved)))
  assertTrue(HeroStatus.INJURED in early.roster.first{it.id==id}.statuses)
  val full=CampaignEngine.evening(reserved,ShiftSimulator.start(reserved).copy(finished=true,cash=1000))
  assertFalse(HeroStatus.INJURED in full.roster.first{it.id==id}.statuses)
 }

}
