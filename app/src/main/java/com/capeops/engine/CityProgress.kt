package com.capeops.engine
import com.capeops.engine.model.*
object CityProgress {
 fun unlocked(reputation: Int)=CityZone.entries.filter{it.requiredRep<=reputation.coerceAtLeast(0)}
 fun peak(c: CampaignState)=maxOf(c.cityReputation,c.reputation,0)
 fun peak(s: ShiftState)=maxOf(s.cityReputation,s.reputation,0)
 fun queueLimit(s: ShiftState)=if(peak(s)>=150)4 else 3
 fun assign(missions: List<Mission>,reputation: Int): List<Mission> {
    val zones=unlocked(reputation)
    return missions.map{m->val source=m.config.sourceDistrict?:m.config.district;val preferred=zones.filter{it.district==source};val pool=preferred.ifEmpty{zones};val zone=pool[Math.floorMod(m.config.id.hashCode(),pool.size)]
       m.copy(config=m.config.copy(cityZone=zone,district=zone.district,sourceDistrict=source))}
 }
}
