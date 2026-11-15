package com.capeops.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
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
 val current=when(screen){"agency"->"agency";"morning"->"morning";else->"menu"}
 Column(Modifier.fillMaxWidth().background(Color(0xFF061F27)).padding(horizontal=18.dp).padding(top=6.dp,bottom=10.dp)){
  Box(Modifier.fillMaxWidth().height(1.dp).background(Cyan.copy(alpha=.18f)))
  Row(Modifier.fillMaxWidth().padding(top=6.dp).height(48.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
   listOf("agency" to "АГЕНТСТВО","menu" to "ИГРА","morning" to "КОМАНДА").forEach{(id,label)->
    val selected=id==current
    Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp)).background(if(selected)Cyan.copy(alpha=.12f)else Color.Transparent).selectable(selected=selected,role=Role.Tab,onClick={onSelect(id)}),contentAlignment=Alignment.Center){
     Text(label,color=if(selected)Amber else PaperDark,fontSize=12.sp,fontWeight=if(selected)FontWeight.Bold else FontWeight.Medium,maxLines=1)
     if(selected)Box(Modifier.align(Alignment.BottomCenter).padding(bottom=5.dp).width(26.dp).height(3.dp).background(Amber,RoundedCornerShape(2.dp)))
    }
   }
  }
 }
}
@Composable fun QuestsScreen(){
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).padding(28.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
  Text("КВЕСТЫ",color=Paper,style=MaterialTheme.typography.headlineMedium)
  Spacer(Modifier.height(16.dp))
  Text("В разработке",color=Amber,style=MaterialTheme.typography.titleLarge)
  Text("Здесь появятся личные истории героев и поручения агентства.",color=PaperDark,fontSize=14.sp,lineHeight=21.sp,modifier=Modifier.padding(top=12.dp))
 }
}
