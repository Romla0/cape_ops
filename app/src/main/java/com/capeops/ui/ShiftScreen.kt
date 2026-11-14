package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
@Composable fun ShiftScreen(s: ShiftState,day: Int,speed: Int,onSpeed:(Int)->Unit,onRest:(String)->Unit,onOpen:(String)->Unit,onMenu:()->Unit,onHero:(String)->Unit={}){
 BoxWithConstraints(Modifier.fillMaxSize().opsBackdrop().padding(8.dp)){
 val wide=maxWidth>maxHeight
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(4.dp)){
 Row(Modifier.fillMaxWidth().heightIn(min=32.dp).border(1.dp,Frame).background(Panel).padding(horizontal=8.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   Column(Modifier.clickable(onClick=onMenu).padding(vertical=3.dp)){
      Text("CAPE / OPS",color=Paper,fontWeight=FontWeight.Black,fontSize=if(wide)16.sp else 13.sp)
      Text("☰ СЕТЬ АГЕНТСТВА • ДЕНЬ $day",color=Cyan,fontSize=7.sp)
   }
   Column{Text("$${s.cash}  /  ${s.reputation} REP",color=Paper,style=Numbers.copy(fontSize=10.sp));Text("${if(s.elapsed>=180)"ОВЕРТАЙМ" else "ДО КОНЦА"} ${clock((180-s.elapsed).coerceAtLeast(0.0))}",color=Frame,style=Numbers.copy(fontSize=8.sp))}
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)){
      Text("${s.safety.toInt()}%",color=if(s.safety<30)Red else Cyan,style=Numbers.copy(fontSize=11.sp))
      listOf(0,1,2).forEach{v->Text(if(v==0)"Ⅱ" else "${v}×",color=if(speed==v)Ink else Paper,modifier=Modifier.background(if(speed==v)PaperDark else Panel).clickable{onSpeed(v)}.padding(horizontal=7.dp,vertical=5.dp),fontSize=10.sp)}
   }
 }
 Box(Modifier.fillMaxWidth().weight(1f).border(1.dp,Frame)){
    CityMapCanvas(s,onOpen,Modifier.fillMaxSize())
    Text("ДИСПЕТЧЕРСКАЯ / ТАКТИЧЕСКАЯ СЕТЬ",Modifier.align(Alignment.TopStart).background(Panel.copy(alpha=.85f)).padding(5.dp),color=Cyan,fontSize=7.sp)
    Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Bg.copy(alpha=.85f)).padding(5.dp),horizontalArrangement=Arrangement.SpaceBetween){
       Text("ОЖИДАЮТ ${s.missions.count{it.spawnAt<=s.elapsed && it.state==MissionState.WAITING}}/4",color=Amber,fontSize=8.sp)
       Text("ОТРЯДЫ ${s.missions.count{it.state in listOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT)}}",color=Cyan,fontSize=8.sp)
       Text(if(s.waitFreezeRemaining>0)"ПЕРЕХВАТ ${clock(s.waitFreezeRemaining)}" else if(speed==0)"ПАУЗА" else "СЕТЬ АКТИВНА",color=Frame,fontSize=8.sp)
    }
 }
 HeroDock5Slots(s.heroes,onRest,Modifier.fillMaxWidth().height(if(wide)88.dp else 166.dp),onInspect=onHero)
 }
 }
}
