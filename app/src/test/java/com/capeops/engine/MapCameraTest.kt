package com.capeops.engine
import org.junit.Test
import org.junit.Assert.*
class MapCameraTest {
 @Test fun pinUnderGestureAnchorDoesNotJumpDuringZoomAndRotation(){
  val c=MapCameraMath.gesture(MapCamera(),400f,600f,120f,220f,0f,0f,2f,30f)
  val pin=MapCameraMath.project(120f,220f,400f,600f,c)
  assertEquals(120f,pin.x,.001f);assertEquals(220f,pin.y,.001f)
 }
 @Test fun focusCentersTheRequestedRegionAndClampsZoom(){
  val c=MapCameraMath.focus(200f,450f,400f,600f,3f)
  val p=MapCameraMath.project(200f,450f,400f,600f,c)
  assertEquals(200f,p.x,.001f);assertEquals(300f,p.y,.001f)
  assertEquals(MapCameraMath.MAX_ZOOM,MapCameraMath.gesture(c,400f,600f,200f,300f,0f,0f,100f,0f).zoom,0f)
 }
 @Test fun fitKeepsEveryDistrictCornerInsideTheVisibleViewport(){
  val corners=listOf(MapPoint(150f,1700f),MapPoint(750f,1700f),MapPoint(150f,2100f),MapPoint(750f,2100f))
  val camera=MapCameraMath.fit(corners,1080f,1600f,60f,150f)
  corners.forEach{q->val p=MapCameraMath.project(q.x,q.y,1080f,1600f,camera);assertTrue(p.x>=59.9 && p.x<=1020.1);assertTrue(p.y>=59.9 && p.y<=1450.1)}
 }

}
