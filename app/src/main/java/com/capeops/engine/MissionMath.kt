package com.capeops.engine

import com.capeops.engine.model.*

object MissionMath {
    fun visible(m: Mission,elapsed: Double)=m.spawnAt<=elapsed && m.state !in setOf(MissionState.SUCCESS,MissionState.FAILED,MissionState.IGNORED) &&
        !(m.state in setOf(MissionState.WAITING,MissionState.STAGE2_WAIT) && m.remaining<=0)

    fun stage(config: MissionConfig, stage: Int): MissionConfig {
        val chain=config.chain
        val result=if(stage==2 && chain!=null)config.copy(requirements=chain.requirements,execution=chain.execution,
            critical=chain.critical?:config.critical,weights=chain.weights?:config.weights,
            title=chain.title.ifEmpty{config.title}) else config
        return result.copy(execution=result.execution*config.powers.executionMultiplier,requirements=Stats(result.requirements.values.mapIndexed{i,v->if((i==4 && config.powers.zeroEndurance)||(i==1 && config.powers.zeroAgility))0.0 else v}))
    }
}
