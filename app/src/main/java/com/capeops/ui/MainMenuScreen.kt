package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun MainMenuScreen(u: GameUi,vm: GameViewModel){
 val c=u.campaign
 var menu by remember{mutableStateOf(false)}
 var pendingMode by remember{mutableStateOf<Mode?>(null)}
 val progressed=CampaignEngine.hasProgress(c,u.shift!=null)
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).verticalScroll(rememberScrollState()).padding(horizontal=18.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
   Column{
    Text("CAPE / OPS",color=Cyan,fontSize=34.sp,fontWeight=FontWeight.Light,letterSpacing=1.sp)
    Text("ДИСПЕТЧЕРСКАЯ СЛУЖБА",color=PaperDark,fontSize=10.sp,letterSpacing=1.sp)
   }
   Box{
    IconButton(onClick={menu=true},modifier=Modifier.size(48.dp).background(Panel,RoundedCornerShape(12.dp))){Text("☰",color=Paper,fontSize=23.sp)}
    DropdownMenu(expanded=menu,onDismissRequest={menu=false}){
     DropdownMenuItem(text={Text("Лига Пустоты · Боссы")},onClick={menu=false;vm.screen("districts")})
     DropdownMenuItem(text={Text("Квесты")},onClick={menu=false;vm.screen("quests")})
     DropdownMenuItem(text={Text("Архив кампании (${c.archive.size})")},onClick={menu=false;vm.openArchive()})
    }
   }
  }
  Surface(color=Panel,shape=RoundedCornerShape(14.dp)){
   Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
     Text("ТЕКУЩИЙ КОНТРАКТ",fontFamily=condensedFont(),color=Paper,fontSize=18.sp,fontWeight=FontWeight.Bold)
     Text(if(c.mode==Mode.ENDLESS)"∞" else "${c.day} / 14",color=Cyan,fontSize=19.sp,fontWeight=FontWeight.Bold)
    }
    Text(when(c.outcome){Outcome.VICTORY->"Контракт выполнен";Outcome.DEFEAT->"КОНТРАКТ ПРОВАЛЕН";else->if(u.shift?.finished==false)"Смена в работе"else if(u.shift?.finished==true)"Готовы к следующему дню"else "Команда ждёт приказа"},color=PaperDark,fontSize=13.sp)
    LinearProgressIndicator(progress={if(c.mode==Mode.ENDLESS)0f else ((c.day-1)/14f).coerceIn(0f,1f)},color=Cyan,trackColor=Bg,modifier=Modifier.fillMaxWidth().height(4.dp))
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("Цель: 250 REP",color=PaperDark,fontSize=12.sp);Text("Команда ${c.active.size}/5",color=Paper,fontSize=12.sp)}
   }
  }
  Surface(onClick={vm.screen("agency")},shape=RoundedCornerShape(14.dp),color=Panel){HeadquartersScene(AgencyEngine.hqLevel(c),Modifier.fillMaxWidth().height(145.dp))}
  if(u.shift?.finished==true && c.outcome==Outcome.PLAYING)DevelopmentPreview(c,vm::screen)
  Text("РЕЖИМЫ",color=PaperDark,fontFamily=condensedFont(),fontSize=13.sp,letterSpacing=1.sp)
  if(c.outcome==Outcome.PLAYING)Surface(onClick={if(progressed)pendingMode=Mode.CONTRACT else {vm.newGame(Mode.CONTRACT);vm.screen("morning")}},shape=RoundedCornerShape(12.dp),color=Amber.copy(alpha=.11f),border=BorderStroke(1.dp,Amber.copy(alpha=.25f))){
   Row(Modifier.fillMaxWidth().heightIn(min=54.dp).padding(horizontal=14.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text(if(progressed)"Сбросить прогресс"else"Новая игра",color=Paper,fontSize=15.sp,fontWeight=FontWeight.Bold);Text("›",color=Amber,fontSize=26.sp)}
  }
  val endless="endless" in c.unlocks
  Surface(onClick={if(progressed)pendingMode=Mode.ENDLESS else vm.newGame(Mode.ENDLESS)},enabled=endless,color=Panel,shape=RoundedCornerShape(12.dp)){
   Row(Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
    Text(if(endless)"∞"else"⌑",color=if(endless)Cyan else PaperDark.copy(alpha=.45f),fontSize=25.sp)
    Column{Text("Бесконечная смена",color=if(endless)Paper else PaperDark.copy(alpha=.55f),fontSize=15.sp,fontWeight=FontWeight.Bold);if(!endless)Text("Откроется после победы в контракте",color=PaperDark.copy(alpha=.5f),fontSize=11.sp)}
   }
  }
 }
 if(pendingMode!=null)AlertDialog(onDismissRequest={pendingMode=null},containerColor=Panel,title={Text(if(pendingMode==Mode.CONTRACT)"Сбросить текущий прогресс?"else"Начать бесконечную смену?")},text={Text("Текущий забег и его архив будут заменены. Лицензия, отделы и уровень штаб-квартиры сохранятся.")},confirmButton={TextButton(onClick={vm.newGame(pendingMode!!);pendingMode=null}){Text("НАЧАТЬ ЗАНОВО")}},dismissButton={TextButton(onClick={pendingMode=null}){Text("ОТМЕНА")}})
}
