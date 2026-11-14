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
    Text("СИГНАТУРНЫЕ СИЛЫ • 1 РАЗ ЗА СМЕНУ",color=Amber,fontSize=10.sp,lineHeight=13.sp)
    var expanded by remember(m.config.id){mutableStateOf(false)}
    val listed=if(compact && !expanded)squad.filter{HeroRules.signature(it)?.kind==SignatureKind.PSI_SCAN && SignatureEngine.canUse(s,m,it)}else squad
    if(compact)TextButton(onClick={expanded=!expanded}){Text(if(expanded)"СВЕРНУТЬ СИЛЫ" else "ВСЕ СИЛЫ ОТРЯДА (${squad.count{!it.signatureUsed}})",fontSize=10.sp)}
    listed.forEach{h->HeroRules.signature(h)?.let{power->
        val usable=SignatureEngine.canUse(s,m,h)
        OutlinedButton(onClick={onUse(h.id)},enabled=usable,modifier=Modifier.fillMaxWidth(),contentPadding=PaddingValues(10.dp)){
            Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)){
                Text("${HeroRules.tag(h)?.glyph()?:""} ${h.name} • ${power.name}",color=if(usable)rarityColor(h.rarity)else Color.Gray,fontSize=11.sp,lineHeight=14.sp)
                Text(if(h.signatureUsed)"КД: до следующей смены" else if(power.kind==SignatureKind.TIME_LOOP && m.config.powers.rewindArmed)"Петля времени вооружена" else power.description,color=Color.Gray,fontSize=10.sp,lineHeight=13.sp)
            }
        }
    }}
}
