package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
@Composable fun ShiftScreen(s: ShiftState,day: Int,speed: Int,onSpeed:(Int)->Unit,onRest:(String)->Unit,onOpen:(String)->Unit,onMenu:()->Unit){
 Column(Modifier.fillMaxSize().background(Bg)){
 Column(Modifier.fillMaxWidth().weight(.08f).background(Panel).padding(horizontal=14.dp),verticalArrangement=Arrangement.Center){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("☰ CAPE / OPS • ДЕНЬ $day",color=Cyan,fontSize=12.sp,modifier=Modifier.clickable(onClick=onMenu).padding(vertical=3.dp));Text("$${s.cash}  /  ${s.reputation} REP",color=Color.White,style=Numbers)}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("${if(s.elapsed>=180)"ОВЕРТАЙМ" else if(s.elapsed>=155)"ЗАВЕРШЕНИЕ" else "СМЕНА"} ${clock((180-s.elapsed).coerceAtLeast(0.0))}",style=Numbers,color=Amber);Text("БЕЗОПАСНОСТЬ ${s.safety.toInt()}%",style=Numbers,color=Green);listOf(0,1,2).forEach{v->Text(if(v==0)"Ⅱ" else "${v}×",color=if(speed==v)Cyan else Color.Gray,modifier=Modifier.clickable{onSpeed(v)}.padding(horizontal=5.dp))}}
 }
 CityMapCanvas(s,onOpen,Modifier.fillMaxWidth().weight(.58f))
 Row(Modifier.fillMaxWidth().weight(.05f).background(Panel).padding(horizontal=12.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
 Text("ОЖИДАЮТ ${s.missions.count{it.spawnAt<=s.elapsed && it.state==MissionState.WAITING}}/4",style=Numbers.copy(fontSize=10.sp),color=Amber)
 Text("ОТРЯДЫ ${s.missions.count{it.state in listOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT)}}",style=Numbers.copy(fontSize=10.sp),color=Cyan)
 Text(if(s.waitFreezeRemaining>0)"❄ ${clock(s.waitFreezeRemaining)}" else if(speed==0)"ПАУЗА" else "ДИСПЕТЧЕРСКАЯ",color=if(s.waitFreezeRemaining>0)Cyan else Color.Gray,fontSize=10.sp)
 }
 HeroDock5Slots(s.heroes,onRest,Modifier.fillMaxWidth().weight(.29f))
 }
}
