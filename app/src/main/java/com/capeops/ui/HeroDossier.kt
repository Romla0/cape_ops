package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase

@Composable fun HeroDossier(c: CampaignState,onCampaign:((CampaignState)->CampaignState)->Unit,initialHeroId: String?=null,readOnly: Boolean=false){
 var selected by remember{mutableStateOf(initialHeroId?:c.roster.firstOrNull()?.id)}
 var tab by remember{mutableIntStateOf(0)}
 val wideLayout=androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=660
 val hero=c.roster.firstOrNull{it.id==selected}?:c.roster.firstOrNull()?:return
 Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
       listOf("＋ РАЗВИТИЕ","★ СИЛЫ","ⓘ ИНФО").forEachIndexed{i,title->
          TextButton(onClick={tab=i},modifier=Modifier.weight(1f).height(32.dp).background(if(tab==i)Amber else Color(0xFF2C5553)),contentPadding=PaddingValues(8.dp)){
             Text(title,color=if(tab==i)Ink else Paper,fontSize=10.sp,fontWeight=FontWeight.Bold)
          }
       }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()){
       val wide=maxWidth>=660.dp
       val identity: @Composable (Modifier)->Unit={mod->PaperPanel("ЛИЧНОЕ ДЕЛО / ${hero.rank} • ${hero.rarity.label()}",mod){
          Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
             Canvas(Modifier.width(if(wide)110.dp else 120.dp).height(if(wide)150.dp else 182.dp).clipToBounds()){
                drawRect(Brush.radialGradient(listOf(Color(0xFFBCC7B3),Paper),center,size.maxDimension))
                val k=minOf(size.width/100f,size.height/150f)
                withTransform({translate((size.width-100*k)/2,6f);scale(k,k,pivot=Offset.Zero)}){
                   // Extended figure plate, with the existing character's distinctive upper-body illustration.
                   val suit=Color(0xFF243F49)
                   val legs=Path().apply{moveTo(31f,85f);lineTo(68f,85f);lineTo(78f,133f);lineTo(57f,134f);lineTo(49f,108f);lineTo(43f,134f);lineTo(24f,134f);close()}
                   drawPath(legs,suit);drawLine(PaperDark,Offset(49f,99f),Offset(49f,117f),1f)
                   drawHeroPortrait(hero.id)
                }
             }
             Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text(hero.name,color=Ink,fontSize=21.sp,lineHeight=23.sp,fontWeight=FontWeight.Black)
                Text("УРОВЕНЬ ${hero.level} / XP ${hero.xp}",color=MutedInk,fontSize=10.sp)
                Text(HeroRules.tag(hero)?.label()?:"ГЕРОЙ АГЕНТСТВА",color=Ink,fontSize=10.sp)
                Text("$${hero.salary} / ДЕНЬ",color=MutedInk,style=Numbers.copy(fontSize=10.sp))
                val active=hero.id in c.active
                OutlinedButton(onClick={onCampaign{BaseEngine.active(it,hero.id)}},enabled=!readOnly && (active || c.active.size<5),contentPadding=PaddingValues(6.dp)){
                   Text(if(active)"✓ НА СМЕНЕ" else "+ НА СМЕНУ",color=Ink,fontSize=10.sp)
                }
             }
          }
       }}
       val details: @Composable (Modifier)->Unit={mod->PaperPanel(listOf("РАЗВИТИЕ / ${hero.statPoints} ОЧКОВ","СИГНАТУРНАЯ СИЛА","ПРОФИЛЬ И СОСТОЯНИЕ")[tab],mod){
          when(tab){
             0->{
                StatAxis.entries.forEach{axis->Row(Modifier.fillMaxWidth().border(.5.dp,Frame).padding(start=8.dp),verticalAlignment=Alignment.CenterVertically){
                   Text(axis.label(),Modifier.weight(1f),color=Ink,fontSize=12.sp)
                   Text(decimal(hero.stats[axis]),color=Ink,style=Numbers)
                   TextButton(onClick={onCampaign{BaseEngine.stat(it,hero.id,axis)}},enabled=!readOnly && hero.statPoints>0 && hero.stats[axis]<10,contentPadding=PaddingValues(0.dp),modifier=Modifier.size(if(wide)28.dp else 38.dp)){
                      Text("+",color=if(hero.statPoints>0 && hero.stats[axis]<10)Ink else Frame,fontSize=18.sp)
                   }
                }}
                Text("Очки выдаются с новым уровнем. Максимум стата — 10.",color=MutedInk,fontSize=10.sp,lineHeight=14.sp)
                if(!readOnly && hero.perkPoints>0){Text("ВЫБРАТЬ ПЕРК / ${hero.perkPoints}",color=Ink,fontSize=11.sp);SeedDatabase.perks.filter{it.id !in hero.perks}.forEach{perk->TextButton(onClick={onCampaign{BaseEngine.perk(it,hero.id,perk.id)}}){Text(perk.name,color=Ink,fontSize=11.sp)}}}
             }
             1->{
                HeroRules.signature(hero)?.let{power->Text(power.name,color=Ink,fontSize=19.sp,lineHeight=23.sp,fontWeight=FontWeight.Bold);Text(power.description,color=Ink,fontSize=13.sp,lineHeight=18.sp)}
                Text("1 ПРИМЕНЕНИЕ ЗА СМЕНУ",color=MutedInk,fontSize=10.sp)
                Text("Применяется в окне назначенной миссии. Хронос автоматически отменяет первый неудачный бросок.",color=MutedInk,fontSize=11.sp,lineHeight=16.sp)
                HorizontalDivider(color=Frame)
                hero.perks.forEach{Text(perkLabel(it),color=Ink,fontSize=12.sp,lineHeight=16.sp)}
             }
             else->{
                Text(hero.temperament.label(),color=Ink,fontSize=13.sp,lineHeight=18.sp)
                Text("Базовые статы показаны справа. Статусы, темперамент, перки, штаб и состав отряда меняют результат миссии.",color=MutedInk,fontSize=11.sp,lineHeight=16.sp)
                if(hero.statuses.isEmpty())Text("Медотсек: допущен к работе",color=Color(0xFF28695E),fontSize=12.sp)
                hero.statuses.forEach{status->
                   if(status==HeroStatus.FATIGUED)Text("Усталость: назначьте отдых во время смены.",color=Ink,fontSize=12.sp)
                   else TextButton(onClick={onCampaign{BaseEngine.treat(it,hero.id,status)}},enabled=!readOnly && c.cash>=250){Text((if(status==HeroStatus.INJURED)"Лечить травму" else "Снять стресс")+" / $250",color=Ink,fontSize=12.sp)}
                }
             }
          }
       }}
       val chart: @Composable (Modifier)->Unit={mod->PaperPanel("БАЗОВЫЕ ПОКАЗАТЕЛИ",mod){DualRadarChart(Stats.all(0.0),hero.stats,null,null,Modifier.fillMaxWidth().height(if(wide)160.dp else 215.dp),paper=true)}}
       if(wide)Row(horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.Top){identity(Modifier.weight(1.35f));details(Modifier.weight(1.05f));chart(Modifier.weight(1f))}
       else Column(verticalArrangement=Arrangement.spacedBy(8.dp)){identity(Modifier.fillMaxWidth());details(Modifier.fillMaxWidth());chart(Modifier.fillMaxWidth())}
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){
       c.roster.forEach{h->HeroFileCard(h,Modifier.width(if(wideLayout)72.dp else 84.dp).height(if(wideLayout)60.dp else 116.dp),h.id==hero.id){selected=h.id}}
    }
 }
}

@Composable fun HeroProfileDialog(c: CampaignState,heroId: String,onClose:()->Unit){
 androidx.compose.ui.window.Dialog(onDismissRequest=onClose,properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
    ImmersiveDialogChrome()
    Column(Modifier.fillMaxSize().opsBackdrop().safeDrawingPadding().padding(12.dp)){
       Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
          Text("ДОСЬЕ АГЕНТА / СМЕНА НА ПАУЗЕ",color=Paper,fontSize=11.sp)
          TextButton(onClick=onClose,modifier=Modifier.height(32.dp)){Text("ЗАКРЫТЬ",color=Paper)}
       }
       Column(Modifier.weight(1f).verticalScroll(rememberScrollState())){HeroDossier(c,onCampaign={},initialHeroId=heroId,readOnly=true)}
    }
 }
}
