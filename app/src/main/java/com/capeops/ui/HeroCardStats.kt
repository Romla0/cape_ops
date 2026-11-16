package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun HeroCardStats(c: CampaignState,hero: Hero,onCampaign:(((CampaignState)->CampaignState)->Unit)?){
 var resetting by remember(hero.id){mutableStateOf(false)}
 val labels=listOf("Сила","Ловкость","Интеллект","Харизма","Стойкость")
 Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)){
  Text("ХАРАКТЕРИСТИКИ · очков: ${hero.statPoints}",color=Ink,fontSize=11.sp,fontWeight=FontWeight.Bold,modifier=Modifier.height(18.dp))
  StatAxis.entries.forEachIndexed{i,axis->
   val available=onCampaign!=null && hero.statPoints>0 && hero.stats[axis]<10
   Row(Modifier.fillMaxWidth().height(48.dp).background(PaperDark.copy(alpha=.3f),RoundedCornerShape(7.dp)).padding(start=10.dp,end=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
    Text(labels[i],color=Ink,fontSize=13.sp,modifier=Modifier.weight(1f))
    Text(decimal(hero.stats[axis]),color=Ink,fontSize=15.sp,fontWeight=FontWeight.Bold,modifier=Modifier.width(32.dp))
    Button(onClick={onCampaign?.invoke{BaseEngine.stat(it,hero.id,axis)}},enabled=available,modifier=Modifier.size(44.dp),shape=RoundedCornerShape(9.dp),contentPadding=PaddingValues(0.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF1C9761),contentColor=Color.White,disabledContainerColor=Color(0xFF1C9761).copy(alpha=.22f),disabledContentColor=Ink.copy(alpha=.4f))){Text("+",fontSize=25.sp)}
   }
  }
  if(onCampaign!=null)OutlinedButton(onClick={resetting=true},enabled=RespecEngine.spent(hero)>0 && c.cash>=RespecEngine.price(hero),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text("Перераспределить · $${RespecEngine.price(hero)}",color=Ink,fontSize=12.sp)}
 }
 if(resetting)AlertDialog(onDismissRequest={resetting=false},title={Text("Перераспределить героя?")},text={Text("Уровень и опыт сохранятся. Потраченные очки характеристик и навыков вернутся. Стоимость: $${RespecEngine.price(hero)}.")},confirmButton={TextButton(onClick={onCampaign?.invoke{RespecEngine.reset(it,hero.id)};resetting=false}){Text("СБРОСИТЬ ЗА ДЕНЬГИ")}},dismissButton={TextButton(onClick={resetting=false}){Text("ОТМЕНА")}})
}
