package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.remember
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.atan2
import kotlin.math.PI
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.capeops.engine.BossMath
import com.capeops.engine.TravelMath
import com.capeops.engine.ShiftSimulator
import com.capeops.engine.model.*

@Composable
fun CityMapCanvas(s: ShiftState, onMission: (String) -> Unit, modifier: Modifier = Modifier) {
    val animation=rememberInfiniteTransition(label="city")
    val sweep by animation.animateFloat(0f,1f,infiniteRepeatable(tween(4200,easing=LinearEasing)),label="HQ radar")
    val pulse by animation.animateFloat(.35f,1f,infiniteRepeatable(tween(750),RepeatMode.Reverse),label="pin alert")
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
        return m.flightDuration?:if (squad.isEmpty()) 1.0 else TravelMath.duration(squad, m.config.district, s.hq, s.dispatcher,m.config)
    }
    fun color(m: Mission) = when (m.state) {
        MissionState.STAGE2_WAIT -> Green
        MissionState.WAITING -> if (m.remaining < 10) Amber else Red
        else -> Cyan
    }
    BoxWithConstraints(modifier.background(Bg)) {
        val mapWidth = maxWidth
        val mapHeight = maxHeight
        Canvas(Modifier.fillMaxSize().clipToBounds()) {
            val hq = Offset(size.width * .5f, size.height * .5f)
            drawCity(sweep)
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
                    val marker=hq+(point-hq)*ratio
                    val angle=atan2(point.y-hq.y,point.x-hq.x)*180/PI.toFloat()
                    withTransform({rotate(angle,pivot=marker)}){
                        val jet=androidx.compose.ui.graphics.Path().apply{moveTo(marker.x+8.dp.toPx(),marker.y);lineTo(marker.x-5.dp.toPx(),marker.y-5.dp.toPx());lineTo(marker.x-2.dp.toPx(),marker.y);lineTo(marker.x-5.dp.toPx(),marker.y+5.dp.toPx());close()}
                        drawPath(jet,Cyan)
                    }
                    if (m.state == MissionState.EN_ROUTE && m.incomingSquad.isNotEmpty() && m.squad.any { it !in m.incomingSquad })
                        drawCircle(Green, 5.dp.toPx(), point+Offset(18.dp.toPx(), 0f))
                }
                val isBoss=m.config.boss!=null
                drawCircle((if(isBoss)Amber else color(m)).copy(alpha=pulse*(if(isBoss).28f else .1f)),(if(isBoss)30 else 25).dp.toPx(),point)
                drawCircle(Bg.copy(alpha=.92f),18.dp.toPx(),point)
                drawIncidentIcon(incidentIcon(m.config),point,(if(isBoss)16 else 11).dp.toPx(),if(isBoss)Red else color(m))
                if(isBoss){val hp=BossMath.hp(m);for(i in 0..1){val x=point.x-21.dp.toPx()+i*22.dp.toPx();drawLine(Panel,Offset(x,point.y+23.dp.toPx()),Offset(x+19.dp.toPx(),point.y+23.dp.toPx()),3.dp.toPx());drawLine(if(i==0)Red else Amber,Offset(x,point.y+23.dp.toPx()),Offset(x+19.dp.toPx()*(if(i==0)hp.first else hp.second),point.y+23.dp.toPx()),3.dp.toPx())}}
                val total = when (m.state) {
                    MissionState.WAITING -> m.config.wait
                    MissionState.STAGE2_WAIT -> m.config.chain?.wait ?: 20.0
                    MissionState.EN_ROUTE, MissionState.RETURNING -> travel(m)
                    else -> if (m.stage == 2) m.config.chain!!.execution else m.config.execution
                }
                drawCircle(color(m).copy(alpha=.25f), 19.dp.toPx(), point, style=Stroke(2.dp.toPx()))
                drawArc(color(m), -90f, (m.remaining/total).coerceIn(0.0, 1.0).toFloat()*360, false,
                    topLeft=point-Offset(19.dp.toPx(),19.dp.toPx()), size=Size(38.dp.toPx(),38.dp.toPx()), style=Stroke(3.dp.toPx()))
            }
        }
        visible.forEach { mission ->
            val q = positions.getValue(mission.config.id)
            val actionable = mission.state !in listOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED)
            Column(
                Modifier.offset(x=mapWidth*q.x-29.dp, y=mapHeight*q.y-20.dp).width(58.dp)
                    .semantics { contentDescription="${ShiftSimulator.config(mission).title}. ${mission.state.label()}. ${clock(mission.remaining)}" }
                    .clickable(enabled=actionable) { onMission(mission.config.id) },
                horizontalAlignment=Alignment.CenterHorizontally
            ) {
                Box(Modifier.size(40.dp), contentAlignment=Alignment.Center) {
                    Text(mission.config.tier,Modifier.align(Alignment.TopEnd).offset(x=7.dp,y=(-5).dp).background(Panel),color=Amber,style=Numbers.copy(fontSize=9.sp))
                }
                Text(mission.config.boss?.name ?: ShiftSimulator.config(mission).title, color=Color.White, fontSize=9.sp, lineHeight=10.sp,
                    maxLines=2, overflow=TextOverflow.Ellipsis, textAlign=TextAlign.Center)
                Text("${mission.squad.size}/${mission.config.maxSlots} • ${clock(mission.remaining)}",style=Numbers.copy(fontSize=9.sp,lineHeight=12.sp),color=color(mission))
                Text(if(mission.config.boss!=null)"БОСС • ${mission.stage}/2" else if (mission.stage == 2) "ЭТАП 2" else mission.config.type.label(),
                    color=color(mission), fontSize=8.sp, maxLines=1)
            }
        }
        visible.filter { it.state == MissionState.EN_ROUTE || it.state == MissionState.RETURNING }.forEach { m ->
            val q=positions.getValue(m.config.id)
            val ratio=(if(m.state==MissionState.EN_ROUTE) 1-m.remaining/travel(m) else m.remaining/travel(m)).coerceIn(0.0,1.0).toFloat()
            Text("✈ ${clock(m.remaining)}",Modifier.offset(x=(mapWidth*(.5f+(q.x-.5f)*ratio)-22.dp).coerceIn(0.dp,mapWidth-48.dp),y=mapHeight*(.5f+(q.y-.5f)*ratio)-20.dp).background(Panel),color=Cyan,style=Numbers.copy(fontSize=9.sp))
        }
        Text("ДАУНТАУН", Modifier.align(Alignment.TopStart).padding(16.dp), color=Color.Gray, fontSize=10.sp)
        Text("ПРОМЗОНА", Modifier.align(Alignment.TopEnd).padding(16.dp), color=Color.Gray, fontSize=10.sp)
        Text("ПОРТ", Modifier.align(Alignment.CenterStart).offset(y=mapHeight*.06f).padding(start=16.dp), color=Color.Gray, fontSize=10.sp)
        Text("ПРИГОРОД", Modifier.align(Alignment.CenterEnd).offset(y=mapHeight*.06f).padding(end=16.dp), color=Color.Gray, fontSize=10.sp)
        Text("HQ", Modifier.align(Alignment.Center).offset(y=25.dp), color=Cyan, fontSize=12.sp)
    }
}
