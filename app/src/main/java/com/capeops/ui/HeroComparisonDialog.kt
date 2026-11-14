package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*

@Composable
fun HeroComparisonDialog(candidate: Hero,campaign: CampaignState,onDismiss:()->Unit,onHire:()->Unit) {
    var referenceId by remember(candidate.id){mutableStateOf(campaign.roster.minByOrNull{it.stats.values.sum()}?.id)}
    var picker by remember{mutableStateOf(false)}
    val reference=campaign.roster.firstOrNull{it.id==referenceId}?:campaign.roster.firstOrNull()
    val canHire=campaign.cash>=candidate.hire && campaign.roster.size<campaign.capacity
    AlertDialog(onDismissRequest=onDismiss,containerColor=Panel,
        title={Text("СРАВНЕНИЕ КАНДИДАТА",color=Cyan,fontSize=18.sp)},
        text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceAround){
                Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                    HeroAvatar(candidate,64.dp)
                    Text(candidate.name,color=Color.White,fontSize=13.sp,textAlign=TextAlign.Center)
                    Text("Кандидат • ${candidate.rank}",color=Cyan,fontSize=11.sp)
                }
                if(reference!=null)Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){
                    HeroAvatar(reference,64.dp)
                    Box{
                        TextButton(onClick={picker=true}){Text(reference.name+" ▾",fontSize=12.sp,textAlign=TextAlign.Center)}
                        DropdownMenu(expanded=picker,onDismissRequest={picker=false}){
                            campaign.roster.forEach{h->DropdownMenuItem(text={Text(h.name)},onClick={referenceId=h.id;picker=false})}
                        }
                    }
                    Text("Текущий ростер",color=Color.Gray,fontSize=11.sp)
                }
            }
            Text("Базовые статы • без статусов, темперамента и HQ",color=Color.Gray,fontSize=10.sp,lineHeight=14.sp)
            StatAxis.entries.forEach{axis->
                val delta=candidate.stats[axis]-(reference?.stats?.get(axis)?:0.0)
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    Text(axis.label(),Modifier.weight(1.5f),color=Color.White,fontSize=12.sp)
                    Text("${candidate.stats[axis]}",Modifier.weight(.7f),color=Cyan,style=Numbers)
                    Text(reference?.stats?.get(axis)?.toString()?:"—",Modifier.weight(.7f),color=Color.Gray,style=Numbers)
                    Text(java.lang.String.format(java.util.Locale.US,"%+.1f",delta),Modifier.weight(.7f),
                        color=if(delta>0)Green else if(delta<0)Amber else Color.Gray,style=Numbers)
                }
            }
            HorizontalDivider(color=Color.DarkGray)
            Text(candidate.temperament.label(),color=Cyan,fontSize=12.sp)
            candidate.perks.forEach{Text(perkLabel(it),color=Green,fontSize=11.sp,lineHeight=15.sp)}
            if(reference!=null){
                Text("У ${reference.name}:",color=Color.Gray,fontSize=11.sp)
                Text(reference.temperament.label(),color=Color.Gray,fontSize=11.sp)
                reference.perks.forEach{Text(perkLabel(it),color=Color.Gray,fontSize=11.sp,lineHeight=15.sp)}
            }
            val payroll=campaign.roster.sumOf{it.salary}+candidate.salary
            Text("Найм: $${candidate.hire} • Зарплата: $${candidate.salary}/день",color=Color.White,style=Numbers)
            if(reference!=null){val difference=candidate.salary-reference.salary
                Text("Разница зарплат: ${if(difference>=0)"+" else ""}$${difference}/день",style=Numbers,color=if(difference>0)Amber else Green)}
            Text("После найма: $${campaign.cash-candidate.hire}\nОбщие зарплаты: $$payroll/день",style=Numbers,color=Color.Gray)
            if(campaign.roster.size>=campaign.capacity)Text("Штаб заполнен. Расширьте ростер перед наймом.",color=Amber,fontSize=12.sp)
        }},
        confirmButton={TextButton(onClick=onHire,enabled=canHire){Text("НАНЯТЬ $${candidate.hire}")}},
        dismissButton={TextButton(onClick=onDismiss){Text("НАЗАД")}})
}
