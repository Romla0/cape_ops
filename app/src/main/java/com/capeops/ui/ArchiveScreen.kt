package com.capeops.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun ArchiveScreen(c: CampaignState,onOpen:(Int)->Unit,onBack:()->Unit){
    Column(Modifier.fillMaxSize().background(Bg).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("АРХИВ КАМПАНИИ",color=Cyan,fontSize=19.sp);TextButton(onClick=onBack){Text("НАЗАД")}}
        Text("Последние ${ArchiveMath.LIMIT} закрытых смен текущего забега. Суммы и состав сохранены на дату отчёта.",color=Color.Gray,fontSize=12.sp,lineHeight=16.sp)
        if(c.archive.isEmpty())Text("Отчёты появятся после завершения смены.",color=Color.White,fontSize=14.sp)
        LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){
            items(c.archive.sortedByDescending{it.day},key={it.day}){entry->
                val report=ReportMath.settlement(ArchiveMath.view(entry),entry.shift)
                val ignored=ReportMath.journal(entry.shift).count{it.type==ShiftEventType.MISSION_IGNORED}
                Surface(color=Panel,shape=RoundedCornerShape(12.dp),modifier=Modifier.fillMaxWidth().clickable{onOpen(entry.day)}){
                    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
                        Text("ДЕНЬ ${entry.day} • ${if(entry.mode==Mode.CONTRACT)"КОНТРАКТ" else "ENDLESS"}",color=if(report.perfect)Green else Cyan,fontSize=16.sp)
                        Text("Успех ${entry.shift.successes} • Провал ${(entry.shift.failures-ignored).coerceAtLeast(0)} • Пропущено $ignored",color=Color.Gray,style=Numbers.copy(lineHeight=17.sp))
                        Text("$${entry.cash} • ${entry.reputation} REP • Город ${entry.safety.toInt()}%",color=Color.White,style=Numbers.copy(fontSize=14.sp))
                        Text("Доход $${report.missionIncome} • Зарплаты $${report.payroll}",color=Color.Gray,style=Numbers)
                        Text("ОТЧЁТ И ЖУРНАЛ  ›",color=Amber,fontSize=10.sp)
                    }
                }
            }
        }
    }
}
