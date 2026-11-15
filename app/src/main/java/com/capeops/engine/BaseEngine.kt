package com.capeops.engine
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
object BaseEngine {
 val prices=mapOf("tech" to 150,"media" to 150,"helicopters" to 100,"negotiator" to 200)
 fun treat(c: CampaignState,id: String,status: HeroStatus): CampaignState {
 if(status==HeroStatus.FATIGUED || c.cash<250 || c.roster.none{it.id==id && status in it.statuses})return c
 return c.copy(cash=c.cash-250,roster=c.roster.map{if(it.id==id)it.copy(stress=if(status==HeroStatus.STRESSED)0 else it.stress,statuses=it.statuses-status)else it})
 }
 fun active(c: CampaignState,id: String): CampaignState {
 val hero=c.roster.firstOrNull{it.id==id}?:return c
 if(id !in c.active && HeroStatus.INJURED in hero.statuses)return c
 return c.copy(active=if(id in c.active)c.active-id else if(c.active.size<5)c.active+id else c.active)
 }
 fun stat(c: CampaignState,id: String,axis: StatAxis)=c.copy(roster=c.roster.map{h->if(h.id==id && h.statPoints>0 && h.stats[axis]<10)h.copy(statPoints=h.statPoints-1,stats=Stats(h.stats.values.mapIndexed{i,v->if(i==axis.ordinal)(v+1).coerceAtMost(10.0)else v}))else h})
 fun perk(c: CampaignState,id: String,perk: String)=c.copy(roster=c.roster.map{h->if(h.id==id && h.perkPoints>0 && perk !in h.perks && SeedDatabase.perks.any{it.id==perk})h.copy(perkPoints=h.perkPoints-1,perks=h.perks+perk)else h})
 fun recruit(c: CampaignState,id: String): CampaignState {
 val h=SeedDatabase.heroes.find{it.id==id}?:return c
 if((h.rarity.ordinal>=Rarity.LEGENDARY.ordinal && c.reputation<120 && !c.eliteMarketUnlocked) || c.roster.size>=c.capacity || c.cash<h.hire || c.roster.any{it.id==id})return c
 return c.copy(cash=c.cash-h.hire,roster=c.roster+h.copy(deployment=DeploymentState.BENCHED))
 }
 fun expand(c: CampaignState): CampaignState {
 val price=if(c.capacity==6)1000 else 2000
 if(c.capacity>=15 || c.cash<price)return c
 return c.copy(cash=c.cash-price,capacity=if(c.capacity==6)9 else if(c.capacity==9)12 else 15)
 }
 fun unlock(c: CampaignState,key: String): CampaignState {
 val price=prices[key]?:return c;if(key in c.unlocks||c.alp<price)return c
 return c.copy(alp=c.alp-price,unlocks=c.unlocks+key)
 }
 fun hq(c: CampaignState,key: String)=if(key=="standard" || (key in setOf("tech","media") && key in c.unlocks))c.copy(hq=key)else c
 fun dispatcher(c: CampaignState,key: String)=if(key in c.unlocks && key in listOf("helicopters","negotiator"))c.copy(dispatcher=if(key in c.dispatcher)c.dispatcher-key else c.dispatcher+key)else c
}
