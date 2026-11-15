package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.getValue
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
fun Modifier.opsBackdrop(frame: Boolean=true)=background(Bg).drawBehind{
    for(y in 0..size.height.toInt() step 6)drawLine(Cyan.copy(alpha=.025f),Offset(0f,y.toFloat()),Offset(size.width,y.toFloat()),1f)
    if(frame)drawRect(Frame.copy(alpha=.5f),Offset(6.dp.toPx(),6.dp.toPx()),Size(size.width-12.dp.toPx(),size.height-12.dp.toPx()),style=Stroke(.7.dp.toPx()))
}
@Composable fun PaperPanel(title: String,modifier: Modifier=Modifier,accent: Color=PaperDark,content: @Composable ColumnScope.()->Unit){
 Column(modifier.background(Paper).border(1.dp,Frame).padding(3.dp)){
    Row(Modifier.fillMaxWidth().background(accent).padding(horizontal=8.dp,vertical=5.dp)){
      Text(title,color=Ink,fontFamily=FontFamily.Monospace,fontWeight=FontWeight.Bold,fontSize=12.sp,lineHeight=14.sp)
    }
    Column(Modifier.fillMaxWidth().padding(9.dp),verticalArrangement=Arrangement.spacedBy(5.dp),content=content)
 }
}
@Composable fun HeroFileCard(hero: Hero,modifier: Modifier=Modifier,selected: Boolean=false,relevant: Boolean=false,onClick:(()->Unit)?=null){
 val accent=rarityColor(hero.rarity)
 val selection by androidx.compose.animation.core.animateFloatAsState(if(selected)1.05f else 1f,label="agent selected")
 Column(modifier.semantics{contentDescription=hero.name+" • "+hero.rarity.label()}.graphicsLayer{scaleX=selection;scaleY=selection}.border(2.dp,accent,androidx.compose.foundation.shape.RoundedCornerShape(4.dp)).padding(2.dp).background(Panel).then(if(onClick!=null)Modifier.clickable(onClick=onClick)else Modifier)){
    Box(Modifier.fillMaxWidth().weight(1f).clipToBounds()){
       HeroPortraitPlate(hero,Modifier.fillMaxSize())
       if(HeroStatus.INJURED in hero.statuses)Box(Modifier.fillMaxSize().background(Bg.copy(alpha=.45f)))
       if(hero.deployment in setOf(DeploymentState.EN_ROUTE,DeploymentState.EXECUTING,DeploymentState.RETURNING,DeploymentState.RESTING)){
          Box(Modifier.fillMaxSize().background(Bg.copy(alpha=.35f)))
          Text(clock(hero.timer),Modifier.align(Alignment.Center).background(Panel.copy(alpha=.9f)).padding(3.dp),color=Paper,style=Numbers.copy(fontSize=12.sp))
       }
       val status=hero.cardStatus()
       if(status!=null)Text(status,Modifier.align(Alignment.TopStart).background(if(HeroStatus.INJURED in hero.statuses)Red else Panel.copy(alpha=.9f)).padding(horizontal=4.dp,vertical=2.dp),color=Paper,fontSize=12.sp,lineHeight=14.sp,maxLines=1)
       Text(if(selected)"✓" else hero.rank,Modifier.align(Alignment.TopEnd).background(if(selected)Paper else Panel.copy(alpha=.85f)).padding(horizontal=4.dp,vertical=2.dp),color=if(selected)Ink else accent,fontSize=12.sp,lineHeight=14.sp)
       Text(if(hero.signatureUsed)"КД" else (hero.powerTag?.glyph()?:"ϟ"),Modifier.align(Alignment.BottomStart).background(Panel.copy(alpha=.85f)).padding(3.dp),color=accent,fontSize=12.sp,lineHeight=14.sp)
       if(hero.statPoints>0 || hero.perkPoints>0)Text("＋",Modifier.align(Alignment.BottomEnd).background(Amber).padding(3.dp),color=Ink,fontSize=14.sp)
       else if(relevant)Text("◆",Modifier.align(Alignment.BottomEnd).background(Green).padding(3.dp),color=Ink,fontSize=12.sp)
    }
    Box(Modifier.fillMaxWidth().height(2.dp).background(accent))
    CardName(hero.name,accent)
 }
}
fun Hero.cardStatus(): String?=when{
 HeroStatus.INJURED in statuses->"ТРАВМА"
 deployment==DeploymentState.RESTING->"ВОССТАНОВЛЕНИЕ"
 deployment==DeploymentState.RETURNING->"ВОЗВРАЩАЕТСЯ"
 deployment==DeploymentState.EN_ROUTE->"В ПУТИ"
 deployment==DeploymentState.EXECUTING->"НА ЗАДАНИИ"
 HeroStatus.STRESSED in statuses->"СТРЕСС"
 HeroStatus.FATIGUED in statuses->"УСТАЛОСТЬ"
 else->null
}
@Composable fun HeroPortraitPlate(hero: Hero,modifier: Modifier=Modifier){
 val resource=heroPortraitResource(hero.id)
 if(resource!=null){
    Image(painter=painterResource(resource),contentDescription=hero.name,contentScale=ContentScale.Crop,alignment=Alignment.Center,modifier=modifier.clipToBounds())
    return
 }
 Canvas(modifier){
    val accent=rarityColor(hero.rarity)
    val element=when(hero.powerTag){PowerTag.SOLAR_FIRE->Color(0xFF9B4939);PowerTag.PSIONIC->Color(0xFF5A467E);PowerTag.CRYO->Color(0xFF3A738E);PowerTag.SHADOW_VOID->Color(0xFF34334F);PowerTag.GRAVITY,PowerTag.SEISMIC->Color(0xFF696355);PowerTag.PHOTON_SHIELD->Color(0xFF86733D);else->Color(0xFF2E6070)}
    drawRect(Brush.linearGradient(listOf(lerp(element,Color.White,.15f),element,Color(0xFF142D39))))
    val c=Offset(size.width*.5f,size.height*.5f)
    drawCircle(Brush.radialGradient(listOf(accent.copy(alpha=.25f),Color.Transparent),c,size.maxDimension*.6f),size.maxDimension*.6f,c)
    drawCircle(accent.copy(alpha=.25f),size.minDimension*.42f,c,style=Stroke(1.dp.toPx()))
    for(i in 0..4){val x=size.width*(i*.24f-.2f);drawLine(accent.copy(alpha=.10f),Offset(x,0f),Offset(x+size.height*.55f,size.height),1.dp.toPx())}
    val side=minOf(size.width*1.04f,size.height*1.18f)
    withTransform({translate((size.width-side)/2,size.height-side*.94f);scale(side/100,side/100,pivot=Offset.Zero)}){
       drawHeroPortrait(hero.id)
       drawPortraitDetail(hero.id)
    }
    drawRect(Brush.verticalGradient(listOf(Color.Transparent,Color(0xFF061B25).copy(alpha=.32f))),size=size)
    drawLine(accent.copy(alpha=.7f),Offset(8.dp.toPx(),8.dp.toPx()),Offset(25.dp.toPx(),8.dp.toPx()),1.dp.toPx())
 }
}
private fun DrawScope.drawPortraitDetail(id: String){
 val highlight=Color(0xFFE7F7ED).copy(alpha=.35f)
 when(id){
  "hero_volt_runner"->{drawArc(highlight,185f,110f,false,Offset(26f,18f),Size(48f,55f),style=Stroke(1.2f));drawLine(Color(0xFF0D3D60),Offset(50f,36f),Offset(50f,53f),1f);drawLine(highlight,Offset(35f,59f),Offset(41f,62f),1f);drawLine(highlight,Offset(61f,62f),Offset(66f,58f),1f);drawLine(Color(0xFF0C324F),Offset(21f,86f),Offset(43f,91f),1.5f)}
  "hero_granite"->{for(i in 0..3){val x=28f+i*12;drawLine(Color(0xFFB2AC96).copy(alpha=.35f),Offset(x,29f+(i%2)*7),Offset(x+5,39f+(i%2)*7),1f)};drawLine(Color(0xFF33372F),Offset(37f,67f),Offset(61f,70f),2f)}
  "hero_whisper","hero_oracle_x"->{drawLine(Color(0xFF7278A9),Offset(24f,33f),Offset(20f,62f),1f);drawLine(Color(0xFF7278A9),Offset(75f,33f),Offset(80f,62f),1f);drawLine(Purple,Offset(34f,60f),Offset(64f,60f),.6f)}
  "hero_blaze_fist"->{drawLine(Color(0xFF5A2825),Offset(30f,39f),Offset(43f,41f),2f);drawLine(Color(0xFF5A2825),Offset(57f,41f),Offset(70f,39f),2f);drawLine(Color(0xFFA66D50),Offset(51f,48f),Offset(48f,57f),1f);drawLine(highlight,Offset(40f,68f),Offset(58f,68f),.8f)}
  "hero_cyber_owl"->{for(x in listOf(35f,65f)){drawArc(highlight,195f,110f,false,Offset(x-13,30f),Size(26f,26f),style=Stroke(1f));drawCircle(Color(0xFF102C38),2.6f,Offset(x,43f))};for(i in 0..2)drawLine(Cyan.copy(alpha=.5f),Offset(33f+i*12,79f),Offset(37f+i*12,87f),1f)}
  "hero_paladin_lux","hero_aegis_prime"->{drawLine(highlight,Offset(23f,78f),Offset(36f,74f),1.3f);drawLine(highlight,Offset(64f,74f),Offset(80f,80f),1.3f);drawLine(Amber.copy(alpha=.6f),Offset(40f,86f),Offset(60f,86f),1f)}
  "hero_cryo_valkyrie"->{drawLine(Color(0xFF59758C),Offset(36f,45f),Offset(44f,44f),1.4f);drawLine(Color(0xFF59758C),Offset(57f,44f),Offset(64f,45f),1.4f);drawLine(highlight,Offset(25f,31f),Offset(22f,67f),1f)}
  "hero_wraith_zero"->{drawLine(Purple.copy(alpha=.7f),Offset(29f,40f),Offset(25f,64f),1f);drawLine(highlight,Offset(64f,32f),Offset(75f,62f),.7f)}
  "hero_titan_rex"->{drawLine(highlight,Offset(29f,34f),Offset(25f,56f),1.2f);drawLine(Color(0xFF102332),Offset(35f,65f),Offset(64f,65f),2f)}
  "hero_siren_nova"->{drawLine(Color(0xFF402839),Offset(35f,43f),Offset(44f,44f),1.5f);drawLine(Color(0xFF402839),Offset(57f,44f),Offset(66f,43f),1.5f);drawLine(highlight,Offset(44f,63f),Offset(58f,63f),1f)}
  "hero_chronos_rex"->{for(i in 0..11){val a=i*6.283f/12;val p=Offset(50f+kotlin.math.cos(a)*30,43f+kotlin.math.sin(a)*30);drawCircle(Amber.copy(alpha=.6f),.8f,p)}}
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
 bodySmall=androidx.compose.ui.text.TextStyle(fontSize=12.sp,lineHeight=14.sp),
 labelLarge=androidx.compose.ui.text.TextStyle(fontSize=11.sp,lineHeight=14.sp,fontWeight=FontWeight.Bold),
 labelMedium=androidx.compose.ui.text.TextStyle(fontSize=12.sp,lineHeight=14.sp),
 labelSmall=androidx.compose.ui.text.TextStyle(fontSize=9.sp,lineHeight=12.sp))

@Composable fun Modifier.dossierEntrance(): Modifier {
 var appeared by remember{mutableStateOf(false)}
 val progress by androidx.compose.animation.core.animateFloatAsState(if(appeared)1f else 0f,androidx.compose.animation.core.tween(260),label="dossier entrance")
 LaunchedEffect(Unit){appeared=true}
 return graphicsLayer{alpha=progress;translationY=(1-progress)*48.dp.toPx()}
}

@Composable private fun CardName(name: String,accent: Color){
 val measurer=rememberTextMeasurer()
 val lines=remember(name){if('-' in name)name.split('-',limit=2).let{listOf(it[0]+"-",it[1])}else name.split(' ',limit=2)}
 val layouts=remember(lines,measurer){lines.map{measurer.measure(AnnotatedString(it),androidx.compose.ui.text.TextStyle(fontSize=12.sp,fontWeight=FontWeight.Bold,color=Ink),maxLines=1,softWrap=false)}}
 Canvas(Modifier.fillMaxWidth().height(38.dp).background(Brush.verticalGradient(listOf(Paper,lerp(Paper,accent,.13f))))){
    val pad=4.dp.toPx();val lineHeight=15.dp.toPx();val top=(size.height-layouts.size*lineHeight)/2
    layouts.forEachIndexed{i,layout->val sx=((size.width-8.dp.toPx())/layout.size.width.coerceAtLeast(1)).coerceAtMost(1f)
       withTransform({translate(pad,top+i*lineHeight);scale(sx,1f,pivot=Offset.Zero)}){drawText(layout)}
    }
 }
}
