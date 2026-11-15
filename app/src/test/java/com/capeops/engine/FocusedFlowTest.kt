package com.capeops.engine
import com.capeops.data.*
import com.capeops.engine.model.*
import org.junit.Test
import org.junit.Assert.*
class FocusedFlowTest {
 private fun five()=CampaignEngine.initial().copy(roster=SeedDatabase.heroes.take(5),active=SeedDatabase.heroes.take(5).map{it.id},reputation=100)
 @Test fun onlyCurrentDistrictGetsCalls(){
  for(done in 0..9){val c=five().copy(defeatedDistrictBosses=CityZone.entries.take(done).toSet(),day=5,reputation=500)
   val shift=ShiftSimulator.start(c);assertTrue(shift.missions.all{it.config.cityZone==CityZone.entries[done.coerceAtMost(8)]})
  }
 }
 @Test fun bossPinCannotStartWithFourOrABusyFifth(){
  val c=five();val ready=ShiftSimulator.start(c)
  assertNull(BossFlow.mapGate(c,ready))
  assertNotNull(BossFlow.mapGate(c.copy(active=c.active.take(4)),ready))
  assertNotNull(BossFlow.mapGate(c,ready.copy(heroes=ready.heroes.mapIndexed{i,h->if(i==4)h.copy(deployment=DeploymentState.RETURNING,timer=5.0)else h})))
  assertNull(DistrictBossEngine.start(c.copy(active=c.active.take(4)),CityZone.FINANCIAL))
  assertEquals(5,DistrictBossEngine.start(c,CityZone.FINANCIAL)!!.heroes.size)
 }
 @Test fun bossRageWaitsADayAndDoesNotBlockRecruitmentOrPenaltyRecovery(){
  val c=BossFlow.discover(five());assertEquals(1,c.bossChallengeDays[CityZone.FINANCIAL]);assertFalse(BossFlow.enraged(c))
  val next=c.copy(day=2);assertTrue(BossFlow.enraged(next));val s=ShiftSimulator.start(next);assertTrue(s.awaitingBoss);assertTrue(s.missions.isEmpty())
  var waiting=s;repeat(300){waiting=ShiftSimulator.tick(waiting,1.0)};assertFalse(waiting.finished)
  val penalty=next.copy(bossCooldowns=mapOf(CityZone.FINANCIAL to 1));assertFalse(BossFlow.enraged(penalty));assertTrue(ShiftSimulator.start(penalty).missions.isNotEmpty())
  val short=CampaignEngine.initial().copy(reputation=200);assertFalse(BossFlow.enraged(BossFlow.discover(short).copy(day=30)))
 }
 private fun journey(day: Int=3,used: Boolean=false,last: Int= -100,state: MissionState=MissionState.EN_ROUTE): ShiftState {
  val crew=SeedDatabase.heroes.take(3).map{it.copy(perks=emptySet(),deployment=DeploymentState.READY)}
  val m=Mission(SeedDatabase.missions.first().copy(cityZone=CityZone.FINANCIAL,maxSlots=3),0.0,state,remaining=5.4,flightDuration=10.0,squad=if(state==MissionState.EN_ROUTE)crew.take(2).map{it.id}else emptyList())
  return ShiftState(crew,listOf(m),day=day,rulesVersion=3,random=2000,interceptionUsed=used,lastInterceptionDay=last)
 }
 @Test fun interceptionsAreRareLocalAndBlockTheWholeDispatchedGroup(){
  val s=ShiftSimulator.tick(journey(),.1);val fight=s.missions.single{it.interception}
  assertEquals(s.heroes.take(2).map{it.id},fight.squad);assertTrue(s.heroes.take(2).all{it.intercepted && it.deployment==DeploymentState.EXECUTING});assertFalse(s.heroes[2].intercepted)
  assertTrue(fight.config.boss!!.id in setOf("league_sentinel_zero","local_bandits"))
  assertEquals(MissionState.WAITING,s.missions.first().state)
  for(before in listOf(journey(day=1),journey(used=true),journey(last=2),journey(state=MissionState.WAITING)))assertTrue(ShiftSimulator.tick(before,.1).missions.none{it.interception})
 }
 @Test fun moneyFundsActualUpgradesAndOrdinaryPayoutsAreModest(){
  val c=CampaignEngine.initial().copy(cash=100,alp=77);val upgraded=AgencyEngine.buy(c,"training")
  assertEquals(0,upgraded.cash);assertEquals(77,upgraded.alp);assertEquals(1,upgraded.agencyLevels["training"])
  val s=ShiftSimulator.start(CampaignEngine.initial());assertTrue(s.missions.all{it.config.cash==80});assertEquals(75,s.heroes.sumOf{it.salary});assertEquals(2,s.economyVersion)
  assertFalse(DiceMath.forecast(listOf(s.heroes.first()),s.missions.first().config).guaranteed)
 }
}
