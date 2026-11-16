package com.capeops.engine
import com.capeops.engine.model.*
object BossFlow {
 fun current(c: CampaignState)=if(c.isDemo)CityZone.FINANCIAL else c.cheatZone?.takeIf{"districts" in c.cheatUnlocks}?:current(c.defeatedDistrictBosses)
 fun current(s: ShiftState)=if(s.isDemo)CityZone.FINANCIAL else s.cheatZone?.takeIf{"districts" in s.cheatUnlocks}?:current(s.defeatedDistrictBosses)
 fun current(defeated: Set<CityZone>)=CityZone.entries.firstOrNull{it !in defeated}?:CityZone.HARLEM
 fun requiredRep(zone: CityZone)=(zone.ordinal+1)*100
 fun requiredRep(c: CampaignState,zone: CityZone=current(c))=c.bossRepTargets[zone]?:requiredRep(zone)
 fun requiredRep(s: ShiftState,zone: CityZone=current(s.defeatedDistrictBosses))=s.bossRepTargets[zone]?:requiredRep(zone)
 fun canChallenge(c: CampaignState)=if(c.isDemo)c.day>=3 else current(c) !in c.defeatedDistrictBosses && c.reputation>=requiredRep(c)
 fun enraged(c: CampaignState)=!c.isDemo && c.cheatUnlocks.isEmpty() && canChallenge(c) && (c.bossCooldowns[current(c)]?:0)==0 && c.bossChallengeDays[current(c)]?.let{c.day>it}==true
 fun mapGate(c: CampaignState,s: ShiftState): String? {
  if(s.isBossEncounter || s.finished)return "Вернитесь на карту смены"
  if(s.missions.any{it.squad.isNotEmpty() && it.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.RETURNING,MissionState.STAGE2_WAIT)})return "Дождитесь возвращения всех участников отряда"
  if((if(c.isDemo)c.active.size !in 3..4 else c.active.size!=5) || c.active.toSet().size!=c.active.size || s.heroes.filter{it.id in c.active && HeroRules.deployable(it)}.map{it.id}.toSet().size!=c.active.size)return "Для поединка должны быть готовы все 5 героев"
  return DistrictBossEngine.gate(c.copy(reputation=s.reputation),current(c))
 }
 fun discover(c: CampaignState): CampaignState {
  val zone=current(c)
  // Never lock the player out of earning recruitment/treatment money before a full team exists.
  val prepared=c.roster.count{HeroStatus.INJURED !in it.statuses}>=5
  return if(canChallenge(c) && prepared && zone !in c.bossChallengeDays)c.copy(bossChallengeDays=c.bossChallengeDays+(zone to c.day))else c
 }
}
