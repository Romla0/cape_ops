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
import com.capeops.*
import com.capeops.engine.*
import com.capeops.engine.model.*
private fun money(v: Int)=(if(v<0)"−" else "")+"$"+kotlin.math.abs(v.toLong())
private fun signed(v: Int)=(if(v>0)"+" else if(v<0)"−" else "")+kotlin.math.abs(v.toLong())
@Composable private fun ReportLine(label: String,value: String,color: Color=Paper){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically){
  Text(label,color=PaperDark,fontSize=14.sp,lineHeight=19.sp,modifier=Modifier.weight(1f))
  Text(value,color=color,fontSize=16.sp,fontWeight=FontWeight.Medium)
 }
}
@Composable fun EveningReportScreen(u: GameUi,vm: GameViewModel){
    var reset by remember{mutableStateOf(false)}
    val s=u.shift?:return
    val c=u.campaign.archive.find{it.day==u.campaign.day && it.mode==u.campaign.mode}?.let{ArchiveMath.view(it).copy(outcome=u.campaign.outcome)}?:u.campaign
    if(u.campaign.isDemo && u.campaign.day==0){TutorialDoneScreen{vm.playGame()};return}
    if(c.outcome==Outcome.DEFEAT){
     Column(Modifier.fillMaxSize().background(Bg).padding(24.dp),verticalArrangement=Arrangement.spacedBy(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
      Spacer(Modifier.weight(1f));Text("ПОРАЖЕНИЕ",color=Red,fontSize=30.sp,fontWeight=FontWeight.Bold)
      Text("Вы досрочно завершили три смены. Агентство прекращает работу в этом забеге.",color=Paper,fontSize=17.sp,lineHeight=24.sp)
      Button(onClick={reset=true},modifier=Modifier.fillMaxWidth().heightIn(min=54.dp),shape=RoundedCornerShape(14.dp)){Text("Новая игра")}
      TextButton(onClick={vm.screen("menu")}){Text("В меню",color=PaperDark)};Spacer(Modifier.weight(1f))
     }
     if(reset)AlertDialog(onDismissRequest={reset=false},title={Text("Начать новую игру?")},text={Text("Герои, опыт, агентство и текущий архив будут сброшены.")},confirmButton={TextButton(onClick={reset=false;vm.newGame(Mode.CONTRACT)}){Text("НОВАЯ ИГРА")}},dismissButton={TextButton(onClick={reset=false}){Text("ОТМЕНА")}})
     return
    }
    EveningReportContent(c,s,{vm.screen("journal")},{vm.screen("menu")},if(c.outcome==Outcome.PLAYING)({vm.playGame()})else null,vm::openArchive,onDevelopment=vm::screen,development=u.campaign)
}
@Composable fun EveningReportContent(c: CampaignState,s: ShiftState,onJournal:()->Unit,onExit:()->Unit,
 onNext:(()->Unit)?=null,onArchive:(()->Unit)?=null,archived: Boolean=false,onDevelopment:((String)->Unit)?=null,development:CampaignState=c){
 val report=ReportMath.settlement(c,s)
 val ignored=ReportMath.journal(s).count{it.type==ShiftEventType.MISSION_IGNORED}
 val failed=(s.failures-ignored).coerceAtLeast(0)
 val delta=c.cash-report.openingCash
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false)){
  Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=16.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
   Text(if(archived)"АРХИВ • ДЕНЬ ${c.day}" else "ДЕНЬ ${c.day} ЗАВЕРШЁН",color=Cyan,fontSize=12.sp,fontWeight=FontWeight.Bold)
   Text(when{c.outcome==Outcome.VICTORY->"Контракт выполнен";c.outcome==Outcome.DEFEAT->"Контракт провален";report.perfect->"Отличная работа!";else->"Итоги смены"},color=Paper,fontSize=28.sp,fontWeight=FontWeight.Bold)
   if(!archived && development.milestoneDay==c.day){SystemArtImage("system_contract_completed","Цель выполнена");Text("Цель 250 REP выполнена. Игра продолжается.",color=Green,fontSize=14.sp)}
   if(c.outcome!=Outcome.PLAYING)SystemArtImage(if(c.outcome==Outcome.VICTORY)"system_contract_completed" else "system_contract_failed","Итог контракта")
   Text(if(s.endedEarly)"Закрыли досрочно • ${shiftClock(s.elapsed)} из ${shiftClock(s.duration)}" else "Смена длилась ${shiftClock(s.elapsed)}",color=PaperDark,fontSize=13.sp)
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
    val counts=buildList{add(Triple("Выполнено",s.successes,Green));if(s.partials>0)add(Triple("Частично",s.partials,Amber));add(Triple("Провалено",failed,Red));add(Triple("Пропущено",ignored,Amber))}
    counts.forEach{(label,value,color)->Column(Modifier.weight(1f).background(Panel,RoundedCornerShape(12.dp)).padding(horizontal=6.dp,vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){
     Text("$value",color=color,fontSize=27.sp,fontWeight=FontWeight.Bold);Text(label,color=PaperDark,fontSize=11.sp,maxLines=1)
    }}
   }
   Surface(color=Panel,shape=RoundedCornerShape(16.dp)){
    Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
     Text("БАЛАНС АГЕНТСТВА",color=PaperDark,fontSize=11.sp,fontWeight=FontWeight.Bold)
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.Bottom){
      Text(money(c.cash),color=if(c.cash<0)Red else Paper,fontSize=36.sp,fontWeight=FontWeight.Bold)
      Text((if(delta>0)"+" else "")+money(delta)+" за смену",color=if(delta<0)Amber else Green,fontSize=12.sp,modifier=Modifier.padding(bottom=5.dp))
     }
     HorizontalDivider(color=PaperDark.copy(alpha=.15f))
     ReportLine("В начале смены",money(report.openingCash))
     ReportLine("Заработано", "+"+money(report.missionIncome),Green)
     if(report.bonusCash>0)ReportLine("Премия", "+"+money(report.bonusCash),Green)
     ReportLine("Зарплаты · ${s.heroes.size} гер.","−"+money(report.payroll),Amber)
    }
   }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
    Column(Modifier.weight(1f).background(Panel,RoundedCornerShape(12.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
     Text("Репутация",color=PaperDark,fontSize=13.sp)
     Text("${c.reputation} REP",color=Paper,fontSize=21.sp,fontWeight=FontWeight.Bold)
     val rep=c.reputation-report.openingReputation
     Text("${signed(rep)} за смену",color=if(rep<0)Amber else Green,fontSize=12.sp)
    }
    Column(Modifier.weight(1f).background(Panel,RoundedCornerShape(12.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
     Text("Защита города",color=PaperDark,fontSize=13.sp)
     Text("${c.safety.toInt()}%",color=if(c.safety<30)Red else Cyan,fontSize=21.sp,fontWeight=FontWeight.Bold)
     report.openingSafety?.let{before->val change=c.safety-before;Text("${if(change>0)"+" else ""}${"%.0f".format(java.util.Locale.US,change)} п.п. за смену",color=if(change<0)Amber else Green,fontSize=12.sp)}
    }
   }
   if(c.debtDays>0)Text("Смен с долгом: ${c.debtDays}. Можно продолжить и восстановить баланс.",color=Amber,fontSize=13.sp,lineHeight=19.sp)
   val injured=c.roster.count{HeroStatus.INJURED in it.statuses};val stressed=c.roster.count{HeroStatus.STRESSED in it.statuses}
   if(injured+stressed>0)Text("Команда: $injured с травмой · $stressed со стрессом. Подготовьте героев в разделе «Команда».",color=Amber,fontSize=13.sp,lineHeight=19.sp)
   if(!archived && c.outcome==Outcome.PLAYING && onDevelopment!=null)DevelopmentPreview(development,onDevelopment)
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
    OutlinedButton(onClick=onJournal,modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=RoundedCornerShape(12.dp),border=BorderStroke(1.dp,Cyan.copy(alpha=.3f)),contentPadding=PaddingValues(8.dp)){Text("Подробный журнал",color=Cyan,fontSize=12.sp)}
    if(onArchive!=null)TextButton(onClick=onArchive,modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("Все смены",color=PaperDark,fontSize=13.sp)}
   }
  }
  Column(Modifier.fillMaxWidth().background(Panel).padding(horizontal=20.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Button(onClick=onExit,modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(14.dp),colors=ButtonDefaults.buttonColors(containerColor=if(archived)Cyan else Green,contentColor=Bg)){
    Text(if(archived)"К списку смен" else if(c.outcome==Outcome.PLAYING)"Прокачать команду" else "В главное меню",fontSize=17.sp,fontWeight=FontWeight.Bold)
   }
   if(!archived && onNext!=null)OutlinedButton(onClick=onNext,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(12.dp)){Text("Следующий день  →",color=Paper,fontSize=15.sp)}
  }
 }
}
