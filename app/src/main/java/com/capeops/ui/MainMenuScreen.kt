package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun MainMenuScreen(u: GameUi,vm: GameViewModel){
 var pendingMode by remember{mutableStateOf<Mode?>(null)}
 var license by remember{mutableStateOf(false)}
 val c=u.campaign
 Column(Modifier.fillMaxSize().opsBackdrop().verticalScroll(rememberScrollState()).padding(horizontal=22.dp,vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(13.dp)){
  Box(Modifier.fillMaxWidth().height(116.dp),contentAlignment=Alignment.Center){
   Canvas(Modifier.fillMaxSize()){
    val origin=Offset(size.width*.78f,size.height*.42f)
    repeat(4){i->drawCircle(Cyan.copy(alpha=.07f),size.height*(.25f+i*.18f),origin,style=androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))}
    drawLine(Cyan.copy(alpha=.08f),origin-Offset(0f,size.height),origin+Offset(0f,size.height),1.dp.toPx())
   }
   Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){
    Text("CAPE / OPS",color=Color(0xFF63F5DF),style=MaterialTheme.typography.displaySmall.copy(fontWeight=FontWeight.Light,shadow=Shadow(Cyan.copy(alpha=.8f),Offset.Zero,20f)))
    Text("ДИСПЕТЧЕРСКАЯ СЛУЖБА",color=PaperDark,fontSize=12.sp)
    Text("Соберите команду. Защитите город.",color=Paper,fontSize=13.sp)
   }
  }
  Column(Modifier.fillMaxWidth().shadow(5.dp,RoundedCornerShape(14.dp)).background(Brush.verticalGradient(listOf(Color(0xFF173E44),Bg)),RoundedCornerShape(14.dp)).border(1.5.dp,Frame,RoundedCornerShape(14.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
   Text("УСЛОВИЯ КАМПАНИИ",color=Paper,fontSize=12.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.CenterHorizontally))
   Text("Начните с трёх новичков и пустой кассы. Нанимайте героев, собирайте команду до пяти человек и открывайте районы за репутацию и победы над боссами.",color=PaperDark,fontSize=13.sp,lineHeight=18.sp)
   Column(Modifier.fillMaxWidth().border(1.dp,Cyan.copy(alpha=.35f),RoundedCornerShape(7.dp)).padding(11.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
    Text("▦  КОНТРАКТ: 14 ДНЕЙ",color=Paper,fontSize=16.sp)
    HorizontalDivider(color=Cyan.copy(alpha=.15f))
    Text("✦  250 REP ДЛЯ КОНТРАКТА",color=Paper,fontSize=15.sp)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("♟  ${c.active.size}/5 героев",color=PaperDark,fontSize=12.sp);Text("◇  $${c.cash}",color=Paper,fontSize=14.sp)}
   }
   TextButton(onClick={vm.screen("districts")},modifier=Modifier.align(Alignment.CenterHorizontally),contentPadding=PaddingValues(0.dp)){Text("ЛИГА ПУСТОТЫ • РАЙОНЫ →",fontSize=11.sp)}
  }
  val nextDay=if(u.shift?.finished==true && !u.bossFight && c.outcome==Outcome.PLAYING)c.day+1 else c.day
  Button(onClick=vm::continueCampaign,modifier=Modifier.fillMaxWidth().height(67.dp).shadow(12.dp,RoundedCornerShape(20.dp),ambientColor=Amber,spotColor=Amber),shape=RoundedCornerShape(20.dp),colors=ButtonDefaults.buttonColors(containerColor=Amber,contentColor=Ink)){
   Column(horizontalAlignment=Alignment.CenterHorizontally){Text(if(c.outcome==Outcome.PLAYING)"ПРОДОЛЖИТЬ" else "ИТОГИ КОНТРАКТА",fontSize=14.sp,fontWeight=FontWeight.Bold);Text("ДЕНЬ $nextDay",fontSize=23.sp,fontWeight=FontWeight.Black)}
  }
  OutlinedButton(onClick={if(CampaignEngine.hasProgress(c,u.shift!=null))pendingMode=Mode.CONTRACT else vm.newGame(Mode.CONTRACT)},modifier=Modifier.fillMaxWidth().height(44.dp)){Text("НОВЫЙ КОНТРАКТ",fontSize=13.sp)}
  OutlinedButton(onClick={if(CampaignEngine.hasProgress(c,u.shift!=null))pendingMode=Mode.ENDLESS else vm.newGame(Mode.ENDLESS)},enabled="endless" in c.unlocks,modifier=Modifier.fillMaxWidth().height(45.dp)){
   Column(horizontalAlignment=Alignment.CenterHorizontally){Text("${if("endless" !in c.unlocks)"🔒 " else ""}БЕСКОНЕЧНАЯ СМЕНА",fontSize=12.sp);if("endless" !in c.unlocks)Text("после победы в контракте",fontSize=9.sp)}
  }
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
   OutlinedButton(onClick=vm::openArchive,modifier=Modifier.weight(1f),contentPadding=PaddingValues(5.dp)){Text("АРХИВ (${c.archive.size})",fontSize=10.sp)}
   OutlinedButton(onClick={license=true},modifier=Modifier.weight(1.4f),contentPadding=PaddingValues(5.dp)){Text("ЛИЦЕНЗИЯ • ${c.alp} ALP",fontSize=10.sp)}
  }
 }
 if(license)AlertDialog(onDismissRequest={license=false},containerColor=Panel,title={Text("ЛИЦЕНЗИЯ • ${c.alp} ALP")},text={Column(Modifier.verticalScroll(rememberScrollState())){
  val labels=mapOf("tech" to "Техно-центр: +1 Интеллект","media" to "Медиа: +1 Харизма, +20% денег","helicopters" to "Вертолёты: −15% полёт","negotiator" to "Переговорщик: −25% штраф безопасности")
  BaseEngine.prices.forEach{(key,cost)->OutlinedButton(onClick={vm.campaign{BaseEngine.unlock(it,key)}},enabled=key !in c.unlocks && c.alp>=cost,modifier=Modifier.fillMaxWidth()){Text("${labels[key]} • ${if(key in c.unlocks)"ОТКРЫТО" else "$cost ALP"}",fontSize=11.sp)}}
  Text("ТИП ШТАБА",color=PaperDark,fontSize=12.sp)
  listOf("standard","tech","media").filter{it=="standard" || it in c.unlocks}.forEach{key->TextButton(onClick={vm.campaign{BaseEngine.hq(it,key)}}){Text((if(c.hq==key)"✓ " else "")+when(key){"tech"->"Техно-центр";"media"->"Медиа-агентство";else->"Стандартный участок"})}}
  listOf("helicopters","negotiator").filter{it in c.unlocks}.forEach{key->Row(verticalAlignment=Alignment.CenterVertically){Checkbox(key in c.dispatcher,{vm.campaign{BaseEngine.dispatcher(it,key)}});Text(labels[key]!!,color=Paper,fontSize=12.sp)}}
 }},confirmButton={TextButton(onClick={license=false}){Text("ЗАКРЫТЬ")}})
 if(pendingMode!=null)AlertDialog(onDismissRequest={pendingMode=null},title={Text(if(pendingMode==Mode.CONTRACT)"Начать новый контракт?" else "Начать бесконечную смену?")},text={Text("Текущий забег и его архив будут заменены. Лицензия агентства сохранится.")},confirmButton={TextButton(onClick={vm.newGame(pendingMode!!);pendingMode=null}){Text("НАЧАТЬ ЗАНОВО")}},dismissButton={TextButton(onClick={pendingMode=null}){Text("ОТМЕНА")}})
}
