package com.capeops.engine
import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
class BossIntelTest {
 private fun five()=CampaignEngine.initial().let{c->c.copy(roster=SeedDatabase.heroes.take(5),active=SeedDatabase.heroes.take(5).map{it.id})}
 @Test fun reputationOpensTheBossAndIntelIsOnlyInformational(){
  val c=five().copy(reputation=99)
  assertNotNull(DistrictBossEngine.gate(c,CityZone.FINANCIAL))
  val ready=c.copy(reputation=100)
  assertNull(DistrictBossEngine.gate(ready,CityZone.FINANCIAL));assertTrue(DistrictBossEngine.portraitRevealed(ready,CityZone.FINANCIAL))
  assertFalse(DistrictBossEngine.portraitRevealed(c,CityZone.FINANCIAL))
 }
 @Test fun intelCallsAreRandomAndNeverArriveInAPack(){
  val c=CampaignEngine.initial();var empty=0;var marked=0
  for(day in 1..200){val dayC=c.copy(day=day);val calls=PacingDirector.plan(dayC,dayC.roster).calls;val intel=calls.filter{it.config.intelTarget!=null}
   assertTrue(intel.size<=1);assertEquals(calls,PacingDirector.plan(dayC,dayC.roster).calls)
   if(intel.isEmpty())empty++ else{marked++;assertEquals(CityZone.FINANCIAL,intel.single().config.intelTarget)}
  }
  assertTrue(empty>5);assertTrue(marked>50)
 }
 @Test fun onlyFullSuccessAwardsOneFragmentAndItPersists(){
  val c=CampaignEngine.initial().copy(bossIntel=mapOf(CityZone.FINANCIAL to 2));val initial=ShiftSimulator.start(c)
  val m=initial.missions.first().copy(config=initial.missions.first().config.copy(intelTarget=CityZone.FINANCIAL),state=MissionState.EXECUTING,squad=listOf(c.active.first()))
  val s=initial.copy(missions=listOf(m),pendingDice=DiceCheck(m.config.id,listOf(15),15,0,9))
  val full=ShiftSimulator.resolveDice(s);assertEquals(3,full.bossIntel[CityZone.FINANCIAL]);assertEquals(full,ShiftSimulator.resolveDice(full))
  val partial=ShiftSimulator.resolveDice(s.copy(pendingDice=s.pendingDice!!.copy(face=8,faces=listOf(8))));assertEquals(2,partial.bossIntel[CityZone.FINANCIAL])
  val failed=ShiftSimulator.resolveDice(s.copy(pendingDice=s.pendingDice!!.copy(face=2,faces=listOf(2))));assertEquals(2,failed.bossIntel[CityZone.FINANCIAL])
  val settled=CampaignEngine.evening(c,full.copy(finished=true));assertEquals(3,settled.bossIntel[CityZone.FINANCIAL])
  assertEquals(settled,Json.decodeFromString<CampaignState>(Json.encodeToString(settled)))
  assertEquals(3,ShiftSimulator.start(CampaignEngine.next(settled)).bossIntel[CityZone.FINANCIAL])
 }
 @Test fun targetAdvancesOnlyAfterVictoryAndStopsAfterThreePieces(){
  val c=CampaignEngine.initial().copy(bossIntel=mapOf(CityZone.FINANCIAL to 3))
  assertNull(BossIntel.target(c));assertTrue(ShiftSimulator.start(c).missions.none{it.config.intelTarget!=null})
  val after=c.copy(defeatedDistrictBosses=setOf(CityZone.FINANCIAL))
  assertEquals(CityZone.GREENWICH,BossIntel.target(after));assertEquals(3,BossIntel.count(after,CityZone.FINANCIAL))
  assertEquals(3,BossIntel.clues(CityZone.HARLEM).size)
 }
}
