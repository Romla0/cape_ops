package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.capeops.data.EventStories
import com.capeops.engine.model.*
@Composable fun eventArtResource(m: Mission,outcome: DiceOutcome?=null,dilemma: String?=null): Int {
 val context=LocalContext.current
 val base=when(m.config.id){"tutorial_01"->"event_warehouse_patrol";"tutorial_02"->"event_short_circuit";"demo_sand_01"->"event_collapsed_walkway";else->EventStories.get(m)?.let{"event_"+it.key}}
 val kind=when(outcome){DiceOutcome.SUCCESS,DiceOutcome.CRITICAL_SUCCESS->"success";DiceOutcome.PARTIAL_SUCCESS->"partial";DiceOutcome.FAILURE,DiceOutcome.CRITICAL_FAILURE->"failure";else->null}
 return remember(m.config.title,m.config.boss?.id,m.stage,kind,dilemma){
  val names=buildList{
   if(dilemma!=null)add(dilemma)
   if(m.config.boss!=null)add("arena_"+m.config.boss.id.removePrefix("league_")+"_stage${m.stage}")
   if(base!=null){
    if(kind!=null && m.stage==2)add(base+"_stage2_"+kind)
    if(kind!=null)add(base+"_"+kind)
    if(m.stage==2)add(base+"_stage2")
    add(base)
   }
  }
  names.firstNotNullOfOrNull{name->context.resources.getIdentifier(name,"drawable",context.packageName).takeIf{it!=0}}?:0
 }
}
