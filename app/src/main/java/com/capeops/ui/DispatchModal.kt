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
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun SquadSlotsRow(squad: List<Hero>,cap: Int,pairs: Map<String,Int>,onRemove:(String)->Unit,shadowFill: Boolean=false){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
    repeat(5){i->
       Box(Modifier.weight(1f).height(56.dp).border(1.dp,Frame).background(PaperDark.copy(alpha=.4f)).clickable(enabled=i<squad.size){onRemove(squad[i].id)},contentAlignment=Alignment.Center){
          when{ i>=cap->Text("×",color=MutedInk,fontSize=18.sp)
             i<squad.size->HeroAvatar(squad[i],48.dp)
             shadowFill && squad.isNotEmpty()->Text("ТЕНЬ",color=Purple,fontSize=8.sp)
             else->Text("+",color=MutedInk,fontSize=18.sp)
          }
       }
    }
 }
 if(RadarMath.synergy(squad,pairs)>0)Text("Связь отряда: +${RadarMath.synergy(squad,pairs)} ко всем статам",color=Color(0xFF28695E),fontSize=9.sp)
}
@Composable fun DispatchModal(s: ShiftState,m: Mission,onDismiss:()->Unit,onDispatch:(List<String>)->Unit,onSignature:(String)->Unit={}){
 val haptic=androidx.compose.ui.platform.LocalHapticFeedback.current
 var injuredNotice by remember{mutableStateOf<Hero?>(null)}
 var selected by remember(m.config.id){mutableStateOf(m.squad.filter{id->s.heroes.any{it.id==id && HeroStatus.INJURED !in it.statuses}})}
 val squad=s.heroes.filter{it.id in selected};val previewSquad=DispatchAdvice.squad(s,m,selected);val config=ShiftSimulator.config(m)
 val dice=if(s.rulesVersion>=3 && previewSquad.isNotEmpty())DiceMath.forecast(previewSquad,config,s.pairs,s.hq,m.dilemmaMod<0,s.day,s.mode)else null
 var breakdown by remember{mutableStateOf(false)}
 val editable=m.state in listOf(MissionState.WAITING,MissionState.STAGE2_WAIT)
 val radar=if(previewSquad.isEmpty())null else RadarMath.calculate(previewSquad,config,s.pairs,s.hq,m.dilemmaMod)
 fun toggle(h: Hero){if(HeroStatus.INJURED in h.statuses){injuredNotice=h;return};if(HeroMissionRules.blocked(h,m.config)!=null){injuredNotice=h;return};if(editable && m.state==MissionState.WAITING && h.id !in m.squad && HeroRules.deployable(h)){val next=if(h.id in selected)selected-h.id else if(selected.size<config.maxSlots)selected+h.id else selected;if(next!=selected){selected=next;haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)}}}
 Dialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
 ImmersiveDialogChrome()
 BoxWithConstraints(Modifier.fillMaxSize().dossierEntrance().background(Bg.copy(alpha=.96f)).safeDrawingPadding().padding(10.dp)){
 val wide=maxWidth>=660.dp
 Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(7.dp)){
    Row(Modifier.fillMaxWidth().border(1.dp,Frame).background(Panel).padding(horizontal=9.dp,vertical=3.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
       Column(Modifier.weight(1f)){Text(config.title,color=Paper,fontWeight=FontWeight.Bold,fontSize=14.sp,lineHeight=17.sp);Text("${config.type.label()} / ${config.tier} • ${m.state.label()} • ${clock(m.remaining)} • АВТОПАУЗА",color=Cyan,fontSize=8.sp)}
       TextButton(onClick=onDismiss){Text("ЗАКРЫТЬ",color=Paper,fontSize=10.sp)}
       if(editable)Button(shape=androidx.compose.foundation.shape.RoundedCornerShape(2.dp),onClick={onDispatch(selected)},enabled=selected.isNotEmpty() && m.remaining>0 && squad.none{HeroStatus.INJURED in it.statuses},colors=ButtonDefaults.buttonColors(containerColor=Amber,contentColor=Ink),contentPadding=PaddingValues(horizontal=12.dp,vertical=6.dp)){Text(if(m.stage==2)"ЭТАП 2 →" else "ОТПРАВИТЬ →",fontSize=10.sp)}
    }
    Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(7.dp)){
       val scene: @Composable (Modifier)->Unit={mod->PaperPanel("01 / СВОДКА С МЕСТА",mod){
          MissionSceneBanner(m,squad=squad)
          Text(config.briefing.ifEmpty{config.title},color=Ink,fontSize=12.sp,lineHeight=17.sp)
          config.conditions.forEach{condition->Text(HeroMissionRules.conditionLabel(condition),color=Color(0xFF9C4C31),fontSize=12.sp,lineHeight=17.sp)}
          HorizontalDivider(color=Frame)
          Text("Оплата $${config.cash} • ${config.reputation} REP",color=Ink,style=Numbers.copy(fontSize=10.sp))
          Text("Провал: −${config.safetyFail.toInt()} п.п. безопасности",color=MutedInk,fontSize=10.sp)
          if(config.chain!=null)Text("Два этапа. Отряд останется на месте перед продолжением.",color=MutedInk,fontSize=10.sp,lineHeight=14.sp)
       }}
       val team: @Composable (Modifier)->Unit={mod->PaperPanel("02 / ПОДБОР ОТРЯДА",mod,Color(0xFFB5C7BA)){
          DualRadarChart(config.requirements,dice?.team?:radar?.team?:Stats.all(0.0),dice?.percent?:radar?.percent?:0,config.critical,Modifier.fillMaxWidth().height(if(wide)126.dp else 205.dp),paper=true,centerLabel=dice?.let{"Нужно ${it.needed}+"})
          if(dice!=null){
           Text("d20 ${if(dice.modifier>=0)"+" else ""}${dice.modifier} / DC ${dice.dc} • Шанс ${dice.percentText}%"+(if(dice.advantage>0)" • Преимущество" else if(dice.advantage<0)" • Помеха" else ""),color=Ink,fontSize=12.sp,lineHeight=17.sp)
           TextButton(onClick={breakdown=!breakdown},contentPadding=PaddingValues(0.dp)){Text(if(breakdown)"СВЕРНУТЬ РАСЧЁТ" else "КАК СЧИТАЕТСЯ БРОСОК?",color=Ink,fontSize=10.sp)}
           if(breakdown)dice.lines.forEach{Text(it,color=MutedInk,fontSize=11.sp,lineHeight=16.sp)}
          }
          Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("━ ТРЕБОВАНИЯ",color=Color(0xFF947032),fontSize=8.sp);Text("━ ОТРЯД",color=Color(0xFF277C79),fontSize=8.sp)}
          SquadSlotsRow(squad,config.maxSlots,s.pairs,{id->if(editable && id !in m.squad)selected=selected-id},config.powers.shadowBonus>0)
          val arrivals=squad.filter{it.id !in m.squad}
          if(squad.isNotEmpty())Text(if(!editable)m.state.label()+" • "+clock(m.remaining) else if(arrivals.isEmpty())"Отряд на месте • без перелёта" else "Полёт: ${clock(TravelMath.duration(arrivals,config.district,s.hq,s.dispatcher,config))}",color=Ink,fontSize=10.sp)
          if(s.rulesVersion<3 && radar?.criticalDeficit==true && config.powers.successFloor<=.7)Text("Критический недобор: шанс ограничен 70% до модификаторов.",color=Color(0xFFA44632),fontSize=10.sp,lineHeight=14.sp)
          if(s.rulesVersion>=3 && squad.size>1 && squad.any{it.id=="hero_titan_rex"})Text("Титан Рекс: 20% риск потери контроля и травмы уязвимого напарника.",color=Color(0xFFA44632),fontSize=12.sp,lineHeight=17.sp)
          if(s.rulesVersion>=3 && editable)squad.forEach{h->Text("${h.name}: усталость ${h.fatigue}% • риск отказа ${(HeroMissionRules.refusal(h)*100).toInt()}%",color=MutedInk,fontSize=11.sp,lineHeight=16.sp)}
          if(s.rulesVersion<3 && squad.isNotEmpty())Text("Усталость снижает шанс на ${(squad.map{it.fatigue}.average()*.3).toInt()} п.п. Риск отказа: "+squad.joinToString{it.name+" "+(HeroMissionRules.refusal(it)*100).toInt()+"%"},color=MutedInk,fontSize=11.sp,lineHeight=16.sp)
          if(DispatchAdvice.conflict(squad))Text(if(s.rulesVersion>=3)"Конфликт темпераментов: помеха на бросок и стресс при отправке." else "Конфликт берсерка и скептика: −1.5 к статам и стресс при отправке.",color=Color(0xFFA44632),fontSize=10.sp,lineHeight=14.sp)
          if(HeroRules.hasLux(squad))Text("Люкс подавляет конфликт темпераментов.",color=Color(0xFF28695E),fontSize=10.sp)
       }}
       val needs: @Composable (Modifier)->Unit={mod->PaperPanel("03 / ТРЕБОВАНИЯ",mod){
          Text("${config.critical.label()} — ключевой стат",color=Ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
          (listOf(config.critical)+StatAxis.entries.filter{it!=config.critical}).forEach{axis->val value=dice?.team?.get(axis)?:radar?.team?.get(axis)?:0.0;val need=config.requirements[axis]
             val fill by androidx.compose.animation.core.animateFloatAsState(if(need<=0)1f else (value/need).coerceIn(0.0,1.0).toFloat(),label="requirement")
             Column(Modifier.fillMaxWidth().border(.5.dp,Frame.copy(alpha=.45f)).padding(6.dp)){
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                   Text((if(axis==config.critical)"◆ " else "")+axis.label(),color=Ink,fontSize=14.sp,lineHeight=18.sp)
                   Text("${decimal(value)} / ${decimal(need)}",color=if(value>=need)Color(0xFF176342)else Color(0xFFA22E25),style=Numbers.copy(fontSize=14.sp,lineHeight=18.sp))
                }
                LinearProgressIndicator(progress={fill},color=if(value>=need)Green else Red,trackColor=PaperDark,modifier=Modifier.fillMaxWidth().height(4.dp))
             }
          }
          if(config.boss!=null)Text(if(radar?.bossSuppressed==true)if(s.rulesVersion>=3)"Аура подавлена: +2 к броску" else "Аура подавлена: +15 п.п." else "Контрсила: "+config.boss.weaknessPowerTags.joinToString(" / "){it.label()},color=if(radar?.bossSuppressed==true)Color(0xFF28695E)else Color(0xFF9C4C31),fontSize=10.sp,lineHeight=14.sp)
          if(m.state==MissionState.WAITING){
             Text(if(squad.isEmpty())"КОГО ОТПРАВИТЬ" else "УСИЛЕНИЕ ОТРЯДА",color=MutedInk,fontSize=9.sp,fontWeight=FontWeight.Bold)
             DispatchAdvice.candidates(s,m,selected).take(3).forEach{preview->
                TextButton(onClick={toggle(preview.hero)},contentPadding=PaddingValues(0.dp),modifier=Modifier.fillMaxWidth().heightIn(min=26.dp)){
                   Text("+ ${preview.hero.name}  → ${preview.percent}%"+(if(squad.isNotEmpty())" (${if(preview.change>=0)"+" else ""}${preview.change} п.п.)" else ""),color=Ink,fontSize=10.sp,lineHeight=13.sp,modifier=Modifier.fillMaxWidth())
                }
             }
             Text("Прогноз учитывает статы, перки, статусы, темперамент и ауру. Победа не гарантирована.",color=MutedInk,fontSize=9.sp,lineHeight=12.sp)
          }
       }}
       if(wide)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.Top){scene(Modifier.weight(1f));team(Modifier.weight(1.1f));needs(Modifier.weight(1f))}
       else{scene(Modifier.fillMaxWidth());team(Modifier.fillMaxWidth());needs(Modifier.fillMaxWidth())}
       if(m.squad.isNotEmpty())Column(Modifier.fillMaxWidth().background(Panel).padding(10.dp)){SignatureControls(s,m,onSignature)}
    }
    Row(Modifier.fillMaxWidth().height(if(wide)76.dp else 100.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)){
       s.heroes.forEach{h->HeroFileCard(h,Modifier.weight(1f).fillMaxHeight(),h.id in selected,relevant=DispatchAdvice.candidates(s,m,selected).take(2).any{it.hero.id==h.id}){toggle(h)}}
    }
 }
 }
 }
 if(injuredNotice!=null)AlertDialog(onDismissRequest={injuredNotice=null},title={Text("${injuredNotice!!.name}: назначение недоступно")},text={Text(HeroMissionRules.blocked(injuredNotice!!,m.config)?:"Герой с травмой не может получать задания или применять силу. Лечение доступно утром за $250; резерв снимает травму после полного дня.")},confirmButton={TextButton(onClick={injuredNotice=null}){Text("ПОНЯТНО")}})

}
fun decimal(value: Double)=if(kotlin.math.abs(value-kotlin.math.round(value))<1e-8)value.toInt().toString()else java.lang.String.format(java.util.Locale.US,"%.1f",value)
