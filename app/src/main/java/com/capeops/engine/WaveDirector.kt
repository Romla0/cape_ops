package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow

/** A deterministic feasibility witness; it is not an order given to the player. */
data class PlannedCall(
    val mission: Mission,
    val heroIds: List<String>,
    val dispatchAt: Double,
    val returnAt: Double,
    val availableAgainAt: Map<String, Double>,
    val heroSeconds: Double,
    val successPercent: Int,
    val feasible: Boolean=true
)

object WaveDirector {
    fun capacity(n: Int) = n * 155.0 * .75

    fun squads(heroes: List<Hero>, cap: Int): List<List<Hero>> =
        (1 until (1 shl heroes.size)).map { mask ->
            heroes.filterIndexed { i, _ -> mask and (1 shl i) != 0 }
        }.filter { it.size <= cap && it.none{h->HeroStatus.INJURED in h.statuses} }

    fun schedule(heroes: List<Hero>, day: Int, mode: Mode, hq: String, dispatcher: Set<String>,cityReputation: Int?=null) =
        plan(heroes, day, mode, hq, dispatcher,cityReputation).map { it.mission }

    fun plan(heroes: List<Hero>, day: Int, mode: Mode, hq: String, dispatcher: Set<String>,cityReputation: Int?=null): List<PlannedCall> {
        require(heroes.size in 1..5 && heroes.map { it.id }.distinct().size == heroes.size)
        val crisis = if (mode == Mode.ENDLESS) (day - 1) / 3 else 0
        val crimes = (crisis + 2) / 3
        val tech = (crisis + 1) / 3
        val tiers = if(cityReputation!=null && cityReputation<50)listOf("D","C")else if(cityReputation!=null && cityReputation<300)listOf("D","C","B")else if(cityReputation!=null)listOf("D","C","B","A","S")else when { day < 4 -> listOf("D", "C"); day < 8 -> listOf("D", "C", "B"); else -> listOf("D", "C", "B", "A", "S") }
        val boss=SeedDatabase.bossForDay(day,mode)?.let{val cfg=SeedDatabase.bossMission(it);if(cityReputation==null)cfg else CityProgress.assign(listOf(Mission(cfg,0.0)),cityReputation).first().config}
        val candidates = SeedDatabase.missions.filter { it.tier in tiers }.map { m ->
            fun requirements(stats: Stats) = Stats(stats.values.mapIndexed { i, v -> v + if (i == 2) tech.toDouble() else 0.0 })
            val assigned=if(cityReputation==null)m else CityProgress.assign(listOf(Mission(m,0.0)),cityReputation).first().config
            assigned.copy(requirements = requirements(m.requirements),
                chain = m.chain?.let { it.copy(requirements = requirements(it.requirements)) },
                wait = m.wait * .85.pow(crimes))
        }
        fun recovery(h: Hero) = if ("perk_quick_recovery" in h.perks) 22.5 else 45.0
        // Start with a possible manual rest for fatigued heroes. Predict successes, but never assume a cure for injuries/stress.
        val readyAt = heroes.associate { it.id to if (HeroStatus.FATIGUED in it.statuses) recovery(it) else 0.0 }.toMutableMap()
        val forecast = heroes.associate { it.id to it.copy(statuses = it.statuses - HeroStatus.FATIGUED) }.toMutableMap()
        val deployments = heroes.associate { it.id to 0 }.toMutableMap()
        val useCount = mutableMapOf<String, Int>()
        val result = mutableListOf<PlannedCall>()
        val budget = capacity(heroes.count{HeroStatus.INJURED !in it.statuses}) * 1.15.pow(crimes)
        fun tickCeiling(t: Double) = ceil(t * 2 - 1e-9) / 2
        fun prepared(raw: List<Hero>): List<Hero> {
            val conflict=!HeroRules.hasLux(raw) && raw.any{it.temperament==Temperament.SKEPTIC} && raw.any{it.temperament==Temperament.BERSERKER}
            return raw.map{h->if(conflict && h.temperament in setOf(Temperament.SKEPTIC,Temperament.BERSERKER) && "perk_stress_proof" !in h.perks)h.copy(statuses=h.statuses+HeroStatus.STRESSED)else h}
        }
        fun safeRage(squad: List<Hero>,mission: MissionConfig): Boolean {
            val villain=mission.boss?:return true
            val choices=SeedDatabase.bossDilemma(villain).choices
            val stage=MissionMath.stage(mission,2)
            val index=DilemmaMath.recommend(squad,stage,choices,hq=hq)?:return false
            return DilemmaMath.assess(squad,stage,choices[index],hq=hq).passes
        }
        val bossReserve=if(boss==null)emptySet()else squads(forecast.values.toList(),5).map{prepared(it)}
            .filter{(2*tickCeiling(TravelMath.duration(it,boss.district,hq,dispatcher,boss))+boss.execution+boss.chain!!.execution)*it.size<=budget*.55}
            .maxWithOrNull(compareBy<List<Hero>>{if(safeRage(it,boss))1 else 0}.thenBy{RadarMath.calculate(it,boss,hq=hq).percent}.thenBy{-it.size})?.map{it.id}?.toSet()?:emptySet()
        data class Option(val config: MissionConfig, val squad: List<Hero>, val start: Double, val duration: Double, val percent: Int)
        val phases = listOf(Triple(0.0, 50.0, .25), Triple(50.0, 130.0, .55), Triple(130.0, 155.0, .20))
        for ((phase, range) in phases.withIndex()) {
            var remainingBudget = budget * range.third
            val baseSlots = when (phase) { 0 -> 5; 1 -> 8; else -> 3 }
            val frequency = 1.15.pow(crimes)
            val slots = ceil(baseSlots * frequency).toInt()
            val times=(0 until slots).map{range.first+it*(range.second-range.first)/baseSlots/frequency}.filter{it<range.second}.toMutableList()
            if(phase==1 && boss!=null && times.none{kotlin.math.abs(it-60.0)<1e-8})times+=60.0
            for ((slot,spawn) in times.sorted().withIndex()) {
                if(result.count{it.mission.spawnAt<=spawn && it.dispatchAt>=spawn-1e-8}>=if((cityReputation?:0)>=150)4 else 3)continue
                val bossSlot=phase==1 && boss!=null && kotlin.math.abs(spawn-60.0)<1e-8
                val pool=if(bossSlot)listOf(boss!!)else candidates
                val options = pool.flatMap { mission ->
                    squads(forecast.values.toList(), mission.maxSlots).filter{crew->crew.none{HeroMissionRules.blocked(it,mission)!=null}}.mapNotNull { raw ->
                        val conflict = !HeroRules.hasLux(raw) && raw.any { it.temperament == Temperament.SKEPTIC } && raw.any { it.temperament == Temperament.BERSERKER }
                        val squad = raw.map { h ->
                            if (conflict && h.temperament in listOf(Temperament.SKEPTIC, Temperament.BERSERKER) && "perk_stress_proof" !in h.perks)
                                h.copy(statuses = h.statuses + HeroStatus.STRESSED) else h
                        }
                        val start = tickCeiling(max(spawn, squad.maxOf { readyAt.getValue(it.id) }))
                        if (start >= spawn + mission.wait) return@mapNotNull null
                        val chance = RadarMath.calculate(squad, mission, hq = hq).percent
                        if (!bossSlot && chance < 75) return@mapNotNull null
                        if (!bossSlot && mission.chain != null && RadarMath.calculate(squad, MissionMath.stage(mission,2), hq = hq).percent < 75)
                            return@mapNotNull null
                        val duration = 2 * tickCeiling(TravelMath.duration(squad, mission.district, hq, dispatcher,mission)) +
                            tickCeiling(mission.execution) + (mission.chain?.let { tickCeiling(it.execution) } ?: 0.0)
                        if(!bossSlot && spawn<60.0 && squad.any{h->h.id in bossReserve && start+duration+(if(deployments.getValue(h.id)+1>=HeroRules.fatigueLimit(h))recovery(h)else 0.0)>60.0})return@mapNotNull null
                        if (duration * squad.size > remainingBudget + 1e-9) null else Option(mission, squad, start, duration, chance)
                    }
                }
                // Prefer variety, then a short wait and low hero-second cost; rotate equal candidates by day.
                val ordered = options.sortedWith(compareBy<Option> { useCount[it.config.id] ?: 0 }
                    .thenBy { it.start }.thenBy { it.duration * it.squad.size })
                if (ordered.isEmpty()) {
                    if(bossSlot){
                        val available=heroes.filter{HeroStatus.INJURED !in it.statuses}.minByOrNull{readyAt.getValue(it.id)}
                        if(available==null){result+=PlannedCall(Mission(boss!!.copy(id="d${day}_boss"),60.0),emptyList(),60.0,60.0,emptyMap(),0.0,0,false);continue}
                        val start=tickCeiling(max(spawn,readyAt.getValue(available.id)))
                        val duration=2*tickCeiling(TravelMath.duration(listOf(available),boss!!.district,hq,dispatcher,boss))+boss.execution+boss.chain!!.execution
                        result+=PlannedCall(Mission(boss.copy(id="d${day}_boss"),60.0),listOf(available.id),start,start+duration,mapOf(available.id to start+duration),duration,RadarMath.calculate(listOf(available),boss,hq=hq).percent,false)
                        readyAt[available.id]=start+duration
                    }
                    continue
                }
                val bestUses = useCount[ordered.first().config.id] ?: 0
                val shortlist = ordered.filter { (useCount[it.config.id] ?: 0) == bestUses }.take(4)
                val chosen = if(bossSlot)options.maxWithOrNull(compareBy<Option>{if(safeRage(it.squad,it.config))1 else 0}.thenBy{it.percent}.thenBy{-it.duration*it.squad.size})!!else shortlist[(day + phase + slot) % shortlist.size]
                val cost = chosen.duration * chosen.squad.size
                remainingBudget -= cost
                val returnAt = chosen.start + chosen.duration
                val availability = chosen.squad.associate { h ->
                    val count = deployments.getValue(h.id) + 1
                    val needsRest = count >= HeroRules.fatigueLimit(h)
                    deployments[h.id] = if (needsRest) 0 else count
                    forecast[h.id] = h
                    val available = returnAt + if (needsRest) recovery(h) else 0.0
                    readyAt[h.id] = available
                    h.id to available
                }
                useCount[chosen.config.id] = (useCount[chosen.config.id] ?: 0) + 1
                result += PlannedCall(Mission(chosen.config.copy(id = "d${day}_p${phase}_$slot"), spawn),
                    chosen.squad.map { it.id }, chosen.start, returnAt, availability, cost, chosen.percent)
            }
        }
        return result
    }
}
