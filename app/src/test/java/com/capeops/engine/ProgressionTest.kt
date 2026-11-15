package com.capeops.engine
import com.capeops.GameUi
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
class ProgressionTest {
 @Test fun saveRoundTripAndDeterministicContinuation(){
 var s=ShiftSimulator.start(CampaignEngine.initial());val m=s.missions.first();s=ShiftSimulator.dispatch(s,m.config.id,listOf(s.heroes.first().id));repeat(10){s=ShiftSimulator.tick(s,.5)}
 val u=GameUi(shift=s,screen="shift",campaign=CampaignEngine.initial());val restored=Json.decodeFromString<GameUi>(Json.encodeToString(u));assertEquals(u,restored);assertEquals(ShiftSimulator.tick(s,.5),ShiftSimulator.tick(restored.shift!!,.5))
 }
 @Test fun treatmentRecruitmentAndCapacity(){
 var c=CampaignEngine.initial().copy(cash=10000);val id=c.roster.first().id;c=c.copy(roster=c.roster.map{it.copy(statuses=setOf(HeroStatus.INJURED,HeroStatus.STRESSED))})
 c=BaseEngine.treat(c,id,HeroStatus.INJURED);assertEquals(9750,c.cash);assertFalse(HeroStatus.INJURED in c.roster.first().statuses);assertTrue(HeroStatus.STRESSED in c.roster.first().statuses)
 c=BaseEngine.recruit(c,SeedDatabase.heroes[3].id);assertEquals(4,c.roster.size)
 c=BaseEngine.recruit(c,SeedDatabase.heroes[4].id);c=BaseEngine.recruit(c,SeedDatabase.heroes[7].id);assertEquals(6,c.roster.size)
 assertEquals(c,BaseEngine.recruit(c,SeedDatabase.heroes[9].id))
 c=BaseEngine.expand(c.copy(headquartersLevel=5));assertEquals(9,c.capacity);c=BaseEngine.expand(c);assertEquals(12,c.capacity)
 c=BaseEngine.recruit(c,SeedDatabase.heroes[9].id);assertEquals(7,c.roster.size);assertEquals(c,BaseEngine.recruit(c,SeedDatabase.heroes[9].id))
 }
 @Test fun pointsMetaAndReserveRecovery(){
 var c=CampaignEngine.initial().copy(alp=500);val id=c.roster[0].id;c=c.copy(roster=c.roster.map{if(it.id==id)it.copy(statPoints=1,perkPoints=1,statuses=setOf(HeroStatus.INJURED))else it})
 c=BaseEngine.stat(c,id,StatAxis.MIGHT);assertEquals(2.0,c.roster[0].stats[StatAxis.MIGHT],0.0);assertEquals(0,c.roster[0].statPoints)
 c=BaseEngine.perk(c,id,"perk_invulnerable");assertEquals(0,c.roster[0].perkPoints);assertTrue("perk_invulnerable" in c.roster[0].perks)
 c=BaseEngine.unlock(c,"tech");c=BaseEngine.unlock(c,"helicopters");assertEquals(250,c.alp);assertEquals(c,BaseEngine.unlock(c,"tech"));c=BaseEngine.hq(c,"tech");c=BaseEngine.dispatcher(c,"helicopters");assertEquals("tech",c.hq);assertTrue("helicopters" in c.dispatcher)
 val s=ShiftState(c.roster.drop(1),emptyList(),cash=10000,safety=50.0,finished=true);val end=CampaignEngine.evening(c,s);assertTrue(end.roster[0].statuses.isEmpty())
 }
 @Test fun endlessRetainsReputationScalingWithTheNewBoundedCallPlan(){
 val c=CampaignEngine.initial().copy(mode=Mode.ENDLESS)
 val shift=ShiftSimulator.start(c.copy(day=4))
 assertEquals(6,shift.missions.size);assertEquals(120.0,shift.duration,0.0)
 assertTrue(shift.missions.all{it.spawnAt<shift.intakeEndsAt})
 assertEquals(1.5,ShiftSimulator.start(c.copy(day=10)).reputationFactor,0.0)
 assertEquals(2.25,ShiftSimulator.start(c.copy(day=19)).reputationFactor,0.0)
 }
}
