package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.capeops.engine.HeroRules
import com.capeops.engine.AgencyEngine
import com.capeops.engine.model.*
import kotlinx.coroutines.delay

private fun actionSpeech(h: Hero,variant: Int=0)=if(h.intercepted)"Меня перехватили!" else  when(h.deployment){
 DeploymentState.RETURNING->listOf("Возвращаюсь!","Еду на базу.","Держу курс на штаб.","Скоро буду дома.","Обратный маршрут принят.")[variant.mod(5)]
 DeploymentState.EN_ROUTE->listOf("Уже в пути!","Вызов принят. Выдвигаюсь.","Направляюсь к цели.","Маршрут вижу. Поехали!","На связи. Иду на вызов.")[variant.mod(5)]
 DeploymentState.EXECUTING->"На месте."
 DeploymentState.RESTING->"Передышка…"
 DeploymentState.READY->"Снова готов!"
 DeploymentState.BENCHED->"Нужна помощь."
}
@Composable fun HeroDock5Slots(heroes: List<Hero>,onRest:(String)->Unit,modifier:Modifier=Modifier,onInspect:(String)->Unit={},agency: Map<String,Int> = emptyMap(),compact: Boolean=false,slots: Int=5){
 val previous=remember{mutableMapOf<String,DeploymentState>()}
 var speechHero by remember{mutableStateOf<String?>(null)}
 var speech by remember{mutableStateOf("")}
 var spokenAt by remember{mutableLongStateOf(0L)}
 LaunchedEffect(heroes.map{it.id to it.deployment}){
  val changed=heroes.firstOrNull{previous.containsKey(it.id) && previous[it.id]!=it.deployment}
  heroes.forEach{previous[it.id]=it.deployment}
  val now=android.os.SystemClock.elapsedRealtime()
  if(changed!=null && now-spokenAt>=5000){speechHero=changed.id;speech=actionSpeech(changed,(spokenAt/100L+changed.id.hashCode()).toInt());spokenAt=now}
 }
 LaunchedEffect(spokenAt){if(speechHero!=null){delay(1700);speechHero=null}}
 val transition=rememberInfiniteTransition(label="hero activity")
 val phase by transition.animateFloat(0f,1f,infiniteRepeatable(tween(2200,easing=LinearEasing)),label="activity ring")
 Row(modifier.background(Bg).padding(horizontal=4.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)){
  repeat(slots){i->val h=heroes.getOrNull(i)
   Column(Modifier.weight(1f).fillMaxHeight(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
    if(!compact)Box(Modifier.fillMaxWidth().height(36.dp),contentAlignment=Alignment.BottomCenter){
     if(h!=null && speechHero==h.id)Text(speech,color=Ink,fontSize=9.sp,lineHeight=10.sp,maxLines=3,modifier=Modifier.background(Paper,RoundedCornerShape(8.dp)).padding(horizontal=5.dp,vertical=2.dp))
    }
    if(h==null){Box(Modifier.size(58.dp).border(1.dp,Frame.copy(alpha=.3f),CircleShape),contentAlignment=Alignment.Center){Text("—",color=Frame)};return@Column}
    val ready=HeroRules.deployable(h)
    val injured=HeroStatus.INJURED in h.statuses
    val color=when{h.intercepted->Red;injured->Red;ready->Green;h.deployment==DeploymentState.RESTING->Amber;else->Cyan}
    Box(Modifier.size(58.dp).semantics{contentDescription="${h.name}, ${actionSpeech(h)}, усталость ${h.fatigue}%"}.clickable{onInspect(h.id)},contentAlignment=Alignment.Center){
     val resource=heroPortraitResource(h.id)
     if(resource!=null)Image(gameArtPainter(resource),h.name,Modifier.size(50.dp).clip(CircleShape).background(Panel).border(1.dp,color.copy(alpha=.5f),CircleShape),contentScale=ContentScale.Crop)
     else Box(Modifier.size(50.dp).clip(CircleShape)){HeroAvatar(h,50.dp)}
     Canvas(Modifier.fillMaxSize()){
      if(!ready && !injured){
       val sweep=if(h.deployment==DeploymentState.RESTING)110f else 230f
       drawArc(color.copy(alpha=if(h.deployment==DeploymentState.RESTING).4f+phase*.5f else .9f),if(h.deployment==DeploymentState.RETURNING)-phase*360 else phase*360,sweep,false,Offset(1.dp.toPx(),1.dp.toPx()),size=androidx.compose.ui.geometry.Size(size.width-2.dp.toPx(),size.height-2.dp.toPx()),style=Stroke(2.dp.toPx()))
      }
     }
     Box(Modifier.align(Alignment.BottomEnd).size(17.dp).background(color,CircleShape).border(1.dp,Bg,CircleShape),contentAlignment=Alignment.Center){Text(when{h.intercepted->"⚔";injured->"+";ready->"✓";h.deployment==DeploymentState.RETURNING->"↩";h.deployment==DeploymentState.EN_ROUTE->"➜";h.deployment==DeploymentState.RESTING->"z";else->"•"},color=Bg,fontSize=12.sp)}
    }
    Text(h.name.replace("-","-\n"),color=Paper,fontSize=12.sp,lineHeight=14.sp,maxLines=2,modifier=Modifier.height(29.dp),textAlign=androidx.compose.ui.text.style.TextAlign.Center)
    if(h.fatigue==0)Spacer(Modifier.height(2.dp))else LinearProgressIndicator(progress={h.fatigue/100f},color=if(h.fatigue>=70)Red else Amber,trackColor=Panel,modifier=Modifier.fillMaxWidth(.72f).height(2.dp))
    if(ready && (h.fatigue>0 || HeroStatus.FATIGUED in h.statuses))Text(if(h.fatigue>0)"${h.fatigue}% • отдых" else "Отдых",Modifier.heightIn(min=32.dp).semantics{contentDescription="Отправить отдыхать: ${h.name}"}.clickable{onRest(h.id)}.padding(top=5.dp),color=Amber,fontSize=11.sp)
    else Text(if(injured)"Травма" else if(h.intercepted)"В бою" else if(ready)"Готов" else "${kotlin.math.ceil(h.timer).toInt()} с",color=color,fontSize=11.sp,modifier=Modifier.heightIn(min=32.dp))
   }
  }
 }
}
