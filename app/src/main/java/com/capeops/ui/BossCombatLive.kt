package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*
@Composable fun BossCombatLive(s: ShiftState,m: Mission){
 val zone=m.config.unlocksZone?:return
 val boss=com.capeops.data.VoidLeague.get(zone)
 val crew=s.heroes.filter{it.id in m.squad}
 val cfg=ShiftSimulator.config(m)
 val elapsed=(cfg.execution-m.remaining).coerceAtLeast(0.0)
 val beat=(elapsed/2.4).toInt().coerceIn(0,7)
 val shake by animateFloatAsState(if(beat%2==0)0f else 3f,tween(180),label="combat impact")
 val responses=listOf("Дроны прочёсывают арену. Отряд меняет позиции.","Цепь срывает укрытие. Герои расходятся по флангам.","Отражения скрывают цель. Команда сверяет ориентиры.","Удар раскаляет площадку. Отряд отходит от огня.","Защитные протоколы меняются. Герои ищут обход.","Споры затягивают проход. Команда держит дистанцию.","Сигнал глушится. Отряд переходит на жесты.","Опора рушится. Герои прикрывают друг друга.","Нокс перекрывает путь. Отряд ищет брешь в защите.")
 val actions=listOf("давит с фланга, отвлекая противника","проверяет защиту короткой атакой","прикрывает напарников и меняет позицию","ищет уязвимый узел защиты","готовит следующий заход")
 val art=eventArtResource(m)
 Box(Modifier.fillMaxWidth().height(210.dp).background(Bg,RoundedCornerShape(14.dp))){
  if(art!=0)Image(gameArtPainter(art),boss.villain.name,Modifier.fillMaxSize().graphicsLayer{translationX=shake},contentScale=androidx.compose.ui.layout.ContentScale.Fit)
  else BossPortrait(boss.villain.id,boss.villain.name,true,Modifier.fillMaxSize().graphicsLayer{translationX=shake})
  Text(if(m.stage==1)"ПРОРЫВ ОБОРОНЫ" else "НОВАЯ ФАЗА · ПОСЛЕДНИЙ РУБЕЖ",color=Paper,fontSize=12.sp,fontWeight=FontWeight.Bold,modifier=Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Bg.copy(alpha=.86f)).padding(10.dp))
 }
 LinearProgressIndicator(progress={(elapsed/cfg.execution).toFloat().coerceIn(0f,1f)},color=if(m.stage==2)Amber else Cyan,trackColor=Bg,modifier=Modifier.fillMaxWidth().height(4.dp))
 Text("ХОД СХВАТКИ",color=PaperDark,fontSize=11.sp,fontWeight=FontWeight.Bold)
 Column(Modifier.fillMaxWidth().background(Bg,RoundedCornerShape(12.dp)).padding(12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  ((beat-2).coerceAtLeast(0)..beat).forEach{i->
   val text=if(i%3==2)responses[zone.ordinal]else if(crew.isEmpty())"Команда удерживает позиции." else  "${crew[i%crew.size].name} ${actions[(i+m.stage-1)%actions.size]}."
   Text(text,color=if(i==beat)Paper else PaperDark.copy(alpha=.7f),fontSize=14.sp,lineHeight=19.sp,fontWeight=if(i==beat)FontWeight.Bold else FontWeight.Normal)
  }
 }
}
