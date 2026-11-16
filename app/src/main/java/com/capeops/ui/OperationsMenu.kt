package com.capeops.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

@Composable fun OperationsMenu(expanded: Boolean,archiveCount: Int,onDismiss:()->Unit,onOpen:(String)->Unit,endless: Boolean=false){
 DropdownMenu(expanded=expanded,onDismissRequest=onDismiss,modifier=Modifier.width(304.dp),shape=RoundedCornerShape(18.dp),containerColor=Color(0xFF09262F),tonalElevation=0.dp,shadowElevation=14.dp){
  Column(Modifier.padding(horizontal=12.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
   Row(Modifier.fillMaxWidth().padding(horizontal=4.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
    Box(Modifier.size(5.dp).background(Cyan,CircleShape))
    Text("ОПЕРАЦИИ",color=PaperDark,fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold)
   }
   if(!com.capeops.BuildConfig.IS_DEMO)OperationMenuButton("Бесконечная смена",if(endless)"Новый забег без ограничения" else "Откроется при 250 REP","endless",if(endless)Cyan else PaperDark){onDismiss();onOpen(if(endless)"endless" else "endless_locked")}
   if(!com.capeops.BuildConfig.IS_DEMO)OperationMenuButton("Квесты","Скоро новые истории","quest",Cyan){onDismiss();onOpen("quests")}
   OperationMenuButton("Настройки","Язык и версия приложения","settings",Cyan){onDismiss();onOpen("settings")}
   OperationMenuButton("Архив кампании","Завершённых смен: $archiveCount","archive",Amber){onDismiss();onOpen("archive")}
   if(com.capeops.BuildConfig.ENABLE_CHEATS)OperationMenuButton("Читы","Деньги, REP и открытие контента","cheat",Green){onDismiss();onOpen("cheats")}
   OperationMenuButton("Сбросить прогресс","Начать новый контракт","reset",Red){onDismiss();onOpen("reset")}
  }
 }
}

@Composable private fun OperationMenuButton(title: String,subtitle: String,kind: String,accent: Color,onClick:()->Unit){
 val interaction=remember{MutableInteractionSource()}
 val pressed by interaction.collectIsPressedAsState()
 val shape=RoundedCornerShape(12.dp)
 Row(Modifier.fillMaxWidth().heightIn(min=76.dp).clip(shape)
  .background(Brush.horizontalGradient(listOf(accent.copy(alpha=if(pressed).25f else .12f),Color(0xFF10323C))))
  .border(1.dp,accent.copy(alpha=if(pressed).75f else .28f),shape)
  .clickable(interactionSource=interaction,indication=LocalIndication.current,onClick=onClick)
  .padding(horizontal=12.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
  Box(Modifier.size(42.dp).background(accent.copy(alpha=.12f),CircleShape).border(1.dp,accent.copy(alpha=.35f),CircleShape),contentAlignment=Alignment.Center){
   Canvas(Modifier.size(24.dp)){
    val w=size.width;val h=size.height;val stroke=Stroke(1.7.dp.toPx())
    when(kind){
     "league"->{
      val shield=Path().apply{moveTo(w*.5f,h*.08f);lineTo(w*.85f,h*.22f);lineTo(w*.8f,h*.64f);quadraticTo(w*.7f,h*.82f,w*.5f,h*.94f);quadraticTo(w*.3f,h*.82f,w*.2f,h*.64f);lineTo(w*.15f,h*.22f);close()}
      drawPath(shield,accent,style=stroke);drawCircle(accent,w*.14f,Offset(w*.5f,h*.43f),style=stroke);drawLine(accent,Offset(w*.5f,h*.58f),Offset(w*.5f,h*.7f),1.7.dp.toPx())
     }
     "quest"->{
      drawRoundRect(accent,Offset(w*.22f,h*.16f),Size(w*.6f,h*.72f),CornerRadius(2.dp.toPx()),style=stroke)
      drawRoundRect(accent,Offset(w*.37f,h*.06f),Size(w*.3f,h*.18f),CornerRadius(1.dp.toPx()))
      listOf(.42f,.58f,.74f).forEach{y->drawLine(accent,Offset(w*.37f,h*y),Offset(w*.68f,h*y),1.5.dp.toPx())}
     }
     "cheat"->{drawLine(accent,Offset(w*.5f,h*.16f),Offset(w*.5f,h*.84f),3.dp.toPx());drawLine(accent,Offset(w*.16f,h*.5f),Offset(w*.84f,h*.5f),3.dp.toPx())}
     "endless"->{
      drawArc(accent,0f,330f,false,Offset(w*.04f,h*.3f),Size(w*.48f,h*.4f),style=stroke);drawArc(accent,180f,330f,false,Offset(w*.48f,h*.3f),Size(w*.48f,h*.4f),style=stroke)
     }
     "reset"->{
      drawArc(accent,40f,285f,false,Offset(w*.14f,h*.14f),Size(w*.72f,h*.72f),style=stroke)
      val arrow=Path().apply{moveTo(w*.16f,h*.06f);lineTo(w*.16f,h*.39f);lineTo(w*.44f,h*.2f);close()};drawPath(arrow,accent)
     }
     else->{
      drawRoundRect(accent,Offset(w*.16f,h*.31f),Size(w*.68f,h*.55f),CornerRadius(2.dp.toPx()),style=stroke)
      drawRoundRect(accent,Offset(w*.1f,h*.14f),Size(w*.8f,h*.18f),CornerRadius(2.dp.toPx()),style=stroke)
      drawLine(accent,Offset(w*.4f,h*.48f),Offset(w*.6f,h*.48f),2.dp.toPx())
     }
    }
   }
  }
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
   Text(title,color=Paper,fontFamily=condensedFont(),fontWeight=FontWeight.Bold,fontSize=18.sp,lineHeight=20.sp)
   Text(subtitle,color=PaperDark,fontSize=11.sp,lineHeight=15.sp)
  }
  Text("›",color=accent,fontSize=26.sp)
 }
}

@Composable fun OperationsMenuToggle(expanded: Boolean,onClick:()->Unit){
 IconButton(onClick=onClick,modifier=Modifier.size(48.dp).background(Brush.verticalGradient(listOf(Color(0xFF17444C),Color(0xFF0B3039))),RoundedCornerShape(14.dp)).border(1.dp,Cyan.copy(alpha=if(expanded).7f else .25f),RoundedCornerShape(14.dp)).semantics{contentDescription="Меню операций"}){
  Canvas(Modifier.size(22.dp)){
   if(expanded){
    drawLine(Paper,Offset(size.width*.2f,size.height*.2f),Offset(size.width*.8f,size.height*.8f),2.dp.toPx(),StrokeCap.Round)
    drawLine(Paper,Offset(size.width*.8f,size.height*.2f),Offset(size.width*.2f,size.height*.8f),2.dp.toPx(),StrokeCap.Round)
   }else listOf(.25f,.5f,.75f).forEachIndexed{i,y->drawLine(if(i==1)Cyan else Paper,Offset(size.width*.12f,size.height*y),Offset(size.width*(if(i==1).68f else .88f),size.height*y),2.dp.toPx(),StrokeCap.Round)}
  }
 }
}
