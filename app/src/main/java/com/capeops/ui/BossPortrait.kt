package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.capeops.R
fun bossPortraitResource(id: String): Int?=when(id){
 "league_chancellor_vex"->R.drawable.boss_chancellor_vex
 "league_emperor_nox"->R.drawable.boss_emperor_nox
 "league_rust_admiral"->R.drawable.boss_rust_admiral
 "league_archon_silencer"->R.drawable.boss_archon_silencer
 "league_spore_matron"->R.drawable.boss_spore_matron
 "league_furnace"->R.drawable.boss_furnace
 "league_neon_mirage"->R.drawable.boss_neon_mirage
 "league_baron_precipice"->R.drawable.boss_baron_precipice
 "league_sentinel_zero"->R.drawable.boss_sentinel_zero
 else->null
}
@Composable fun BossPortrait(id: String,name: String,revealed: Boolean,modifier: Modifier=Modifier,avatar: Boolean=false){
 val art=bossPortraitResource(id)
 Box(modifier.clip(if(avatar)androidx.compose.foundation.shape.CircleShape else RoundedCornerShape(14.dp)).background(Brush.radialGradient(listOf(if(revealed)Color(0xFF183B45)else Color(0xFF34505B),Bg))),contentAlignment=Alignment.Center){
  if(art!=null)Image(gameArtPainter(art),if(revealed)name else "Силуэт: $name",if(avatar)Modifier.fillMaxSize().then(Modifier.graphicsLayer(scaleX=1.08f,scaleY=1.08f))else Modifier.fillMaxSize().padding(6.dp),contentScale=if(avatar)ContentScale.Crop else ContentScale.Fit,colorFilter=if(revealed)null else ColorFilter.tint(Color.Black))
  else Column(horizontalAlignment=Alignment.CenterHorizontally){
   Canvas(Modifier.size(60.dp,90.dp)){
    drawCircle(Color.Black,size.width*.22f,androidx.compose.ui.geometry.Offset(center.x,size.height*.22f))
    drawOval(Color.Black,androidx.compose.ui.geometry.Offset(size.width*.05f,size.height*.4f),androidx.compose.ui.geometry.Size(size.width*.9f,size.height*.6f))
   }
   if(revealed)Text("Портрет не добавлен",color=PaperDark,fontSize=10.sp)
  }
 }
}
