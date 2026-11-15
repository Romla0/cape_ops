package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.animation.core.animateFloat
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
 val pulse=androidx.compose.animation.core.rememberInfiniteTransition(label="upgrade points")
 val pointGlow by pulse.animateFloat(.6f,1f,androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(900),androidx.compose.animation.core.RepeatMode.Reverse),label="available point")
 val wideLayout=androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=660
 val hero=c.roster.firstOrNull{it.id==selected}?:c.roster.firstOrNull()?:return
 LaunchedEffect(hero.id){if(hero.statuses.isNotEmpty())tab=2}
 Column(Modifier.fillMaxWidth().border(2.dp,rarityColor(hero.rarity)).padding(8.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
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
             HeroPortraitPlate(hero,Modifier.width(if(wide)120.dp else 132.dp).height(if(wide)160.dp else 182.dp).clipToBounds().border(2.dp,rarityColor(hero.rarity)))
             Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Text(hero.name,color=Ink,fontSize=21.sp,lineHeight=23.sp,fontWeight=FontWeight.Black)
                Text("УРОВЕНЬ ${hero.level} / XP ${hero.xp}",color=MutedInk,fontSize=12.sp)
                Text(HeroRules.tag(hero)?.label()?:"ГЕРОЙ АГЕНТСТВА",color=Ink,fontSize=12.sp)
                Text("$${hero.salary} / ДЕНЬ",color=MutedInk,style=Numbers.copy(fontSize=12.sp))
                val active=hero.id in c.active
                OutlinedButton(onClick={onCampaign{BaseEngine.active(it,hero.id)}},enabled=!readOnly && (active || c.active.size<5),contentPadding=PaddingValues(6.dp)){
                   Text(if(HeroStatus.INJURED in hero.statuses)"МЕДОТСЕК" else if(active)"✓ НА СМЕНЕ" else "+ НА СМЕНУ",color=Ink,fontSize=12.sp)
                }
             }
          }
       }}
       val details: @Composable (Modifier)->Unit={mod->PaperPanel(listOf("РАЗВИТИЕ / ${hero.statPoints} ОЧКОВ","СИГНАТУРНАЯ СИЛА","ПРОФИЛЬ И СОСТОЯНИЕ")[tab],mod){
          when(tab){
             0->{
                StatAxis.entries.forEach{axis->Row(Modifier.fillMaxWidth().border(.5.dp,Frame).padding(start=8.dp),verticalAlignment=Alignment.CenterVertically){
                   Text(axis.label(),Modifier.weight(1f),color=Ink,fontSize=14.sp)
                   Text(decimal(hero.stats[axis]),color=Ink,style=Numbers.copy(fontSize=16.sp))
                   TextButton(onClick={onCampaign{BaseEngine.stat(it,hero.id,axis)}},enabled=!readOnly && hero.statPoints>0 && hero.stats[axis]<10,contentPadding=PaddingValues(0.dp),modifier=Modifier.size(if(wide)28.dp else 38.dp)){
                      Text("+",modifier=Modifier.background(if(!readOnly && hero.statPoints>0 && hero.stats[axis]<10)Amber.copy(alpha=pointGlow) else PaperDark).padding(horizontal=5.dp),color=if(!readOnly && hero.statPoints>0 && hero.stats[axis]<10)Ink else MutedInk,fontSize=20.sp)
                   }
                }}
                Text(if(readOnly)"Развитие доступно утром на базе. Очков: ${hero.statPoints}." else if(hero.statPoints==0)"Нет свободных очков. Новый уровень даёт очки развития." else "Очков развития: ${hero.statPoints}. Максимум стата — 10.",color=MutedInk,fontSize=10.sp,lineHeight=14.sp)
                if(!readOnly && hero.perkPoints>0){Text("ВЫБРАТЬ ПЕРК / ${hero.perkPoints}",color=Ink,fontSize=11.sp);SeedDatabase.perks.filter{it.id !in hero.perks}.forEach{perk->TextButton(onClick={onCampaign{BaseEngine.perk(it,hero.id,perk.id)}}){Text(perk.name,color=Ink,fontSize=11.sp)}}}
             }
             1->{
                HeroRules.signature(hero)?.let{power->Text(power.name,color=Ink,fontSize=19.sp,lineHeight=23.sp,fontWeight=FontWeight.Bold);Text(power.description,color=Ink,fontSize=13.sp,lineHeight=18.sp)}
                Text("ПРИМЕНЕНИЙ: ${HeroMissionRules.remaining(hero)}/${HeroMissionRules.maxUses(hero)} ЗА СМЕНУ",color=MutedInk,fontSize=12.sp)
                Text("Применяется в окне назначенной миссии. Усталость и ограничения указаны во вкладке «Инфо».",color=MutedInk,fontSize=11.sp,lineHeight=16.sp)
                HorizontalDivider(color=Frame)
                hero.perks.forEach{Text(perkLabel(it),color=Ink,fontSize=12.sp,lineHeight=16.sp)}
             }
             else->{
                Text("СТРЕСС: ${HeroMissionRules.stress(hero)}/3 • УСТАЛОСТЬ: ${hero.fatigue}% • Риск отказа ${(HeroMissionRules.refusal(hero)*100).toInt()}%",color=Ink,fontSize=13.sp)
                Text(hero.temperament.label(),color=Ink,fontSize=13.sp,lineHeight=18.sp)
                com.capeops.data.HeroStories.entries[hero.id]?.let{story->
                    Text("«${story.quote}»",color=Ink,fontSize=14.sp,lineHeight=20.sp,fontWeight=FontWeight.Bold)
                    Text("ПРЕДЫСТОРИЯ",color=MutedInk,fontSize=11.sp)
                    Text(story.origin,color=Ink,fontSize=14.sp,lineHeight=21.sp)
                    Text("ХАРАКТЕР",color=MutedInk,fontSize=11.sp)
                    Text(story.personality,color=Ink,fontSize=14.sp,lineHeight=21.sp)
                    Text("СИЛЬНЫЕ СТОРОНЫ",color=MutedInk,fontSize=11.sp)
                    Text(story.strength,color=Ink,fontSize=13.sp,lineHeight=19.sp)
                    Text("УЯЗВИМОСТИ",color=MutedInk,fontSize=11.sp)
                    Text(story.weakness,color=Ink,fontSize=13.sp,lineHeight=19.sp)
                }
                Text("Базовые статы показаны на радаре. Статусы, темперамент, перки, штаб и состав отряда меняют результат миссии.",color=MutedInk,fontSize=11.sp,lineHeight=16.sp)
                if(HeroStatus.INJURED in hero.statuses)Text("ТРЕБУЕТСЯ ЛЕЧЕНИЕ • Назначение на задания заблокировано",color=Color(0xFFAA3328),fontSize=14.sp,lineHeight=18.sp)
                if(hero.statuses.isEmpty())Text("Медотсек: допущен к работе",color=Color(0xFF28695E),fontSize=12.sp)
                hero.statuses.forEach{status->
                   if(status==HeroStatus.FATIGUED)Text("Усталость: назначьте отдых во время смены.",color=Ink,fontSize=12.sp)
                   else TextButton(onClick={onCampaign{BaseEngine.treat(it,hero.id,status)}},enabled=!readOnly && c.cash>=BaseEngine.treatmentCost(c)){Text((if(status==HeroStatus.INJURED)"Лечить травму" else "Снять стресс")+" / $${BaseEngine.treatmentCost(c)}",color=Ink,fontSize=12.sp)}
                }
             }
          }
       }}
       val chart: @Composable (Modifier)->Unit={mod->PaperPanel("БАЗОВЫЕ ПОКАЗАТЕЛИ",mod){DualRadarChart(Stats.all(0.0),hero.stats,null,null,Modifier.fillMaxWidth().height(if(wide)160.dp else 215.dp),paper=true)}}
       if(wide)Row(horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.Top){identity(Modifier.weight(1.35f));details(Modifier.weight(1.05f));chart(Modifier.weight(1f))}
       else Column(verticalArrangement=Arrangement.spacedBy(8.dp)){identity(Modifier.fillMaxWidth());details(Modifier.fillMaxWidth());chart(Modifier.fillMaxWidth())}
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){
       c.roster.forEach{h->HeroFileCard(h,Modifier.width(if(wideLayout)72.dp else 84.dp).height(if(wideLayout)86.dp else 126.dp),h.id==hero.id){selected=h.id}}
    }
 }
}

@Composable fun HeroProfileDialog(c: CampaignState,heroId: String,onClose:()->Unit){
 HeroCardDialog(c,heroId,onClose)
}
