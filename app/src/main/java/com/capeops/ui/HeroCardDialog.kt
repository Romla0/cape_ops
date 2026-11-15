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
@Composable fun HeroCardDialog(c: CampaignState,heroId: String,onClose:()->Unit,onCampaign:(((CampaignState)->CampaignState)->Unit)?=null){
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
   Row(Modifier.fillMaxWidth().weight(1f).widthIn(max=560.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)){
    Box(Modifier.weight(1f).fillMaxHeight().graphicsLayer{rotationY=angle;cameraDistance=14*density}.background(Brush.linearGradient(listOf(Color(0xFF96A7AA),Color(0xFF233139),Color(0xFF85979A))),RoundedCornerShape(19.dp)).border(2.dp,frame,RoundedCornerShape(19.dp)).padding(7.dp)){
     Column(Modifier.fillMaxSize().graphicsLayer{rotationY=if(back)180f else 0f}.background(Panel,RoundedCornerShape(13.dp)).border(2.dp,Color(0xFF795439),RoundedCornerShape(13.dp)).padding(5.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
      CardPaper(Modifier.fillMaxWidth()){
       Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Box(Modifier.size(42.dp).background(Brush.radialGradient(listOf(Amber,Color(0xFF7C4B16))),CircleShape).border(2.dp,frame,CircleShape),contentAlignment=Alignment.Center){Text(hero.rank,color=Ink,fontSize=27.sp,fontWeight=FontWeight.Black)}
        Column(Modifier.weight(1f)){
         Text(hero.name.uppercase(),color=Ink,fontSize=20.sp,lineHeight=22.sp,fontWeight=FontWeight.Black)
         Text("${hero.rarity.label()} • УР. ${hero.level}",color=MutedInk,fontSize=10.sp)
        }
       }
      }
      if(!back && wide){
       Row(Modifier.fillMaxWidth().weight(1f),horizontalArrangement=Arrangement.spacedBy(7.dp)){
        Box(Modifier.weight(.30f).fillMaxHeight().border(1.dp,Frame,RoundedCornerShape(12.dp))){
         HeroPortraitPlate(hero,Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)))
         Text("$${hero.salary}/день",Modifier.align(Alignment.BottomCenter).background(Panel.copy(alpha=.9f)).padding(4.dp),color=Paper,fontSize=12.sp)
        }
        CardPaper(Modifier.weight(.40f).fillMaxHeight().verticalScroll(rememberScrollState())){
         Text(hero.temperament.label().substringBefore(':'),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold)
         HeroRules.signature(hero)?.let{power->
          Text("${power.name} • ${HeroMissionRules.remaining(hero)}/${HeroMissionRules.maxUses(hero)}",color=Ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
          Text(power.description,color=Ink,fontSize=12.sp,lineHeight=17.sp)
         }
         Text("Усталость ${hero.fatigue}% • Стресс ${HeroMissionRules.stress(hero)}/3",color=MutedInk,fontSize=11.sp)
         Text("Переверните карточку для истории и слабостей.",color=MutedInk,fontSize=10.sp,lineHeight=14.sp)
        }
        CardPaper(Modifier.weight(.30f).fillMaxHeight().verticalScroll(rememberScrollState())){
         StatAxis.entries.forEach{axis->Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
          Text(axis.label(),Modifier.weight(1f),color=Ink,fontSize=10.sp)
          Text(decimal(hero.stats[axis]),color=Ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
          if(onCampaign!=null && hero.statPoints>0)TextButton(onClick={onCampaign{BaseEngine.stat(it,hero.id,axis)}},enabled=hero.stats[axis]<10,modifier=Modifier.size(22.dp),contentPadding=PaddingValues(0.dp)){Text("+",color=Ink)}
         }}
         DualRadarChart(Stats.all(0.0),hero.stats,null,null,Modifier.fillMaxWidth().height(85.dp),paper=true)
        }
       }
      }else if(!back){
       Box(Modifier.fillMaxWidth().weight(1f).border(2.dp,Frame,RoundedCornerShape(topStart=60.dp,topEnd=60.dp))){
        HeroPortraitPlate(hero,Modifier.fillMaxSize().clip(RoundedCornerShape(topStart=60.dp,topEnd=60.dp)))
        Text("$${hero.salary}/день",Modifier.align(Alignment.TopEnd).background(Color(0xFF426446),RoundedCornerShape(5.dp)).padding(6.dp),color=Paper,fontSize=14.sp,fontWeight=FontWeight.Bold)
       }
       CardPaper(Modifier.fillMaxWidth()){
        Text(hero.temperament.label().substringBefore(':'),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold)
        HeroRules.signature(hero)?.let{power->
         Text("${power.name.uppercase()} (${HeroMissionRules.remaining(hero)}/${HeroMissionRules.maxUses(hero)} ЗА СМЕНУ)",color=Ink,fontSize=12.sp,lineHeight=15.sp,fontWeight=FontWeight.Bold)
         Text(power.description,color=Ink,fontSize=12.sp,lineHeight=16.sp)
        }
        Text("Пассивно: "+when(hero.temperament){Temperament.SKEPTIC->"бонус Интеллекта в паре со скептиком";Temperament.LONER->"преимущество в одиночку";Temperament.TEAM_PLAYER->"лидерский бонус отряду от трёх героев";Temperament.BERSERKER->"силовой подход; мирные решения ограничены"},color=MutedInk,fontSize=10.sp,lineHeight=13.sp)
       }
       CardPaper(Modifier.fillMaxWidth()){
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
         Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
          StatAxis.entries.forEach{axis->Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
           Text(axis.label(),Modifier.weight(1f),color=Ink,fontSize=11.sp)
           Text(decimal(hero.stats[axis]),color=Ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
           if(onCampaign!=null && hero.statPoints>0)TextButton(onClick={onCampaign{BaseEngine.stat(it,hero.id,axis)}},enabled=hero.stats[axis]<10,modifier=Modifier.size(25.dp),contentPadding=PaddingValues(0.dp)){Text("+",color=Ink)}
          }}
         }
         DualRadarChart(Stats.all(0.0),hero.stats,null,null,Modifier.width(108.dp).height(108.dp),paper=true)
        }
        Text("${if(hero.id in c.active)"НА СМЕНУ" else "В РЕЗЕРВЕ"} • СТР ${HeroMissionRules.stress(hero)}/3 • УСТ ${hero.fatigue}%",color=MutedInk,fontSize=10.sp)
        if(onCampaign!=null)Text("Очков развития: ${hero.statPoints} • Перков: ${hero.perkPoints}",color=Ink,fontSize=10.sp)
       }
      }else{
       CardPaper(Modifier.fillMaxWidth().weight(1f)){
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
         Text("ЛИЧНОЕ ДЕЛО",color=Ink,fontSize=20.sp,fontWeight=FontWeight.Black)
         story?.let{
          Text("«${it.quote}»",color=Ink,fontSize=16.sp,lineHeight=22.sp,fontWeight=FontWeight.Bold)
          listOf("СИЛЬНЫЕ СТОРОНЫ" to it.strength,"СЛАБОСТИ" to it.weakness,"ХАРАКТЕР" to it.personality,"ПРЕДЫСТОРИЯ" to it.origin).forEach{(title,text)->
           Text(title,color=MutedInk,fontSize=11.sp,fontWeight=FontWeight.Bold)
           Text(text,color=Ink,fontSize=14.sp,lineHeight=21.sp)
          }
         }
         if(HeroStatus.INJURED in hero.statuses){
          Text("ТРАВМА: на задания не допускается",color=Color(0xFF96372D),fontSize=14.sp)
          if(onCampaign!=null)OutlinedButton(onClick={onCampaign{BaseEngine.treat(it,hero.id,HeroStatus.INJURED)}},enabled=c.cash>=250){Text("ЛЕЧЕНИЕ • $250",color=Ink)}
         }
         if(HeroMissionRules.stress(hero)>0 && onCampaign!=null)OutlinedButton(onClick={onCampaign{BaseEngine.treat(it,hero.id,HeroStatus.STRESSED)}},enabled=c.cash>=250){Text("СНЯТЬ СТРЕСС • $250",color=Ink)}
         hero.perks.forEach{Text(perkLabel(it),color=Ink,fontSize=12.sp,lineHeight=17.sp)}
         if(onCampaign!=null && hero.perkPoints>0)com.capeops.data.SeedDatabase.perks.filter{it.id !in hero.perks}.forEach{perk->TextButton(onClick={onCampaign{BaseEngine.perk(it,hero.id,perk.id)}}){Text("+ ${perk.name}",color=Ink,fontSize=12.sp)}}
        }
       }
      }
     }
    }
    TextButton(onClick={flipped=!flipped},modifier=Modifier.semantics{contentDescription=if(flipped)"Перевернуть карточку: лицевая сторона" else "Перевернуть карточку: личное дело"}.width(37.dp).height(150.dp).background(Paper,RoundedCornerShape(topEnd=12.dp,bottomEnd=12.dp)).border(1.dp,Frame,RoundedCornerShape(topEnd=12.dp,bottomEnd=12.dp)),contentPadding=PaddingValues(2.dp)){
     Text(if(flipped)"↻ ЛИЦО" else "↻ ОБОРОТ",modifier=Modifier.requiredWidth(128.dp).graphicsLayer{rotationZ=90f},textAlign=androidx.compose.ui.text.style.TextAlign.Center,color=Ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
    }
   }
   Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween){
    val index=c.roster.indexOfFirst{it.id==hero.id}
    TextButton(onClick={selected=c.roster[(index-1+c.roster.size)%c.roster.size].id},enabled=c.roster.size>1){Text("‹ ПРЕД.",color=Paper,fontSize=12.sp)}
    Button(onClick=onClose,colors=ButtonDefaults.buttonColors(containerColor=Paper,contentColor=Ink)){Text("ЗАКРЫТЬ",fontWeight=FontWeight.Bold)}
    TextButton(onClick={selected=c.roster[(index+1)%c.roster.size].id},enabled=c.roster.size>1){Text("СЛЕД. ›",color=Paper,fontSize=12.sp)}
   }
  }
 }
}
