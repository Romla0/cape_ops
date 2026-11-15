package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.engine.ReportMath
import com.capeops.engine.model.*
import kotlin.math.floor
import kotlin.math.roundToInt

private fun ShiftEventType.label()=when(this){
    ShiftEventType.HERO_REFUSED->"ОТКАЗ ОТ ВЫЕЗДА"
    ShiftEventType.HERO_INTERCEPTED->"ПЕРЕХВАТ ГЕРОЯ"
    ShiftEventType.SIGNATURE_USED->"СИГНАТУРНАЯ СИЛА"
    ShiftEventType.DISPATCHED->"ОТРЯД НАЗНАЧЕН";ShiftEventType.ARRIVED->"ПРИБЫТИЕ НА МЕСТО"
    ShiftEventType.DILEMMA_RESOLVED->"РЕШЕНИЕ ДИЛЕММЫ";ShiftEventType.STAGE_COMPLETED->"ЭТАП ЗАВЕРШЁН"
    ShiftEventType.MISSION_SUCCEEDED->"ВЫЗОВ ВЫПОЛНЕН";ShiftEventType.MISSION_FAILED->"ВЫЗОВ ПРОВАЛЕН"
    ShiftEventType.MISSION_IGNORED->"ВЫЗОВ ПРОПУЩЕН";ShiftEventType.RETURNED->"ОТРЯД ВЕРНУЛСЯ"
    ShiftEventType.REST_STARTED->"ОТДЫХ НАЧАТ";ShiftEventType.REST_COMPLETED->"УСТАЛОСТЬ СНЯТА"
}
private fun ResolutionReason.label()=when(this){
    ResolutionReason.SQUAD_EVACUATED->"Отряд эвакуирован: герой получил травму."
    ResolutionReason.DAY_ENDED_EARLY->"День завершён досрочно диспетчером."
    ResolutionReason.CHRONO_REWIND->"Хронос-Прайм отменил неудачный бросок."
    ResolutionReason.WAIT_TIMEOUT->"Истёк срок назначения отряда."
    ResolutionReason.QUEUE_OVERFLOW->"Очередь заполнена: вызов вытеснен новым."
    ResolutionReason.SHIFT_ENDED->"Смена закончилась без назначения отряда."
    ResolutionReason.STAGE2_TIMEOUT->"Истёк срок запуска второго этапа."
    ResolutionReason.ROLL_FAILED->"Бросок оказался не ниже шанса успеха."
}

@Composable fun ShiftJournalScreen(s: ShiftState,day: Int,onBack:()->Unit){
    var filter by remember{mutableIntStateOf(0)}
    val all=remember(s){ReportMath.journal(s)}
    val visible=all.filter{when(filter){0->it.type in ReportMath.resolutionTypes;2->it.type==ShiftEventType.DILEMMA_RESOLVED;else->true}}
        .sortedByDescending{it.at?:Double.NEGATIVE_INFINITY}
    Column(Modifier.fillMaxSize().opsBackdrop().padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
            Text("ЖУРНАЛ СМЕНЫ",color=Cyan,fontSize=20.sp)
            TextButton(onClick=onBack){Text("НАЗАД")}
        }
        Text("День $day • ${if(s.finished)"смена завершена" else "на паузе"}",color=Color.Gray,fontSize=12.sp)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
            listOf("Итоги","Все события","Дилеммы").forEachIndexed{i,label->FilterChip(colors=FilterChipDefaults.filterChipColors(containerColor=Panel,labelColor=Color.Gray,selectedContainerColor=Cyan.copy(alpha=.15f),selectedLabelColor=Cyan),selected=filter==i,onClick={filter=i},label={Text(label,fontSize=11.sp)})}
        }
        if(all.any{it.at==null})Text("В старых сохранениях время, броски и решения дилемм не записаны.",color=Color.Gray,fontSize=11.sp,lineHeight=15.sp)
        if(visible.isEmpty())Text(if(filter==2 && all.any{it.at==null})"В старом сохранении решения дилемм не записаны." else if(filter==2)"Решений дилемм пока нет." else "Событий в этом разделе пока нет.",color=Color.Gray,fontSize=14.sp)
        LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(10.dp)){
            items(visible){e->
                e.dice?.let{check->
                  Text(if(check.automatic)"Без броска: требования выполнены" else "d20: ${check.faces.joinToString(" / ")} → ${check.face} • M ${check.modifier} • DC ${check.dc} • запас ${check.face+check.modifier-check.dc}",color=Cyan,fontSize=12.sp,lineHeight=17.sp)
                  check.lines.forEach{Text(it,color=PaperDark,fontSize=11.sp,lineHeight=15.sp)}
                  e.diceOutcome?.let{Text(it.label(),color=Amber,fontSize=12.sp)}
                }
                val color=when(e.type){ShiftEventType.MISSION_SUCCEEDED,ShiftEventType.REST_COMPLETED->Green
                    ShiftEventType.MISSION_FAILED,ShiftEventType.MISSION_IGNORED->Red
                    ShiftEventType.DILEMMA_RESOLVED->if(e.checkPassed==true)Green else Amber
                    else->Cyan}
                Surface(color=Panel,shape=RoundedCornerShape(12.dp)){
                    Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                            Text(e.type.label(),color=color,fontSize=11.sp)
                            Text(e.at?.let{java.lang.String.format(java.util.Locale.US,"%.1fс",it)}?:"—",color=Color.Gray,style=Numbers)
                        }
                        Text(e.title,color=Color.White,fontSize=15.sp,lineHeight=19.sp)
                        if(e.missionId!=null)Text("Этап ${e.stage}",color=Color.Gray,fontSize=10.sp)
                        if(e.missionId!=null && e.heroIds.isNotEmpty())Text(e.heroIds.map{id->s.heroes.find{it.id==id}?.name?:id}.joinToString(" • "),color=Color.Gray,fontSize=11.sp,lineHeight=15.sp)
                        val systemArt=when{
                         e.injuredHeroId!=null->"system_hero_injury"
                         e.type==ShiftEventType.HERO_INTERCEPTED->"system_villain_interception"
                         e.type==ShiftEventType.HERO_REFUSED->"system_hero_refusal"
                         e.type==ShiftEventType.REST_COMPLETED->"system_hero_recovery"
                         e.type==ShiftEventType.MISSION_IGNORED->"system_mission_timeout"
                         else->null
                        }
                        systemArt?.let{SystemArtImage(it,"Системное событие: "+e.type.label())}
                        e.reason?.let{Text(it.label(),color=Amber,fontSize=12.sp,lineHeight=16.sp)}
                        if(e.dice==null && e.successPercent!=null && e.roll!=null){
                            val displayRoll=floor(e.roll*100)/100
                            Text(java.lang.String.format(java.util.Locale.US,"Шанс %d%% • Бросок %.2f",e.successPercent,displayRoll),color=color,style=Numbers)
                            Text("Успех при броске ниже шанса.",color=Color.Gray,fontSize=10.sp)
                        }
                        e.choiceTitle?.let{Text(it,color=Color.White,fontSize=13.sp,lineHeight=17.sp)
                            Text((if(e.checkPassed==true)"Проверка пройдена" else "Проверка не пройдена")+if(e.dice!=null)"" else " • ${if(e.probabilityMod>=0)"+" else ""}${(e.probabilityMod*100).roundToInt()} п.п.",color=color,style=Numbers.copy(lineHeight=16.sp))}
                        val deltas=buildList{
                            if(e.cashDelta!=0)add("${if(e.cashDelta>0)"+" else "−"}$${kotlin.math.abs(e.cashDelta)}")
                            if(e.reputationDelta!=0)add("${if(e.reputationDelta>0)"+" else ""}${e.reputationDelta} REP")
                            if(e.safetyDelta!=0.0)add(java.lang.String.format(java.util.Locale.US,"Город %+.2f п.п.",e.safetyDelta))
                        }
                        if(deltas.isNotEmpty())Text(deltas.joinToString(" • "),color=color,style=Numbers.copy(fontSize=11.sp,lineHeight=16.sp))
                        e.duration?.let{Text(if(it==0.0)"Отряд уже на месте." else "Длительность: ${clock(it)}",color=Color.Gray,style=Numbers)}
                        e.injuredHeroId?.let{id->Text("Травма: "+(s.heroes.find{it.id==id}?.name?:id),color=Red,fontSize=12.sp)}
                    }
                }
            }
        }
    }
}
