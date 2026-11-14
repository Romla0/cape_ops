package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.*
import com.capeops.engine.model.*
@Composable fun HeroDock5Slots(heroes: List<Hero>,onRest:(String)->Unit,modifier:Modifier=Modifier) {
 Row(modifier.fillMaxWidth().background(Panel).padding(horizontal=5.dp,vertical=10.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)){
 repeat(5){i->val h=heroes.getOrNull(i)
 Column(Modifier.weight(1f).fillMaxHeight(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
 if(h==null){Text("—",color=Color.Gray);return@Column}
 Text("${h.rank} • ${h.rarity.label()}",color=rarityColor(h.rarity),fontSize=8.sp,lineHeight=10.sp,maxLines=1)
 HeroAvatar(h,54.dp)
 Text(if(h.signatureUsed)"КД 1 СМЕНА" else "ϟ СИЛА ГОТОВА",color=if(h.signatureUsed)Color.Gray else rarityColor(h.rarity),fontSize=7.sp,lineHeight=10.sp)
 DockName(h.name)
 Text(when(h.deployment){DeploymentState.READY->"ГОТОВ";DeploymentState.RESTING->"ОТДЫХ";DeploymentState.RETURNING->"НАЗАД";DeploymentState.EN_ROUTE->"В ПУТИ";else->"НА ТОЧКЕ"},color=if(h.deployment==DeploymentState.READY)Green else Amber,fontSize=9.sp)
 DualRadarChart(Stats.all(0.0),h.stats,null,null,Modifier.size(40.dp))
 Text(h.statuses.joinToString(" / "){when(it){HeroStatus.FATIGUED->"УСТАЛ";HeroStatus.INJURED->"ТРАВМА";HeroStatus.STRESSED->"СТРЕСС"}},color=Amber,fontSize=8.sp,maxLines=1)
 if(HeroStatus.FATIGUED in h.statuses && h.deployment==DeploymentState.READY)Text("Отдых ${if("perk_quick_recovery" in h.perks)"22.5" else "45"}с",color=Green,fontSize=10.sp,modifier=Modifier.clickable{onRest(h.id)}.padding(vertical=6.dp))
 }
 }
 }
}

@Composable private fun DockName(name: String){
 val measurer=rememberTextMeasurer()
 val layout=remember(name,measurer){measurer.measure(AnnotatedString(name),style=TextStyle(fontSize=10.sp,color=Color.White),maxLines=1,softWrap=false)}
 Canvas(Modifier.fillMaxWidth().height(14.dp).semantics{contentDescription=name}){
 val sx=(size.width/layout.size.width.coerceAtLeast(1)).coerceAtMost(1f)
 withTransform({translate((size.width-layout.size.width*sx)/2,(size.height-layout.size.height)/2);scale(sx,1f,pivot=Offset.Zero)}){drawText(layout)}
 }
}
