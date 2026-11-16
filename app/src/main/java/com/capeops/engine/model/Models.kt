package com.capeops.engine.model
import kotlinx.serialization.Serializable

@Serializable enum class StatAxis { MIGHT, AGILITY, INTELLECT, CHARISMA, ENDURANCE }
@Serializable enum class Temperament { TEAM_PLAYER, LONER, BERSERKER, SKEPTIC }
@Serializable enum class HeroStatus { FATIGUED, INJURED, STRESSED }
@Serializable enum class DeploymentState { READY, EN_ROUTE, EXECUTING, RETURNING, RESTING, BENCHED }
@Serializable enum class MissionType { STANDARD, URGENT, PATROL, CHAIN, BOSS_VILLAIN }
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
@Serializable enum class Rarity(val hire: Int,val salary: Int) { COMMON(150,25), RARE(300,60), EPIC(700,120), LEGENDARY(1400,220), MYTHIC(2800,350) }
@Serializable enum class PowerTag { ELECTRIC, SEISMIC, PSIONIC, SOLAR_FIRE, CYBER_HACK, PHOTON_SHIELD, SHADOW_VOID, GRAVITY, CRYO, CHRONO }
@Serializable enum class SignatureKind { TELEPORT, BASTION, PSI_SCAN, SUPERNOVA, PROTOCOL_FREEZE, LUX_CLEANSE, ABSOLUTE_ZERO, SHADOW_DOUBLE, GRAVITY_STRIKE, CITY_VOICE, AVANGUARD, TIME_LOOP, WALL_CRAWL }
@Serializable data class SignaturePower(val kind: SignatureKind,val name: String,val description: String)
@Serializable data class MissionPowers(val bastion: Boolean=false,val mightBonus: Double=0.0,val executionMultiplier: Double=1.0,
 val intellectBonus: Double=0.0,val zeroAgility: Boolean=false,val zeroEndurance: Boolean=false,val shadowBonus: Double=0.0,val substituteMightHero: String?=null,
 val successFloor: Double=0.0,val safetyBonus: Double=0.0,val rewindArmed: Boolean=false)
@Serializable data class Hero(val id: String, val name: String, val rank: String, val temperament: Temperament,
 val stats: Stats, val perks: Set<String>, val hire: Int, val salary: Int,
 val statuses: Set<HeroStatus> = emptySet(), val deployment: DeploymentState = DeploymentState.READY,
 val timer: Double = 0.0, val consecutive: Int = 0, val xp: Int = 0, val level: Int = 1,
 val statPoints: Int = 0, val perkPoints: Int = 0, val rarity: Rarity = Rarity.COMMON, val powerTag: PowerTag? = null, val signature: SignaturePower? = null, val signatureUsed: Boolean = false, val catalogVersion: Int = 0, val stress: Int = 0,val fatigue: Int = 0, val deploymentsToday: Int = 0, val signatureUses: Int = 0,val intercepted: Boolean=false)
@Serializable data class ChainConfig(val requirements: Stats, val execution: Double = 16.0, val wait: Double = 20.0, val critical: StatAxis? = null, val weights: Stats? = null, val title: String = "")
@Serializable data class BossAura(val name: String,val penalties: Stats,val immuneTags: Set<PowerTag> = emptySet())
@Serializable data class Villain(val id: String,val name: String,val minDay: Int,val district: District,val rank: String,
 val requirements: Stats,val critical: StatAxis,val aura: BossAura,val weaknessPowerTags: Set<PowerTag>,
 val cash: Int,val reputation: Int,val safetyReward: Double,val safetyFail: Double){val weaknessPowerTag: PowerTag get()=weaknessPowerTags.first()}
@Serializable enum class MissionCondition { STORM, ELECTRIC_FIELD, WET_SURFACE, WATER, BLACKOUT, LEAD, HEAVY_LIFTING, SUPERHUMANS, SAND, STEALTH }
@Serializable data class MissionConfig(val id: String, val title: String, val tier: String, val type: MissionType,
 val district: District, val requirements: Stats, val weights: Stats, val critical: StatAxis,
 val maxSlots: Int, val execution: Double, val wait: Double, val cash: Int,
 val reputation: Int, val safetyFail: Double, val safetyIgnore: Double, val chain: ChainConfig? = null, val briefing: String = "", val powers: MissionPowers = MissionPowers(), val boss: Villain? = null,val cityZone: CityZone? = null,val sourceDistrict: District? = null,val conditions: Set<MissionCondition> = emptySet(),val unlocksZone: CityZone? = null,val intelTarget: CityZone?=null)
@Serializable data class DilemmaChoice(val title: String, val axis: StatAxis?, val threshold: Double,
 val perk: String? = null, val isPeacefulOrTactical: Boolean = false,
 val successMod: Double = .15, val failureMod: Double = -.15, val force: Boolean = false)
@Serializable data class DilemmaConfig(val id: String, val title: String, val choices: List<DilemmaChoice>, val description: String = "", val missionTypes: Set<MissionType> = MissionType.entries.toSet())
@Serializable data class Mission(val config: MissionConfig, val spawnAt: Double, val state: MissionState = MissionState.WAITING,
 val remaining: Double = config.wait, val squad: List<String> = emptyList(), val stage: Int = 1,
 val flightDuration: Double? = null, val dilemma: DilemmaConfig? = null, val incomingSquad: List<String> = emptyList(), val interceptionChecked: Boolean = false,val rageChecked: Boolean = false,val dilemmaChecked: Boolean = false, val dilemmaMod: Double = 0.0, val successful: Boolean = false,val interception: Boolean=false,val interceptionTarget: String?=null)
@Serializable enum class ShiftEventType { DISPATCHED, ARRIVED, DILEMMA_RESOLVED, STAGE_COMPLETED, MISSION_SUCCEEDED, MISSION_FAILED, MISSION_IGNORED, RETURNED, REST_STARTED, REST_COMPLETED, SIGNATURE_USED, HERO_REFUSED, HERO_INTERCEPTED }
@Serializable enum class ResolutionReason { SQUAD_EVACUATED, DAY_ENDED_EARLY, WAIT_TIMEOUT, QUEUE_OVERFLOW, SHIFT_ENDED, STAGE2_TIMEOUT, ROLL_FAILED, CHRONO_REWIND }
@Serializable enum class DiceOutcome { CRITICAL_SUCCESS, SUCCESS, PARTIAL_SUCCESS, FAILURE, CRITICAL_FAILURE }
@Serializable data class DiceCheck(val missionId: String,val faces: List<Int>,val face: Int,val modifier: Int,val dc: Int,val advantage: Int=0,
 val choiceIndex: Int?=null,val automatic: Boolean=false,val rerolled: Boolean=false,val presentationRemaining: Double=2.5,val lines: List<String> = emptyList())
@Serializable data class ShiftOpening(val cash: Int,val reputation: Int,val safety: Double)
@Serializable data class ShiftEvent(val at: Double?,val type: ShiftEventType,val missionId: String? = null,
 val title: String = "",val heroIds: List<String> = emptyList(),val stage: Int = 1,
 val cashDelta: Int = 0,val reputationDelta: Int = 0,val safetyDelta: Double = 0.0,
 val successPercent: Int? = null,val roll: Double? = null,val reason: ResolutionReason? = null,
 val choiceTitle: String? = null,val checkPassed: Boolean? = null,val probabilityMod: Double = 0.0,
 val injuredHeroId: String? = null,val duration: Double? = null,val dice: DiceCheck? = null,val diceOutcome: DiceOutcome? = null)
@Serializable data class ShiftState(val heroes: List<Hero>, val missions: List<Mission>, val elapsed: Double = 0.0,
 val cash: Int = 0, val reputation: Int = 0, val safety: Double = 70.0,
 val pairs: Map<String, Int> = emptyMap(), val random: Long = 1L,
 val pendingDilemma: String? = null, val dilemmaQueue: List<String> = emptyList(), val finished: Boolean = false,
 val defeatedDistrictBosses: Set<CityZone> = emptySet(),val queueCapacity: Int = 2,val duration: Double = 180.0,val intakeEndsAt: Double = 155.0,val pacingVersion: Int = 0,val isBossEncounter: Boolean = false,val pendingDice: DiceCheck? = null,val inspiration: Int = 3,val day: Int = 1,val mode: Mode = Mode.CONTRACT,val partials: Int = 0,val rulesVersion: Int = 2, val interceptionUsed: Boolean = false, val assistantNotice: String? = null, val cityReputation: Int = 0,val endedEarly: Boolean = false,val waitFreezeRemaining: Double = 0.0, val frozenMissionIds: Set<String> = emptySet(), val opening: ShiftOpening? = null, val events: List<ShiftEvent> = emptyList(), val reputationFactor: Double = 1.0, val successes: Int = 0, val failures: Int = 0, val hq: String = "standard", val dispatcher: Set<String> = emptySet(),val agencyLevels: Map<String,Int> = emptyMap(),val agencyFunding: Boolean=false,val economyVersion: Int=0,val assistantArt: String?=null,val bossIntel: Map<CityZone,Int> = emptyMap(),val lastInterceptionDay: Int = -100,val awaitingBoss: Boolean=false,val bossRepTargets: Map<CityZone,Int> = emptyMap(),val cheatUnlocks: Set<String> = emptySet(),val cheatZone: CityZone?=null,val isDemo: Boolean=false,val headquartersLevel: Int=1,val retreated: Boolean=false,val practice: Boolean=false,val encounterId: String="")
@Serializable data class ArchivedShift(val day: Int,val mode: Mode,val cash: Int,val reputation: Int,
 val safety: Double,val debtDays: Int,val roster: List<Hero>,val capacity: Int,val alp: Int,
 val outcome: Outcome,val shift: ShiftState)
@Serializable data class CampaignState(val day: Int = 1, val cash: Int = 0, val reputation: Int = 0,
 val safety: Double = 70.0, val debtDays: Int = 0, val roster: List<Hero> = emptyList(),
 val active: List<String> = emptyList(), val capacity: Int = 6, val pairs: Map<String, Int> = emptyMap(),
 val mode: Mode = Mode.CONTRACT, val outcome: Outcome = Outcome.PLAYING, val alp: Int = 0,
 val unlocks: Set<String> = emptySet(), val hq: String = "standard", val dispatcher: Set<String> = emptySet(), val archive: List<ArchivedShift> = emptyList(), val territoryVersion: Int = 0,val defeatedDistrictBosses: Set<CityZone> = emptySet(),val bossCooldowns: Map<CityZone,Int> = emptyMap(),val bossHistory: List<ShiftState> = emptyList(),val inspirationBonus: Int = 0,val eliteMarketUnlocked: Boolean = false,val cityReputation: Int = 0,val agencyLevels: Map<String,Int> = emptyMap(),val revealedBosses: Set<CityZone> = emptySet(),val headquartersLevel: Int=1,val formation: List<String?> = emptyList(),val medkits: Int=0,val balanceVersion: Int=0,val bossIntel: Map<CityZone,Int> = emptyMap(),val milestoneDay: Int?=null,val bossChallengeDays: Map<CityZone,Int> = emptyMap(),val lastInterceptionDay: Int = -100,val bossRepTargets: Map<CityZone,Int> = emptyMap(),val manualClosures: Int=0,val cheatUnlocks: Set<String> = emptySet(),val cheatZone: CityZone?=null,val isDemo: Boolean=false,val tutorialCompleted: Boolean=false,val demoCompleted: Boolean=false)

@Serializable enum class CityZone(val title: String,val requiredRep: Int,val district: District){
 FINANCIAL("Нулевой квартал",0,District.DOWNTOWN),
 GREENWICH("Доки",50,District.SUBURBS),CHINATOWN("Неон-стрит",100,District.DOWNTOWN),HELLS_KITCHEN("Котёл",150,District.INDUSTRIAL_ZONE),
 MIDTOWN("Корп-Плаза",200,District.DOWNTOWN),PARK("Био-Эдем",250,District.SUBURBS),
 WEST_SIDE("Вест-Хайтс",300,District.PORT),EAST_SIDE("Шпиль",350,District.DOWNTOWN),HARLEM("Колизей",400,District.SUBURBS)
}
