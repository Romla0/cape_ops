package com.capeops.engine
import com.capeops.data.*
import com.capeops.engine.model.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import org.junit.Test
import org.junit.Assert.*
class DistrictProgressionTest {
 private fun team(): CampaignState {val heroes=SeedDatabase.heroes.take(5);return CampaignEngine.initial().copy(cash=5000,reputation=500,cityReputation=500,bossIntel=CityZone.entries.associateWith{3},defeatedDistrictBosses=setOf(CityZone.FINANCIAL),roster=heroes,active=heroes.map{it.id})}
 @Test fun thresholdsAreUniqueAndIncreaseByFifty(){
  assertEquals(listOf(0,50,100,150,200,250,300,350,400),CityZone.entries.map{it.requiredRep})
 }
 @Test fun reputationAloneNeverOpensAnyNewDistrict(){
  val c=team().copy(defeatedDistrictBosses=emptySet());assertEquals(listOf(CityZone.FINANCIAL),CityProgress.unlocked(c))
  val s=ShiftSimulator.start(c);assertTrue(s.missions.all{it.config.cityZone==CityZone.FINANCIAL})
 }
 @Test fun victoryAndReputationAreBothRequiredAndTheOrderCannotBeSkipped(){
  val c=team().copy(reputation=100,cityReputation=100)
  assertNull(DistrictBossEngine.gate(c,CityZone.GREENWICH))
  assertNotNull(DistrictBossEngine.gate(c,CityZone.CHINATOWN))
  val won=c.copy(defeatedDistrictBosses=setOf(CityZone.FINANCIAL,CityZone.GREENWICH))
  assertEquals(listOf(CityZone.FINANCIAL,CityZone.GREENWICH,CityZone.CHINATOWN),CityProgress.unlocked(won))
  assertNotNull(DistrictBossEngine.gate(won,CityZone.CHINATOWN))
  assertNull(DistrictBossEngine.gate(won.copy(reputation=150,cityReputation=150),CityZone.CHINATOWN))
 }
 @Test fun everyDistrictHasItsOwnBossAndFinalLeaderIsNox(){
  val bosses=VoidLeague.bosses
  assertEquals(9,bosses.size);assertEquals(9,bosses.map{it.villain.id}.toSet().size);assertEquals(9,bosses.map{it.villain.name}.toSet().size)
  assertEquals("Император Нокс",VoidLeague.get(CityZone.HARLEM).villain.name)
  bosses.forEach{assertTrue(it.appearance.isNotBlank());assertTrue(it.origin.isNotBlank());assertNotNull(VoidLeague.mission(it.zone,1).chain)}
 }
 @Test fun bossRequiresAllFiveAndHasNoOrdinaryCallsOrInterception(){
  val c=team()
  assertNull(DistrictBossEngine.start(c.copy(active=c.active.take(4)),CityZone.GREENWICH))
  val s=DistrictBossEngine.start(c,CityZone.GREENWICH)!!
  assertTrue(s.isBossEncounter);assertEquals(1,s.missions.size);assertEquals(5,s.missions[0].squad.size)
  assertTrue(s.heroes.all{it.deployment==DeploymentState.EXECUTING});assertTrue(s.interceptionUsed)
 }
 @Test fun lossCostsFifteenReputationAndLocksRetryUntilAFullShift(){
  val c=team();val boss=DistrictBossEngine.start(c,CityZone.GREENWICH)!!
  val lost=ShiftSimulator.endEarly(boss)
  val after=DistrictBossEngine.settle(c,lost)
  assertEquals(485,after.reputation);assertEquals(c.cash,after.cash);assertEquals(c.day,after.day)
  assertEquals(1,after.bossCooldowns[CityZone.GREENWICH]);assertNotNull(DistrictBossEngine.gate(after,CityZone.GREENWICH))
  assertEquals(after,DistrictBossEngine.settle(after,lost))
  val early=CampaignEngine.evening(after,ShiftSimulator.endEarly(ShiftSimulator.start(after)))
  assertEquals(1,early.bossCooldowns[CityZone.GREENWICH])
  val next=CampaignEngine.next(early)
  val full=ShiftSimulator.start(next).copy(finished=true,endedEarly=false,cash=10000,failures=1)
  val recovered=CampaignEngine.evening(next,full)
  assertEquals(0,recovered.bossCooldowns[CityZone.GREENWICH])
  assertNull(DistrictBossEngine.gate(recovered,CityZone.GREENWICH))
 }
 @Test fun victoryOpensOnlyItsDistrictAndDoesNotPaySalariesOrAdvanceCalendar(){
  val c=team();val s=DistrictBossEngine.start(c,CityZone.GREENWICH)!!
  val win=s.copy(finished=true,successes=1,cash=c.cash+700,reputation=c.reputation+15,missions=s.missions.map{it.copy(state=MissionState.SUCCESS,successful=true)})
  val after=DistrictBossEngine.settle(c,win)
  assertEquals(c.day,after.day);assertEquals(c.cash+700,after.cash)
  assertEquals(setOf(CityZone.FINANCIAL,CityZone.GREENWICH),after.defeatedDistrictBosses)
  assertEquals(listOf(CityZone.FINANCIAL,CityZone.GREENWICH,CityZone.CHINATOWN),CityProgress.unlocked(after))
  assertEquals(after,Json.decodeFromString<CampaignState>(Json.encodeToString(after)))
 }
 @Test fun legacyOpenDistrictsArePreservedWithoutGivingNewReputationOrMoney(){
  val old=team().copy(territoryVersion=0,reputation=25,cityReputation=50)
  val migrated=CityProgress.migrate(old)
  assertEquals(25,migrated.reputation);assertEquals(old.cash,migrated.cash)
  assertTrue(CityProgress.unlocked(migrated).containsAll(listOf(CityZone.GREENWICH,CityZone.CHINATOWN,CityZone.HELLS_KITCHEN)))
  assertEquals(migrated,CityProgress.migrate(migrated))
 }
 @Test fun firstShiftIsShortSparseAndHasAnExplicitClosingPhase(){
  val s=ShiftSimulator.start(CampaignEngine.initial())
  assertEquals(90.0,s.duration,0.0);assertEquals(4,s.missions.size);assertEquals(70.0,s.intakeEndsAt,0.0)
  assertTrue(s.missions.first().spawnAt>=3.0)
  assertTrue(s.missions.zipWithNext().all{(a,b)->b.spawnAt-a.spawnAt>=18.0})
  assertEquals("Новых вызовов не будет",PacingDirector.phase(s.copy(elapsed=75.0)))
 }
 @Test fun liveMigrationKeepsVisibleAndCompletedEventsWhileReducingFutureLoad(){
  val c=CampaignEngine.initial();val config=SeedDatabase.missions.first()
  val completed=Mission(config.copy(id="done"),0.0,MissionState.SUCCESS,squad=listOf(c.active.first()),successful=true)
  val flying=completed.copy(config=config.copy(id="flying"),state=MissionState.EN_ROUTE,remaining=5.0)
  val state=ShiftState(c.roster,listOf(completed,flying)+List(10){Mission(config.copy(id="future$it"),20.0+it*10)},elapsed=5.0,rulesVersion=3)
  val migrated=PacingDirector.migrate(state,c)
  assertEquals(listOf(completed,flying),migrated.missions.take(2));assertEquals(4,migrated.missions.size)
  assertEquals(90.0,migrated.duration,0.0);assertEquals(migrated,PacingDirector.migrate(migrated,c))
 }
 @Test fun realTwoPhaseBossReducerKeepsTheFiveAndSettlesOnlyAfterTheFinalPhase(){
  val c=team();var s=DistrictBossEngine.start(c,CityZone.GREENWICH)!!
  var steps=0
  while(!s.finished && steps++<1000){
   if(s.pendingDice!=null){val roll=s.pendingDice!!;s=ShiftSimulator.resolveDice(s.copy(pendingDice=roll.copy(faces=listOf(20),face=20)));continue}
   if(s.pendingDilemma!=null){s=ShiftSimulator.choice(s,1);continue}
   if(s.missions[0].state==MissionState.STAGE2_WAIT){s=ShiftSimulator.dispatch(s,s.missions[0].config.id,emptyList());continue}
   s=ShiftSimulator.tick(s,.2)
  }
  assertTrue("Boss stalled at ${s.missions[0].state}: pending=${s.pendingDilemma}",s.finished);assertTrue(DistrictBossEngine.won(s))
  val phase=s.events.first{it.type==ShiftEventType.STAGE_COMPLETED}
  assertEquals(5,phase.heroIds.size)
  assertEquals(1,s.events.count{it.type==ShiftEventType.MISSION_SUCCEEDED})
  val result=DistrictBossEngine.settle(c,s)
  assertTrue(CityZone.GREENWICH in CityProgress.unlocked(result));assertEquals(c.day,result.day)
 }

}
