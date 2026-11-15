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
 val c=u.campaign
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).verticalScroll(rememberScrollState()).padding(horizontal=22.dp,vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(13.dp)){
  Box(Modifier.fillMaxWidth().height(116.dp),contentAlignment=Alignment.Center){
   QuestShortcut({vm.screen("quests")},Modifier.align(Alignment.TopEnd))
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
  OutlinedButton(onClick={if(CampaignEngine.hasProgress(c,u.shift!=null))pendingMode=Mode.CONTRACT else {vm.newGame(Mode.CONTRACT);vm.screen("morning")}},modifier=Modifier.fillMaxWidth().height(44.dp)){Text(if(CampaignEngine.hasProgress(c,u.shift!=null))"СБРОСИТЬ ПРОГРЕСС" else "НОВАЯ ИГРА",fontSize=13.sp)}
  OutlinedButton(onClick={if(CampaignEngine.hasProgress(c,u.shift!=null))pendingMode=Mode.ENDLESS else vm.newGame(Mode.ENDLESS)},enabled="endless" in c.unlocks,modifier=Modifier.fillMaxWidth().height(45.dp)){
   Column(horizontalAlignment=Alignment.CenterHorizontally){Text("${if("endless" !in c.unlocks)"🔒 " else ""}БЕСКОНЕЧНАЯ СМЕНА",fontSize=12.sp);if("endless" !in c.unlocks)Text("после победы в контракте",fontSize=9.sp)}
  }
  OutlinedButton(onClick=vm::openArchive,modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(6.dp)){Text("АРХИВ КАМПАНИИ (${c.archive.size})",fontSize=11.sp)}

 }
 if(pendingMode!=null)AlertDialog(onDismissRequest={pendingMode=null},title={Text(if(pendingMode==Mode.CONTRACT)"Сбросить текущий прогресс?" else "Начать бесконечную смену?")},text={Text("Текущий забег и его архив будут заменены. Очки лицензии и купленные улучшения агентства сохранятся.")},confirmButton={TextButton(onClick={vm.newGame(pendingMode!!);pendingMode=null}){Text("СБРОСИТЬ")}},dismissButton={TextButton(onClick={pendingMode=null}){Text("ОТМЕНА")}})
}
