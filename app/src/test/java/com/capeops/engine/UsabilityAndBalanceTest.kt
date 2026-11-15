package com.capeops.engine
import com.capeops.data.*
import com.capeops.engine.model.*
import org.junit.Test
import org.junit.Assert.*
class UsabilityAndBalanceTest {
 private fun plain(id: String,stats: Stats)=Hero(id,id,"D",Temperament.TEAM_PLAYER,stats,emptySet(),0,0)
 @Test fun buyingHeroSelectsThemAndTheyPersistIntoNextDay(){
  val id=SeedDatabase.heroes[3].id
  val c=BaseEngine.recruit(CampaignEngine.initial().copy(cash=1000),id)
  assertTrue(id in c.active);assertEquals(id,BaseEngine.slots(c)[3]);assertEquals(700,c.cash)
  val shift=ShiftSimulator.start(CampaignEngine.next(c))
  assertTrue(shift.heroes.any{it.id==id});assertEquals(4,shift.heroes.size)
 }
 @Test fun fifthSlotIsARealLimitAndAdditionalHeroesStayInReserve(){
  var c=CampaignEngine.initial().copy(cash=10000,reputation=120)
  SeedDatabase.heroes.drop(3).take(3).forEach{c=BaseEngine.recruit(c,it.id)}
  assertEquals(5,c.active.size);assertEquals(6,c.roster.size)
 }
 @Test fun emptySlotsAndSwapsPreserveTheChosenOrder(){
  var c=CampaignEngine.initial()
  c=BaseEngine.swapSlots(c,0,4)
  assertNull(BaseEngine.slots(c)[0]);assertEquals(SeedDatabase.heroes[0].id,BaseEngine.slots(c)[4])
  val s=ShiftSimulator.start(c)
  assertEquals(c.active,s.heroes.map{it.id})
 }
 @Test fun headquartersUnlocksCapabilitiesWithoutChargingForBlockedPurchases(){
  val c=CampaignEngine.initial().copy(cash=500)
  assertEquals(c,AgencyEngine.buy(c,"tech"))
  val hq=AgencyEngine.upgradeHQ(c);assertEquals(2,AgencyEngine.hqLevel(hq));assertEquals(200,hq.cash)
  val upgraded=AgencyEngine.buy(hq,"tech");assertEquals(100,upgraded.cash);assertEquals(1,upgraded.agencyLevels["tech"])
  assertEquals(c,BaseEngine.expand(c.copy(cash=1000)).copy(cash=c.cash))
 }
 @Test fun medicineIsAtomicAndTreatsOnlyTheRequestedHero(){
  val initial=CampaignEngine.initial().copy(cash=100)
  assertEquals(initial,MedicineEngine.heal(initial,initial.roster[0].id))
  val injured=initial.copy(roster=initial.roster.map{it.copy(statuses=setOf(HeroStatus.INJURED))})
  val treated=MedicineEngine.heal(injured,injured.roster[1].id)
  assertEquals(25,treated.cash);assertEquals(0,treated.medkits)
  assertTrue(HeroStatus.INJURED in treated.roster[0].statuses);assertFalse(HeroStatus.INJURED in treated.roster[1].statuses)
  assertEquals(treated,MedicineEngine.heal(treated,injured.roster[0].id))
 }
 @Test fun firstDistrictHasNoInjuriesAndLaterDistrictsGrowHarder(){
  val h=plain("h",Stats.all(1.0));val base=SeedDatabase.missions[0]
  var previous=-1.0
  CityZone.entries.forEach{zone->val cfg=DistrictBalance.tune(base.copy(cityZone=zone));val risk=DistrictBalance.injury(cfg,h,true)
   if(zone==CityZone.FINANCIAL)assertEquals(0.0,risk,0.0)
   assertTrue(risk>=previous);previous=risk
   assertEquals((if(cfg.critical==StatAxis.CHARISMA)2.0 else 3.0)+zone.ordinal*.75,cfg.requirements[cfg.critical],1e-8)
  }
  val c=CampaignEngine.initial().copy(day=6)
  assertTrue(ShiftSimulator.start(c).missions.none{it.config.chain!=null})
 }
 @Test fun weakerHealthyHelperDoesNotReduceChanceAndComplementarySkillsMatter(){
  val m=SeedDatabase.missions[0].copy(requirements=Stats.all(5.0),conditions=emptySet(),maxSlots=5)
  val a=plain("a",Stats.of(5,2,5,2,5));val weak=plain("weak",Stats.all(1.0));val specialist=plain("b",Stats.of(1,5,1,5,1))
  assertEquals(DiceMath.forecast(listOf(a),m).probability,DiceMath.forecast(listOf(a,weak),m).probability,0.0)
  assertTrue(DiceMath.forecast(listOf(a,specialist),m).guaranteed)
  val loner=a.copy(temperament=Temperament.LONER)
  assertEquals(DiceMath.forecast(listOf(loner),m).probability,DiceMath.forecast(listOf(loner,weak),m).probability,0.0)
 }
 @Test fun bossPortraitStaysRevealedAfterTeamCompositionChanges(){
  val start=CampaignEngine.initial();assertFalse(DistrictBossEngine.portraitRevealed(start,CityZone.FINANCIAL))
  val five=start.copy(roster=SeedDatabase.heroes.take(5),active=SeedDatabase.heroes.take(5).map{it.id})
  val known=DistrictBossEngine.discover(five.copy(reputation=100,bossIntel=mapOf(CityZone.FINANCIAL to 3)))
  assertTrue(DistrictBossEngine.portraitRevealed(known.copy(active=start.active),CityZone.FINANCIAL))
 }
 @Test fun interceptedHeroGetsAFightAndOriginalCallAcceptsReplacement(){
  val a=plain("a",Stats.all(3.0));val b=plain("b",Stats.all(3.0));val cfg=SeedDatabase.missions[0].copy(maxSlots=2)
  val m=Mission(cfg,0.0,MissionState.EN_ROUTE,remaining=5.4,flightDuration=10.0,squad=listOf(a.id),incomingSquad=listOf(a.id))
  val s=ShiftState(listOf(a,b),listOf(m),rulesVersion=3,day=3,random=2000)
  val intercepted=ShiftSimulator.tick(s,.1)
  java.io.File("build/qa").mkdirs();java.io.File("build/qa/interception.json").writeText(kotlinx.serialization.json.Json.encodeToString(ShiftState.serializer(),intercepted))
  assertEquals(2,intercepted.missions.size);assertEquals(MissionState.WAITING,intercepted.missions[0].state)
  assertTrue(intercepted.heroes[0].intercepted);assertFalse(HeroRules.deployable(intercepted.heroes[0]))
  val replacement=ShiftSimulator.dispatch(intercepted.copy(assistantNotice=null),cfg.id,listOf(b.id))
  assertEquals(listOf(b.id),replacement.missions[0].squad)
  val fight=intercepted.missions.single{it.interception};var fighting=intercepted.copy(assistantNotice=null,missions=listOf(fight))
  repeat(451){fighting=ShiftSimulator.tick(fighting,.1)}
  assertFalse(fighting.heroes[0].intercepted);assertTrue(HeroRules.deployable(fighting.heroes[0]));assertEquals(0,fighting.failures)
 }
 @Test fun eventOutcomesStateExactlyWhatHappened(){
  val m=Mission(SeedDatabase.missions[0],0.0)
  val full=EventStories.description(m,DiceOutcome.SUCCESS);val partial=EventStories.description(m,DiceOutcome.PARTIAL_SUCCESS)
  assertTrue(full.contains("Все заложники"));assertTrue(partial.contains("Остальные остаются"));assertNotEquals(full,partial)
  assertEquals(20,EventStories.entries.size)
 }
}
