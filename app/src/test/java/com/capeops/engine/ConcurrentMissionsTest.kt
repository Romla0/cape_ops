package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class ConcurrentMissionsTest {
    private val heroes = SeedDatabase.heroes.take(3)
    private fun executing(id: String, hero: Hero) = Mission(
        SeedDatabase.missions[0].copy(id = id, execution = 10.0), 0.0,
        MissionState.EXECUTING, remaining = 5.1, squad = listOf(hero.id)
    )

    @Test fun simultaneousDilemmasKeepEveryMissionOnTheSameClock() {
        val original = ShiftState(
            heroes.map { it.copy(deployment = DeploymentState.EXECUTING, timer = 5.1) },
            listOf(executing("first", heroes[0]), executing("second", heroes[1])), random = 1
        )
        val paused = ShiftSimulator.tick(original, .2)
        assertEquals("first", paused.pendingDilemma)
        assertEquals(4.9, paused.missions[1].remaining, 1e-8)
        assertEquals(4.9, paused.heroes[1].timer, 1e-8)
        assertEquals(paused, ShiftSimulator.tick(paused, .2))
        val next = ShiftSimulator.choice(paused, 1)
        assertEquals("second", next.pendingDilemma)
        assertEquals(paused.elapsed, next.elapsed, 0.0)
        val resumed = ShiftSimulator.choice(next, 1)
        assertNull(resumed.pendingDilemma)
        assertEquals(4.7, ShiftSimulator.tick(resumed, .2).missions[1].remaining, 1e-8)
    }

    @Test fun stageTwoRejectsReinforcementsAndContinuesWithOriginalSurvivors() {
        val onSite=heroes[0].copy(deployment=DeploymentState.EXECUTING)
        val spare=heroes[1]
        val cfg=SeedDatabase.missions[3].copy(maxSlots=3)
        val m=Mission(cfg,0.0,MissionState.STAGE2_WAIT,remaining=20.0,squad=listOf(onSite.id),stage=2)
        val s=ShiftState(listOf(onSite,spare),listOf(m))
        assertEquals(s,ShiftSimulator.dispatch(s,cfg.id,listOf(onSite.id,spare.id)))
        val continued=ShiftSimulator.dispatch(s,cfg.id,emptyList())
        assertEquals(MissionState.EXECUTING,continued.missions.single().state)
        assertEquals(listOf(onSite.id),continued.missions.single().squad)
        assertEquals(DeploymentState.READY,continued.heroes[1].deployment)
    }

    @Test fun fractionalTicksFinishManualRestAtTheSpecifiedTime() {
        val hero = heroes[0].copy(perks = emptySet(), statuses = setOf(HeroStatus.FATIGUED))
        var state = ShiftSimulator.rest(ShiftState(listOf(hero), emptyList()), hero.id)
        repeat(450) { state = ShiftSimulator.tick(state, .1) }
        assertEquals(DeploymentState.READY, state.heroes[0].deployment)
        assertEquals(0.0, state.heroes[0].timer, 0.0)
        assertFalse(HeroStatus.FATIGUED in state.heroes[0].statuses)
    }

    @Test fun overtimeStartsExactlyAt180SecondsWith100msTicks() {
        val config = SeedDatabase.missions[0].copy(wait = 500.0)
        var state = ShiftState(heroes, listOf(Mission(config, 0.0)))
        repeat(1799) { state = ShiftSimulator.tick(state, .1) }
        assertFalse(state.finished)
        assertEquals(0, state.failures)
        state = ShiftSimulator.tick(state, .1)
        assertEquals(180.0, state.elapsed, 0.0)
        assertTrue(state.finished)
        assertEquals(MissionState.IGNORED, state.missions[0].state)
        assertEquals(state, ShiftSimulator.dispatch(state, config.id, listOf(heroes[0].id)))
    }

    @Test fun queuedDilemmasSurviveSavingAndContinueInOrder() {
        val initial = ShiftState(heroes, listOf(executing("first", heroes[0]), executing("second", heroes[1])), random = 1)
        val paused = ShiftSimulator.tick(initial, .2)
        val restored = Json.decodeFromString<ShiftState>(Json.encodeToString(paused))
        assertEquals(paused, restored)
        assertEquals("second", ShiftSimulator.choice(restored, 1).pendingDilemma)
        // Existing v1.0 saves omit the new optional fields.
        val oldSave = """{"heroes":[],"missions":[]} """
        val legacy = Json.decodeFromString<ShiftState>(oldSave)
        assertTrue(legacy.dilemmaQueue.isEmpty())
    }
}
