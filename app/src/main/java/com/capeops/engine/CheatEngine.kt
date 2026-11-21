package com.capeops.engine
import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
/** Prototype helpers. Entry points are guarded by the compile-time ENABLE_CHEATS flag. */
object CheatEngine {
 private fun add(value: Int,amount: Int)=(value.toLong()+amount).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
 fun grant(c: CampaignState,s: ShiftState?,cash: Int=0,rep: Int=0): Pair<CampaignState,ShiftState?> {
  require(cash>=0 && rep>=0)
  val campaign=c.copy(cash=add(c.cash,cash),reputation=add(c.reputation,rep),cityReputation=maxOf(c.cityReputation,add(c.reputation,rep)))
  val shift=s?.takeIf{!it.finished}?.let{live->live.copy(cash=add(live.cash,cash),reputation=add(live.reputation,rep),cityReputation=maxOf(live.cityReputation,add(live.reputation,rep)),opening=live.opening?.let{it.copy(cash=add(it.cash,cash),reputation=add(it.reputation,rep))})}?:s
  return campaign to shift
 }
 fun unlock(c: CampaignState,kind: String): CampaignState {
  val kinds=if(kind=="all")setOf("heroes","bosses","districts")else setOf(kind)
  if(kinds.any{it !in setOf("heroes","bosses","districts")})return c
  var result=c.copy(cheatUnlocks=c.cheatUnlocks+kinds)
  if("heroes" in kinds)result=result.copy(roster=c.roster+SeedDatabase.heroes.filter{hero->c.roster.none{it.id==hero.id}},capacity=maxOf(c.capacity,15))
  if("bosses" in kinds)result=result.copy(revealedBosses=CityZone.entries.toSet(),bossIntel=CityZone.entries.associateWith{3},bossCooldowns=emptyMap())
  return result
 }
 fun selectDistrict(c: CampaignState,s: ShiftState?,zone: CityZone): Pair<CampaignState,ShiftState?> {
  if("districts" !in c.cheatUnlocks || s?.isBossEncounter==true)return c to s
  val campaign=c.copy(cheatZone=zone)
  val shift=s?.takeIf{!it.finished}?.let{live->live.copy(
   cheatZone=zone,
   missions=live.missions.map{mission->mission.copy(config=mission.config.copy(cityZone=zone,district=zone.district))}
  )}?:s
  return campaign to shift
 }
}
