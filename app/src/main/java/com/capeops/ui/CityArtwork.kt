package com.capeops.ui

import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.capeops.R
import com.capeops.engine.model.*
import kotlin.math.*

/**
 * Hand-authored anchors for the portrait district paintings.
 *
 * `buildings` always land on a roof, forecourt or industrial lot. `roads` always
 * land on traversable asphalt. Keeping the two sets separate prevents generated
 * mission pins from drifting into decorative empty space as calls are reordered.
 */
data class DistrictMapLayout(
 val art: Int,
 val boss: Offset,
 val hq: Offset,
 val buildings: List<Offset>,
 val roads: List<Offset>
)

fun districtMapLayout(zone: CityZone): DistrictMapLayout=when(zone){
 CityZone.FINANCIAL->DistrictMapLayout(R.drawable.district_01_zero_quarter,Offset(.53f,.18f),Offset(.45f,.86f),
  listOf(Offset(.53f,.18f),Offset(.76f,.33f),Offset(.21f,.25f),Offset(.75f,.57f),Offset(.25f,.72f),Offset(.45f,.86f)),
  listOf(Offset(.50f,.40f),Offset(.31f,.40f),Offset(.67f,.41f),Offset(.50f,.52f),Offset(.30f,.64f),Offset(.69f,.66f),Offset(.50f,.75f)))
 CityZone.GREENWICH->DistrictMapLayout(R.drawable.district_02_docks,Offset(.51f,.20f),Offset(.50f,.80f),
  listOf(Offset(.51f,.20f),Offset(.14f,.17f),Offset(.84f,.19f),Offset(.24f,.44f),Offset(.51f,.55f),Offset(.80f,.63f),Offset(.50f,.79f),Offset(.16f,.79f)),
  listOf(Offset(.38f,.33f),Offset(.65f,.33f),Offset(.38f,.65f),Offset(.64f,.65f),Offset(.37f,.87f),Offset(.65f,.87f)))
 CityZone.CHINATOWN->DistrictMapLayout(R.drawable.district_03_neon_strip,Offset(.51f,.22f),Offset(.50f,.83f),
  listOf(Offset(.51f,.22f),Offset(.22f,.31f),Offset(.78f,.31f),Offset(.27f,.49f),Offset(.73f,.50f),Offset(.25f,.69f),Offset(.68f,.69f),Offset(.50f,.83f)),
  listOf(Offset(.50f,.34f),Offset(.50f,.57f),Offset(.50f,.75f),Offset(.13f,.44f),Offset(.86f,.45f),Offset(.35f,.60f),Offset(.67f,.60f)))
 CityZone.HELLS_KITCHEN->DistrictMapLayout(R.drawable.district_04_furnace,Offset(.50f,.19f),Offset(.49f,.80f),
  listOf(Offset(.50f,.19f),Offset(.17f,.25f),Offset(.80f,.27f),Offset(.26f,.46f),Offset(.70f,.44f),Offset(.24f,.62f),Offset(.73f,.62f),Offset(.49f,.80f)),
  listOf(Offset(.50f,.32f),Offset(.35f,.39f),Offset(.65f,.39f),Offset(.50f,.56f),Offset(.33f,.72f),Offset(.67f,.72f)))
 CityZone.MIDTOWN->DistrictMapLayout(R.drawable.district_05_civic_center,Offset(.50f,.17f),Offset(.50f,.81f),
  listOf(Offset(.50f,.17f),Offset(.25f,.35f),Offset(.74f,.35f),Offset(.33f,.60f),Offset(.67f,.60f),Offset(.50f,.81f)),
  listOf(Offset(.50f,.30f),Offset(.50f,.48f),Offset(.18f,.49f),Offset(.82f,.49f),Offset(.50f,.70f),Offset(.23f,.75f),Offset(.77f,.75f)))
 CityZone.PARK->DistrictMapLayout(R.drawable.district_06_spore_gardens,Offset(.52f,.20f),Offset(.50f,.81f),
  listOf(Offset(.52f,.20f),Offset(.20f,.25f),Offset(.24f,.47f),Offset(.70f,.41f),Offset(.22f,.63f),Offset(.68f,.60f),Offset(.50f,.81f)),
  listOf(Offset(.50f,.33f),Offset(.50f,.52f),Offset(.50f,.70f),Offset(.10f,.38f),Offset(.88f,.39f),Offset(.35f,.74f),Offset(.68f,.74f)))
 CityZone.WEST_SIDE->DistrictMapLayout(R.drawable.district_07_west_heights,Offset(.50f,.18f),Offset(.50f,.82f),
  listOf(Offset(.50f,.18f),Offset(.18f,.30f),Offset(.80f,.35f),Offset(.24f,.54f),Offset(.73f,.53f),Offset(.20f,.72f),Offset(.78f,.72f),Offset(.50f,.82f)),
  listOf(Offset(.50f,.35f),Offset(.50f,.49f),Offset(.32f,.40f),Offset(.68f,.42f),Offset(.37f,.62f),Offset(.65f,.63f)))
 CityZone.EAST_SIDE->DistrictMapLayout(R.drawable.district_08_fractured_spire,Offset(.50f,.17f),Offset(.50f,.80f),
  listOf(Offset(.50f,.17f),Offset(.22f,.29f),Offset(.78f,.31f),Offset(.51f,.45f),Offset(.24f,.56f),Offset(.74f,.55f),Offset(.50f,.80f)),
  listOf(Offset(.50f,.32f),Offset(.50f,.62f),Offset(.25f,.45f),Offset(.76f,.44f),Offset(.25f,.68f),Offset(.76f,.68f)))
 CityZone.HARLEM->DistrictMapLayout(R.drawable.district_09_nox_citadel,Offset(.50f,.17f),Offset(.50f,.81f),
  listOf(Offset(.50f,.17f),Offset(.25f,.33f),Offset(.75f,.32f),Offset(.22f,.54f),Offset(.74f,.53f),Offset(.50f,.81f)),
  listOf(Offset(.50f,.34f),Offset(.50f,.47f),Offset(.50f,.62f),Offset(.25f,.70f),Offset(.74f,.70f),Offset(.15f,.43f),Offset(.85f,.43f)))
}

/** Maps source-image coordinates through the exact centered ContentScale.Crop transform. */
fun districtArtPointInViewport(width: Float,height: Float,point: Offset): Offset {
 val scale=max(width/687f,height/1024f)
 val imageWidth=687f*scale;val imageHeight=1024f*scale
 return Offset((width-imageWidth)/2f+point.x*imageWidth,(height-imageHeight)/2f+point.y*imageHeight)
}

/** Geographic ground coordinates shared by architecture, jurisdiction polygons and mission pins. */
fun cityPoint(u: Float,v: Float)=Offset(.035f+u*.0103f+v*.00055f,.045f+v*.009f-u*.00024f)
data class CityArea(val zone: CityZone,val x: Float,val y: Float,val w: Float,val d: Float){
 val center get()=Offset(x+w/2,y+d/2)
}
val cityAreas=listOf(
 CityArea(CityZone.HARLEM,16f,0f,57f,17f),CityArea(CityZone.WEST_SIDE,16f,17f,18f,22f),CityArea(CityZone.PARK,34f,17f,17f,22f),CityArea(CityZone.EAST_SIDE,51f,17f,22f,22f),
 CityArea(CityZone.HELLS_KITCHEN,17f,39f,26f,23f),CityArea(CityZone.MIDTOWN,43f,39f,31f,23f),
 CityArea(CityZone.GREENWICH,20f,62f,26f,18f),CityArea(CityZone.CHINATOWN,46f,62f,32f,18f),CityArea(CityZone.FINANCIAL,30f,80f,43f,20f))
fun zonePoint(zone: CityZone,slot: Int=0): Offset {
 val area=cityAreas.first{it.zone==zone}
 // A 3×3 grid inside each polygon, away from the shoreline and its neighbours.
 return cityPoint(area.x+area.w*(.2f+(slot%3)*.3f),area.y+area.d*(.2f+(slot/3)*.3f))
}
fun districtPoint(d: District,slot: Int=0)=zonePoint(when(d){District.DOWNTOWN->CityZone.FINANCIAL;District.PORT->CityZone.WEST_SIDE;District.INDUSTRIAL_ZONE->CityZone.HELLS_KITCHEN;District.SUBURBS->CityZone.GREENWICH},slot)
val cityHq=Offset(51f,89f)
fun DrawScope.cityZonePath(area: CityArea): Path {
 val points=listOf(cityPoint(area.x,area.y),cityPoint(area.x+area.w,area.y),cityPoint(area.x+area.w,area.y+area.d),cityPoint(area.x,area.y+area.d))
 val rect=Path().apply{points.forEachIndexed{i,q->if(i==0)moveTo(q.x*size.width,q.y*size.height)else lineTo(q.x*size.width,q.y*size.height)};close()}
 val shore=Path().apply{listOf(Offset(16f,-6f),Offset(72f,-6f),Offset(74f,38f),Offset(77f,62f),Offset(85f,74f),Offset(79f,84f),Offset(72f,90f),Offset(68f,99f),Offset(57f,104f),Offset(43f,103f),Offset(31f,97f),Offset(29f,87f),Offset(23f,82f),Offset(18f,70f),Offset(15f,62f),Offset(17f,39f),Offset(13f,22f)).forEachIndexed{i,t->val q=cityPoint(t.x,t.y);if(i==0)moveTo(q.x*size.width,q.y*size.height)else lineTo(q.x*size.width,q.y*size.height)};close()}
 return Path.combine(PathOperation.Intersect,rect,shore)
}
fun DrawScope.drawCity(sweep: Float){CityRenderer(this).draw()}

/** A miniature architectural model, rather than a repeated set of tower icons. */
private class CityRenderer(val scope: DrawScope,val district: CityZone?=null){
 val size get()=scope.size
 val scale get()=if(district!=null)min(size.width/58f,size.height/84f)else min(size.width/230f,size.height/135f)
 val edge=Color(0xFF71B7B0);val dim=Color(0xFF245258)
 fun p(u: Float,v: Float,z: Float=0f): Offset{val q=if(district!=null)districtPointInViewport(size.width,size.height,u,v)else cityPoint(u,v).let{Offset(it.x*size.width,it.y*size.height)};return Offset(q.x-z*scale*.35f,q.y-z*scale)}
 fun points(u: Float,v: Float,w: Float,d: Float)=listOf(Offset(u,v),Offset(u+w,v),Offset(u+w,v+d),Offset(u,v+d))
 fun polygon(pts: List<Offset>,fill: Color,line: Color?=null,width: Float=.16f)=with(scope){
   val path=Path().apply{pts.forEachIndexed{i,q->if(i==0)moveTo(q.x,q.y)else lineTo(q.x,q.y)};close()}
   drawPath(path,fill);if(line!=null)drawPath(path,line,style=Stroke((width*scale).coerceAtLeast(.55f)))
 }
 fun ground(pts: List<Offset>,fill: Color,line: Color?=null)=polygon(pts.map{p(it.x,it.y)},fill,line)
 fun rect(u: Float,v: Float,w: Float,d: Float,c: Color,line: Color?=null,z: Float=0f)=polygon(points(u,v,w,d).map{p(it.x,it.y,z)},c,line)
 fun line(a: Offset,b: Offset,color: Color=edge,width: Float=.15f)=scope.drawLine(color,a,b,(width*scale).coerceAtLeast(.5f))
 fun building(foot: List<Offset>,h: Float,tone: Int=0,detail: Boolean=true){
   val roof=listOf(Color(0xFF255B60),Color(0xFF326B6A),Color(0xFF1F505B),Color(0xFF3B706B))[tone.mod(4)]
   ground(foot.map{it+Offset(h*.6f,h*.5f)},Color.Black.copy(alpha=.23f))
   for(i in foot.indices){val a=foot[i];val b=foot[(i+1)%foot.size];if(b.y>a.y || b.x<a.x){
      polygon(listOf(p(a.x,a.y,h),p(b.x,b.y,h),p(b.x,b.y),p(a.x,a.y)),if(b.y>a.y)Color(0xFF123B47)else Color(0xFF194B51),edge.copy(alpha=.45f))
      if(detail)for(f in 1..(h/1.5f).toInt()){val z=f*1.3f;if(z<h)line(p(a.x,a.y,z),p(b.x,b.y,z),edge.copy(alpha=.22f),.10f)}
   }}
   polygon(foot.map{p(it.x,it.y,h)},roof,edge.copy(alpha=.65f))
   if(detail){
      val center=Offset(foot.map{it.x}.average().toFloat(),foot.map{it.y}.average().toFloat())
      polygon(foot.map{q->val t=center+(q-center)*.80f;p(t.x,t.y,h+.08f)},Color.Transparent,edge.copy(alpha=.23f),.10f)
   }
 }
 fun block(u: Float,v: Float,w: Float,d: Float,h: Float,tone: Int=0,detail: Boolean=true)=building(points(u,v,w,d),h,tone,detail)
 fun house(u: Float,v: Float,w: Float=2.4f,d: Float=2.5f,tone: Int=0){
   block(u,v,w,d,1.2f,tone)
   polygon(listOf(p(u,v,1.2f),p(u+w/2,v,2.3f),p(u+w/2,v+d,2.3f),p(u,v+d,1.2f)),Color(0xFF437B76),edge.copy(alpha=.55f))
   polygon(listOf(p(u+w/2,v,2.3f),p(u+w,v,1.2f),p(u+w,v+d,1.2f),p(u+w/2,v+d,2.3f)),Color(0xFF255257),edge.copy(alpha=.5f))
 }
 fun courtyard(u: Float,v: Float,w: Float,d: Float,h: Float){
   rect(u,v,w,d,Color(0xFF1B4446))
   val a=1.5f
   building(listOf(Offset(u,v),Offset(u+w,v),Offset(u+w,v+d),Offset(u+w-a,v+d),Offset(u+w-a,v+a),Offset(u+a,v+a),Offset(u+a,v+d),Offset(u,v+d)),h,1)
   for(i in 0..2)tree(u+w/2,v+3+i*2.1f)
 }
 fun tree(u: Float,v: Float)=with(scope){val q=p(u,v,.6f);drawCircle(Color(0xFF173C3A),scale*.8f,q+Offset(scale*.3f,scale*.4f));drawCircle(Color(0xFF39766A),scale*.63f,q);drawCircle(Color(0xFF71AA84).copy(alpha=.2f),scale*.35f,q-Offset(scale*.2f,scale*.2f))}
 fun ellipse(u: Float,v: Float,rx: Float,ry: Float,z: Float=0f)=List(48){i->val a=i*PI/24;p(u+cos(a).toFloat()*rx,v+sin(a).toFloat()*ry,z)}
 fun stadium(u: Float,v: Float){
   polygon(ellipse(u,v,6.5f,4.5f),Color(0xFF10363D),edge.copy(alpha=.5f))
   polygon(ellipse(u,v,6.5f,4.5f,1.5f),Color(0xFF39746E),edge)
   polygon(ellipse(u,v,5.2f,3.3f,1.55f),Color(0xFF0C3039),edge.copy(alpha=.7f))
   polygon(ellipse(u,v,4.7f,2.9f,1.55f),Color(0xFF235C51),edge.copy(alpha=.4f))
   rect(u-3.5f,v-1.8f,7f,3.6f,Color(0xFF306C59),edge.copy(alpha=.5f),1.6f)
   line(p(u,v-1.8f,1.7f),p(u,v+1.8f,1.7f),edge.copy(alpha=.6f))
   for(a in 0..15){val t=a*PI/8;line(p(u+cos(t).toFloat()*5.3f,v+sin(t).toFloat()*3.3f,1.6f),p(u+cos(t).toFloat()*6.3f,v+sin(t).toFloat()*4.3f,1.6f),edge.copy(alpha=.65f))}
 }
 fun tank(u: Float,v: Float){polygon(ellipse(u,v,1.6f,1.5f),Color(0xFF0B2934));polygon(ellipse(u,v,1.6f,1.5f,2.5f),Color(0xFF3E716C),edge);polygon(ellipse(u,v,1.2f,1.1f,2.6f),Color.Transparent,edge.copy(alpha=.45f))}
 fun plant(u: Float,v: Float){
   block(u,v,7f,4f,2f,2)
   for(i in 0..3){val x=u+i*1.75f;polygon(listOf(p(x,v,2f),p(x+1.3f,v,3f),p(x+1.3f,v+4,3f),p(x,v+4,2f)),Color(0xFF396E69),edge.copy(alpha=.5f))}
   block(u+1,v+4.5f,1f,1f,6f,2);block(u+3,v+4.5f,1f,1f,5f,2)
   tank(u+6,v+6);tank(u+10,v+2);tank(u+10,v+6)
 }
 fun civic(u: Float,v: Float){
   block(u,v,8f,7f,1f,1);block(u+1,v+1,6f,5f,2.5f,1);block(u+2,v+1.5f,4f,3.5f,3.7f,3)
   for(i in 0..5)block(u+.7f+i*1.1f,v+6, .45f,.6f,2.8f,3,false)
   for(i in 0..2)rect(u-1-i*.4f,v+7+i*.4f,10f+i*.8f,.3f,Color(0xFF48756C))
 }
 fun plaza(u: Float,v: Float){
   rect(u,v,9f,8f,Color(0xFF285451),edge.copy(alpha=.25f))
   polygon(ellipse(u+4.5f,v+4,2.5f,2.4f),Color(0xFF346B65),edge)
   polygon(listOf(p(u+3.4f,v+4),p(u+5.4f,v+4),p(u+4.5f,v+4,7f)),Color(0xFF4D8D83),edge)
   for(i in 0..3){tree(u+1+i*2.3f,v+.7f);tree(u+1+i*2.3f,v+7.3f)}
 }
 fun drawDistrict()=with(scope){
   drawRect(Brush.verticalGradient(listOf(Color(0xFF082B33),Color(0xFF031D25))))
   val border=listOf(Offset(-2f,-2f),Offset(52f,-2f),Offset(52f,77f),Offset(-2f,77f))
   ground(border.map{it+Offset(0f,1f)},Color(0xFF08232C),Color(0xFF28717A))
   ground(border,Color(0xFF164047),Color(0xFF47928E))
   // Broad, legible roads; every district has a different deterministic architectural rhythm.
   for(u in listOf(7.5f,25f,42.5f))line(p(u,0f),p(u,75f),Color(0xFF082D36),2.1f)
   for(v in listOf(17f,35f,53f,66f))line(p(0f,v),p(50f,v),Color(0xFF082D36),2.2f)
   for(v in 3..73 step 5)for(u in listOf(7.5f,42.5f))line(p(u,v.toFloat()),p(u,v+1.4f),Color(0xFF80AD9D).copy(alpha=.35f),.13f)
   val seed=district!!.ordinal
   for(row in 0..7)for(col in 0..5){
    val u=1f+col*8.3f;val v=1f+row*8.5f
    if(row>=7 && col in 2..3)continue
    if(row==0 && col in 2..3)continue
    if(col==2 || col==3){if(row in listOf(2,4,6))continue}
    val height=1.6f+((row*13+col*7+seed*3)%7)*.42f
    block(u,v,5.5f,5.8f,height,(row+col+seed)%4)
    // Rooftop plant and warm windows add depth without depending on tiny labels.
    if((row+col+seed)%3==0)block(u+1.3f,v+1.3f,1.8f,2f,height+.5f,2,false)
    for(window in 0..2)line(p(u+.7f+window*1.6f,v+5.82f,height*.6f),p(u+1.45f+window*1.6f,v+5.82f,height*.6f),Color(0xFF8ED9CC).copy(alpha=.55f),.3f)
   }
   // Dispatch plaza and headquarters remain stable landmarks as calls move around them.
   rect(18.5f,3f,13f,10f,Color(0xFF1A4B51),Color(0xFF397E7D))
   for(i in 0..3){tree(19.5f+i*3.6f,3.8f);tree(19.5f+i*3.6f,12f)}
   rect(18f,65f,14f,9f,Color(0xFF20525A),Color(0xFF4D9994))
   if(district!=CityZone.FINANCIAL)block(20f,66f,10f,6f,2.5f,1)
   if(district!=CityZone.FINANCIAL)rect(21f,67f,8f,1f,Color(0xFF68D8CB),z=2.6f)
   for(i in 0..4)tree(2f+i*11.5f,74.5f)
 }

 fun draw()=with(scope){
   drawRect(Brush.verticalGradient(listOf(Color(0xFF042832),Color(0xFF021821))))
   for(i in 0..110 step 4){line(p(i.toFloat(),-10f),p(i.toFloat(),110f),dim.copy(alpha=.12f),.08f);line(p(-10f,i.toFloat()),p(110f,i.toFloat()),dim.copy(alpha=.12f),.08f)}
   val outline=listOf(Offset(16f,-6f),Offset(72f,-6f),Offset(74f,38f),Offset(77f,62f),Offset(85f,74f),Offset(79f,84f),Offset(72f,90f),Offset(68f,99f),Offset(57f,104f),Offset(43f,103f),Offset(31f,97f),Offset(29f,87f),Offset(23f,82f),Offset(18f,70f),Offset(15f,62f),Offset(17f,39f),Offset(13f,22f))
   ground(outline.map{it+Offset(0f,1f)},Color(0xFF0B303B),Color(0xFF21758A))
   ground(outline,Color(0xFF133C43),edge.copy(alpha=.5f))
   // Piers and bridge connections establish a continuous coastal city rather than floating slabs.
   for(v in listOf(8f,15f,45f,51f,67f,74f))rect(7f,v,10f,1.4f,Color(0xFF164553),dim)
   for(v in listOf(24f,56f,80f)){
      rect(72f,v,27f,1.8f,Color(0xFF143B46),dim);line(p(72f,v),p(99f,v),Color(0xFF43818A),.25f)
      for(u in listOf(77f,86f,95f))line(p(u,v),p(u,v,3f),edge.copy(alpha=.45f))
   }
   for(u in listOf(18f,27f,34f,43f,51f,62f,72f))line(p(u,-4f),p(u,96f),Color(0xFF082A35),1.2f)
   for(v in 4..98 step 6)line(p(15f,v.toFloat()),p(if(v>80)72f else 77f,v.toFloat()),Color(0xFF082A35),1.0f)
   // Every lot is deterministic, but has a different footprint, roof height and roof equipment.
   for(row in 0..15)for(col in 0..7){
      val u=18.5f+col*7f;val v=1f+row*6f
      if(v>82 && (u<31 || u>69))continue
      if(v>96 && (u<39 || u>62))continue
      if(u in 34f..50f && v in 18f..38f)continue
      if(u in 21f..33f && v in 5f..15f)continue
      if(u in 52f..66f && v in 41f..51f)continue
      if(u in 20f..33f && v in 42f..53f)continue
      if(u in 40f..53f && v in 67f..77f)continue
      if(u in 46f..60f && v in 84f..94f)continue
      val seed=((row*73856093 xor col*19349663) ushr 2)%13
      when(seed%5){
       0->courtyard(u,v,5.4f,4.3f,if(v>80)3.5f else 2.5f)
       1->{for(a in 0..1)for(b in 0..1)house(u+a*2.9f,v+b*2.4f,2.2f,1.8f,(row+col)%4)}
       2->{block(u,v,2.4f,3.8f,2f+seed*.28f,seed);block(u+3,v+.8f,2.3f,3f,1.7f+seed*.18f,seed+1)}
       3->{building(listOf(Offset(u,v),Offset(u+5.5f,v),Offset(u+5.5f,v+1.5f),Offset(u+2,v+1.5f),Offset(u+2,v+4.3f),Offset(u,v+4.3f)),2.4f,seed);block(u+3,v+2.2f,2.5f,2f,1.4f,seed+1)}
       else->{for(a in 0..2)block(u+a*1.9f,v,1.5f,4.1f,1.7f+(a+row)%3*.7f,seed+a)}
      }
   }
   // Major landmarks break the residential texture: stadium, park, factory, civic hall and plaza.
   stadium(27f,10f);plant(22f,44f);civic(54f,43f);plaza(42f,69f)
   rect(34.5f,18.5f,15.5f,19f,Color(0xFF123D35),dim)
   for(a in 0..4)for(b in 0..7){val u=35.5f+a*3f;val v=19.5f+b*2.3f;if((a*3+b)%5!=0)tree(u,v)}
   polygon(ellipse(42f,28f,3f,5f),Color(0xFF103642),dim)
   line(p(35f,20f),p(49f,36f),Color(0xFF426A54),.7f)
   // Distinct financial skyline, stepped tower and agency block.
   block(48f,85f,4f,4f,4f,1);block(49f,86f,2f,2f,7f,3)
   block(55f,87f,3f,4.5f,6f,2);block(55.7f,88f,1.6f,2.5f,8f,2)
   block(cityHq.x-2,cityHq.y+2,5f,3f,2.5f,3)
   polygon(ellipse(cityHq.x+.5f,cityHq.y+3.5f,1.1f,.9f,2.6f),Color.Transparent,Color(0xFFE7C778))
   // Rail terminal and rows of port sheds.
   for(i in 0..2){block(20f+i*3.5f,63f,2.6f,8f,1.5f,i);for(j in 0..3)line(p(20.3f+i*3.5f,63f+j*2,1.6f),p(22.3f+i*3.5f,63f+j*2,1.6f),edge.copy(alpha=.35f))}
   // Atmospheric pools of light are restrained so mission markers retain priority.
   for(q in listOf(p(28f,12f),p(60f,42f),p(43f,70f))){drawCircle(Brush.radialGradient(listOf(Color(0xFF93CFC0).copy(alpha=.09f),Color.Transparent),q,size.minDimension*.18f),size.minDimension*.18f,q)}
   for(y in 0..size.height.toInt() step 5)drawLine(Color.Black.copy(alpha=.035f),Offset(0f,y.toFloat()),Offset(size.width,y.toFloat()),1f)
 }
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


/** Portrait district model with uniform world units: resize never flattens streets or buildings. */
fun districtPointInViewport(width: Float,height: Float,u: Float,v: Float): Offset {
 val unit=min(width/58f,height/84f)
 return Offset(width/2+(u-25f)*unit,height/2+(v-37.5f)*unit)
}
fun DrawScope.drawDistrict(zone: CityZone){CityRenderer(this,zone).drawDistrict()}
