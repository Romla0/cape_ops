package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.engine.*
import com.capeops.engine.model.*
import com.capeops.data.VoidLeague
@Composable fun condensedFont()=remember{FontFamily(android.graphics.Typeface.create("sans-serif-condensed",android.graphics.Typeface.BOLD))}
@Composable fun ResourceHeader(u: GameUi){
 var currency by remember{mutableStateOf<Int?>(null)}
 val c=u.campaign;val live=u.shift?.takeIf{!it.finished}
 val cash=live?.cash?:c.cash;val rep=live?.reputation?:c.reputation
 Row(Modifier.fillMaxWidth().background(Bg).padding(horizontal=12.dp,vertical=10.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
  listOf(Triple("ДЕНЬГИ",(if(cash<0)"−" else "")+"$"+kotlin.math.abs(cash.toLong()),if(cash<0)Red else Paper),Triple("РЕПУТАЦИЯ","$rep REP",Cyan)).forEachIndexed{index,(label,value,color)->
   Column(Modifier.weight(1f).heightIn(min=48.dp).clip(RoundedCornerShape(10.dp)).clickable{currency=index},horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){
    Text(label,color=PaperDark,fontSize=9.sp,letterSpacing=.5.sp,maxLines=1)
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
     ResourceGlyph(index,color)
     Text(value,color=color,fontFamily=FontFamily.SansSerif,fontSize=15.sp,fontWeight=FontWeight.Bold,maxLines=1)
    }
   }
  }
 }
 currency?.let{kind->
  val title=listOf("Деньги","Репутация · REP","Лицензия · ALP")[kind]
  val explanation=listOf(
   "Получайте оплату за выполненные вызовы и победы над боссами. Частичное выполнение приносит часть награды. Идеальная смена даёт премию. Школа переговоров увеличивает доход. Деньги нужны для найма, зарплат, аптечек, улучшения отделов и расширения штаба. Долг не завершает игру.",
   "Выполняйте вызовы и побеждайте боссов районов. За идеальную смену выдаётся дополнительная репутация. Пропуски и провалы снижают REP. Наберите репутацию для вызова босса текущего района. Победите его всей пятёркой, чтобы перейти в следующий район. Старый район останется под защитой, новых вызовов там не будет.",
   "За выполненный вызов: 2 ALP, за частичный успех: 1 ALP. За идеальную смену: ещё 3 ALP. Начисление происходит в итогах смены; достижение 250 REP один раз приносит ещё 100 ALP. ALP расходуются на отделы агентства и уровни штаба и сохраняются между забегами."
  )[kind]
  AlertDialog(onDismissRequest={currency=null},containerColor=Panel,title={Text(title,color=Paper)},text={Text(explanation,color=PaperDark,fontSize=14.sp,lineHeight=21.sp)},confirmButton={TextButton(onClick={currency=null}){Text("ПОНЯТНО",color=Cyan)}})
 }
}
@Composable private fun ResourceGlyph(kind: Int,color: Color){
 Canvas(Modifier.size(18.dp)){
  val w=size.width;val h=size.height;val stroke=Stroke(1.6.dp.toPx())
  when(kind){
   0->{drawCircle(color,w*.4f,style=stroke);drawLine(color,Offset(w*.4f,h*.3f),Offset(w*.4f,h*.7f),1.4.dp.toPx());drawLine(color,Offset(w*.6f,h*.3f),Offset(w*.6f,h*.7f),1.4.dp.toPx());drawLine(color,Offset(w*.35f,h*.5f),Offset(w*.65f,h*.5f),1.4.dp.toPx())}
   1->{val star=Path();repeat(10){i->val angle=-Math.PI/2+i*Math.PI/5;val radius=w*(if(i%2==0).46f else .22f);val x=center.x+kotlin.math.cos(angle).toFloat()*radius;val y=center.y+kotlin.math.sin(angle).toFloat()*radius;if(i==0)star.moveTo(x,y)else star.lineTo(x,y)};star.close();drawPath(star,color,style=stroke)}
   else->{val badge=Path().apply{moveTo(w*.5f,h*.07f);lineTo(w*.86f,h*.2f);lineTo(w*.8f,h*.65f);lineTo(w*.5f,h*.94f);lineTo(w*.2f,h*.65f);lineTo(w*.14f,h*.2f);close()};drawPath(badge,color,style=stroke);drawLine(color,Offset(w*.32f,h*.46f),Offset(w*.46f,h*.6f),1.6.dp.toPx());drawLine(color,Offset(w*.46f,h*.6f),Offset(w*.71f,h*.34f),1.6.dp.toPx())}
  }
 }
}
@Composable fun HeadquartersScene(level: Int,modifier: Modifier=Modifier){
 Box(modifier.background(Brush.verticalGradient(listOf(Color(0xFF143D46),Bg)),RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp))){
  val context=androidx.compose.ui.platform.LocalContext.current
  val art=remember(level){context.resources.getIdentifier("hq_level_$level","drawable",context.packageName)}
  if(art!=0)Image(gameArtPainter(art),"Штаб уровня $level",Modifier.fillMaxSize(),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
  else Canvas(Modifier.fillMaxSize()){
   withTransform({scale(size.width/360,size.height/170,pivot=Offset.Zero)}){
    fun polygon(color: Color,vararg xy: Float){drawPath(Path().apply{for(i in xy.indices step 2)if(i==0)moveTo(xy[i],xy[i+1])else lineTo(xy[i],xy[i+1]);close()},color)}
    polygon(Color(0xFF15505B),32f,118f,180f,60f,330f,120f,180f,169f)
    fun building(x: Float,y: Float,w: Float,h: Float){
     polygon(Color(0xFF1F6A73),x,y,x+w,y+15,x+w,y+15-h,x,y-h)
     polygon(Color(0xFF0D343F),x+w,y+15,x+w+30,y,x+w+30,y-h,x+w,y+15-h)
     polygon(Color(0xFF3A8A8D),x,y-h,x+30,y-h-14,x+w+30,y-h,x+w,y+15-h)
     for(i in 0..2)drawLine(Cyan.copy(alpha=.6f),Offset(x+9+i*12,y-h+12),Offset(x+9+i*12,y-6),2f)
    }
    building(113f,126f,88f,if(level>=4)88f else 43f)
    if(level>=2)building(57f,111f,53f,37f)
    if(level>=3){building(207f,127f,62f,34f);drawOval(Amber.copy(alpha=.7f),Offset(223f,87f),Size(44f,14f),style=Stroke(1.5f));drawLine(Paper,Offset(240f,89f),Offset(250f,96f),2f)}
    if(level>=4)building(204f,87f,34f,54f)
    if(level>=5){building(77f,138f,40f,35f);drawLine(Green,Offset(89f,112f),Offset(105f,120f),3f);drawLine(Green,Offset(97f,109f),Offset(97f,123f),3f);drawCircle(Cyan.copy(alpha=.25f),39f,Offset(180f,49f),style=Stroke(2f))}
    drawLine(Amber,Offset(164f,75f-(level-1)*5),Offset(164f,58f-(level-1)*5),2f)
    drawCircle(Cyan,3f,Offset(164f,56f-(level-1)*5))
   }
  }
  Text("ШТАБ · УРОВЕНЬ $level",Modifier.align(Alignment.BottomStart).padding(12.dp),color=Paper,fontSize=11.sp,fontWeight=FontWeight.Bold)
 }
}
@Composable fun LeagueBanner(c: CampaignState,onClick:()->Unit,modifier:Modifier=Modifier){
 val revealed=CityZone.entries.any{DistrictBossEngine.portraitRevealed(c,it)}
 val next=CityZone.entries.firstOrNull{it !in c.defeatedDistrictBosses}
 Surface(onClick=onClick,modifier=modifier.fillMaxWidth(),shape=RoundedCornerShape(13.dp),color=Color(0xFF182735),border=BorderStroke(1.dp,Purple.copy(alpha=.35f))){
  Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
   if(c.isDemo)BossPortrait("league_sentinel_zero","Смотритель Ноль",revealed,Modifier.fillMaxWidth().height(150.dp))else SystemArtImage(if(revealed)"villains" else "villains_dark",if(revealed)"Лига Пустоты: доступ открыт" else "Лига Пустоты: доступ закрыт")
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
     Text("ЛИГА ПУСТОТЫ",fontFamily=condensedFont(),color=Paper,fontSize=19.sp,fontWeight=FontWeight.Bold)
     Text("Побеждено ${c.defeatedDistrictBosses.size}/${if(c.isDemo)1 else 9}"+if(next!=null)" · Разведданные ${BossIntel.count(c,next)}/3" else " · Все досье раскрыты",color=PaperDark,fontSize=12.sp)
    }
    Text("›",color=Purple,fontSize=30.sp)
   }
  }
 }
}
@Composable fun DevelopmentPreview(c: CampaignState,onOpen:(String)->Unit){
 val options=DevelopmentOptions.available(c)
 if(options.isNotEmpty())Column(Modifier.fillMaxWidth().background(Cyan.copy(alpha=.06f),RoundedCornerShape(12.dp)).padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
  Text("МОЖНО УЛУЧШИТЬ СЕЙЧАС",color=Cyan,fontSize=11.sp,fontWeight=FontWeight.Bold)
  options.take(3).forEach{option->TextButton(onClick={onOpen(option.target)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),contentPadding=PaddingValues(0.dp)){
   Text(option.text+"  ›",color=Paper,fontSize=13.sp,modifier=Modifier.fillMaxWidth())
  }}
 }
}
