package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.*
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
@Composable private fun TeamCircle(h: Hero?,gray: Boolean,modifier: Modifier=Modifier){
 Box(modifier,contentAlignment=Alignment.Center){
  if(h==null)Canvas(Modifier.fillMaxSize()){
   drawCircle(Frame.copy(alpha=.4f),style=Stroke(1.dp.toPx(),pathEffect=PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(),5.dp.toPx()))))
   drawLine(Cyan.copy(alpha=.5f),center-Offset(7.dp.toPx(),0f),center+Offset(7.dp.toPx(),0f),2.dp.toPx());drawLine(Cyan.copy(alpha=.5f),center-Offset(0f,7.dp.toPx()),center+Offset(0f,7.dp.toPx()),2.dp.toPx())
  }else{
   val art=heroPortraitResource(h.id)
   if(art!=null)Image(gameArtPainter(art),null,Modifier.fillMaxSize().clip(CircleShape).background(Panel),contentScale=androidx.compose.ui.layout.ContentScale.Crop,colorFilter=if(gray)ColorFilter.colorMatrix(ColorMatrix().apply{setToSaturation(0f)})else null,alpha=if(gray).5f else 1f)
   else Box(Modifier.fillMaxSize().clip(CircleShape)){HeroAvatar(h,64.dp)}
   Canvas(Modifier.fillMaxSize()){drawCircle(rarityColor(h.rarity).copy(alpha=if(gray).6f else 1f),style=Stroke(2.dp.toPx()))}
  }
 }
}
@Composable fun DeckScreen(u: GameUi,vm: GameViewModel){
 val c=u.campaign;val running=u.shift?.finished==false && u.shift?.awaitingBoss!=true
 var profile by remember{mutableStateOf<String?>(null)}
 var ownedProfile by remember{mutableStateOf(true)}
 var actionHero by remember{mutableStateOf<String?>(null)}
 var placeHero by remember{mutableStateOf<String?>(null)}
 var emptySlot by remember{mutableStateOf<Int?>(null)}
 val order=compareBy<Hero>{it.rarity.ordinal}.thenBy{it.name}
 val owned=c.roster.sortedWith(order)
 val unknown=SeedDatabase.heroes.filter{h->c.roster.none{it.id==h.id}}.sortedWith(order)
 val slots=BaseEngine.slots(c)
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false)){
  Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(horizontal=14.dp,vertical=10.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
    TextButton(onClick={vm.screen("menu")},modifier=Modifier.size(48.dp),contentPadding=PaddingValues(0.dp)){Text("‹",color=Paper,fontSize=28.sp)}
    Column(Modifier.weight(1f)){Text("ВАША КОМАНДА",fontFamily=condensedFont(),color=Paper,fontSize=24.sp,fontWeight=FontWeight.Bold);Text("Выбрано ${c.active.size}/5",color=Cyan,fontSize=12.sp)}
    Column(horizontalAlignment=Alignment.End){Text("ЗАРПЛАТЫ",color=PaperDark,fontSize=9.sp);Text("$${c.roster.filter{it.id in c.active}.sumOf{it.salary}}/день",color=Paper,fontSize=13.sp)}
   }
   if(u.marketNote.startsWith("День восстановления"))Text(u.marketNote,color=Cyan,fontSize=12.sp,lineHeight=17.sp)
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
    slots.forEachIndexed{i,id->val h=c.roster.firstOrNull{it.id==id}
     Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)){
      Box(Modifier.widthIn(max=72.dp).fillMaxWidth().aspectRatio(1f).heightIn(min=48.dp).semantics{contentDescription="Слот ${i+1}: ${h?.name?:"пусто"}"}.clickable{
       if(h!=null){ownedProfile=true;profile=h.id}else if(!running)emptySlot=i
      }){TeamCircle(h,false,Modifier.fillMaxSize())}
      Text(h?.name?.replace("-","-\n")?:"Слот ${i+1}",color=if(h==null)PaperDark else Paper,fontSize=11.sp,lineHeight=13.sp,maxLines=2,modifier=Modifier.height(28.dp),textAlign=androidx.compose.ui.text.style.TextAlign.Center)
      if(h!=null)OutlinedButton(onClick={vm.campaign{BaseEngine.assignSlot(it,i,null)}},enabled=!running,shape=RoundedCornerShape(10.dp),border=BorderStroke(1.dp,Red.copy(alpha=.45f)),colors=ButtonDefaults.outlinedButtonColors(containerColor=Red.copy(alpha=.1f),contentColor=Red),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),contentPadding=PaddingValues(0.dp)){Text("Убрать",fontSize=10.sp,fontWeight=FontWeight.Bold)}
     }
    }
   }
   if(running)Text("Состав можно менять после смены.",color=PaperDark,fontSize=12.sp)
   @Composable fun tile(h: Hero,hired: Boolean,modifier: Modifier){
    val canHire=!running && c.cash>=h.hire && c.roster.size<c.capacity && (h.rarity.ordinal<Rarity.LEGENDARY.ordinal || c.reputation>=120 || c.eliteMarketUnlocked)
    Column(modifier,horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){
     Box(Modifier.widthIn(max=72.dp).fillMaxWidth().aspectRatio(1f).heightIn(min=48.dp).semantics{contentDescription="Герой: ${h.name}"}.clickable{if(hired)actionHero=h.id else{ownedProfile=false;profile=h.id}}){
      TeamCircle(h,!hired,Modifier.fillMaxSize())
      if(hired && h.id in c.active)Box(Modifier.align(Alignment.BottomEnd).size(18.dp).background(Green,CircleShape),contentAlignment=Alignment.Center){Text("✓",color=Bg,fontSize=12.sp)}
     }
     Text(h.name.replace("-","-\n"),color=Paper,fontFamily=condensedFont(),fontSize=11.sp,lineHeight=13.sp,maxLines=2,textAlign=androidx.compose.ui.text.style.TextAlign.Center,modifier=Modifier.height(28.dp))
     if(hired)Text(if(HeroStatus.INJURED in h.statuses)"Травма"else if(h.id in c.active)"В отряде"else"Доступен",color=if(HeroStatus.INJURED in h.statuses)Red else if(h.id in c.active)Green else PaperDark,fontSize=10.sp)
     else{
      Text("$${h.hire}",color=Paper,fontSize=14.sp,fontWeight=FontWeight.Bold)
      Button(onClick={vm.campaign{BaseEngine.recruit(it,h.id)}},enabled=canHire,shape=RoundedCornerShape(9.dp),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).semantics{contentDescription="Нанять: ${h.name}"},contentPadding=PaddingValues(4.dp)){Text("Нанять",fontSize=10.sp)}
      if(!canHire)Text(if(running)"После смены"else if(c.roster.size>=c.capacity)"Нет места"else if(h.rarity.ordinal>=Rarity.LEGENDARY.ordinal && c.reputation<120 && !c.eliteMarketUnlocked)"120 REP"else"Не хватает денег",color=PaperDark,fontSize=10.sp,maxLines=1)
     }
    }
   }
   @Composable fun collection(heroes: List<Hero>,hired: Boolean){
    heroes.chunked(5).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
     row.forEach{tile(it,hired,Modifier.weight(1f))};repeat(5-row.size){Spacer(Modifier.weight(1f))}
    }}
   }
   Text("НАНЯТЫЕ · ${owned.size}",fontFamily=condensedFont(),color=Paper,fontSize=18.sp,fontWeight=FontWeight.Bold)
   owned.groupBy{it.rarity}.forEach{(rarity,heroes)->Text(rarity.label(),color=rarityColor(rarity),fontSize=12.sp,fontWeight=FontWeight.Bold);collection(heroes,true)}
   if(!running)owned.filter{HeroStatus.INJURED in it.statuses}.forEach{h->Row(verticalAlignment=Alignment.CenterVertically){Text(h.name,color=Red,fontSize=13.sp,modifier=Modifier.weight(1f));TextButton(onClick={vm.campaign{MedicineEngine.heal(it,h.id)}},enabled=c.medkits>0 || c.cash>=MedicineEngine.price(c),modifier=Modifier.heightIn(min=48.dp)){Text(if(c.medkits>0)"Лечить · аптечка"else"Лечить · $${MedicineEngine.price(c)}",color=Green,fontSize=12.sp)}}}
   Text("НЕ НАНЯТЫ · ${unknown.size}",fontFamily=condensedFont(),color=Paper,fontSize=18.sp,fontWeight=FontWeight.Bold)
   if(unknown.isEmpty())Text("Все герои наняты.",color=Cyan,fontSize=14.sp)
   unknown.groupBy{it.rarity}.forEach{(rarity,heroes)->
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){Text(rarity.label(),color=rarityColor(rarity),fontFamily=condensedFont(),fontSize=17.sp);HorizontalDivider(color=rarityColor(rarity).copy(alpha=.25f),modifier=Modifier.weight(1f))}
    collection(heroes,false)
   }
  }
 }
 actionHero?.let{id->c.roster.firstOrNull{it.id==id}?.let{hero->AlertDialog(onDismissRequest={actionHero=null},containerColor=Panel,title={Text(hero.name,color=Paper)},text={Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(14.dp),modifier=Modifier.fillMaxWidth()){
  TeamCircle(hero,false,Modifier.size(96.dp))
  Text(if(hero.id in c.active)"В команде"else"Готов к назначению",color=Cyan)
  Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
   OutlinedButton(onClick={ownedProfile=true;profile=id;actionHero=null},modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=RoundedCornerShape(12.dp)){Text("Инфо")}
   Button(onClick={placeHero=id;actionHero=null},enabled=!running && HeroStatus.INJURED !in hero.statuses,modifier=Modifier.weight(1f).heightIn(min=48.dp),shape=RoundedCornerShape(12.dp)){Text("Выставить")}
  }
 }},confirmButton={})}}
 placeHero?.let{id->AlertDialog(onDismissRequest={placeHero=null},containerColor=Panel,title={Text("Выберите место в команде",color=Paper)},text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
  slots.forEachIndexed{i,current->val h=c.roster.firstOrNull{it.id==current};OutlinedButton(onClick={vm.campaign{BaseEngine.assignSlot(it,i,id)};placeHero=null},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text("${i+1} · ${h?.name?:"Свободное место"}",color=Paper)}}
 }},confirmButton={})}
 emptySlot?.let{index->AlertDialog(onDismissRequest={emptySlot=null},containerColor=Panel,title={Text("Слот ${index+1}",color=Paper)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
  owned.forEach{h->OutlinedButton(onClick={vm.campaign{BaseEngine.assignSlot(it,index,h.id)};emptySlot=null},enabled=HeroStatus.INJURED !in h.statuses,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text(h.name,color=Paper)}}
 }},confirmButton={})}
 profile?.let{id->HeroCardDialog(if(ownedProfile)c.copy(roster=owned)else c.copy(roster=unknown,active=emptyList()),id,{profile=null},if(ownedProfile && !running)({change->vm.campaign(change)})else null)}
}
