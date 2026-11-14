package com.capeops.engine

import com.capeops.engine.model.*

data class ChoiceAssessment(val locked: Boolean,val passes: Boolean,val statValue: Double?,val perkPass: Boolean,val modifier: Double)

object DilemmaMath {
    fun locked(squad: List<Hero>,choice: DilemmaChoice)=choice.isPeacefulOrTactical && squad.any{HeroStatus.STRESSED in it.statuses || it.temperament==Temperament.BERSERKER}

    fun assess(squad: List<Hero>,mission: MissionConfig,choice: DilemmaChoice,
               pairs: Map<String,Int> = emptyMap(),hq: String = "standard"): ChoiceAssessment {
        val locked=locked(squad,choice)
        val stat=choice.axis?.let{RadarMath.calculate(squad,mission,pairs,hq).team[it]}
        val perk=choice.perk!=null && squad.any{choice.perk in it.perks}
        val pass=perk || (stat!=null && stat>=choice.threshold) || (choice.axis==null && choice.perk==null)
        return ChoiceAssessment(locked,pass,stat,perk,if(pass)choice.successMod else choice.failureMod)
    }

    fun projectedPercent(squad: List<Hero>,mission: MissionConfig,choice: DilemmaChoice,
                         pairs: Map<String,Int> = emptyMap(),hq: String = "standard",dilemmaMod: Double = 0.0): Double? {
        val check=assess(squad,mission,choice,pairs,hq)
        if(check.locked)return null
        val stressed=if(check.passes)squad else squad.map{h->
            if("perk_stress_proof" in h.perks)h else h.copy(statuses=h.statuses+HeroStatus.STRESSED)
        }
        val vulnerable=if(!check.passes && choice.force && !mission.powers.bastion)stressed.filter{"perk_invulnerable" !in it.perks} else emptyList()
        // A failed force check injures one random eligible hero; average the exact integer-roll chances.
        val outcomes=if(vulnerable.isEmpty())listOf(stressed)else vulnerable.map{victim->
            stressed.map{h->if(h.id==victim.id)h.copy(statuses=h.statuses+HeroStatus.INJURED)else h}
        }
        return outcomes.map{RadarMath.calculate(it,mission,pairs,hq,dilemmaMod+check.modifier).percent}.average()
    }

    fun recommend(squad: List<Hero>,mission: MissionConfig,choices: List<DilemmaChoice>,
                  pairs: Map<String,Int> = emptyMap(),hq: String = "standard",dilemmaMod: Double = 0.0): Int? =
        choices.indices.filter{!assess(squad,mission,choices[it],pairs,hq).locked}
            .maxWithOrNull(compareBy<Int>{projectedPercent(squad,mission,choices[it],pairs,hq,dilemmaMod)?:-1.0}
                .thenBy{if(assess(squad,mission,choices[it],pairs,hq).passes)1 else 0}
                .thenBy{assess(squad,mission,choices[it],pairs,hq).modifier})
}
