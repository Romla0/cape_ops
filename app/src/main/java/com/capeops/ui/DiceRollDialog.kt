package com.capeops.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import com.capeops.engine.*
import com.capeops.engine.model.*

fun DiceOutcome.label()=when(this){
 DiceOutcome.CRITICAL_SUCCESS->"КРИТИЧЕСКИЙ УСПЕХ"
 DiceOutcome.SUCCESS->"УСПЕХ"
 DiceOutcome.PARTIAL_SUCCESS->"ЧАСТИЧНЫЙ УСПЕХ"
 DiceOutcome.FAILURE->"ПРОВАЛ"
 DiceOutcome.CRITICAL_FAILURE->"КРИТИЧЕСКИЙ ПРОВАЛ"
}
/** Only the outcome is visible. The saved check is expanded in shift statistics. */
@Composable fun DiceRollDialog(s: ShiftState,onReroll:()->Unit,onAccept:()->Unit){
 val check=s.pendingDice?:return
 val outcome=DiceMath.result(check)
 val color=when(outcome){DiceOutcome.CRITICAL_SUCCESS->Amber;DiceOutcome.CRITICAL_FAILURE->Red;DiceOutcome.SUCCESS->Green;else->Cyan}
 AlertDialog(onDismissRequest={},containerColor=Panel,
  title={Text(outcome.label(),color=color,fontSize=22.sp)},
  text={Text(s.missions.firstOrNull{it.config.id==check.missionId}?.let{ShiftSimulator.config(it).title}?:"",color=Paper)},
  confirmButton={Button(onClick=onAccept,colors=ButtonDefaults.buttonColors(containerColor=color,contentColor=Bg)){Text("ПОНЯТНО")}})
}
