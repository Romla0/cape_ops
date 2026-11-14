package com.capeops.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.ReportMath
import com.capeops.engine.model.*

@Composable private fun ReportLine(label: String,value: String,color: Color=Color.White){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
        Text(label,color=Color.Gray,fontSize=12.sp,lineHeight=17.sp,modifier=Modifier.weight(1f))
        Text(value,color=color,style=Numbers.copy(fontSize=14.sp,lineHeight=18.sp))
    }
}
private fun signed(value: Int)=if(value>0)"+$value" else "$value"

@Composable fun EveningReportScreen(u: GameUi,vm: GameViewModel){
    val c=u.campaign;val s=u.shift?:return
    val report=ReportMath.settlement(c,s)
    val ignored=ReportMath.journal(s).count{it.type==ShiftEventType.MISSION_IGNORED}
    val failed=(s.failures-ignored).coerceAtLeast(0)
    Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(22.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
        Text("ВЕЧЕРНИЙ ОТЧЁТ",color=Cyan,style=MaterialTheme.typography.headlineSmall)
        Text("ДЕНЬ ${c.day} • ${if(report.perfect)"ИДЕАЛЬНАЯ СМЕНА" else "СМЕНА ЗАВЕРШЕНА"}",color=Amber,fontSize=12.sp)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
            listOf("УСПЕХ" to s.successes,"ПРОВАЛ" to failed,"ПРОПУЩЕНО" to ignored).forEachIndexed{i,(label,value)->
                Column(horizontalAlignment=Alignment.CenterHorizontally){Text("$value",color=listOf(Green,Red,Amber)[i],style=Numbers.copy(fontSize=24.sp));Text(label,color=Color.Gray,fontSize=10.sp)}
            }
        }
        Surface(color=Panel,shape=RoundedCornerShape(12.dp)){
            Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                ReportLine("На начало смены","$${report.openingCash}")
                ReportLine("Доход с вызовов","+$${report.missionIncome}",Green)
                ReportLine("Премия за идеальную смену","+$${report.bonusCash}",if(report.perfect)Green else Color.Gray)
                ReportLine("Зарплаты всего ростера","−$${report.payroll}",Amber)
                HorizontalDivider(color=Color.DarkGray)
                ReportLine("Остаток после расчёта","$${c.cash}",if(c.cash>=0)Cyan else Red)
            }
        }
        Surface(color=Panel,shape=RoundedCornerShape(12.dp)){
            Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                ReportLine("Репутация","${c.reputation} REP",Cyan)
                Text("Старт ${report.openingReputation} • Вызовы ${signed(report.missionReputation)} • Премия ${signed(report.bonusReputation)}",style=Numbers.copy(fontSize=11.sp,lineHeight=15.sp),color=Color.Gray)
                ReportLine("Безопасность города","${c.safety.toInt()}%",if(c.safety>25)Green else Amber)
                report.openingSafety?.let{before->Text(java.lang.String.format(java.util.Locale.US,"Со старта смены: %+.2f п.п.",c.safety-before),style=Numbers,color=Color.Gray)}
                ReportLine("Дней в долгу","${c.debtDays} / 2",if(c.debtDays>0)Amber else Color.Gray)
            }
        }
        val injured=c.roster.count{HeroStatus.INJURED in it.statuses};val stressed=c.roster.count{HeroStatus.STRESSED in it.statuses}
        if(injured+stressed>0)Text("К утру: травмы $injured • стресс $stressed • лечение всего $${(injured+stressed)*250}",style=Numbers.copy(lineHeight=17.sp),color=Amber)
        if(report.perfect)Text("Усталость снята со всего ростера.",color=Green,fontSize=12.sp)
        if(c.outcome!=Outcome.PLAYING){
            Text(if(c.outcome==Outcome.VICTORY)"КОНТРАКТ ВЫПОЛНЕН" else "АГЕНТСТВО ЗАКРЫТО",color=if(c.outcome==Outcome.VICTORY)Green else Red,style=MaterialTheme.typography.headlineSmall)
            Text("Лицензия: ${c.alp} ALP • Ранг ${if(c.reputation>=500)"S" else if(c.reputation>=350)"B" else if(c.reputation>=250)"C" else "D"}",color=Amber)
        }
        OutlinedButton(onClick={vm.screen("journal")},modifier=Modifier.fillMaxWidth()){Text("ЖУРНАЛ ВЫЗОВОВ")}
        if(c.outcome==Outcome.PLAYING)Button(onClick=vm::next,modifier=Modifier.fillMaxWidth()){Text("СЛЕДУЮЩИЙ ДЕНЬ")}
        TextButton(onClick={vm.screen("menu")}){Text("ГЛАВНОЕ МЕНЮ / ALP МАГАЗИН")}
    }
}
