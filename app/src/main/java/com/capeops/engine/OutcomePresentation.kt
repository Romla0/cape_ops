package com.capeops.engine
import com.capeops.engine.model.*
enum class OutcomePresentation(val art: String){
 SUCCESS("outcome_success"),FAILURE("outcome_failure"),PARTIAL_SUCCESS("outcome_partial_success"),PARTIAL_FAILURE("outcome_partial_failure");
 companion object {
  /** A failed second stage or dilemma retains completed work; no reward or dice rules change. */
  fun of(m: Mission,outcome: DiceOutcome,dilemma: Boolean=false)=when(outcome){
   DiceOutcome.SUCCESS,DiceOutcome.CRITICAL_SUCCESS->SUCCESS
   DiceOutcome.PARTIAL_SUCCESS->PARTIAL_SUCCESS
   DiceOutcome.FAILURE,DiceOutcome.CRITICAL_FAILURE->if(m.stage>1 || dilemma)PARTIAL_FAILURE else FAILURE
  }
 }
}
