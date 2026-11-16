package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun SquadSlotsRow(squad: List<Hero>,cap: Int,pairs: Map<String,Int>,onRemove:(String)->Unit,shadowFill: Boolean=false,showSynergy: Boolean=true,config: MissionConfig?=null){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
    repeat(5){i->
       Box(Modifier.weight(1f).height(56.dp).border(1.dp,Frame).background(PaperDark.copy(alpha=.4f)).clickable(enabled=i<squad.size){onRemove(squad[i].id)},contentAlignment=Alignment.Center){
          when{ i>=cap->Text("×",color=MutedInk,fontSize=18.sp)
             i<squad.size->{HeroAvatar(squad[i],48.dp);if(config!=null)MissionConditionBadge(squad[i],config,Modifier.align(Alignment.TopStart))}
             shadowFill && squad.isNotEmpty()->Text("ТЕНЬ",color=Purple,fontSize=8.sp)
             else->Text("+",color=MutedInk,fontSize=18.sp)
          }
       }
    }
 }
 if(showSynergy && RadarMath.synergy(squad,pairs)>0)Text("Связь отряда: +${RadarMath.synergy(squad,pairs)} ко всем статам",color=Color(0xFF28695E),fontSize=9.sp)
}
@Composable private fun MissionPanel(title: String,modifier: Modifier=Modifier,action: (@Composable ()->Unit)?=null,content: @Composable ColumnScope.()->Unit){
 Column(modifier.border(1.dp,Cyan.copy(alpha=.65f),androidx.compose.foundation.shape.RoundedCornerShape(7.dp)).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(androidx.compose.ui.graphics.Color(0xFF103442),androidx.compose.ui.graphics.Color(0xFF041925))),androidx.compose.foundation.shape.RoundedCornerShape(7.dp)),verticalArrangement=Arrangement.spacedBy(0.dp)){
  Row(Modifier.fillMaxWidth().background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Cyan.copy(alpha=.23f),Panel.copy(alpha=.3f)))).padding(start=10.dp,end=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
   Text(title,color=Paper,fontSize=11.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(vertical=8.dp));action?.invoke()
  }
  Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
 }
}
@Composable fun DispatchModal(s: ShiftState,m: Mission,onDismiss:()->Unit,onDispatch:(List<String>)->Unit,onSignature:(String)->Unit={}){
 if(m.interception){
  Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
   ImmersiveDialogChrome()
   Column(Modifier.fillMaxWidth().padding(20.dp).background(Panel,androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    Text("ПЕРЕХВАТ · СХВАТКА",color=Red,fontSize=19.sp,fontWeight=FontWeight.Bold)
    m.config.boss?.let{if(it.id=="local_bandits")SystemArtImage("system_villain_interception","Бандиты района")else BossPortrait(it.id,it.name,true,Modifier.fillMaxWidth().height(180.dp))}
    Text(m.config.title,color=Paper,fontSize=20.sp)
    Text("${s.heroes.filter{it.id in m.squad}.joinToString{it.name}} занят боем ещё ${kotlin.math.ceil(m.remaining).toInt()} с. На исходный вызов можно отправить другой отряд.",color=PaperDark,fontSize=14.sp,lineHeight=20.sp)
    Button(onClick=onDismiss,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("К КАРТЕ")}
   }
  }
  return
 }
 val haptic=androidx.compose.ui.platform.LocalHapticFeedback.current
 var notice by remember{mutableStateOf<String?>(null)}
 var selected by remember(m.config.id){mutableStateOf(m.squad.filter{id->s.heroes.any{it.id==id && HeroStatus.INJURED !in it.statuses}})}
 var showMath by remember{mutableStateOf(false)}
 var axisInfo by remember{mutableStateOf<StatAxis?>(null)}
 LaunchedEffect(s.heroes.map{it.id to it.deployment}){selected=selected.filter{id->id in m.squad || s.heroes.any{it.id==id && HeroRules.deployable(it)}}}
 val squad=s.heroes.filter{it.id in selected}
 val previewSquad=DispatchAdvice.squad(s,m,selected)
 val config=ShiftSimulator.config(m)
 val dice=if(s.rulesVersion>=3 && previewSquad.isNotEmpty())DiceMath.forecast(previewSquad,config,s.pairs,s.hq,m.dilemmaMod<0,s.day,s.mode,agency=s.agencyLevels)else null
 val radar=if(previewSquad.isEmpty())null else RadarMath.calculate(previewSquad,config,s.pairs,s.hq,m.dilemmaMod,s.agencyLevels)
 val team=dice?.team?:radar?.team?:Stats.all(0.0)
 val editable=m.state in listOf(MissionState.WAITING,MissionState.STAGE2_WAIT)
 fun toggle(h: Hero){
  if(h.id in selected && h.id !in m.squad){selected=selected-h.id;return}
  if(HeroStatus.INJURED in h.statuses){notice="${h.name}: травма. Перед следующей сменой вылечите героя или оставьте его в резерве на полную смену.";return}
  HeroMissionRules.blocked(h,m.config)?.let{notice=it;return}
  if(h.id in m.squad)return
  if(!HeroRules.deployable(h)){notice="${h.name}: герой занят • ${clock(h.timer)} до готовности.";return}
  if(editable && m.state==MissionState.WAITING){
   val next=if(h.id in selected)selected-h.id else if(selected.size<config.maxSlots)selected+h.id else selected
   if(next!=selected){selected=next;haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)}
  }
 }
 Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
  ImmersiveDialogChrome()
  BoxWithConstraints(Modifier.fillMaxSize().opsBackdrop().safeDrawingPadding().padding(10.dp)){
   val wide=maxWidth>=660.dp
   Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(8.dp)){
    Row(Modifier.fillMaxWidth().border(1.dp,Cyan.copy(alpha=.4f)).background(Panel).padding(horizontal=8.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
     Column(Modifier.weight(1f)){
      Text(config.title,color=Paper,fontWeight=FontWeight.Black,fontSize=16.sp,lineHeight=19.sp)
      Text("${config.type.label()} / ${config.tier} • ${m.state.label()} • ${clock(m.remaining)} • АВТОПАУЗА",color=PaperDark,fontSize=8.sp,lineHeight=11.sp)
     }
     TextButton(onClick=onDismiss,contentPadding=PaddingValues(5.dp)){Text("ЗАКРЫТЬ",color=Red,fontSize=10.sp)}
     if(editable)Button(onClick={onDispatch(selected)},enabled=selected.isNotEmpty() && m.remaining>0 && squad.none{HeroStatus.INJURED in it.statuses},colors=ButtonDefaults.buttonColors(containerColor=Cyan,contentColor=Bg),contentPadding=PaddingValues(horizontal=9.dp,vertical=7.dp)){Text(if(m.stage==2)"ЭТАП 2 →" else "ОТПРАВИТЬ →",fontSize=10.sp,fontWeight=FontWeight.Bold)}
    }
    Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
     val scene: @Composable (Modifier)->Unit={mod->MissionPanel("01 / СВОДКА С МЕСТА",mod){
      MissionSceneBanner(m,squad=squad)
      if(s.isDemo && config.id.startsWith("tutorial_"))Text(if(config.id=="tutorial_01")"Все требования закрыты → миссия пройдёт без броска" else "Не хватает одной характеристики. Учебная проверка: нужно 7+, шанс 70%.",color=Cyan,fontSize=14.sp)
      config.intelTarget?.let{Text("РАЗВЕДКА ЛИГИ · фрагмент досье: ${com.capeops.data.VoidLeague.get(it).villain.name}",color=Purple,fontSize=12.sp)}
      Text(config.briefing.ifEmpty{config.title},color=Paper,fontSize=12.sp,lineHeight=17.sp)
      Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("Оплата $${config.cash} • ${config.reputation} REP",color=Green,fontSize=11.sp);Text("Провал: −${config.safetyFail.toInt()} п.п.",color=Red,fontSize=10.sp)}
      if(config.chain!=null)Text("Два этапа • состав сохраняется",color=PaperDark,fontSize=10.sp)
     }}
     val graph: @Composable (Modifier)->Unit={mod->MissionPanel("02 / ПОДБОР ОТРЯДА",mod,action={IconButton(onClick={showMath=true},modifier=Modifier.size(30.dp).semantics{contentDescription="Как считается бросок"}){Text("ⓘ",color=Cyan,fontSize=23.sp)}}){
      Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
       Text(dice?.let{if(it.guaranteed)"Требования выполнены" else "Есть риск"}?:"Выберите героев",color=Amber,fontSize=14.sp,fontWeight=FontWeight.Bold)
       Text(if(s.isDemo && dice!=null && !dice.guaranteed)"Нужно ${dice.needed}+ · ${dice.percentText}%"else"Шанс ${dice?.percentText?:radar?.percent?.toString()?:"0"}%",color=Cyan,fontSize=14.sp,fontWeight=FontWeight.Bold)
      }
      DualRadarChart(config.requirements,team,null,config.critical,Modifier.fillMaxWidth().height(if(wide)260.dp else 286.dp),onAxisTap={axisInfo=it})
      Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("━ ТРЕБОВАНИЯ",color=Amber,fontSize=9.sp);Text("━ ОТРЯД",color=Cyan,fontSize=9.sp)}
      SquadSlotsRow(squad,config.maxSlots,s.pairs,{id->if(editable && id !in m.squad)selected=selected-id},s.rulesVersion<3 && config.powers.shadowBonus>0,showSynergy=false,config=config)
      val arrivals=squad.filter{it.id !in m.squad}
      if(squad.isNotEmpty())Text(if(!editable)m.state.label()+" • "+clock(m.remaining) else if(arrivals.isEmpty())"Отряд на месте" else "В пути: ${clock(TravelMath.duration(arrivals,config.district,s.hq,s.dispatcher,config,s.agencyLevels))}",color=PaperDark,fontSize=10.sp)
      if(previewSquad.size>1 && previewSquad.any{candidate->DiceMath.forecast(previewSquad.filter{it.id!=candidate.id},config,s.pairs,s.hq,agency=s.agencyLevels).guaranteed})Text("Отряда больше, чем нужно: один из героев может остаться на следующий вызов.",color=Amber,fontSize=12.sp)
      if(squad.size>1 && squad.any{it.id=="hero_titan_rex"})Text("Особый риск отряда • подробности ⓘ",color=Amber,fontSize=10.sp)
     }}
     if(wide)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=Alignment.Top){scene(Modifier.weight(1f));graph(Modifier.weight(1.4f))}
     else{scene(Modifier.fillMaxWidth());graph(Modifier.fillMaxWidth())}
     if(m.squad.isNotEmpty())Column(Modifier.fillMaxWidth().background(Panel).padding(10.dp)){SignatureControls(s,m,onSignature)}
    }
    Row(Modifier.fillMaxWidth().height(if(wide)87.dp else 112.dp),horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.Top){
     repeat(if(s.isDemo)4 else 5){i->val h=s.heroes.getOrNull(i)
      Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
       if(h==null){Box(Modifier.size(48.dp).border(1.dp,Frame.copy(alpha=.35f),androidx.compose.foundation.shape.CircleShape));return@Column}
       val ready=HeroRules.deployable(h);val picked=h.id in selected
       Box(Modifier.size(58.dp).semantics{contentDescription="${h.name}${if(picked)", выбран" else ""}"}.clickable{toggle(h)},contentAlignment=Alignment.Center){
        val portrait=heroPortraitResource(h.id)
        if(portrait!=null)Image(gameArtPainter(portrait),null,Modifier.size(50.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Panel).border(if(picked)2.dp else 1.dp,if(picked)Cyan else Frame,androidx.compose.foundation.shape.CircleShape).graphicsLayer{alpha=if(ready || picked)1f else .5f},contentScale=androidx.compose.ui.layout.ContentScale.Crop)
        else Box(Modifier.size(50.dp).clip(androidx.compose.foundation.shape.CircleShape)){HeroAvatar(h,50.dp)}
        MissionConditionBadge(h,config,Modifier.align(Alignment.TopStart))
        val status=when{HeroStatus.INJURED in h.statuses->"+";picked->"✓";ready->"•";h.deployment==DeploymentState.RESTING->"z";else->"↩"}
        Text(status,Modifier.align(Alignment.BottomEnd).background(if(ready || picked)Green else Amber,androidx.compose.foundation.shape.CircleShape).padding(horizontal=4.dp),color=Bg,fontSize=11.sp)
       }
       Text(h.name,color=Paper,fontSize=10.sp,lineHeight=12.sp,maxLines=2)
       if(!ready && !picked)Text(clock(h.timer),color=Amber,fontSize=9.sp)
      }
     }
    }
   }
  }
 }
 if(showMath)AlertDialog(onDismissRequest={showMath=false},containerColor=Panel,title={Text("Как считается бросок",color=Paper)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(9.dp)){
  Text("Все характеристики закрыты и усталость ниже 60% — успех без броска. Иначе выполняется скрытая проверка. Её детали сохраняются в статистике смены.",color=PaperDark,fontSize=13.sp)
  if(dice==null)Text("Выберите героев для расчёта.",color=PaperDark)else{
   Text("d20 ${if(dice.modifier>=0)"+" else ""}${dice.modifier} / DC ${dice.dc} • Нужно ${dice.needed}+ • Шанс ${dice.percentText}%",color=Cyan,fontSize=15.sp)
   Text(if(dice.advantage>0)"Преимущество: лучший из двух d20" else if(dice.advantage<0)"Помеха: худший из двух d20" else "Один d20",color=Paper,fontSize=13.sp)
   dice.lines.forEach{Text(it,color=PaperDark,fontSize=12.sp,lineHeight=17.sp)}
  }
  if(DispatchAdvice.conflict(squad))Text("Конфликт темпераментов добавляет помеху и стресс.",color=Amber,fontSize=12.sp)
  squad.forEach{h->Text("${h.name}: усталость ${h.fatigue}% • риск отказа ${(HeroMissionRules.refusal(h)*100).toInt()}%",color=PaperDark,fontSize=12.sp)}
  if(squad.size>1 && squad.any{it.id=="hero_titan_rex"})Text("Титан Рекс: 20% риск потери контроля и травмы напарника.",color=Amber,fontSize=12.sp)
 }},confirmButton={TextButton(onClick={showMath=false}){Text("ПОНЯТНО")}})
 axisInfo?.let{axis->
  val value=team[axis];val need=config.requirements[axis]
  val effective=if(previewSquad.isEmpty())emptyList()else RadarMath.effective(previewSquad,s.hq,config,diceRules=s.rulesVersion>=3,agency=s.agencyLevels)
  AlertDialog(onDismissRequest={axisInfo=null},containerColor=Panel,title={Text(axis.label()+if(axis==config.critical)" • ключевая" else "",color=Paper)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
   Text("Отряд ${decimal(value)} / Требуется ${decimal(need)}",color=if(value>=need)Green else Amber,fontSize=20.sp,fontWeight=FontWeight.Bold)
   LinearProgressIndicator(progress={if(need<=0)1f else (value/need).toFloat().coerceIn(0f,1f)},color=if(value>=need)Green else Amber,trackColor=Bg,modifier=Modifier.fillMaxWidth().height(5.dp))
   Text("Вес в проверке: ${(config.weights[axis]*100).toInt()}%",color=PaperDark,fontSize=12.sp)
   if(axis==config.critical && need>0 && value/need<.5)Text("Критический недобор: помеха на d20",color=Red,fontSize=13.sp)
   previewSquad.forEachIndexed{i,h->Text("${h.name}: ${decimal(effective[i][axis])} личный показатель",color=Paper,fontSize=13.sp)}
   if(m.state==MissionState.WAITING){
    val candidates=DispatchAdvice.candidates(s,m,selected).sortedByDescending{it.hero.stats[axis]}.take(3)
    if(candidates.isNotEmpty())Text("КОГО ДОБАВИТЬ",color=Cyan,fontSize=12.sp,fontWeight=FontWeight.Bold)
    candidates.forEach{preview->TextButton(onClick={toggle(preview.hero)},modifier=Modifier.fillMaxWidth()){
     Text("+ ${preview.hero.name} • ${decimal(preview.hero.stats[axis])} • Шанс ≈ ${preview.percent}%",color=Paper,fontSize=12.sp,lineHeight=16.sp)
    }}
   }
  }},confirmButton={TextButton(onClick={axisInfo=null}){Text("ГОТОВО")}})
 }
 notice?.let{text->AlertDialog(onDismissRequest={notice=null},title={Text("Назначение недоступно")},text={Text(text)},confirmButton={TextButton(onClick={notice=null}){Text("ПОНЯТНО")}})}
}
fun decimal(value: Double)=if(kotlin.math.abs(value-kotlin.math.round(value))<1e-8)value.toInt().toString()else java.lang.String.format(java.util.Locale.US,"%.1f",value)
