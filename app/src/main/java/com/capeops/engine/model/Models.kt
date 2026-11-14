package com.capeops.engine.model
import kotlinx.serialization.Serializable

@Serializable enum class StatAxis { MIGHT, AGILITY, INTELLECT, CHARISMA, ENDURANCE }
@Serializable enum class Temperament { TEAM_PLAYER, LONER, BERSERKER, SKEPTIC }
@Serializable enum class HeroStatus { FATIGUED, INJURED, STRESSED }
@Serializable enum class DeploymentState { READY, EN_ROUTE, EXECUTING, RETURNING, RESTING, BENCHED }
@Serializable enum class MissionType { STANDARD, URGENT, PATROL, CHAIN }
@Serializable enum class District(val flight: Double) { DOWNTOWN(6.0), PORT(9.0), INDUSTRIAL_ZONE(11.0), SUBURBS(14.0) }
@Serializable enum class MissionState { WAITING, EN_ROUTE, EXECUTING, STAGE2_WAIT, RETURNING, SUCCESS, FAILED, IGNORED }
@Serializable enum class Mode { CONTRACT, ENDLESS }
@Serializable enum class Outcome { PLAYING, VICTORY, DEFEAT }
@Serializable data class Stats(val values: List<Double>) {
 init { require(values.size == 5 && values.all { it.isFinite() }) }
 operator fun get(axis: StatAxis) = values[axis.ordinal]
 companion object { fun of(vararg v: Int) = Stats(v.map(Int::toDouble)); fun all(v: Double) = Stats(List(5) { v }) }
}
@Serializable data class Perk(val id: String, val name: String)
@Serializable data class Hero(val id: String, val name: String, val rank: String, val temperament: Temperament,
 val stats: Stats, val perks: Set<String>, val hire: Int, val salary: Int,
 val statuses: Set<HeroStatus> = emptySet(), val deployment: DeploymentState = DeploymentState.READY,
 val timer: Double = 0.0, val consecutive: Int = 0, val xp: Int = 0, val level: Int = 1,
 val statPoints: Int = 0, val perkPoints: Int = 0)
@Serializable data class ChainConfig(val requirements: Stats, val execution: Double = 16.0, val wait: Double = 20.0, val critical: StatAxis? = null, val weights: Stats? = null, val title: String = "")
@Serializable data class MissionConfig(val id: String, val title: String, val tier: String, val type: MissionType,
 val district: District, val requirements: Stats, val weights: Stats, val critical: StatAxis,
 val maxSlots: Int, val execution: Double, val wait: Double, val cash: Int,
 val reputation: Int, val safetyFail: Double, val safetyIgnore: Double, val chain: ChainConfig? = null, val briefing: String = "")
@Serializable data class DilemmaChoice(val title: String, val axis: StatAxis?, val threshold: Double,
 val perk: String? = null, val isPeacefulOrTactical: Boolean = false,
 val successMod: Double = .15, val failureMod: Double = -.15, val force: Boolean = false)
@Serializable data class DilemmaConfig(val id: String, val title: String, val choices: List<DilemmaChoice>, val description: String = "", val missionTypes: Set<MissionType> = MissionType.entries.toSet())
@Serializable data class Mission(val config: MissionConfig, val spawnAt: Double, val state: MissionState = MissionState.WAITING,
 val remaining: Double = config.wait, val squad: List<String> = emptyList(), val stage: Int = 1,
 val dilemma: DilemmaConfig? = null, val incomingSquad: List<String> = emptyList(), val dilemmaChecked: Boolean = false, val dilemmaMod: Double = 0.0, val successful: Boolean = false)
@Serializable enum class ShiftEventType { DISPATCHED, ARRIVED, DILEMMA_RESOLVED, STAGE_COMPLETED, MISSION_SUCCEEDED, MISSION_FAILED, MISSION_IGNORED, RETURNED, REST_STARTED, REST_COMPLETED }
@Serializable enum class ResolutionReason { WAIT_TIMEOUT, QUEUE_OVERFLOW, SHIFT_ENDED, STAGE2_TIMEOUT, ROLL_FAILED }
@Serializable data class ShiftOpening(val cash: Int,val reputation: Int,val safety: Double)
@Serializable data class ShiftEvent(val at: Double?,val type: ShiftEventType,val missionId: String? = null,
 val title: String = "",val heroIds: List<String> = emptyList(),val stage: Int = 1,
 val cashDelta: Int = 0,val reputationDelta: Int = 0,val safetyDelta: Double = 0.0,
 val successPercent: Int? = null,val roll: Double? = null,val reason: ResolutionReason? = null,
 val choiceTitle: String? = null,val checkPassed: Boolean? = null,val probabilityMod: Double = 0.0,
 val injuredHeroId: String? = null,val duration: Double? = null)
@Serializable data class ShiftState(val heroes: List<Hero>, val missions: List<Mission>, val elapsed: Double = 0.0,
 val cash: Int = 0, val reputation: Int = 0, val safety: Double = 70.0,
 val pairs: Map<String, Int> = emptyMap(), val random: Long = 1L,
 val pendingDilemma: String? = null, val dilemmaQueue: List<String> = emptyList(), val finished: Boolean = false,
 val opening: ShiftOpening? = null, val events: List<ShiftEvent> = emptyList(), val reputationFactor: Double = 1.0, val successes: Int = 0, val failures: Int = 0, val hq: String = "standard", val dispatcher: Set<String> = emptySet())
@Serializable data class CampaignState(val day: Int = 1, val cash: Int = 2500, val reputation: Int = 0,
 val safety: Double = 70.0, val debtDays: Int = 0, val roster: List<Hero> = emptyList(),
 val active: List<String> = emptyList(), val capacity: Int = 6, val pairs: Map<String, Int> = emptyMap(),
 val mode: Mode = Mode.CONTRACT, val outcome: Outcome = Outcome.PLAYING, val alp: Int = 0,
 val unlocks: Set<String> = emptySet(), val hq: String = "standard", val dispatcher: Set<String> = emptySet())
