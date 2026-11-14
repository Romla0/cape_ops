package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.model.*
@Composable fun EveningReportScreen(u: GameUi,vm: GameViewModel){
 val c=u.campaign;val s=u.shift?:return
 Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(28.dp),verticalArrangement=Arrangement.spacedBy(20.dp)){
 Spacer(Modifier.height(32.dp));Text("ВЕЧЕРНИЙ ОТЧЁТ",color=Cyan,style=MaterialTheme.typography.headlineMedium)
 Text("ДЕНЬ ${c.day} • ${if(s.failures==0 && s.successes>0)"ИДЕАЛЬНАЯ СМЕНА" else "СМЕНА ЗАВЕРШЕНА"}",color=Amber)
 Text("Выполнено: ${s.successes}\nПровалено / пропущено: ${s.failures}\nЗарплаты: $${c.roster.sumOf{it.salary}}\nОстаток: $${c.cash}\nРепутация: ${c.reputation}\nБезопасность: ${c.safety.toInt()}%\nДней в долгу: ${c.debtDays}/2",style=Numbers.copy(fontSize=18.sp,lineHeight=32.sp),color=Color.White)
 if(s.failures==0 && s.successes>0)Text("Премия +$500 • +15 REP • усталость снята",color=Green)
 if(c.outcome!=Outcome.PLAYING){Text(if(c.outcome==Outcome.VICTORY)"КОНТРАКТ ВЫПОЛНЕН" else "АГЕНТСТВО ЗАКРЫТО",color=if(c.outcome==Outcome.VICTORY)Green else Red,style=MaterialTheme.typography.headlineSmall);Text("Лицензия: ${c.alp} ALP • Ранг ${if(c.reputation>=500)"S" else if(c.reputation>=350)"B" else if(c.reputation>=250)"C" else "D"}",color=Amber)}
 if(c.outcome==Outcome.PLAYING)Button(onClick=vm::next,modifier=Modifier.fillMaxWidth()){Text("СЛЕДУЮЩИЙ ДЕНЬ")}
 TextButton(onClick={vm.screen("menu")}){Text("ГЛАВНОЕ МЕНЮ / ALP МАГАЗИН")}
 }
}
