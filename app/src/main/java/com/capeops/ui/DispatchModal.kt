package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun SquadSlotsRow(squad: List<Hero>,cap: Int,pairs: Map<String,Int>,onRemove:(String)->Unit) {
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
 repeat(5){i->Column(Modifier.weight(1f).height(90.dp).background(Bg,RoundedCornerShape(7.dp)).clickable(enabled=i<squad.size){onRemove(squad[i].id)},horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
 when{ i>=cap->Text("🔒\nЛИМИТ",color=Color.Gray,fontSize=9.sp)
 i<squad.size->{HeroAvatar(squad[i],52.dp);Text(squad[i].name.take(8),fontSize=8.sp,color=Color.White)}
 else->Text("+",color=Cyan,fontSize=24.sp)}
 }}
 }
 Canvas(Modifier.fillMaxWidth().height(18.dp)){
 for(i in squad.indices)for(j in i+1 until squad.size){
 val wins=pairs[pairKey(squad[i].id,squad[j].id)]?:0
 val a=androidx.compose.ui.geometry.Offset(size.width*(i+.5f)/5,size.height*.3f)
 val b=androidx.compose.ui.geometry.Offset(size.width*(j+.5f)/5,size.height*.3f)
 if(wins>=2){val path=androidx.compose.ui.graphics.Path().apply{moveTo(a.x,a.y);quadraticTo((a.x+b.x)/2,size.height*1.5f,b.x,b.y)};drawPath(path,Green,style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))}
 val temps=setOf(squad[i].temperament,squad[j].temperament)
 if(Temperament.SKEPTIC in temps && Temperament.BERSERKER in temps){val path=androidx.compose.ui.graphics.Path().apply{moveTo(a.x,a.y);lineTo((a.x+b.x)/2,size.height*.9f);lineTo((a.x+b.x)/2-5.dp.toPx(),0f);lineTo(b.x,b.y)};drawPath(path,Red,style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))}
 }
 }

}
@Composable fun DispatchModal(s: ShiftState,m: Mission,onDismiss:()->Unit,onDispatch:(List<String>)->Unit){
 var selected by remember(m.config.id){mutableStateOf(m.squad)}
 val squad=s.heroes.filter{it.id in selected};val config=ShiftSimulator.config(m)
 val radar=if(squad.isEmpty())null else RadarMath.calculate(squad,config,s.pairs,s.hq,m.dilemmaMod)
 Dialog(onDismissRequest=onDismiss){Surface(color=Panel,shape=RoundedCornerShape(20.dp)){
 Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){
 Text("ВЫЗОВ / ${m.config.tier} • ${m.config.type}",color=Amber,fontSize=11.sp)
 Text(m.config.title,color=Color.White,style=MaterialTheme.typography.titleLarge)
 Text("Этап ${m.stage} • ${clock(m.remaining)} • $${m.config.cash}",color=Color.Gray,style=Numbers)
 DualRadarChart(config.requirements,radar?.team?:Stats.all(0.0),radar?.percent?:0,config.critical,Modifier.fillMaxWidth().height(205.dp))
 Text("СИЛ • ЛОВ • ИНТ • ХАР • СТО",color=Color.Gray,fontSize=10.sp)
 if(radar?.criticalDeficit==true)Text("Критический недобор: ${config.critical.label()} (кап 70%)",color=Red,fontSize=11.sp)
 SquadSlotsRow(squad,m.config.maxSlots,s.pairs){if(it !in m.squad)selected=selected-it}
 Text("ВЫБРАТЬ ГЕРОЕВ",color=Color.Gray,fontSize=10.sp)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){s.heroes.forEach{h->Column(Modifier.clickable(enabled=h.deployment==DeploymentState.READY){selected=if(h.id in selected)selected-h.id else if(selected.size<m.config.maxSlots)selected+h.id else selected},horizontalAlignment=Alignment.CenterHorizontally){HeroAvatar(h,40.dp);Text(if(h.id in selected)"✓" else if(h.deployment!=DeploymentState.READY)"—" else "+",color=if(h.id in selected)Green else Cyan)}}}
 if(squad.isNotEmpty())Text("Полёт ${clock(TravelMath.duration(squad,m.config.district,s.hq,s.dispatcher))} • Синергия +${radar?.let{RadarMath.synergy(squad,s.pairs)}?:0}",style=Numbers,color=Green)
 Button(onClick={onDispatch(selected)},enabled=selected.isNotEmpty(),colors=ButtonDefaults.buttonColors(containerColor=Amber),modifier=Modifier.fillMaxWidth()){Text("ОТПРАВИТЬ ОТРЯД",color=Bg,fontSize=12.sp)}
 TextButton(onClick=onDismiss,modifier=Modifier.align(Alignment.CenterHorizontally)){Text("НАЗАД",color=Color.Gray)}
 }
 }}
}
