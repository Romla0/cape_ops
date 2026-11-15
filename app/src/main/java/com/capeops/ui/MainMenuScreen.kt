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
 var cheats by remember{mutableStateOf(false)}
 var endlessHint by remember{mutableStateOf(false)}
 var menu by remember{mutableStateOf(false)}
 var pendingMode by remember{mutableStateOf<Mode?>(null)}
 val progressed=CampaignEngine.hasProgress(c,u.shift!=null)
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).verticalScroll(rememberScrollState()).padding(horizontal=18.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  Surface(color=Panel,shape=RoundedCornerShape(14.dp)){
   Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
     Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
      Text("ТЕКУЩАЯ КАМПАНИЯ",fontFamily=condensedFont(),color=Paper,fontSize=18.sp,fontWeight=FontWeight.Bold)
      Text(if(c.mode==Mode.ENDLESS)"Бесконечная смена" else "День ${c.day} · без ограничения",color=Cyan,fontSize=14.sp,fontWeight=FontWeight.Bold)
     }
     Box{
      OperationsMenuToggle(menu){menu=!menu}
      OperationsMenu(menu,c.archive.size,{menu=false},{destination->when(destination){"cheats"->if(BuildConfig.ENABLE_CHEATS)cheats=true;"archive"->vm.openArchive();"reset"->pendingMode=Mode.CONTRACT;"endless"->if(progressed)pendingMode=Mode.ENDLESS else vm.newGame(Mode.ENDLESS);"endless_locked"->endlessHint=true;else->vm.screen(destination)}},endless="endless" in c.unlocks)
     }
    }
    Text(when(c.outcome){Outcome.VICTORY->"Контракт выполнен";Outcome.DEFEAT->"КОНТРАКТ ПРОВАЛЕН";else->if(u.shift?.finished==false)"Смена в работе"else if(u.shift?.finished==true)"Готовы к следующему дню"else "Команда ждёт приказа"},color=PaperDark,fontSize=13.sp)
    LinearProgressIndicator(progress={(c.reputation/BossFlow.requiredRep(c).toFloat()).coerceIn(0f,1f)},color=Cyan,trackColor=Bg,modifier=Modifier.fillMaxWidth().height(4.dp))
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(if(c.defeatedDistrictBosses.size==9)"Город под защитой"else"Следующий бой: ${BossFlow.requiredRep(c)} REP",color=PaperDark,fontSize=12.sp);Text("Команда ${c.active.size}/5",color=Paper,fontSize=12.sp)}
   }
  }
  LeagueBanner(c,{vm.screen("districts")})

 }
 if(cheats && BuildConfig.ENABLE_CHEATS)CheatsDialog(u,vm){cheats=false}
 if(endlessHint)AlertDialog(onDismissRequest={endlessHint=false},containerColor=Panel,title={Text("Бесконечная смена")},text={Text("Достигните 250 REP, чтобы открыть этот режим. Текущая кампания уже продолжается без ограничения дней.")},confirmButton={TextButton(onClick={endlessHint=false}){Text("ПОНЯТНО")}})
 if(pendingMode!=null)AlertDialog(onDismissRequest={pendingMode=null},containerColor=Panel,title={Text(if(pendingMode==Mode.CONTRACT)"Сбросить текущий прогресс?"else"Начать бесконечную смену?")},text={Text("Все герои, опыт, деньги, репутация, улучшения агентства, уровень штаба и архив текущей игры будут сброшены. Начнёте с трёх героев первого уровня.")},confirmButton={TextButton(onClick={vm.newGame(pendingMode!!);pendingMode=null}){Text("НАЧАТЬ ЗАНОВО")}},dismissButton={TextButton(onClick={pendingMode=null}){Text("ОТМЕНА")}})
}
