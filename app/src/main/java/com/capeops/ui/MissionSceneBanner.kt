package com.capeops.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
import com.capeops.engine.BossMath

fun tierColor(tier: String)=when(tier){"D"->Color(0xFF64748B);"C"->Color(0xFF3B82F6);"B"->Purple;else->Amber}
enum class SceneKind { BANK, CHEMICAL_FIRE, TANKER, MONORAIL, BOSS }
fun sceneKind(config: MissionConfig)=when{
    config.type==MissionType.BOSS_VILLAIN->SceneKind.BOSS
    listOf("монорельс","магистрал","каскад","замыкание").any{config.title.contains(it,true)}->SceneKind.MONORAIL
    config.district==District.INDUSTRIAL_ZONE || incidentIcon(config) in listOf(IncidentIcon.FIRE,IncidentIcon.BIOHAZARD)->SceneKind.CHEMICAL_FIRE
    config.district==District.PORT->SceneKind.TANKER
    else->SceneKind.BANK
}
@Composable fun MissionSceneBanner(mission: Mission,modifier: Modifier=Modifier,squad: List<Hero> = emptyList()){
    val art=eventArtResource(mission)
    if(art!=0){androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(art),mission.config.title,modifier.fillMaxWidth().height(108.dp).clip(RoundedCornerShape(10.dp)),contentScale=androidx.compose.ui.layout.ContentScale.Crop);return}
    val boss=mission.config.type==MissionType.BOSS_VILLAIN
    Box(modifier.fillMaxWidth().height(108.dp).clip(RoundedCornerShape(2.dp)).border(1.5.dp,if(boss)Red else tierColor(mission.config.tier),RoundedCornerShape(2.dp))){
        Canvas(Modifier.fillMaxSize()){
            drawRect(Brush.verticalGradient(listOf(Color(0xFF10263B),Bg)))
            withTransform({scale(size.width/430f,size.height/108f,pivot=Offset.Zero)}){
                drawScene(sceneKind(mission.config),mission.config.boss?.id?:mission.config.id)
            }
        }
        if(boss && mission.config.boss!=null)BossPortrait(mission.config.boss.id,mission.config.boss.name,true,Modifier.fillMaxHeight().fillMaxWidth(.42f))
        if(boss){
            val villain=mission.config.boss;val hp=BossMath.hp(mission)
            Column(Modifier.align(Alignment.CenterEnd).fillMaxWidth(.55f).padding(8.dp),verticalArrangement=Arrangement.spacedBy(3.dp)){
                Text(villain?.name?:mission.config.title,color=Amber,fontSize=11.sp,lineHeight=13.sp,maxLines=2)
                Text("АУРА: "+(villain?.aura?.name?:""),color=if(BossMath.suppressed(squad,villain))Green else Red,fontSize=9.sp,lineHeight=11.sp,maxLines=2)
                Text("Уязвимость: "+(villain?.weaknessPowerTags?.joinToString(" / "){it.label()}?:""),color=Cyan,fontSize=8.sp,lineHeight=10.sp,maxLines=2)
                Text("HP • ФАЗА ${mission.stage}/2",color=Color.White,style=Numbers.copy(fontSize=9.sp,lineHeight=11.sp))
                Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    LinearProgressIndicator(progress={hp.first},modifier=Modifier.weight(1f).height(4.dp),color=Red,trackColor=Panel)
                    LinearProgressIndicator(progress={hp.second},modifier=Modifier.weight(1f).height(4.dp),color=Amber,trackColor=Panel)
                }
            }
        }
    }
}
private fun DrawScope.poly(color: Color,vararg xy: Float){drawPath(Path().apply{for(i in xy.indices step 2)if(i==0)moveTo(xy[i],xy[i+1])else lineTo(xy[i],xy[i+1]);close()},color)}
fun DrawScope.drawScene(kind: SceneKind,variant: String){
    val steel=Color(0xFF34516B);val stone=Color(0xFF233B52)
    when(kind){
        SceneKind.BANK->{
            for(i in 0..9){val x=i*46f;val h=14f+(i*17%36);drawRect(Color(0xFF101D30),Offset(x,65-h),Size(32f,h));for(j in 0..2)drawRect(Cyan.copy(alpha=.12f),Offset(x+6+j*8,57-h),Size(3f,3f))}
            poly(Cyan.copy(alpha=.08f),43f,95f,116f,7f,173f,7f);poly(Cyan.copy(alpha=.08f),363f,95f,239f,4f,286f,4f)
            poly(stone,100f,42f,214f,12f,328f,42f);drawLine(steel,Offset(99f,43f),Offset(329f,43f),2f)
            drawRect(stone,Offset(115f,43f),Size(198f,48f));drawRect(Bg,Offset(193f,54f),Size(44f,37f))
            for(x in listOf(128f,164f,260f,296f)){drawRect(Color(0xFF8096A4),Offset(x,47f),Size(10f,42f));drawLine(Color(0xFFB6C3CB),Offset(x,47f),Offset(x,88f),2f)}
            drawLine(steel,Offset(99f,93f),Offset(330f,93f),4f);drawLine(steel,Offset(89f,99f),Offset(340f,99f),4f)
            drawRect(Color(0xFF1F344B),Offset(23f,77f),Size(69f,22f));drawRect(Color(0xFF385A73),Offset(42f,68f),Size(37f,17f));drawRect(Cyan.copy(alpha=.4f),Offset(50f,71f),Size(21f,9f))
            drawCircle(Color.Black,7f,Offset(38f,99f));drawCircle(Color.Black,7f,Offset(80f,99f));drawRect(Red,Offset(47f,64f),Size(9f,4f));drawRect(Cyan,Offset(59f,64f),Size(9f,4f))
            drawLine(Red.copy(alpha=.5f),Offset(358f,95f),Offset(395f,95f),3f);drawLine(Cyan.copy(alpha=.5f),Offset(356f,88f),Offset(395f,88f),2f)
        }
        SceneKind.CHEMICAL_FIRE->{
            for(i in 0..6)drawCircle(Green.copy(alpha=.10f),19f+i*2,Offset(115f+i*38,23f+(i%2)*6))
            for(x in listOf(66f,272f)){val tower=Path().apply{moveTo(x,91f);cubicTo(x+18,68f,x+22,39f,x+12,22f);lineTo(x+50,22f);cubicTo(x+40,50f,x+44,70f,x+65,91f);close()};drawPath(tower,stone);drawPath(tower,steel,style=Stroke(1.5f));drawOval(steel,Offset(x+12,17f),Size(38f,10f),style=Stroke(2f))}
            for(x in listOf(150f,205f)){drawRoundRect(Color(0xFF3B4B4E),Offset(x,50f),Size(40f,45f),CornerRadius(18f));drawLine(Amber.copy(alpha=.45f),Offset(x,74f),Offset(x+40,74f),3f)}
            drawLine(steel,Offset(45f,83f),Offset(386f,83f),5f)
            for(i in 0..4)drawIncidentIcon(IncidentIcon.FIRE,Offset(139f+i*34,82f-(i%2)*15),15f+(i%2)*8,Red)
            drawRect(Color(0xFF5F4D27),Offset(0f,100f),Size(430f,8f));for(i in 0..35)drawLine(Amber.copy(alpha=.7f),Offset(i*14f,108f),Offset(i*14f+8,100f),4f)
        }
        SceneKind.TANKER->{
            drawRect(Color(0xFF072A40),Offset(0f,72f),Size(430f,36f));for(i in 0..5)for(j in 0..7)drawArc(Cyan.copy(alpha=.22f),0f,120f,false,Offset(j*57f+i*3,76f+i*6),Size(28f,5f),style=Stroke(1f))
            poly(Color(0xFF263E53),52f,63f,351f,63f,322f,91f,83f,91f);drawLine(Cyan.copy(alpha=.6f),Offset(62f,65f),Offset(341f,65f),1f)
            for(i in 0..6)drawRect(if(i%2==0)Color(0xFF3B6470)else Color(0xFF76603E),Offset(100f+i*28,44f),Size(25f,18f))
            drawRect(stone,Offset(74f,28f),Size(45f,35f));for(i in 0..3)drawRect(Cyan.copy(alpha=.6f),Offset(79f+i*8,33f),Size(5f,6f))
            drawLine(steel,Offset(372f,75f),Offset(372f,12f),6f);drawLine(Amber.copy(alpha=.7f),Offset(337f,22f),Offset(416f,22f),4f);drawLine(steel,Offset(372f,6f),Offset(415f,22f),2f);drawLine(Amber,Offset(405f,22f),Offset(405f,57f),1f)
            poly(Bg,225f,64f,238f,75f,232f,87f,221f,78f);drawIncidentIcon(IncidentIcon.BOLT,Offset(244f,71f),10f,Amber)
        }
        SceneKind.MONORAIL->{
            for(i in 0..9)drawRect(Color(0xFF17273A),Offset(i*47f,25f+(i%3)*9),Size(28f,66f))
            for(x in listOf(55f,167f,285f,398f))drawRect(steel,Offset(x,62f),Size(9f,46f))
            drawLine(stone,Offset(0f,68f),Offset(430f,68f),10f);drawLine(Cyan.copy(alpha=.5f),Offset(0f,62f),Offset(430f,62f),2f)
            drawRoundRect(Color(0xFF627D92),Offset(92f,30f),Size(245f,31f),CornerRadius(15f));drawLine(Amber,Offset(104f,55f),Offset(326f,55f),2f)
            for(i in 0..8)drawRect(Color(0xFF164765),Offset(108f+i*24,36f),Size(17f,12f))
            drawIncidentIcon(IncidentIcon.BOLT,Offset(152f,80f),13f,Amber);drawIncidentIcon(IncidentIcon.BOLT,Offset(295f,21f),10f,Cyan)
            for(i in 0..3)drawLine(Cyan.copy(alpha=.35f),Offset(25f,34f+i*7),Offset(80f-i*10,34f+i*7),1.5f)
        }
        SceneKind.BOSS->drawVillainPortrait(variant,Offset(90f,53f),43f)
    }
}
fun DrawScope.drawVillainPortrait(id: String,c: Offset,r: Float){
    val magma=id.contains("magma");val mind=id.contains("mind");val omega=id.contains("omega")
    val tint=if(magma)Amber else if(mind)Purple else if(omega)Red else Cyan
    for(i in 0..2)drawCircle(tint.copy(alpha=.09f*(3-i)),r*(1.0f+i*.45f),c)
    for(i in 0..7){val a=i*Math.PI/4;val p=c+Offset(kotlin.math.cos(a).toFloat()*r*1.5f,kotlin.math.sin(a).toFloat()*r);drawLine(tint.copy(alpha=.5f),p,c+Offset((p.x-c.x)*.7f,(p.y-c.y)*.6f),1.2f)}
    val face=Path().apply{moveTo(c.x-r*.6f,c.y-r*.7f);lineTo(c.x,c.y-r);lineTo(c.x+r*.6f,c.y-r*.7f);lineTo(c.x+r*.45f,c.y+r*.6f);lineTo(c.x,c.y+r);lineTo(c.x-r*.45f,c.y+r*.6f);close()}
    drawPath(face,if(magma)Color(0xFF4B281E)else Color(0xFF152035));drawPath(face,tint,style=Stroke(1.4f))
    if(mind){drawCircle(tint,9f,c+Offset(0f,-r*.45f));drawCircle(Amber,3f,c+Offset(0f,-r*.45f))}
    if(magma)for(i in -1..1)drawLine(Amber,c+Offset(i*r*.2f,-r*.6f),c+Offset(i*r*.3f,r*.65f),2f)
    if(!mind && !magma){
        if(omega)drawIncidentIcon(IncidentIcon.BOSS,c,r*.65f,tint)
        else{
            for(dx in listOf(-.25f,.25f)){drawCircle(Color(0xFF7BC9E7),r*.18f,c+Offset(dx*r,0f),style=Stroke(3f));drawCircle(Red,r*.06f,c+Offset(dx*r,0f))}
            for(i in 0..3)drawLine(tint,c+Offset(-r*.25f,r*(.3f+i*.1f)),c+Offset(r*.25f,r*(.3f+i*.1f)),1.3f)
            drawLine(tint,c+Offset(0f,-r),c+Offset(0f,-r*1.2f),2f);drawCircle(Red,3f,c+Offset(0f,-r*1.2f))
        }
    }
    else{drawLine(tint,c+Offset(-r*.4f,-r*.05f),c+Offset(-r*.1f,0f),3f);drawLine(tint,c+Offset(r*.1f,0f),c+Offset(r*.4f,-r*.05f),3f)}
}
