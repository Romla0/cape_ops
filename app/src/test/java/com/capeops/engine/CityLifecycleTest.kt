package com.capeops.engine
import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

class CityLifecycleTest {
 private val hero=SeedDatabase.heroes.first()
 private val config=SeedDatabase.missions.first().copy(maxSlots=5)
 @Test fun onlyStarterIsOpenAtZeroAndNegativeReputation(){
    for(rep in listOf(-100,-1,0,49))assertEquals(listOf(CityZone.FINANCIAL),CityProgress.unlocked(rep))
    assertEquals(2,CityProgress.unlocked(50).size);assertEquals(4,CityProgress.unlocked(150).size);assertEquals(7,CityProgress.unlocked(300).size);assertEquals(9,CityProgress.unlocked(400).size)
 }
 @Test fun lossOfReputationDoesNotRevokeEarnedJurisdiction(){
    val c=CampaignEngine.initial().copy(cityReputation=150,reputation=-48)
    assertEquals(4,CityProgress.unlocked(CityProgress.peak(c)).size)
    val s=ShiftSimulator.start(c);assertEquals(150,s.cityReputation)
    val restored=Json.decodeFromString<ShiftState>(Json.encodeToString(s));assertEquals(150,CityProgress.peak(restored))
 }
 @Test fun scheduleAssignsEveryCallToAnOpenSectorIncludingBosses(){
    for(rep in listOf(-48,0,50,150,300))for(day in listOf(1,3,6,9,14)){
       val c=CampaignEngine.initial().copy(day=day,reputation=rep)
       val shift=ShiftSimulator.start(c)
       assertTrue("empty day $day REP $rep",shift.missions.isNotEmpty())
       shift.missions.forEach{m->assertNotNull(m.config.cityZone);assertTrue(m.config.cityZone in CityProgress.unlocked(rep));assertEquals(m.config.cityZone!!.district,m.config.district)}
       if(rep<50)assertTrue(shift.missions.filter{it.config.boss==null}.all{it.config.tier in listOf("D","C")})
    }
 }
 @Test fun starterQueueHasThreeSlotsAndCentralJurisdictionHasFour(){
    fun overflow(rep: Int)=ShiftSimulator.tick(ShiftState(listOf(hero),List(4){Mission(config.copy(id="q$it"),0.0)},cityReputation=rep),.1)
    assertEquals(1,overflow(0).failures);assertEquals(0,overflow(150).failures)
 }
 @Test fun missedCallsDisappearAndCannotBeDispatchedAtZero(){
    val m=Mission(config,0.0,remaining=0.0);val s=ShiftState(listOf(hero),listOf(m))
    assertFalse(MissionMath.visible(m,0.0));assertEquals(s,ShiftSimulator.dispatch(s,config.id,listOf(hero.id)))
    val expired=ShiftSimulator.tick(s,.1)
    assertFalse(MissionMath.visible(expired.missions[0],expired.elapsed));assertEquals(ResolutionReason.WAIT_TIMEOUT,expired.events.single().reason)
    assertEquals(1,ReportMath.journal(expired).count{it.type==ShiftEventType.MISSION_IGNORED})
 }
 @Test fun injuredHeroCannotDispatchOrActivatePowersEvenIfMarkedReady(){
    val injured=hero.copy(statuses=setOf(HeroStatus.INJURED))
    val s=ShiftState(listOf(injured),listOf(Mission(config,0.0)))
    assertEquals(s,ShiftSimulator.dispatch(s,config.id,listOf(hero.id)))
    assertTrue(DispatchAdvice.candidates(s,s.missions[0],emptyList()).isEmpty())
    val m=s.missions[0].copy(state=MissionState.EN_ROUTE,squad=listOf(hero.id))
    assertFalse(SignatureEngine.canUse(s.copy(missions=listOf(m)),m,injured))
    val started=ShiftSimulator.start(CampaignEngine.initial().copy(roster=listOf(injured),active=listOf(hero.id)))
    assertEquals(DeploymentState.BENCHED,started.heroes[0].deployment)
 }
 @Test fun treatmentMakesHeroEligibleAgain(){
    val injured=hero.copy(statuses=setOf(HeroStatus.INJURED))
    val c=CampaignEngine.initial().copy(cash=500,roster=listOf(injured),active=listOf(hero.id))
    val treated=BaseEngine.treat(c,hero.id,HeroStatus.INJURED)
    assertEquals(c.cash-250,treated.cash);assertTrue(HeroRules.deployable(ShiftSimulator.start(treated).heroes[0]))
 }
 @Test fun loneHeroInjuredDuringDilemmaIsEvacuatedAndOperationFails(){
    val h=hero.copy(stats=Stats.all(0.0),perks=emptySet())
    val choice=DilemmaChoice("Рискнуть",StatAxis.MIGHT,10.0,force=true)
    val m=Mission(config,0.0,MissionState.EXECUTING,squad=listOf(h.id),dilemma=DilemmaConfig("injury","Риск",listOf(choice)))
    val next=ShiftSimulator.choice(ShiftState(listOf(h),listOf(m),pendingDilemma=config.id),0)
    assertEquals(DeploymentState.BENCHED,next.heroes[0].deployment);assertTrue(HeroStatus.INJURED in next.heroes[0].statuses)
    assertEquals(MissionState.FAILED,next.missions[0].state);assertEquals(1,next.failures);assertNull(next.pendingDilemma)
    assertEquals(0.0,DilemmaMath.projectedPercent(listOf(h),config,choice)!!,0.0)
 }
 @Test fun earlyClosureAccountsOnlyForOfferedAndActiveCallsAndNeverPaysResolvedCallsTwice(){
    val returning=Mission(config.copy(id="done"),0.0,MissionState.RETURNING,remaining=4.0,squad=listOf(hero.id),successful=true)
    val active=Mission(config.copy(id="active"),0.0,MissionState.EXECUTING,remaining=4.0)
    val future=Mission(config.copy(id="future"),120.0)
    val waiting=Mission(config.copy(id="waiting"),0.0)
    val s=ShiftState(listOf(hero),listOf(returning,active,future,waiting),elapsed=10.0,cash=2800,reputation=8,safety=90.0,successes=1)
    val closed=ShiftSimulator.endEarly(s)
    assertTrue(closed.finished);assertTrue(closed.endedEarly);assertEquals(10.0,closed.elapsed,0.0)
    assertEquals(2800,closed.cash);assertEquals(2,closed.failures);assertEquals(1,closed.successes)
    assertEquals(MissionState.SUCCESS,closed.missions[0].state)
    assertEquals(2,closed.events.count{it.reason==ResolutionReason.DAY_ENDED_EARLY})
    assertEquals(1,closed.events.count{it.type==ShiftEventType.MISSION_IGNORED})
    assertTrue(closed.events.none{it.missionId=="future"})
    assertTrue(closed.heroes.none{HeroStatus.INJURED in it.statuses});assertEquals(closed,ShiftSimulator.endEarly(closed))
    val c=CampaignEngine.initial();val paid=CampaignEngine.evening(c,closed)
    assertEquals(2800-c.roster.sumOf{it.salary},paid.cash);assertEquals(paid,CampaignEngine.evening(paid,closed))
 }
 @Test fun earlyClosureClearsEveryPauseAndFreezeAndFinishesReturningHeroes(){
    val m=Mission(config,0.0,MissionState.EXECUTING,squad=listOf(hero.id))
    val s=ShiftState(listOf(hero.copy(deployment=DeploymentState.EXECUTING,timer=12.0)),listOf(m),pendingDilemma=config.id,dilemmaQueue=listOf(config.id),waitFreezeRemaining=10.0,frozenMissionIds=setOf(config.id))
    val closed=ShiftSimulator.endEarly(s)
    assertNull(closed.pendingDilemma);assertTrue(closed.dilemmaQueue.isEmpty());assertEquals(0.0,closed.waitFreezeRemaining,0.0)
    assertTrue(closed.missions.none{it.state in setOf(MissionState.RETURNING,MissionState.EXECUTING,MissionState.EN_ROUTE,MissionState.STAGE2_WAIT)})
    assertTrue(closed.heroes.all{it.timer==0.0})
 }
 @Test fun legacyInjuredSquadIsEvacuatedAndDilemmaQueueAdvancesOnce(){
    val injured=hero.copy(statuses=setOf(HeroStatus.INJURED),deployment=DeploymentState.EXECUTING)
    val healthy=SeedDatabase.heroes[1]
    val a=Mission(config.copy(id="a"),0.0,MissionState.EXECUTING,squad=listOf(injured.id))
    val b=Mission(config.copy(id="b"),0.0,MissionState.EXECUTING,squad=listOf(healthy.id))
    val c=b.copy(config=config.copy(id="c"))
    val s=ShiftState(listOf(injured,healthy),listOf(a,b,c),pendingDilemma="a",dilemmaQueue=listOf("b","c"))
    val fixed=ShiftSimulator.evacuateInjured(s)
    assertEquals("b",fixed.pendingDilemma);assertEquals(listOf("c"),fixed.dilemmaQueue)
    assertEquals(1,fixed.failures);assertEquals(DeploymentState.BENCHED,fixed.heroes[0].deployment)
    assertEquals(fixed,ShiftSimulator.evacuateInjured(fixed))
    assertEquals(s.copy(finished=true),ShiftSimulator.evacuateInjured(s.copy(finished=true)))
 }
 @Test fun noInjuredHeroAppearsInAFeasibilityWitness(){
    val heroes=SeedDatabase.heroes.take(5).mapIndexed{i,h->if(i<2)h.copy(statuses=setOf(HeroStatus.INJURED))else h}
    WaveDirector.plan(heroes,3,Mode.CONTRACT,"standard",emptySet(),0).forEach{call->assertTrue(call.heroIds.none{it in heroes.take(2).map{it.id}})}
 }

 @Test fun reachingAThresholdMovesOnlyFutureCallsIntoTheNewJurisdiction(){
    val winner=Mission(config.copy(id="winner",requirements=Stats.all(0.0),reputation=50),0.0,MissionState.EXECUTING,remaining=.1,squad=listOf(hero.id),dilemmaChecked=true)
    val future=CityProgress.assign(listOf(Mission(config.copy(id="factory",district=District.SUBURBS),20.0)),0).first()
    val visible=CityProgress.assign(listOf(Mission(config.copy(id="already_visible",district=District.SUBURBS),0.0)),0).first()
    val s=ShiftState(listOf(hero),listOf(winner,future,visible),elapsed=10.0,random=1)
    val next=ShiftSimulator.tick(s,.1)
    assertEquals(50,next.cityReputation)
    assertEquals(CityZone.GREENWICH,next.missions[1].config.cityZone)
    assertEquals(District.SUBURBS,next.missions[1].config.district)
    assertEquals(CityZone.FINANCIAL,next.missions[2].config.cityZone)
 }

}
