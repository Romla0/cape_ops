package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun CityMapCanvas(s: ShiftState,onMission:(String)->Unit,modifier: Modifier=Modifier){
 val visible=s.missions.filter{it.spawnAt<=s.elapsed && it.state !in listOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED)}
 fun relative(m: Mission):Offset {val i=m.config.district.ordinal;val n=(m.config.id.hashCode() and Int.MAX_VALUE)%3;return Offset((if(i<2).23f else .76f)+(n-1)*.06f,(if(i==0||i==2).25f else .73f)+(n-1)*.10f)}
 Box(modifier.background(Bg)){
 Canvas(Modifier.fillMaxSize().pointerInput(visible){detectTapGestures{p->visible.minByOrNull{m->val q=relative(m);(Offset(q.x*size.width,q.y*size.height)-p).getDistance()}?.let{m->val q=relative(m);if((Offset(q.x*size.width,q.y*size.height)-p).getDistance()<45.dp.toPx())onMission(m.config.id)}}}){
 val hq=Offset(size.width*.5f,size.height*.5f)
 for(i in 0..3){val x=if(i<2)size.width*.04f else size.width*.54f;val y=if(i==0||i==2)size.height*.06f else size.height*.57f
 drawRoundRect(Panel,Offset(x,y),Size(size.width*.42f,size.height*.36f),CornerRadius(15.dp.toPx()))
 // Roads are functional district boundaries and routes, without decorative noise.
 }
 drawLine(Color(0xFF1F2937),Offset(size.width*.5f,0f),Offset(size.width*.5f,size.height),2.dp.toPx());drawLine(Color(0xFF1F2937),Offset(0f,size.height*.5f),Offset(size.width,size.height*.5f),2.dp.toPx())
 drawCircle(Cyan,12.dp.toPx(),hq);drawCircle(Bg,7.dp.toPx(),hq)
 visible.forEach{m->val q=relative(m);val p=Offset(q.x*size.width,q.y*size.height)
 if(m.squad.isNotEmpty()){
 drawLine(Cyan.copy(alpha=.45f),hq,p,2.dp.toPx())
 val squad=s.heroes.filter{it.id in m.squad};val duration=if(squad.isEmpty())1.0 else TravelMath.duration(squad,m.config.district,s.hq,s.dispatcher)
 val ratio=when(m.state){MissionState.EN_ROUTE->1-m.remaining/duration;MissionState.RETURNING->m.remaining/duration;else->1.0}.coerceIn(0.0,1.0).toFloat()
 drawCircle(Cyan,4.dp.toPx(),hq+(p-hq)*ratio)
 }
 val color=if(m.state in listOf(MissionState.WAITING,MissionState.STAGE2_WAIT))if(m.remaining<10)Amber else Red else Cyan
 drawCircle(Panel,20.dp.toPx(),p);drawCircle(color,18.dp.toPx(),p,style=Stroke(2.dp.toPx()))
 val max=when(m.state){MissionState.WAITING->m.config.wait;MissionState.STAGE2_WAIT->20.0;else->ShiftSimulator.config(m).execution}
 drawArc(color,-90f,(m.remaining/max).coerceIn(0.0,1.0).toFloat()*360,false,topLeft=p-Offset(23.dp.toPx(),23.dp.toPx()),size=Size(46.dp.toPx(),46.dp.toPx()),style=Stroke(2.dp.toPx()))
 drawCircle(color,5.dp.toPx(),p)
 }
 }
 Text("ДАУНТАУН",Modifier.align(Alignment.TopStart).padding(20.dp),color=Color.Gray,fontSize=10.sp)
 Text("ПРОМЗОНА",Modifier.align(Alignment.TopEnd).padding(20.dp),color=Color.Gray,fontSize=10.sp)
 Text("ПОРТ",Modifier.align(Alignment.BottomStart).padding(20.dp),color=Color.Gray,fontSize=10.sp)
 Text("ПРИГОРОД",Modifier.align(Alignment.BottomEnd).padding(20.dp),color=Color.Gray,fontSize=10.sp)
 Text("HQ",Modifier.align(Alignment.Center).offset(y=25.dp),color=Cyan,fontSize=12.sp)
 }
}
