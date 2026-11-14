package com.capeops.engine
import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import org.junit.Assert.*
import org.junit.Test
class RadarMathTest {
 private val plain=SeedDatabase.heroes[0].copy(stats=Stats.all(5.0),perks=emptySet(),temperament=Temperament.TEAM_PLAYER)
 private val mission=SeedDatabase.missions[0].copy(requirements=Stats.all(10.0),weights=Stats(listOf(.05,.05,.8,.05,.05)),critical=StatAxis.MIGHT)
 private fun eq(a: Double,b: Double)=assertEquals(a,b,1e-8)
 @Test fun sevenStepsAndCriticalCap(){
 val h=plain.copy(stats=Stats(listOf(1.0,10.0,10.0,10.0,10.0)))
 val r=RadarMath.calculate(listOf(h),mission,dilemmaMod=.1)
 eq(1.0,r.effective[0][StatAxis.MIGHT]);eq(1.0,r.base[StatAxis.MIGHT]);eq(.1,r.coverage[StatAxis.MIGHT]);eq(.955,r.weighted);eq(.7,r.capped);eq(.8,r.probability);assertEquals(80,r.percent);assertTrue(r.criticalDeficit)
 }
 @Test fun lonerBeforeAverage(){val h=plain.copy(temperament=Temperament.LONER);eq(7.5,RadarMath.effective(listOf(h))[0][StatAxis.MIGHT]);eq(4.0,RadarMath.effective(listOf(h,plain))[0][StatAxis.MIGHT]);eq(4.0,RadarMath.calculate(listOf(h,plain.copy(temperament=Temperament.LONER)),mission).base[StatAxis.MIGHT])}
 @Test fun auraDoesNotStack(){eq(6.0,RadarMath.effective(List(3){plain})[0][StatAxis.MIGHT]);eq(5.0,RadarMath.effective(List(2){plain})[0][StatAxis.MIGHT])}
 @Test fun conflictAndImmunity(){val s=plain.copy(temperament=Temperament.SKEPTIC);val b=plain.copy(temperament=Temperament.BERSERKER);eq(3.5,RadarMath.effective(listOf(s,b))[0][StatAxis.MIGHT]);eq(5.0,RadarMath.effective(listOf(s.copy(perks=setOf("perk_stress_proof")),b))[0][StatAxis.MIGHT])}
 @Test fun statusesBerserkerAndSkeptics(){val b=plain.copy(temperament=Temperament.BERSERKER,statuses=setOf(HeroStatus.INJURED,HeroStatus.FATIGUED,HeroStatus.STRESSED));val r=RadarMath.effective(listOf(b))[0];eq(3.0,r[StatAxis.MIGHT]);eq(1.0,r[StatAxis.AGILITY]);eq(1.5,r[StatAxis.INTELLECT]);eq(5.5,r[StatAxis.ENDURANCE]);val s=plain.copy(temperament=Temperament.SKEPTIC);eq(6.5,RadarMath.effective(listOf(s,s))[0][StatAxis.INTELLECT])}
 @Test fun synergyAfterMeanAndClamps(){val a=plain.copy(id="a");val b=plain.copy(id="b");for((wins,bonus) in listOf(0 to 0.0,1 to 0.0,2 to .5,4 to 1.0,7 to 1.5)){val r=RadarMath.calculate(listOf(a,b),mission,mapOf(pairKey("a","b") to wins));eq(5+bonus,r.team[StatAxis.MIGHT])};eq(1.5,RadarMath.synergy(listOf(a,b,plain.copy(id="c")),mapOf("a|b" to 7,"a|c" to 7)));eq(10.0,RadarMath.calculate(listOf(a.copy(stats=Stats.all(20.0))),mission).base[StatAxis.MIGHT])}
 @Test fun tacticalAndZeroRequirements(){val m=mission.copy(critical=StatAxis.INTELLECT,requirements=Stats(listOf(0.0,0.0,10.0,0.0,0.0)));val h=plain.copy(stats=Stats.all(0.0),perks=setOf("perk_tactical_genius"));val r=RadarMath.calculate(listOf(h),m);assertFalse(r.criticalDeficit);eq(1.0,r.coverage[StatAxis.MIGHT]);eq(.05,RadarMath.calculate(listOf(h),m,dilemmaMod=-10.0).probability);eq(1.0,RadarMath.calculate(listOf(h),m,dilemmaMod=10.0).probability)}
 @Test fun perkAndTravelFormula(){val h=plain.copy(perks=setOf("perk_telepathy","perk_static_shield","perk_solo_surge","perk_team_haste"));val r=RadarMath.effective(listOf(h),"tech")[0];eq(8.0,r[StatAxis.ENDURANCE]);eq(7.5,r[StatAxis.INTELLECT]);eq(8.5,r[StatAxis.CHARISMA]);eq(6*.8,TravelMath.duration(listOf(plain),District.DOWNTOWN));eq(6*.8*.6*.85,TravelMath.duration(listOf(plain.copy(perks=setOf("perk_speedster_travel"))),District.DOWNTOWN,dispatcher=setOf("helicopters")));eq(2.0,TravelMath.duration(listOf(plain.copy(stats=Stats.all(100.0))),District.PORT))}

 @Test fun bossAuraIsAppliedBeforeAveragingAndWeaknessAddsFifteenPoints(){
 val boss=SeedDatabase.villains[0];val mission=SeedDatabase.bossMission(boss)
 val h=plain.copy(id="probe",stats=Stats.all(8.0),powerTag=PowerTag.SEISMIC)
 val debuffed=RadarMath.calculate(listOf(h),mission)
 eq(6.5,debuffed.effective[0][StatAxis.INTELLECT]);assertFalse(debuffed.bossSuppressed)
 val counter=h.copy(powerTag=PowerTag.ELECTRIC);val result=RadarMath.calculate(listOf(counter),mission)
 eq(8.0,result.effective[0][StatAxis.INTELLECT]);assertTrue(result.bossSuppressed);eq(.15,result.bossBonus)
 eq(.15,RadarMath.calculate(listOf(counter,counter.copy(id="second")),mission).bossBonus)
 }
 @Test fun legendaryPhotonAndChronoCounterAnyVillain(){
 val m=SeedDatabase.bossMission(SeedDatabase.villains[1]);val h=plain.copy(id="probe",powerTag=PowerTag.PHOTON_SHIELD,rarity=Rarity.LEGENDARY)
 assertTrue(RadarMath.calculate(listOf(h),m).bossSuppressed);assertFalse(RadarMath.calculate(listOf(h.copy(rarity=Rarity.RARE)),m).bossSuppressed)
 assertTrue(RadarMath.calculate(listOf(h.copy(powerTag=PowerTag.CHRONO)),m).bossSuppressed)
 }
}
