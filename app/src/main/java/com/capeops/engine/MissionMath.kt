package com.capeops.engine

import com.capeops.engine.model.*

object MissionMath {
    fun stage(config: MissionConfig, stage: Int): MissionConfig {
        val chain=config.chain
        val result=if(stage==2 && chain!=null)config.copy(requirements=chain.requirements,execution=chain.execution,
            critical=chain.critical?:config.critical,weights=chain.weights?:config.weights,
            title=chain.title.ifEmpty{config.title}) else config
        return result.copy(execution=result.execution*config.powers.executionMultiplier,requirements=if(config.powers.zeroEndurance)Stats(result.requirements.values.mapIndexed{i,v->if(i==4)0.0 else v})else result.requirements)
    }
}
