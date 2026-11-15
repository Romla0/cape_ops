package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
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
 val openZones=setOf(BossFlow.current(s.defeatedDistrictBosses))
 val visible=s.missions.filter{MissionMath.visible(it,s.elapsed)}
 val assignments=remember(s.missions.map{it.config.id}){mutableMapOf<String,Int>()}
 val animation=rememberInfiniteTransition(label="city radar")
 val sweep by animation.animateFloat(0f,1f,infiniteRepeatable(tween(4500,easing=LinearEasing)),label="sweep")
 val zoneShade=cityAreas.associate{it.zone to animateFloatAsState(if(it.zone !in openZones).68f else 0f,tween(900),label="district unlock").value}
 var previewIds by remember{mutableStateOf<List<String>>(emptyList())}
 var locked by remember{mutableStateOf<CityZone?>(null)}
 val layer=rememberGraphicsLayer();val recorded=remember{intArrayOf(0,0)}
 BoxWithConstraints(modifier.clipToBounds().background(Bg)){
    val width=maxWidth;val height=maxHeight
    val density=LocalDensity.current
    val ww=with(density){width.toPx()};val hh=with(density){height.toPx()}
    var camera by remember{mutableStateOf(MapCamera())}
    fun screen(q: Offset): Offset {val p=MapCameraMath.project(q.x*ww,q.y*hh,ww,hh,camera);return Offset(p.x/ww.coerceAtLeast(1f),p.y/hh.coerceAtLeast(1f))}
    fun focusAreas(areas: List<CityArea>){
       val points=areas.flatMap{area->listOf(cityPoint(area.x,area.y),cityPoint(area.x+area.w,area.y),cityPoint(area.x,area.y+area.d),cityPoint(area.x+area.w,area.y+area.d))}.map{MapPoint(it.x*ww,it.y*hh)}
       camera=MapCameraMath.fit(points,ww,hh,with(density){26.dp.toPx()},with(density){if(openZones.size>1)64.dp.toPx()else 16.dp.toPx()})
    }
    fun focusOpen(){focusAreas(cityAreas.filter{it.zone in openZones})}
    fun focusZone(zone: CityZone){focusAreas(cityAreas.filter{it.zone==zone})}
    LaunchedEffect(ww,hh,openZones){if(ww>0 && hh>0)focusZone(openZones.first())}
    val positions=visible.groupBy{it.config.cityZone?:CityZone.FINANCIAL}.flatMap{(zone,missions)->
       val used=missions.mapNotNull{assignments[it.config.id]}.toMutableSet()
       missions.forEach{m->if(m.config.id !in assignments){val slot=(0..8).firstOrNull{it !in used}?:8;assignments[m.config.id]=slot;used+=slot}}
       missions.map{it.config.id to screen(zonePoint(zone,assignments.getValue(it.config.id)))}
    }.toMap().toMutableMap()
    visible.filter{it.interception}.forEach{fight->
     val target=positions[fight.interceptionTarget]
     if(target!=null){val home=screen(cityPoint(cityHq.x,cityHq.y));var point=(home+target)/2f
      if(kotlin.math.abs((point.x-target.x)*width.value)<52f)point=point.copy(x=(target.x+56f/width.value).coerceIn(.1f,.9f))
      positions[fight.config.id]=point
     }
    }
    Box(Modifier.fillMaxSize()){
    // Nearby pins collapse into one clickable group, never overlapping labels at a small map scale.
    val groups=mutableListOf<CityPin>()
    visible.forEach{m->val q=positions.getValue(m.config.id)
       val index=groups.indexOfFirst{g->if(m.interception || m.config.id.startsWith("district_boss:") || g.missions.any{it.interception || it.config.id.startsWith("district_boss:")})return@indexOfFirst false;val d=q-g.point;sqrt((d.x*width.value).pow(2)+(d.y*height.value).pow(2))<48f}
       if(index<0)groups+=CityPin(listOf(m),q)else{val old=groups[index];groups[index]=CityPin(old.missions+m,(old.point*old.missions.size.toFloat()+q)/(old.missions.size+1).toFloat())}
    }
    var merge=true
    while(merge){
       merge=false
       loop@ for(i in groups.indices)for(j in i+1 until groups.size){val a=groups[i];val b=groups[j];if(a.missions.any{it.interception || it.config.id.startsWith("district_boss:")} || b.missions.any{it.interception || it.config.id.startsWith("district_boss:")})continue;val d=a.point-b.point
          if(sqrt((d.x*width.value).pow(2)+(d.y*height.value).pow(2))<48f){
             groups[i]=CityPin(a.missions+b.missions,(a.point*a.missions.size.toFloat()+b.point*b.missions.size.toFloat())/(a.missions.size+b.missions.size).toFloat());groups.removeAt(j);merge=true;break@loop
          }
       }
    }
    Canvas(Modifier.fillMaxSize()){
       val w=size.width.toInt();val h=size.height.toInt()
       if(recorded[0]!=w || recorded[1]!=h){layer.record{drawCity(0f)};recorded[0]=w;recorded[1]=h}
       withTransform({translate(camera.panX,camera.panY);rotate(camera.angle,center);scale(camera.zoom,camera.zoom,center)}){
       drawLayer(layer)
       cityAreas.forEach{area->val path=cityZonePath(area);val shade=zoneShade.getValue(area.zone)
          drawPath(path,Color(0xFF020D18).copy(alpha=shade))
          drawPath(path,if(area.zone in openZones)Color(0xFF38BDF8).copy(alpha=.8f)else Color(0xFF35616A).copy(alpha=.3f),style=Stroke(if(area.zone in openZones)1.4.dp.toPx()else .7.dp.toPx()))
       }
       }
       val hq=screen(cityPoint(cityHq.x,cityHq.y));val home=Offset(hq.x*size.width,hq.y*size.height)
       drawCircle(Cyan.copy(alpha=(1-sweep)*.16f),sweep*size.minDimension*.4f,home,style=Stroke(1.dp.toPx()))
       visible.filter{it.state in setOf(MissionState.EN_ROUTE,MissionState.RETURNING)}.forEach{m->
          val q=positions.getValue(m.config.id);val end=Offset(q.x*size.width,q.y*size.height)
          val squad=s.heroes.filter{it.id in m.squad};val flight=m.flightDuration?:if(squad.isEmpty())1.0 else TravelMath.duration(squad,m.config.district,s.hq,s.dispatcher,m.config,s.agencyLevels)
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
          if(m.interception){drawLine(Red,q-Offset(7.dp.toPx(),7.dp.toPx()),q+Offset(7.dp.toPx(),7.dp.toPx()),3.dp.toPx());drawLine(Red,q+Offset(-7.dp.toPx(),7.dp.toPx()),q+Offset(7.dp.toPx(),-7.dp.toPx()),3.dp.toPx())}
          else if(g.missions.size==1)drawIncidentIcon(incidentIcon(m.config),q,9.dp.toPx(),color)
       }
    }
    cityAreas.forEach{area->if(area.zone !in openZones && height>=280.dp){val q=screen(cityPoint(area.center.x,area.center.y))
       Column(Modifier.offset(x=width*q.x-42.dp,y=height*q.y-18.dp).width(84.dp).background(Bg.copy(alpha=.83f)).clickable{onPreview();locked=area.zone}.padding(3.dp),horizontalAlignment=Alignment.CenterHorizontally){
          Text(area.zone.title.uppercase(),color=Paper,fontSize=12.sp,lineHeight=14.sp,maxLines=1)
          Text("🔒 ${area.zone.requiredRep} REP · босс",color=PaperDark,fontSize=10.sp,lineHeight=13.sp,maxLines=1)
       }
    }}
    groups.forEach{g->val m=g.missions.first();val q=g.point
       Column(Modifier.offset(x=width*q.x-24.dp,y=height*q.y-24.dp).width(48.dp).semantics{contentDescription=g.missions.joinToString{it.config.title}}.clickable{if(g.missions.size==1)onMission(m.config.id)else{onPreview();previewIds=g.missions.map{it.config.id}}},horizontalAlignment=Alignment.CenterHorizontally){
          Box(Modifier.size(48.dp),contentAlignment=Alignment.Center){
             if(g.missions.size>1)Text("${g.missions.size}",color=Paper,fontSize=16.sp)
             else if(!m.interception)Text(if(m.config.id.startsWith("district_boss:"))if(s.reputation>=BossFlow.requiredRep(m.config.cityZone!!))"!"else"🔒"else if(m.config.intelTarget!=null)"◆"else m.config.tier,Modifier.align(Alignment.TopEnd).background(Panel).padding(horizontal=3.dp),color=Amber,fontSize=12.sp)
          }
          Text(if(m.config.id.startsWith("district_boss:"))"Босс"else "${ceil(g.missions.minOf{it.remaining}).toInt()} с",Modifier.background(Bg.copy(alpha=.9f)).padding(horizontal=3.dp),color=Paper,fontSize=12.sp,lineHeight=14.sp)
       }
    }
    val home=screen(cityPoint(cityHq.x,cityHq.y))
    Text("HQ",Modifier.offset(x=width*home.x-12.dp,y=height*home.y+8.dp).background(Panel).padding(3.dp),color=Amber,fontSize=12.sp)
    }
    val outside=visible.filter{m->val q=positions.getValue(m.config.id);q.x<.06f || q.x>.94f || q.y<.06f || q.y>.86f}
    val sides=outside.groupBy{m->val q=positions.getValue(m.config.id);when{q.x<.06f->"←";q.x>.94f->"→";q.y<.06f->"↑";else->"↓"}}
    sides.forEach{(side,missions)->val first=missions.sortedWith(compareBy<Mission>{if(it.state==MissionState.WAITING)0 else 1}.thenBy{it.remaining}).first()
       val alignment=when(side){"←"->Alignment.CenterStart;"→"->Alignment.CenterEnd;"↑"->Alignment.TopCenter;else->Alignment.BottomCenter}
       TextButton(onClick={focusZone(first.config.cityZone?:CityZone.FINANCIAL);onMission(first.config.id)},modifier=Modifier.align(alignment).padding(bottom=if(side=="↓")54.dp else 0.dp).background(Panel,androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).border(1.dp,Amber,androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),contentPadding=PaddingValues(8.dp)){
          Text("$side ${missions.size} • ${first.config.cityZone?.title?:"Вызов"}",color=Amber,fontSize=11.sp)
       }
    }
    if(openZones.size==1){
     val zone=openZones.first()
     TextButton(onClick={focusZone(zone)},modifier=Modifier.align(Alignment.TopEnd).padding(6.dp).background(Panel.copy(alpha=.94f),androidx.compose.foundation.shape.RoundedCornerShape(10.dp)),contentPadding=PaddingValues(horizontal=10.dp,vertical=5.dp)){
      Text(zone.title,color=Cyan,fontSize=12.sp)
     }
    }else Row(Modifier.align(Alignment.BottomCenter).horizontalScroll(rememberScrollState()).padding(6.dp).background(Panel.copy(alpha=.96f)),verticalAlignment=Alignment.CenterVertically){
     TextButton(onClick={focusOpen()}){Text("Все районы",fontSize=12.sp)}
     cityAreas.filter{it.zone in openZones}.sortedBy{it.zone.requiredRep}.forEach{area->TextButton(onClick={focusZone(area.zone)}){Text(area.zone.title,fontSize=12.sp)}}
    }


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
 if(locked!=null){val zone=locked!!;val boss=com.capeops.data.VoidLeague.get(zone);AlertDialog(onDismissRequest={locked=null},containerColor=Panel,title={Text(zone.title)},text={Text("${zone.requiredRep} REP и победа над боссом\n\n${boss.villain.name} — ${boss.epithet}.\n\nБой доступен в разделе «Лига Пустоты» перед сменой. Нужны все пять героев. После поражения — одна полная штрафная смена перед повторной попыткой.")},confirmButton={TextButton(onClick={locked=null}){Text("ПОНЯТНО")}})}
}
