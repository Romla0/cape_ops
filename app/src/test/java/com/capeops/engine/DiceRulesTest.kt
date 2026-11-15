package com.capeops.engine
import com.capeops.engine.model.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import org.junit.Test
import org.junit.Assert.*

class DiceRulesTest {
 private fun neutral(id: String="test",stats: Stats=Stats.all(5.0))=Hero(id,id,"D",Temperament.BERSERKER,stats,emptySet(),0,0)
 private fun mission()=MissionConfig("dice","Test","C",MissionType.STANDARD,District.DOWNTOWN,Stats.all(5.0),Stats.all(.2),StatAxis.MIGHT,5,10.0,30.0,300,8,5.0,3.0)
 private fun pending(face: Int,modifier: Int=0,dc: Int=11): ShiftState {
  val h=neutral().copy(deployment=DeploymentState.EXECUTING)
  val m=Mission(mission(),0.0,MissionState.EXECUTING,remaining=0.0,squad=listOf(h.id),dilemmaChecked=true)
  return ShiftState(listOf(h),listOf(m),rulesVersion=3,pendingDice=DiceCheck(m.config.id,listOf(face),face,modifier,dc,presentationRemaining=1.0))
 }
 @Test fun qualifiedRestedSquadDoesNotConsumeARandomRollOrGetCriticalRewards(){
  val m=Mission(mission(),0.0,MissionState.EXECUTING,squad=listOf("test"),rageChecked=true)
  val state=ShiftState(listOf(neutral()),listOf(m),rulesVersion=3,random=123)
  val next=ShiftSimulator.prepareDice(state,m)
  assertEquals(123L,next.random);assertTrue(next.pendingDice!!.automatic);assertTrue(next.pendingDice.faces.isEmpty())
  val resolved=ShiftSimulator.resolveDice(next)
  assertEquals(300,resolved.cash);assertEquals(DiceOutcome.SUCCESS,resolved.events.last().diceOutcome)
 }
 @Test fun anyMissingAxisOrHighFatigueRequiresAHiddenRoll(){
  val cfg=mission()
  assertFalse(DiceMath.requiresRoll(listOf(neutral().copy(fatigue=59)),Stats.all(5.0),cfg))
  assertTrue(DiceMath.requiresRoll(listOf(neutral().copy(fatigue=60)),Stats.all(5.0),cfg))
  for(axis in StatAxis.entries){val team=Stats(StatAxis.entries.map{if(it==axis)4.99 else 9.0});assertTrue(DiceMath.requiresRoll(listOf(neutral()),team,cfg))}
  val m=Mission(cfg,0.0,MissionState.EXECUTING,squad=listOf("test"),rageChecked=true)
  val state=ShiftState(listOf(neutral().copy(fatigue=60)),listOf(m),rulesVersion=3,random=123)
  val next=ShiftSimulator.prepareDice(state,m)
  assertFalse(next.pendingDice!!.automatic);assertNotEquals(state.random,next.random)
  assertEquals(next,ShiftSimulator.tick(next,1.0))
 }
 @Test fun publishedExampleHasZeroModifierAndFiftyPercent(){
  val stats=Stats.of(5,4,4,4,5)
  val cfg=mission().copy(requirements=Stats.of(5,4,6,3,4),weights=Stats(listOf(.25,.15,.30,.10,.20)),critical=StatAxis.INTELLECT)
  val f=DiceMath.forecast(List(3){neutral("$it",stats)},cfg)
  assertEquals(0,f.modifier);assertEquals(11,f.dc);assertEquals(50,f.percent);assertEquals(11,f.needed)
 }
 @Test fun enumeratedAdvantageMatchesDistributionAndNaturalsAlwaysMatter(){
  assertEquals(.5,DiceMath.probability(0,11,0),0.0)
  assertEquals(.75,DiceMath.probability(0,11,1),0.0)
  assertEquals(.25,DiceMath.probability(0,11,-1),0.0)
  assertEquals(.95,DiceMath.probability(100,1,0),0.0)
  assertEquals(.05,DiceMath.probability(-100,100,0),0.0)
  assertEquals(DiceOutcome.CRITICAL_FAILURE,DiceMath.outcome(1,12,9))
  assertEquals(DiceOutcome.CRITICAL_SUCCESS,DiceMath.outcome(20,-10,99))
 }
 @Test fun outcomeBandsMatchSpecification(){
  assertEquals(DiceOutcome.CRITICAL_SUCCESS,DiceMath.outcome(16,0,11))
  assertEquals(DiceOutcome.SUCCESS,DiceMath.outcome(11,0,11))
  assertEquals(DiceOutcome.PARTIAL_SUCCESS,DiceMath.outcome(10,0,11))
  assertEquals(DiceOutcome.PARTIAL_SUCCESS,DiceMath.outcome(7,0,11))
  assertEquals(DiceOutcome.FAILURE,DiceMath.outcome(6,0,11))
 }
 @Test fun loneAdvantageAndCriticalDeficitCancel(){
  val h=neutral(stats=Stats.all(0.0)).copy(temperament=Temperament.LONER)
  val forecast=DiceMath.forecast(listOf(h),mission().copy(requirements=Stats.all(10.0)))
  assertEquals(0,forecast.advantage)
 }
 @Test fun endlessAddsOneDcEveryFourCompletedDays(){
  val h=listOf(neutral())
  assertEquals(11,DiceMath.forecast(h,mission(),day=4,mode=Mode.ENDLESS).dc)
  assertEquals(12,DiceMath.forecast(h,mission(),day=5,mode=Mode.ENDLESS).dc)
  assertEquals(13,DiceMath.forecast(h,mission(),day=9,mode=Mode.ENDLESS).dc)
 }
 @Test fun pendingRollIsPersistedPausesClockAndCannotResolveTwice(){
  val s=pending(13)
  assertEquals(s,ShiftSimulator.tick(s,.1))
  assertEquals(s,Json.decodeFromString<ShiftState>(Json.encodeToString(s)))
  val result=ShiftSimulator.resolveDice(s)
  assertNull(result.pendingDice);assertEquals(300,result.cash);assertEquals(73.0,result.safety,0.0)
  assertEquals(result,ShiftSimulator.resolveDice(result))
  assertEquals(DiceOutcome.SUCCESS,result.events.last().diceOutcome)
 }
 @Test fun naturalTwentyPaysOneAndAHalfAndBonusReputation(){
  val s=ShiftSimulator.resolveDice(pending(20))
  assertEquals(450,s.cash);assertEquals(9,s.reputation);assertEquals(74.0,s.safety,0.0)
  assertFalse(HeroStatus.INJURED in s.heroes.single().statuses)
 }
 @Test fun partialPaysHalfClosesMissionAndAddsStress(){
  val s=ShiftSimulator.resolveDice(pending(9))
  assertEquals(150,s.cash);assertEquals(4,s.reputation);assertEquals(71.0,s.safety,0.0)
  assertEquals(1,s.partials);assertEquals(0,s.failures)
  assertTrue(s.missions.single().successful);assertTrue(HeroStatus.STRESSED in s.heroes.single().statuses)
  assertFalse(ReportMath.settlement(CampaignState(roster=s.heroes),s).perfect)
 }
 @Test fun naturalOneDoublesPenaltyAndInjuresWeakestEndurance(){
  val original=pending(1);val fragile=neutral("fragile",Stats.all(0.0)).copy(deployment=DeploymentState.EXECUTING)
  val s=ShiftSimulator.resolveDice(original.copy(heroes=original.heroes+fragile,missions=original.missions.map{it.copy(squad=it.squad+fragile.id)}))
  assertEquals(60.0,s.safety,0.0);assertEquals("fragile",s.events.last().injuredHeroId)
  assertTrue(HeroStatus.INJURED in s.heroes.last().statuses)
 }
 @Test fun inspirationReplacesResultConsumesExactlyOnceAndHasAWindow(){
  val s=pending(1).copy(random=99,heroes=listOf(neutral(stats=Stats.all(1.0))))
  assertEquals(s.copy(pendingDice=s.pendingDice!!.copy(presentationRemaining=2.0)),ShiftSimulator.rerollDice(s.copy(pendingDice=s.pendingDice.copy(presentationRemaining=2.0))))
  val rerolled=ShiftSimulator.rerollDice(s)
  assertEquals(2,rerolled.inspiration);assertTrue(rerolled.pendingDice!!.rerolled)
  assertEquals(rerolled,ShiftSimulator.rerollDice(rerolled))
  assertEquals(0,rerolled.events.size)
 }
 @Test fun dilemmaUsesBestIndividualAndMatchingPerkReplacesRoll(){
  val c=DilemmaChoice("Wire",StatAxis.INTELLECT,6.0,perk="perk_hack")
  val h=listOf(neutral("low",Stats.all(1.0)),neutral("high",Stats.all(9.0)))
  val (f,auto)=DiceMath.dilemma(h,mission(),c,"standard")
  assertEquals(4,f.modifier);assertEquals(16,f.dc);assertTrue(auto)
  assertTrue(DiceMath.dilemma(listOf(h[0].copy(perks=setOf("perk_hack"))),mission(),c,"standard").second)
 }
 @Test fun severeDilemmaInjuryEvacuatesLastHero(){
  val d=DilemmaConfig("d","d",listOf(DilemmaChoice("Risk",StatAxis.MIGHT,6.0)))
  val original=pending(2,dc=16)
  val s=original.copy(pendingDilemma="dice",pendingDice=original.pendingDice!!.copy(choiceIndex=0),missions=original.missions.map{it.copy(dilemma=d)})
  val next=ShiftSimulator.resolveDice(s)
  assertNull(next.pendingDilemma);assertEquals(MissionState.FAILED,next.missions[0].state)
  assertEquals(DeploymentState.BENCHED,next.heroes[0].deployment)
 }
 @Test fun allRollsUseD20FacesAndSeededContinuation(){
  val m=Mission(mission(),0.0,MissionState.EXECUTING,remaining=0.0,squad=listOf("test"),dilemmaChecked=true)
  val state=ShiftState(listOf(neutral()),listOf(m),rulesVersion=3)
  val next=ShiftSimulator.tick(state,.1)
  assertNotNull(next.pendingDice);assertTrue(next.pendingDice!!.faces.all{it in 1..20})
  assertEquals(next,ShiftSimulator.tick(state,.1))
 }
 @Test fun concurrentCompletionsShareTheClockAndQueueWithoutOverwritingRoll(){
  val a=neutral("a");val b=neutral("b")
  val m=Mission(mission(),0.0,MissionState.EXECUTING,remaining=.1,squad=listOf(a.id),dilemmaChecked=true)
  val s=ShiftState(listOf(a,b),listOf(m,m.copy(config=m.config.copy(id="second"),squad=listOf(b.id))),rulesVersion=3)
  val next=ShiftSimulator.tick(s,.1)
  assertEquals("dice",next.pendingDice!!.missionId)
  assertTrue(next.missions.all{it.remaining==0.0})
  val first=ShiftSimulator.resolveDice(next)
  val second=ShiftSimulator.tick(first,.1)
  assertEquals("second",second.pendingDice!!.missionId)
 }
 @Test fun freshCampaignCanFinishItsFirstShiftWithAllNarrativePausesHandled(){
  var s=ShiftSimulator.start(CampaignEngine.initial())
  var ticks=0
  while(!s.finished && ticks++<3000){
   if(s.assistantNotice!=null)s=s.copy(assistantNotice=null)
   if(s.pendingDice!=null){s=ShiftSimulator.resolveDice(s);continue}
   if(s.pendingDilemma!=null){
    val m=s.missions.first{it.config.id==s.pendingDilemma};val crew=s.heroes.filter{it.id in m.squad}
    val choices=ShiftSimulator.dilemma(s)!!.choices
    val choice=choices.indices.firstOrNull{!DilemmaMath.locked(crew,choices[it])}?:0
    s=ShiftSimulator.choice(s,choice);continue
   }
   s.heroes.filter{HeroRules.deployable(it) && it.fatigue>=40}.forEach{s=ShiftSimulator.rest(s,it.id)}
   for(m in s.missions.filter{it.spawnAt<=s.elapsed && it.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT)}){
    if(m.state==MissionState.STAGE2_WAIT){s=ShiftSimulator.dispatch(s,m.config.id,emptyList());continue}
    val candidates=s.heroes.filter{HeroRules.deployable(it) && HeroMissionRules.blocked(it,m.config)==null}
    val crew=WaveDirector.squads(candidates,m.config.maxSlots).maxByOrNull{DiceMath.forecast(it,m.config).probability}?:continue
    s=ShiftSimulator.dispatch(s,m.config.id,crew.map{it.id})
    if(s.assistantNotice!=null)break
   }
   s=ShiftSimulator.tick(s,.2)
  }
  assertTrue("First shift got stuck after $ticks ticks",s.finished)
  assertTrue(s.events.any{it.dice!=null})
  assertTrue(s.events.count{it.type==ShiftEventType.HERO_INTERCEPTED}<=s.events.count{it.type==ShiftEventType.DISPATCHED})
  assertTrue(s.heroes.all{it.fatigue in 0..100})
 }

 @Test fun severalLowLevelPairsDoNotManufactureLevelThreeAdvantage(){
  val crew=List(3){neutral("p$it")}
  val pairs=mapOf(pairKey("p0","p1") to 2,pairKey("p0","p2") to 2,pairKey("p1","p2") to 2)
  val low=DiceMath.forecast(crew,mission(),pairs)
  assertEquals(0,low.advantage)
  val high=DiceMath.forecast(crew,mission(),pairs+ (pairKey("p0","p1") to 7))
  assertEquals(1,high.advantage)
 }

}
