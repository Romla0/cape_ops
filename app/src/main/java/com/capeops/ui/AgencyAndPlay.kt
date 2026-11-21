package com.capeops.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun PlayAction(u: GameUi,vm: GameViewModel){
 val c=u.campaign;val running=u.shift?.finished==false && u.shift?.awaitingBoss!=true
 val healthy=c.roster.count{it.id in c.active && HeroStatus.INJURED !in it.statuses}
 val restDay=!running && !u.bossFight && c.roster.isNotEmpty() && c.roster.any{HeroStatus.INJURED in it.statuses} && (c.roster.all{HeroStatus.INJURED in it.statuses} || (BossFlow.enraged(c) && c.roster.count{HeroStatus.INJURED !in it.statuses}<5))
 val ended=c.outcome!=Outcome.PLAYING
 val enabled=ended || u.bossFight || (c.outcome==Outcome.PLAYING && (running || healthy>0 || restDay))
 val interaction=remember{androidx.compose.foundation.interaction.MutableInteractionSource()}
 val pressed by interaction.collectIsPressedAsState()
 Column(Modifier.fillMaxWidth().background(Bg).padding(horizontal=18.dp,vertical=8.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Box(Modifier.fillMaxWidth().height(if(u.screen=="menu")66.dp else 54.dp).background(if(enabled)Color(0xFF035940)else Panel,RoundedCornerShape(13.dp)).padding(bottom=if(pressed)1.dp else 5.dp)){
   Button(onClick={if(ended){vm.newGame(Mode.CONTRACT);vm.screen("morning")}else if(restDay)vm.recoverTeam()else vm.playGame()},enabled=enabled,interactionSource=interaction,shape=RoundedCornerShape(12.dp),colors=ButtonDefaults.buttonColors(containerColor=Color.Transparent,disabledContainerColor=Panel,contentColor=Color(0xFF042D22)),contentPadding=PaddingValues(0.dp),modifier=Modifier.fillMaxSize()){
    Box(Modifier.fillMaxSize().background(if(enabled)Brush.verticalGradient(listOf(Color(0xFF32E6AC),Color(0xFF00AE7D)))else Brush.verticalGradient(listOf(Panel,Panel))).border(1.dp,if(enabled)Color(0xFF7AF1CA).copy(alpha=.5f)else Color.Transparent,RoundedCornerShape(12.dp)),contentAlignment=Alignment.Center){
     Text(if(restDay)"ДЕНЬ ВОССТАНОВЛЕНИЯ" else  if(ended)"НОВАЯ ИГРА" else  if(enabled)"▶  ИГРАТЬ" else "ВЫБЕРИТЕ КОМАНДУ",fontFamily=condensedFont(),fontSize=if(u.screen=="menu")23.sp else 18.sp,fontWeight=FontWeight.Bold)
    }
   }
  }
  if(u.screen=="menu")Text(when{restDay->"Все герои травмированы: пропустить день без трат и восстановить команду";!enabled && c.outcome==Outcome.PLAYING->"Выберите здоровых героев в разделе «Команда»";c.outcome!=Outcome.PLAYING->"Лицензия и штаб сохранятся в новом забеге";running->"Продолжить текущую смену";else->"Начать день ${c.day+if(u.shift?.finished==true)1 else 0}"},color=PaperDark,fontSize=11.sp,modifier=Modifier.padding(top=5.dp))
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
 val levels=AgencyEngine.levels(c)
 var headquarters by remember{mutableStateOf(false)}
 val running=u.shift?.finished==false && u.shift?.awaitingBoss!=true

 Column(Modifier.fillMaxSize().opsBackdrop(frame=false)) {

  // ==========================================
  // ФИКСИРОВАННАЯ ШАПКА (Заголовок и вкладки)
  // ==========================================
  Column(Modifier.fillMaxWidth().padding(start=18.dp, end=18.dp, top=8.dp)) {
   // Кнопка "Назад" (без текста "Агентство")
   Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
    TextButton(
        onClick={vm.screen("menu")},
        modifier=Modifier.size(40.dp),
        contentPadding=PaddingValues(0.dp)
    ){
        Text("‹",fontSize=32.sp,color=Paper)
    }
   }

   Spacer(Modifier.height(4.dp))

   // Сами вкладки
   AgencySectionTabs(headquarters){headquarters=it}

   Spacer(Modifier.height(10.dp))

   // Тонкая линия-разделитель
   Box(Modifier.fillMaxWidth().height(1.dp).background(Cyan.copy(alpha=.18f)))
  }

  // ==========================================
  // ПРОКРУЧИВАЕМЫЙ КОНТЕНТ (Всё остальное)
  // ==========================================
  Column(
   Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start=18.dp, end=18.dp, top=14.dp, bottom=28.dp),
   verticalArrangement=Arrangement.spacedBy(14.dp)
  ) {

   if(headquarters){
    if(running)Text("Аптечки и расширение доступны после смены",color=Amber,fontSize=12.sp)
    val hqLevel=AgencyEngine.hqLevel(c)
    HeadquartersScene(hqLevel,Modifier.fillMaxWidth().height(170.dp))
    Text("ШТАБ-КВАРТИРА · $hqLevel/5",color=Paper,fontFamily=condensedFont(),fontSize=22.sp)
    Text(AgencyEngine.hqFeature(hqLevel),color=Cyan,fontSize=14.sp,lineHeight=20.sp)
    AgencyEngine.hqPrice(c)?.let{cost->
     Text("Следующий уровень: "+AgencyEngine.hqFeature(hqLevel+1),color=PaperDark,fontSize=13.sp,lineHeight=19.sp)
     Button(onClick={vm.campaign{AgencyEngine.upgradeHQ(it)}},enabled=!running && c.cash>=cost,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(12.dp)){Text("Уровень ${hqLevel+1} · $$cost")}
    }

    Surface(color=Panel,shape=RoundedCornerShape(14.dp)){
     Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
      Text("АПТЕЧКИ · ${c.medkits}/3",color=Green,fontSize=18.sp,fontWeight=FontWeight.Bold)

      Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(12.dp), verticalAlignment=Alignment.CenterVertically){
       AgencyArtPanel("medkits","Аптечки", Modifier.size(90.dp))
       Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(8.dp)){
        Text("Одна аптечка снимает травму одного героя. Применение — в разделе «Команда» или досье.",color=PaperDark,fontSize=13.sp,lineHeight=19.sp)
        Button(onClick={vm.campaign{MedicineEngine.buy(it)}},enabled=!running && c.medkits<3 && c.cash>=MedicineEngine.price(c),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(10.dp)){Text("Купить аптечку · $${MedicineEngine.price(c)}")}
       }
      }
     }
    }

    Surface(color=Panel,shape=RoundedCornerShape(16.dp)){
     Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
      Text("Место для новых героев",color=Paper,fontSize=20.sp,fontWeight=FontWeight.Bold)

      Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(12.dp), verticalAlignment=Alignment.CenterVertically){
       AgencyArtPanel("expansion","Расширение штаба", Modifier.size(90.dp))
       Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(10.dp)){
        Text("Нанято ${c.roster.size} из ${c.capacity}. На смену по-прежнему выходят до пяти героев; запасной состав позволяет заменять уставших и травмированных.",color=PaperDark,fontSize=14.sp,lineHeight=20.sp)
        if(c.capacity<15){val price=if(c.capacity==6)1000 else 2000;val next=if(c.capacity==6)9 else if(c.capacity==9)12 else 15
         Button(onClick={vm.campaign{BaseEngine.expand(it)}},enabled=!running && c.cash>=price && c.capacity<AgencyEngine.capacityLimit(c),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),shape=RoundedCornerShape(12.dp)){
          Text("${c.capacity} → $next мест · $$price",fontSize=14.sp)
         }
         if(c.capacity>=AgencyEngine.capacityLimit(c))Text("Дальнейшее расширение откроется с новым уровнем штаба",color=Amber,fontSize=12.sp)
         if(c.cash<price)Text("Нужно ещё $${price-c.cash}",color=PaperDark,fontSize=12.sp)
        }else Text("Все 15 мест открыты",color=Green,fontSize=14.sp)
       }
      }
     }
    }
   }else{
    Surface(color=Cyan.copy(alpha=.08f),shape=RoundedCornerShape(12.dp)){
     Column(Modifier.fillMaxWidth().padding(13.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
      Text(if(running)"Покупки доступны после возвращения отрядов" else "Бонусы включаются автоматически при старте смены",color=Cyan,fontSize=13.sp,fontWeight=FontWeight.Bold)
      Text("Все улучшения оплачиваются деньгами. Чем сильнее команда, тем сложнее задания нового района.",color=PaperDark,fontSize=12.sp,lineHeight=17.sp)
     }
    }
    AgencyEngine.departments.forEach{department->
     val level=AgencyEngine.level(levels,department.id)
     val price=AgencyEngine.price(level)
     val required=AgencyEngine.requiredHQ(department.id,level+1)
     val hqReady=AgencyEngine.hqLevel(c)>=required
     Surface(color=Panel,shape=RoundedCornerShape(16.dp)){
      Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
       Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
        AgencyArtPanel(department.id,department.name,Modifier.size(92.dp))
        Column(Modifier.weight(1f)){
         Text(department.name,color=Paper,fontSize=18.sp,lineHeight=22.sp,fontWeight=FontWeight.Bold)
         Text(department.purpose,color=PaperDark,fontSize=12.sp,lineHeight=17.sp)
        }
        Text("$level/3",color=if(level>0)Cyan else PaperDark,fontSize=14.sp,fontWeight=FontWeight.Bold)
       }
       Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){repeat(3){i->Box(Modifier.weight(1f).height(4.dp).background(if(i<level)Cyan else Bg,RoundedCornerShape(3.dp)))}}
       if(level>0)Text("Сейчас: "+AgencyEngine.effect(department.id,level),color=Cyan,fontSize=13.sp,lineHeight=19.sp)
       if(price!=null){
        Text("Уровень ${level+1}: "+AgencyEngine.effect(department.id,level+1),color=Paper,fontSize=14.sp,lineHeight=20.sp)
        Button(onClick={vm.campaign{AgencyEngine.buy(it,department.id)}},enabled=!running && c.cash>=price && hqReady,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).semantics{contentDescription="Улучшить: ${department.name}"},shape=RoundedCornerShape(12.dp),colors=ButtonDefaults.buttonColors(containerColor=Cyan,disabledContainerColor=Bg,contentColor=Bg)){
         Text("Улучшить до ${level+1} · $$price",fontSize=14.sp,fontWeight=FontWeight.Bold)
        }
        if(!hqReady)Text("Нужна штаб-квартира уровня $required",color=Amber,fontSize=12.sp)
        if(c.cash<price)Text("Не хватает ${price-c.cash} долларов",color=PaperDark,fontSize=12.sp)
       }else Text("✓ Максимальный уровень",color=Green,fontSize=14.sp,fontWeight=FontWeight.Bold)
      }
     }
    }
   }
  }
 }
}

@Composable private fun AgencyArtPanel(id: String,label: String,modifier: Modifier=Modifier.fillMaxWidth().height(120.dp)){
 val art=when(id){"training"->R.drawable.agency_training;"tech"->R.drawable.agency_tech;"media"->R.drawable.agency_media;"helicopters"->R.drawable.agency_helicopters;"negotiator"->R.drawable.agency_negotiator;"recovery"->R.drawable.agency_recovery;"medkits"->R.drawable.agency_medkits;else->R.drawable.agency_expansion}
 Image(gameArtPainter(art),"Иллюстрация: $label",modifier.background(Bg,RoundedCornerShape(12.dp)).clip(RoundedCornerShape(12.dp)).border(1.dp,Cyan.copy(alpha=.25f),RoundedCornerShape(12.dp)),contentScale=ContentScale.Crop)
}

@Composable private fun AgencySectionTabs(headquarters: Boolean,onSelect:(Boolean)->Unit){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
  listOf(false to "Развитие",true to "Штаб и аптечки").forEach{(hq,label)->
   val selected=headquarters==hq;val shape=RoundedCornerShape(13.dp)
   Column(Modifier.weight(1f).heightIn(min=76.dp).clip(shape)
    .background(Brush.verticalGradient(if(selected)listOf(Color(0xFF1C535B),Color(0xFF0B363E))else listOf(Color(0xFF0C3039),Color(0xFF09262E))))
    .border(1.dp,if(selected)Cyan.copy(alpha=.75f)else Cyan.copy(alpha=.16f),shape)
    .semantics{role=androidx.compose.ui.semantics.Role.Tab;this.selected=selected}
    .clickable{onSelect(hq)}.padding(horizontal=6.dp,vertical=11.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(7.dp)){
    Canvas(Modifier.size(23.dp)){
     val w=size.width;val h=size.height;val color=if(selected)Cyan else PaperDark;val stroke=Stroke(1.6.dp.toPx())
     if(!hq){
      listOf(.4f,.65f,.9f).forEachIndexed{i,bar->drawRoundRect(color,Offset(w*(.1f+i*.3f),h*(1-bar)),Size(w*.2f,h*bar),CornerRadius(1.dp.toPx()))}
     }else{
      val roof=Path().apply{moveTo(w*.08f,h*.4f);lineTo(w*.5f,h*.08f);lineTo(w*.92f,h*.4f)};drawPath(roof,color,style=stroke)
      drawRoundRect(color,Offset(w*.18f,h*.4f),Size(w*.64f,h*.5f),CornerRadius(1.dp.toPx()),style=stroke)
      drawLine(color,Offset(w*.35f,h*.64f),Offset(w*.65f,h*.64f),1.6.dp.toPx());drawLine(color,Offset(w*.5f,h*.49f),Offset(w*.5f,h*.79f),1.6.dp.toPx())
     }
    }
    Text(label,color=if(selected)Paper else PaperDark,fontSize=13.sp,fontWeight=FontWeight.Bold,maxLines=1)
    Box(Modifier.width(22.dp).height(2.dp).background(if(selected)Cyan else Color.Transparent,RoundedCornerShape(2.dp)))
   }
  }
 }
}
