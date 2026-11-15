package com.capeops.engine
import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import org.junit.Test
import org.junit.Assert.*
class InterceptionRulesTest {
 @Test fun hiddenD20HasExactlyTenPercentInterceptFaces(){assertEquals(2,(1..20).count{InterceptionRules.intercepted(it)})}
 private fun journey(seed: Long): ShiftState {
  val h=SeedDatabase.heroes.first().copy(deployment=DeploymentState.EN_ROUTE)
  val m=Mission(SeedDatabase.missions.first(),0.0,MissionState.EN_ROUTE,remaining=5.4,flightDuration=10.0,squad=listOf(h.id),incomingSquad=listOf(h.id))
  return ShiftState(listOf(h),listOf(m),rulesVersion=3,day=3,random=seed)
 }
 @Test fun failedHiddenCheckCannotBeRepeatedEveryFrame(){
  val before=journey(0);val checked=ShiftSimulator.tick(before,.1)
  assertTrue(checked.missions[0].interceptionChecked);assertTrue(checked.missions.none{it.interception});assertNull(checked.assistantNotice)
  val later=ShiftSimulator.tick(checked,.1)
  assertEquals(checked.random,later.random);assertTrue(later.events.none{it.type==ShiftEventType.HERO_INTERCEPTED})
 }
 @Test fun previousInterceptionSuppressesFurtherJourneysThisShift(){
  val checked=ShiftSimulator.tick(journey(2000).copy(interceptionUsed=true),.1)
  assertNull(checked.assistantNotice);assertEquals(MissionState.EN_ROUTE,checked.missions[0].state);assertTrue(checked.missions.none{it.interception})
  assertEquals(0,checked.events.count{it.type==ShiftEventType.HERO_INTERCEPTED})
  assertTrue(checked.events.all{it.dice==null})
 }
}
