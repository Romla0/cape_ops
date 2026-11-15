package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.res.imageResource
import com.capeops.engine.HeroRules
import com.capeops.engine.model.*
import kotlin.math.*

fun rarityColor(r: Rarity)=when(r){Rarity.COMMON->Color(0xFFA3AAB5);Rarity.RARE->Color(0xFF438FFF);Rarity.EPIC->Color(0xFFB66EFF);Rarity.LEGENDARY->Color(0xFFF3C45B);Rarity.MYTHIC->Color(0xFF38DB8B)}
fun Rarity.label()=when(this){Rarity.COMMON->"ОБЫЧНЫЙ";Rarity.RARE->"РЕДКИЙ";Rarity.EPIC->"ЭПИК";Rarity.LEGENDARY->"ЛЕГЕНДА";Rarity.MYTHIC->"МИФИЧЕСКИЙ"}
fun PowerTag.label()=when(this){PowerTag.ELECTRIC->"ЭЛЕКТРИЧЕСТВО";PowerTag.SEISMIC->"СЕЙСМИКА";PowerTag.PSIONIC->"ПСИОНИКА";PowerTag.SOLAR_FIRE->"СОЛНЕЧНЫЙ ОГОНЬ";PowerTag.CYBER_HACK->"КИБЕРВЗЛОМ";PowerTag.PHOTON_SHIELD->"ФОТОННЫЙ ЩИТ";PowerTag.SHADOW_VOID->"ТЕНЬ";PowerTag.GRAVITY->"ГРАВИТАЦИЯ";PowerTag.CRYO->"КРИО";PowerTag.CHRONO->"ВРЕМЯ"}
fun PowerTag.glyph()=when(this){PowerTag.ELECTRIC->"ϟ";PowerTag.SEISMIC->"◆";PowerTag.PSIONIC->"◉";PowerTag.SOLAR_FIRE->"♨";PowerTag.CYBER_HACK->"⌘";PowerTag.PHOTON_SHIELD->"✦";PowerTag.SHADOW_VOID->"◐";PowerTag.GRAVITY->"◎";PowerTag.CRYO->"❄";PowerTag.CHRONO->"⌛"}

@Composable fun HeroAvatar(hero: Hero,dimension: Dp,modifier: Modifier=Modifier){
    val art=heroPortraitResource(hero.id)?.let{ImageBitmap.imageResource(it)}
    val motion=rememberInfiniteTransition(label="portrait")
    val pulse by motion.animateFloat(.3f,1f,infiniteRepeatable(tween(1000),RepeatMode.Reverse),label="glow")
    Box(modifier.size(dimension),contentAlignment=Alignment.Center){
        Canvas(Modifier.fillMaxSize()){
            withTransform({scale(size.width/100f,size.height/100f,pivot=Offset.Zero)}){
                val frame=rarityColor(hero.rarity)
                drawRoundRect(Brush.linearGradient(listOf(frame.copy(alpha=.25f),Bg,frame.copy(alpha=.1f))),cornerRadius=CornerRadius(15f),size=Size(100f,100f))
                if(hero.rarity in setOf(Rarity.EPIC,Rarity.LEGENDARY,Rarity.MYTHIC))drawCircle(frame.copy(alpha=.10f+pulse*.07f),44f,Offset(50f,48f))
                if(art==null)drawHeroPortrait(hero.id) else {
                    val side=minOf(art.width,art.height)
                    clipPath(Path().apply{addRoundRect(RoundRect(Rect(3f,3f,97f,97f),CornerRadius(13f)))}){
                        drawImage(art,srcOffset=IntOffset((art.width-side)/2,(art.height-side)/2),srcSize=IntSize(side,side),dstOffset=IntOffset(3,3),dstSize=IntSize(94,94),filterQuality=FilterQuality.High)
                    }
                }
                drawRoundRect(frame,Offset(2f,2f),Size(96f,96f),CornerRadius(14f),style=Stroke(if(hero.rarity.ordinal>=Rarity.LEGENDARY.ordinal)4f else 2f))
                if(hero.rarity==Rarity.EPIC)drawRoundRect(frame.copy(alpha=.5f),Offset(5f,5f),Size(90f,90f),CornerRadius(12f),style=Stroke(1f))
                if(hero.rarity.ordinal>=Rarity.LEGENDARY.ordinal){drawCircle(frame.copy(alpha=pulse*.2f),46f,Offset(50f,50f),style=Stroke(5f));star(Offset(50f,7f),5f,frame)}
                if(HeroStatus.STRESSED in hero.statuses)drawRoundRect(Purple.copy(alpha=pulse),Offset(3f,3f),Size(94f,94f),CornerRadius(13f),style=Stroke(4f))
                if(HeroStatus.INJURED in hero.statuses){drawCircle(Red,12f,Offset(84f,80f));drawLine(Color.White,Offset(84f,73f),Offset(84f,87f),4f);drawLine(Color.White,Offset(77f,80f),Offset(91f,80f),4f)}
                if(hero.deployment==DeploymentState.RESTING)drawArc(Green,-90f,((1-hero.timer/(if("perk_quick_recovery" in hero.perks)22.5 else 45.0))*360).toFloat(),false,Offset(3f,3f),Size(94f,94f),style=Stroke(4f))
                if(hero.deployment in setOf(DeploymentState.EN_ROUTE,DeploymentState.EXECUTING,DeploymentState.RETURNING))drawRoundRect(Color.Black.copy(alpha=.65f),cornerRadius=CornerRadius(15f),size=Size(100f,100f))
            }
        }
        if(hero.deployment in setOf(DeploymentState.EN_ROUTE,DeploymentState.EXECUTING,DeploymentState.RETURNING))Text(clock(hero.timer),style=Numbers.copy(fontSize=10.sp),color=Color.White)
        else HeroRules.tag(hero)?.let{tag->Text(tag.glyph(),Modifier.align(Alignment.BottomEnd).padding(3.dp),color=rarityColor(hero.rarity),fontSize=10.sp,lineHeight=12.sp)}
    }
}
private fun DrawScope.shape(c: Color,vararg p: Float){drawPath(Path().apply{for(i in p.indices step 2)if(i==0)moveTo(p[i],p[i+1])else lineTo(p[i],p[i+1]);close()},c)}
private fun DrawScope.body(c: Color){shape(c,7f,98f,17f,77f,37f,69f,63f,69f,83f,77f,93f,98f)}
private fun DrawScope.eyes(c: Color,y: Float=44f){drawOval(c,Offset(31f,y),Size(12f,5f));drawOval(c,Offset(57f,y),Size(12f,5f))}
private fun DrawScope.star(c: Offset,r: Float,color: Color){val p=Path();repeat(10){i->val a=(-90+i*36)*PI/180;val rr=if(i%2==0)r else r*.43f;val x=c.x+cos(a).toFloat()*rr;val y=c.y+sin(a).toFloat()*rr;if(i==0)p.moveTo(x,y)else p.lineTo(x,y)};p.close();drawPath(p,color)}
fun DrawScope.drawHeroPortrait(id: String){
    val skin=Color(0xFFDDAE8E);val gold=Color(0xFFFAC65C);val dark=Color(0xFF10172A)
    when(id){
        "hero_volt_runner"->{
            body(Color(0xFF174E76));drawOval(Color(0xFF195E8E),Offset(25f,17f),Size(50f,58f));shape(skin,35f,55f,65f,55f,61f,72f,50f,78f,39f,71f)
            shape(gold,27f,30f,9f,18f,16f,34f,5f,34f,27f,48f);shape(gold,73f,30f,91f,18f,84f,34f,95f,34f,73f,48f)
            eyes(Cyan);drawLine(Color(0xFF7B4C3C),Offset(44f,65f),Offset(57f,65f),2f)
            shape(Cyan,25f,75f,19f,84f,26f,83f,22f,94f,35f,79f);shape(gold,71f,77f,66f,89f,73f,86f,71f,98f,82f,81f)
        }
        "hero_granite"->{
            body(Color(0xFF514E48));shape(Color(0xFF817C6F),23f,24f,46f,14f,72f,22f,80f,47f,71f,71f,52f,82f,29f,69f,18f,46f)
            shape(Color(0xFF655F56),23f,24f,42f,37f,29f,69f,18f,46f);shape(Color(0xFF9C9585),46f,14f,72f,22f,58f,40f,42f,37f)
            shape(Color(0xFF45433F),58f,40f,80f,47f,71f,71f,52f,82f);drawLine(Amber,Offset(32f,43f),Offset(43f,46f),3f);drawLine(Amber,Offset(57f,46f),Offset(68f,43f),3f)
            val crack=Path().apply{moveTo(50f,31f);lineTo(46f,52f);lineTo(54f,59f);lineTo(49f,75f)};drawPath(crack,Amber,style=Stroke(2f));drawLine(Amber,Offset(34f,64f),Offset(49f,68f),1f)
        }
        "hero_whisper","hero_oracle_x"->{
            body(Color(0xFF242847));shape(Color(0xFF283554),15f,73f,22f,28f,49f,9f,79f,29f,86f,75f,69f,65f,31f,65f)
            shape(Color(0xFF090F20),28f,35f,50f,20f,72f,35f,68f,67f,32f,67f);shape(Color(0xFF60728D),33f,56f,67f,56f,61f,72f,40f,72f)
            drawLine(Purple,Offset(34f,46f),Offset(44f,46f),2f);drawLine(Purple,Offset(56f,46f),Offset(66f,46f),2f)
            shape(Purple,50f,22f,57f,31f,50f,40f,43f,31f);drawCircle(Color.White,2f,Offset(50f,31f));drawLine(Purple.copy(alpha=.5f),Offset(25f,80f),Offset(75f,80f),1f)
        }
        "hero_blaze_fist"->{
            body(Color(0xFF842E20));for(i in 0..4)drawIncidentIcon(IncidentIcon.FIRE,Offset(26f+i*12,79f),9f,Red)
            drawOval(skin,Offset(27f,26f),Size(46f,49f));shape(Color(0xFFC88768),28f,49f,38f,61f,61f,61f,72f,49f,65f,72f,50f,79f,35f,71f)
            for(i in 0..4){val x=29f+i*10;shape(if(i%2==0)Amber else Red,x-9,35f,x-7,13f,x,23f,x+5,4f,x+11,34f)}
            eyes(Color(0xFF4A241D),44f);drawLine(Red,Offset(36f,35f),Offset(43f,51f),2f);drawLine(Color(0xFF5E3024),Offset(41f,65f),Offset(59f,65f),2f)
        }
        "hero_cyber_owl"->{
            body(Color(0xFF2A4258));shape(Color(0xFF607D8D),20f,31f,20f,11f,37f,25f,64f,25f,80f,11f,80f,34f,73f,65f,50f,79f,27f,65f)
            for(x in listOf(35f,65f)){drawCircle(dark,17f,Offset(x,43f));drawCircle(gold,13f,Offset(x,43f),style=Stroke(4f));drawCircle(Cyan,7f,Offset(x,43f));drawCircle(Color.White,2f,Offset(x-2,41f))}
            shape(Color(0xFFCFD9DE),50f,45f,59f,57f,50f,70f,41f,57f);drawLine(Cyan,Offset(21f,20f),Offset(13f,9f),2f);drawLine(Cyan,Offset(79f,20f),Offset(87f,9f),2f)
        }
        "hero_paladin_lux"->{
            drawCircle(gold.copy(alpha=.4f),33f,Offset(50f,37f),style=Stroke(4f));body(Color(0xFFCADBE2));shape(gold,13f,79f,33f,68f,34f,83f,8f,90f);shape(gold,87f,79f,67f,68f,66f,83f,92f,90f)
            shape(Color(0xFFE4EDF1),27f,29f,50f,17f,74f,29f,70f,64f,50f,79f,30f,64f);shape(Color(0xFF7E98AD),50f,17f,74f,29f,70f,64f,50f,79f)
            drawLine(gold,Offset(31f,42f),Offset(69f,42f),5f);drawLine(Cyan,Offset(50f,42f),Offset(50f,67f),4f);drawLine(gold,Offset(50f,12f),Offset(50f,29f),4f)
        }
        "hero_cryo_valkyrie"->{
            body(Color(0xFF5A9DB8));drawOval(Color(0xFFEBF8FF),Offset(19f,19f),Size(62f,70f));drawOval(skin,Offset(32f,31f),Size(36f,43f))
            for(side in listOf(-1,1))for(i in 0..2){val x=50f+side*(17f+i*8);shape(Color(0xFF9FE6FB),x-5,34f,x,10f+i*4,x+6,32f)}
            drawLine(Color.White,Offset(30f,32f),Offset(70f,32f),4f);eyes(Cyan,45f);for(i in 0..2)drawCircle(Cyan.copy(alpha=.12f),5f+i*2,Offset(59f+i*8,68f+i*4))
        }
        "hero_wraith_zero"->{
            for(i in 0..4)drawCircle(Purple.copy(alpha=.14f),12f,Offset(19f+i*15,78f+(i%2)*7));body(Color(0xFF171A32))
            shape(Color(0xFF0A1021),24f,29f,57f,14f,78f,34f,70f,67f,48f,81f,27f,64f);shape(Color(0xFF26364F),24f,29f,50f,18f,49f,74f,27f,64f)
            drawLine(Color(0xFF7992AF),Offset(51f,29f),Offset(45f,69f),2f);drawCircle(Red,6f,Offset(64f,43f));drawLine(Red,Offset(53f,43f),Offset(75f,43f),1f);drawLine(Red,Offset(64f,33f),Offset(64f,53f),1f)
            drawLine(Purple,Offset(35f,63f),Offset(45f,66f),2f)
        }
        "hero_titan_rex"->{
            drawOval(Purple.copy(alpha=.7f),Offset(4f,70f),Size(92f,18f),style=Stroke(2f));drawOval(Purple.copy(alpha=.3f),Offset(8f,62f),Size(84f,30f),style=Stroke(1f));body(Color(0xFF493446))
            shape(Color(0xFF536476),19f,31f,36f,19f,69f,19f,83f,38f,76f,72f,64f,83f,33f,79f,20f,60f)
            shape(Color(0xFF8797A8),24f,56f,38f,64f,62f,64f,76f,56f,72f,77f,63f,86f,35f,83f,25f,74f)
            shape(Red,40f,27f,44f,5f,57f,5f,63f,27f);eyes(Red,43f);for(i in 0..3)drawLine(dark,Offset(36f+i*9,70f),Offset(36f+i*9,79f),2f)
        }
        "hero_siren_nova"->{
            for(i in 0..2)drawCircle(Purple.copy(alpha=.25f),31f+i*8,Offset(50f,46f),style=Stroke(1f));body(Color(0xFF623B77))
            shape(Color(0xFFE049A4),21f,89f,20f,31f,34f,16f,67f,17f,82f,34f,80f,89f,64f,78f,35f,78f);drawOval(skin,Offset(32f,30f),Size(38f,46f));shape(Color(0xFFF477C2),26f,32f,38f,17f,68f,22f,70f,40f,45f,31f)
            drawArc(gold,190f,160f,false,Offset(21f,21f),Size(59f,58f),style=Stroke(5f));drawRoundRect(gold,Offset(20f,42f),Size(10f,23f),CornerRadius(4f));drawRoundRect(gold,Offset(72f,42f),Size(10f,23f),CornerRadius(4f));eyes(Purple,45f);star(Offset(50f,21f),7f,gold)
        }
        "hero_aegis_prime"->{
            drawCircle(gold.copy(alpha=.2f),39f,Offset(50f,43f));shape(Color(0xFF8E1F3C),5f,98f,12f,70f,37f,67f,65f,67f,88f,71f,96f,98f);body(Color(0xFF9A712B))
            drawOval(skin,Offset(29f,24f),Size(43f,52f));shape(gold,25f,31f,22f,10f,37f,20f,49f,6f,62f,20f,78f,10f,74f,31f);eyes(gold,43f);drawLine(Color(0xFF8E6045),Offset(42f,64f),Offset(59f,64f),2f);star(Offset(50f,86f),12f,Color(0xFFFFE2A1))
        }
        "hero_chronos_rex"->{
            for(i in 0..5){val a=i*PI/3;val c=Offset(50f+cos(a).toFloat()*37,42f+sin(a).toFloat()*32);drawCircle(gold,6f,c,style=Stroke(2f));for(j in 0..3){val b=j*PI/2;drawLine(gold,c+Offset(cos(b).toFloat()*6,sin(b).toFloat()*6),c+Offset(cos(b).toFloat()*9,sin(b).toFloat()*9),2f)}}
            shape(Color(0xFF44355C),10f,98f,12f,54f,31f,71f,68f,71f,88f,54f,91f,98f);drawOval(Color(0xFFAA7B30),Offset(29f,20f),Size(43f,54f));drawCircle(Color(0xFFEDCB7B),19f,Offset(50f,44f));drawCircle(dark,15f,Offset(50f,44f),style=Stroke(1f))
            for(i in 0..11){val a=i*PI/6;drawCircle(dark,1.4f,Offset(50f+cos(a).toFloat()*12,44f+sin(a).toFloat()*12))};drawLine(dark,Offset(50f,44f),Offset(50f,33f),2f);drawLine(dark,Offset(50f,44f),Offset(58f,50f),2f);shape(gold,43f,78f,57f,78f,46f,86f,57f,94f,43f,94f,54f,86f)
        }
        else->{body(Color(0xFF31445B));drawCircle(Color(0xFF73879D),23f,Offset(50f,43f));eyes(Cyan)}
    }
}
