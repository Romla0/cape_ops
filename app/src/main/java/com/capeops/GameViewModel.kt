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
 val screen: String="menu",val speed: Int=0,val open: String?=null,val market: List<String> = emptyList(),val marketSeed: Int=0,val marketNote: String="",val archiveDay: Int?=null,val archiveReturn: String="menu")
class GameViewModel(app: Application): AndroidViewModel(app){
 private val prefs=app.getSharedPreferences("cape_ops_v1",0)
 private val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
 private fun restore(): GameUi {
 var u=runCatching{prefs.getString("save",null)?.let{json.decodeFromString<GameUi>(it)}}.getOrNull()?:GameUi()
 u.shift?.takeIf{it.finished}?.let{u=u.copy(campaign=ArchiveMath.record(u.campaign,it))}
 u=u.copy(speed=0,open=null,campaign=u.campaign.copy(cityReputation=CityProgress.peak(u.campaign),roster=u.campaign.roster.map{HeroRules.upgrade(it)}),shift=u.shift?.let{s->if(s.finished)s else ShiftSimulator.evacuateInjured(s.copy(cityReputation=maxOf(CityProgress.peak(u.campaign),CityProgress.peak(s)),missions=if(s.missions.any{it.config.cityZone==null})CityProgress.assign(s.missions,maxOf(CityProgress.peak(u.campaign),CityProgress.peak(s)))else s.missions,heroes=s.heroes.map{HeroRules.upgrade(it)}))})
 if(u.screen in setOf("archive_report","archive_journal") && u.campaign.archive.none{it.day==u.archiveDay})u=u.copy(screen="archive",archiveDay=null)
 return u
 }
 private val _ui=MutableStateFlow(restore())
 private val saves=Channel<GameUi>(Channel.CONFLATED)
 val ui: StateFlow<GameUi> = _ui.asStateFlow()
 init{viewModelScope.launch(Dispatchers.Default){for(snapshot in saves)prefs.edit().putString("save",json.encodeToString(snapshot)).apply()}
 viewModelScope.launch{var counter=0;while(isActive){delay(100);val u=_ui.value;val s=u.shift
 if(u.screen=="shift" && u.speed>0 && u.open==null && s!=null && s.pendingDilemma==null && !s.finished){val next=ShiftSimulator.tick(s,.1*u.speed);_ui.value=u.copy(shift=next);if(next.finished){_ui.value=u.copy(shift=next,campaign=CampaignEngine.evening(u.campaign,next),screen="evening",speed=0);save()}}
 if(++counter%10==0)save()
 }}}
 private fun save(){saves.trySend(_ui.value)}
 private fun set(f:(GameUi)->GameUi){_ui.value=f(_ui.value);save()}
 fun campaign(f:(CampaignState)->CampaignState)=set{it.copy(campaign=f(it.campaign))}
 fun screen(name: String)=set{it.copy(screen=name,speed=0)}
 fun pause()=set{it.copy(speed=0)}
 fun speed(v: Int)=set{it.copy(speed=v.coerceIn(0,2))}
 fun newGame(mode: Mode,dev: Boolean=false)=set{u->if(mode==Mode.ENDLESS && "endless" !in u.campaign.unlocks && !dev)u else u.copy(campaign=CampaignEngine.initial().copy(mode=mode,alp=u.campaign.alp,unlocks=u.campaign.unlocks,hq=u.campaign.hq,dispatcher=u.campaign.dispatcher),shift=null,screen="morning",speed=0,market=emptyList(),marketNote="",archiveDay=null,archiveReturn="menu")}
 fun finishDay()=set{u->u.shift?.takeIf{!it.finished}?.let{s->val closed=ShiftSimulator.endEarly(s);u.copy(shift=closed,campaign=CampaignEngine.evening(u.campaign,closed),screen="evening",speed=0,open=null)}?:u}
 fun begin()=set{u->if(u.campaign.active.size!=5)u else u.copy(shift=ShiftSimulator.start(u.campaign),screen="shift",speed=1,open=null)}
 fun next()=set{u->
 if(u.screen!="evening" || u.shift?.finished!=true || u.campaign.outcome!=Outcome.PLAYING)u
 else u.copy(campaign=CampaignEngine.next(ArchiveMath.record(u.campaign,u.shift)),screen="morning",shift=null,market=emptyList(),marketNote="")
 }
 fun open(id: String)=set{u->if(u.shift?.missions?.any{it.config.id==id && MissionMath.visible(it,u.shift.elapsed)}==true)u.copy(open=id)else u}
 fun close()=set{it.copy(open=null)}
 fun dispatch(ids: List<String>)=set{u->u.shift?.let{s->u.open?.let{id->u.copy(shift=ShiftSimulator.dispatch(s,id,ids),open=null)}}?:u}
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
