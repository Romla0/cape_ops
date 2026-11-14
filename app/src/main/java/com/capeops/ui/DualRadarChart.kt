package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
import kotlin.math.*
@Composable fun DualRadarChart(requirement: Stats,team: Stats,percent: Int?,critical: StatAxis?,modifier: Modifier=Modifier) {
 val anim=team.values.map{animateFloatAsState(it.toFloat(),tween(280),label="axis").value}
 Box(modifier,contentAlignment=Alignment.Center){
 Canvas(Modifier.fillMaxSize().padding(14.dp)){
 val c=center;val radius=size.minDimension*.46f
 fun point(i: Int,v: Float): Offset {val a=(-90+i*72)*PI/180;return c+Offset((cos(a)*radius*v/10).toFloat(),(sin(a)*radius*v/10).toFloat())}
 fun polygon(v: List<Float>)=Path().apply{v.forEachIndexed{i,f->val p=point(i,f);if(i==0)moveTo(p.x,p.y)else lineTo(p.x,p.y)};close()}
 for(level in 1..4)drawPath(polygon(List(5){level*2.5f}),Color.White.copy(alpha=.12f),style=Stroke(1f))
 for(i in 0..4)drawLine(Color.White.copy(alpha=.15f),c,point(i,10f))
 val req=polygon(requirement.values.map{it.toFloat()});drawPath(req,Red.copy(alpha=.12f));drawPath(req,Red,style=Stroke(2.dp.toPx()))
 val squad=polygon(anim);drawPath(squad,Cyan.copy(alpha=.16f));drawPath(squad,Cyan,style=Stroke(2.dp.toPx()))
 critical?.let{drawCircle(Amber,4.dp.toPx(),point(it.ordinal,10f))}
 }
 if(percent!=null)Text("$percent%",color=Cyan,style=Numbers.copy(fontSize=24.sp))
 }
}
