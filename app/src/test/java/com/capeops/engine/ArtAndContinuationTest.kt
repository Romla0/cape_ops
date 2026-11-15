package com.capeops.engine
import com.capeops.engine.model.*
import org.junit.Assert.*
import org.junit.Test
class ArtAndContinuationTest {
 @Test fun totalInjuryAndDebtCanRecoverWithoutAReset(){
  val original=CampaignEngine.initial().copy(cash=-500)
  assertEquals(original,BaseEngine.recoveryDay(original))
  val hurt=original.copy(roster=original.roster.map{it.copy(statuses=setOf(HeroStatus.INJURED),fatigue=90)})
  val rested=BaseEngine.recoveryDay(hurt)
  assertEquals(hurt.day+1,rested.day);assertEquals(hurt.cash,rested.cash);assertEquals(hurt.roster.map{it.xp},rested.roster.map{it.xp});assertTrue(rested.roster.all{HeroStatus.INJURED !in it.statuses && it.fatigue==0})
 }

 @Test fun badDaysAndEmptySafetyNeverEndContractEarly(){
  var c=CampaignEngine.initial()
  repeat(6){
   val s=ShiftSimulator.start(c).copy(finished=true,cash=-1000,safety=0.0,successes=0,failures=4)
   c=CampaignEngine.evening(c,s)
   assertEquals(Outcome.PLAYING,c.outcome)
   c=CampaignEngine.next(c)
  }
  assertEquals(6,c.debtDays)
 }
 @Test fun milestonePaysOnceAndTheCampaignContinuesAfterFourteenDays(){
  val c=CampaignEngine.initial().copy(day=14)
  val s=ShiftSimulator.start(c).copy(finished=true,cash=-1000,reputation=0,successes=0)
  assertEquals(Outcome.PLAYING,CampaignEngine.evening(c,s).outcome)
  val reached=CampaignEngine.evening(c,s.copy(reputation=300));assertEquals(Outcome.PLAYING,reached.outcome);assertEquals(0,reached.alp);assertEquals(14,reached.milestoneDay)
  val next=CampaignEngine.next(reached);val after=CampaignEngine.evening(next,ShiftSimulator.start(next).copy(finished=true,reputation=300,successes=0));assertEquals(15,after.day);assertEquals(0,after.alp);assertEquals(Outcome.PLAYING,after.outcome)
 }
 @Test fun legacyEarlyDefeatResumesWithoutChangingEarnedProgress(){
  val old=CampaignEngine.initial().copy(day=4,cash=-600,alp=77,reputation=55,outcome=Outcome.DEFEAT)
  assertEquals(old.copy(outcome=Outcome.PLAYING),CampaignEngine.continueAfterLegacyEarlyDefeat(old))
  val final=old.copy(day=14);assertEquals(final.copy(outcome=Outcome.PLAYING),CampaignEngine.continueAfterLegacyEarlyDefeat(final))
 }
 @Test fun fourOutcomePicturesReflectCompletedWorkWithoutChangingDice(){
  val m=ShiftSimulator.start(CampaignEngine.initial()).missions.first()
  assertEquals(OutcomePresentation.SUCCESS,OutcomePresentation.of(m,DiceOutcome.SUCCESS))
  assertEquals(OutcomePresentation.SUCCESS,OutcomePresentation.of(m,DiceOutcome.CRITICAL_SUCCESS))
  assertEquals(OutcomePresentation.PARTIAL_SUCCESS,OutcomePresentation.of(m,DiceOutcome.PARTIAL_SUCCESS))
  assertEquals(OutcomePresentation.FAILURE,OutcomePresentation.of(m,DiceOutcome.FAILURE))
  assertEquals(OutcomePresentation.PARTIAL_FAILURE,OutcomePresentation.of(m.copy(stage=2),DiceOutcome.FAILURE))
  assertEquals(OutcomePresentation.PARTIAL_FAILURE,OutcomePresentation.of(m,DiceOutcome.FAILURE,dilemma=true))
 }
}
