package com.capeops.ui

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.capeops.engine.model.*
import kotlin.math.*

/** Shared ground projection keeps mission anchors attached to city blocks at any aspect ratio. */
fun cityPoint(u: Float,v: Float)=Offset(.5f+(u-v)/155f,.065f+(u+v)/230f)
fun districtPoint(d: District,slot: Int=0): Offset {
    val u=if(d==District.DOWNTOWN || d==District.PORT)27f else 76f
    val v=if(d==District.DOWNTOWN || d==District.INDUSTRIAL_ZONE)25f else 75f
    return cityPoint(u+(slot%3)*6f,v+(slot/3)*6f)
}
fun DrawScope.drawCity(sweep: Float){
    val edge=Color(0xFF64B6AF);val dim=Color(0xFF285C63);val land=Color(0xFF0B343D)
    val unit=size.width/230f
    fun p(u: Float,v: Float,z: Float=0f): Offset {val q=cityPoint(u,v);return Offset(q.x*size.width,q.y*size.height-z*unit)}
    fun poly(points: List<Offset>,fill: Color,line: Color?=null,width: Float=.23f){
        val path=Path().apply{points.forEachIndexed{i,q->if(i==0)moveTo(q.x,q.y)else lineTo(q.x,q.y)};close()}
        drawPath(path,fill);if(line!=null)drawPath(path,line,style=Stroke(width*unit.coerceAtLeast(1f)))
    }
    fun quad(u: Float,v: Float,w: Float,d: Float,z: Float=0f)=listOf(p(u,v,z),p(u+w,v,z),p(u+w,v+d,z),p(u,v+d,z))
    fun road(u: Float,v: Float,u2: Float,v2: Float,width: Float=2f){
        drawLine(Color(0xFF041C29),p(u,v),p(u2,v2),width*unit)
        drawLine(dim.copy(alpha=.5f),p(u,v),p(u2,v2),.22f*unit)
    }
    fun building(u: Float,v: Float,w: Float,d: Float,h: Float,accent: Boolean=false){
        val ink=if(accent)Amber else edge
        poly(listOf(p(u+2,v+2),p(u+w+4,v+2),p(u+w+7,v+d+5),p(u+4,v+d+5)),Color.Black.copy(alpha=.26f))
        poly(listOf(p(u+w,v,h),p(u+w,v+d,h),p(u+w,v+d),p(u+w,v)),Color(0xFF0C4149),ink.copy(alpha=.6f))
        poly(listOf(p(u,v+d,h),p(u+w,v+d,h),p(u+w,v+d),p(u,v+d)),Color(0xFF082C38),ink.copy(alpha=.45f))
        poly(quad(u,v,w,d,h),if(accent)Color(0xFF55472D)else Color(0xFF154C52),ink.copy(alpha=.8f))
        if(w>3f && d>3f)poly(quad(u+.7f,v+.7f,w-1.4f,d-1.4f,h+.12f),Color.Transparent,ink.copy(alpha=.35f),.3f)
        for(floor in 1..(h/2f).toInt()){
            val z=floor*1.6f
            if(z<h){drawLine(ink.copy(alpha=.30f),p(u,v+d,z),p(u+w,v+d,z),.16f*unit);drawLine(ink.copy(alpha=.26f),p(u+w,v,z),p(u+w,v+d,z),.16f*unit)}
        }
        if(h>7f){poly(quad(u+w*.25f,v+d*.25f,w*.5f,d*.5f,h+1),Color(0xFF154851),ink.copy(alpha=.7f),.4f)}
    }
    fun beacon(u: Float,v: Float){val q=p(u,v,1f);drawCircle(Brush.radialGradient(listOf(Color(0xFFEEE9B1).copy(alpha=.42f),Color.Transparent),q,unit*6f),unit*6f,q);drawCircle(Color(0xFFFFF2BB),unit*.6f,q);drawLine(Color(0xFFEEE9B1).copy(alpha=.6f),q-Offset(0f,unit*2),q+Offset(0f,unit*2),unit*.3f)}
    drawRect(Brush.verticalGradient(listOf(Color(0xFF062834),Color(0xFF031522))))
    // Hydrographic grid continues underneath the city's illuminated ground plane.
    for(i in -30..130 step 5){drawLine(dim.copy(alpha=.16f),p(i.toFloat(),-25f),p(i.toFloat(),125f),.4f);drawLine(dim.copy(alpha=.16f),p(-25f,i.toFloat()),p(125f,i.toFloat()),.4f)}
    poly(quad(-8f,-5f,51f,113f),land,dim)
    poly(quad(56f,-5f,53f,113f),land,dim)
    // Canal and stepped seawalls; three bridges join the city banks.
    for(u in listOf(43f,56f))drawLine(edge.copy(alpha=.65f),p(u,-5f),p(u,108f),unit*.6f)
    for(v in listOf(18f,50f,82f)){
        poly(quad(40f,v,19f,3f),Color(0xFF23515B),edge,.6f)
        drawLine(Amber.copy(alpha=.5f),p(41f,v+1.5f),p(58f,v+1.5f),.35f*unit)
        for(u in listOf(42f,56f)){beacon(u,v);beacon(u,v+3f)}
    }
    for(u in listOf(2f,16f,30f,42f,57f,71f,85f,100f))road(u,-4f,u,105f,2.2f)
    for(v in listOf(2f,18f,34f,50f,66f,82f,98f)){road(-4f,v,42f,v,2.5f);road(57f,v,105f,v,2.5f)}
    // Painter order: far blocks first; each district has its own urban grain.
    data class Block(val u: Float,val v: Float,val w: Float,val d: Float,val h: Float,val accent: Boolean=false)
    val blocks=mutableListOf<Block>()
    for(col in 0..6)for(row in 0..5){
        val u=col*14f+3f;val v=row*16f+4f
        if(u in 40f..56f)continue
        val port=u<43 && v>50
        val industrial=u>56 && v<50
        val suburb=u>56 && v>50
        if(port){
            poly(quad(u,v,10f,11f),Color(0xFF16424C),dim,.35f)
            for(a in 0..1)for(b in 0..3)blocks+=Block(u+a*5,v+b*2.6f,4f,1.8f,1.5f,(row+col+b)%4==0)
        }else if(industrial){
            blocks+=Block(u,v,9f,6f,3.5f)
            blocks+=Block(u+1,v+8,3f,3f,7f)
            blocks+=Block(u+6,v+8,3f,3f,7f)
        }else for(a in 0..1)for(b in 0..1){
            val h=if(suburb)2f+((col+row+a)%3) else 4f+((col*7+row*5+a*3+b*2)%10)
            blocks+=Block(u+a*5.5f,v+b*6.5f,4.2f,5f,h)
        }
    }
    blocks.sortedBy{it.u+it.v}.forEach{building(it.u,it.v,it.w,it.d,it.h,it.accent)}
    // Port cranes are skeletal amber silhouettes; parks interrupt the wireframe blocks.
    for(v in listOf(58f,74f,90f)){
        val a=p(2f,v);val b=p(2f,v,12f);val c=p(-9f,v,12f)
        drawLine(Amber.copy(alpha=.75f),a,b,unit*.6f);drawLine(Amber.copy(alpha=.8f),b,c,unit*.6f);drawLine(Amber.copy(alpha=.4f),c,p(-9f,v,3f),unit*.3f)
        drawLine(Amber.copy(alpha=.5f),p(2f,v,17f),c,unit*.3f)
    }
    poly(quad(88f,84f,10f,12f),Color(0xFF124B43),dim,.4f)
    for(a in 0..2)for(b in 0..3)drawCircle(Color(0xFF347163).copy(alpha=.6f),unit*.9f,p(89f+a*3,85f+b*3,1f))
    for(u in listOf(14f,28f,69f,83f,98f))for(v in listOf(17f,49f,81f))beacon(u,v)
    // A modest agency tower and ground pulse, leaving the city as the focal point.
    val hq=p(49.5f,50f)
    drawCircle(Cyan.copy(alpha=(1-sweep)*.14f),sweep*size.minDimension*.45f,hq,style=Stroke(unit*.5f))
    poly(quad(46f,46f,7f,8f),Color(0xFF26545B),Amber,.7f)
    building(47f,47f,5f,5f,7f,true);beacon(49.5f,49.5f)
    // Subtle monitor scanlines and corner reticle.
    for(y in 0..size.height.toInt() step 4)drawLine(Color.Black.copy(alpha=.055f),Offset(0f,y.toFloat()),Offset(size.width,y.toFloat()),1f)
}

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
