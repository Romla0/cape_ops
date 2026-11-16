package com.capeops.engine

import com.capeops.engine.model.*

object SignatureEngine {
    fun canUse(s: ShiftState,m: Mission,h: Hero): Boolean {
        if(m.interception || h.intercepted || s.finished || HeroStatus.INJURED in h.statuses || HeroMissionRules.remaining(h)==0 || h.id !in m.squad || HeroRules.signature(h)==null)return false
        val kind=HeroRules.signature(h)!!.kind
        if(s.pendingDice!=null)return false
        if(h.id=="hero_volt_runner" && MissionCondition.WET_SURFACE in m.config.conditions)return false
        if(h.id=="hero_siren_nova" && MissionCondition.LEAD in m.config.conditions)return false
        return when(kind){
            SignatureKind.TELEPORT->m.state==MissionState.EN_ROUTE
            SignatureKind.PSI_SCAN->s.pendingDilemma==m.config.id
            SignatureKind.SHADOW_DOUBLE->m.squad.size==1 && m.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT)
            SignatureKind.TIME_LOOP->!(s.isDemo && m.config.boss!=null && !m.dilemmaChecked) && !m.config.powers.rewindArmed && m.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT)
            else->m.state in setOf(MissionState.EN_ROUTE,MissionState.EXECUTING,MissionState.STAGE2_WAIT)
        }
    }
    fun activate(s: ShiftState,missionId: String,heroId: String): ShiftState {
        val m=s.missions.find{it.config.id==missionId}?:return s
        val h=s.heroes.find{it.id==heroId}?:return s
        if(!canUse(s,m,h))return s
        val signature=HeroRules.signature(h)!!;var updated=m;var powers=m.config.powers
        var next=s.copy(heroes=s.heroes.map{if(it.id==h.id)it.copy(signatureUses=it.signatureUses+if(signature.kind==SignatureKind.TIME_LOOP)0 else 1,signatureUsed=signature.kind!=SignatureKind.TIME_LOOP && it.signatureUses+1>=HeroMissionRules.maxUses(it))else it},
            events=s.events+ShiftEvent(s.elapsed,ShiftEventType.SIGNATURE_USED,m.config.id,signature.name,listOf(h.id),m.stage))
        when(signature.kind){
            SignatureKind.TELEPORT->{updated=m.copy(state=MissionState.EXECUTING,remaining=ShiftSimulator.config(m).execution,incomingSquad=emptyList());next=next.copy(heroes=next.heroes.map{if(it.id in m.squad)it.copy(deployment=DeploymentState.EXECUTING,timer=updated.remaining)else it},events=next.events+ShiftEvent(s.elapsed,ShiftEventType.ARRIVED,m.config.id,ShiftSimulator.config(m).title,m.incomingSquad.ifEmpty{m.squad},m.stage))}
            SignatureKind.WALL_CRAWL->powers=powers.copy(zeroAgility=true)
            SignatureKind.BASTION->powers=powers.copy(bastion=true)
            SignatureKind.PSI_SCAN->{val d=ShiftSimulator.dilemma(next)?:return s;val choice=d.choices.indices.maxByOrNull{d.choices[it].successMod}?:return s;return ShiftSimulator.choice(next,choice,forceWin=true)}
            SignatureKind.SUPERNOVA->{powers=powers.copy(mightBonus=powers.mightBonus+3,executionMultiplier=powers.executionMultiplier*.5);if(m.state==MissionState.EXECUTING)updated=m.copy(remaining=m.remaining*.5)}
            SignatureKind.PROTOCOL_FREEZE->next=next.copy(waitFreezeRemaining=15.0,frozenMissionIds=s.missions.filter{it.spawnAt<=s.elapsed && it.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT)}.map{it.config.id}.toSet())
            SignatureKind.LUX_CLEANSE->next=next.copy(heroes=next.heroes.map{if(it.id in m.squad)it.copy(statuses=it.statuses-HeroStatus.FATIGUED-HeroStatus.STRESSED,consecutive=0,fatigue=0,stress=0)else it})
            SignatureKind.ABSOLUTE_ZERO->powers=powers.copy(zeroEndurance=true)
            SignatureKind.SHADOW_DOUBLE->powers=powers.copy(shadowBonus=.15)
            SignatureKind.GRAVITY_STRIKE->powers=powers.copy(substituteMightHero=h.id)
            SignatureKind.CITY_VOICE->powers=if(s.rulesVersion>=3)powers.copy(intellectBonus=3.0)else powers.copy(safetyBonus=8.0)
            SignatureKind.AVANGUARD->powers=powers.copy(successFloor=.95)
            SignatureKind.TIME_LOOP->if(s.rulesVersion>=3){updated=m.copy(state=MissionState.EXECUTING,remaining=0.0,incomingSquad=emptyList());next=next.copy(heroes=next.heroes.map{if(it.id==h.id)it.copy(signatureUsed=true,signatureUses=1)else it})}else powers=powers.copy(rewindArmed=true)
        }
        updated=updated.copy(config=updated.config.copy(powers=powers))
        next=next.copy(missions=next.missions.map{if(it.config.id==missionId)updated else it})
        if(signature.kind==SignatureKind.SUPERNOVA && m.state==MissionState.EXECUTING)next=next.copy(heroes=next.heroes.map{if(it.id in m.squad)it.copy(timer=updated.remaining)else it})
        return next
    }
}
