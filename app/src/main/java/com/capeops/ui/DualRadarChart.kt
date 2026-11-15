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
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
import kotlin.math.*
@Composable fun DualRadarChart(requirement: Stats,team: Stats,percent: Int?,critical: StatAxis?,modifier: Modifier=Modifier,paper: Boolean=false,centerLabel: String?=null){
 val anim=team.values.map{animateFloatAsState(it.toFloat(),tween(280),label="axis").value}
 val measure=rememberTextMeasurer()
 Box(modifier,contentAlignment=Alignment.Center){
 Canvas(Modifier.fillMaxSize().padding(6.dp)){
    val c=center;val radius=size.minDimension*.31f
    fun point(i: Int,v: Float): Offset {val a=(-90+i*72)*PI/180;return c+Offset((cos(a)*radius*v/10).toFloat(),(sin(a)*radius*v/10).toFloat())}
    fun polygon(v: List<Float>)=Path().apply{v.forEachIndexed{i,f->val p=point(i,f);if(i==0)moveTo(p.x,p.y)else lineTo(p.x,p.y)};close()}
    if(paper)drawPath(polygon(List(5){10f}),Color(0xFF303932))
    for(level in 1..4)drawPath(polygon(List(5){level*2.5f}),if(paper)Paper.copy(alpha=.35f)else Frame.copy(alpha=.3f),style=Stroke(.7.dp.toPx()))
    for(i in 0..4){
       drawLine(Frame.copy(alpha=.4f),c,point(i,10f),.7.dp.toPx())
       val label=listOf("СИЛ","ЛОВ","ИНТ","ХАР","СТО")[i]
       val text=measure.measure(AnnotatedString(label),TextStyle(color=if(paper)Ink else Paper,fontSize=12.sp,fontWeight=FontWeight.Bold))
       val pos=point(i,12.5f)
       drawText(text,topLeft=pos-Offset(text.size.width/2f,text.size.height/2f))
    }
    val req=polygon(requirement.values.map{it.toFloat()});val reqColor=if(paper)Color(0xFFC19B4B)else Amber
    drawPath(req,reqColor.copy(alpha=.32f));drawPath(req,reqColor,style=Stroke(1.3.dp.toPx()))
    val squad=polygon(anim);drawPath(squad,Cyan.copy(alpha=.32f));drawPath(squad,if(paper)Color(0xFF72D4C8)else Cyan,style=Stroke(1.5.dp.toPx()))
    critical?.let{drawCircle(Amber,3.dp.toPx(),point(it.ordinal,10f))}
 }
 if(centerLabel!=null)Text(centerLabel,color=if(paper)Paper else Cyan,style=Numbers.copy(fontSize=16.sp,fontWeight=FontWeight.Bold))
 else if(percent!=null)Text("$percent%",color=if(paper)Paper else Cyan,style=Numbers.copy(fontSize=20.sp,fontWeight=FontWeight.Bold))
 }
}
