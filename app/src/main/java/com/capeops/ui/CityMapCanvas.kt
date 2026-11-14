package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
import kotlin.math.*

private data class CityPin(val missions: List<Mission>,val point: Offset)
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun CityMapCanvas(s: ShiftState,onMission:(String)->Unit,modifier: Modifier=Modifier,onPreview:()->Unit={}){
 val peak=CityProgress.peak(s)
 val visible=s.missions.filter{MissionMath.visible(it,s.elapsed)}
 val assignments=remember(s.missions.map{it.config.id}){mutableMapOf<String,Int>()}
 val animation=rememberInfiniteTransition(label="city radar")
 val sweep by animation.animateFloat(0f,1f,infiniteRepeatable(tween(4500,easing=LinearEasing)),label="sweep")
 val zoneShade=cityAreas.associate{it.zone to animateFloatAsState(if(it.zone.requiredRep>peak).68f else 0f,tween(900),label="district unlock").value}
 var previewIds by remember{mutableStateOf<List<String>>(emptyList())}
 var locked by remember{mutableStateOf<CityZone?>(null)}
 val layer=rememberGraphicsLayer();val recorded=remember{intArrayOf(0,0)}
 BoxWithConstraints(modifier.clipToBounds().background(Bg)){
    val width=maxWidth;val height=maxHeight
    val positions=visible.groupBy{it.config.cityZone?:CityZone.FINANCIAL}.flatMap{(zone,missions)->
       val used=missions.mapNotNull{assignments[it.config.id]}.toMutableSet()
       missions.forEach{m->if(m.config.id !in assignments){val slot=(0..8).firstOrNull{it !in used}?:8;assignments[m.config.id]=slot;used+=slot}}
       missions.map{it.config.id to zonePoint(zone,assignments.getValue(it.config.id))}
    }.toMap()
    // Nearby pins collapse into one clickable group, never overlapping labels at a small map scale.
    val groups=mutableListOf<CityPin>()
    visible.forEach{m->val q=positions.getValue(m.config.id)
       val index=groups.indexOfFirst{g->val d=q-g.point;sqrt((d.x*width.value).pow(2)+(d.y*height.value).pow(2))<48f}
       if(index<0)groups+=CityPin(listOf(m),q)else{val old=groups[index];groups[index]=CityPin(old.missions+m,(old.point*old.missions.size.toFloat()+q)/(old.missions.size+1).toFloat())}
    }
    var merge=true
    while(merge){
       merge=false
       loop@ for(i in groups.indices)for(j in i+1 until groups.size){val a=groups[i];val b=groups[j];val d=a.point-b.point
          if(sqrt((d.x*width.value).pow(2)+(d.y*height.value).pow(2))<48f){
             groups[i]=CityPin(a.missions+b.missions,(a.point*a.missions.size.toFloat()+b.point*b.missions.size.toFloat())/(a.missions.size+b.missions.size).toFloat());groups.removeAt(j);merge=true;break@loop
          }
       }
    }
    Canvas(Modifier.fillMaxSize()){
       val w=size.width.toInt();val h=size.height.toInt()
       if(recorded[0]!=w || recorded[1]!=h){layer.record{drawCity(0f)};recorded[0]=w;recorded[1]=h}
       drawLayer(layer)
       cityAreas.forEach{area->val path=cityZonePath(area);val shade=zoneShade.getValue(area.zone)
          drawPath(path,Color(0xFF020D18).copy(alpha=shade))
          drawPath(path,if(area.zone.requiredRep<=peak)Color(0xFF38BDF8).copy(alpha=.8f)else Color(0xFF35616A).copy(alpha=.3f),style=Stroke(if(area.zone.requiredRep<=peak)1.4.dp.toPx()else .7.dp.toPx()))
       }
       val hq=cityPoint(cityHq.x,cityHq.y);val home=Offset(hq.x*size.width,hq.y*size.height)
       drawCircle(Cyan.copy(alpha=(1-sweep)*.16f),sweep*size.minDimension*.4f,home,style=Stroke(1.dp.toPx()))
       visible.filter{it.state in setOf(MissionState.EN_ROUTE,MissionState.RETURNING)}.forEach{m->
          val q=positions.getValue(m.config.id);val end=Offset(q.x*size.width,q.y*size.height)
          val squad=s.heroes.filter{it.id in m.squad};val flight=m.flightDuration?:if(squad.isEmpty())1.0 else TravelMath.duration(squad,m.config.district,s.hq,s.dispatcher,m.config)
          val ratio=(if(m.state==MissionState.EN_ROUTE)1-m.remaining/flight else m.remaining/flight).coerceIn(0.0,1.0).toFloat()
          val marker=home+(end-home)*ratio
          drawLine(Cyan.copy(alpha=.4f),home,end,1.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(),5.dp.toPx())))
          val a=atan2(end.y-home.y,end.x-home.x)*180/PI.toFloat()+if(m.state==MissionState.RETURNING)180 else 0
          withTransform({rotate(a,marker)}){drawPath(Path().apply{moveTo(marker.x+7.dp.toPx(),marker.y);lineTo(marker.x-5.dp.toPx(),marker.y-4.dp.toPx());lineTo(marker.x-2.dp.toPx(),marker.y);lineTo(marker.x-5.dp.toPx(),marker.y+4.dp.toPx());close()},Paper)}
       }
       groups.forEach{g->val m=g.missions.first();val q=Offset(g.point.x*size.width,g.point.y*size.height)
          val color=if(m.config.boss!=null)Amber else if(m.state==MissionState.WAITING)Red else Cyan
          drawCircle(color.copy(alpha=.16f),22.dp.toPx(),q);drawCircle(Bg,17.dp.toPx(),q);drawCircle(Paper,17.dp.toPx(),q,style=Stroke(1.dp.toPx()))
          val total=when(m.state){MissionState.WAITING->m.config.wait;MissionState.STAGE2_WAIT->m.config.chain?.wait?:20.0;MissionState.EN_ROUTE,MissionState.RETURNING->m.flightDuration?:1.0;else->ShiftSimulator.config(m).execution}
          drawArc(color,-90f,(m.remaining/total).coerceIn(0.0,1.0).toFloat()*360,false,q-Offset(19.dp.toPx(),19.dp.toPx()),Size(38.dp.toPx(),38.dp.toPx()),style=Stroke(2.5.dp.toPx()))
          if(g.missions.size==1)drawIncidentIcon(incidentIcon(m.config),q,9.dp.toPx(),color)
       }
    }
    cityAreas.forEach{area->if(area.zone.requiredRep>peak){val q=cityPoint(area.center.x,area.center.y)
       Column(Modifier.offset(x=width*q.x-42.dp,y=height*q.y-18.dp).width(84.dp).background(Bg.copy(alpha=.83f)).clickable{onPreview();locked=area.zone}.padding(3.dp),horizontalAlignment=Alignment.CenterHorizontally){
          Text(when(area.zone){CityZone.HELLS_KITCHEN->"КУХНЯ";CityZone.WEST_SIDE->"ВЕСТ-САЙД";CityZone.EAST_SIDE->"ИСТ-САЙД";CityZone.FINANCIAL->"СИТИ";else->area.zone.title.uppercase()},color=Paper,fontSize=12.sp,lineHeight=14.sp,maxLines=1)
          Text("🔒 ${area.zone.requiredRep} REP",color=PaperDark,fontSize=12.sp,lineHeight=14.sp,maxLines=1)
       }
    }}
    groups.forEach{g->val m=g.missions.first();val q=g.point
       Column(Modifier.offset(x=width*q.x-24.dp,y=height*q.y-24.dp).width(48.dp).semantics{contentDescription=g.missions.joinToString{it.config.title}}.clickable{onPreview();previewIds=g.missions.map{it.config.id}},horizontalAlignment=Alignment.CenterHorizontally){
          Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){
             if(g.missions.size>1)Text("${g.missions.size}",color=Paper,fontSize=16.sp)
             else Text(m.config.tier,Modifier.align(Alignment.TopEnd).background(Panel).padding(horizontal=3.dp),color=Amber,fontSize=12.sp)
          }
          Text(clock(g.missions.minOf{it.remaining}),Modifier.background(Bg.copy(alpha=.9f)).padding(horizontal=3.dp),color=Paper,fontSize=12.sp,lineHeight=14.sp)
       }
    }
    val home=cityPoint(cityHq.x,cityHq.y)
    Text("HQ",Modifier.offset(x=width*home.x-12.dp,y=height*home.y+8.dp).background(Panel).padding(3.dp),color=Amber,fontSize=12.sp)
 }
 val previews=visible.filter{it.config.id in previewIds}
 if(previews.isNotEmpty())ModalBottomSheet(onDismissRequest={previewIds=emptyList()},containerColor=Panel){
    Column(Modifier.fillMaxWidth().padding(horizontal=20.dp).navigationBarsPadding(),verticalArrangement=Arrangement.spacedBy(12.dp)){
       previews.forEach{m->
          Text(m.config.title,color=Paper,fontSize=20.sp)
          Text("${m.config.cityZone?.title?:"Стартовый район"} • ${m.config.tier} / ${m.config.type.label()} • ${m.state.label()}",color=Cyan,fontSize=12.sp)
          Text(m.config.briefing,color=Paper,fontSize=14.sp,lineHeight=20.sp)
          Text("${clock(m.remaining)} • $${m.config.cash} • ${m.config.reputation} REP",color=Amber,fontSize=14.sp)
          Button(onClick={previewIds=emptyList();onMission(m.config.id)},modifier=Modifier.fillMaxWidth()){Text("ОТКРЫТЬ ЗАДАНИЕ →")}
       }
       Spacer(Modifier.height(16.dp))
    }
 }
 if(locked!=null){val zone=locked!!;AlertDialog(onDismissRequest={locked=null},containerColor=Panel,title={Text(zone.title)},text={Text("Вне юрисдикции. Нужно ${zone.requiredRep} REP.\n\n"+when(zone.requiredRep){50->"Откроются соседние кварталы, вызовы C/B и награды от $400.";150->"Центральные кварталы и очередь до четырёх вызовов.";else->"Полное покрытие города и сложные вызовы B/A/S."}+"\n\nУже открытые районы сохраняются при снижении репутации.")},confirmButton={TextButton(onClick={locked=null}){Text("ПОНЯТНО")}})}
}
