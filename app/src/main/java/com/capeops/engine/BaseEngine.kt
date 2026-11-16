package com.capeops.engine
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
object BaseEngine {
 fun recoveryDay(c: CampaignState,force: Boolean=false): CampaignState {
  if(c.roster.isEmpty() || (!force && c.roster.any{HeroStatus.INJURED !in it.statuses}) || c.roster.none{HeroStatus.INJURED in it.statuses})return c
  return c.copy(day=c.day+1,roster=c.roster.map{it.copy(statuses=it.statuses-HeroStatus.INJURED-HeroStatus.FATIGUED-HeroStatus.STRESSED,fatigue=0,stress=0,timer=0.0,deployment=DeploymentState.READY)},active=c.active.ifEmpty{c.roster.take(5).map{it.id}})
 }

 fun treatmentCost(c: CampaignState)=if(AgencyEngine.hqLevel(c)>=5)150 else 250
 val prices=mapOf("tech" to 150,"media" to 150,"helicopters" to 100,"negotiator" to 200)
 fun treat(c: CampaignState,id: String,status: HeroStatus): CampaignState {
 if(status==HeroStatus.FATIGUED || c.cash<treatmentCost(c) || c.roster.none{it.id==id && status in it.statuses})return c
 return c.copy(cash=c.cash-treatmentCost(c),roster=c.roster.map{if(it.id==id)it.copy(stress=if(status==HeroStatus.STRESSED)0 else it.stress,statuses=it.statuses-status)else it})
 }
 fun active(c: CampaignState,id: String): CampaignState {
 val hero=c.roster.firstOrNull{it.id==id}?:return c
 if(id !in c.active && HeroStatus.INJURED in hero.statuses)return c
 return c.copy(active=if(id in c.active)c.active-id else if(c.active.size<5)c.active+id else c.active)
 }
 fun slots(c: CampaignState): List<String?> {
  val saved=c.formation.take(5)
  return if(saved.filterNotNull().toSet()==c.active.toSet() && saved.filterNotNull().size==c.active.size)(saved+List(5){null}).take(5)else (c.active.map{it as String?}+List(5){null}).take(5)
 }
 fun assignSlot(c: CampaignState,index: Int,id: String?): CampaignState {
  if(index !in 0..4)return c
  if(id!=null && c.roster.none{it.id==id && HeroStatus.INJURED !in it.statuses})return c
  val slots=slots(c).toMutableList();val from=if(id==null)-1 else slots.indexOf(id)
  if(from>=0){val old=slots[index];slots[index]=id;slots[from]=old}else slots[index]=id
  return c.copy(formation=slots,active=slots.filterNotNull())
 }
 fun swapSlots(c: CampaignState,a: Int,b: Int): CampaignState {
  if(a !in 0..4 || b !in 0..4)return c
  val slots=slots(c).toMutableList();val value=slots[a];slots[a]=slots[b];slots[b]=value
  return c.copy(formation=slots,active=slots.filterNotNull())
 }
 fun stat(c: CampaignState,id: String,axis: StatAxis)=c.copy(roster=c.roster.map{h->if(h.id==id && h.statPoints>0 && h.stats[axis]<10)h.copy(statPoints=h.statPoints-1,stats=Stats(h.stats.values.mapIndexed{i,v->if(i==axis.ordinal)(v+1).coerceAtMost(10.0)else v}))else h})
 fun perk(c: CampaignState,id: String,perk: String)=c.copy(roster=c.roster.map{h->if(h.id==id && h.perkPoints>0 && perk !in h.perks && SeedDatabase.perks.any{it.id==perk})h.copy(perkPoints=h.perkPoints-1,perks=h.perks+perk)else h})
 fun recruit(c: CampaignState,id: String): CampaignState {
 val h=DemoRules.heroPool(c).find{it.id==id}?:return c
 if((h.rarity.ordinal>=Rarity.LEGENDARY.ordinal && c.reputation<120 && !c.eliteMarketUnlocked) || c.roster.size>=c.capacity || c.cash<h.hire || c.roster.any{it.id==id})return c
 val hired=c.copy(cash=c.cash-h.hire,roster=c.roster+h.copy(deployment=DeploymentState.BENCHED))
 val free=slots(hired).indexOfFirst{it==null}
 return if(free>=0)assignSlot(hired,free,h.id)else hired
 }
 fun expand(c: CampaignState): CampaignState {
 val price=if(c.capacity==6)1000 else 2000
 if(c.capacity>=AgencyEngine.capacityLimit(c) || c.capacity>=15 || c.cash<price)return c
 return c.copy(cash=c.cash-price,capacity=if(c.capacity==6)9 else if(c.capacity==9)12 else 15)
 }
 fun unlock(c: CampaignState,key: String): CampaignState {
 val price=prices[key]?:return c;if(key in c.unlocks||c.alp<price)return c
 return c.copy(alp=c.alp-price,unlocks=c.unlocks+key)
 }
 fun hq(c: CampaignState,key: String)=if(key=="standard" || (key in setOf("tech","media") && key in c.unlocks))c.copy(hq=key)else c
 fun dispatcher(c: CampaignState,key: String)=if(key in c.unlocks && key in listOf("helicopters","negotiator"))c.copy(dispatcher=if(key in c.dispatcher)c.dispatcher-key else c.dispatcher+key)else c
}
