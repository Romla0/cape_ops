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
 var u=runCatching{prefs.getString("save",null)?.let{json.decodeFromString<GameUi>(it)}}.getOrNull()?:GameUi()
 if(!u.bossFight)u.shift?.takeIf{it.finished}?.let{u=u.copy(campaign=ArchiveMath.record(u.campaign,it))}
 val c=DistrictBalance.migrate(CityProgress.migrate(u.campaign)).let{DistrictBossEngine.discover(it.copy(roster=it.roster.map{hero->HeroRules.upgrade(hero)}))}
 val shift=u.shift?.let{s->if(s.finished)s else {
  val updated=ShiftSimulator.evacuateInjured(s.copy(rulesVersion=3,economyVersion=1,day=c.day,mode=c.mode,defeatedDistrictBosses=s.defeatedDistrictBosses+c.defeatedDistrictBosses,cityReputation=maxOf(CityProgress.peak(c),CityProgress.peak(s)),
   missions=if(s.missions.any{it.config.cityZone==null})CityProgress.assign(s.missions,maxOf(CityProgress.peak(c),CityProgress.peak(s)),c.defeatedDistrictBosses)else s.missions,heroes=s.heroes.map{h->val upgraded=HeroRules.upgrade(h);if(u.campaign.balanceVersion<1 && c.outcome==Outcome.PLAYING && CityProgress.unlocked(c).size==1)upgraded.copy(statuses=upgraded.statuses-HeroStatus.INJURED-HeroStatus.STRESSED,stress=0)else upgraded}))
  if(u.bossFight)updated else PacingDirector.migrate(updated,c)
 }}
 u=u.copy(speed=0,open=null,campaign=c,shift=shift)
 if(u.screen in setOf("archive_report","archive_journal") && c.archive.none{it.day==u.archiveDay})u=u.copy(screen="archive",archiveDay=null)
 return u
 }

 private val _ui=MutableStateFlow(restore())
 private val saves=Channel<GameUi>(Channel.CONFLATED)
 val ui: StateFlow<GameUi> = _ui.asStateFlow()
 init{viewModelScope.launch(Dispatchers.Default){for(snapshot in saves)prefs.edit().putString("save",json.encodeToString(snapshot)).apply()}
 viewModelScope.launch{var counter=0;while(isActive){delay(100);val u=_ui.value;val s=u.shift
 if(u.screen in setOf("shift","boss") && u.speed>0 && u.open==null && s!=null && s.pendingDilemma==null && s.pendingDice==null && s.assistantNotice==null && !s.finished){val next=ShiftSimulator.tick(s,.1*u.speed);_ui.value=u.copy(shift=next);if(next.finished){_ui.value=if(u.bossFight)u.copy(shift=next,campaign=DistrictBossEngine.settle(u.campaign,next),screen="boss_result",speed=0)else u.copy(shift=next,campaign=CampaignEngine.evening(u.campaign,next),screen="evening",speed=0);save()}}
 if(++counter%10==0)save()
 }}}
 private fun save(){saves.trySend(_ui.value)}
 private fun set(f:(GameUi)->GameUi){val next=f(_ui.value);_ui.value=next.copy(campaign=DistrictBossEngine.discover(next.campaign));save()}
 fun campaign(f:(CampaignState)->CampaignState)=set{it.copy(campaign=f(it.campaign))}
 fun screen(name: String)=set{it.copy(screen=name,speed=0)}
 fun pause()=set{it.copy(speed=0)}
 fun speed(v: Int)=set{it.copy(speed=v.coerceIn(0,2))}
 fun newGame(mode: Mode,dev: Boolean=false)=set{u->if(mode==Mode.ENDLESS && "endless" !in u.campaign.unlocks && !dev)u else u.copy(campaign=CampaignEngine.initial().copy(mode=mode,alp=u.campaign.alp,unlocks=u.campaign.unlocks,hq=u.campaign.hq,dispatcher=u.campaign.dispatcher,agencyLevels=u.campaign.agencyLevels,headquartersLevel=AgencyEngine.hqLevel(u.campaign)),bossFight=false,shift=null,screen="menu",speed=0,market=emptyList(),marketNote="",archiveDay=null,archiveReturn="menu")}
 fun playGame()=set{u->
  when{
   u.bossFight->u.copy(screen=if(u.shift?.finished==true)"boss_result" else "boss",speed=if(u.shift?.finished==true)0 else 1)
   u.campaign.outcome!=Outcome.PLAYING->u
   u.shift?.finished==false->u.copy(screen="shift",speed=1,open=null)
   else->{
    val c=if(u.shift?.finished==true)CampaignEngine.next(ArchiveMath.record(u.campaign,u.shift))else u.campaign
    if(c.active.size !in 1..5 || c.roster.none{it.id in c.active && HeroStatus.INJURED !in it.statuses})u.copy(campaign=c,shift=null,screen="morning",speed=0)
    else u.copy(campaign=c,shift=ShiftSimulator.start(c),screen="shift",speed=1,open=null,bossFight=false,market=emptyList(),marketNote="")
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
  if(u.shift?.finished==false || u.bossFight)u else {val c=if(u.shift?.finished==true)CampaignEngine.next(ArchiveMath.record(u.campaign,u.shift))else u.campaign;DistrictBossEngine.start(c,zone)?.let{s->u.copy(campaign=c,shift=s,bossFight=true,screen="boss",speed=1,open=null)}?:u}
 }
 fun continueBoss()=set{u->u.shift?.takeIf{u.bossFight}?.let{s->u.copy(shift=ShiftSimulator.dispatch(s,s.missions.single().config.id,emptyList()))}?:u}
 fun leaveBossResult()=set{u->if(u.screen=="boss_result")u.copy(shift=null,bossFight=false,screen="morning",speed=0)else u}
 fun retreatBoss()=set{u->u.shift?.takeIf{u.bossFight && !it.finished}?.let{s->val ended=ShiftSimulator.endEarly(s);u.copy(shift=ended,campaign=DistrictBossEngine.settle(u.campaign,ended),screen="boss_result",speed=0,open=null)}?:u}
 fun finishDay()=set{u->u.shift?.takeIf{!it.finished}?.let{s->val closed=ShiftSimulator.endEarly(s);u.copy(shift=closed,campaign=CampaignEngine.evening(u.campaign,closed),screen="evening",speed=0,open=null)}?:u}
 fun begin()=set{u->if(u.campaign.active.size !in 1..5)u else u.copy(shift=ShiftSimulator.start(u.campaign),screen="shift",speed=1,open=null)}
 fun next()=set{u->
 if(u.screen!="evening" || u.shift?.finished!=true || u.campaign.outcome!=Outcome.PLAYING)u
 else u.copy(campaign=CampaignEngine.next(ArchiveMath.record(u.campaign,u.shift)),screen="morning",shift=null,market=emptyList(),marketNote="")
 }
 fun open(id: String)=set{u->if(u.shift?.missions?.any{it.config.id==id && MissionMath.visible(it,u.shift.elapsed)}==true)u.copy(open=id)else u}
 fun rerollDice()=set{u->u.copy(shift=u.shift?.let{ShiftSimulator.rerollDice(it)})}
 fun acceptDice()=set{u->u.copy(shift=u.shift?.let{ShiftSimulator.resolveDice(it)})}
 fun acknowledgeAssistant()=set{u->u.copy(shift=u.shift?.copy(assistantNotice=null))}
 fun close()=set{it.copy(open=null)}
 fun dispatch(ids: List<String>)=set{u->u.shift?.let{s->u.open?.let{id->ShiftSimulator.dispatch(s,id,ids).let{next->u.copy(shift=next,open=if(next.missions.first{it.config.id==id}.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING))null else id)}}}?:u}
 fun rest(id: String)=set{u->u.shift?.let{u.copy(shift=ShiftSimulator.rest(it,id))}?:u}
 fun choice(i: Int)=set{u->u.shift?.let{u.copy(shift=ShiftSimulator.choice(it,i))}?:u}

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
