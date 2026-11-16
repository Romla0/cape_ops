package com.capeops.engine
import com.capeops.data.VoidLeague
import com.capeops.engine.model.*

object DistrictBossEngine {
 const val LOSS_REPUTATION=15
 fun portraitRevealed(c: CampaignState,zone: CityZone)= (c.isDemo && c.day>=3 && zone==CityZone.FINANCIAL) || "bosses" in c.cheatUnlocks || zone in c.defeatedDistrictBosses || c.reputation>=BossFlow.requiredRep(c,zone)
 fun discover(c: CampaignState): CampaignState {
  val updated=BossFlow.discover(c)
  val known=CityZone.entries.filter{portraitRevealed(c,it)}.toSet()+c.revealedBosses
  return updated.copy(revealedBosses=known)
 }

 fun previous(zone: CityZone)=CityZone.entries.getOrNull(zone.ordinal-1)
 fun gate(c: CampaignState,zone: CityZone): String?=if(c.isDemo)DemoRules.gate(c,zone)else when{
  zone in c.defeatedDistrictBosses->"Босс уже побеждён"
  (c.bossCooldowns[zone]?:0)>0->"Пройдите одну полную штрафную смену. Досрочное завершение не снимает блокировку."
  "bosses" !in c.cheatUnlocks && previous(zone)?.let{it !in c.defeatedDistrictBosses}==true->"Сначала освободите район «${previous(zone)!!.title}»"
  "bosses" !in c.cheatUnlocks && c.reputation<BossFlow.requiredRep(c,zone)->"Нужно ${BossFlow.requiredRep(c,zone)} REP. Сейчас ${c.reputation} REP."
  c.outcome!=Outcome.PLAYING->"Текущий контракт завершён"
  (c.active.size!=5 || c.active.distinct().size!=5)->"Выберите всех 5 героев в команде"
  c.roster.count{it.id in c.active}!=5->"Нужно нанять и выбрать пятерых героев"
  c.roster.any{it.id in c.active && HeroStatus.INJURED in it.statuses}->"Вылечите травмированных героев выбранной пятёрки"
  c.roster.any{it.id in c.active && HeroMissionRules.blocked(it.copy(deploymentsToday=0),VoidLeague.mission(zone,c.day))!=null}->"Слабость одного из выбранных героев несовместима с условиями этого босса. Откройте описание и замените героя."
  else->null
 }
 fun start(c: CampaignState,zone: CityZone): ShiftState? {
  if(gate(c,zone)!=null)return null
  val original=if(c.isDemo)DemoRules.boss(c)else VoidLeague.mission(zone,c.day)
  val config=original.copy(cash=200+zone.ordinal*50)
  val heroes=c.active.map{id->c.roster.first{it.id==id}.copy(deployment=DeploymentState.EXECUTING,timer=config.execution,statuses=c.roster.first{it.id==id}.statuses-HeroStatus.FATIGUED,fatigue=0,signatureUsed=false,signatureUses=0,consecutive=0,deploymentsToday=1)}
  return ShiftState(heroes,listOf(Mission(config,0.0,MissionState.EXECUTING,remaining=config.execution,squad=heroes.map{it.id},dilemmaChecked=!c.isDemo,dilemma=if(c.isDemo)DemoRules.statDilemma else null)),
   isBossEncounter=true,rulesVersion=3,day=c.day,mode=c.mode,pacingVersion=1,duration=90.0,intakeEndsAt=0.0,
   cash=c.cash,reputation=c.reputation,safety=c.safety,opening=ShiftOpening(c.cash,c.reputation,c.safety),pairs=c.pairs,
   random=c.day*1999L+zone.ordinal*101L,interceptionUsed=true,defeatedDistrictBosses=c.defeatedDistrictBosses,
   inspiration=DiceMath.configuration.inspirationCharges+c.inspirationBonus,hq=if(AgencyEngine.levels(c).isNotEmpty())"standard" else c.hq,dispatcher=if(AgencyEngine.levels(c).isNotEmpty())c.dispatcher-setOf("helicopters","negotiator")else c.dispatcher,agencyLevels=AgencyEngine.levels(c),bossIntel=c.bossIntel,bossRepTargets=c.bossRepTargets,cheatUnlocks=c.cheatUnlocks,cheatZone=c.cheatZone,isDemo=c.isDemo,encounterId="raid_${c.day}_${zone.name}_${c.bossHistory.size+1}")
 }
 fun won(s: ShiftState)=s.isBossEncounter && s.finished && s.successes==1 && s.partials==0
 fun settle(c: CampaignState,s: ShiftState): CampaignState {
  require(s.finished && s.isBossEncounter)
  val zone=s.missions.single().config.unlocksZone?:return c
  if(c.bossHistory.any{if(s.encounterId.isNotEmpty())it.encounterId==s.encounterId else it.day==s.day && it.missions.firstOrNull()?.config?.id==s.missions[0].config.id})return c
  if(s.retreated || s.practice)return c.copy(bossHistory=(c.bossHistory+s).takeLast(20),roster=c.roster.map{h->if(s.practice)h.copy(deployment=DeploymentState.READY,timer=0.0)else s.heroes.firstOrNull{it.id==h.id}?.copy(deployment=DeploymentState.READY,timer=0.0)?:h})
  val win=won(s)
  val rep=c.reputation+if(win)s.reputation-(s.opening?.reputation?:c.reputation)else -LOSS_REPUTATION
  val cash=c.cash+if(win)s.cash-(s.opening?.cash?:c.cash)else 0
  return c.copy(demoCompleted=c.demoCompleted || (c.isDemo && win),cash=cash,reputation=rep,cityReputation=maxOf(CityProgress.peak(c),rep),
   bossRepTargets=if(win)CityZone.entries.getOrNull(zone.ordinal+1)?.let{next->c.bossRepTargets+(next to maxOf(BossFlow.requiredRep(next),rep+100))}?:c.bossRepTargets else c.bossRepTargets,
   defeatedDistrictBosses=if(win)c.defeatedDistrictBosses+zone else c.defeatedDistrictBosses,
   bossCooldowns=if(win)c.bossCooldowns-zone else if(c.isDemo)c.bossCooldowns else c.bossCooldowns+(zone to 1),
   bossHistory=(c.bossHistory+s).takeLast(20),pairs=s.pairs,
   roster=c.roster.map{h->s.heroes.find{it.id==h.id}?.copy(deployment=if(HeroStatus.INJURED in s.heroes.first{it.id==h.id}.statuses)DeploymentState.BENCHED else DeploymentState.READY,timer=0.0)?:h})
 }
}
