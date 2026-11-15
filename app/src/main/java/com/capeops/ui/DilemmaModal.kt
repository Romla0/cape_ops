package com.capeops.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import com.capeops.engine.*
import com.capeops.engine.model.*
import kotlin.math.roundToInt

@Composable fun DilemmaModal(s: ShiftState,onChoice:(Int)->Unit,onSignature:(String)->Unit={}){
    val m=s.missions.firstOrNull{it.config.id==s.pendingDilemma}?:return
    val d=ShiftSimulator.dilemma(s)?:return
    val squad=s.heroes.filter{it.id in m.squad}
    val config=ShiftSimulator.config(m)
    val best=DilemmaMath.recommend(squad,config,d.choices,s.pairs,s.hq,m.dilemmaMod)
    Dialog(onDismissRequest={},properties=androidx.compose.ui.window.DialogProperties(decorFitsSystemWindows=false)){
        ImmersiveDialogChrome()
        Surface(modifier=Modifier.dossierEntrance(),color=Paper,shape=RoundedCornerShape(3.dp),border=BorderStroke(1.dp,Frame)){
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
                MissionSceneBanner(m,squad=squad)
                Text("ДИЛЕММА • АВТОПАУЗА",color=Amber,fontSize=11.sp,lineHeight=14.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){squad.forEach{HeroAvatar(it,40.dp)}}
                Text(config.title,color=Ink,fontSize=12.sp,lineHeight=15.sp)
                Text(d.title,color=Ink,style=MaterialTheme.typography.titleMedium.copy(fontSize=20.sp,lineHeight=24.sp))
                if(d.description.isNotEmpty())Text(d.description,color=MutedInk,fontSize=12.sp,lineHeight=15.sp)
                Column(Modifier.fillMaxWidth().background(Panel).padding(6.dp)){SignatureControls(s,m,onSignature,compact=true)}
                d.choices.forEachIndexed{i,c->
                    val check=DilemmaMath.assess(squad,config,c,s.pairs,s.hq)
                    val dice=if(s.rulesVersion>=3)DiceMath.dilemma(squad,config,c,s.hq)else null
                    val recommended=squad.any{"perk_telepathy" in it.perks} && i==best
                    Surface(color=if(recommended)Green.copy(alpha=.15f)else PaperDark.copy(alpha=.3f),shape=RoundedCornerShape(12.dp),
                        modifier=Modifier.fillMaxWidth().clickable(enabled=!check.locked){onChoice(i)}){
                        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
                            Text((if(check.locked)"🔒 " else "")+c.title,color=if(check.locked)Red else if(recommended)Green else Ink,fontSize=14.sp,lineHeight=17.sp)
                            if(check.locked){
                                Text("Стресс / Берсерк: мирный или тактический выбор заблокирован",color=Red,fontSize=11.sp,lineHeight=14.sp)
                            }else{
                                if(dice!=null){
                                 Text(if(dice.second)"Подходящий перк: автоуспех" else "Лучший герой: d20 ${if(dice.first.modifier>=0)"+" else ""}${dice.first.modifier} / DC ${dice.first.dc} • Нужно ${dice.first.needed}+ • ${dice.first.percentText}%",color=Ink,fontSize=13.sp,lineHeight=18.sp)
                                 Text("Неудача: помеха до конца миссии. Большой провал: травма с эвакуацией.",color=Red,fontSize=11.sp,lineHeight=16.sp)
                                }else{
                                val value=check.statValue?.let{java.lang.String.format(java.util.Locale.US,"%.1f",it)}
                                Text(if(c.axis!=null)"${c.axis.label()}: $value / ${c.threshold}" else "Без проверки стата",style=Numbers.copy(lineHeight=15.sp),color=MutedInk)
                                c.perk?.let{Text("ИЛИ "+perkLabel(it).substringBefore(':')+if(check.perkPass)" ✓" else " —",color=if(check.perkPass)Green else Color.Gray,fontSize=11.sp,lineHeight=14.sp)}
                                Text(if(check.passes)"Проверка пройдёт" else "Проверка не пройдёт",color=if(check.passes)Green else Amber,fontSize=12.sp,lineHeight=15.sp)
                                val mod=(check.modifier*100).roundToInt()
                                val projected=DilemmaMath.projectedPercent(squad,config,c,s.pairs,s.hq,m.dilemmaMod)!!.roundToInt()
                                Text("${if(mod>=0)"+" else ""}$mod п.п. • Шанс миссии ≈ $projected%",style=Numbers.copy(lineHeight=15.sp),color=if(check.passes)Green else Amber)
                                if(!check.passes){
                                    val risks=buildList{
                                        if(squad.any{"perk_stress_proof" !in it.perks})add("стресс отряда")
                                        if(c.force && !config.powers.bastion && squad.any{"perk_invulnerable" !in it.perks})add("травма одного героя")
                                    }
                                    if(risks.isNotEmpty())Text("Последствия: "+risks.joinToString(", "),color=Red,fontSize=11.sp,lineHeight=14.sp)
                                }
                                }
                                if(recommended)Text("Рекомендация телепата",color=Green,fontSize=11.sp,lineHeight=14.sp)
                            }
                        }
                    }
                }
                if(s.dilemmaQueue.isNotEmpty())Text("Ещё решений на паузе: ${s.dilemmaQueue.size}",color=Amber,fontSize=11.sp,lineHeight=14.sp)
            }
        }
    }
}
