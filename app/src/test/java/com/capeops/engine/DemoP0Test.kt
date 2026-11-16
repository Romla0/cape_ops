package com.capeops.engine
import com.capeops.data.*
import com.capeops.engine.model.*
import org.junit.Test
import org.junit.Assert.*
class DemoP0Test {
 @Test fun tutorialTeachesAutomaticSuccessAndGuaranteedRealRoll(){
  val c=DemoRules.initial();assertEquals(0,c.day);val s=ShiftSimulator.start(c)
  val crew=s.heroes
  assertTrue(DiceMath.forecast(listOf(crew.first()),DemoRules.tutorialOne).guaranteed)
  val f=DiceMath.forecast(crew,DemoRules.tutorialTwo);assertFalse(f.guaranteed);assertEquals(7,f.needed);assertEquals(.7,f.probability,.0001)
  assertEquals(1,StatAxis.entries.count{f.team[it]<DemoRules.tutorialTwo.requirements[it]})
  val m=Mission(DemoRules.tutorialTwo,0.0,MissionState.EXECUTING,remaining=.1,squad=crew.map{it.id},dilemmaChecked=true)
  for(seed in 1L..100L){val next=ShiftSimulator.tick(s.copy(missions=listOf(m),random=seed),.2);assertTrue(DiceMath.result(next.pendingDice!!) in setOf(DiceOutcome.SUCCESS,DiceOutcome.CRITICAL_SUCCESS));assertEquals(12,next.pendingDice!!.face);assertFalse(next.pendingDice!!.automatic)}
 }
 @Test fun giftAndSandTeachThatEvenALegendHasAWeakness(){
  val c=DemoRules.prepareDay(DemoRules.initial(true).copy(day=2))
  assertEquals(4,c.roster.size);assertEquals(4,DemoRules.heroPool(c).size)
  val chrono=c.roster.single{it.id=="hero_chronos_rex"}
  assertNotNull(HeroMissionRules.blocked(chrono,DemoRules.sand))
  assertEquals(c,DemoRules.prepareDay(c));assertTrue(DemoRules.plan(c).calls.any{MissionCondition.SAND in it.config.conditions})
 }
 @Test fun firstBossIsOnePhaseAndReachableWithDemoCrewOnDayThree(){
  val c=DemoRules.prepareDay(DemoRules.initial(true).copy(day=3))
  assertNull(DistrictBossEngine.gate(c,CityZone.FINANCIAL));val s=DistrictBossEngine.start(c,CityZone.FINANCIAL)!!
  assertNull(s.missions.single().config.chain);assertEquals(4,s.heroes.size)
  val original=VoidLeague.mission(CityZone.FINANCIAL,3)
  StatAxis.entries.forEach{assertEquals(original.requirements[it]*.7,s.missions.single().config.requirements[it],.0001)}
  assertTrue(BossMath.suppressed(s.heroes,s.missions.single().config.boss))
  assertEquals(0.0,DistrictBalance.injury(s.missions.single().config,s.heroes.first(),true),0.0)
 }
 @Test fun medkitsAreLimitedAndOldStockIsRefunded(){
  val c=CampaignEngine.initial().copy(cash=1000,medkits=3)
  assertEquals(c,MedicineEngine.buy(c));val n=MedicineEngine.normalize(c.copy(medkits=5))
  assertEquals(3,n.medkits);assertEquals(1150,n.cash)
 }
 @Test fun respecReturnsPointsAndKeepsExperience(){
  val c=CampaignEngine.initial();val h=c.roster[0].copy(xp=60,level=3,stats=Stats(listOf(3.0,3.0,1.0,2.0,1.0)),perks=c.roster[0].perks+"perk_telepathy")
  val result=RespecEngine.reset(c.copy(cash=500,roster=listOf(h)),h.id)
  assertEquals(325,result.cash);assertEquals(60,result.roster[0].xp);assertEquals(2,result.roster[0].statPoints);assertEquals(1,result.roster[0].perkPoints)
 }
 @Test fun aRefusedTiredHeroDoesNotBlockAnotherSquad(){
  val c=CampaignEngine.initial();val s=ShiftSimulator.start(c);val m=s.missions.first().copy(spawnAt=0.0,remaining=60.0)
  val ready=s.copy(missions=listOf(m),random=0,heroes=s.heroes.mapIndexed{i,h->if(i==0)h.copy(fatigue=100)else h})
  val refused=ShiftSimulator.dispatch(ready,m.config.id,ready.heroes.take(2).map{it.id})
  assertNotNull(refused.assistantNotice);assertEquals(DeploymentState.RESTING,refused.heroes.first().deployment)
  val sent=ShiftSimulator.dispatch(refused.copy(assistantNotice=null,assistantArt=null),m.config.id,listOf(ready.heroes[1].id))
  assertEquals(MissionState.EN_ROUTE,sent.missions.single().state)
 }
 @Test fun practiceNeverAwardsExperienceOrResources(){
  val c=CampaignEngine.initial().copy(reputation=500,cash=700,roster=SeedDatabase.heroes.take(5),active=SeedDatabase.heroes.take(5).map{it.id})
  val raid=DistrictBossEngine.start(c,CityZone.FINANCIAL)!!
  val finished=raid.copy(finished=true,practice=true,successes=1,cash=999,reputation=999,heroes=raid.heroes.map{it.copy(xp=it.xp+100)})
  val after=DistrictBossEngine.settle(c,finished)
  assertEquals(c.cash,after.cash);assertEquals(c.reputation,after.reputation);assertEquals(c.roster.map{it.xp},after.roster.map{it.xp})
 }
 @Test fun demoBossKeepsItsTeachingDilemmaBeforeTimeStop(){
  val c=DemoRules.prepareDay(DemoRules.initial(true).copy(day=3));val raid=DistrictBossEngine.start(c,CityZone.FINANCIAL)!!
  val chrono=raid.heroes.first{it.id=="hero_chronos_rex"};val m=raid.missions.single()
  assertFalse(SignatureEngine.canUse(raid,m,chrono));assertTrue(SignatureEngine.canUse(raid,m.copy(dilemmaChecked=true),chrono))
 }

}
