package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.data.VoidLeague
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun DistrictsScreen(u: GameUi,vm: GameViewModel){
 val c=u.campaign
 var selected by remember(u.open){mutableStateOf(runCatching{u.open?.takeIf{it.startsWith("boss:")}?.removePrefix("boss:")?.let{CityZone.valueOf(it)}}.getOrNull())}
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){TextButton(onClick={vm.screen("menu")},modifier=Modifier.size(48.dp)){Text("‹",fontSize=28.sp)};Text("ЛИГА ПУСТОТЫ",fontFamily=condensedFont(),color=Paper,fontSize=26.sp,fontWeight=FontWeight.Bold)}
  Text("Ищите на карте вызовы с жёлтой отметкой «УЛИКА». Успешная миссия даёт 1 фрагмент досье; после 3 фрагментов и нужной репутации босс вызывает команду на бой.",color=PaperDark,fontSize=13.sp,lineHeight=19.sp)
  SystemArtImage(if(CityZone.entries.any{DistrictBossEngine.portraitRevealed(c,it)})"villains" else "villains_dark","Лига Пустоты")
  (if(c.isDemo)VoidLeague.bosses.take(1)else VoidLeague.bosses).chunked(3).forEach{row->Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)){
   row.forEach{boss->val known=DistrictBossEngine.portraitRevealed(c,boss.zone);val won=boss.zone in c.defeatedDistrictBosses
    Column(Modifier.weight(1f).clickable{selected=boss.zone}.padding(vertical=8.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)){
     BossPortrait(boss.villain.id,boss.villain.name,known,Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape).border(2.dp,if(won)Green else if(known)Purple else Frame.copy(alpha=.35f),CircleShape),avatar=true)
     Text(boss.villain.name,color=Paper,fontFamily=condensedFont(),fontSize=14.sp,lineHeight=17.sp,maxLines=2,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
     Text(if(won)"✓ Побеждён" else "${BossIntel.count(c,boss.zone)}/3 · ${BossFlow.requiredRep(c,boss.zone)} REP",color=if(won)Green else PaperDark,fontSize=11.sp)
    }
   }
   repeat(3-row.size){Spacer(Modifier.weight(1f))}
  }}
 }
 selected?.let{zone->val boss=VoidLeague.get(zone);val known=DistrictBossEngine.portraitRevealed(c,zone);val won=zone in c.defeatedDistrictBosses
  val gate=if(u.shift?.finished==false)"Завершите текущую смену" else  DistrictBossEngine.gate(c,zone)
  androidx.compose.ui.window.Dialog(onDismissRequest={selected=null;vm.close()},properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false,decorFitsSystemWindows=false)){
   ImmersiveDialogChrome()
   Column(Modifier.fillMaxSize().opsBackdrop(frame=false).safeDrawingPadding().padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(boss.zone.title,color=Cyan,fontSize=15.sp,modifier=Modifier.weight(1f));IconButton(onClick={selected=null;vm.close()},modifier=Modifier.size(48.dp)){Text("×",color=Paper,fontSize=28.sp)}}
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
     BossPortrait(boss.villain.id,boss.villain.name,known,Modifier.fillMaxWidth().height(230.dp))
     Text(boss.villain.name,color=Paper,fontFamily=condensedFont(),fontSize=28.sp,fontWeight=FontWeight.Bold)
     Text(if(won)boss.epithet else "Досье Лиги Пустоты",color=Purple,fontSize=14.sp)
     if(!known)Text("Портрет и вызов открываются по репутации. Отметка босса всегда есть на карте его района.",color=PaperDark,fontSize=12.sp)
     Text("РАЗВЕДДАННЫЕ · ${BossIntel.count(c,zone)}/3",color=Cyan,fontSize=13.sp,fontWeight=FontWeight.Bold)
     BossIntel.clues(zone).forEachIndexed{i,clue->
      Surface(color=Panel,shape=RoundedCornerShape(10.dp)){
       Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
        Text("ФРАГМЕНТ ${i+1}",color=if(i<BossIntel.count(c,zone))Cyan else PaperDark,fontSize=10.sp)
        Text(if(i<BossIntel.count(c,zone))clue else "Предстоит узнать.",color=if(i<BossIntel.count(c,zone))Paper else PaperDark,fontSize=13.sp,lineHeight=19.sp)
       }
      }
     }
     Text("ПРЕДЫСТОРИЯ",color=Cyan,fontSize=11.sp);Text(if(won || "bosses" in c.cheatUnlocks)boss.origin else "Предстоит узнать. История раскроется после победы над противником.",color=Paper,fontSize=14.sp,lineHeight=21.sp)
     Text("ХАРАКТЕР",color=Cyan,fontSize=11.sp);Text(if(won || "bosses" in c.cheatUnlocks)boss.personality else "Предстоит узнать.",color=Paper,fontSize=14.sp,lineHeight=21.sp)
     if(known){Text("БОЕВОЙ ПРОФИЛЬ",color=Cyan,fontSize=11.sp);Text(boss.combat,color=Paper,fontSize=14.sp,lineHeight=21.sp);Text("Контрсилы: "+boss.villain.weaknessPowerTags.joinToString{it.label()},color=Cyan,fontSize=13.sp)}
     if(gate!=null && !won)Text(gate,color=Amber,fontSize=13.sp)
    }
    Text("Поединок начинается с отметки босса на карте района. Здесь — сведения о противнике.",color=Cyan,fontSize=13.sp,modifier=Modifier.fillMaxWidth().padding(12.dp))
   }
  }
 }
}
@Composable fun BossBattleScreen(s: ShiftState,speed: Int,onSpeed:(Int)->Unit,onSignature:(String)->Unit,onContinue:()->Unit,onRetreat:()->Unit){
 val m=s.missions.single();val p=VoidLeague.get(m.config.unlocksZone!!)
 var retreat by remember{mutableStateOf(false)}
 LaunchedEffect(m.state,s.pendingDilemma,s.pendingDice){if(m.state==MissionState.STAGE2_WAIT && s.pendingDilemma==null && s.pendingDice==null)onContinue()}
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  Text("ЛИГА ПУСТОТЫ / ${p.zone.title.uppercase()}",color=Cyan,fontSize=11.sp)
  Text(p.villain.name,color=Paper,fontSize=28.sp,fontWeight=FontWeight.Black)
  if(s.isDemo)Text("Аура: −0.5 Интеллекта. Электричество подавляет ауру.",color=Amber,fontSize=13.sp)
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   Text("ЭТАП ${m.stage}/${if(s.isDemo)1 else 2} • ${clock(m.remaining)}",color=Amber,fontSize=14.sp)
   Text("×2",color=Cyan,fontSize=16.sp)
  }
  Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
   BossCombatLive(s,m)
   SignatureControls(s,m,onSignature)
  }
  HeroDock5Slots(s.heroes,{},Modifier.fillMaxWidth().height(150.dp),agency=s.agencyLevels,slots=if(s.isDemo)4 else 5)
  TextButton(onClick={if(m.stage==1 && m.remaining>=ShiftSimulator.config(m).execution*.5)onRetreat()else{onSpeed(0);retreat=true}},modifier=Modifier.fillMaxWidth()){Text(if(m.stage==1 && m.remaining>=ShiftSimulator.config(m).execution*.5)"УЙТИ БЕЗ ПОТЕРЬ" else "ОТСТУПИТЬ",color=Red,fontSize=11.sp)}
 }
 if(retreat)AlertDialog(onDismissRequest={retreat=false},title={Text("Отступить?")},text={Text(if(m.stage==1 && m.remaining>=ShiftSimulator.config(m).execution*.5)"На раннем этапе отряд может уйти без травм и потери репутации." else "Бой будет проигран. При отступлении новых травм не будет.")},confirmButton={TextButton(onClick={retreat=false;onRetreat()}){Text("ОТСТУПИТЬ",color=Red)}},dismissButton={TextButton(onClick={retreat=false}){Text("ПРОДОЛЖИТЬ")}})
}
@Composable fun BossResultScreen(u: GameUi,vm: GameViewModel){
 if(u.campaign.isDemo && u.campaign.demoCompleted){DemoEndScreen(u,vm);return}
 val s=u.shift?:return;val p=VoidLeague.get(s.missions.single().config.unlocksZone!!);val win=DistrictBossEngine.won(s)
 Column(Modifier.fillMaxSize().opsBackdrop(frame=false).verticalScroll(rememberScrollState()).padding(24.dp),verticalArrangement=Arrangement.spacedBy(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Spacer(Modifier.height(22.dp));Text(if(win)"ПОБЕДА" else "ПРОВЕРКА НЕ ПРОЙДЕНА",color=if(win)Green else Red,fontSize=25.sp,fontWeight=FontWeight.Black)
  BossPortrait(p.villain.id,p.villain.name,true,Modifier.fillMaxWidth().height(160.dp))
  Text(p.villain.name,color=Paper,fontSize=23.sp)
  Text(if(s.retreated)"Отряд ушёл без потери репутации и новых травм."else if(s.practice)"Тренировочный бой: деньги, репутация и опыт не начисляются."else if(win)"${p.zone.title}: босс побеждён. Район под контролем агентства." else "−15 REP. Повторный бой заблокирован до завершения одной полной штрафной смены. Досрочное закрытие не засчитывается.",color=PaperDark,fontSize=16.sp,lineHeight=23.sp)
  s.heroes.filter{HeroStatus.INJURED in it.statuses}.forEach{Text("Травма: ${it.name}",color=Amber,fontSize=13.sp)}
  if(win)OutlinedButton(onClick={vm.readBossStory(p.zone)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("ДОСЬЕ РАСКРЫТО · ЧИТАТЬ ИСТОРИЮ")}
  OutlinedButton(onClick={vm.practiceBoss(p.zone)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("ПОВТОРИТЬ БОЙ · БЕЗ НАГРАД И ТРАВМ")}
  OutlinedButton(onClick={vm.screen("boss_journal")}){Text("РАЗБОР БОЯ")}
  Button(onClick=vm::leaveBossResult,modifier=Modifier.fillMaxWidth()){Text("К КОМАНДЕ · ПОДГОТОВКА СМЕНЫ")}
 }
}
