package com.capeops
import android.app.*
import android.os.*
import android.content.*
import android.view.*
import android.view.accessibility.AccessibilityNodeInfo

/** Device smoke test: two fingers must not open debug; three downward fingers must. */
class DebugGestureInstrumentation: Instrumentation(){
 private var artMode=false
 private var iconMode=false
 private var diceMode=false
 override fun onCreate(arguments: Bundle?){super.onCreate(arguments);diceMode=arguments?.getString("mode")=="dice";iconMode=arguments?.getString("mode")=="icon";artMode=arguments?.getString("mode")=="art";start()}
 private fun contains(node: AccessibilityNodeInfo?,text: String): Boolean {
  if(node==null)return false
  if(node.text?.contains(text)==true)return true
  return (0 until node.childCount).any{contains(node.getChild(it),text)}
 }
 private fun find(node: AccessibilityNodeInfo?,prefix: String): AccessibilityNodeInfo? {
  if(node==null)return null
  if(node.text?.startsWith(prefix)==true)return node
  for(i in 0 until node.childCount)find(node.getChild(i),prefix)?.let{return it}
  return null
 }
 private fun swipe(count: Int){
  val metrics=targetContext.resources.displayMetrics
  val density=metrics.density
  val down=SystemClock.uptimeMillis()
  val props=Array(count){i->MotionEvent.PointerProperties().apply{id=i;toolType=MotionEvent.TOOL_TYPE_FINGER}}
  val coords=Array(count){i->MotionEvent.PointerCoords().apply{x=metrics.widthPixels*(i+1f)/(count+1f);y=80*density;pressure=1f;size=1f}}
  fun event(n: Int,action: Int){
   val e=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,n,props,coords,0,0,1f,1f,0,0,InputDevice.SOURCE_TOUCHSCREEN,0)
   sendPointerSync(e);e.recycle();SystemClock.sleep(25)
  }
  event(1,MotionEvent.ACTION_DOWN)
  for(i in 1 until count)event(i+1,MotionEvent.ACTION_POINTER_DOWN or (i shl MotionEvent.ACTION_POINTER_INDEX_SHIFT))
  repeat(12){step->coords.forEach{it.y=(80+step*9)*density};event(count,MotionEvent.ACTION_MOVE)}
  for(i in count-1 downTo 1)event(i+1,MotionEvent.ACTION_POINTER_UP or (i shl MotionEvent.ACTION_POINTER_INDEX_SHIFT))
  event(1,MotionEvent.ACTION_UP)
 }
 override fun onStart(){
  val result=Bundle()
  try{
   if(artMode){
    val entries=org.json.JSONObject(targetContext.assets.open("art/catalog.json").bufferedReader().use{it.readText()}).getJSONObject("entries")
    var count=0
    entries.keys().forEach{key->
     val r=entries.getJSONObject(key)
     if(r.has("file")){
      val id=targetContext.resources.getIdentifier(key,"drawable",targetContext.packageName)
      check(id!=0){"Missing art resource ID: $key"}
      check(targetContext.resources.getResourceEntryName(id)==key){"Alias name changed: $key"}
      val image=com.capeops.ui.GameArtStore.bitmap(targetContext,key)
      check(image!=null && image.width==r.getInt("width") && image.height==r.getInt("height")){"Incorrect region for $key"};count++
     }
    }
    val heroes=com.capeops.data.SeedDatabase.heroes.take(5)
    val base=com.capeops.engine.CampaignEngine.initial().copy(roster=heroes,active=heroes.map{it.id},cash=2500,reputation=500,bossIntel=com.capeops.engine.model.CityZone.entries.associateWith{3})
    fun fixture(name: String,u: com.capeops.GameUi){java.io.File(targetContext.cacheDir,name).writeText(kotlinx.serialization.json.Json{encodeDefaults=true}.encodeToString(com.capeops.GameUi.serializer(),u))}
    fixture("qa-five.json",com.capeops.GameUi(campaign=base,screen="districts"))
    for(zone in listOf(com.capeops.engine.model.CityZone.FINANCIAL,com.capeops.engine.model.CityZone.GREENWICH)){
     val c=base.copy(defeatedDistrictBosses=if(zone==com.capeops.engine.model.CityZone.GREENWICH)setOf(com.capeops.engine.model.CityZone.FINANCIAL)else emptySet())
     val encounter=com.capeops.engine.DistrictBossEngine.start(c,zone)!!
     for(stage in 1..2){val battle=encounter.copy(missions=encounter.missions.map{it.copy(stage=stage)});fixture("qa-arena-${zone.name}-$stage.json",com.capeops.GameUi(campaign=c,shift=battle,bossFight=true,screen="boss"))}
    }
    result.putString("verification","Decoded and mapped $count catalog images")
    finish(Activity.RESULT_OK,result);return
   }
   if(iconMode){
    val icon=targetContext.packageManager.getApplicationIcon(targetContext.packageName)
    check(icon is android.graphics.drawable.AdaptiveIconDrawable){"Launcher icon is not adaptive"}
    val size=256;icon.setBounds(0,0,size,size)
    fun save(name: String,rounded: Boolean,themed: Boolean=false){
     val bitmap=android.graphics.Bitmap.createBitmap(size,size,android.graphics.Bitmap.Config.ARGB_8888)
     val canvas=android.graphics.Canvas(bitmap)
     val mask=android.graphics.Path().apply{if(rounded)addRoundRect(0f,0f,size.toFloat(),size.toFloat(),size*.23f,size*.23f,android.graphics.Path.Direction.CW)else addCircle(size/2f,size/2f,size/2f,android.graphics.Path.Direction.CW)}
     canvas.clipPath(mask)
     if(themed && android.os.Build.VERSION.SDK_INT>=33){
      canvas.drawColor(android.graphics.Color.rgb(8,42,49));val mono=icon.monochrome;check(mono!=null){"Themed icon is missing"}
      mono.bounds=icon.foreground.bounds;mono.setTint(android.graphics.Color.rgb(90,229,221));mono.draw(canvas)
     }else{icon.background.draw(canvas);icon.foreground.draw(canvas)}
     java.io.FileOutputStream(java.io.File(targetContext.cacheDir,name)).use{bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)}
    }
    save("qa-launcher-circle.png",false);save("qa-launcher-rounded.png",true);save("qa-launcher-themed.png",false,true)
    result.putString("verification","Adaptive launcher, round/squircle masks and themed monochrome rendered")
    finish(Activity.RESULT_OK,result);return
   }
   targetContext.startActivity(Intent(Intent.ACTION_MAIN).setClassName("com.capeops","com.capeops.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
   SystemClock.sleep(800)
   if(diceMode){
    var button: AccessibilityNodeInfo?=null
    val deadline=SystemClock.uptimeMillis()+3000
    while(button==null && SystemClock.uptimeMillis()<deadline){button=find(uiAutomation.rootInActiveWindow,"ПОНЯТНО");if(button==null)SystemClock.sleep(30)}
    check(button!=null){"Outcome confirmation never appeared"}
    check(!contains(uiAutomation.rootInActiveWindow,"d20")){"Dice calculation leaked into outcome"}
    SystemClock.sleep(3200)
    check(find(uiAutomation.rootInActiveWindow,"ПОНЯТНО")!=null){"Outcome disappeared before confirmation"}
    val before=org.json.JSONObject(targetContext.getSharedPreferences("cape_ops_v1",0).getString("save",null)!!).getJSONObject("shift")
    check(!before.isNull("pendingDice")){"Result resolved automatically"}
    val bitmap=uiAutomation.takeScreenshot()
    java.io.FileOutputStream(java.io.File(targetContext.cacheDir,"qa-dice.png")).use{bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)}
    var clickable=find(uiAutomation.rootInActiveWindow,"ПОНЯТНО")!!
    while(!clickable.isClickable && clickable.parent!=null)clickable=clickable.parent
    check(clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK)){"Outcome confirmation failed"}
    SystemClock.sleep(300)
    val after=org.json.JSONObject(targetContext.getSharedPreferences("cape_ops_v1",0).getString("save",null)!!).getJSONObject("shift")
    check(after.isNull("pendingDice")){"Confirmed result was not resolved"}
    result.putString("verification","Outcome only; no dice calculations; persists until confirmed; resolves after tap")
    finish(Activity.RESULT_OK,result);return
   }
   SystemClock.sleep(800)
   swipe(2);SystemClock.sleep(300)
   check(!contains(uiAutomation.rootInActiveWindow,"МЕНЮ РАЗРАБОТЧИКА")){"Two fingers opened debug"}
   swipe(3);SystemClock.sleep(500)
   check(contains(uiAutomation.rootInActiveWindow,"МЕНЮ РАЗРАБОТЧИКА")){"Three fingers did not open debug"}
   result.putString("verification","Two fingers ignored; three-finger downward swipe opens developer menu")
   finish(Activity.RESULT_OK,result)
  }catch(t: Throwable){result.putString("error",t.stackTraceToString());finish(Activity.RESULT_CANCELED,result)}
 }
}
