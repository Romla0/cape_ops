package com.capeops.engine
import com.capeops.engine.model.*
object HeroMissionRules {
 fun relevant(h: Hero,c: MissionCondition)=when(c){
  MissionCondition.STORM,MissionCondition.ELECTRIC_FIELD->h.id=="hero_paladin_lux"
  MissionCondition.WET_SURFACE->h.id=="hero_volt_runner"
  MissionCondition.WATER->h.id=="hero_granite"
  MissionCondition.BLACKOUT->h.id=="hero_cyber_owl"
  MissionCondition.LEAD->h.id=="hero_siren_nova"
  MissionCondition.HEAVY_LIFTING->h.id=="hero_arachnid_stealth"
  MissionCondition.SUPERHUMANS->h.id=="hero_wraith_zero"
  MissionCondition.SAND->h.id=="hero_chronos_rex"
  MissionCondition.STEALTH->h.id in setOf("hero_arachnid_stealth","hero_whisper")
 }

 fun blocked(h: Hero,m: MissionConfig): String?=when{
  h.id=="hero_aegis_prime" && h.deploymentsToday>=3->"Лимит Эгиды: три миссии за смену"
  h.id=="hero_granite" && MissionCondition.WATER in m.conditions->"Гранит не выходит на задания с погружением в воду"
  h.id=="hero_cyber_owl" && MissionCondition.BLACKOUT in m.conditions->"Без электропитания костюм Кибер-Совы не работает"
  h.id=="hero_chronos_rex" && MissionCondition.SAND in m.conditions->"Песок и земля выводят Хроноса из сознания"
  h.id=="hero_arachnid_stealth" && MissionCondition.HEAVY_LIFTING in m.conditions->"Травма спины Арахнида: подъём тяжестей противопоказан"
  else->null
 }
 fun stress(h: Hero)=maxOf(h.stress,if(HeroStatus.STRESSED in h.statuses)1 else 0).coerceIn(0,3)
 fun refusal(h: Hero)=((h.fatigue-40).coerceAtLeast(0)/80.0).coerceAtMost(.75)
 fun fatigueCost(h: Hero,agency: Map<String,Int> = emptyMap())=((if(h.id=="hero_arachnid_stealth")25 else 15)-AgencyEngine.fatigue(agency)).coerceAtLeast(5)
 fun maxUses(h: Hero)=if(h.id=="hero_blaze_fist")2 else 1
 fun used(h: Hero)=maxOf(h.signatureUses,if(h.signatureUsed)maxUses(h)else 0)
 fun remaining(h: Hero)=(maxUses(h)-used(h)).coerceAtLeast(0)
 fun conditionLabel(c: MissionCondition)=when(c){
  MissionCondition.STORM->"Гроза: Люкс не может летать"
  MissionCondition.ELECTRIC_FIELD->"Электрические поля: полёт Люкса недоступен"
  MissionCondition.WET_SURFACE->"Мокрое покрытие: Вольт теряет сверхскорость"
  MissionCondition.WATER->"Затопление: Гранит не выходит на задание"
  MissionCondition.BLACKOUT->"Нет электричества: костюм Кибер-Совы отключён"
  MissionCondition.LEAD->"Свинцовая защита: зрение Сирены не работает"
  MissionCondition.HEAVY_LIFTING->"Подъём тяжестей: Арахнид не допускается"
  MissionCondition.SUPERHUMANS->"Сверхлюди: Фантом уступает в силе"
  MissionCondition.SAND->"Атаки землёй: Хронос не допускается"
  MissionCondition.STEALTH->"Скрытное проникновение: преимущество Арахнида и Шепота"
 }
 fun statDelta(h: Hero,m: MissionConfig?,a: StatAxis): Double {
  val c=m?.conditions?:emptySet()
  return when{
   h.id=="hero_volt_runner" && MissionCondition.WET_SURFACE in c && a==StatAxis.AGILITY->-3.0
   h.id=="hero_paladin_lux" && c.any{it in setOf(MissionCondition.STORM,MissionCondition.ELECTRIC_FIELD)} && a==StatAxis.AGILITY->-4.0
   h.id=="hero_siren_nova" && a==StatAxis.INTELLECT->if(MissionCondition.LEAD in c)0.0 else 2.0
   h.id=="hero_wraith_zero" && MissionCondition.SUPERHUMANS in c && a==StatAxis.MIGHT->-4.0
   h.id in setOf("hero_arachnid_stealth","hero_whisper") && MissionCondition.STEALTH in c && a==StatAxis.AGILITY->2.0
   else->0.0
  }
 }
}
