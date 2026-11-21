package com.capeops.engine
import com.capeops.engine.model.*
import org.junit.Test
import org.junit.Assert.*
class CheatEngineTest {
 @Test fun grantDuringShiftSurvivesSettlementWithoutCountingAsMissionIncome(){
  val c=CampaignEngine.initial();val s=ShiftSimulator.start(c)
  val (funded,live)=CheatEngine.grant(c,s,cash=1000,rep=100)
  assertEquals(1000,funded.cash);assertEquals(1000,live!!.cash)
  assertEquals(0,ReportMath.settlement(funded,live).missionIncome)
  val closed=CampaignEngine.evening(funded,live.copy(finished=true,failures=1))
  assertEquals(925,closed.cash);assertEquals(100,closed.reputation)
 }
 @Test fun unlockingDoesNotAwardWinsOrReplaceUpgradedHeroes(){
  val c=CampaignEngine.initial();val grown=c.copy(roster=c.roster.mapIndexed{i,h->if(i==0)h.copy(xp=90,level=4)else h})
  val all=CheatEngine.unlock(grown,"all")
  assertEquals(13,all.roster.size);assertEquals(90,all.roster[0].xp);assertEquals(c.active,all.active)
  assertTrue(all.defeatedDistrictBosses.isEmpty());assertEquals(all,CheatEngine.unlock(all,"all"))
  assertTrue(CityZone.entries.all{DistrictBossEngine.portraitRevealed(all,it)})
  val selected=all.copy(cheatZone=CityZone.HARLEM)
  assertTrue(ShiftSimulator.start(selected).missions.all{it.config.cityZone==CityZone.HARLEM})
 }
 @Test fun districtCheatCanMoveAnActiveOrdinaryShift(){
  val unlocked=CheatEngine.unlock(CampaignEngine.initial(),"districts")
  val live=ShiftSimulator.start(unlocked)
  val (campaign,moved)=CheatEngine.selectDistrict(unlocked,live,CityZone.PARK)
  assertEquals(CityZone.PARK,campaign.cheatZone)
  assertEquals(CityZone.PARK,moved!!.cheatZone)
  assertTrue(moved.missions.all{it.config.cityZone==CityZone.PARK && it.config.district==CityZone.PARK.district})
 }
}
