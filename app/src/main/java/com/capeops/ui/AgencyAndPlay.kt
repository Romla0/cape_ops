package com.capeops.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun PlayAction(u: GameUi,vm: GameViewModel){
 val c=u.campaign;val running=u.shift?.finished==false
 val healthy=c.roster.count{it.id in c.active && HeroStatus.INJURED !in it.statuses}
 val enabled=u.bossFight || (c.outcome==Outcome.PLAYING && (running || (c.active.size in 1..5 && healthy>0)))
 val nextDay=c.day+if(u.shift?.finished==true && !u.bossFight && c.outcome==Outcome.PLAYING)1 else 0
 val transition=rememberInfiniteTransition(label="play action")
 val glow by transition.animateFloat(.15f,.4f,infiniteRepeatable(tween(1300),RepeatMode.Reverse),label="play glow")
 val scale by transition.animateFloat(1f,1.014f,infiniteRepeatable(tween(1300),RepeatMode.Reverse),label="play breathe")
 Column(Modifier.fillMaxWidth().background(Panel).padding(horizontal=14.dp,vertical=10.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Button(onClick=vm::playGame,enabled=enabled,shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=Green,contentColor=Color(0xFF062018)),modifier=Modifier.fillMaxWidth().height(54.dp).graphicsLayer{scaleX=if(enabled)scale else 1f;scaleY=if(enabled)scale else 1f}.shadow(if(enabled)(8+12*glow).dp else 0.dp,RoundedCornerShape(16.dp),ambientColor=Green,spotColor=Green)){
   Text("▶ ИГРАТЬ",fontSize=18.sp,fontWeight=FontWeight.Black)
  }
  Text(when{u.bossFight->"${if(running)"Продолжить бой" else "Результат боя"} • Лига Пустоты";c.outcome!=Outcome.PLAYING->"Контракт завершён. Для нового забега сбросьте прогресс.";!enabled->"Выберите здоровых героев во вкладке «Колода»";running->"Продолжить смену • День ${c.day}";else->"День $nextDay • До ${shiftClock(PacingDirector.duration(nextDay))} • Герои $healthy/5"},color=PaperDark,fontSize=10.sp,lineHeight=14.sp,modifier=Modifier.padding(top=5.dp))
 }
}
@Composable fun QuestShortcut(onClick:()->Unit,modifier: Modifier=Modifier){
 IconButton(onClick=onClick,modifier=modifier.size(36.dp).background(Panel,RoundedCornerShape(8.dp)).border(1.dp,Frame,RoundedCornerShape(8.dp)).semantics{contentDescription="Квесты"}){
  Canvas(Modifier.size(23.dp)){
   val inset=size.width*.17f
   drawRoundRect(Paper,Offset(inset,size.height*.1f),Size(size.width*.65f,size.height*.8f),CornerRadius(3.dp.toPx()))
   drawLine(Amber,Offset(inset,size.height*.12f),Offset(size.width*.83f,size.height*.12f),3.dp.toPx())
   listOf(.4f,.57f,.72f).forEach{y->drawLine(Ink,Offset(size.width*.32f,size.height*y),Offset(size.width*.7f,size.height*y),1.dp.toPx())}
  }
 }
}
@Composable fun AgencyScreen(u: GameUi,vm: GameViewModel){
 val c=u.campaign
 val names=mapOf("tech" to "Техно-центр","media" to "Медиа-центр","helicopters" to "Вертолёты","negotiator" to "Переговорщик")
 val effects=mapOf("tech" to "+1 Интеллекта всем героям","media" to "+1 Харизмы и +20% оплаты вызовов","helicopters" to "Перелёты на 15% быстрее","negotiator" to "Штраф безопасности на 25% меньше")
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).verticalScroll(rememberScrollState()).padding(start=18.dp,end=18.dp,top=18.dp,bottom=32.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  Text("АГЕНТСТВО",color=Paper,fontSize=25.sp,fontWeight=FontWeight.Black)
  Text("Лицензия • ${c.alp} ALP",color=Cyan,fontSize=18.sp)
  Text("Очки лицензии выдаются за итоги контракта. Улучшения сохраняются между забегами.",color=PaperDark,fontSize=12.sp,lineHeight=18.sp)
  if(u.shift?.finished==false)Text("Изменения вступят в силу со следующей смены.",color=Amber,fontSize=12.sp)
  Column(Modifier.fillMaxWidth().border(1.dp,Frame,RoundedCornerShape(12.dp)).background(Panel,RoundedCornerShape(12.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
   Text("ШТАБ",color=Paper,fontSize=17.sp,fontWeight=FontWeight.Bold)
   Text("${c.roster.size}/${c.capacity} мест занято",color=Cyan,fontSize=14.sp)
   if(c.capacity<15)Button(onClick={vm.campaign{BaseEngine.expand(it)}},enabled=c.cash>=if(c.capacity==6)1000 else 2000,modifier=Modifier.fillMaxWidth()){
    Text("РАСШИРИТЬ ШТАБ • $${if(c.capacity==6)1000 else 2000}")
   }else Text("Штаб полностью расширен",color=Green,fontSize=12.sp)
  }
  BaseEngine.prices.forEach{(key,cost)->
   val owned=key in c.unlocks
   Column(Modifier.fillMaxWidth().border(1.dp,if(owned)Green.copy(alpha=.5f)else Frame,RoundedCornerShape(12.dp)).background(Panel,RoundedCornerShape(12.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
    Text(names[key]?:key,color=Paper,fontSize=18.sp,fontWeight=FontWeight.Bold)
    Text(effects[key]?:"",color=PaperDark,fontSize=13.sp,lineHeight=19.sp)
    OutlinedButton(onClick={vm.campaign{BaseEngine.unlock(it,key)}},enabled=!owned && c.alp>=cost,modifier=Modifier.fillMaxWidth()){Text(if(owned)"✓ ОТКРЫТО" else "УЛУЧШИТЬ • $cost ALP")}
   }
  }
  Text("ТИП ШТАБА",color=Cyan,fontSize=13.sp)
  listOf("standard","tech","media").filter{it=="standard" || it in c.unlocks}.forEach{key->OutlinedButton(onClick={vm.campaign{BaseEngine.hq(it,key)}},modifier=Modifier.fillMaxWidth()){
   Text((if(c.hq==key)"✓ " else "")+when(key){"tech"->"Техно-центр";"media"->"Медиа-агентство";else->"Стандартный участок"})
  }}
  listOf("helicopters","negotiator").filter{it in c.unlocks}.forEach{key->Row(verticalAlignment=Alignment.CenterVertically){Checkbox(key in c.dispatcher,{vm.campaign{BaseEngine.dispatcher(it,key)}});Text(names[key]!!,color=Paper,fontSize=13.sp)}}
 }
}
