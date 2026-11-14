package com.capeops.engine

import com.capeops.engine.model.*

data class HeroDispatchPreview(val hero: Hero,val percent: Int,val change: Int)
object DispatchAdvice {
    fun squad(s: ShiftState,m: Mission,selected: List<String>): List<Hero> {
        val preview=if(m.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT))ShiftSimulator.dispatch(s,m.config.id,selected)else s
        return preview.heroes.filter{it.id in selected}
    }
    fun candidates(s: ShiftState,m: Mission,selected: List<String>): List<HeroDispatchPreview> {
        val squad=squad(s,m,selected)
        val config=ShiftSimulator.config(m)
        if(squad.size>=config.maxSlots)return emptyList()
        val before=if(squad.isEmpty())0 else RadarMath.calculate(squad,config,s.pairs,s.hq,m.dilemmaMod).percent
        return s.heroes.filter{it.id !in selected && it.deployment==DeploymentState.READY}.map{h->
            val percent=RadarMath.calculate(squad(s,m,selected+h.id),config,s.pairs,s.hq,m.dilemmaMod).percent
            HeroDispatchPreview(h,percent,percent-before)
        }.sortedWith(compareByDescending<HeroDispatchPreview>{it.percent}.thenBy{it.hero.id})
    }
    fun conflict(squad: List<Hero>)=!HeroRules.hasLux(squad) && squad.any{it.temperament==Temperament.BERSERKER} && squad.any{it.temperament==Temperament.SKEPTIC}
}
