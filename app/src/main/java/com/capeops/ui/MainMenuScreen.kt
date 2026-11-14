package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun MainMenuScreen(u: GameUi,vm: GameViewModel){
 var pendingMode by remember{mutableStateOf<Mode?>(null)}
 val c=u.campaign;var dev by remember{mutableStateOf(false)}
 Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(28.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){
 Spacer(Modifier.height(32.dp));Text("CAPE / OPS",color=Cyan,style=MaterialTheme.typography.displaySmall)
 Text("ДИСПЕТЧЕРСКАЯ СЛУЖБА",color=Color.Gray,fontSize=12.sp)
 Text("Пять героев. Один город. 14 дней контракта.",color=Color.White)
 Text("Назначайте отряды на вызовы. Следите за усталостью и безопасностью. Пауза и 2× доступны во время смены. Победа: 14 дней и 250 REP.",color=Color.Gray,fontSize=14.sp)
 if(u.shift!=null && !u.shift.finished)Button(onClick={vm.screen("shift")},modifier=Modifier.fillMaxWidth()){Text("ПРОДОЛЖИТЬ СМЕНУ")}
 else if(c.outcome==Outcome.PLAYING)Button(onClick={vm.screen(if(u.shift?.finished==true)"evening" else "morning")},modifier=Modifier.fillMaxWidth()){Text("ПРОДОЛЖИТЬ • ДЕНЬ ${c.day}")}
 OutlinedButton(onClick=vm::openArchive,modifier=Modifier.fillMaxWidth()){Text("АРХИВ КАМПАНИИ (${c.archive.size})")}
 if(u.shift!=null)OutlinedButton(onClick={vm.screen("journal")},modifier=Modifier.fillMaxWidth()){Text("ЖУРНАЛ СМЕНЫ")}
 Button(onClick={if(CampaignEngine.hasProgress(c,u.shift!=null))pendingMode=Mode.CONTRACT else vm.newGame(Mode.CONTRACT)},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Amber)){Text("НОВЫЙ КОНТРАКТ",color=Bg)}
 OutlinedButton(onClick={if(CampaignEngine.hasProgress(c,u.shift!=null))pendingMode=Mode.ENDLESS else vm.newGame(Mode.ENDLESS,dev)},enabled=dev||"endless" in c.unlocks,modifier=Modifier.fillMaxWidth()){Text("БЕСКОНЕЧНАЯ СМЕНА")}
 Row(verticalAlignment=Alignment.CenterVertically){Switch(dev,{dev=it});Text("Dev: открыть Endless",color=Color.Gray,fontSize=12.sp)}
 HorizontalDivider(color=Color.DarkGray)
 Text("ЛИЦЕНЗИЯ АГЕНТСТВА • ${c.alp} ALP",color=Cyan)
 val labels=mapOf("tech" to "Техно-центр: +1 Интеллект","media" to "Медиа: +1 Харизма, +20% денег","helicopters" to "Вертолёты: −15% полёт","negotiator" to "Переговорщик: −25% штраф безопасности")
 BaseEngine.prices.forEach{(key,cost)->OutlinedButton(onClick={vm.campaign{BaseEngine.unlock(it,key)}},enabled=key !in c.unlocks && c.alp>=cost,modifier=Modifier.fillMaxWidth()){Text("${labels[key]} • ${if(key in c.unlocks)"ОТКРЫТО" else "$cost ALP"}",fontSize=11.sp)}}
 Text("ТИП ШТАБА",color=Color.Gray)
 listOf("standard","tech","media").filter{it=="standard" || it in c.unlocks}.forEach{key->TextButton(onClick={vm.campaign{BaseEngine.hq(it,key)}}){Text((if(c.hq==key)"✓ " else "")+when(key){"tech"->"Техно-центр";"media"->"Медиа-агентство";else->"Стандартный участок"})}}
 listOf("helicopters","negotiator").filter{it in c.unlocks}.forEach{key->Row(verticalAlignment=Alignment.CenterVertically){Checkbox(key in c.dispatcher,{vm.campaign{BaseEngine.dispatcher(it,key)}});Text(labels[key]!!,color=Color.White,fontSize=12.sp)}}
 }
 if(pendingMode!=null)AlertDialog(containerColor=Panel,onDismissRequest={pendingMode=null},
 title={Text(if(pendingMode==Mode.CONTRACT)"Начать новый контракт?" else "Начать бесконечный режим?")},
 text={Text("Текущий забег и его архив будут заменены. Очки лицензии, открытые штабы и перки диспетчера сохранятся.")},
 confirmButton={TextButton(onClick={vm.newGame(pendingMode!!,dev);pendingMode=null}){Text("НАЧАТЬ ЗАНОВО")}},
 dismissButton={TextButton(onClick={pendingMode=null}){Text("ОТМЕНА")}})
}
