package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import org.junit.Assert.*
import org.junit.Test

class SignaturePowerTest {
    private fun hero(id: String)=SeedDatabase.heroes.first{it.id=="hero_$id"}
    private fun state(vararg heroes: Hero,phase: MissionState=MissionState.EXECUTING): ShiftState {
        val config=SeedDatabase.missions[0].copy(id="power_test",maxSlots=5,execution=20.0)
        return ShiftState(heroes.map{it.copy(deployment=if(phase==MissionState.EN_ROUTE)DeploymentState.EN_ROUTE else DeploymentState.EXECUTING)},
            listOf(Mission(config,0.0,phase,remaining=12.0,squad=heroes.map{it.id},dilemmaChecked=true)))
    }
    private fun use(s: ShiftState,h: Hero)=SignatureEngine.activate(s,s.missions[0].config.id,h.id)

    @Test fun catalogRarityPricesAndLegendaryGateAreExact() {
        assertEquals(13,SeedDatabase.heroes.size)
        assertEquals(13,SeedDatabase.heroes.map{it.id}.toSet().size)
        SeedDatabase.heroes.forEach{assertEquals(it.rarity.hire,it.hire);assertEquals(it.rarity.salary,it.salary);assertNotNull(it.signature);assertNotNull(it.powerTag)}
        assertEquals(750,Rarity.RARE.hire);assertEquals(500,Rarity.EPIC.salary);assertEquals(3200,Rarity.LEGENDARY.hire)
        val c=CampaignEngine.initial().copy(cash=5000)
        assertFalse(MarketEngine.available(c).any{it.rarity==Rarity.LEGENDARY})
        assertEquals(4,MarketEngine.available(c.copy(reputation=120)).count{it.rarity==Rarity.LEGENDARY})
        assertEquals(2,MarketEngine.available(c.copy(reputation=120)).count{it.rarity==Rarity.MYTHIC})
        assertEquals(6400,Rarity.MYTHIC.hire)
        listOf("hero_chronos_rex","hero_aegis_prime").forEach{id->val h=SeedDatabase.heroes.first{it.id==id};assertEquals(Rarity.MYTHIC,h.rarity);assertEquals("S",h.rank);assertEquals(c,BaseEngine.recruit(c.copy(reputation=120),id).copy(reputation=c.reputation))}
        val elite=MarketEngine.elite(c,0);assertEquals(4500,elite.campaign.cash);assertEquals(6,elite.offers.size)
        assertEquals(elite.campaign,MarketEngine.elite(elite.campaign,elite.seed).campaign)
    }
    @Test fun voltTeleportsTheSquadAndCannotRepeat() {
        val h=hero("volt_runner");val s=use(state(h,hero("granite"),phase=MissionState.EN_ROUTE),h)
        assertEquals(MissionState.EXECUTING,s.missions[0].state)
        assertTrue(s.heroes.all{it.deployment==DeploymentState.EXECUTING})
        assertTrue(s.heroes[0].signatureUsed);assertEquals(s,use(s,h))
    }
    @Test fun granitePreventsInjuryAndSafetyLossOnFailure() {
        val h=hero("granite").copy(stats=Stats.all(0.0),perks=emptySet(),temperament=Temperament.TEAM_PLAYER)
        var s=use(state(h),h);s=s.copy(missions=s.missions.map{it.copy(config=it.config.copy(requirements=Stats.all(10.0)),remaining=.1,dilemmaChecked=true)})
        s=ShiftSimulator.tick(s,.1)
        assertEquals(1,s.failures);assertEquals(70.0,s.safety,0.0);assertTrue(s.heroes[0].statuses.isEmpty())
    }
    @Test fun whisperWinsEvenALockedImpossibleDilemma() {
        val h=hero("whisper").copy(stats=Stats.all(0.0),statuses=setOf(HeroStatus.STRESSED))
        var s=state(h);val d=DilemmaConfig("d","test",listOf(DilemmaChoice("Мирно",StatAxis.CHARISMA,10.0,isPeacefulOrTactical=true,successMod=.25)))
        s=s.copy(pendingDilemma="power_test",missions=s.missions.map{it.copy(dilemma=d)})
        val next=use(s,h);assertNull(next.pendingDilemma);assertEquals(.25,next.missions[0].dilemmaMod,0.0);assertTrue(next.heroes[0].signatureUsed)
    }
    @Test fun blazeHalvesExecutionAndAddsThreeMight() {
        val h=hero("blaze_fist");val before=state(h);val after=use(before,h)
        assertEquals(6.0,after.missions[0].remaining,0.0);assertEquals(10.0,ShiftSimulator.config(after.missions[0]).execution,0.0)
        val a=RadarMath.calculate(after.heroes,ShiftSimulator.config(after.missions[0])).team[StatAxis.MIGHT]
        val b=RadarMath.calculate(before.heroes,before.missions[0].config).team[StatAxis.MIGHT]
        assertEquals((b+3).coerceAtMost(10.0),a,0.0)
    }
    @Test fun cyberFreezesOnlyCurrentlyWaitingCallsAndClockKeepsRunning() {
        val h=hero("cyber_owl");var s=state(h)
        val waiting=Mission(SeedDatabase.missions[0].copy(id="wait"),0.0,remaining=20.0)
        val future=waiting.copy(config=waiting.config.copy(id="future"),spawnAt=1.0)
        s=use(s.copy(missions=s.missions+waiting+future),h)
        repeat(10){s=ShiftSimulator.tick(s,.5)}
        assertEquals(5.0,s.elapsed,0.0);assertEquals(20.0,s.missions[1].remaining,0.0)
        assertTrue(s.missions[2].remaining<20.0)
    }
    @Test fun luxSuppressesConflictsAndCleansTheSquad() {
        val h=hero("paladin_lux");val b=hero("blaze_fist");val skeptic=hero("cyber_owl")
        val withLux=RadarMath.effective(listOf(h,b,skeptic))[1][StatAxis.MIGHT]
        val without=RadarMath.effective(listOf(h.copy(id="generic"),b,skeptic))[1][StatAxis.MIGHT]
        assertEquals(1.5,withLux-without,1e-8)
        val s=use(state(h,b.copy(statuses=setOf(HeroStatus.STRESSED,HeroStatus.FATIGUED))),h)
        assertTrue(s.heroes.all{HeroStatus.STRESSED !in it.statuses && HeroStatus.FATIGUED !in it.statuses})
    }
    @Test fun cryoWraithTitanAndAegisApplyTheirDistinctRadarEffects() {
        val cryo=hero("cryo_valkyrie");assertEquals(0.0,ShiftSimulator.config(use(state(cryo),cryo).missions[0]).requirements[StatAxis.ENDURANCE],0.0)
        val wraith=hero("wraith_zero");assertEquals(.15,use(state(wraith),wraith).missions[0].config.powers.shadowBonus,0.0)
        val titan=hero("titan_rex");val t=use(state(titan),titan);val stats=RadarMath.calculate(t.heroes,t.missions[0].config.copy(requirements=Stats.all(10.0))).team
        assertEquals(stats[StatAxis.MIGHT],stats[StatAxis.INTELLECT],0.0)
        val aegis=hero("aegis_prime").copy(stats=Stats.all(0.0),perks=emptySet());val a=use(state(aegis),aegis)
        assertEquals(95,RadarMath.calculate(a.heroes,a.missions[0].config.copy(requirements=Stats.all(10.0)),dilemmaMod=-1.0).percent)
    }
    @Test fun sirenPayoutAndRescueUseTheSpecifiedBonuses() {
        val h=hero("siren_nova");var s=use(state(h),h)
        s=s.copy(safety=50.0,missions=s.missions.map{it.copy(config=it.config.copy(requirements=Stats.all(0.0),cash=300,reputation=8),remaining=.1,dilemmaChecked=true)})
        s=ShiftSimulator.tick(s,.1);assertEquals(390,s.cash);assertEquals(13,s.reputation);assertEquals(60.0,s.safety,0.0)
    }
    @Test fun chronosRewindsOnceAndFatigueWaitsUntilTheFourthReturn() {
        val h=hero("chronos_rex").copy(stats=Stats.all(0.0))
        var s=state(h);s=s.copy(missions=s.missions.map{it.copy(config=it.config.copy(requirements=Stats.all(10.0)),remaining=.1,dilemmaChecked=true)})
        s=ShiftSimulator.tick(s,.1);assertEquals(1,s.successes);assertTrue(s.heroes[0].signatureUsed)
        assertEquals(ResolutionReason.CHRONO_REWIND,s.events.first{it.type==ShiftEventType.MISSION_SUCCEEDED}.reason)
        assertEquals(4,HeroRules.fatigueLimit(h))
        val failed=state(h.copy(signatureUsed=true)).let{it.copy(missions=it.missions.map{m->m.copy(config=m.config.copy(requirements=Stats.all(10.0)),remaining=.1,dilemmaChecked=true)})}
        assertEquals(1,ShiftSimulator.tick(failed,.1).failures)
    }
    @Test fun migrationPreservesLearnedStatsAndLegacyOracleOwnership() {
        val old=hero("volt_runner").copy(stats=Stats.of(4,8,4,4,3),signature=null,rarity=Rarity.COMMON)
        val migrated=HeroRules.upgrade(old);assertEquals(4.0,migrated.stats[StatAxis.MIGHT],0.0);assertEquals(8.0,migrated.stats[StatAxis.AGILITY],0.0)
        val oracle=old.copy(id="hero_oracle_x",name="Оракул Икс")
        assertEquals("hero_oracle_x",HeroRules.upgrade(oracle).id);assertNotNull(HeroRules.upgrade(oracle).signature)
    }
}
