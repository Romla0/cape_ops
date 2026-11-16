package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
@Composable fun PowerArt(heroId: String,modifier: Modifier=Modifier){
 val context=LocalContext.current
 val resource=remember(heroId){context.resources.getIdentifier("power_"+heroId.removePrefix("hero_"),"drawable",context.packageName)}
 if(resource!=0){val painter=gameArtPainter(resource);val size=painter.intrinsicSize
  Image(painter,"Способность героя",modifier.fillMaxWidth().aspectRatio(if(size.height>0)size.width/size.height else 1.79f),contentScale=ContentScale.Fit)
 }
}
