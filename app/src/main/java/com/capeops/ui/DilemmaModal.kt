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
    val best=if(s.rulesVersion>=3)d.choices.indices.filter{!DilemmaMath.locked(squad,d.choices[it])}.maxByOrNull{val f=DiceMath.dilemma(squad,config,d.choices[it],s.hq,s.agencyLevels);if(f.second)1.0 else f.first.probability}else DilemmaMath.recommend(squad,config,d.choices,s.pairs,s.hq,m.dilemmaMod)
    Dialog(onDismissRequest={},properties=androidx.compose.ui.window.DialogProperties(decorFitsSystemWindows=false)){
        ImmersiveDialogChrome()
        Surface(modifier=Modifier.dossierEntrance(),color=Paper,shape=RoundedCornerShape(3.dp),border=BorderStroke(1.dp,Frame)){
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
                val art=eventArtResource(m,dilemma=d.id)
                if(art!=0)Image(gameArtPainter(art),d.title,Modifier.fillMaxWidth().aspectRatio(1024f/572f),contentScale=androidx.compose.ui.layout.ContentScale.Crop)else MissionSceneBanner(m,squad=squad)
                Text("ДИЛЕММА • АВТОПАУЗА",color=Amber,fontSize=11.sp,lineHeight=14.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){squad.forEach{HeroAvatar(it,40.dp)}}
                Text(config.title,color=Ink,fontSize=12.sp,lineHeight=15.sp)
                Text(d.title,color=Ink,style=MaterialTheme.typography.titleMedium.copy(fontSize=20.sp,lineHeight=24.sp))
                if(d.description.isNotEmpty())Text(d.description,color=MutedInk,fontSize=12.sp,lineHeight=15.sp)
                Column(Modifier.fillMaxWidth().background(Panel).padding(6.dp)){SignatureControls(s,m,onSignature,compact=true)}
                d.choices.forEachIndexed{i,c->
                    val check=DilemmaMath.assess(squad,config,c,s.pairs,s.hq)
                    val dice=if(s.rulesVersion>=3)DiceMath.dilemma(squad,config,c,s.hq,s.agencyLevels)else null
                    val recommended=squad.any{"perk_telepathy" in it.perks} && i==best
                    Surface(color=if(recommended)Green.copy(alpha=.15f)else PaperDark.copy(alpha=.3f),shape=RoundedCornerShape(12.dp),
                        modifier=Modifier.fillMaxWidth().clickable(enabled=!check.locked){onChoice(i)}){
                        Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
                            Text((if(check.locked)"🔒 " else "")+c.title,color=if(check.locked)Red else if(recommended)Green else Ink,fontSize=14.sp,lineHeight=17.sp)
                            c.axis?.let{axis->Text("${axis.label()}: ${decimal(dice?.first?.team?.get(axis)?:check.statValue?:0.0)} / ${decimal(c.threshold)}",color=Ink,fontSize=12.sp)}
                            if(check.locked){
                                Text("Стресс / Берсерк: мирный или тактический выбор заблокирован",color=Red,fontSize=11.sp,lineHeight=14.sp)
                            }else{
                                Text(if(dice?.second==true || (dice==null && check.passes))"Требования выполнены" else "Риск неудачи",color=if(dice?.second==true || (dice==null && check.passes))Green else Amber,fontSize=11.sp)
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
