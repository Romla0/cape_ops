package com.capeops.engine
import com.capeops.engine.model.*
object CityProgress {
 /** Legacy reputation eligibility; live access also checks a defeated boss. */
 fun unlocked(reputation: Int)=CityZone.entries.filter{it.requiredRep<=reputation.coerceAtLeast(0)}
 fun unlocked(reputation: Int,bosses: Set<CityZone>)=unlocked(reputation).filter{it==CityZone.FINANCIAL || CityZone.entries[it.ordinal-1] in bosses}
 fun unlocked(c: CampaignState)=unlocked(peak(c),c.defeatedDistrictBosses)
 fun unlocked(s: ShiftState)=if(s.rulesVersion<3)unlocked(peak(s))else unlocked(peak(s),s.defeatedDistrictBosses)
 fun peak(c: CampaignState)=maxOf(c.cityReputation,c.reputation,0)
 fun peak(s: ShiftState)=maxOf(s.cityReputation,s.reputation,0)
 fun queueLimit(s: ShiftState)=if(s.rulesVersion>=3)s.queueCapacity.coerceIn(2,4) else if(peak(s)>=150)4 else 3
 fun assign(missions: List<Mission>,reputation: Int,bosses: Set<CityZone>?=null,zoneOverride: CityZone?=null): List<Mission> {
    val zones=if(zoneOverride!=null)listOf(zoneOverride)else if(bosses==null)unlocked(reputation)else listOf(BossFlow.current(bosses))
    return missions.map{m->if(m.config.unlocksZone!=null)m else {
     val source=m.config.sourceDistrict?:m.config.district;val preferred=zones.filter{it.district==source};val pool=preferred.ifEmpty{zones};val zone=pool[Math.floorMod(m.config.id.hashCode(),pool.size)]
     m.copy(config=m.config.copy(cityZone=zone,district=zone.district,sourceDistrict=source))}}
 }
 fun migrate(c: CampaignState): CampaignState {
  if(c.territoryVersion>=1)return c
  val previous=CityZone.entries.filter{zone->val old=when(zone){CityZone.FINANCIAL->0;CityZone.GREENWICH,CityZone.CHINATOWN,CityZone.HELLS_KITCHEN->50;CityZone.MIDTOWN,CityZone.PARK->150;else->300};old<=peak(c) && zone!=CityZone.FINANCIAL}.toSet()
  return c.copy(territoryVersion=1,defeatedDistrictBosses=c.defeatedDistrictBosses+previous,cityReputation=maxOf(peak(c),previous.maxOfOrNull{it.requiredRep}?:0))
 }
}
