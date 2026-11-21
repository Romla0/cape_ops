package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import androidx.compose.ui.semantics.*
import com.capeops.data.HeroStories
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable private fun CardPaper(modifier: Modifier=Modifier,content: @Composable ColumnScope.()->Unit){
 Column(modifier.background(Brush.verticalGradient(listOf(Color(0xFFF0DEB9),Color(0xFFD2B383))),RoundedCornerShape(9.dp)).border(1.dp,Color(0xFF85633E),RoundedCornerShape(9.dp)).padding(10.dp),verticalArrangement=Arrangement.spacedBy(6.dp),content=content)
}
@Composable fun HeroCardDialog(c: CampaignState,heroId: String,onClose:()->Unit,onCampaign:(((CampaignState)->CampaignState)->Unit)?=null,onHeal:(()->Unit)?=null){
 var powerInfo by remember{mutableStateOf(false)}
 var selected by remember(heroId){mutableStateOf(heroId)}
 var flipped by remember(selected){mutableStateOf(false)}
 val hero=c.roster.firstOrNull{it.id==selected}?:c.roster.firstOrNull()?:return
 val story=HeroStories.get(hero.id)
 val angle by animateFloatAsState(if(flipped)180f else 0f,tween(360),label="card flip")
 val density=androidx.compose.ui.platform.LocalDensity.current.density
 val configuration=androidx.compose.ui.platform.LocalConfiguration.current
 val wide=configuration.screenWidthDp>configuration.screenHeightDp
 val back=angle>90f
 val frame=rarityColor(hero.rarity)
 Dialog(onDismissRequest=onClose,properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
  ImmersiveDialogChrome()
  Column(Modifier.fillMaxSize().opsBackdrop().safeDrawingPadding().padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)){
   Row(Modifier.fillMaxWidth().height(40.dp),horizontalArrangement=Arrangement.End){
    IconButton(onClick=onClose,modifier=Modifier.size(40.dp).background(Paper,RoundedCornerShape(10.dp)).border(1.dp,Frame,RoundedCornerShape(10.dp)).semantics{contentDescription="Закрыть карточку"}){Text("×",color=Ink,fontSize=28.sp,fontWeight=FontWeight.Black)}
   }
   Row(Modifier.fillMaxWidth().weight(1f).widthIn(max=560.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)){
    Box(Modifier.weight(1f).fillMaxHeight().graphicsLayer{rotationY=angle;cameraDistance=14*density}.background(Brush.linearGradient(listOf(Color(0xFF96A7AA),Color(0xFF233139),Color(0xFF85979A))),RoundedCornerShape(19.dp)).border(2.dp,frame,RoundedCornerShape(19.dp)).padding(7.dp)){
     Column(Modifier.fillMaxSize().graphicsLayer{rotationY=if(back)180f else 0f}.background(Panel,RoundedCornerShape(13.dp)).border(2.dp,Color(0xFF795439),RoundedCornerShape(13.dp)).padding(5.dp).then(if(!back && !wide)Modifier.verticalScroll(rememberScrollState())else Modifier),verticalArrangement=Arrangement.spacedBy(5.dp)){
      CardPaper(Modifier.fillMaxWidth()){
       Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Box(Modifier.size(42.dp).background(Brush.radialGradient(if(hero.rarity==Rarity.MYTHIC)listOf(frame,Color(0xFF175635))else listOf(Amber,Color(0xFF7C4B16))),CircleShape).border(2.dp,frame,CircleShape),contentAlignment=Alignment.Center){Text(hero.rank,color=Ink,fontSize=27.sp,fontWeight=FontWeight.Black)}
        Column(Modifier.weight(1f)){
         Text(hero.name.uppercase(),color=Ink,fontSize=20.sp,lineHeight=22.sp,fontWeight=FontWeight.Black)
         Text("${hero.rarity.label()} • УР. ${hero.level}",color=MutedInk,fontSize=10.sp)
        }
       }
      }
      if(!back && wide){
       Row(Modifier.fillMaxWidth().weight(1f),horizontalArrangement=Arrangement.spacedBy(7.dp)){
        Box(Modifier.weight(.30f).fillMaxHeight().border(1.dp,Frame,RoundedCornerShape(12.dp))){
         HeroMotionPlate(hero,Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)))
         Text("$${hero.salary}/день",Modifier.align(Alignment.BottomCenter).background(Panel.copy(alpha=.9f)).padding(4.dp),color=Paper,fontSize=12.sp)
        }
        CardPaper(Modifier.weight(.40f).fillMaxHeight().verticalScroll(rememberScrollState())){
         Text(hero.temperament.label().substringBefore(':'),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold)
         HeroRules.signature(hero)?.let{power->
          Text("${power.name} • ${HeroMissionRules.remaining(hero)}/${HeroMissionRules.maxUses(hero)}",color=Ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
          Text(power.description,color=Ink,fontSize=12.sp,lineHeight=17.sp)
         TextButton(onClick={powerInfo=true}){Text("Подробнее о способности",color=Ink,fontSize=12.sp)}
         }
         Text("Усталость ${hero.fatigue}% • Стресс ${HeroMissionRules.stress(hero)}/3",color=MutedInk,fontSize=11.sp)
         Text("Переверните карточку для истории и слабостей.",color=MutedInk,fontSize=10.sp,lineHeight=14.sp)
        }
        CardPaper(Modifier.weight(.40f).fillMaxHeight().verticalScroll(rememberScrollState())){HeroCardStats(c,hero,onCampaign)}
       }
      }else if(!back){
       val motion=hasHeroMotion(hero.id)
       val pictureShape=if(motion)RoundedCornerShape(12.dp)else RoundedCornerShape(topStart=60.dp,topEnd=60.dp)
       val pictureSize=if(motion)Modifier.fillMaxWidth().aspectRatio(16f/9f)else Modifier.fillMaxWidth().height(240.dp)
       Box(pictureSize.border(2.dp,Frame,pictureShape)){
        HeroMotionPlate(hero,Modifier.fillMaxSize().clip(pictureShape))
        Text("$${hero.salary}/день",Modifier.align(Alignment.TopEnd).background(Color(0xFF426446),RoundedCornerShape(5.dp)).padding(6.dp),color=Paper,fontSize=14.sp,fontWeight=FontWeight.Bold)
       }
       CardPaper(Modifier.fillMaxWidth()){
        Text(hero.temperament.label().substringBefore(':'),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold)
        HeroRules.signature(hero)?.let{power->
         Text("${power.name.uppercase()} (${HeroMissionRules.remaining(hero)}/${HeroMissionRules.maxUses(hero)} ЗА СМЕНУ)",color=Ink,fontSize=12.sp,lineHeight=15.sp,fontWeight=FontWeight.Bold)
         Text(power.description,color=Ink,fontSize=12.sp,lineHeight=16.sp)
         TextButton(onClick={powerInfo=true},contentPadding=PaddingValues(0.dp)){Text("Подробнее о способности",color=Ink,fontSize=12.sp)}
        }
        Text("Пассивно: "+when(hero.temperament){Temperament.SKEPTIC->"бонус Интеллекта в паре со скептиком";Temperament.LONER->"самостоятельно ведёт сложную проверку";Temperament.TEAM_PLAYER->"лидерский бонус отряду от трёх героев";Temperament.BERSERKER->"силовой подход; мирные решения ограничены"},color=MutedInk,fontSize=10.sp,lineHeight=13.sp)
       }
       CardPaper(Modifier.fillMaxWidth()){
        if(HeroStatus.INJURED in hero.statuses && (onHeal!=null || onCampaign!=null))Button(onClick={if(onHeal!=null)onHeal()else onCampaign?.invoke{MedicineEngine.heal(it,hero.id)}},enabled=c.medkits>0 || c.cash>=MedicineEngine.price(c),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),colors=ButtonDefaults.buttonColors(containerColor=Green,contentColor=Bg)){Text(if(c.medkits>0)"ПРИМЕНИТЬ АПТЕЧКУ · ${c.medkits} шт." else "КУПИТЬ И ЛЕЧИТЬ · $${MedicineEngine.price(c)}",fontSize=12.sp)}
        HeroCardStats(c,hero,onCampaign)
       }
      }else{
       CardPaper(Modifier.fillMaxWidth().weight(1f)){
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
         Text("ЛИЧНОЕ ДЕЛО",color=Ink,fontSize=20.sp,fontWeight=FontWeight.Black)
         story?.let{
          Text("«${it.quote}»",color=Ink,fontSize=16.sp,lineHeight=22.sp,fontWeight=FontWeight.Bold)
          listOf("СИЛЬНЫЕ СТОРОНЫ" to it.strength,"СЛАБОСТИ" to it.weakness,"ХАРАКТЕР" to it.personality,"ПРЕДЫСТОРИЯ" to it.origin).forEach{(title,text)->
           Text(title,color=MutedInk,fontSize=11.sp,fontWeight=FontWeight.Bold)
           if(title=="ПРЕДЫСТОРИЯ")RedactedOrigin(hero.id,text)else Text(text,color=Ink,fontSize=14.sp,lineHeight=21.sp)
          }
         }
         if(HeroStatus.INJURED in hero.statuses){
          Text("ТРАВМА: на задания не допускается",color=Color(0xFF96372D),fontSize=14.sp)
          if(onCampaign!=null)OutlinedButton(onClick={onCampaign{MedicineEngine.heal(it,hero.id)}},enabled=c.medkits>0 || c.cash>=MedicineEngine.price(c)){Text(if(c.medkits>0)"ЛЕЧИТЬ • 1 АПТЕЧКА" else "ЛЕЧИТЬ • $${MedicineEngine.price(c)}",color=Ink)}
         }
         if(HeroMissionRules.stress(hero)>0 && onCampaign!=null)OutlinedButton(onClick={onCampaign{BaseEngine.treat(it,hero.id,HeroStatus.STRESSED)}},enabled=c.cash>=BaseEngine.treatmentCost(c)){Text("СНЯТЬ СТРЕСС • $${BaseEngine.treatmentCost(c)}",color=Ink)}
         hero.perks.forEach{Text(perkLabel(it),color=Ink,fontSize=12.sp,lineHeight=17.sp)}
         if(onCampaign!=null && hero.perkPoints>0)com.capeops.data.SeedDatabase.perks.filter{it.id !in hero.perks}.forEach{perk->TextButton(onClick={onCampaign{BaseEngine.perk(it,hero.id,perk.id)}}){Text("+ ${perk.name}",color=Ink,fontSize=12.sp)}}
        }
       }
      }
     }
    }
    TextButton(onClick={flipped=!flipped},modifier=Modifier.semantics{contentDescription=if(flipped)"Характеристики" else "Досье"}.width(48.dp).height(if(flipped)190.dp else 128.dp).background(Paper,RoundedCornerShape(topEnd=12.dp,bottomEnd=12.dp)).border(1.dp,Frame,RoundedCornerShape(topEnd=12.dp,bottomEnd=12.dp)),contentPadding=PaddingValues(2.dp)){
     Text((if(flipped)"ХАРАКТЕРИСТИКИ" else "ДОСЬЕ").map{it.toString()}.joinToString("\n"),textAlign=androidx.compose.ui.text.style.TextAlign.Center,color=Ink,fontSize=if(flipped)10.sp else 13.sp,lineHeight=if(flipped)12.sp else 16.sp,fontWeight=FontWeight.Bold)
    }
   }
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){
    val index=c.roster.indexOfFirst{it.id==hero.id}
    TextButton(onClick={selected=c.roster[(index-1+c.roster.size)%c.roster.size].id},enabled=c.roster.size>1,modifier=Modifier.weight(1f).height(58.dp).background(Paper,androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).border(1.dp,Frame,androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).semantics{contentDescription="Предыдущий герой"}){Text("<",color=Ink,fontSize=26.sp,fontWeight=FontWeight.Black)}
    TextButton(onClick={selected=c.roster[(index+1)%c.roster.size].id},enabled=c.roster.size>1,modifier=Modifier.weight(1f).height(58.dp).background(Paper,androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).border(1.dp,Frame,androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).semantics{contentDescription="Следующий герой"}){Text(">",color=Ink,fontSize=26.sp,fontWeight=FontWeight.Black)}
   }
  }
 }
 if(powerInfo)AlertDialog(onDismissRequest={powerInfo=false},containerColor=Panel,title={Text(HeroRules.signature(hero)?.name?:hero.name,color=Paper)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){PowerArt(hero.id);Text(HeroRules.signature(hero)?.description?:"",color=PaperDark,fontSize=14.sp,lineHeight=20.sp)}},confirmButton={TextButton(onClick={powerInfo=false}){Text("ЗАКРЫТЬ")}})

}
