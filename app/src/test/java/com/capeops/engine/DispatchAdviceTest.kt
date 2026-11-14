package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import org.junit.Assert.*
import org.junit.Test

class DispatchAdviceTest {
    private val heroes=SeedDatabase.heroes.take(5)
    private fun state(config: MissionConfig=SeedDatabase.missions[0].copy(maxSlots=5))=ShiftState(heroes,listOf(Mission(config,0.0)),cash=2500)
    @Test fun previewIncludesTheStressAppliedByDispatch(){
        val s=state();val m=s.missions.first();val ids=listOf("hero_blaze_fist","hero_cyber_owl")
        val preview=DispatchAdvice.squad(s,m,ids)
        val actual=ShiftSimulator.dispatch(s,m.config.id,ids).heroes.filter{it.id in ids}
        assertEquals(actual,preview)
        assertTrue(preview.all{HeroStatus.STRESSED in it.statuses})
        assertTrue(RadarMath.calculate(preview,m.config).percent<RadarMath.calculate(s.heroes.filter{it.id in ids},m.config).percent)
        assertTrue(s.heroes.all{it.statuses.isEmpty()})
    }
    @Test fun suggestionsUseActualMissionAuraHqPairsAndDilemmaModifier(){
        val config=SeedDatabase.bossMission(SeedDatabase.villains.first())
        val s=state(config).copy(hq="tech",pairs=mapOf(pairKey(heroes[0].id,heroes[4].id) to 7))
        val m=s.missions.first().copy(dilemmaMod=-.15)
        val current=s.copy(missions=listOf(m));val selected=listOf(heroes[0].id)
        val previews=DispatchAdvice.candidates(current,m,selected)
        previews.forEach{preview->
            val dispatched=ShiftSimulator.dispatch(current,config.id,selected+preview.hero.id)
            val squad=dispatched.heroes.filter{it.id in selected || it.id==preview.hero.id}
            assertEquals(RadarMath.calculate(squad,ShiftSimulator.config(m),s.pairs,s.hq,m.dilemmaMod).percent,preview.percent)
        }
        assertEquals(previews.map{it.percent}.sortedDescending(),previews.map{it.percent})
    }
    @Test fun noUnavailableOrSelectedHeroIsSuggestedAndCapacityIsRespected(){
        val s=state().let{it.copy(heroes=it.heroes.mapIndexed{i,h->if(i==1)h.copy(deployment=DeploymentState.RESTING)else h})}
        val m=s.missions.first()
        assertFalse(DispatchAdvice.candidates(s,m,listOf(heroes[0].id)).any{it.hero.id in setOf(heroes[0].id,heroes[1].id)})
        val full=m.copy(config=m.config.copy(maxSlots=1))
        assertTrue(DispatchAdvice.candidates(s,full,listOf(heroes[0].id)).isEmpty())
    }
    @Test fun luxRemovesConflictFromThePreviewAndWarning(){
        val lux=SeedDatabase.heroes.first{it.id=="hero_paladin_lux"}
        val s=state().copy(heroes=listOf(heroes[3],heroes[4],lux));val squad=DispatchAdvice.squad(s,s.missions[0],s.heroes.map{it.id})
        assertFalse(DispatchAdvice.conflict(squad));assertTrue(squad.all{HeroStatus.STRESSED !in it.statuses})
    }
    @Test fun secondPhasePreviewKeepsAssignedHeroesAndPowerEffects(){
        val config=SeedDatabase.bossMission(SeedDatabase.villains[0]).copy(powers=MissionPowers(successFloor=.95))
        val base=state(config);val m=base.missions[0].copy(stage=2,state=MissionState.STAGE2_WAIT,squad=listOf(heroes[0].id))
        val s=base.copy(heroes=base.heroes.mapIndexed{i,h->if(i==0)h.copy(deployment=DeploymentState.EXECUTING)else h},missions=listOf(m))
        assertTrue(DispatchAdvice.candidates(s,m,listOf(heroes[0].id)).all{it.percent>=95})
        assertEquals(heroes[0].id,DispatchAdvice.squad(s,m,listOf(heroes[0].id)).first().id)
    }
    @Test fun victoriousReturningBossHasNoRemainingHealth(){
        val config=SeedDatabase.bossMission(SeedDatabase.villains[0])
        val m=Mission(config,0.0,MissionState.RETURNING,remaining=4.0,stage=2,successful=true)
        assertEquals(0f to 0f,BossMath.hp(m))
        assertEquals(0f to 1f,BossMath.hp(m.copy(successful=false)))
    }
}
