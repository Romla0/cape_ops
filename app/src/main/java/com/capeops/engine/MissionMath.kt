package com.capeops.engine

import com.capeops.engine.model.MissionConfig

object MissionMath {
    fun stage(config: MissionConfig, stage: Int): MissionConfig {
        val chain=config.chain
        return if(stage==2 && chain!=null)config.copy(requirements=chain.requirements,execution=chain.execution,
            critical=chain.critical?:config.critical,weights=chain.weights?:config.weights,
            title=chain.title.ifEmpty{config.title}) else config
    }
}
