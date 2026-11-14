package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.*
import com.capeops.engine.model.*
@Composable fun HeroAvatar(hero: Hero, dimension: Dp, modifier: Modifier=Modifier) {
 val transition=rememberInfiniteTransition(label="stress")
 val pulse by transition.animateFloat(.35f,1f,infiniteRepeatable(tween(850),RepeatMode.Reverse),label="pulse")
 Box(modifier.size(dimension),contentAlignment=Alignment.Center){
 Canvas(Modifier.fillMaxSize()){
 val hash=hero.id.hashCode() and Int.MAX_VALUE;val variant=listOf("hero_volt_runner","hero_granite","hero_whisper","hero_blaze_fist","hero_cyber_owl","hero_paladin_lux","hero_wraith_zero","hero_titan_rex","hero_aegis_prime","hero_oracle_x").indexOf(hero.id).let{if(it<0)hash%10 else it}
 val hue=(hash%360).toFloat();val suit=Color.hsv(hue,.65f,.75f)
 val w=size.width;val h=size.height
 drawCircle(Panel);drawCircle(suit.copy(alpha=.25f),radius=w*.47f)
 val shoulders=Path().apply{moveTo(w*.04f,h);lineTo(w*.13f,h*.76f);lineTo(w*.38f,h*.61f);lineTo(w*.62f,h*.61f);lineTo(w*.87f,h*.76f);lineTo(w*.96f,h);close()};drawPath(shoulders,suit)
 drawRoundRect(Color(0xFFE0B49C),Offset(w*.32f,h*.23f),Size(w*.36f,h*.42f),CornerRadius(w*.12f))
 val helmet=Path().apply{moveTo(w*.25f,h*.4f);lineTo(w*(.23f+variant*.008f),h*.19f);lineTo(w*.5f,h*(.08f+variant*.009f));lineTo(w*.77f,h*.19f);lineTo(w*.75f,h*.4f);lineTo(w*.64f,h*.3f);lineTo(w*.36f,h*.3f);close()};drawPath(helmet,suit)
 // Distinct silhouette attachments: fins, ear plates, crown, hood and antennae.
 when(variant){
 0,6->{drawPath(Path().apply{moveTo(w*.26f,h*.2f);lineTo(w*.06f,h*.12f);lineTo(w*.25f,h*.43f);close()},suit);drawPath(Path().apply{moveTo(w*.74f,h*.2f);lineTo(w*.94f,h*.12f);lineTo(w*.75f,h*.43f);close()},suit)}
 1,7->{drawRoundRect(suit,Offset(w*.17f,h*.22f),Size(w*.16f,h*.36f),CornerRadius(w*.03f));drawRoundRect(suit,Offset(w*.67f,h*.22f),Size(w*.16f,h*.36f),CornerRadius(w*.03f))}
 2,9->{drawLine(Cyan,Offset(w*.5f,h*.2f),Offset(w*.5f,h*.02f),w*.025f);drawCircle(Cyan,w*.045f,Offset(w*.5f,h*.06f))}
 3->{drawPath(Path().apply{moveTo(w*.3f,h*.25f);lineTo(w*.42f,0f);lineTo(w*.5f,h*.17f);lineTo(w*.64f,0f);lineTo(w*.71f,h*.3f);close()},Amber)}
 4->{drawPath(Path().apply{moveTo(w*.25f,h*.3f);lineTo(w*.22f,h*.02f);lineTo(w*.44f,h*.22f);lineTo(w*.58f,h*.22f);lineTo(w*.8f,h*.02f);lineTo(w*.75f,h*.3f);close()},suit)}
 5,8->{drawLine(Amber,Offset(w*.28f,h*.27f),Offset(w*.72f,h*.27f),w*.06f);drawCircle(Amber,w*.06f,Offset(w*.5f,h*.23f))}
 }

 drawRoundRect(Color(0xFF07111E),Offset(w*.28f,h*.34f),Size(w*.44f,h*.14f),CornerRadius(if(variant%2==0)w*.06f else 0f))
 drawLine(Cyan,Offset(w*.34f,h*.4f),Offset(w*(.5f+variant*.012f),h*.4f),w*.035f)
 drawLine(Cyan,Offset(w*.58f,h*.4f),Offset(w*.69f,h*.4f),w*.035f)
 drawLine(Color.White.copy(alpha=.4f),Offset(w*.45f,h*.55f),Offset(w*.56f,h*.55f),w*.02f)
 drawPath(Path().apply{moveTo(w*.5f,h*.74f);lineTo(w*.58f,h*.84f);lineTo(w*.5f,h*.94f);lineTo(w*.42f,h*.84f);close()},Cyan)
 if(HeroStatus.STRESSED in hero.statuses)drawCircle(Purple.copy(alpha=pulse),w*.47f,style=Stroke(w*.045f))
 if(HeroStatus.INJURED in hero.statuses){drawCircle(Red,w*.14f,Offset(w*.82f,h*.79f));drawLine(Color.White,Offset(w*.82f,h*.70f),Offset(w*.82f,h*.88f),w*.05f);drawLine(Color.White,Offset(w*.73f,h*.79f),Offset(w*.91f,h*.79f),w*.05f)}
 if(hero.deployment==DeploymentState.RESTING)drawArc(Green,-90f,(1-(hero.timer/(if("perk_quick_recovery" in hero.perks)22.5 else 45.0)).toFloat())*360,false,style=Stroke(w*.06f))
 if(hero.deployment in listOf(DeploymentState.EN_ROUTE,DeploymentState.EXECUTING,DeploymentState.RETURNING))drawCircle(Color.Black.copy(alpha=.65f))
 }
 if(hero.deployment in listOf(DeploymentState.EN_ROUTE,DeploymentState.EXECUTING,DeploymentState.RETURNING))Text(clock(hero.timer),style=Numbers.copy(fontSize=10.sp),color=Color.White)
 }
}
