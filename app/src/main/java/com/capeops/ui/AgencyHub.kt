package com.capeops.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.data.SeedDatabase
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun AgencyNavigation(screen: String,onSelect:(String)->Unit){
 Row(Modifier.fillMaxWidth().background(Panel).padding(horizontal=8.dp,vertical=4.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)){
  listOf("menu" to "ИГРАТЬ","morning" to "КОЛОДА","quests" to "КВЕСТЫ").forEach{(id,label)->
   TextButton(onClick={onSelect(id)},modifier=Modifier.weight(1f).background(if(id==screen)Amber else Bg,androidx.compose.foundation.shape.RoundedCornerShape(7.dp)).border(1.dp,Frame,androidx.compose.foundation.shape.RoundedCornerShape(7.dp))){
    Text(label,color=if(id==screen)Ink else Paper,fontSize=12.sp)
   }
  }
 }
}
@Composable fun QuestsScreen(){
 Column(Modifier.fillMaxSize().opsBackdrop().padding(28.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
  Text("КВЕСТЫ",color=Paper,style=MaterialTheme.typography.headlineMedium)
  Spacer(Modifier.height(16.dp))
  Text("В разработке",color=Amber,style=MaterialTheme.typography.titleLarge)
  Text("Здесь появятся личные истории героев и поручения агентства.",color=PaperDark,fontSize=14.sp,lineHeight=21.sp,modifier=Modifier.padding(top=12.dp))
 }
}
