package com.capeops
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.capeops.engine.*
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
@Serializable data class GameUi(val campaign: CampaignState=CampaignEngine.initial(),val shift: ShiftState?=null,
 val screen: String="menu",val speed: Int=0,val open: String?=null,val market: List<String> = emptyList(),val marketSeed: Int=0)
class GameViewModel(app: Application): AndroidViewModel(app){
 private val prefs=app.getSharedPreferences("cape_ops_v1",0)
 private val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
 private val _ui=MutableStateFlow(runCatching{prefs.getString("save",null)?.let{json.decodeFromString<GameUi>(it)}?.copy(speed=0,open=null)}.getOrNull()?:GameUi())
 val ui: StateFlow<GameUi> = _ui.asStateFlow()
 init{viewModelScope.launch{var counter=0;while(isActive){delay(100);val u=_ui.value;val s=u.shift
 if(u.screen=="shift" && u.speed>0 && u.open==null && s!=null && s.pendingDilemma==null && !s.finished){val next=ShiftSimulator.tick(s,.1*u.speed);_ui.value=u.copy(shift=next);if(next.finished){_ui.value=u.copy(shift=next,campaign=CampaignEngine.evening(u.campaign,next),screen="evening",speed=0);save()}}
 if(++counter%10==0)save()
 }}}
 private fun save(){prefs.edit().putString("save",json.encodeToString(_ui.value)).apply()}
 private fun set(f:(GameUi)->GameUi){_ui.value=f(_ui.value);save()}
 fun campaign(f:(CampaignState)->CampaignState)=set{it.copy(campaign=f(it.campaign))}
 fun screen(name: String)=set{it.copy(screen=name,speed=0)}
 fun pause()=set{it.copy(speed=0)}
 fun speed(v: Int)=set{it.copy(speed=v.coerceIn(0,2))}
 fun newGame(mode: Mode,dev: Boolean=false)=set{u->if(mode==Mode.ENDLESS && "endless" !in u.campaign.unlocks && !dev)u else u.copy(campaign=CampaignEngine.initial().copy(mode=mode,alp=u.campaign.alp,unlocks=u.campaign.unlocks,hq=u.campaign.hq,dispatcher=u.campaign.dispatcher),shift=null,screen="morning",speed=0,market=emptyList())}
 fun begin()=set{u->if(u.campaign.active.size!=5)u else u.copy(shift=ShiftSimulator.start(u.campaign),screen="shift",speed=1,open=null)}
 fun next()=set{it.copy(campaign=CampaignEngine.next(it.campaign),screen="morning",shift=null,market=emptyList())}
 fun open(id: String)=set{u->if(u.shift?.missions?.any{it.config.id==id && it.state in listOf(MissionState.WAITING,MissionState.STAGE2_WAIT)}==true)u.copy(open=id)else u}
 fun close()=set{it.copy(open=null)}
 fun dispatch(ids: List<String>)=set{u->u.shift?.let{s->u.open?.let{id->u.copy(shift=ShiftSimulator.dispatch(s,id,ids),open=null)}}?:u}
 fun rest(id: String)=set{u->u.shift?.let{u.copy(shift=ShiftSimulator.rest(it,id))}?:u}
 fun choice(i: Int)=set{u->u.shift?.let{u.copy(shift=ShiftSimulator.choice(it,i))}?:u}
 fun market(reroll: Boolean=false,axis: StatAxis?=null)=set{u->val cost=if(axis!=null)300 else if(reroll)100 else 0
 if(u.campaign.cash<cost)u else {val seed=u.marketSeed+1;var options=SeedDatabase.heroes.filter{h->u.campaign.roster.none{it.id==h.id}};options=if(axis!=null)options.sortedByDescending{it.stats[axis]}else options.shuffled(kotlin.random.Random(seed));u.copy(campaign=u.campaign.copy(cash=u.campaign.cash-cost),market=options.take(3).map{it.id},marketSeed=seed)}}
}
