package com.capeops.ui

import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.capeops.R
import com.capeops.engine.model.Hero

private fun heroMotionResource(heroId: String): Int?=when(heroId){
 "hero_volt_runner"->R.raw.hero_motion_volt_runner
 "hero_cyber_owl"->R.raw.hero_motion_cyber_owl
 else->null
}

/** Plays a short, silent reveal once; the regular portrait remains the loading fallback. */
@Composable fun HeroMotionPlate(hero: Hero,modifier: Modifier=Modifier){
 val resource=heroMotionResource(hero.id)
 if(resource==null){HeroPortraitPlate(hero,modifier);return}
 val context=LocalContext.current
 val uri=remember(resource){Uri.parse("android.resource://${context.packageName}/$resource")}
 Box(modifier.background(Color.Black)){
  HeroPortraitPlate(hero,Modifier.fillMaxSize())
  key(hero.id){
   val video=remember(hero.id){VideoView(context)}
   AndroidView(
    factory={video.apply{
     setVideoURI(uri)
     setOnPreparedListener{player->player.setVolume(0f,0f);player.isLooping=false;start()}
    }},
    modifier=Modifier.fillMaxSize()
   )
   DisposableEffect(video){onDispose{video.stopPlayback()}}
  }
 }
}
