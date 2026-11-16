package com.capeops.ui
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import com.capeops.data.VoidLeague
import com.capeops.engine.*
import com.capeops.engine.model.*
fun bossMapState(s: ShiftState,c: CampaignState): ShiftState {
 val zone=BossFlow.current(c)
 if(zone in c.defeatedDistrictBosses)return s
 val marker=Mission((if(c.isDemo)DemoRules.boss(c)else VoidLeague.mission(zone,c.day)).copy(id="district_boss:${zone.name}",cityZone=zone),0.0,remaining=1.0)
 return s.copy(missions=s.missions+marker)
}
@Composable fun MapBossDialog(campaign: CampaignState,s: ShiftState,onClose:()->Unit,onFight:(CityZone)->Unit,onTeam:()->Unit){
 val c=campaign.copy(reputation=s.reputation);val zone=BossFlow.current(c);val boss=VoidLeague.get(zone)
 val activeJobs=s.missions.any{it.squad.isNotEmpty() && it.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.RETURNING,MissionState.STAGE2_WAIT)}
 val ready=s.heroes.count{it.id in c.active && HeroRules.deployable(it)}
 val reason=BossFlow.mapGate(c,s)
 AlertDialog(onDismissRequest=onClose,containerColor=Panel,title={Text(boss.villain.name,color=Paper)},text={Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
  BossPortrait(boss.villain.id,boss.villain.name,DistrictBossEngine.portraitRevealed(c,zone),Modifier.fillMaxWidth().height(160.dp))
  Text(if(c.isDemo)"Учебный босс · одна фаза · доступен с третьего дня" else  if("bosses" in c.cheatUnlocks)"Бой за ${zone.title} · открыт читом" else "Бой за ${zone.title} · ${BossFlow.requiredRep(c,zone)} REP",color=Cyan)
  Text(if(c.isDemo)"Соберите трёх или четырёх героев. Электричество Вольта подавляет ауру босса." else  if(BossFlow.enraged(c))"Босс в ярости. Обычных вызовов не будет до поединка." else "Когда репутации достаточно, босс вызывает команду. Если отложить бой на день после подготовки пятёрки, он придёт в ярость.",color=PaperDark)
  Text(reason?:"Все пятеро готовы. Можно принять вызов.",color=if(reason==null)Green else Amber)
 }},confirmButton={Button(onClick={onFight(zone)},enabled=reason==null,shape=RoundedCornerShape(12.dp)){Text(if(c.isDemo)"ПРИНЯТЬ ВЫЗОВ · ${c.active.size}" else "ПРИНЯТЬ ВЫЗОВ · 5/5")}},dismissButton={TextButton(onClick=if(c.active.size!=5)onTeam else onClose){Text(if(c.active.size!=5)"СОБРАТЬ КОМАНДУ" else "ЗАКРЫТЬ")}})
}
