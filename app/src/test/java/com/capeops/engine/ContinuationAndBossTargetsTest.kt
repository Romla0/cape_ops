package com.capeops.engine
import com.capeops.data.*
import com.capeops.engine.model.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import org.junit.Test
import org.junit.Assert.*
class ContinuationAndBossTargetsTest {
 private fun team()=CampaignEngine.initial().copy(reputation=163,roster=SeedDatabase.heroes.take(5),active=SeedDatabase.heroes.take(5).map{it.id})
 @Test fun nextBossNeedsOneHundredBeyondActualVictoryReputation(){
  val c=team();val raid=DistrictBossEngine.start(c,CityZone.FINANCIAL)!!
  val result=raid.copy(finished=true,successes=1,reputation=183)
  val won=DistrictBossEngine.settle(c,result)
  assertEquals(283,BossFlow.requiredRep(won,CityZone.GREENWICH))
  assertNotNull(DistrictBossEngine.gate(won.copy(reputation=282),CityZone.GREENWICH))
  assertNull(DistrictBossEngine.gate(won.copy(reputation=283),CityZone.GREENWICH))
  assertEquals(283,ShiftSimulator.start(won).bossRepTargets[CityZone.GREENWICH])
  assertEquals(won,Json.decodeFromString<CampaignState>(Json.encodeToString(won)))
 }
 @Test fun successfulOrdinaryStageAutomaticallyKeepsItsCrew(){
  val c=team();val cfg=SeedDatabase.missions.first().copy(maxSlots=2,chain=ChainConfig(Stats.all(1.0),8.0,20.0,StatAxis.MIGHT))
  val m=Mission(cfg,0.0,MissionState.EXECUTING,remaining=0.0,squad=c.active.take(2),dilemmaChecked=true)
  val s=ShiftState(c.roster,listOf(m),pendingDice=DiceCheck(cfg.id,listOf(20),20,0,5),rulesVersion=3)
  val next=ShiftSimulator.autoContinueStages(s)
  assertNull(next.pendingDice);assertEquals(2,next.missions.single().stage)
  assertEquals(MissionState.EXECUTING,next.missions.single().state);assertEquals(m.squad,next.missions.single().squad)
  assertEquals(8.0,next.missions.single().remaining,0.0)
 }
 @Test fun onlyThirdManualClosureEndsRunAndCannotBeResumedByMigration(){
  var c=CampaignEngine.initial()
  repeat(3){index->
   c=CampaignEngine.evening(c,ShiftSimulator.endEarly(ShiftSimulator.start(c)))
   assertEquals(index+1,c.manualClosures)
   assertEquals(if(index==2)Outcome.DEFEAT else Outcome.PLAYING,c.outcome)
   if(index<2)c=CampaignEngine.next(c)
  }
  assertEquals(Outcome.DEFEAT,CampaignEngine.continueAfterLegacyEarlyDefeat(c).outcome)
  assertEquals(c,CampaignEngine.evening(c,c.archive.last().shift))
 }
}
