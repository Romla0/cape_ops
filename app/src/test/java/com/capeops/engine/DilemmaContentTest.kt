package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class DilemmaContentTest {
    private val hero=SeedDatabase.heroes[0].copy(stats=Stats.all(5.0),perks=emptySet(),temperament=Temperament.TEAM_PLAYER)
    private val mission=SeedDatabase.missions[0].copy(requirements=Stats.all(10.0),weights=Stats.all(.2),critical=StatAxis.MIGHT)

    @Test fun perkCanPassAStatCheckAndNoCheckCanBeGuaranteed() {
        val choice=DilemmaChoice("Переговоры",StatAxis.CHARISMA,9.0,"perk_telepathy")
        assertFalse(DilemmaMath.assess(listOf(hero),mission,choice).passes)
        val perk=DilemmaMath.assess(listOf(hero.copy(perks=setOf("perk_telepathy"))),mission,choice)
        assertTrue(perk.passes);assertTrue(perk.perkPass)
        assertTrue(DilemmaMath.assess(listOf(hero),mission,DilemmaChoice("Ожидать",null,0.0)).passes)
    }

    @Test fun telepathRecommendsTheBestMissionChanceRatherThanTheBiggestStatMargin() {
        val choices=listOf(
            DilemmaChoice("Низкий риск",StatAxis.CHARISMA,1.0,successMod=.05),
            DilemmaChoice("Точный план",StatAxis.INTELLECT,5.0,successMod=.25),
            DilemmaChoice("Риск",StatAxis.MIGHT,9.0,successMod=.5,failureMod=-.3,force=true))
        assertEquals(1,DilemmaMath.recommend(listOf(hero),mission,choices))
        assertEquals(75.0,DilemmaMath.projectedPercent(listOf(hero),mission,choices[1])!!,0.0)
    }

    @Test fun blockedChoicesNeverGetRecommendedOrChangeTheState() {
        val choices=listOf(
            DilemmaChoice("Мирно",StatAxis.CHARISMA,1.0,isPeacefulOrTactical=true,successMod=.5),
            DilemmaChoice("Силой",StatAxis.MIGHT,4.0,force=true))
        val berserker=hero.copy(temperament=Temperament.BERSERKER)
        val dilemma=DilemmaConfig("test","Захват",choices)
        val m=Mission(mission,0.0,MissionState.EXECUTING,squad=listOf(hero.id),dilemma=dilemma)
        val state=ShiftState(listOf(berserker),listOf(m),pendingDilemma=mission.id)
        assertEquals(1,DilemmaMath.recommend(state.heroes,mission,choices))
        assertEquals(state,ShiftSimulator.choice(state,0))
        assertNull(ShiftSimulator.choice(state,1).pendingDilemma)
    }

    @Test fun previewMatchesReducerIncludingStressAndInjuryImmunities() {
        val invulnerable=hero.copy(id="inv",perks=setOf("perk_invulnerable"))
        val calm=hero.copy(id="calm",perks=setOf("perk_stress_proof"))
        val squad=listOf(invulnerable,calm)
        val choice=DilemmaChoice("Удержать удар",StatAxis.MIGHT,9.0,force=true)
        val dilemma=DilemmaConfig("test","Удар",listOf(choice))
        val m=Mission(mission,0.0,MissionState.EXECUTING,squad=squad.map{it.id},dilemma=dilemma)
        val state=ShiftState(squad,listOf(m),pendingDilemma=mission.id)
        val next=ShiftSimulator.choice(state,0)
        assertFalse(HeroStatus.INJURED in next.heroes[0].statuses)
        assertTrue(HeroStatus.STRESSED in next.heroes[0].statuses)
        assertTrue(HeroStatus.INJURED in next.heroes[1].statuses)
        assertFalse(HeroStatus.STRESSED in next.heroes[1].statuses)
        assertEquals(DeploymentState.BENCHED,next.heroes[1].deployment)
        assertFalse(next.heroes[1].id in next.missions[0].squad)
        val actual=RadarMath.calculate(next.heroes.filter{it.id in next.missions[0].squad},mission,dilemmaMod=next.missions[0].dilemmaMod).percent
        assertEquals(actual.toDouble(),DilemmaMath.projectedPercent(squad,mission,choice)!!,0.0)
    }

    @Test fun newDilemmaSnapshotsSurviveSaveWhileLegacyPendingChoicesRemainIntact() {
        val m=Mission(mission.copy(execution=10.0),0.0,MissionState.EXECUTING,remaining=5.1,squad=listOf(hero.id))
        val paused=ShiftSimulator.tick(ShiftState(listOf(hero),listOf(m),random=1),.2)
        assertNotNull(paused.missions[0].dilemma)
        val saved=Json.decodeFromString<ShiftState>(Json.encodeToString(paused))
        assertEquals(ShiftSimulator.dilemma(paused),ShiftSimulator.dilemma(saved))
        val old=saved.copy(missions=saved.missions.map{it.copy(dilemma=null)})
        assertEquals("Применить силу",ShiftSimulator.dilemma(old)!!.choices[1].title)
        assertEquals(5.5,ShiftSimulator.dilemma(old)!!.choices[1].threshold,0.0)
    }

    @Test fun chainStageTwoChangesTheActualRadarObjectiveAndKeepsLegacyFallbacks() {
        SeedDatabase.missions.filter{it.type==MissionType.CHAIN}.forEach{m->
            val stage=MissionMath.stage(m,2)
            assertNotEquals(m.critical,stage.critical)
            assertEquals(m.chain!!.requirements,stage.requirements)
            assertEquals(m.chain.weights,stage.weights)
            assertEquals(m.chain.title,stage.title)
            assertEquals(1.0,stage.weights.values.sum(),1e-8)
        }
        val old=mission.copy(chain=ChainConfig(Stats.all(7.0)))
        assertEquals(old.critical,MissionMath.stage(old,2).critical)
        assertEquals(old.weights,MissionMath.stage(old,2).weights)
    }

    @Test fun authoredMissionsHaveDistinctBriefingsAndCoverEveryTypeDistrictPair() {
        val missions=SeedDatabase.missions
        assertEquals(20,missions.map{it.title}.toSet().size)
        assertEquals(20,missions.map{it.briefing}.filter{it.isNotBlank()}.toSet().size)
        assertEquals(16,missions.map{it.type to it.district}.toSet().size)
        assertEquals(setOf("D","C","B","A","S"),missions.map{it.tier}.toSet())
        missions.forEach{assertEquals(1.0,it.weights.values.sum(),1e-8)}
    }

    @Test fun dilemmasUseDistinctChecksAndAlwaysLeaveAnUnblockedChoice() {
        val dilemmas=SeedDatabase.dilemmas
        assertEquals(8,dilemmas.map{it.choices}.toSet().size)
        assertEquals(8,dilemmas.map{it.description}.filter{it.isNotBlank()}.toSet().size)
        assertEquals(StatAxis.entries.toSet(),dilemmas.flatMap{it.choices}.mapNotNull{it.axis}.toSet())
        val lockedHero=hero.copy(temperament=Temperament.BERSERKER,statuses=setOf(HeroStatus.STRESSED))
        dilemmas.forEach{d->assertEquals(3,d.choices.size);assertTrue(d.choices.any{!DilemmaMath.locked(listOf(lockedHero),it)})}
    }

    @Test fun dilemmaSelectionMatchesTheMissionTypeAndIsDeterministic() {
        SeedDatabase.missions.forEach{m->
            assertTrue(m.type in SeedDatabase.dilemmaFor(m).missionTypes)
            assertEquals(SeedDatabase.dilemmaFor(m),SeedDatabase.dilemmaFor(m))
        }
    }
}
