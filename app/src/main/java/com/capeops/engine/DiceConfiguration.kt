package com.capeops.engine
import kotlinx.serialization.*

@Serializable data class DiceConfiguration(
 @SerialName("schema_version") val schemaVersion: String="2.0",
 @SerialName("die_type") val dieType: String="d20",
 @SerialName("calibration_profile") val calibrationProfile: String="dispatch",
 @SerialName("dc_by_tier") val dcByTier: Map<String,Int> = mapOf("D" to 9,"C" to 11,"B" to 14,"A" to 17,"S" to 20),
 @SerialName("dc_per_day_endless") val dcPerDayEndless: Double=.25,
 @SerialName("mod_scale") val modScale: Double=2.0,
 @SerialName("mod_stats_cap") val modStatsCap: Int=8,
 @SerialName("mod_total_cap") val modTotalCap: List<Int> = listOf(-10,12),
 @SerialName("size_bonus") val sizeBonus: Map<String,Int> = mapOf("1" to 0,"2" to 0,"3" to 1,"4" to 2,"5" to 3),
 @SerialName("crit_success_margin") val critSuccessMargin: Int=5,
 @SerialName("partial_band") val partialBand: List<Int> = listOf(-2,-1),
 @SerialName("inspiration_charges_per_day") val inspirationCharges: Int=3,
 @SerialName("injury_chance_base") val injuryChanceBase: Double=.30,
 @SerialName("injury_chance_per_endurance") val injuryChancePerEndurance: Double=.03
){
 init {
  require(dieType=="d20" && dcByTier.keys.containsAll(listOf("D","C","B","A","S")))
  require(dcByTier.values.all{it in 1..100} && dcPerDayEndless.isFinite() && dcPerDayEndless>=0)
  require(modScale.isFinite() && modScale>0 && modStatsCap in 1..20)
  require(modTotalCap.size==2 && modTotalCap[0]<=modTotalCap[1])
  require(partialBand.size==2 && partialBand[0]<0 && partialBand[1]==-1 && critSuccessMargin>0)
  require(inspirationCharges in 0..20 && injuryChanceBase in 0.0..1.0 && injuryChancePerEndurance in 0.0..1.0)
 }
}
@Serializable data class DiceConfigurationFile(@SerialName("dice_config") val dice: DiceConfiguration=DiceConfiguration())
