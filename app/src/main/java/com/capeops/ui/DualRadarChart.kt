package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
import kotlin.math.*
@Composable fun DualRadarChart(requirement: Stats,team: Stats,percent: Int?,critical: StatAxis?,modifier: Modifier=Modifier,paper: Boolean=false,centerLabel: String?=null,onAxisTap:((StatAxis)->Unit)?=null){
 val anim=team.values.map{animateFloatAsState(it.toFloat(),tween(280),label="axis").value}
 val measure=rememberTextMeasurer()
 val currentAxisTap by rememberUpdatedState(onAxisTap)
 BoxWithConstraints(modifier){
 val density=LocalDensity.current
 val ww=with(density){maxWidth.toPx()};val hh=with(density){maxHeight.toPx()}
 val labelRadius=minOf(ww-12*density.density,hh-12*density.density)*.38f*1.18f
 Canvas(Modifier.fillMaxSize().padding(6.dp).pointerInput(onAxisTap!=null){if(onAxisTap!=null)detectTapGestures{point->val dx=point.x-size.width/2;val dy=point.y-size.height/2;if(kotlin.math.sqrt(dx*dx+dy*dy)>12.dp.toPx()){val degrees=(atan2(dy,dx)*180/PI+450)%360;val index=(degrees/72).roundToInt()%5;currentAxisTap?.invoke(StatAxis.entries[index])}}}){
    val c=center;val radius=size.minDimension*.38f
    fun point(i: Int,v: Float): Offset {val a=(-90+i*72)*PI/180;return c+Offset((cos(a)*radius*v/10).toFloat(),(sin(a)*radius*v/10).toFloat())}
    fun polygon(v: List<Float>)=Path().apply{v.forEachIndexed{i,f->val p=point(i,f);if(i==0)moveTo(p.x,p.y)else lineTo(p.x,p.y)};close()}
    if(paper)drawPath(polygon(List(5){10f}),Color(0xFF303932))
    for(level in 1..4)drawPath(polygon(List(5){level*2.5f}),if(paper)Paper.copy(alpha=.35f)else Frame.copy(alpha=.3f),style=Stroke(.7.dp.toPx()))
    for(i in 0..4){
       drawLine(Frame.copy(alpha=.4f),c,point(i,10f),.7.dp.toPx())
       val label=listOf("СИЛ","ЛОВ","ИНТ","ХАР","СТО")[i]
       val text=measure.measure(AnnotatedString(label),TextStyle(color=if(paper)Ink else Paper,fontSize=12.sp,fontWeight=FontWeight.Bold))
       val pos=point(i,12.5f)
       if(onAxisTap==null)drawText(text,topLeft=Offset((pos.x-text.size.width/2f).coerceIn(0f,(size.width-text.size.width).coerceAtLeast(0f)),(pos.y-text.size.height/2f).coerceIn(0f,(size.height-text.size.height).coerceAtLeast(0f))))
    }
    val req=polygon(requirement.values.map{it.toFloat()});val reqColor=if(paper)Color(0xFFC19B4B)else Amber
    drawPath(req,reqColor.copy(alpha=.32f));drawPath(req,reqColor,style=Stroke(1.3.dp.toPx()))
    val squad=polygon(anim);drawPath(squad,Cyan.copy(alpha=.32f));drawPath(squad,if(paper)Color(0xFF72D4C8)else Cyan,style=Stroke(1.5.dp.toPx()))
    critical?.let{drawCircle(Amber,3.dp.toPx(),point(it.ordinal,10f))}
 }
 if(onAxisTap!=null)StatAxis.entries.forEachIndexed{i,axis->
  val angle=(-90+i*72)*PI/180
  val x=ww/2+cos(angle).toFloat()*labelRadius
  val y=hh/2+sin(angle).toFloat()*labelRadius
  Box(Modifier.offset{IntOffset((x-with(density){28.dp.toPx()}).roundToInt(),(y-with(density){17.dp.toPx()}).roundToInt())}.width(56.dp).height(34.dp).background(if(axis==critical)Amber.copy(alpha=.18f)else Panel,androidx.compose.foundation.shape.RoundedCornerShape(11.dp)).border(1.dp,if(axis==critical)Amber else Cyan.copy(alpha=.5f),androidx.compose.foundation.shape.RoundedCornerShape(11.dp)).semantics{contentDescription="Требования: ${axis.label()}"}.clickable{onAxisTap(axis)},contentAlignment=Alignment.Center){Text(listOf("СИЛ","ЛОВ","ИНТ","ХАР","СТО")[i],color=if(axis==critical)Amber else Paper,fontSize=12.sp,fontWeight=FontWeight.Bold)}
 }
 if(centerLabel!=null)Text(centerLabel,modifier=Modifier.align(Alignment.Center),color=if(paper)Paper else Cyan,style=Numbers.copy(fontSize=16.sp,fontWeight=FontWeight.Bold))
 else if(percent!=null)Text("$percent%",modifier=Modifier.align(Alignment.Center),color=if(paper)Paper else Cyan,style=Numbers.copy(fontSize=20.sp,fontWeight=FontWeight.Bold))
 }
}
