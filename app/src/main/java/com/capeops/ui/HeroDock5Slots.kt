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
        Text(if(h.signatureUsed)"СИЛА: КД" else "ϟ СИЛА ГОТОВА",color=if(h.signatureUsed)Frame else Cyan,fontSize=7.sp,lineHeight=9.sp,maxLines=1)
        if(HeroStatus.FATIGUED in h.statuses && h.deployment==DeploymentState.READY)Text("ОТДЫХ ↗",Modifier.clickable{onRest(h.id)}.padding(vertical=3.dp),color=Amber,fontSize=8.sp)
        else Text(if(h.statuses.isEmpty())if(h.deployment==DeploymentState.READY)"НА СВЯЗИ" else "НА ЗАДАНИИ" else h.statuses.joinToString(" / "){when(it){HeroStatus.FATIGUED->"УСТАЛ";HeroStatus.INJURED->"ТРАВМА";HeroStatus.STRESSED->"СТРЕСС"}},color=if(h.statuses.isEmpty())Frame else Amber,fontSize=7.sp,lineHeight=9.sp,maxLines=1)
        }
      }
    }
 }
 }
}
