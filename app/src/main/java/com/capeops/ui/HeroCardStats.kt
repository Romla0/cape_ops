package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun HeroCardStats(c: CampaignState,hero: Hero,onCampaign:(((CampaignState)->CampaignState)->Unit)?){
 val order=listOf(StatAxis.MIGHT,StatAxis.AGILITY,StatAxis.INTELLECT,StatAxis.CHARISMA,StatAxis.ENDURANCE)
 val labels=listOf("⚔ СИЛ", "➶ ЛОВ", "◈ ИНТ", "◉ ХАР", "⬟ СТО")
 BoxWithConstraints(Modifier.fillMaxWidth()){
 val graphSize=if(maxWidth<300.dp)128.dp else 150.dp
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
   order.chunked(2).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
    row.forEach{axis->val i=order.indexOf(axis)
     Row(Modifier.weight(1f).background(PaperDark.copy(alpha=.45f),RoundedCornerShape(3.dp)).padding(horizontal=3.dp,vertical=2.dp),verticalAlignment=Alignment.CenterVertically){
      Text(labels[i],color=Ink,fontSize=11.sp,fontWeight=FontWeight.Black,modifier=Modifier.weight(1f),maxLines=1)
      Text(decimal(hero.stats[axis]),color=Ink,fontSize=12.sp,fontWeight=FontWeight.Black,modifier=Modifier.background(Amber,RoundedCornerShape(3.dp)).padding(horizontal=3.dp,vertical=2.dp))
     }
    }
    if(row.size==1)Spacer(Modifier.weight(1f))
   }}
   Text("${if(hero.id in c.active)"НА СМЕНЕ" else "РЕЗЕРВ"} • СТР ${HeroMissionRules.stress(hero)}/3 • УСТ ${hero.fatigue}%",color=Paper,fontSize=9.sp,lineHeight=12.sp,fontWeight=FontWeight.Bold,modifier=Modifier.fillMaxWidth().background(Ink,RoundedCornerShape(5.dp)).padding(4.dp))
  }
  Box(Modifier.size(graphSize).background(Brush.radialGradient(listOf(Color(0xFF4A5554),Color(0xFF242B2D))),androidx.compose.foundation.shape.CircleShape).border(3.dp,Frame,androidx.compose.foundation.shape.CircleShape)){
   DualRadarChart(Stats.all(0.0),hero.stats,null,null,Modifier.fillMaxSize().padding(2.dp),paper=false)
  }
 }
 }
 if(onCampaign!=null && hero.statPoints>0){
  Text("РАЗВИТИЕ • ${hero.statPoints} очк.",color=Ink,fontSize=10.sp,fontWeight=FontWeight.Bold)
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
   order.forEachIndexed{i,axis->OutlinedButton(onClick={onCampaign{BaseEngine.stat(it,hero.id,axis)}},enabled=hero.stats[axis]<10,modifier=Modifier.weight(1f),contentPadding=PaddingValues(2.dp)){Text(labels[i].substringAfter(' ')+" +",color=Ink,fontSize=9.sp)}}
  }
 }
}
