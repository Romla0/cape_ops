package com.capeops.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.capeops.engine.TravelMath
import com.capeops.engine.ShiftSimulator
import com.capeops.engine.model.*

@Composable
fun CityMapCanvas(s: ShiftState, onMission: (String) -> Unit, modifier: Modifier = Modifier) {
    val visible = s.missions.filter {
        it.spawnAt <= s.elapsed && it.state !in listOf(MissionState.SUCCESS, MissionState.FAILED, MissionState.IGNORED)
    }
    // Preserve a mission's location through both CHAIN stages. Reuse slots only after a pin disappears.
    val assignments = remember(s.missions.map { it.config.id }) { mutableMapOf<String, Int>() }
    val positions = remember(visible.map { it.config.id }) {
        visible.groupBy { it.config.district }.values.forEach { missions ->
            val used = missions.mapNotNull { assignments[it.config.id] }.toMutableSet()
            missions.filter { it.config.id !in assignments }.forEach { mission ->
                val slot = (0..8).firstOrNull { it !in used } ?: 8
                assignments[mission.config.id] = slot
                used += slot
            }
        }
        visible.associate { mission ->
            val district = mission.config.district.ordinal
            val slot = assignments.getValue(mission.config.id)
            mission.config.id to Offset(
                (if (district < 2) .12f else .60f) + (slot % 3) * .14f,
                (if (district == 0 || district == 2) .14f else .64f) + (slot / 3) * .11f
            )
        }
    }
    fun travel(m: Mission): Double {
        val ids = if (m.state == MissionState.EN_ROUTE && m.incomingSquad.isNotEmpty()) m.incomingSquad else m.squad
        val squad = s.heroes.filter { it.id in ids }
        return if (squad.isEmpty()) 1.0 else TravelMath.duration(squad, m.config.district, s.hq, s.dispatcher)
    }
    fun color(m: Mission) = when (m.state) {
        MissionState.STAGE2_WAIT -> Green
        MissionState.WAITING -> if (m.remaining < 10) Amber else Red
        else -> Cyan
    }
    BoxWithConstraints(modifier.background(Bg)) {
        val mapWidth = maxWidth
        val mapHeight = maxHeight
        Canvas(Modifier.fillMaxSize()) {
            val hq = Offset(size.width * .5f, size.height * .5f)
            for (i in 0..3) {
                val x = if (i < 2) .04f else .54f
                val y = if (i == 0 || i == 2) .06f else .57f
                drawRoundRect(Panel, Offset(size.width*x, size.height*y),
                    Size(size.width*.42f, size.height*.39f), CornerRadius(15.dp.toPx()))
            }
            drawLine(Color(0xFF1F2937), Offset(size.width*.5f, 0f), Offset(size.width*.5f, size.height), 2.dp.toPx())
            drawLine(Color(0xFF1F2937), Offset(0f, size.height*.5f), Offset(size.width, size.height*.5f), 2.dp.toPx())
            drawCircle(Cyan, 12.dp.toPx(), hq)
            drawCircle(Bg, 7.dp.toPx(), hq)
            visible.forEach { m ->
                val q = positions.getValue(m.config.id)
                val point = Offset(q.x*size.width, q.y*size.height)
                if (m.squad.isNotEmpty()) {
                    drawLine(Cyan.copy(alpha=.45f), hq, point, 2.dp.toPx())
                    val ratio = when (m.state) {
                        MissionState.EN_ROUTE -> 1-m.remaining/travel(m)
                        MissionState.RETURNING -> m.remaining/travel(m)
                        else -> 1.0
                    }.coerceIn(0.0, 1.0).toFloat()
                    drawCircle(Cyan, 4.dp.toPx(), hq+(point-hq)*ratio)
                    if (m.state == MissionState.EN_ROUTE && m.incomingSquad.isNotEmpty() && m.squad.any { it !in m.incomingSquad })
                        drawCircle(Green, 5.dp.toPx(), point+Offset(18.dp.toPx(), 0f))
                }
                drawCircle(Panel, 18.dp.toPx(), point)
                val total = when (m.state) {
                    MissionState.WAITING -> m.config.wait
                    MissionState.STAGE2_WAIT -> m.config.chain?.wait ?: 20.0
                    MissionState.EN_ROUTE, MissionState.RETURNING -> travel(m)
                    else -> if (m.stage == 2) m.config.chain!!.execution else m.config.execution
                }
                drawCircle(color(m).copy(alpha=.25f), 19.dp.toPx(), point, style=Stroke(2.dp.toPx()))
                drawArc(color(m), -90f, (m.remaining/total).coerceIn(0.0, 1.0).toFloat()*360, false,
                    topLeft=point-Offset(19.dp.toPx(),19.dp.toPx()), size=Size(38.dp.toPx(),38.dp.toPx()), style=Stroke(2.dp.toPx()))
            }
        }
        visible.forEach { mission ->
            val q = positions.getValue(mission.config.id)
            val actionable = mission.state in listOf(MissionState.WAITING, MissionState.STAGE2_WAIT)
            Column(
                Modifier.offset(x=mapWidth*q.x-29.dp, y=mapHeight*q.y-20.dp).width(58.dp)
                    .semantics { contentDescription="${ShiftSimulator.config(mission).title}. ${mission.state.label()}. ${clock(mission.remaining)}" }
                    .clickable(enabled=actionable) { onMission(mission.config.id) },
                horizontalAlignment=Alignment.CenterHorizontally
            ) {
                Box(Modifier.size(40.dp), contentAlignment=Alignment.Center) {
                    Text(clock(mission.remaining).removeSuffix("s"), color=color(mission), style=Numbers.copy(fontSize=10.sp))
                }
                Text(ShiftSimulator.config(mission).title, color=Color.White, fontSize=9.sp, lineHeight=10.sp,
                    maxLines=2, overflow=TextOverflow.Ellipsis, textAlign=TextAlign.Center)
                Text(if (mission.stage == 2) "ЭТАП 2" else mission.config.type.label(),
                    color=color(mission), fontSize=8.sp, maxLines=1)
            }
        }
        Text("ДАУНТАУН", Modifier.align(Alignment.TopStart).padding(16.dp), color=Color.Gray, fontSize=10.sp)
        Text("ПРОМЗОНА", Modifier.align(Alignment.TopEnd).padding(16.dp), color=Color.Gray, fontSize=10.sp)
        Text("ПОРТ", Modifier.align(Alignment.CenterStart).offset(y=mapHeight*.06f).padding(start=16.dp), color=Color.Gray, fontSize=10.sp)
        Text("ПРИГОРОД", Modifier.align(Alignment.CenterEnd).offset(y=mapHeight*.06f).padding(end=16.dp), color=Color.Gray, fontSize=10.sp)
        Text("HQ", Modifier.align(Alignment.Center).offset(y=25.dp), color=Cyan, fontSize=12.sp)
    }
}
