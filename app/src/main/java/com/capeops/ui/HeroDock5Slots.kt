package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
@Composable fun HeroDock5Slots(heroes: List<Hero>,onRest:(String)->Unit,modifier:Modifier=Modifier,onInspect:(String)->Unit={}){
 BoxWithConstraints(modifier){
 val wide=maxWidth>600.dp
 Row(Modifier.fillMaxSize().background(Bg).padding(6.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)){
    repeat(5){i->val h=heroes.getOrNull(i)
      Column(Modifier.weight(1f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(3.dp)){
        if(h==null){Box(Modifier.fillMaxSize().border(1.dp,Frame));return@Column}
        HeroFileCard(h,Modifier.fillMaxWidth().weight(1f),onClick={onInspect(h.id)})
        if(!wide){
        Text(if(h.signatureUsed)"ϟ КД" else "ϟ ГОТОВА",color=if(h.signatureUsed)Frame else Cyan,fontSize=12.sp,lineHeight=14.sp,maxLines=1)
        if(HeroStatus.FATIGUED in h.statuses && h.deployment==DeploymentState.READY)Text("ОТДЫХ ↗",Modifier.clickable{onRest(h.id)}.padding(vertical=3.dp),color=Amber,fontSize=12.sp)
        else Text(when{HeroStatus.INJURED in h.statuses->"ТРАВМА";h.deployment==DeploymentState.RESTING->"ОТДЫХ";h.deployment==DeploymentState.EN_ROUTE->"В ПУТИ";h.deployment==DeploymentState.RETURNING->"НАЗАД";h.deployment==DeploymentState.EXECUTING->"НА ЗАДАНИИ";h.deployment==DeploymentState.BENCHED->"РЕЗЕРВ";HeroStatus.STRESSED in h.statuses->"СТРЕСС";else->"НА СВЯЗИ"},color=if(h.statuses.isEmpty())PaperDark else Amber,fontSize=12.sp,lineHeight=14.sp,maxLines=2)
        }
      }
    }
 }
 }
}
