package com.capeops.engine

import com.capeops.engine.model.*

object BossMath {
    fun suppressed(squad: List<Hero>,boss: Villain?): Boolean {
        if(boss==null)return false
        return squad.any{h->val tag=HeroRules.tag(h);tag in boss.weaknessPowerTags ||
            (h.rarity==Rarity.LEGENDARY && tag in setOf(PowerTag.CHRONO,PowerTag.PHOTON_SHIELD))}
    }
    fun hp(m: Mission): Pair<Float,Float> {
        val current=if(m.state==MissionState.SUCCESS || (m.state==MissionState.RETURNING && m.successful))0f else if(m.state==MissionState.EXECUTING)(m.remaining/ShiftSimulator.config(m).execution).coerceIn(0.0,1.0).toFloat()else 1f
        return if(m.stage==1)current to 1f else 0f to current
    }
}
