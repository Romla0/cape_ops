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
    val successPercent: Int
)

object WaveDirector {
    fun capacity(n: Int) = n * 155.0 * .75

    fun squads(heroes: List<Hero>, cap: Int): List<List<Hero>> =
        (1 until (1 shl heroes.size)).map { mask ->
            heroes.filterIndexed { i, _ -> mask and (1 shl i) != 0 }
        }.filter { it.size <= cap }

    fun schedule(heroes: List<Hero>, day: Int, mode: Mode, hq: String, dispatcher: Set<String>) =
        plan(heroes, day, mode, hq, dispatcher).map { it.mission }

    fun plan(heroes: List<Hero>, day: Int, mode: Mode, hq: String, dispatcher: Set<String>): List<PlannedCall> {
        require(heroes.size in 1..5 && heroes.map { it.id }.distinct().size == heroes.size)
        val crisis = if (mode == Mode.ENDLESS) (day - 1) / 3 else 0
        val crimes = (crisis + 2) / 3
        val tech = (crisis + 1) / 3
        val tiers = when { day < 4 -> listOf("D", "C"); day < 8 -> listOf("D", "C", "B"); else -> listOf("D", "C", "B", "A", "S") }
        val candidates = SeedDatabase.missions.filter { it.tier in tiers }.map { m ->
            fun requirements(stats: Stats) = Stats(stats.values.mapIndexed { i, v -> v + if (i == 2) tech.toDouble() else 0.0 })
            m.copy(requirements = requirements(m.requirements),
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
        val budget = capacity(heroes.size) * 1.15.pow(crimes)
        fun tickCeiling(t: Double) = ceil(t * 2 - 1e-9) / 2
        data class Option(val config: MissionConfig, val squad: List<Hero>, val start: Double, val duration: Double, val percent: Int)
        val phases = listOf(Triple(0.0, 50.0, .25), Triple(50.0, 130.0, .55), Triple(130.0, 155.0, .20))
        for ((phase, range) in phases.withIndex()) {
            var remainingBudget = budget * range.third
            val baseSlots = when (phase) { 0 -> 5; 1 -> 8; else -> 3 }
            val frequency = 1.15.pow(crimes)
            val slots = ceil(baseSlots * frequency).toInt()
            for (slot in 0 until slots) {
                val spawn = range.first + slot * (range.second - range.first) / baseSlots / frequency
                if (spawn >= range.second) continue
                val options = candidates.flatMap { mission ->
                    squads(forecast.values.toList(), mission.maxSlots).mapNotNull { raw ->
                        val conflict = raw.any { it.temperament == Temperament.SKEPTIC } && raw.any { it.temperament == Temperament.BERSERKER }
                        val squad = raw.map { h ->
                            if (conflict && h.temperament in listOf(Temperament.SKEPTIC, Temperament.BERSERKER) && "perk_stress_proof" !in h.perks)
                                h.copy(statuses = h.statuses + HeroStatus.STRESSED) else h
                        }
                        val start = tickCeiling(max(spawn, squad.maxOf { readyAt.getValue(it.id) }))
                        if (start >= spawn + mission.wait) return@mapNotNull null
                        val chance = RadarMath.calculate(squad, mission, hq = hq).percent
                        if (chance < 75) return@mapNotNull null
                        if (mission.chain != null && RadarMath.calculate(squad, mission.copy(requirements = mission.chain.requirements), hq = hq).percent < 75)
                            return@mapNotNull null
                        val duration = 2 * tickCeiling(TravelMath.duration(squad, mission.district, hq, dispatcher)) +
                            tickCeiling(mission.execution) + (mission.chain?.let { tickCeiling(it.execution) } ?: 0.0)
                        if (duration * squad.size > remainingBudget + 1e-9) null else Option(mission, squad, start, duration, chance)
                    }
                }
                // Prefer variety, then a short wait and low hero-second cost; rotate equal candidates by day.
                val ordered = options.sortedWith(compareBy<Option> { useCount[it.config.id] ?: 0 }
                    .thenBy { it.start }.thenBy { it.duration * it.squad.size })
                if (ordered.isEmpty()) continue
                val bestUses = useCount[ordered.first().config.id] ?: 0
                val shortlist = ordered.filter { (useCount[it.config.id] ?: 0) == bestUses }.take(4)
                val chosen = shortlist[(day + phase + slot) % shortlist.size]
                val cost = chosen.duration * chosen.squad.size
                remainingBudget -= cost
                val returnAt = chosen.start + chosen.duration
                val availability = chosen.squad.associate { h ->
                    val count = deployments.getValue(h.id) + 1
                    val needsRest = count >= 2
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
