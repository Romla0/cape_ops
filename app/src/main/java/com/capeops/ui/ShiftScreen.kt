package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*

fun shiftClock(seconds: Double): String {
    val value = seconds.coerceAtLeast(0.0).toInt()
    return "%d:%02d".format(java.util.Locale.US, value / 60, value % 60)
}

@Composable fun ShiftScreen(s: ShiftState, day: Int, speed: Int, onSpeed: (Int) -> Unit, onRest: (String) -> Unit, onOpen: (String) -> Unit, onHero: (String) -> Unit = {}, onEnd: () -> Unit = {}, onJournal: () -> Unit = {}, campaign: CampaignState = CampaignState(), onSkipTutorial: () -> Unit = {}) {
    var ending by remember { mutableStateOf(false) }

    // navigationBarsPadding() защищает от наложения на системную панель навигации
    BoxWithConstraints(Modifier.fillMaxSize().background(Bg).padding(horizontal = 10.dp).navigationBarsPadding()) {
        val compact = maxHeight < 650.dp
        val wide = maxWidth > maxHeight

        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("День $day", color = Paper, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(if (s.awaitingBoss) "Босс ждёт поединка" else "Защита города ${s.safety.toInt()}%", color = if (s.awaitingBoss) Amber else Cyan, fontSize = 11.sp)
                    }
                    Text(if (s.awaitingBoss) "ЯРОСТЬ" else if (s.elapsed >= s.duration) "Доп. время" else shiftClock(s.duration - s.elapsed), color = if (s.duration - s.elapsed <= 20 || s.awaitingBoss) Amber else Paper, fontSize = if (s.awaitingBoss) 14.sp else 24.sp, fontWeight = FontWeight.Bold)
                }
                if (!s.awaitingBoss) {
                    LinearProgressIndicator(progress = { (s.elapsed / s.duration).toFloat().coerceIn(0f, 1f) }, color = Cyan, trackColor = Bg, modifier = Modifier.fillMaxWidth().height(3.dp))
                }
            }

            if (s.isDemo && day == 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Учебный день · две миссии", color = Cyan, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = onSkipTutorial) { Text("Пропустить туториал", fontSize = 12.sp) }
                }
            }

            if (s.isDemo && day == 2) {
                Text("Легенда пришла в ваше агентство: Хронос-Прайм. Песок — его слабость.", color = Cyan, fontSize = 12.sp)
            }

            if (s.missions.any { it.config.intelTarget != null && MissionMath.visible(it, s.elapsed) }) {
                Text(
                    "◆ УЛИКА: выполните отмеченную миссию, чтобы получить фрагмент досье босса.",
                    color = Amber,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(9.dp)).padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            Box(Modifier.fillMaxWidth().weight(1f)) {
                CityMapCanvas(bossMapState(s, campaign), { id -> if (id.startsWith("district_boss:")) onOpen("district_boss") else onOpen(id) }, Modifier.fillMaxSize())
            }

            s.events.lastOrNull { it.type == ShiftEventType.STAGE_COMPLETED && s.elapsed - (it.at ?: 0.0) < 4.0 }?.let { event ->
                Text("ЭТАП ${event.stage + 1} · ${s.missions.firstOrNull { it.config.id == event.missionId }?.let { ShiftSimulator.config(it).title } ?: event.title}", color = Cyan, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(10.dp))
            }

            // Убрали фон Panel и скругления, чтобы не было визуального "разделителя"
            Box(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                HeroDock5Slots(s.heroes, onRest, Modifier.fillMaxWidth().height(174.dp), onInspect = onHero, agency = s.agencyLevels, compact = false, slots = if (s.isDemo) 4 else 5)
            }

            // Кнопка: добавлены боковые отступы и увеличен нижний отступ, чтобы приподнять её
            if (!s.awaitingBoss && !(s.isDemo && day == 0)) {
                Button(
                    onClick = { ending = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 24.dp)
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Bg)
                ) {
                    Text("Завершить день", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (ending) {
            AlertDialog(
                onDismissRequest = { ending = false },
                containerColor = Panel,
                title = { Text("Завершить день досрочно?") },
                text = { Text("Досрочное завершение ${campaign.manualClosures + 1}/3. На третьем игра закончится поражением. Видимые вызовы будут пропущены, активные операции — провалены. Ещё не появившиеся задания не учитываются. Зарплаты спишутся полностью.") },
                confirmButton = { TextButton(onClick = { ending = false; onEnd() }) { Text("ЗАВЕРШИТЬ ДЕНЬ", color = Red) } },
                dismissButton = { TextButton(onClick = { ending = false }) { Text("ОСТАТЬСЯ") } }
            )
        }
    }
}
