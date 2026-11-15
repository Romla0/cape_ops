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
@Composable fun DiceRollDialog(s: ShiftState,onReroll:()->Unit,onAccept:()->Unit){
 val check=s.pendingDice?:return
 val rolling=check.presentationRemaining>1.5
 val outcome=DiceMath.outcome(check.face,check.modifier,check.dc)
 val color=when(outcome){DiceOutcome.CRITICAL_SUCCESS->Amber;DiceOutcome.CRITICAL_FAILURE->Red;DiceOutcome.SUCCESS->Green;else->Cyan}
 val transition=rememberInfiniteTransition(label="d20")
 val spin by transition.animateFloat(0f,360f,infiniteRepeatable(tween(700,easing=LinearEasing)),label="dice spin")
 Dialog(onDismissRequest={},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
  ImmersiveDialogChrome()
  Column(Modifier.fillMaxWidth().padding(20.dp).border(2.dp,color).background(Panel).padding(20.dp).verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)){
   Text(if(check.choiceIndex==null)"ПРОВЕРКА МИССИИ • d20" else "ПРОВЕРКА ДИЛЕММЫ • d20",color=Paper,fontSize=14.sp)
   Text(s.missions.firstOrNull{it.config.id==check.missionId}?.let{ShiftSimulator.config(it).title}?:"",color=PaperDark,fontSize=13.sp)
   Box(Modifier.size(112.dp).graphicsLayer{rotationZ=if(rolling)spin else 0f},contentAlignment=Alignment.Center){
    Canvas(Modifier.fillMaxSize()){
     val radius=size.minDimension*.46f
     val points=List(6){i->val angle=(-90+i*60)*kotlin.math.PI/180;center+androidx.compose.ui.geometry.Offset((kotlin.math.cos(angle)*radius).toFloat(),(kotlin.math.sin(angle)*radius).toFloat())}
     val path=androidx.compose.ui.graphics.Path().apply{points.forEachIndexed{i,q->if(i==0)moveTo(q.x,q.y)else lineTo(q.x,q.y)};close()}
     drawPath(path,color.copy(alpha=.12f));drawPath(path,color,style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
     for(i in 0..5){val inner=center+(points[i]-center)*.62f;drawLine(color.copy(alpha=.5f),points[i],inner,1.dp.toPx());drawLine(color.copy(alpha=.5f),inner,center+(points[(i+1)%6]-center)*.62f,1.dp.toPx())}
    }
    Text(if(rolling)((spin/18).toInt()%20+1).toString()else check.face.toString(),color=color,fontSize=42.sp)
   }
   if(!rolling){
    Text(outcome.label(),color=color,fontSize=19.sp)
    Text(if(check.automatic)"Подходящий перк: автоматический успех" else "${check.faces.joinToString(" / ")}  ${if(check.advantage>0)"• преимущество" else if(check.advantage<0)"• помеха" else ""}",color=PaperDark,fontSize=13.sp)
    Text("${check.face} ${if(check.modifier>=0)"+" else "−"} ${kotlin.math.abs(check.modifier)} = ${check.face+check.modifier} / DC ${check.dc}",color=Paper,fontSize=21.sp)
    Text("Запас: ${check.face+check.modifier-check.dc}",color=PaperDark,fontSize=12.sp)
    check.lines.forEach{Text(it,color=PaperDark,fontSize=12.sp,lineHeight=17.sp,modifier=Modifier.fillMaxWidth())}
    Button(onClick=onReroll,enabled=s.inspiration>0 && !check.rerolled && !check.automatic,modifier=Modifier.fillMaxWidth()){
     Text("Вдохновение • перебросить (${s.inspiration})")
    }
    Text("Последствия через ${"%.1f".format(java.util.Locale.US,check.presentationRemaining.coerceAtLeast(0.0))} с",color=PaperDark,fontSize=12.sp)
    TextButton(onClick=onAccept){Text("ПРИНЯТЬ РЕЗУЛЬТАТ")}
   }else Text("Бросок…",color=PaperDark)
  }
 }
}
