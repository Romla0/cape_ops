package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import com.capeops.engine.HeroRules
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
import kotlin.math.ceil
fun shiftClock(seconds: Double): String {val value=seconds.coerceAtLeast(0.0).toInt();return "%d:%02d".format(java.util.Locale.US,value/60,value%60)}
@Composable fun ShiftScreen(s: ShiftState,day: Int,speed: Int,onSpeed:(Int)->Unit,onRest:(String)->Unit,onOpen:(String)->Unit,onMenu:()->Unit,onHero:(String)->Unit={},onEnd:()->Unit={},onJournal:()->Unit={},campaign: CampaignState=CampaignState()){
 var calls by remember{mutableStateOf(false)}
 var ending by remember{mutableStateOf(false)}
 var safetyHint by remember{mutableStateOf(false)}
 val waiting=s.missions.filter{it.spawnAt<=s.elapsed && it.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT)}.sortedBy{it.remaining}
 val resolved=s.missions.count{!it.interception && it.state in setOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED,MissionState.RETURNING)}
 val active=s.missions.count{it.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT)}
 val featured=if(waiting.isNotEmpty())waiting.take(2)else s.missions.filter{it.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING) && it.spawnAt<=s.elapsed}.sortedBy{it.remaining}.take(1)
 BoxWithConstraints(Modifier.fillMaxSize().opsBackdrop(frame=false).padding(horizontal=10.dp)){
 val wide=maxWidth>maxHeight
 val compact=maxHeight<700.dp
 Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
 Column(Modifier.weight(1f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(8.dp)){
  Column(Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(16.dp)).padding(horizontal=12.dp,vertical=8.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
    TextButton(onClick=onMenu,modifier=Modifier.size(40.dp).semantics{contentDescription="Меню смены"},contentPadding=PaddingValues(0.dp)){Text("☰",color=Paper,fontSize=22.sp)}
    Column(Modifier.weight(1f)){
     Text("День $day",color=Paper,fontSize=18.sp,fontWeight=FontWeight.Bold)
     Text("Безопасность города ${s.safety.toInt()}%",color=if(s.safety<30)Red else Cyan,fontSize=12.sp,modifier=Modifier.clickable{safetyHint=true})
    }
    TextButton(onClick=onJournal,modifier=Modifier.heightIn(min=44.dp).semantics{contentDescription="Статистика смены"}){Text("Журнал",color=Cyan,fontSize=13.sp)}
   }
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
    Column{
     Text(if(s.awaitingBoss)"ВЫЗОВ БОССА"else if(s.elapsed>=s.duration)"ЗАВЕРШАЕМ ВЫЕЗДЫ" else "ДО КОНЦА СМЕНЫ",color=PaperDark,fontSize=10.sp,fontWeight=FontWeight.Bold)
     Text(if(s.awaitingBoss)"Ярость"else if(s.elapsed>=s.duration)"Доп. время" else shiftClock(s.duration-s.elapsed),color=if(s.duration-s.elapsed<=20)Amber else Paper,fontSize=if(compact)25.sp else 30.sp,fontWeight=FontWeight.Bold)
    }
    Text("×2",color=Cyan,fontSize=18.sp,fontWeight=FontWeight.Bold)
   }
   LinearProgressIndicator(progress={(s.elapsed/s.duration).toFloat().coerceIn(0f,1f)},color=if(s.elapsed>=s.intakeEndsAt)Amber else Cyan,trackColor=Bg,modifier=Modifier.fillMaxWidth().height(5.dp))
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
    Text(if(s.awaitingBoss)"Остался только поединок"else PacingDirector.phase(s),color=if(speed==0)Amber else PaperDark,fontSize=11.sp,modifier=Modifier.weight(1f))
    Text("$resolved/${s.missions.count{!it.interception}} вызовов",color=PaperDark,fontSize=11.sp)
   }
  }
  val zone=BossFlow.current(campaign)
  if(zone !in campaign.defeatedDistrictBosses)Surface(onClick={onOpen("district_boss")},color=if(s.awaitingBoss)Red.copy(alpha=.13f)else Panel,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth()){
   Text(when{ s.awaitingBoss->"ЯРОСТЬ · ${com.capeops.data.VoidLeague.get(zone).villain.name} ждёт поединка →";s.reputation>=BossFlow.requiredRep(zone)->"БОСС ВЫЗЫВАЕТ · соберите 5 героев →";else->"Босс района · ${s.reputation}/${BossFlow.requiredRep(zone)} REP →"},color=if(s.awaitingBoss)Red else Cyan,fontSize=12.sp,modifier=Modifier.padding(12.dp))
  }
  Box(Modifier.fillMaxWidth().weight(1f).background(Bg,RoundedCornerShape(14.dp))){
   CityMapCanvas(bossMapState(s,campaign),{id->if(id.startsWith("district_boss:"))onOpen("district_boss")else onOpen(id)},Modifier.fillMaxSize())

  }
  if(featured.isNotEmpty())Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
   featured.forEach{m->
    val pending=m.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT)
    val urgent=pending && m.remaining<=10
    Surface(onClick={onOpen(m.config.id)},color=Panel,shape=RoundedCornerShape(12.dp),modifier=Modifier.weight(1f),border=BorderStroke(1.dp,if(urgent)Red.copy(alpha=.7f)else Cyan.copy(alpha=.3f))){
     Column(Modifier.padding(horizontal=12.dp,vertical=9.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
      Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(if(!pending)m.state.label().uppercase()else if(m.stage==2)"ПРОДОЛЖИТЬ" else if(m.config.intelTarget!=null)"РАЗВЕДКА ЛИГИ"else "НУЖЕН ОТРЯД",color=if(urgent)Red else Cyan,fontSize=10.sp,fontWeight=FontWeight.Bold);Text("${ceil(m.remaining).toInt()} с",color=if(urgent)Red else Amber,fontSize=12.sp,fontWeight=FontWeight.Bold)}
      Text(ShiftSimulator.config(m).title,color=Paper,fontSize=14.sp,lineHeight=18.sp,maxLines=2,fontWeight=FontWeight.Bold)
     }
    }
   }
  }
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   TextButton(onClick={calls=true},modifier=Modifier.heightIn(min=44.dp),contentPadding=PaddingValues(horizontal=8.dp)){
    Text("Вызовы ${waiting.size}  •  В работе $active",color=if(waiting.isNotEmpty())Cyan else PaperDark,fontSize=12.sp)
   }
   if(!s.awaitingBoss)TextButton(onClick={ending=true},modifier=Modifier.heightIn(min=44.dp),contentPadding=PaddingValues(horizontal=8.dp)){Text("Завершить день",color=PaperDark,fontSize=12.sp)}
  }
  if(!wide)HeroDock5Slots(s.heroes,onRest,Modifier.fillMaxWidth().height(if(compact)132.dp else 160.dp),onInspect=onHero,agency=s.agencyLevels,compact=compact)
 }
 if(wide)Column(Modifier.width(180.dp).fillMaxHeight().background(Panel,RoundedCornerShape(14.dp)).padding(8.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){
  Text("КОМАНДА",color=PaperDark,fontSize=11.sp,fontWeight=FontWeight.Bold)
  s.heroes.forEach{h->Row(Modifier.fillMaxWidth().clickable{onHero(h.id)}.padding(vertical=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
   Box(Modifier.size(44.dp)){
    val portrait=heroPortraitResource(h.id)
    if(portrait!=null)Image(gameArtPainter(portrait),null,Modifier.fillMaxSize().clip(CircleShape).border(1.dp,if(HeroRules.deployable(h))Green else Cyan,CircleShape),contentScale=androidx.compose.ui.layout.ContentScale.Crop)
    else Box(Modifier.fillMaxSize().clip(CircleShape)){HeroAvatar(h,44.dp)}
    if(HeroRules.deployable(h))Box(Modifier.align(Alignment.BottomEnd).size(12.dp).background(Green,CircleShape))
   }
   Column(Modifier.weight(1f)){
    Text(h.name,color=Paper,fontSize=12.sp,maxLines=2)
    Text(if(HeroStatus.INJURED in h.statuses)"Травма" else if(HeroRules.deployable(h))"Готов • ${h.fatigue}%" else clock(h.timer),color=if(HeroRules.deployable(h))Green else Amber,fontSize=11.sp)
    if(HeroRules.deployable(h) && h.fatigue>0)TextButton(onClick={onRest(h.id)},contentPadding=PaddingValues(0.dp)){Text("Отдых",color=Amber,fontSize=11.sp)}
   }
  }}
 }
 }
 if(calls)AlertDialog(onDismissRequest={calls=false},containerColor=Panel,title={Text("Вызовы",color=Paper)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
  val visible=s.missions.filter{MissionMath.visible(it,s.elapsed)}.sortedWith(compareBy<Mission>{if(it.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT))0 else 1}.thenBy{it.remaining})
  if(visible.isEmpty())Text("Новых вызовов пока нет.",color=PaperDark)
  visible.forEach{m->Surface(onClick={calls=false;onOpen(m.config.id)},color=Bg,shape=RoundedCornerShape(10.dp)){
   Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){Text(ShiftSimulator.config(m).title,color=Paper,fontSize=16.sp);Text("${m.state.label()} • ${ceil(m.remaining).toInt()} с",color=Cyan,fontSize=12.sp)}
  }}
 }},confirmButton={TextButton(onClick={calls=false}){Text("ЗАКРЫТЬ")}})
 if(ending)AlertDialog(onDismissRequest={ending=false},containerColor=Panel,title={Text("Завершить день досрочно?")},text={Text("Все оставшиеся вызовы будут пропущены, активные операции — провалены. Зарплаты спишутся полностью. При отзыве новых травм не будет.")},confirmButton={TextButton(onClick={ending=false;onEnd()}){Text("ЗАВЕРШИТЬ ДЕНЬ",color=Red)}},dismissButton={TextButton(onClick={ending=false}){Text("ОСТАТЬСЯ")}})
 if(safetyHint)AlertDialog(onDismissRequest={safetyHint=false},containerColor=Panel,title={Text("Безопасность города")},text={Text("Успешные выезды повышают безопасность. Пропуски и провалы снижают её. При 0% агентство теряет контракт. Каждый следующий район требует ещё 50 REP и победы над своим боссом.")},confirmButton={TextButton(onClick={safetyHint=false}){Text("ПОНЯТНО")}})
 }
}
