package com.capeops.ui

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.capeops.engine.*
import com.capeops.engine.model.*

@Composable fun SignatureControls(s: ShiftState,m: Mission,onUse:(String)->Unit,compact: Boolean=false){
    val squad=s.heroes.filter{it.id in m.squad}
    if(squad.isEmpty())return
    Text("СИГНАТУРНЫЕ СИЛЫ",color=Amber,fontSize=12.sp,lineHeight=16.sp)
    var expanded by remember(m.config.id){mutableStateOf(false)}
    val listed=if(compact && !expanded)squad.filter{HeroRules.signature(it)?.kind==SignatureKind.PSI_SCAN && SignatureEngine.canUse(s,m,it)}else squad
    if(compact)TextButton(onClick={expanded=!expanded}){Text(if(expanded)"СВЕРНУТЬ СИЛЫ" else "ВСЕ СИЛЫ ОТРЯДА (${squad.count{!it.signatureUsed}})",fontSize=12.sp)}
    listed.forEach{h->HeroRules.signature(h)?.let{power->
        val usable=SignatureEngine.canUse(s,m,h)
        OutlinedButton(onClick={onUse(h.id)},enabled=usable,modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(10.dp)){
            Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)){
                Text("${HeroRules.tag(h)?.glyph()?:""} ${h.name} • ${power.name} • ${HeroMissionRules.remaining(h)}/${HeroMissionRules.maxUses(h)}",color=if(usable)rarityColor(h.rarity)else PaperDark,fontSize=12.sp,lineHeight=14.sp)
                Text(if(s.isDemo && m.config.boss!=null && !m.dilemmaChecked && power.kind==SignatureKind.TIME_LOOP)"Доступно после учебной дилеммы"else if(h.signatureUsed)"КД: до следующей смены" else if(s.rulesVersion<3 && power.kind==SignatureKind.TIME_LOOP && m.config.powers.rewindArmed)"Петля времени вооружена" else power.description,color=PaperDark,fontSize=12.sp,lineHeight=16.sp)
            }
        }
    }}
}
