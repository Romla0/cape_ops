package com.capeops.ui
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import com.capeops.engine.*
import com.capeops.engine.model.*

fun DiceOutcome.label()=when(this){
 DiceOutcome.CRITICAL_SUCCESS->"КРИТИЧЕСКИЙ УСПЕХ"
 DiceOutcome.SUCCESS->"УСПЕХ"
 DiceOutcome.PARTIAL_SUCCESS->"ЧАСТИЧНЫЙ УСПЕХ"
 DiceOutcome.FAILURE->"ПРОВАЛ"
 DiceOutcome.CRITICAL_FAILURE->"КРИТИЧЕСКИЙ ПРОВАЛ"
}
/** Event-specific feedback; the deterministic preview and confirmation resolve the same saved check. */
@Composable fun DiceRollDialog(s: ShiftState,onReroll:()->Unit,onAccept:()->Unit){
 val check=s.pendingDice?:return
 var revealed by remember(check){mutableStateOf(!s.isDemo || check.automatic)}
 var rollingFace by remember(check){mutableIntStateOf(1)}
 LaunchedEffect(check){if(!revealed){repeat(12){rollingFace=1+(it*7+check.face)%20;kotlinx.coroutines.delay(85)};rollingFace=check.face;revealed=true}}
 val mission=s.missions.firstOrNull{it.config.id==check.missionId}?:return
 val outcome=DiceMath.result(check)
 val success=outcome in setOf(DiceOutcome.SUCCESS,DiceOutcome.CRITICAL_SUCCESS)
 val partial=outcome==DiceOutcome.PARTIAL_SUCCESS
 val presentation=OutcomePresentation.of(mission,outcome,check.choiceIndex!=null)
 val color=if(success)Green else if(partial)Amber else Red
 val preview=remember(s){ShiftSimulator.resolveDice(s)}
 val event=preview.events.drop(s.events.size).lastOrNull()
 val crew=s.heroes.filter{it.id in mission.squad}
 val actor=if(crew.size==1)crew[0].name else "Отряд"
 val female=crew.size==1 && crew[0].id in setOf("hero_siren_nova","hero_cryo_valkyrie")
 val dilemma=check.choiceIndex?.let{(mission.dilemma?:com.capeops.data.SeedDatabase.legacyDilemma(mission.config.id))}
 // A dilemma roll only resolves the selected approach. It must not announce the
 // final mission result: the operation can still succeed after a failed choice.
 val actorLine=if(dilemma!=null)when{partial->"План сработал частично";success->"План сработал";else->"План не сработал"}
 else when{partial->"$actor выполнил${if(female)"а" else ""} часть задания";success->"$actor справил${if(female)"ась" else "ся"} с заданием";else->"$actor не справил${if(female)"ась" else "ся"} с заданием"}
 Dialog(onDismissRequest={},properties=DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
  ImmersiveDialogChrome()
  BoxWithConstraints(Modifier.fillMaxSize().padding(18.dp),contentAlignment=Alignment.Center){
   Column(Modifier.widthIn(max=520.dp).fillMaxWidth().heightIn(max=maxHeight*.9f).background(Panel,androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    Column(Modifier.weight(1f,fill=false).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
    if(s.isDemo && !check.automatic)Box(Modifier.fillMaxWidth().height(82.dp),contentAlignment=Alignment.Center){Text(if(revealed)"d20 · ${check.face}"else"d20 · $rollingFace",color=if(revealed)Cyan else Amber,fontSize=34.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.Bold)}
    val art=eventArtResource(mission,outcome,dilemma?.id)
    if(art!=0)Image(gameArtPainter(art),mission.config.title,Modifier.fillMaxWidth().aspectRatio(1024f/572f),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
    else MissionSceneBanner(mission,Modifier.height(180.dp),squad=crew)
    Text(dilemma?.title?:ShiftSimulator.config(mission).title,color=Paper,fontSize=23.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.Bold)
    Text(actorLine,color=color,fontSize=17.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.Bold)
    Text(if(dilemma!=null)when{success->"Выбранный план сработал. Команда продолжает операцию.";partial->"План помог лишь частично. Дальше потребуется больше осторожности.";else->"Выбранный план не сработал. Положение команды осложнилось."}else com.capeops.data.EventStories.description(mission,outcome),color=PaperDark,fontSize=15.sp,lineHeight=22.sp)
    mission.config.intelTarget?.let{target->val before=s.bossIntel[target]?:0;val after=preview.bossIntel[target]?:0;Text(if(after>before)"Получен фрагмент досье: ${com.capeops.data.VoidLeague.get(target).villain.name} · $after/3" else "Разведданные не добыты. Новый шанс появится на следующих вызовах.",color=if(after>before)Cyan else PaperDark,fontSize=13.sp)}
    event?.injuredHeroId?.let{id->Text("Итог: ${s.heroes.firstOrNull{it.id==id}?.name?:"Герой"} получил травму; потребуется лечение.",color=PaperDark,fontSize=13.sp)}
    if(event!=null && (event.cashDelta!=0 || event.reputationDelta!=0))Text("${if(event.cashDelta>=0)"+" else ""}$${event.cashDelta}  ·  ${if(event.reputationDelta>=0)"+" else ""}${event.reputationDelta} REP",color=color,fontSize=14.sp)
    }
    Button(onClick=onAccept,enabled=revealed,modifier=Modifier.fillMaxWidth().heightIn(min=50.dp),shape=androidx.compose.foundation.shape.RoundedCornerShape(12.dp),colors=ButtonDefaults.buttonColors(containerColor=color,contentColor=Bg)){Text("ПОНЯТНО")}
   }
  }
 }
}
