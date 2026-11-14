package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.capeops.engine.model.*
@Composable fun HeroDock5Slots(heroes: List<Hero>,onRest:(String)->Unit,modifier:Modifier=Modifier) {
 Row(modifier.fillMaxWidth().background(Panel).padding(horizontal=5.dp,vertical=10.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)){
 repeat(5){i->val h=heroes.getOrNull(i)
 Column(Modifier.weight(1f).fillMaxHeight(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
 if(h==null){Text("—",color=Color.Gray);return@Column}
 HeroAvatar(h,56.dp)
 Text(h.name,color=Color.White,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
 Text(when(h.deployment){DeploymentState.READY->"ГОТОВ";DeploymentState.RESTING->"ОТДЫХ";DeploymentState.RETURNING->"НАЗАД";DeploymentState.EN_ROUTE->"В ПУТИ";else->"НА ТОЧКЕ"},color=if(h.deployment==DeploymentState.READY)Green else Amber,fontSize=9.sp)
 DualRadarChart(Stats.all(0.0),h.stats,null,null,Modifier.size(55.dp))
 Text(h.statuses.joinToString(" / "){when(it){HeroStatus.FATIGUED->"УСТАЛ";HeroStatus.INJURED->"ТРАВМА";HeroStatus.STRESSED->"СТРЕСС"}},color=Amber,fontSize=8.sp,maxLines=1)
 if(HeroStatus.FATIGUED in h.statuses && h.deployment==DeploymentState.READY)Text("Отдых ${if("perk_quick_recovery" in h.perks)"22.5" else "45"}с",color=Green,fontSize=10.sp,modifier=Modifier.clickable{onRest(h.id)}.padding(vertical=6.dp))
 }
 }
 }
}
