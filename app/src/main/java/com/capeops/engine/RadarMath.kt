package com.capeops.engine
import com.capeops.engine.model.*
import kotlin.math.*
fun pairKey(a: String,b: String) = listOf(a,b).sorted().joinToString("|")
data class RadarResult(val effective: List<Stats>, val base: Stats, val team: Stats, val coverage: Stats,
 val weighted: Double, val capped: Double, val probability: Double, val percent: Int, val criticalDeficit: Boolean,val bossSuppressed: Boolean=false,val bossBonus: Double=0.0)
object RadarMath {
 fun effective(squad: List<Hero>, hq: String = "standard",mission: MissionConfig?=null,diceRules: Boolean=false,agency: Map<String,Int> = emptyMap()): List<Stats> {
 val n=squad.size
 val aura=if(diceRules)0.0 else if(n>=2 && squad.any{it.id=="hero_aegis_prime"})1.5 else if(n>=3 && squad.any{it.temperament==Temperament.TEAM_PLAYER})1.0 else 0.0
 val conflict=!HeroRules.hasLux(squad) && squad.any{it.temperament==Temperament.SKEPTIC} && squad.any{it.temperament==Temperament.BERSERKER}
 return squad.map { h -> Stats(StatAxis.entries.map { a ->
 var v=h.stats[a]+AgencyEngine.stat(agency,a)+aura+HeroMissionRules.statDelta(h,mission,a)
 if((hq=="tech" && a==StatAxis.INTELLECT)||(hq=="media" && a==StatAxis.CHARISMA))v+=1
 if(!diceRules && "perk_telepathy" in h.perks && a==StatAxis.CHARISMA)v+=2
 if("perk_static_shield" in h.perks)v+=when(a){StatAxis.ENDURANCE->1.5;StatAxis.MIGHT->1.0;else->0.0}
 if("perk_team_haste" in h.perks && a==StatAxis.AGILITY)v+=1.5
 if("perk_solo_surge" in h.perks && n==1)v+=1.5
 if("perk_tactical_genius" in h.perks && a==StatAxis.INTELLECT)v+=2
 if(HeroStatus.FATIGUED in h.statuses)v-=1.5
 if(HeroStatus.INJURED in h.statuses && a in listOf(StatAxis.MIGHT,StatAxis.AGILITY))v-=2.5
 if(HeroStatus.STRESSED in h.statuses && a in listOf(StatAxis.INTELLECT,StatAxis.CHARISMA))v-=2
 when(h.temperament){
 Temperament.LONER->if(!diceRules)v+=if(n==1)2.5 else -(n-1).toDouble()
 Temperament.BERSERKER->if(HeroStatus.INJURED in h.statuses && a in listOf(StatAxis.MIGHT,StatAxis.ENDURANCE))v+=2
 Temperament.SKEPTIC->if(a==StatAxis.INTELLECT && squad.count{it.temperament==Temperament.SKEPTIC}>=2)v+=1.5
 else->Unit }
 if(!diceRules && conflict && h.temperament in listOf(Temperament.SKEPTIC,Temperament.BERSERKER) && "perk_stress_proof" !in h.perks)v-=1.5
 if(mission?.boss!=null && !BossMath.suppressed(squad,mission.boss) && HeroRules.tag(h) !in mission.boss.aura.immuneTags)v+=mission.boss.aura.penalties[a]
 max(0.0,v)
 }) }
 }
 fun synergy(squad: List<Hero>, pairs: Map<String,Int>): Double {
 var bonus=0.0
 for(i in squad.indices)for(j in i+1 until squad.size){val wins=pairs[pairKey(squad[i].id,squad[j].id)]?:0;bonus+=when{wins>=7->1.5;wins>=4->1.0;wins>=2->.5;else->0.0}}
 return min(1.5,bonus)
 }
 fun calculate(squad: List<Hero>, mission: MissionConfig, pairs: Map<String,Int> = emptyMap(), hq: String = "standard", dilemmaMod: Double = 0.0,agency: Map<String,Int> = emptyMap()): RadarResult {
 require(squad.isNotEmpty());require(abs(mission.weights.values.sum()-1)<1e-8)
 val eff=effective(squad,hq,mission,agency=agency)
 val base=Stats(StatAxis.entries.map{a->eff.map{it[a]}.average().coerceIn(0.0,10.0)})
 val bonus=synergy(squad,pairs)
 val power=mission.powers
 val substitute=squad.indexOfFirst{it.id==power.substituteMightHero}.takeIf{it>=0}?.let{eff[it][StatAxis.MIGHT]}
 val team=Stats(base.values.mapIndexed{i,v->
 var value=v+bonus+if(i==StatAxis.MIGHT.ordinal)power.mightBonus else 0.0
 if(substitute!=null && value<mission.requirements.values[i])value=max(value,substitute)
 value.coerceIn(0.0,10.0)})
 val coverage=Stats(StatAxis.entries.map{if(mission.requirements[it]==0.0)1.0 else (team[it]/mission.requirements[it]).coerceIn(0.0,1.0)})
 val weighted=StatAxis.entries.sumOf{mission.weights[it]*coverage[it]}
 val deficit=coverage[mission.critical]<.5 && !(mission.critical==StatAxis.INTELLECT && squad.any{"perk_tactical_genius" in it.perks})
 val capped=if(deficit)min(weighted,.7)else weighted
 val bossSuppressed=BossMath.suppressed(squad,mission.boss)
 val bossBonus=if(bossSuppressed).15 else 0.0
 val p=max(power.successFloor,capped+dilemmaMod+power.shadowBonus+bossBonus-squad.map{it.fatigue}.average()*.003).coerceIn(.05,1.0)
 return RadarResult(eff,base,team,coverage,weighted,capped,p,(100*p).roundToInt(),deficit,bossSuppressed,bossBonus)
 }
}
object TravelMath {
 fun duration(squad: List<Hero>, district: District, hq: String = "standard", dispatcher: Set<String> = emptySet(),mission: MissionConfig?=null,agency: Map<String,Int> = emptyMap()): Double {
 require(squad.isNotEmpty())
 val agility=RadarMath.effective(squad,hq,mission,agency=agency).map{it[StatAxis.AGILITY]}.average()
 val speed=if(squad.any{("perk_speedster_travel" in it.perks && MissionCondition.WET_SURFACE !in (mission?.conditions?:emptySet())) || (squad.size>=2 && "perk_team_haste" in it.perks)}) .6 else 1.0
 return max(2.0,district.flight*(1-.04*agility)*speed*(if("helicopters" in dispatcher).85 else 1.0)*AgencyEngine.travel(agency))
 }
}
