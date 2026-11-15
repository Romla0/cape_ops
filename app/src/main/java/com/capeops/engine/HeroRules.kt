package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import kotlin.math.roundToInt

object HeroRules {
    fun deployable(h: Hero)=h.deployment==DeploymentState.READY && HeroStatus.INJURED !in h.statuses
    fun fatigueLimit(h: Hero)=if(h.id=="hero_chronos_rex")4 else 2
    fun hasLux(squad: List<Hero>)=squad.any{it.id=="hero_paladin_lux"}
    fun tag(h: Hero)=h.powerTag?:SeedDatabase.heroes.find{it.id==h.id}?.powerTag?:if(h.id=="hero_oracle_x")PowerTag.PSIONIC else null
    fun signature(h: Hero)=h.signature?:SeedDatabase.heroes.find{it.id==h.id}?.signature

    // Preserve learned upgrades, XP, statuses and ownership when upgrading old saves.
    private val oldStats=mapOf("hero_volt_runner" to Stats.of(3,6,4,4,3),"hero_granite" to Stats.of(6,2,3,3,6),"hero_whisper" to Stats.of(2,4,6,5,3),"hero_blaze_fist" to Stats.of(7,5,2,3,5),"hero_cyber_owl" to Stats.of(3,5,7,4,4),"hero_paladin_lux" to Stats.of(5,4,4,7,5),"hero_wraith_zero" to Stats.of(6,8,6,3,4),"hero_titan_rex" to Stats.of(8,3,3,4,8),"hero_aegis_prime" to Stats.of(7,6,6,8,7))
    fun upgrade(h: Hero): Hero {
        if(h.signature!=null){
            val canonical=SeedDatabase.heroes.find{it.id==h.id}?:return h
            if(h.catalogVersion>=1)return h.copy(signature=canonical.signature,powerTag=canonical.powerTag,rarity=canonical.rarity,rank=canonical.rank,hire=canonical.hire,salary=canonical.salary)
            return h.copy(rank=canonical.rank,rarity=canonical.rarity,signature=canonical.signature,powerTag=canonical.powerTag,perks=if(h.id=="hero_granite")h.perks+"perk_invulnerable" else if(h.id=="hero_whisper")h.perks-"perk_telepathy" else h.perks,
                level=maxOf(h.level,canonical.level),xp=maxOf(h.xp,canonical.xp),catalogVersion=1)
        }
        if(h.id=="hero_oracle_x")return h.copy(rarity=Rarity.EPIC,powerTag=PowerTag.PSIONIC,signature=SignaturePower(SignatureKind.PSI_SCAN,"Пси-Сканер","Автоматически выигрывает дилемму."))
        val canonical=SeedDatabase.heroes.find{it.id==h.id}?:return h
        val previous=oldStats[h.id]
        val stats=if(previous==null)h.stats else Stats(h.stats.values.mapIndexed{i,v->maxOf(v,(canonical.stats.values[i]+v-previous.values[i]).coerceIn(0.0,10.0))})
        return h.copy(stats=stats,rank=canonical.rank,hire=canonical.hire,salary=canonical.salary,rarity=canonical.rarity,powerTag=canonical.powerTag,signature=canonical.signature,level=maxOf(h.level,canonical.level),xp=maxOf(h.xp,canonical.xp),catalogVersion=1)
    }
}
object RewardMath {
    fun cash(config: MissionConfig,squad: List<Hero>,hq: String,agency: Map<String,Int> = emptyMap())=(config.cash*AgencyEngine.income(agency)*(if(hq=="media")1.2 else 1.0)*(if(squad.any{it.id=="hero_siren_nova"})1.3 else 1.0)).roundToInt()
    fun reputation(config: MissionConfig,squad: List<Hero>,factor: Double)=((config.reputation+if(squad.any{it.id=="hero_siren_nova"})5 else 0)*factor).let{kotlin.math.floor(it+.5).toInt()}
}
