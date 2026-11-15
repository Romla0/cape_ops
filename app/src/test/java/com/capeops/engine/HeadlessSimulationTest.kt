package com.capeops.engine
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
import org.junit.Test
import org.junit.Assert.*
class HeadlessSimulationTest {
 @Test fun fourteenDaysGreedyDispatcher(){
 val crew=SeedDatabase.heroes.take(5).map{it.copy(stats=Stats.all(8.0))}
 var c=CampaignEngine.initial().copy(roster=crew,active=crew.map{it.id},cash=2500)
 repeat(14){day->
 // Morning bot pays for treatment and spends earned stat points before dispatching.
 var money=c.cash
 c=c.copy(roster=c.roster.map{h->var nh=h
 for(status in listOf(HeroStatus.INJURED,HeroStatus.STRESSED))if(status in nh.statuses && money>=250){money-=250;nh=nh.copy(statuses=nh.statuses-status)}
 while(nh.statPoints>0){val values=nh.stats.values.toMutableList();val axis=values.indices.minByOrNull{values[it]}!!;values[axis]=(values[axis]+1).coerceAtMost(10.0);nh=nh.copy(stats=Stats(values),statPoints=nh.statPoints-1)}
 nh}).copy(cash=money)
 var s=ShiftSimulator.start(c).copy(rulesVersion=2);var ticks=0
 while(!s.finished && ticks++<1200){
 if(s.pendingDilemma!=null){val m=s.missions.first{it.config.id==s.pendingDilemma};val squad=s.heroes.filter{it.id in m.squad};val d=ShiftSimulator.dilemma(s)!!;val i=DilemmaMath.recommend(squad,ShiftSimulator.config(m),d.choices,s.pairs,s.hq,m.dilemmaMod)!!;s=ShiftSimulator.choice(s,i)}
 for(m in s.missions.filter{it.spawnAt<=s.elapsed && it.state in listOf(MissionState.WAITING,MissionState.STAGE2_WAIT)}){
 if(m.state==MissionState.STAGE2_WAIT){s=ShiftSimulator.dispatch(s,m.config.id,emptyList());continue}
 val ready=s.heroes.filter{HeroRules.deployable(it)};val options=WaveDirector.squads(ready,m.config.maxSlots)
 val best=options.maxByOrNull{RadarMath.calculate(it,m.config,s.pairs,s.hq).percent-it.size*2}?:continue
 s=ShiftSimulator.dispatch(s,m.config.id,best.map{it.id})
 }
 s.heroes.filter{it.deployment==DeploymentState.READY && HeroStatus.FATIGUED in it.statuses}.forEach{s=ShiftSimulator.rest(s,it.id)}
 s=ShiftSimulator.tick(s,.5);assertTrue(s.safety.isFinite());assertTrue(s.heroes.all{it.timer.isFinite()&&it.timer>=0});assertTrue(s.missions.count{it.spawnAt<=s.elapsed&&it.state==MissionState.WAITING}<=4)
 }
 assertTrue("day ${day+1} stuck",s.finished);c=CampaignEngine.evening(c,s)
 assertTrue(c.cash>-100000);assertTrue(c.safety in 0.0..100.0);assertEquals(if(c.cash<0)1 else 0,c.debtDays)
 if(day<13){assertEquals("premature outcome day ${day+1}",Outcome.PLAYING,c.outcome);c=CampaignEngine.next(c)}
 }
 assertEquals(14,c.day);assertEquals(Outcome.PLAYING,c.outcome);assertNotNull(c.milestoneDay);assertTrue(c.reputation>=250)
 }
 @Test fun overtimeQueueRestAndChain(){
 val h=SeedDatabase.heroes[0].copy(perks=setOf("perk_quick_recovery"),statuses=setOf(HeroStatus.FATIGUED));var s=ShiftState(listOf(h),emptyList());s=ShiftSimulator.rest(s,h.id);assertEquals(22.5,s.heroes[0].timer,0.0);repeat(45){s=ShiftSimulator.tick(s,.5)};assertFalse(HeroStatus.FATIGUED in s.heroes[0].statuses)
 val m=SeedDatabase.missions[3].copy(requirements=Stats.all(0.0),chain=ChainConfig(Stats.all(0.0)),execution=2.0)
 s=ShiftState(listOf(h.copy(statuses=emptySet(),perks=h.perks+"perk_invulnerable")),listOf(Mission(m,0.0)),elapsed=179.0);s=ShiftSimulator.dispatch(s,m.id,listOf(h.id));repeat(120){if(s.pendingDilemma!=null)s=ShiftSimulator.choice(s,1);if(s.missions[0].state==MissionState.STAGE2_WAIT)s=ShiftSimulator.dispatch(s,m.id,emptyList());s=ShiftSimulator.tick(s,.5)};assertTrue(s.finished);assertEquals(2,s.missions[0].stage);assertEquals(MissionState.SUCCESS,s.missions[0].state)
 s=ShiftState(listOf(h),List(5){Mission(m.copy(id="$it"),0.0)},cityReputation=150);s=ShiftSimulator.tick(s,.5);assertEquals(1,s.failures);assertEquals(4,s.missions.count{it.state==MissionState.WAITING})
 s=ShiftSimulator.tick(s.copy(elapsed=179.5),.5);assertTrue(s.finished);assertEquals(5,s.failures)
 }
 @Test fun lockingAndEconomy(){val b=SeedDatabase.heroes[3];assertTrue(ShiftSimulator.locked(listOf(b),SeedDatabase.dilemmas[0].choices[0]));val c=CampaignEngine.initial().copy(cash=0,debtDays=2);val s=ShiftState(c.roster,emptyList(),cash=0,safety=50.0,finished=true);assertEquals(Outcome.PLAYING,CampaignEngine.evening(c,s).outcome);val good=s.copy(cash=5000,successes=1);val end=CampaignEngine.evening(c.copy(debtDays=0),good);assertEquals(5500-c.roster.sumOf{it.salary},end.cash);assertEquals(15,end.reputation)}

 @Test fun bossDaysAndMandatoryTwoPhaseBattle(){
 for(day in 1..14){val scheduled=WaveDirector.schedule(SeedDatabase.heroes.take(5),day,Mode.CONTRACT,"standard",emptySet()).filter{it.config.type==MissionType.BOSS_VILLAIN};assertEquals(if(day in listOf(3,6,9,12,14))1 else 0,scheduled.size);scheduled.forEach{assertEquals(60.0,it.spawnAt,0.0);assertEquals(5,it.config.maxSlots)}}
 for(day in 1..30)assertEquals(day>=3 && day%3==0,SeedDatabase.bossForDay(day,Mode.ENDLESS)!=null)
 val hs=listOf("hero_aegis_prime","hero_chronos_rex","hero_volt_runner","hero_cryo_valkyrie","hero_whisper").map{id->SeedDatabase.heroes.first{it.id==id}.copy(deployment=DeploymentState.EXECUTING)}
 val config=SeedDatabase.bossMission(SeedDatabase.villains[3]).copy(requirements=Stats.all(0.0),execution=.2,chain=ChainConfig(Stats.all(0.0),execution=1.0))
 var s=ShiftState(hs,listOf(Mission(config,0.0,MissionState.EXECUTING,remaining=.1,squad=hs.map{it.id},dilemmaChecked=true)),safety=50.0)
 s=ShiftSimulator.tick(s,.1);assertEquals(2,s.missions[0].stage);assertEquals(config.id,s.pendingDilemma);assertEquals(s,ShiftSimulator.tick(s,.5))
 s=ShiftSimulator.choice(s,1);s=ShiftSimulator.dispatch(s,config.id,emptyList());repeat(40){s=ShiftSimulator.tick(s,.5)}
 assertEquals(MissionState.SUCCESS,s.missions[0].state);assertEquals(3500,s.cash);assertEquals(80,s.reputation);assertEquals(65.0,s.safety,0.0)
 }
}
