package com.capeops.ui
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
@Composable fun SystemArtImage(key: String,description: String,modifier: Modifier=Modifier){
 val context=LocalContext.current
 val resource=remember(key){context.resources.getIdentifier(key,"drawable",context.packageName)}
 if(resource!=0)Image(gameArtPainter(resource),description,modifier.fillMaxWidth().aspectRatio(1024f/572f).clip(RoundedCornerShape(12.dp)),contentScale=ContentScale.Fit)
}
@Composable fun AssistantNoticeDialog(notice: String,art: String?,onAccept:()->Unit){
 val key=art?:when{notice.contains("Титан Рекс")->"system_titan_loss_of_control";notice.contains("отказывается")->"system_hero_refusal";notice.contains("перехватил")->"system_villain_interception";else->null}
 AlertDialog(onDismissRequest={},containerColor=Panel,title={Text("Сообщение ассистента",color=Paper)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
  key?.let{SystemArtImage(it,"Системное событие")};Text(notice,color=PaperDark)
 }},confirmButton={TextButton(onClick=onAccept){Text("ПРИНЯТО",color=Cyan)}})
}
