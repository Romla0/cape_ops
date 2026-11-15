package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import org.junit.Assert.*
import org.junit.Test

class MarketEngineTest {
    private val initial=CampaignEngine.initial().copy(cash=2500)

    @Test fun paidRerollChangesTheCandidateSetAndChargesOnce() {
        for(seed in 0..30){
            val first=MarketEngine.refresh(initial,emptyList(),seed)
            assertEquals(initial.cash,first.campaign.cash)
            val next=MarketEngine.refresh(first.campaign,first.offers,first.seed,reroll=true)
            assertNotEquals(first.offers.toSet(),next.offers.toSet())
            assertEquals(initial.cash-100,next.campaign.cash)
            assertEquals(3,next.offers.distinct().size)
        }
    }

    @Test fun emptyOrExhaustedMarketNeverCharges() {
        val all=initial.copy(roster=SeedDatabase.heroes,capacity=12)
        assertEquals(all,MarketEngine.refresh(all,emptyList(),2,reroll=true).campaign)
        val last=initial.copy(roster=SeedDatabase.heroes.take(8),capacity=12)
        val refresh=MarketEngine.refresh(last,emptyList(),2,axis=StatAxis.INTELLECT)
        assertEquals(last.cash,refresh.campaign.cash)
        assertEquals(setOf("hero_siren_nova"),refresh.offers.toSet())
    }

    @Test fun scoutFindsTheBestUnhiredHeroesAndDoesNotChargeForIdenticalResults() {
        val first=MarketEngine.refresh(initial,emptyList(),0,axis=StatAxis.INTELLECT)
        val expected=MarketEngine.available(initial).sortedWith(compareByDescending<Hero>{it.stats[StatAxis.INTELLECT]}.thenBy{it.id}).take(3).map{it.id}
        assertEquals(expected,first.offers)
        assertEquals(initial.cash-300,first.campaign.cash)
        val same=MarketEngine.refresh(first.campaign,first.offers,first.seed,axis=StatAxis.INTELLECT)
        assertEquals(first.campaign,same.campaign)
        assertEquals(first.seed,same.seed)
    }

    @Test fun insufficientFundsAndUnlistedCandidatesCannotSpendMoney() {
        val poor=initial.copy(cash=99)
        val offers=MarketEngine.refresh(initial,emptyList(),0).offers
        val blocked=MarketEngine.refresh(poor,offers,1,reroll=true)
        assertEquals(poor,blocked.campaign);assertEquals(offers,blocked.offers)
        val unlisted=MarketEngine.available(initial).first{it.id !in offers}
        assertEquals(initial,MarketEngine.hire(initial,offers,1,unlisted.id).campaign)
    }

    @Test fun hireRespectsCapacityAndRevealsTheLastCandidatesWithoutARerollFee() {
        var c=initial.copy(cash=10000,capacity=9)
        var result=MarketEngine.refresh(c,emptyList(),0)
        val id=result.offers.first();result=MarketEngine.hire(c,result.offers,result.seed,id)
        assertEquals(c.cash-SeedDatabase.heroes.first{it.id==id}.hire,result.campaign.cash)
        assertFalse(id in result.offers)
        c=result.campaign
        val second=result.offers.first();result=MarketEngine.hire(c,result.offers,result.seed,second)
        assertEquals(MarketEngine.available(result.campaign).map{it.id}.toSet(),result.offers.toSet())
        val full=result.campaign.copy(capacity=result.campaign.roster.size)
        assertEquals(full,MarketEngine.hire(full,result.offers,result.seed,result.offers.first()).campaign)
    }

    @Test fun cappedStatsAndInvalidHeadquartersCannotConsumeProgress() {
        val h=initial.roster.first().copy(stats=Stats.all(10.0),statPoints=1)
        val c=initial.copy(roster=listOf(h),unlocks=setOf("helicopters"))
        assertEquals(c,BaseEngine.stat(c,h.id,StatAxis.MIGHT))
        assertEquals(c,BaseEngine.hq(c,"helicopters"))
        assertEquals(c,BaseEngine.hq(c,"unknown"))
    }

    @Test fun newRunWarningDetectsCampaignProgressButNotPersistentLicenseSettings() {
        assertFalse(CampaignEngine.hasProgress(CampaignEngine.initial(),false))
        assertFalse(CampaignEngine.hasProgress(CampaignEngine.initial().copy(alp=500,unlocks=setOf("tech"),hq="tech"),false))
        assertTrue(CampaignEngine.hasProgress(initial,true))
        assertTrue(CampaignEngine.hasProgress(initial.copy(cash=2400),false))
        assertFalse(CampaignEngine.hasProgress(initial.copy(outcome=Outcome.VICTORY),true))
    }

    @Test fun openingTheBaseKeepsExistingOffersAndNormalizesLegacyOwnedIdsForFree() {
        val first=MarketEngine.refresh(initial,emptyList(),0)
        val reopened=MarketEngine.refresh(initial,first.offers,first.seed)
        assertEquals(first.offers,reopened.offers)
        assertEquals(first.seed,reopened.seed)
        assertEquals(initial,reopened.campaign)
        val legacy=initial.copy(roster=SeedDatabase.heroes.take(7),capacity=9)
        val stale=listOf(SeedDatabase.heroes[5].id,SeedDatabase.heroes[6].id,SeedDatabase.heroes[7].id)
        val normalized=MarketEngine.refresh(legacy,stale,first.seed)
        assertEquals(legacy,normalized.campaign)
        assertEquals(setOf("hero_wraith_zero","hero_siren_nova"),normalized.offers.toSet())
    }
}
