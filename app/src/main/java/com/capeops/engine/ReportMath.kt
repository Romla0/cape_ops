package com.capeops.engine

import com.capeops.engine.model.*
import kotlin.math.roundToInt

data class ShiftSettlement(val openingCash: Int,val missionIncome: Int,val payroll: Int,val perfect: Boolean,
    val bonusCash: Int,val bonusReputation: Int,val closingCash: Int,val openingReputation: Int,
    val missionReputation: Int,val closingReputation: Int,val openingSafety: Double?)

object ReportMath {
    val resolutionTypes=setOf(ShiftEventType.MISSION_SUCCEEDED,ShiftEventType.MISSION_FAILED,ShiftEventType.MISSION_IGNORED)
    fun settlement(c: CampaignState,s: ShiftState): ShiftSettlement {
        val perfect=s.failures==0 && s.partials==0 && s.successes>0
        val payroll=if(s.economyVersion>=1)s.heroes.sumOf{it.salary}else c.roster.sumOf{it.salary}
        val income=s.opening?.let{s.cash-it.cash}?:s.missions.filter{it.state==MissionState.SUCCESS || (it.state==MissionState.RETURNING && it.successful)}
            .sumOf{RewardMath.cash(it.config,s.heroes.filter{h->h.id in it.squad},s.hq,s.agencyLevels)}
        val missionRep=s.opening?.let{s.reputation-it.reputation}?:s.missions.sumOf{m->
            when{m.state==MissionState.SUCCESS || (m.state==MissionState.RETURNING && m.successful)->RewardMath.reputation(m.config,s.heroes.filter{it.id in m.squad},s.reputationFactor)
                m.state in setOf(MissionState.FAILED,MissionState.IGNORED,MissionState.RETURNING)->(-3*s.reputationFactor).roundToInt()
                else->0}
        }
        val bonus=if(perfect)if(s.economyVersion>=2)75 else 500 else 0
        val repBonus=if(perfect)if(s.economyVersion>=2)5 else 15 else 0
        return ShiftSettlement(s.opening?.cash?:s.cash-income,income,payroll,perfect,bonus,repBonus,
            s.cash-payroll+bonus,s.opening?.reputation?:s.reputation-missionRep,missionRep,s.reputation+repBonus,s.opening?.safety)
    }

    /** Retain recorded facts and supplement only outcomes that predate journal support. */
    fun journal(s: ShiftState): List<ShiftEvent> {
        val recorded=s.events.filter{it.type in resolutionTypes}.mapNotNull{it.missionId}.toSet()
        val legacy=s.missions.filter{it.config.id !in recorded && it.state in setOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED,MissionState.RETURNING)}.map{m->
            val type=when{m.state==MissionState.IGNORED->ShiftEventType.MISSION_IGNORED
                m.state==MissionState.SUCCESS || (m.state==MissionState.RETURNING && m.successful)->ShiftEventType.MISSION_SUCCEEDED
                else->ShiftEventType.MISSION_FAILED}
            val success=type==ShiftEventType.MISSION_SUCCEEDED
            ShiftEvent(null,type,m.config.id,MissionMath.stage(m.config,m.stage).title,m.squad,m.stage,
                cashDelta=if(success)RewardMath.cash(m.config,s.heroes.filter{it.id in m.squad},s.hq,s.agencyLevels)else 0,
                reputationDelta=((if(success)m.config.reputation else -3)*s.reputationFactor).roundToInt())
        }
        return s.events+legacy
    }
}
