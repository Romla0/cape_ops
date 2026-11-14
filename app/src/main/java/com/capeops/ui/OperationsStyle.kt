package com.capeops.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import com.capeops.engine.model.*

val Paper=Color(0xFFE7D9BD)
val PaperDark=Color(0xFFC8B690)
val Ink=Color(0xFF263633)
val Frame=Color(0xFF9B9274)
val MutedInk=Color(0xFF6C7263)
fun Modifier.opsBackdrop()=background(Bg).drawBehind{
    for(y in 0..size.height.toInt() step 6)drawLine(Cyan.copy(alpha=.025f),Offset(0f,y.toFloat()),Offset(size.width,y.toFloat()),1f)
    drawRect(Frame.copy(alpha=.5f),Offset(6.dp.toPx(),6.dp.toPx()),Size(size.width-12.dp.toPx(),size.height-12.dp.toPx()),style=Stroke(.7.dp.toPx()))
}
@Composable fun PaperPanel(title: String,modifier: Modifier=Modifier,accent: Color=PaperDark,content: @Composable ColumnScope.()->Unit){
 Column(modifier.background(Paper).border(1.dp,Frame).padding(3.dp)){
    Row(Modifier.fillMaxWidth().background(accent).padding(horizontal=8.dp,vertical=5.dp)){
      Text(title,color=Ink,fontFamily=FontFamily.Monospace,fontWeight=FontWeight.Bold,fontSize=10.sp,lineHeight=13.sp)
    }
    Column(Modifier.fillMaxWidth().padding(9.dp),verticalArrangement=Arrangement.spacedBy(5.dp),content=content)
 }
}
@Composable fun HeroFileCard(hero: Hero,modifier: Modifier=Modifier,selected: Boolean=false,onClick:(()->Unit)?=null){
 Column(modifier.border(if(selected)2.dp else 1.dp,if(selected)Amber else Frame).background(Paper).then(if(onClick!=null)Modifier.clickable(onClick=onClick)else Modifier)){
    Box(Modifier.fillMaxWidth().weight(1f).background(if(selected)Color(0xFF49716A)else Color(0xFF394D49))){
       Canvas(Modifier.fillMaxSize()){
          drawRect(Brush.verticalGradient(listOf(Color(0xFF6F8274),Color(0xFF203F41))))
          val side=size.minDimension
          withTransform({translate((size.width-side)/2,size.height-side);scale(side/100,side/100,pivot=Offset.Zero)}){drawHeroPortrait(hero.id)}
          for(y in 0..size.height.toInt() step 3)drawLine(Color.Black.copy(alpha=.055f),Offset(0f,y.toFloat()),Offset(size.width,y.toFloat()),1f)
       }
       if(hero.deployment !in setOf(DeploymentState.READY,DeploymentState.BENCHED)){
          Box(Modifier.fillMaxSize().background(Bg.copy(alpha=.6f)))
          Text(clock(hero.timer),Modifier.align(Alignment.Center),color=Paper,style=Numbers.copy(fontSize=10.sp))
       }
       Text(if(hero.signatureUsed)"КД" else (hero.powerTag?.glyph()?:"ϟ"),Modifier.align(Alignment.BottomStart).background(Panel.copy(alpha=.8f)).padding(3.dp),color=rarityColor(hero.rarity),fontSize=9.sp)
       if(hero.statuses.isNotEmpty())Text(hero.statuses.joinToString("/"){when(it){HeroStatus.FATIGUED->"УСТАЛ";HeroStatus.STRESSED->"СТРЕСС";HeroStatus.INJURED->"ТРАВМА"}},Modifier.align(Alignment.TopStart).background(Panel).padding(2.dp),color=Amber,fontSize=7.sp)
       Text(if(selected)"✓" else hero.rank,Modifier.align(Alignment.TopEnd).background(if(selected)Amber else Panel).padding(horizontal=4.dp,vertical=2.dp),color=if(selected)Ink else Paper,fontSize=9.sp)
       if(hero.deployment !in setOf(DeploymentState.READY,DeploymentState.BENCHED))Text("ЗАНЯТ",Modifier.align(Alignment.TopStart).background(Cyan.copy(alpha=.85f)).padding(2.dp),color=Ink,fontSize=7.sp)
       if(HeroStatus.INJURED in hero.statuses)Text("✚",Modifier.align(Alignment.BottomEnd).background(Red).padding(2.dp),color=Paper,fontSize=10.sp)
    }
    Text(hero.name,Modifier.fillMaxWidth().padding(horizontal=2.dp,vertical=4.dp),color=Ink,fontSize=9.sp,lineHeight=11.sp,maxLines=2,fontWeight=FontWeight.Bold)
 }
}

@Composable fun ImmersiveDialogChrome(){
 val view=androidx.compose.ui.platform.LocalView.current
 androidx.compose.runtime.SideEffect{
    val window=(view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
    if(window!=null)androidx.core.view.WindowInsetsControllerCompat(window,view).apply{
       hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
       systemBarsBehavior=androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
 }
}

fun operationsTypography()=Typography(
 bodyLarge=androidx.compose.ui.text.TextStyle(fontSize=12.sp,lineHeight=16.sp),
 bodyMedium=androidx.compose.ui.text.TextStyle(fontSize=11.sp,lineHeight=15.sp),
 bodySmall=androidx.compose.ui.text.TextStyle(fontSize=10.sp,lineHeight=13.sp),
 labelLarge=androidx.compose.ui.text.TextStyle(fontSize=11.sp,lineHeight=14.sp,fontWeight=FontWeight.Bold),
 labelMedium=androidx.compose.ui.text.TextStyle(fontSize=10.sp,lineHeight=13.sp),
 labelSmall=androidx.compose.ui.text.TextStyle(fontSize=9.sp,lineHeight=12.sp))
