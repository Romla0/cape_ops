package com.capeops
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.capeops.engine.*
import com.capeops.engine.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
@Serializable data class GameUi(val campaign: CampaignState=CampaignEngine.initial(),val shift: ShiftState?=null,
 val bossFight: Boolean=false,val screen: String="menu",val speed: Int=0,val open: String?=null,val market: List<String> = emptyList(),val marketSeed: Int=0,val marketNote: String="",val archiveDay: Int?=null,val archiveReturn: String="menu")
class GameViewModel(app: Application): AndroidViewModel(app){
 private var foreground=false
 fun foreground(active: Boolean){foreground=active}
 private val prefs=app.getSharedPreferences("cape_ops_v1",0)
 private val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
 private val diceSettings=runCatching{app.assets.open("dice_config.json").bufferedReader().use{json.decodeFromString<DiceConfigurationFile>(it.readText()).dice}}.getOrDefault(DiceConfiguration()).also{DiceMath.configure(it)}
 private fun restore(): GameUi {
 var u=runCatching{prefs.getString("save",null)?.let{json.decodeFromString<GameUi>(it)}}.getOrNull()?:GameUi(campaign=if(BuildConfig.IS_DEMO)DemoRules.initial(prefs.getBoolean("tutorial_completed",false))else CampaignEngine.initial())
 if(!BuildConfig.ENABLE_CHEATS)u=u.copy(campaign=u.campaign.copy(cheatUnlocks=emptySet(),cheatZone=null),shift=u.shift?.copy(cheatUnlocks=emptySet(),cheatZone=null))
 if(!u.bossFight)u.shift?.takeIf{it.finished}?.let{u=u.copy(campaign=ArchiveMath.record(u.campaign,it))}
 val c=MedicineEngine.normalize(CampaignEngine.continueAfterLegacyEarlyDefeat(DistrictBalance.migrate(CityProgress.migrate(u.campaign))).let{DistrictBossEngine.discover(it.copy(roster=it.roster.map{hero->HeroRules.upgrade(hero).let{h->if(it.isDemo && h.id=="hero_chronos_rex")h.copy(salary=40)else h}}))})
 val shift=u.shift?.let{s->if(s.finished)s else {
  val updated=ShiftSimulator.evacuateInjured(s.copy(headquartersLevel=AgencyEngine.hqLevel(c),isDemo=c.isDemo,rulesVersion=3,economyVersion=maxOf(s.economyVersion,1),day=c.day,mode=c.mode,defeatedDistrictBosses=s.defeatedDistrictBosses+c.defeatedDistrictBosses,cityReputation=maxOf(CityProgress.peak(c),CityProgress.peak(s)),
   missions=if(s.missions.any{it.config.cityZone==null})CityProgress.assign(s.missions,maxOf(CityProgress.peak(c),CityProgress.peak(s)),c.defeatedDistrictBosses)else s.missions,heroes=s.heroes.map{h->val upgraded=HeroRules.upgrade(h).let{hero->if(c.isDemo && hero.id=="hero_chronos_rex")hero.copy(salary=40)else hero};if(u.campaign.balanceVersion<1 && c.outcome==Outcome.PLAYING && CityProgress.unlocked(c).size==1)upgraded.copy(statuses=upgraded.statuses-HeroStatus.INJURED-HeroStatus.STRESSED,stress=0)else upgraded}))
  if(u.bossFight)updated else PacingDirector.migrate(updated,c)
 }}
 u=u.copy(speed=if(shift?.finished==false)2 else 0,open=null,campaign=c,shift=shift)
 if(u.screen in setOf("archive_report","archive_journal") && c.archive.none{it.day==u.archiveDay})u=u.copy(screen="archive",archiveDay=null)
 return u
 }

 private val _ui=MutableStateFlow(restore())
 private val saves=Channel<GameUi>(Channel.CONFLATED)
 val ui: StateFlow<GameUi> = _ui.asStateFlow()
 init{viewModelScope.launch(Dispatchers.Default){for(snapshot in saves)prefs.edit().putString("save",json.encodeToString(snapshot)).apply()}
 viewModelScope.launch{var counter=0;while(isActive){delay(100);val u=_ui.value;val s=u.shift
 if(foreground && u.speed>0 && (u.open==null || u.open=="district_boss") && s!=null && s.pendingDilemma==null && s.pendingDice==null && s.assistantNotice==null && !s.finished){val next=ShiftSimulator.autoContinueStages(ShiftSimulator.tick(ShiftSimulator.autoContinueStages(s),.1*u.speed));_ui.value=u.copy(shift=next);if(next.finished){_ui.value=if(u.bossFight)u.copy(shift=next,campaign=DistrictBossEngine.settle(u.campaign,next),screen="boss_result",speed=0)else u.copy(shift=next,campaign=CampaignEngine.evening(u.campaign,next),screen="evening",speed=0);save()}}
 if(++counter%10==0)save()
 }}}
 private fun save(){if(_ui.value.campaign.tutorialCompleted)prefs.edit().putBoolean("tutorial_completed",true).apply();saves.trySend(_ui.value)}
 private fun set(f:(GameUi)->GameUi){val next=f(_ui.value);val campaign=next.campaign.copy(bossIntel=BossIntel.merge(next.campaign.bossIntel,next.shift?.bossIntel?:emptyMap()));val liveRep=next.shift?.takeIf{!it.finished && !it.isBossEncounter}?.reputation?:campaign.reputation;val discovered=DistrictBossEngine.discover(campaign.copy(reputation=liveRep)).copy(reputation=campaign.reputation);_ui.value=next.copy(campaign=discovered,speed=if(next.shift?.finished==false)2 else 0);save()}
 fun campaign(f:(CampaignState)->CampaignState)=set{u->val next=f(u.campaign);u.copy(campaign=next,shift=if(u.shift?.awaitingBoss==true)u.shift.copy(cash=next.cash,heroes=next.active.mapNotNull{id->next.roster.firstOrNull{it.id==id}?.copy(deployment=if(HeroStatus.INJURED in next.roster.first{it.id==id}.statuses)DeploymentState.BENCHED else DeploymentState.READY,timer=0.0)})else u.shift)}
 fun cheatGrant(cash: Int=0,rep: Int=0){if(!BuildConfig.ENABLE_CHEATS)return;set{u->val (c,s)=CheatEngine.grant(u.campaign,u.shift,cash,rep);u.copy(campaign=c,shift=s)}}
 fun cheatUnlock(kind: String){if(!BuildConfig.ENABLE_CHEATS)return;set{u->val c=CheatEngine.unlock(u.campaign,kind);u.copy(campaign=c,shift=u.shift?.takeIf{!it.finished}?.copy(cheatUnlocks=c.cheatUnlocks)?:u.shift)}}
 fun cheatDistrict(zone: CityZone){if(!BuildConfig.ENABLE_CHEATS)return;set{u->if("districts" !in u.campaign.cheatUnlocks || u.shift?.finished==false)u else u.copy(campaign=u.campaign.copy(cheatZone=zone))}}
 fun screen(name: String)=set{it.copy(screen=name,speed=if(it.shift?.finished==false)2 else 0)}
 fun pause()=set{it.copy(speed=if(it.shift?.finished==false)2 else 0)}
 fun speed(v: Int)=set{it.copy(speed=if(it.screen in setOf("shift","boss"))2 else 0)}
 fun openMapBoss()=set{it.copy(open="district_boss",speed=2)}
 fun newGame(mode: Mode,dev: Boolean=false)=set{u->if(mode==Mode.ENDLESS && "endless" !in u.campaign.unlocks && !(dev && BuildConfig.ENABLE_CHEATS))u else u.copy(campaign=if(BuildConfig.IS_DEMO)DemoRules.initial(prefs.getBoolean("tutorial_completed",false))else CampaignEngine.initial().copy(mode=mode,unlocks=if(mode==Mode.ENDLESS)setOf("endless")else emptySet()),bossFight=false,shift=null,screen="menu",speed=0,market=emptyList(),marketNote="",archiveDay=null,archiveReturn="menu")}
 fun recoverTeam()=set{u->
  if((u.shift?.finished==false && u.shift.awaitingBoss!=true) || u.bossFight)u else {
   val c=if(u.shift?.finished==true)CampaignEngine.next(u.campaign)else u.campaign
   val recovered=BaseEngine.recoveryDay(c,force=BossFlow.enraged(c))
   if(recovered==c)u else u.copy(campaign=recovered,shift=null,screen="morning",speed=0,marketNote="День восстановления завершён. Команда снова готова; деньги и опыт сохранены.")
  }
 }
 fun playGame()=set{u->
  when{
   u.campaign.isDemo && u.campaign.demoCompleted->u.copy(screen="demo_end",speed=0)
   u.bossFight->u.copy(screen=if(u.shift?.finished==true)"boss_result" else "boss",speed=if(u.shift?.finished==true)0 else 2)
   u.campaign.outcome!=Outcome.PLAYING->u
   u.shift?.finished==false->u.copy(screen="shift",speed=2,open=null)
   else->{
    val c=if(u.shift?.finished==true)CampaignEngine.next(ArchiveMath.record(u.campaign,u.shift))else u.campaign
    if(c.active.size !in 1..5 || c.roster.none{it.id in c.active && HeroStatus.INJURED !in it.statuses})u.copy(campaign=c,shift=null,screen="morning",speed=0)
    else u.copy(campaign=c,shift=ShiftSimulator.start(c),screen="shift",speed=2,open=null,bossFight=false,market=emptyList(),marketNote="")
   }
  }
 }
 fun continueCampaign()=set{u->when{
  u.bossFight->u.copy(screen=if(u.shift?.finished==true)"boss_result" else "boss",speed=0)
  u.campaign.outcome!=Outcome.PLAYING->u.copy(screen="evening",speed=0)
  u.shift?.finished==false->u.copy(screen="shift",speed=0)
  u.shift?.finished==true->u.copy(campaign=CampaignEngine.next(ArchiveMath.record(u.campaign,u.shift)),shift=null,screen="morning",speed=0,market=emptyList(),marketNote="")
  else->u.copy(screen="morning",speed=0)
 }}
 fun challengeBoss(zone: CityZone)=set{u->
  val ordinary=u.shift?.takeIf{!u.bossFight && !it.finished}
  val busy=ordinary?.missions?.any{it.squad.isNotEmpty() && it.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.RETURNING,MissionState.STAGE2_WAIT)}==true
  val prepared=ordinary?.heroes?.count{it.id in u.campaign.active && HeroRules.deployable(it)}?:0
  if(u.screen!="shift" || ordinary==null || busy || prepared!=(if(u.campaign.isDemo)u.campaign.active.size else 5) || BossFlow.mapGate(u.campaign,ordinary)!=null)u else {
   val available=u.campaign.copy(reputation=ordinary.reputation)
   if(DistrictBossEngine.gate(available,zone)!=null)u else {
    val completed=ordinary.copy(finished=true,missions=ordinary.missions.filter{it.state!=MissionState.WAITING},endedEarly=false)
    val settled=if(ordinary.awaitingBoss)u.campaign else CampaignEngine.next(CampaignEngine.evening(u.campaign,completed))
    DistrictBossEngine.start(settled.copy(reputation=ordinary.reputation),zone)?.let{battle->u.copy(campaign=settled,shift=battle,bossFight=true,screen="boss",speed=2,open=null)}?:u
   }
  }
 }
 fun continueBoss()=set{u->u.shift?.takeIf{u.bossFight}?.let{s->u.copy(shift=ShiftSimulator.dispatch(s,s.missions.single().config.id,emptyList()))}?:u}
 fun readBossStory(zone: CityZone)=set{u->if(u.screen=="boss_result" && zone in u.campaign.defeatedDistrictBosses)u.copy(shift=null,bossFight=false,screen="districts",open="boss:${zone.name}",speed=0)else u}
 fun leaveBossResult()=set{u->if(u.screen=="boss_result")u.copy(shift=null,bossFight=false,screen="morning",speed=0)else u}
 fun retreatBoss()=set{u->u.shift?.takeIf{u.bossFight && !it.finished}?.let{s->
  val m=s.missions.single();val safe=m.stage==1 && m.remaining>=ShiftSimulator.config(m).execution*.5
  val ended=ShiftSimulator.endEarly(s).copy(retreated=safe)
  u.copy(shift=ended,campaign=DistrictBossEngine.settle(u.campaign,ended),screen="boss_result",speed=0,open=null)
 }?:u}
 fun practiceBoss(zone: CityZone)=set{u->
  val prepared=u.campaign.copy(defeatedDistrictBosses=u.campaign.defeatedDistrictBosses-zone,bossCooldowns=emptyMap(),reputation=maxOf(u.campaign.reputation,BossFlow.requiredRep(u.campaign,zone)))
  DistrictBossEngine.start(prepared,zone)?.let{s->val m=s.missions.single();u.copy(shift=s.copy(practice=true,missions=listOf(m.copy(config=m.config.copy(id="practice_${m.config.id}")))),bossFight=true,screen="boss",speed=2,open=null)}?:u
 }

 fun finishDay()=set{u->u.shift?.takeIf{!it.finished && !it.awaitingBoss}?.let{s->val closed=ShiftSimulator.endEarly(s);u.copy(shift=closed,campaign=CampaignEngine.evening(u.campaign,closed),screen="evening",speed=0,open=null)}?:u}
 fun begin()=set{u->if(u.campaign.active.size !in 1..5)u else u.copy(shift=ShiftSimulator.start(u.campaign),screen="shift",speed=2,open=null)}
 fun next()=set{u->
 if(u.screen!="evening" || u.shift?.finished!=true || u.campaign.outcome!=Outcome.PLAYING)u
 else u.copy(campaign=CampaignEngine.next(ArchiveMath.record(u.campaign,u.shift)),screen="morning",shift=null,market=emptyList(),marketNote="")
 }
 fun open(id: String)=set{u->if(id=="district_boss")return@set u.copy(open=id,speed=2);if(u.shift?.missions?.any{it.config.id==id && MissionMath.visible(it,u.shift.elapsed)}==true)u.copy(open=id)else u}
 fun rerollDice()=set{u->u.copy(shift=u.shift?.let{ShiftSimulator.rerollDice(it)})}
 fun acceptDice()=set{u->u.copy(shift=u.shift?.let{ShiftSimulator.autoContinueStages(ShiftSimulator.resolveDice(it))})}
 fun acknowledgeAssistant()=set{u->u.copy(shift=u.shift?.copy(assistantNotice=null,assistantArt=null))}
 fun close()=set{it.copy(open=null)}
 fun skipTutorial()=set{u->if(!u.campaign.isDemo || u.campaign.day!=0)u else u.copy(campaign=u.campaign.copy(day=1,tutorialCompleted=true),shift=null,open=null,screen="menu",speed=0)}
 fun dispatch(ids: List<String>)=set{u->u.shift?.let{s->u.open?.let{id->ShiftSimulator.dispatch(s,id,ids).let{next->u.copy(shift=next,open=if(next.assistantNotice!=null || next.missions.first{it.config.id==id}.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING))null else id)}}}?:u}
 fun healHero(id: String)=set{u->
  val live=u.shift?.takeIf{!it.finished}
  val h=live?.heroes?.firstOrNull{it.id==id}?:u.campaign.roster.firstOrNull{it.id==id}
  if(h==null || HeroStatus.INJURED !in h.statuses || h.deployment in setOf(DeploymentState.EN_ROUTE,DeploymentState.EXECUTING,DeploymentState.RETURNING))u else {
   val source=u.campaign.copy(cash=live?.cash?:u.campaign.cash,roster=u.campaign.roster.map{if(it.id==id)h else it})
   val healed=MedicineEngine.heal(source,id)
   if(healed==source)u else u.copy(campaign=healed,shift=if(live==null)u.shift else live.copy(cash=healed.cash,heroes=live.heroes.map{if(it.id==id)healed.roster.first{hero->hero.id==id}.copy(deployment=DeploymentState.READY)else it}))
  }
 }
 fun rest(id: String)=set{u->u.shift?.let{u.copy(shift=ShiftSimulator.rest(it,id))}?:u}
 fun choice(i: Int)=set{u->u.shift?.let{u.copy(shift=ShiftSimulator.autoContinueStages(ShiftSimulator.choice(it,i)))}?:u}

 fun signature(missionId: String,heroId: String)=set{u->u.shift?.let{u.copy(shift=SignatureEngine.activate(it,missionId,heroId))}?:u}
 fun elite()=set{u->val result=MarketEngine.elite(u.campaign,u.marketSeed);u.copy(campaign=result.campaign,market=if(result.offers.isEmpty())u.market else result.offers,marketSeed=result.seed,marketNote=result.note)}
 fun openArchive()=set{u->u.copy(screen="archive",speed=0,archiveDay=null,archiveReturn=if(u.screen in setOf("menu","morning","evening"))u.screen else "menu")}
 fun openArchived(day: Int)=set{u->if(u.campaign.archive.any{it.day==day})u.copy(screen="archive_report",archiveDay=day,speed=0)else u}
 fun archiveBack()=set{u->u.copy(screen=when(u.screen){"archive_journal"->"archive_report";"archive_report"->"archive";else->u.archiveReturn},speed=0)}

 fun market(reroll: Boolean=false,axis: StatAxis?=null)=set{u->
 val result=MarketEngine.refresh(u.campaign,u.market,u.marketSeed,reroll,axis)
 u.copy(campaign=result.campaign,market=result.offers,marketSeed=result.seed,marketNote=result.note)
 }
 fun recruit(id: String)=set{u->
 val result=MarketEngine.hire(u.campaign,u.market,u.marketSeed,id)
 u.copy(campaign=result.campaign,market=result.offers,marketSeed=result.seed,marketNote=result.note)
 }
}
