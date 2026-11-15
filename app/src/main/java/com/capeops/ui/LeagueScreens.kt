package com.capeops.ui
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.capeops.*
import com.capeops.data.VoidLeague
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun DistrictsScreen(u: GameUi,vm: GameViewModel){
 val c=u.campaign
 Column(Modifier.fillMaxSize().opsBackdrop().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("ЛИГА ПУСТОТЫ",color=Paper,fontSize=22.sp,fontWeight=FontWeight.Black);TextButton(onClick={vm.screen("menu")}){Text("НАЗАД")}}
  Text("Репутация + победа над боссом. В бой входят все пять героев. Каждый следующий район сложнее предыдущего.",color=PaperDark,fontSize=13.sp,lineHeight=19.sp)
  Text("После поражения: −15 REP и одна полная штрафная смена. За отдельный бой зарплата не списывается.",color=Amber,fontSize=12.sp,lineHeight=18.sp)
  VoidLeague.bosses.forEachIndexed{i,p->
   val cleared=p.zone in c.defeatedDistrictBosses
   val gate=DistrictBossEngine.gate(c,p.zone)
   Column(Modifier.fillMaxWidth().border(1.dp,if(cleared)Green else Frame,RoundedCornerShape(10.dp)).background(Panel,RoundedCornerShape(10.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
    Text("${i+1}. ${p.zone.title} • ${if(p.zone==CityZone.FINANCIAL)"СТАРТОВЫЙ" else "${p.zone.requiredRep} REP"}",color=if(cleared)Green else Cyan,fontSize=12.sp)
    Text(p.villain.name,color=Paper,fontSize=20.sp,fontWeight=FontWeight.Bold)
    Text(p.epithet,color=Amber,fontSize=12.sp)
    Text(p.combat,color=PaperDark,fontSize=12.sp,lineHeight=18.sp)
    Text("Контрсилы: "+p.villain.weaknessPowerTags.joinToString{it.label()},color=Cyan,fontSize=11.sp)
    when{
     cleared->Text("✓ БОСС ПОБЕЖДЁН • КОНТРОЛЬ АГЕНТСТВА",color=Green,fontSize=11.sp)
     u.shift!=null->Text("Бой доступен перед началом обычной смены. Сначала завершите текущий день и перейдите к следующему.",color=PaperDark,fontSize=11.sp,lineHeight=16.sp)
     gate!=null->Text("🔒 $gate",color=PaperDark,fontSize=12.sp,lineHeight=18.sp)
    }
    if(!cleared)Button(onClick={vm.challengeBoss(p.zone)},enabled=u.shift==null && gate==null,modifier=Modifier.fillMaxWidth()){Text("ПРОВЕРКА ПЯТЁРКИ • БОЙ")}
   }
  }
 }
}
@Composable fun BossBattleScreen(s: ShiftState,speed: Int,onSpeed:(Int)->Unit,onSignature:(String)->Unit,onContinue:()->Unit,onRetreat:()->Unit){
 val m=s.missions.single();val p=VoidLeague.get(m.config.unlocksZone!!)
 var retreat by remember{mutableStateOf(false)}
 LaunchedEffect(m.state,s.pendingDilemma,s.pendingDice){if(m.state==MissionState.STAGE2_WAIT && s.pendingDilemma==null && s.pendingDice==null)onContinue()}
 Column(Modifier.fillMaxSize().opsBackdrop().padding(14.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  Text("ЛИГА ПУСТОТЫ / ${p.zone.title.uppercase()}",color=Cyan,fontSize=11.sp)
  Text(p.villain.name,color=Paper,fontSize=28.sp,fontWeight=FontWeight.Black)
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
   Text("ЭТАП ${m.stage}/2 • ${clock(m.remaining)}",color=Amber,fontSize=14.sp)
   Row{TextButton(onClick={onSpeed(if(speed==0)1 else 0)}){Text(if(speed==0)"▶" else "Ⅱ")};TextButton(onClick={onSpeed(if(speed==2)1 else 2)}){Text(if(speed==2)"2×" else "1×")}}
  }
  Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
   Box(Modifier.fillMaxWidth().height(115.dp).background(Brush.radialGradient(listOf(Purple.copy(alpha=.4f),Panel)),RoundedCornerShape(16.dp)).border(1.dp,Frame,RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Text("◉",color=Purple,fontSize=48.sp);Text("${p.villain.name} • ПОРТРЕТ ГОТОВИТСЯ",color=PaperDark,fontSize=10.sp)}}
   Text(p.combat,color=Paper,fontSize=13.sp,lineHeight=19.sp)
   val squad=s.heroes.filter{it.id in m.squad}
   if(squad.isNotEmpty()){
    val cfg=ShiftSimulator.config(m);val f=DiceMath.forecast(squad,cfg,s.pairs,s.hq,m.dilemmaMod<0,s.day,s.mode)
    DualRadarChart(cfg.requirements,f.team,null,cfg.critical,Modifier.fillMaxWidth().height(160.dp),centerLabel="Нужно ${f.needed}+")
    Text("d20 ${if(f.modifier>=0)"+" else ""}${f.modifier} / DC ${f.dc} • ${f.percentText}%",color=Cyan,fontSize=13.sp)
   }
   SignatureControls(s,m,onSignature)
  }
  HeroDock5Slots(s.heroes,{},Modifier.fillMaxWidth().height(150.dp))
  TextButton(onClick={onSpeed(0);retreat=true},modifier=Modifier.fillMaxWidth()){Text("ОТСТУПИТЬ • ПОРАЖЕНИЕ",color=Red,fontSize=11.sp)}
 }
 if(retreat)AlertDialog(onDismissRequest={retreat=false},title={Text("Отступить?")},text={Text("Проверка команды будет проиграна: −15 REP и одна полная штрафная смена до повторной попытки.")},confirmButton={TextButton(onClick={retreat=false;onRetreat()}){Text("ОТСТУПИТЬ",color=Red)}},dismissButton={TextButton(onClick={retreat=false}){Text("ПРОДОЛЖИТЬ")}})
}
@Composable fun BossResultScreen(u: GameUi,vm: GameViewModel){
 val s=u.shift?:return;val p=VoidLeague.get(s.missions.single().config.unlocksZone!!);val win=DistrictBossEngine.won(s)
 Column(Modifier.fillMaxSize().opsBackdrop().padding(24.dp),verticalArrangement=Arrangement.spacedBy(18.dp),horizontalAlignment=Alignment.CenterHorizontally){
  Spacer(Modifier.height(22.dp));Text(if(win)"ПОБЕДА" else "ПРОВЕРКА НЕ ПРОЙДЕНА",color=if(win)Green else Red,fontSize=25.sp,fontWeight=FontWeight.Black)
  Text(p.villain.name,color=Paper,fontSize=23.sp)
  Text(if(win)"${p.zone.title}: босс побеждён. Район под контролем агентства." else "−15 REP. Повторный бой заблокирован до завершения одной полной штрафной смены. Досрочное закрытие не засчитывается.",color=PaperDark,fontSize=16.sp,lineHeight=23.sp)
  Text("Текущая репутация: ${u.campaign.reputation} REP",color=Cyan,fontSize=16.sp)
  s.heroes.filter{HeroStatus.INJURED in it.statuses}.forEach{Text("Травма: ${it.name}",color=Amber,fontSize=13.sp)}
  OutlinedButton(onClick={vm.screen("boss_journal")}){Text("РАЗБОР БОЯ")}
  Button(onClick=vm::leaveBossResult,modifier=Modifier.fillMaxWidth()){Text("В КОЛОДУ / ПОДГОТОВКА СМЕНЫ")}
 }
}
