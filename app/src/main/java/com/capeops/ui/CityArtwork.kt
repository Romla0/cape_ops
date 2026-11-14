package com.capeops.ui

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.capeops.engine.model.*
import kotlin.math.*

private val Shore=Color(0xFF0EA5E9)
private val Water=Color(0xFF072A40)
private val Road=Color(0xFF24354C)
private val Steel=Color(0xFF253E55)

/** Coordinates describe a 430×540 city; district architecture is independently composed. */
fun DrawScope.drawCity(sweep: Float){
    withTransform({scale(size.width/430f,size.height/540f,pivot=Offset.Zero)}){
        drawRect(Color(0xFF0D1524),size=Size(430f,540f))
        val bay=Path().apply{moveTo(0f,337f);cubicTo(70f,330f,142f,362f,173f,412f);cubicTo(205f,475f,140f,530f,105f,550f);lineTo(0f,550f);close()}
        drawPath(bay,Water);drawPath(bay,Shore.copy(alpha=.55f),style=Stroke(1.2f))
        val river=Path().apply{moveTo(210f,-20f);cubicTo(150f,63f,258f,133f,208f,201f);cubicTo(165f,247f,255f,285f,212f,345f);cubicTo(171f,397f,212f,462f,111f,530f)}
        drawPath(river,Shore.copy(alpha=.22f),style=Stroke(35f,cap=StrokeCap.Round))
        drawPath(river,Shore,style=Stroke(30f,cap=StrokeCap.Round))
        drawPath(river,Water,style=Stroke(28f,cap=StrokeCap.Round))
        // Orthogonal Downtown streets and staggered tower roofs.
        for(x in listOf(25f,76f,128f,179f))drawLine(Road,Offset(x,32f),Offset(x,226f),4f)
        for(y in listOf(42f,100f,158f,216f))drawLine(Road,Offset(14f,y),Offset(177f,y),4f)
        for(row in 0..2)for(col in 0..2){
            val x=30f+col*49;val y=90f+row*59
            val h=if(row==0)31f+col*8 else 24f+(col*13+row*7)%31
            drawIsoBuilding(x,y,25f,13f,h,Color(0xFF304960),Color(0xFF162A40),Color(0xFF213C53),true)
            if(row==1 && col!=1){val roof=Offset(x+18f,y-h+4f);drawCircle(Cyan.copy(alpha=.55f),6f,roof,style=Stroke(1f));drawH(roof,4f,Cyan)}
        }
        // Industrial saw-tooth hangars, cooling pipes, reactor pairs and railway.
        for(i in 0..3){val x=267f+(i%2)*67;val y=51f+(i/2)*81
            val roof=Path().apply{moveTo(x,y+37);lineTo(x,y+10);lineTo(x+12,y);lineTo(x+12,y+10);lineTo(x+25,y);lineTo(x+25,y+10);lineTo(x+49,y+10);lineTo(x+49,y+37);close()}
            drawPath(Path().apply{moveTo(x+49,y+10);lineTo(x+60,y+3);lineTo(x+60,y+29);lineTo(x+49,y+37);close()},Color(0xFF101D2B))
            drawPath(Path().apply{moveTo(x,y+10);lineTo(x+11,y+3);lineTo(x+60,y+3);lineTo(x+49,y+10);close()},Color(0xFF3C4F5D))
            drawPath(roof,Color(0xFF203341));drawPath(roof,Steel,style=Stroke(1.2f))
            for(j in 0..3)drawLine(Color(0xFF455768),Offset(x+5+j*12,y+17),Offset(x+5+j*12,y+32),1f)
            drawRect(Color(0xFF304457),Offset(x+30,y-15),Size(7f,25f));drawLine(Amber.copy(alpha=.6f),Offset(x+29,y-15),Offset(x+38,y-15),2f)
            for(j in 0..2)drawCircle(Color(0xFF385465).copy(alpha=.12f*(3-j)),6f+j*2,Offset(x+34+j*4,y-21-j*8))
        }
        for(x in listOf(281f,318f)){drawOval(Color.Black.copy(alpha=.35f),Offset(x-11,205f),Size(38f,20f));drawRect(Color(0xFF1A2E3C),Offset(x-14,199f),Size(28f,17f));drawOval(Steel,Offset(x-14,208f),Size(28f,13f));drawCircle(Amber.copy(alpha=.25f),16f,Offset(x,207f),style=Stroke(3f));drawCircle(Steel,11f,Offset(x,207f));drawCircle(Amber.copy(alpha=.6f),6f,Offset(x,207f),style=Stroke(1f))}
        drawLine(Steel,Offset(281f,190f),Offset(318f,190f),4f)
        for(x in listOf(395f,402f))drawLine(Color(0xFF4B5563),Offset(x,35f),Offset(x,235f),1.6f)
        for(y in 36..232 step 9)drawLine(Steel,Offset(390f,y.toFloat()),Offset(407f,y.toFloat()),2f)
        for(i in 0..5)drawLine(Amber.copy(alpha=.6f),Offset(342f+i*6,214f),Offset(348f+i*6,205f),3f)
        // Concrete fingers into the port bay, container stacks, cranes and a moored freighter.
        for(i in 0..3){val y=358f+i*39
            drawRect(Color(0xFF10232F),Offset(21f,y+12),Size(104f-i*8,7f))
            drawRect(Color(0xFF3E5665),Offset(18f,y),Size(104f-i*8,12f));drawLine(Color(0xFF607487),Offset(18f,y),Offset(122f-i*8,y),1f)
            for(j in 0..4){val x=24f+j*16;val c=if((i+j)%2==0)Color(0xFF205F71)else Color(0xFF6D5632)
                drawIsoBuilding(x,y-4,12f,5f,10f,c,Color(0xFF122C3C),c.copy(alpha=.8f),false)
            }
        }
        for(i in 0..2){val x=42f+i*40;val y=350f+i*39
            drawLine(Amber.copy(alpha=.8f),Offset(x,y),Offset(x,y-36),3f);drawLine(Amber.copy(alpha=.8f),Offset(x-6,y-37),Offset(x+35,y-37),3f)
            drawLine(Steel,Offset(x,y-56),Offset(x+33,y-37),1.5f);drawLine(Steel,Offset(x,y-56),Offset(x,y-36),1.5f)
            drawLine(Amber.copy(alpha=.6f),Offset(x+29,y-37),Offset(x+29,y-17),1f)
        }
        val ship=Path().apply{moveTo(80f,489f);lineTo(160f,489f);lineTo(151f,509f);lineTo(94f,509f);close()};drawPath(ship,Color(0xFF172C42));drawPath(ship,Shore.copy(alpha=.6f),style=Stroke(1f))
        drawRect(Steel,Offset(119f,476f),Size(22f,13f));drawRect(Amber.copy(alpha=.5f),Offset(125f,480f),Size(9f,3f))
        for(y in 373..522 step 24)drawLine(Shore.copy(alpha=.12f),Offset(132f,y.toFloat()),Offset(164f,y.toFloat()+2),1f)
        // Suburban parkland, low-rise residences and a continuous highway loop.
        val park=Path().apply{moveTo(326f,322f);lineTo(398f,343f);lineTo(408f,402f);lineTo(357f,410f);lineTo(321f,374f);close()}
        drawPath(park,Color(0xFF064E3B).copy(alpha=.55f));drawPath(park,Green.copy(alpha=.3f),style=Stroke(1.3f))
        for(i in 0..8){val x=336f+(i%3)*23;val y=342f+(i/3)*21;drawCircle(Color(0xFF0A5A46),6f,Offset(x,y));drawCircle(Green.copy(alpha=.12f),3f,Offset(x-1,y-2))}
        val street=Path().apply{moveTo(260f,330f);cubicTo(314f,309f,312f,413f,271f,420f);cubicTo(230f,428f,330f,500f,402f,479f)}
        drawPath(street,Road,style=Stroke(6f,cap=StrokeCap.Round));drawPath(street,Cyan.copy(alpha=.2f),style=Stroke(1f,pathEffect=PathEffect.dashPathEffect(floatArrayOf(5f,8f))))
        drawOval(Road,Offset(267f,425f),Size(141f,94f),style=Stroke(7f));drawOval(Amber.copy(alpha=.25f),Offset(267f,425f),Size(141f,94f),style=Stroke(1f,pathEffect=PathEffect.dashPathEffect(floatArrayOf(7f,8f))))
        for(i in 0..11){val x=250f+(i%4)*40;val y=352f+(i/4)*54
            if(i in listOf(2,3,6,7))continue
            drawIsoBuilding(x,y+17,21f,9f,14f,Color(0xFF4E6073),Color(0xFF1D2C3F),Color(0xFF2C4158),true)
            val roof=Path().apply{moveTo(x-2,y+3);lineTo(x+9,y-7);lineTo(x+33,y-2);lineTo(x+22,y+8);close()};drawPath(roof,Color(0xFF5B6678));drawLine(Color(0xFF8093A4),Offset(x+9,y-7),Offset(x+33,y-2),1f)
        }
        // Three illuminated bridges meet on the HQ island.
        for(end in listOf(Offset(159f,247f),Offset(283f,240f),Offset(265f,317f))){
            val start=Offset(215f,270f);val d=end-start;val normal=Offset(-d.y,d.x)/d.getDistance()*5f
            drawLine(Color.Black.copy(alpha=.35f),start+Offset(5f,9f),end+Offset(5f,9f),15f,StrokeCap.Round)
            drawLine(Color(0xFF30485C),start,end,13f,StrokeCap.Round)
            drawLine(Cyan.copy(alpha=.5f),start+normal,end+normal,1f);drawLine(Cyan.copy(alpha=.5f),start-normal,end-normal,1f)
            drawLine(Amber.copy(alpha=.7f),start,end,1f,pathEffect=PathEffect.dashPathEffect(floatArrayOf(4f,4f)))
            for(j in 1..4){val p=start+d*(j/5f);drawCircle(Cyan,1.8f,p+normal);drawCircle(Cyan,1.8f,p-normal)}
        }
        val hq=Offset(215f,270f)
        fun octagon(r: Float)=Path().apply{repeat(8){i->val a=(22.5+i*45)*PI/180;val p=hq+Offset(cos(a).toFloat()*r,sin(a).toFloat()*r);if(i==0)moveTo(p.x,p.y)else lineTo(p.x,p.y)};close()}
        drawPath(octagon(35f),Color(0xFF102B3B));drawPath(octagon(35f),Shore.copy(alpha=.6f),style=Stroke(1.5f))
        drawCircle(Green.copy(alpha=(1-sweep)*.22f),sweep*220f,hq,style=Stroke(1.3f))
        drawPath(Path().apply{moveTo(192f,281f);lineTo(208f,298f);lineTo(235f,288f);lineTo(238f,279f);lineTo(223f,287f);lineTo(204f,286f);close()},Color(0xFF081C2D));
        drawPath(octagon(23f),Color(0xFF1A3B51));drawPath(octagon(23f),Cyan,style=Stroke(1.4f))
        drawCircle(Cyan.copy(alpha=.15f),15f,hq);drawH(hq,8f,Cyan)
        drawLine(Green,hq+Offset(-32f,0f),hq+Offset(-26f,0f),2f);drawLine(Green,hq+Offset(26f,0f),hq+Offset(32f,0f),2f)
    }
}
private fun DrawScope.drawIsoBuilding(x: Float,y: Float,w: Float,d: Float,h: Float,roof: Color,side: Color,front: Color,windows: Boolean){
    fun polygon(color: Color,vararg p: Float){drawPath(Path().apply{for(i in p.indices step 2)if(i==0)moveTo(p[i],p[i+1])else lineTo(p[i],p[i+1]);close()},color)}
    polygon(Color.Black.copy(alpha=.28f),x+4,y+2,x+w+d+18,y+10,x+w+d+24+h*.35f,y+17+h*.26f,x+d+14+h*.35f,y+18+h*.26f)
    polygon(side,x+w,y-h,x+w+d,y-h+d*.5f,x+w+d,y+d*.5f,x+w,y)
    polygon(front,x+d,y-h+d*.5f,x+w+d,y-h+d*.5f,x+w+d,y+d*.5f,x+d,y+d*.5f)
    polygon(roof,x,y-h,x+w,y-h,x+w+d,y-h+d*.5f,x+d,y-h+d*.5f)
    drawLine(Color(0xFF66839A).copy(alpha=.6f),Offset(x,y-h),Offset(x+w,y-h),.8f)
    drawLine(Color(0xFF66839A).copy(alpha=.4f),Offset(x+w,y-h),Offset(x+w+d,y-h+d*.5f),.8f)
    if(windows){
        for(row in 0 until (h/8).toInt())for(col in 0 until (w/7).toInt()){
            if((row+col)%4==0)continue
            drawRect(if((row+col)%5==0)Amber.copy(alpha=.55f)else Color(0xFF38BDF8).copy(alpha=.4f),Offset(x+d+3+col*7,y-h+d*.5f+5+row*8),Size(3f,3f))
        }
        drawLine(Shore.copy(alpha=.35f),Offset(x+w+d,y-h+d*.5f),Offset(x+w+d,y+d*.5f),.8f)
    }
}
private fun DrawScope.drawH(c: Offset,r: Float,color: Color){drawLine(color,c+Offset(-r*.5f,-r*.7f),c+Offset(-r*.5f,r*.7f),1.4f);drawLine(color,c+Offset(r*.5f,-r*.7f),c+Offset(r*.5f,r*.7f),1.4f);drawLine(color,c+Offset(-r*.5f,0f),c+Offset(r*.5f,0f),1.4f)}

enum class IncidentIcon { BANK, FIRE, BIOHAZARD, BOLT, SHIELD, SHIP, BOSS }
fun incidentIcon(m: MissionConfig)=when{
    m.type==MissionType.BOSS_VILLAIN->IncidentIcon.BOSS
    m.type==MissionType.PATROL->IncidentIcon.SHIELD
    listOf("Пожар","Утечка","реагент").any{m.title.contains(it,true)}->IncidentIcon.FIRE
    listOf("сбой","замыкание","магистрали").any{m.title.contains(it,true)}->IncidentIcon.BOLT
    m.district==District.INDUSTRIAL_ZONE->IncidentIcon.BIOHAZARD
    m.district==District.PORT->IncidentIcon.SHIP
    else->IncidentIcon.BANK
}
fun DrawScope.drawIncidentIcon(icon: IncidentIcon,c: Offset,r: Float,color: Color){
    withTransform({translate(c.x,c.y);scale(r/10f,r/10f,pivot=Offset.Zero)}){
        fun path(vararg p: Float)=Path().apply{for(i in p.indices step 2)if(i==0)moveTo(p[i],p[i+1])else lineTo(p[i],p[i+1]);close()}
        when(icon){
            IncidentIcon.BANK->{drawPath(path(-10f,-3f,0f,-9f,10f,-3f),color);for(x in listOf(-6f,0f,6f))drawLine(color,Offset(x,-1f),Offset(x,7f),2f);drawLine(color,Offset(-10f,9f),Offset(10f,9f),2f)}
            IncidentIcon.BOLT->drawPath(path(1f,-10f,-8f,2f,-1f,2f,-3f,10f,8f,-3f,2f,-3f),color)
            IncidentIcon.FIRE->{val p=Path().apply{moveTo(0f,-11f);cubicTo(2f,-4f,10f,-1f,7f,6f);cubicTo(4f,12f,-7f,10f,-8f,3f);cubicTo(-8f,-2f,-2f,-4f,0f,-11f);close()};drawPath(p,color);drawPath(path(0f,-2f,-3f,6f,2f,7f,3f,3f),Amber)}
            IncidentIcon.BIOHAZARD->{for(a in listOf(-90.0,30.0,150.0)){val p=Offset(cos(a*PI/180).toFloat()*6,sin(a*PI/180).toFloat()*6);drawCircle(color,4f,p,style=Stroke(2f))};drawCircle(color,2f)}
            IncidentIcon.SHIELD->{drawPath(path(-8f,-8f,0f,-10f,8f,-8f,7f,3f,0f,10f,-7f,3f),color,style=Stroke(2f));drawLine(color,Offset(-4f,0f),Offset(4f,0f),1.5f);drawLine(color,Offset(0f,-4f),Offset(0f,5f),1.5f)}
            IncidentIcon.SHIP->{drawPath(path(-10f,2f,10f,2f,6f,8f,-6f,8f),color);drawRect(color,Offset(-6f,-4f),Size(11f,5f));drawLine(color,Offset(0f,-10f),Offset(0f,-4f),2f)}
            IncidentIcon.BOSS->{drawCircle(color,7f,Offset(0f,1f));drawRect(color,Offset(-4f,5f),Size(8f,5f));drawCircle(Bg,2f,Offset(-3f,0f));drawCircle(Bg,2f,Offset(3f,0f));drawPath(path(-8f,-7f,-9f,-13f,-3f,-10f,0f,-15f,3f,-10f,9f,-13f,8f,-7f),Amber)}
        }
    }
}
