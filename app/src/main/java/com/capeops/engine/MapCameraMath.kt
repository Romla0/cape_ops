package com.capeops.engine
import kotlin.math.*
data class MapPoint(val x: Float,val y: Float)
data class MapCamera(val zoom: Float=1f,val angle: Float=0f,val panX: Float=0f,val panY: Float=0f)
object MapCameraMath {
 const val MIN_ZOOM=.6f;const val MAX_ZOOM=5.5f
 private fun rotate(x: Float,y: Float,degrees: Float): MapPoint {val r=degrees*PI/180;return MapPoint((x*cos(r)-y*sin(r)).toFloat(),(x*sin(r)+y*cos(r)).toFloat())}
 fun project(x: Float,y: Float,w: Float,h: Float,c: MapCamera): MapPoint {
   val p=rotate((x-w/2)*c.zoom,(y-h/2)*c.zoom,c.angle)
   return MapPoint(w/2+p.x+c.panX,h/2+p.y+c.panY)
 }
 fun gesture(c: MapCamera,w: Float,h: Float,anchorX: Float,anchorY: Float,dx: Float,dy: Float,scale: Float,rotation: Float): MapCamera {
   val zoom=(c.zoom*scale).coerceIn(MIN_ZOOM,MAX_ZOOM);val ratio=zoom/c.zoom
   val p=rotate((anchorX-w/2-c.panX)*ratio,(anchorY-h/2-c.panY)*ratio,rotation)
   return clamp(MapCamera(zoom,((c.angle+rotation+540)%360)-180,anchorX-w/2-p.x+dx,anchorY-h/2-p.y+dy),w,h)
 }
 fun focus(x: Float,y: Float,w: Float,h: Float,zoom: Float)=clamp(MapCamera(zoom.coerceIn(MIN_ZOOM,MAX_ZOOM),0f,(w/2-x)*zoom,(h/2-y)*zoom),w,h)
 fun fit(points: List<MapPoint>,w: Float,h: Float,padding: Float=24f,bottom: Float=64f): MapCamera {
   require(points.isNotEmpty())
   if(w<=0 || h<=0)return MapCamera()
   val left=points.minOf{it.x};val right=points.maxOf{it.x};val top=points.minOf{it.y};val low=points.maxOf{it.y}
   val zoom=minOf((w-2*padding).coerceAtLeast(1f)/(right-left).coerceAtLeast(1f),(h-padding-bottom).coerceAtLeast(1f)/(low-top).coerceAtLeast(1f)).coerceIn(MIN_ZOOM,MAX_ZOOM)
   val cx=(left+right)/2;val cy=(top+low)/2
   return MapCamera(zoom,0f,(w/2-cx)*zoom,(h/2-cy)*zoom+(padding-bottom)/2)
 }
 fun clamp(c: MapCamera,w: Float,h: Float): MapCamera {
   if(w<=0 || h<=0)return c
   val corners=listOf(project(0f,0f,w,h,c.copy(panX=0f,panY=0f)),project(w,0f,w,h,c.copy(panX=0f,panY=0f)),project(0f,h,w,h,c.copy(panX=0f,panY=0f)),project(w,h,w,h,c.copy(panX=0f,panY=0f)))
   return c.copy(panX=c.panX.coerceIn(w*.15f-corners.maxOf{it.x},w*.85f-corners.minOf{it.x}),panY=c.panY.coerceIn(h*.15f-corners.maxOf{it.y},h*.85f-corners.minOf{it.y}))
 }
}
