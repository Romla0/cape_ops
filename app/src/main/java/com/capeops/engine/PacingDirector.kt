package com.capeops.engine
import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*

data class ShiftPlan(val duration: Double,val intakeEndsAt: Double,val calls: List<Mission>)
object PacingDirector {
 fun duration(day: Int)=when(day){1->90.0;2->105.0;else->120.0}
 fun quota(day: Int)=when{day==1->4;day==2->5;day<7->6;else->7}
 fun plan(c: CampaignState,heroes: List<Hero>): ShiftPlan {
  if(c.isDemo)return DemoRules.plan(c)
  if(BossFlow.enraged(c))return ShiftPlan(120.0,100.0,emptyList())
  val duration=duration(c.day);val intake=duration-20.0;val count=quota(c.day)
  val tiers=when{c.day==1->setOf("D");CityProgress.unlocked(c).size<3->setOf("D","C");CityProgress.unlocked(c).size<6->setOf("C","B");else->setOf("B","A")}
  val pool=SeedDatabase.missions.filter{it.tier in tiers && (CityProgress.unlocked(c).size>1 || it.type!=MissionType.CHAIN) && (c.day>1 || it.type in setOf(MissionType.PATROL,MissionType.STANDARD))}.filter{cfg->
   WaveDirector.squads(heroes,cfg.maxSlots).any{crew->crew.none{HeroMissionRules.blocked(it,cfg)!=null} && DiceMath.forecast(crew,cfg).probability>=.5}
  }.ifEmpty{listOf(SeedDatabase.missions[2].copy(requirements=Stats.all(1.0)))}
  val calls=List(count){i->
   val original=if(c.day==1 && i==0)pool.firstOrNull{it.type==MissionType.PATROL}?:pool[0] else pool[(i+c.day-1)%pool.size]
   val cfg=original.copy(id="d${c.day}_call_$i",wait=if(c.day<=2)28.0 else original.wait,execution=original.execution.coerceAtMost(if(c.day==1)8.0 else 12.0))
   Mission(cfg,3.0+i*(intake-11.0)/(count-1))
  }
  return ShiftPlan(duration,intake,BossIntel.schedule(c,CityProgress.assign(calls,CityProgress.peak(c),c.defeatedDistrictBosses,c.cheatZone?.takeIf{"districts" in c.cheatUnlocks}).map{it.copy(config=DistrictBalance.tune(it.config))}))
 }
 fun migrate(s: ShiftState,c: CampaignState): ShiftState {
  if(s.finished || s.pacingVersion>=1 || s.isBossEncounter)return s
  val kept=s.missions.filter{it.spawnAt<=s.elapsed || it.state!=MissionState.WAITING}
  val end=maxOf(duration(c.day),s.elapsed+25.0);val intake=end-20.0
  val future=s.missions.filter{it.spawnAt>s.elapsed && it.state==MissionState.WAITING}.take((quota(c.day)-kept.size).coerceAtLeast(0))
  val start=s.elapsed+8.0
  val moved=if(start>=intake)emptyList()else future.mapIndexed{i,m->m.copy(spawnAt=start+i*(intake-start-3).coerceAtLeast(0.0)/future.size.coerceAtLeast(1))}
  return s.copy(queueCapacity=maxOf(2,kept.count{it.state==MissionState.WAITING}),duration=end,intakeEndsAt=intake,pacingVersion=1,missions=kept+moved)
 }
 fun phase(s: ShiftState)=when{
  s.elapsed>=s.duration->if(s.missions.any{it.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT)})"Дорабатываем последний вызов" else "Возвращаем команду"
  s.elapsed>=s.intakeEndsAt->"Новых вызовов не будет"
  s.intakeEndsAt-s.elapsed<=15->"Последние вызовы"
  s.elapsed<s.duration*.3->"Начало смены"
  s.elapsed<s.duration*.7->"Середина смены"
  else->"Скоро закрытие"
 }
}
