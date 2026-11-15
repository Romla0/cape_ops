package com.capeops.ui
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.*
import androidx.compose.ui.unit.sp
private val classified = mapOf(
 "hero_volt_runner" to listOf("эффектных роликов", "старый секундомер дяди"),
 "hero_granite" to listOf("академию", "странном местном обычае"),
 "hero_whisper" to listOf("чужие привычки", "кухонными инструментами"),
 "hero_blaze_fist" to listOf("спорил с наставником", "красивой позы"),
 "hero_cyber_owl" to listOf("выигранных грантов", "его охранную систему"),
 "hero_paladin_lux" to listOf("в анкете", "коробку писем"),
 "hero_cryo_valkyrie" to listOf("после войны", "какая часть воспоминаний"),
 "hero_wraith_zero" to listOf("целую комнату", "слишком многих"),
 "hero_titan_rex" to listOf("чужие ошибки", "В его шкафчике"),
 "hero_siren_nova" to listOf("расположение сейфа", "чужих кошельков"),
 "hero_aegis_prime" to listOf("стоимость которой", "следующую ракету"),
 "hero_chronos_rex" to listOf("против его воли", "любимых парадоксов"),
 "hero_arachnid_stealth" to listOf("Когда-то", "профессиональным достижением")
)
@Composable fun RedactedOrigin(heroId: String,origin: String){
 val spans=classified[heroId].orEmpty().mapNotNull{phrase->origin.indexOf(phrase).takeIf{it>=0}?.let{it until it+phrase.length}}.sortedBy{it.first}
 val text=buildAnnotatedString{
  var cursor=0
  spans.forEach{range->
   append(origin.substring(cursor,range.first))
   withStyle(SpanStyle(color=Color.Black,background=Color.Black)){append("█".repeat(range.count().coerceIn(5,13)))}
   cursor=range.last+1
  }
  append(origin.substring(cursor))
 }
 Text("АРХИВ • ЧАСТИЧНО РАССЕКРЕЧЕНО",color=MutedInk,fontSize=9.sp)
 Text(text,color=Ink,fontSize=14.sp,lineHeight=21.sp)
}
