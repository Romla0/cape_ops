package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
import com.capeops.engine.CityProgress
import com.capeops.engine.PacingDirector
fun shiftClock(seconds: Double): String {val value=seconds.coerceAtLeast(0.0).toInt();return "%d:%02d".format(java.util.Locale.US,value/60,value%60)}
@Composable fun ShiftScreen(s: ShiftState,day: Int,speed: Int,onSpeed:(Int)->Unit,onRest:(String)->Unit,onOpen:(String)->Unit,onMenu:()->Unit,onHero:(String)->Unit={},onEnd:()->Unit={},onJournal:()->Unit={}){
 BoxWithConstraints(Modifier.fillMaxSize().opsBackdrop().padding(8.dp)){
 var calls by remember{mutableStateOf(false)}
 var ending by remember{mutableStateOf(false)}
 var safetyHint by remember{mutableStateOf(false)}
 val wide=maxWidth>maxHeight
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(4.dp)){
 Column(Modifier.fillMaxWidth().border(1.dp,Frame).background(Panel).padding(8.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
       Text("▥",Modifier.semantics{contentDescription="Статистика смены"}.clickable(onClick=onJournal).padding(4.dp),color=Cyan,fontSize=23.sp)
       Text("☰ CAPE / OPS",Modifier.clickable(onClick=onMenu),color=Paper,fontSize=16.sp,fontWeight=FontWeight.Black)
       Text("День $day${if(s.mode==Mode.CONTRACT)"/14" else ""} • $${s.cash} / ${s.reputation} REP",color=Paper,style=Numbers.copy(fontSize=14.sp))
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
       Column(Modifier.clickable{onSpeed(0);safetyHint=true}){
          Text("Город ${s.safety.toInt()}% ⓘ",color=if(s.safety<30)Red else Cyan,fontSize=14.sp)
          Text("${shiftClock(s.elapsed.coerceAtMost(s.duration))} / ${shiftClock(s.duration)} • ${PacingDirector.phase(s)}",color=PaperDark,fontSize=11.sp)
       }
       Row(Modifier.border(1.dp,Frame),verticalAlignment=Alignment.CenterVertically){
          listOf(0,1,2).forEach{v->Text(if(v==0)"Ⅱ" else if(v==1)"▶ 1×" else "▶▶ 2×",color=if(speed==v)Ink else Paper,modifier=Modifier.background(if(speed==v)PaperDark else Panel).clickable{onSpeed(v)}.padding(horizontal=10.dp,vertical=8.dp),fontSize=14.sp)}
       }
    }
    LinearProgressIndicator(progress={(s.elapsed/s.duration).toFloat().coerceIn(0f,1f)},color=if(s.elapsed>=s.intakeEndsAt)Amber else Cyan,trackColor=Bg,modifier=Modifier.fillMaxWidth().height(4.dp))
    Text("Разобрано ${s.missions.count{it.state in setOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED) || it.state==MissionState.RETURNING}} из ${s.missions.size} вызовов • До закрытия ${shiftClock((s.duration-s.elapsed).coerceAtLeast(0.0))}",color=PaperDark,fontSize=10.sp)
 }

 Box(Modifier.fillMaxWidth().weight(1f).border(1.dp,Frame)){
    CityMapCanvas(s,onOpen,Modifier.fillMaxSize(),onPreview={onSpeed(0)})

 }
 Row(Modifier.fillMaxWidth().background(Bg.copy(alpha=.85f)).padding(5.dp),horizontalArrangement=Arrangement.SpaceBetween){
       Text("ВЫЗОВЫ ${s.missions.count{it.spawnAt<=s.elapsed && it.state==MissionState.WAITING}}/${CityProgress.queueLimit(s)} ▴",Modifier.clickable{onSpeed(0);calls=true},color=Amber,fontSize=12.sp)
       Text("ОТРЯДЫ ${s.missions.count{it.state in listOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT)}}",color=Cyan,fontSize=12.sp)
       Text("ЗАВЕРШИТЬ ДЕНЬ",Modifier.clickable{onSpeed(0);ending=true},color=Amber,fontSize=12.sp)
       Text(if(s.waitFreezeRemaining>0)"ПЕРЕХВАТ ${clock(s.waitFreezeRemaining)}" else if(speed==0)"ПАУЗА" else "СЕТЬ АКТИВНА",color=Frame,fontSize=12.sp)
    }
 HeroDock5Slots(s.heroes,onRest,Modifier.fillMaxWidth().height(if(wide)136.dp else 150.dp),onInspect=onHero)
 }
 if(calls)AlertDialog(onDismissRequest={calls=false},title={Text("АКТИВНЫЕ ВЫЗОВЫ")},text={Column(Modifier.verticalScroll(rememberScrollState())){
  val visible=s.missions.filter{com.capeops.engine.MissionMath.visible(it,s.elapsed)}
  if(visible.isEmpty())Text("Новых вызовов пока нет.")
  visible.forEach{m->TextButton(onClick={calls=false;onOpen(m.config.id)},modifier=Modifier.fillMaxWidth()){
   Column(Modifier.fillMaxWidth()){Text(com.capeops.engine.ShiftSimulator.config(m).title,color=Paper);Text("${m.config.cityZone?.title?:""} • ${m.state.label()} • ${clock(m.remaining)}",color=Cyan,fontSize=12.sp)}
  }}
 }},confirmButton={TextButton(onClick={calls=false}){Text("ЗАКРЫТЬ")}})
 if(ending)AlertDialog(onDismissRequest={ending=false},containerColor=Panel,title={Text("Завершить день досрочно?")},text={Text("Все оставшиеся вызовы, включая запланированные, будут пропущены. Активные операции будут провалены, зарплаты спишутся полностью. Новых травм при отзыве отряда не будет.")},confirmButton={TextButton(onClick={ending=false;onEnd()}){Text("ЗАВЕРШИТЬ ДЕНЬ",color=Red)}},dismissButton={TextButton(onClick={ending=false}){Text("ПРОДОЛЖИТЬ СМЕНУ")}})
 if(safetyHint)AlertDialog(onDismissRequest={safetyHint=false},title={Text("Безопасность города")},text={Text("Успешные выезды повышают безопасность. Пропуски и провалы снижают её. При 0% агентство теряет контракт. Для каждого следующего района нужны ещё 50 REP и победа над его боссом.")},confirmButton={TextButton(onClick={safetyHint=false}){Text("ПОНЯТНО")}})
 }
}
