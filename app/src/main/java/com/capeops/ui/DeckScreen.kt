package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.semantics.*
import com.capeops.*
import com.capeops.data.SeedDatabase
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun DeckScreen(u: GameUi,vm: GameViewModel){
 val c=u.campaign;val running=u.shift?.finished==false
 var selected by remember{mutableStateOf<String?>(null)}
 var ownedProfile by remember{mutableStateOf(true)}
 var unhired by rememberSaveable{mutableStateOf(false)}
 var descending by rememberSaveable{mutableStateOf(false)}
 val comparator=if(descending)compareByDescending<Hero>{it.rarity.ordinal}.thenBy{it.name}else compareBy<Hero>{it.rarity.ordinal}.thenBy{it.name}
 val owned=c.roster.sortedWith(comparator)
 val locked=SeedDatabase.heroes.filter{candidate->c.roster.none{it.id==candidate.id}}.sortedWith(comparator)
 val canStart=!running && u.shift==null && c.outcome==Outcome.PLAYING && c.active.size in 1..5 && c.roster.any{it.id in c.active && HeroStatus.INJURED !in it.statuses}
 val transition=rememberInfiniteTransition(label="start shift")
 val pulse by transition.animateFloat(.15f,.4f,infiniteRepeatable(tween(1300),RepeatMode.Reverse),label="start glow")
 val scale by transition.animateFloat(1f,1.014f,infiniteRepeatable(tween(1300),RepeatMode.Reverse),label="start breathe")
 Column(Modifier.fillMaxSize().opsBackdrop()){
  Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=12.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
    Column{Text("ВАША КОМАНДА",color=Paper,fontSize=22.sp,fontWeight=FontWeight.Black);Text("Выбрано ${c.active.size}/5 • $${c.cash}",color=Cyan,fontSize=12.sp)}
    TextButton(onClick={descending=!descending}){Text("Редкость ${if(descending)"↓" else "↑"}",fontSize=12.sp)}
   }
   Text(if(running)"Состав зафиксирован до конца смены." else "Портрет — досье. Галочка — в команду на смену.",color=PaperDark,fontSize=12.sp,lineHeight=17.sp)
   @Composable fun grid(list: List<Hero>,hired: Boolean){
    list.chunked(5).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
     row.forEach{h->Column(Modifier.weight(1f).border(1.dp,rarityColor(h.rarity),RoundedCornerShape(8.dp)).background(Panel,RoundedCornerShape(8.dp)).padding(3.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)){
      Box(Modifier.fillMaxWidth().aspectRatio(.8f).clip(RoundedCornerShape(5.dp)).clickable{ownedProfile=hired;selected=h.id}){
       HeroPortraitPlate(h,Modifier.fillMaxSize())
       Text("${h.level}",Modifier.align(Alignment.BottomStart).background(Bg.copy(alpha=.85f)).padding(horizontal=3.dp),color=Paper,fontSize=9.sp)
       if(hired)Box(Modifier.align(Alignment.TopEnd).size(23.dp).background(if(HeroStatus.INJURED in h.statuses)Red else if(h.id in c.active)Green else Bg.copy(alpha=.8f),CircleShape).semantics{contentDescription=(if(h.id in c.active)"Убрать из смены: " else "Выбрать на смену: ")+h.name}.clickable(enabled=!running && (h.id in c.active || (HeroStatus.INJURED !in h.statuses && c.active.size<5))){vm.campaign{BaseEngine.active(it,h.id)}},contentAlignment=Alignment.Center){Text(if(h.id in c.active)"✓" else "+",color=if(h.id in c.active)Ink else Paper,fontSize=15.sp)}
      }
      Text(h.name,color=Paper,fontSize=9.sp,lineHeight=11.sp,maxLines=2,modifier=Modifier.fillMaxWidth().height(24.dp))
      if(hired)Text(if(HeroStatus.INJURED in h.statuses)"ТРАВМА" else if(h.id in c.active)"НА СМЕНУ" else "РЕЗЕРВ",color=if(HeroStatus.INJURED in h.statuses)Red else if(h.id in c.active)Green else PaperDark,fontSize=7.sp,maxLines=1)
      else TextButton(onClick={vm.campaign{BaseEngine.recruit(it,h.id)}},enabled=c.cash>=h.hire && c.roster.size<c.capacity && (h.rarity!=Rarity.LEGENDARY || c.reputation>=120 || c.eliteMarketUnlocked),contentPadding=PaddingValues(0.dp),modifier=Modifier.fillMaxWidth().height(24.dp)){Text("$${h.hire}",fontSize=8.sp)}
     }}
     repeat(5-row.size){Spacer(Modifier.weight(1f))}
    }}
   }
   grid(owned,true)
   if(owned.any{HeroStatus.INJURED in it.statuses})Text("Травма: снимите галочку, чтобы оставить героя в резерве. Резерв лечит за полную смену.",color=Amber,fontSize=11.sp,lineHeight=16.sp)
   OutlinedButton(onClick={unhired=!unhired},modifier=Modifier.fillMaxWidth()){Text("${if(unhired)"▾" else "▸"} НЕ НАНЯТО • ${locked.size}",fontSize=12.sp)}
   if(unhired){
    Text("Редкие: ур. 3 • Эпики: ур. 6 • Легенды: ур. 9\nДля найма легенд нужно 120 REP.",color=PaperDark,fontSize=11.sp,lineHeight=16.sp)
    grid(locked,false)
   }
   TextButton(onClick={vm.screen("districts")},modifier=Modifier.fillMaxWidth()){Text("ЛИГА ПУСТОТЫ • КОНТРОЛЬ РАЙОНОВ",fontSize=11.sp)}
   if(c.capacity<15)TextButton(onClick={vm.campaign{BaseEngine.expand(it)}},enabled=c.cash>=if(c.capacity==6)1000 else 2000,modifier=Modifier.fillMaxWidth()){Text("Штаб ${c.roster.size}/${c.capacity} • Расширить $${if(c.capacity==6)1000 else 2000}",fontSize=11.sp)}
  }
  Column(Modifier.fillMaxWidth().background(Panel).padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){
   Button(onClick={if(running)vm.screen(if(u.bossFight)"boss" else "shift")else if(u.shift?.finished==true)vm.continueCampaign()else vm.begin()},enabled=canStart || running || u.shift?.finished==true,modifier=Modifier.fillMaxWidth().height(54.dp).graphicsLayer{scaleX=if(canStart)scale else 1f;scaleY=if(canStart)scale else 1f}.shadow(if(canStart)(8+12*pulse).dp else 0.dp,RoundedCornerShape(16.dp),ambientColor=Green,spotColor=Green),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=Green,contentColor=Color(0xFF062018))){
    Text(if(running)"▶ ПРОДОЛЖИТЬ" else if(u.shift?.finished==true)"▶ СЛЕДУЮЩИЙ ДЕНЬ" else "▶ НАЧАТЬ СМЕНУ • ${c.active.size}/5",fontSize=16.sp,fontWeight=FontWeight.Black)
   }
   Text("Смена до ${shiftClock(PacingDirector.duration(c.day))} • Вызовов по плану: ${PacingDirector.quota(c.day)}",color=PaperDark,fontSize=10.sp,modifier=Modifier.padding(top=5.dp))
  }
 }
 selected?.let{id->HeroCardDialog(if(ownedProfile)c.copy(roster=owned)else c.copy(roster=locked,active=emptyList()),id,{selected=null},if(ownedProfile && !running)({change->vm.campaign(change)})else null)}
}
