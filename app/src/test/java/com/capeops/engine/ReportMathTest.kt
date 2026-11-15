package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ReportMathTest {
    private val c=CampaignEngine.initial()
    private val hero=c.roster[0].copy(perks=emptySet())
    private fun run(success: Boolean=true,safety: Double=70.0,hq: String="standard",factor: Double=1.0): ShiftState {
        val h=if(success)hero else hero.copy(stats=Stats.all(0.0))
        val config=SeedDatabase.missions[0].copy(requirements=Stats.all(if(success)0.0 else 10.0),execution=1.0,cash=301,reputation=7)
        var s=ShiftState(listOf(h),listOf(Mission(config,0.0)),cash=2500,safety=safety,hq=hq,reputationFactor=factor,opening=ShiftOpening(2500,0,safety))
        s=ShiftSimulator.dispatch(s,config.id,listOf(h.id))
        repeat(80){s=s.copy(missions=s.missions.map{it.copy(dilemmaChecked=true)});s=ShiftSimulator.tick(s,.5)}
        return s.copy(elapsed=180.0,finished=true)
    }

    @Test fun settlementReconcilesOpeningIncomePayrollBonusAndCampaign() {
        val s=run();val report=ReportMath.settlement(c,s);val end=CampaignEngine.evening(c,s)
        assertEquals(2500,report.openingCash);assertEquals(301,report.missionIncome)
        assertEquals(c.roster.sumOf{it.salary},report.payroll);assertEquals(500,report.bonusCash)
        assertEquals(3226,report.closingCash);assertEquals(end.cash,report.closingCash)
        assertEquals(22,report.closingReputation);assertEquals(end.reputation,report.closingReputation)
        assertEquals(report.openingCash+report.missionIncome-report.payroll+report.bonusCash,end.cash)
    }

    @Test fun successfulMissionRecordsOneResolutionAndTheRealRoll() {
        val s=run()
        for(type in listOf(ShiftEventType.DISPATCHED,ShiftEventType.ARRIVED,ShiftEventType.MISSION_SUCCEEDED,ShiftEventType.RETURNED))
            assertEquals(1,s.events.count{it.type==type})
        val result=s.events.first{it.type==ShiftEventType.MISSION_SUCCEEDED}
        assertEquals(100,result.successPercent);assertTrue(result.roll!!<result.successPercent!!)
        assertEquals(301,result.cashDelta)
        assertEquals(s,ShiftSimulator.tick(s,.5))
        assertEquals(s.events,Json.decodeFromString<ShiftState>(Json.encodeToString(s)).events)
    }

    @Test fun failedMissionRecordsTheProbabilityRollAndInjuredHero() {
        val s=run(false)
        val result=s.events.first{it.type==ShiftEventType.MISSION_FAILED}
        assertEquals(ResolutionReason.ROLL_FAILED,result.reason)
        assertEquals(5,result.successPercent)
        assertTrue(result.roll!!>=result.successPercent!!)
        assertEquals(hero.id,result.injuredHeroId)
        assertEquals(0,result.cashDelta);assertEquals(-3,result.reputationDelta)
        assertFalse(ReportMath.settlement(c,s).perfect)
    }

    @Test fun ignoredCallsDistinguishQueueTimeoutAndShiftEnd() {
        val config=SeedDatabase.missions[0].copy(wait=500.0)
        val queue=ShiftSimulator.tick(ShiftState(listOf(hero),List(5){Mission(config.copy(id="$it"),0.0)},cityReputation=150),.5)
        assertEquals(ResolutionReason.QUEUE_OVERFLOW,queue.events.single().reason)
        val timeout=ShiftSimulator.tick(ShiftState(listOf(hero),listOf(Mission(config.copy(wait=.5),0.0))),.5)
        assertEquals(ResolutionReason.WAIT_TIMEOUT,timeout.events.single().reason)
        val ended=ShiftSimulator.tick(ShiftState(listOf(hero),listOf(Mission(config,0.0)),elapsed=179.5),.5)
        assertEquals(ResolutionReason.SHIFT_ENDED,ended.events.single().reason)
    }

    @Test fun ledgerStoresActualClampedSafetyChanges() {
        val high=run(safety=99.0);val low=run(false,safety=1.0)
        assertEquals(1.0,high.events.sumOf{it.safetyDelta},1e-8)
        assertEquals(-1.0,low.events.sumOf{it.safetyDelta},1e-8)
        for(s in listOf(high,low))assertEquals(s.safety,s.opening!!.safety+s.events.sumOf{it.safetyDelta},1e-8)
    }

    @Test fun mediaAndCrisisRoundingAgreeWithTheActualBalances() {
        val s=run(hq="media",factor=1.5)
        val result=s.events.first{it.type==ShiftEventType.MISSION_SUCCEEDED}
        assertEquals(361,result.cashDelta);assertEquals(11,result.reputationDelta)
        assertEquals(s.cash-s.opening!!.cash,s.events.sumOf{it.cashDelta})
        assertEquals(s.reputation-s.opening.reputation,s.events.sumOf{it.reputationDelta})
    }

    @Test fun legacyOutcomesDoNotInventTimestampsOrRollsAndPartialLogsDoNotDuplicateThem() {
        val fresh=run();val old=fresh.copy(opening=null,events=emptyList())
        val entry=ReportMath.journal(old).single()
        assertNull(entry.at);assertNull(entry.roll);assertNull(entry.successPercent)
        assertEquals(301,ReportMath.settlement(c,old).missionIncome)
        assertEquals(2500,ReportMath.settlement(c,old).openingCash)
        val partial=old.copy(events=fresh.events.filter{it.type==ShiftEventType.RETURNED})
        assertEquals(1,ReportMath.journal(partial).count{it.type in ReportMath.resolutionTypes})
        assertEquals(1,ReportMath.journal(fresh).count{it.type in ReportMath.resolutionTypes})
    }

    @Test fun chainTimeoutKeepsTheStageOneRollAndExplainsTheStageTwoFailure() {
        val config=SeedDatabase.missions[3].copy(requirements=Stats.all(0.0),execution=1.0,chain=ChainConfig(Stats.all(0.0)))
        var s=ShiftState(listOf(hero.copy(deployment=DeploymentState.EXECUTING)),listOf(Mission(config,0.0,MissionState.EXECUTING,remaining=.5,squad=listOf(hero.id),dilemmaChecked=true)))
        s=ShiftSimulator.tick(s,.5)
        assertEquals(ShiftEventType.STAGE_COMPLETED,s.events.single().type)
        assertNotNull(s.events.single().roll)
        repeat(40){s=ShiftSimulator.tick(s,.5)}
        val failed=s.events.first{it.type==ShiftEventType.MISSION_FAILED}
        assertEquals(2,failed.stage);assertEquals(ResolutionReason.STAGE2_TIMEOUT,failed.reason)
        assertNull(failed.roll)
    }

    @Test fun restHasExactlyOneStartAndCompletionEvent() {
        var s=ShiftSimulator.rest(ShiftState(listOf(hero.copy(statuses=setOf(HeroStatus.FATIGUED))),emptyList()),hero.id)
        repeat(500){s=ShiftSimulator.tick(s,.1)}
        assertEquals(1,s.events.count{it.type==ShiftEventType.REST_STARTED})
        assertEquals(1,s.events.count{it.type==ShiftEventType.REST_COMPLETED})
        assertEquals(45.0,s.events.first().duration!!,0.0)
    }
}
