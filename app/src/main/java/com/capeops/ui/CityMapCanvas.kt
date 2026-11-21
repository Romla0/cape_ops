package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
import kotlin.math.*

/** One district fills the viewport; ground, buildings, routes and pins share the same projection. */
@Composable fun CityMapCanvas(s: ShiftState,onMission:(String)->Unit,modifier: Modifier=Modifier,onPreview:()->Unit={}){
 val zone=BossFlow.current(s)
 val layout=remember(zone){districtMapLayout(zone)}
 val visible=s.missions.filter{MissionMath.visible(it,s.elapsed) && (it.config.cityZone?:zone)==zone}
 val slots=remember(zone){mutableMapOf<String,Int>()}
 BoxWithConstraints(modifier.clipToBounds().background(Bg)){
  val width=maxWidth;val height=maxHeight
  fun normalized(source: Offset): Offset {
   // Pixel and dp ratios are equivalent; this mirrors the image's Crop transform.
   val p=districtArtPointInViewport(width.value,height.value,source)
   return Offset(p.x/width.value.coerceAtLeast(1f),p.y/height.value.coerceAtLeast(1f))
  }
  val ordinary=visible.filter{!it.interception && !it.config.id.startsWith("district_boss:")}
  val used=ordinary.mapNotNull{slots[it.config.id]}.toMutableSet()
  ordinary.forEach{if(it.config.id !in slots){val free=(0..8).firstOrNull{index->index !in used}?:8;slots[it.config.id]=free;used+=free}}
  val positions=visible.associate{m->
   val n=slots[m.config.id]?:0
   val pool=if(m.config.type==MissionType.PATROL)layout.roads else layout.buildings
   m.config.id to if(m.config.id.startsWith("district_boss:"))normalized(layout.boss)else normalized(pool[n%pool.size])
  }.toMutableMap()
  val home=normalized(layout.hq)
  visible.filter{it.interception}.forEach{fight->
   val road=layout.roads[Math.floorMod(fight.config.id.hashCode(),layout.roads.size)]
   positions[fight.config.id]=normalized(road)
  }
  Image(gameArtPainter(layout.art),zone.title,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
  Canvas(Modifier.fillMaxSize()){
   val hq=Offset(home.x*size.width,home.y*size.height)
   visible.filter{it.state in setOf(MissionState.EN_ROUTE,MissionState.RETURNING)}.forEach{m->
    val point=positions.getValue(m.config.id);val end=Offset(point.x*size.width,point.y*size.height)
    val squad=s.heroes.filter{it.id in m.squad}
    val flight=m.flightDuration?:if(squad.isEmpty())1.0 else TravelMath.duration(squad,m.config.district,s.hq,s.dispatcher,m.config,s.agencyLevels)
    val ratio=(if(m.state==MissionState.EN_ROUTE)1-m.remaining/flight else m.remaining/flight).coerceIn(0.0,1.0).toFloat()
    // Route through the hand-authored asphalt anchors instead of crossing roofs.
    val roads=layout.roads.map(::normalized).map{Offset(it.x*size.width,it.y*size.height)}
    val startRoad=roads.minByOrNull{(it-hq).getDistance()}?:hq
    val endRoad=roads.minByOrNull{(it-end).getDistance()}?:end
    val route=listOf(hq,startRoad,Offset(startRoad.x,endRoad.y),endRoad,end).fold(mutableListOf<Offset>()){acc,p->if(acc.lastOrNull()!=p)acc+=p;acc}
    val lengths=route.zipWithNext{a,b->(b-a).getDistance()};val total=lengths.sum().coerceAtLeast(1f)
    var distance=ratio*total;var marker=route.last()
    for(i in lengths.indices){if(distance<=lengths[i]){marker=route[i]+(route[i+1]-route[i])*(distance/lengths[i].coerceAtLeast(1f));break};distance-=lengths[i]}
    val path=Path().apply{moveTo(route.first().x,route.first().y);route.drop(1).forEach{lineTo(it.x,it.y)}}
    drawPath(path,Cyan.copy(alpha=.6f),style=Stroke(1.5.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(),5.dp.toPx()))))
    drawCircle(Paper,4.dp.toPx(),marker)
   }
   visible.forEach{m->val point=positions.getValue(m.config.id);val p=Offset(point.x*size.width,point.y*size.height)
    val boss=m.config.id.startsWith("district_boss:")
    val color=if(m.config.boss!=null)Amber else if(m.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT))Red else Cyan
    drawCircle(color.copy(alpha=.14f),27.dp.toPx(),p)
    drawCircle(Bg,20.dp.toPx(),p);drawCircle(color,20.dp.toPx(),p,style=Stroke(1.5.dp.toPx()))
    if(!boss){val total=when(m.state){MissionState.WAITING->m.config.wait;MissionState.STAGE2_WAIT->m.config.chain?.wait?:20.0;MissionState.EN_ROUTE,MissionState.RETURNING->m.flightDuration?:1.0;else->ShiftSimulator.config(m).execution}
     drawArc(color,-90f,(m.remaining/total).coerceIn(0.0,1.0).toFloat()*360,false,p-Offset(23.dp.toPx(),23.dp.toPx()),Size(46.dp.toPx(),46.dp.toPx()),style=Stroke(2.5.dp.toPx()))
    }
    if(m.interception){drawLine(Red,p-Offset(7.dp.toPx(),7.dp.toPx()),p+Offset(7.dp.toPx(),7.dp.toPx()),3.dp.toPx());drawLine(Red,p+Offset(-7.dp.toPx(),7.dp.toPx()),p+Offset(7.dp.toPx(),-7.dp.toPx()),3.dp.toPx())}
    else drawIncidentIcon(incidentIcon(m.config),p,11.dp.toPx(),color)
   }
  }
  Text(zone.title.uppercase(),Modifier.align(Alignment.TopStart).padding(10.dp).background(Panel.copy(alpha=.94f),RoundedCornerShape(9.dp)).padding(horizontal=12.dp,vertical=8.dp),color=Paper,fontSize=12.sp)
  visible.forEach{m->val point=positions.getValue(m.config.id);val boss=m.config.id.startsWith("district_boss:")
   Column(Modifier.offset(x=width*point.x-36.dp,y=height*point.y-24.dp).width(72.dp).semantics{contentDescription=m.config.title}.clickable{onMission(m.config.id)},horizontalAlignment=Alignment.CenterHorizontally){
    Box(Modifier.size(48.dp),contentAlignment=Alignment.TopEnd){
     if(boss)Text(if((s.isDemo && s.day>=3) || "bosses" in s.cheatUnlocks || s.reputation>=BossFlow.requiredRep(s,zone))"!" else "🔒",Modifier.background(Panel,RoundedCornerShape(5.dp)).padding(2.dp),color=Amber,fontSize=12.sp)
     else if(m.config.intelTarget!=null)Text("◆ УЛИКА",Modifier.background(Panel,RoundedCornerShape(5.dp)).padding(horizontal=3.dp,vertical=1.dp),color=Amber,fontSize=9.sp)
    }
    Text(if(boss)if(s.awaitingBoss)"ЯРОСТЬ" else "Босс" else  "${ceil(m.remaining).toInt()} с",Modifier.background(Bg.copy(alpha=.94f),RoundedCornerShape(5.dp)).padding(horizontal=5.dp,vertical=2.dp),color=if(boss)Amber else Paper,fontSize=12.sp,lineHeight=14.sp)
   }
  }
  if(zone==CityZone.FINANCIAL){
   val art=when(s.headquartersLevel){1->com.capeops.R.drawable.hq_level_1;2->com.capeops.R.drawable.hq_level_2;3->com.capeops.R.drawable.hq_level_3;4->com.capeops.R.drawable.hq_level_4;else->com.capeops.R.drawable.hq_level_5}
   Image(gameArtPainter(art),"Штаб уровня ${s.headquartersLevel}",Modifier.offset(x=width*home.x-48.dp,y=height*home.y-48.dp).size(96.dp,76.dp),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
  }
  Text("ШТАБ",Modifier.offset(x=width*home.x-22.dp,y=height*home.y+10.dp).background(Panel,RoundedCornerShape(6.dp)).padding(5.dp),color=Amber,fontSize=11.sp)
 }
}
