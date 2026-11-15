package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import org.junit.Assert.*
import org.junit.Test

class WaveDirectorTest {
    @Test fun everyCallHasANonOverlappingFeasibleDispatchPlan() {
        val heroes = CampaignEngine.initial().roster
        for (day in 1..14) {
            val plan = WaveDirector.plan(heroes, day, Mode.CONTRACT, "standard", emptySet())
            assertTrue("Empty day $day", plan.isNotEmpty())
            val reservations = mutableMapOf<String, Double>()
            val budgets = DoubleArray(3)
            plan.forEach { call ->
                val m = call.mission
                assertTrue(m.spawnAt < 155.0)
                assertTrue(call.dispatchAt >= m.spawnAt)
                assertTrue(call.dispatchAt < m.spawnAt + m.config.wait)
                assertTrue(call.successPercent >= 75 || m.config.type==MissionType.BOSS_VILLAIN)
                assertTrue(call.returnAt > call.dispatchAt)
                call.heroIds.forEach { id ->
                    assertTrue("Overbooked $id on day $day", call.dispatchAt >= (reservations[id] ?: 0.0))
                    reservations[id] = call.availableAgainAt.getValue(id)
                }
                val phase = if(m.spawnAt < 50) 0 else if(m.spawnAt < 130) 1 else 2
                budgets[phase] += call.heroSeconds
            }
            listOf(.25,.55,.20).forEachIndexed { i, share ->
                assertTrue(budgets[i] <= WaveDirector.capacity(heroes.size)*share + 1e-8)
            }
            assertEquals(plan.map{it.mission}, WaveDirector.schedule(heroes,day,Mode.CONTRACT,"standard",emptySet()))
        }
    }

    @Test fun fatigueRecoveryAndDifferentRosterSizesStayFeasible() {
        for (n in 1..5) {
            val heroes = SeedDatabase.heroes.take(n).map{it.copy(statuses=setOf(HeroStatus.FATIGUED))}
            val plan=WaveDirector.plan(heroes,1,Mode.CONTRACT,"standard",emptySet())
            assertTrue(plan.isNotEmpty())
            plan.forEach{call->call.heroIds.forEach{id->val hero=heroes.first{it.id==id};assertTrue(call.dispatchAt>=if("perk_quick_recovery" in hero.perks)22.5 else 45.0)}}
        }
    }

    @Test fun scheduleSpreadsCallsAcrossTheirPhaseInsteadOfFrontLoadingThem() {
        val missions=WaveDirector.schedule(SeedDatabase.heroes.take(5),1,Mode.CONTRACT,"standard",emptySet())
        val opening=missions.filter{it.spawnAt<50}
        assertTrue(opening.size>=2)
        assertTrue(opening.last().spawnAt>=30.0)
    }

    @Test fun feasibilityWitnessReplaysThroughTheActualReducer() {
        // This witness covers an equipped five-person roster through late-game bosses.
        val heroes = SeedDatabase.heroes.take(5).map{it.copy(stats=Stats.all(8.0))}
        for(day in listOf(1,7,14)) {
            val plan=WaveDirector.plan(heroes,day,Mode.CONTRACT,"standard",emptySet())
            var state=ShiftState(heroes,plan.map{it.mission})
            val dispatched=mutableSetOf<String>()
            repeat(600) {
                while(state.pendingDilemma!=null){val m=state.missions.first{it.config.id==state.pendingDilemma};val squad=state.heroes.filter{it.id in m.squad};val d=ShiftSimulator.dilemma(state)!!;state=ShiftSimulator.choice(state,DilemmaMath.recommend(squad,ShiftSimulator.config(m),d.choices,state.pairs,state.hq,m.dilemmaMod)!!)}
                state.heroes.filter{it.deployment==DeploymentState.READY && HeroStatus.FATIGUED in it.statuses}
                    .forEach{state=ShiftSimulator.rest(state,it.id)}
                plan.filter{it.dispatchAt<=state.elapsed+1e-8 && it.mission.config.id !in dispatched}.forEach{call->
                    assertTrue("Unavailable witness squad day $day at ${state.elapsed}: ${call.heroIds}; heroes=${state.heroes.map{Triple(it.id,it.deployment,it.timer)}}; events=${state.events.takeLast(7)}",call.heroIds.all{id->state.heroes.any{it.id==id && it.deployment==DeploymentState.READY}})
                    state=ShiftSimulator.dispatch(state,call.mission.config.id,call.heroIds)
                    assertEquals(MissionState.EN_ROUTE,state.missions.first{it.config.id==call.mission.config.id}.state)
                    dispatched+=call.mission.config.id
                }
                state.missions.filter{it.state==MissionState.STAGE2_WAIT}.forEach{state=ShiftSimulator.dispatch(state,it.config.id,emptyList())}
                // The witness forecasts successful outcomes without adverse dilemmas, not guaranteed RNG wins.
                state=state.copy(random=0,missions=state.missions.map{it.copy(dilemmaChecked=true)})
                state=ShiftSimulator.tick(state,.5)
            }
            assertEquals(plan.size,dispatched.size)
            assertTrue(state.finished)
            assertEquals(0,state.failures)
            assertEquals(plan.size,state.successes)
        }
    }

    @Test fun crimeCrisisAcceleratesSpawnIntervalsAsWellAsBudget() {
        val heroes=SeedDatabase.heroes.takeLast(5)
        val normal=WaveDirector.schedule(heroes,4,Mode.CONTRACT,"standard",emptySet()).filter{it.spawnAt<50}
        val crisis=WaveDirector.schedule(heroes,4,Mode.ENDLESS,"standard",emptySet()).filter{it.spawnAt<50}
        assertTrue(normal.size>=2 && crisis.size>=2)
        assertEquals((normal[1].spawnAt-normal[0].spawnAt)/1.15,crisis[1].spawnAt-crisis[0].spawnAt,1e-8)
        assertTrue(crisis.all{it.config.wait<32})
    }
}
