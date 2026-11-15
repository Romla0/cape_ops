package com.capeops.engine
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import org.junit.Test
import org.junit.Assert.*
class AgencyUpgradeTest {
 private fun hero()=Hero("neutral","Neutral","D",Temperament.TEAM_PLAYER,Stats.all(1.0),emptySet(),0,0)
 private fun mission()=SeedDatabase.missions.first().copy(requirements=Stats.of(1,1,2,1,1),conditions=emptySet(),maxSlots=1,chain=null,cash=300)
 @Test fun purchasesAreAtomicCappedAndNeverSpendWithoutFunds(){
  val poor=CampaignEngine.initial().copy(cash=99)
  assertEquals(poor,AgencyEngine.buy(poor,"tech"));assertEquals(poor,AgencyEngine.buy(poor,"unknown"))
  var c=poor.copy(cash=850,headquartersLevel=5)
  repeat(3){c=AgencyEngine.buy(c,"tech")}
  assertEquals(0,c.cash);assertEquals(3,AgencyEngine.level(c.agencyLevels,"tech"));assertEquals(c,AgencyEngine.buy(c.copy(cash=500),"tech").copy(cash=0))
 }
 @Test fun purchasedStatsCanTurnARiskyMissionIntoAGuaranteedSuccess(){
  val h=hero();val m=mission();val before=DiceMath.forecast(listOf(h),m)
  val after=DiceMath.forecast(listOf(h),m,agency=mapOf("tech" to 1))
  assertFalse(before.guaranteed);assertTrue(after.guaranteed);assertEquals(2.0,after.team[StatAxis.INTELLECT],0.0)
  assertEquals(1.0,h.stats[StatAxis.INTELLECT],0.0)
  val all=RadarMath.effective(listOf(h),diceRules=true,agency=AgencyEngine.departments.associate{it.id to 2}).single()
  assertEquals(2.0,all[StatAxis.MIGHT],0.0);assertEquals(2.0,all[StatAxis.ENDURANCE],0.0)
  assertEquals(3.0,all[StatAxis.INTELLECT],0.0);assertEquals(3.0,all[StatAxis.CHARISMA],0.0);assertEquals(2.0,all[StatAxis.AGILITY],0.0)
 }
 @Test fun commandCentreImprovesActualRiskyChecks(){
  val m=mission().copy(requirements=Stats.all(5.0));val h=hero().copy(stats=Stats.all(4.0))
  val before=DiceMath.forecast(listOf(h),m);val after=DiceMath.forecast(listOf(h),m,agency=mapOf("negotiator" to 1))
  assertEquals(before.modifier+1,after.modifier);assertTrue(after.probability>before.probability)
  val d=DilemmaChoice("hack",StatAxis.INTELLECT,2.0)
  assertFalse(DiceMath.dilemma(listOf(hero()),m,d,"standard").second)
  assertTrue(DiceMath.dilemma(listOf(hero()),m,d,"standard",mapOf("tech" to 1)).second)
 }
 @Test fun transportAndRecoveryChangeLiveFlightDispatchAndRest(){
  val h=hero();val m=mission().copy(district=District.PORT)
  assertTrue(TravelMath.duration(listOf(h),m.district,mission=m,agency=mapOf("helicopters" to 2))<TravelMath.duration(listOf(h),m.district,mission=m))
  val s=ShiftState(listOf(h),listOf(Mission(m,0.0)),rulesVersion=3,agencyLevels=mapOf("recovery" to 3))
  val dispatch=ShiftSimulator.dispatch(s,m.id,listOf(h.id));assertEquals(9,dispatch.heroes.single().fatigue)
  val rest=ShiftSimulator.rest(s.copy(heroes=listOf(h.copy(fatigue=60))),h.id)
  assertEquals(31.5,rest.heroes.single().timer,1e-8)
 }
 @Test fun agencyIsSnapshottedAndLegacyBenefitsAreNotCountedTwice(){
  val c=CampaignEngine.initial().copy(cash=250,unlocks=setOf("tech","media","helicopters","negotiator"),hq="tech",dispatcher=setOf("helicopters","negotiator"))
  val s=ShiftSimulator.start(c)
  assertEquals("standard",s.hq);assertFalse("helicopters" in s.dispatcher);assertEquals(1,s.agencyLevels["media"])
  val upgraded=AgencyEngine.buy(c,"tech")
  assertEquals(1,s.agencyLevels["tech"]);assertEquals(2,ShiftSimulator.start(upgraded).agencyLevels["tech"])
  assertEquals(c.roster.map{it.stats},upgraded.roster.map{it.stats})
  assertEquals(s,Json.decodeFromString<ShiftState>(Json.encodeToString(s)))
 }
 @Test fun mediaAndProtectionAffectSettledMissionResults(){
  val h=hero();val m=Mission(mission(),0.0,MissionState.EXECUTING,squad=listOf(h.id),dilemmaChecked=true)
  val s=ShiftState(listOf(h),listOf(m),rulesVersion=3,agencyLevels=mapOf("media" to 1),pendingDice=DiceCheck(m.config.id,listOf(11),11,0,11))
  assertEquals(360,ShiftSimulator.resolveDice(s).cash)
  val failed=s.copy(agencyLevels=mapOf("negotiator" to 1),pendingDice=s.pendingDice!!.copy(face=2,faces=listOf(2)))
  assertEquals(70.0-m.config.safetyFail*.75,ShiftSimulator.resolveDice(failed).safety,1e-8)
 }
 @Test fun fundingIsEarnedOnceAndNeverRetroactivelyForOldReportsOrBosses(){
  val c=CampaignEngine.initial();val s=ShiftSimulator.start(c).copy(finished=true,successes=2,failures=0,cash=1500)
  assertEquals(0,AgencyEngine.funding(s));assertEquals(0,AgencyEngine.funding(s.copy(agencyFunding=false)))
  assertEquals(0,AgencyEngine.funding(s.copy(isBossEncounter=true)))
  val closed=CampaignEngine.evening(c,s);assertEquals(0,closed.alp);assertEquals(closed,CampaignEngine.evening(closed,s))
 }
}
