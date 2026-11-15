package com.capeops.ui

import com.capeops.R

/** Original user-provided PNGs, matched by filename to stable hero IDs. */
fun heroPortraitResource(id: String): Int?=when(id){
 "hero_aegis_prime"->R.drawable.hero_aegis_prime
 "hero_blaze_fist"->R.drawable.hero_blaze_fist
 "hero_chronos_rex"->R.drawable.hero_chronos_rex
 "hero_cryo_valkyrie"->R.drawable.hero_cryo_valkyrie
 "hero_cyber_owl"->R.drawable.hero_cyber_owl
 "hero_granite"->R.drawable.hero_granite
 "hero_paladin_lux"->R.drawable.hero_paladin_lux
 "hero_siren_nova"->R.drawable.hero_siren_nova
 "hero_titan_rex"->R.drawable.hero_titan_rex
 "hero_volt_runner"->R.drawable.hero_volt_runner
 "hero_whisper"->R.drawable.hero_whisper
 "hero_wraith_zero"->R.drawable.hero_wraith_zero
 "hero_arachnid_stealth"->R.drawable.hero_arachnid_stealth
 else->null
}
