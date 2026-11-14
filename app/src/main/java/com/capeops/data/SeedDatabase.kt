package com.capeops.data
import com.capeops.engine.model.*
object SeedDatabase {
 private fun hero(id: String, name: String, rank: String, t: Temperament, s: Stats, perk: String, pay: Int) = Hero("hero_$id",name,rank,t,s,setOf("perk_$perk"),pay*3,pay)
 val heroes = listOf(
 hero("volt_runner","Вольт-Раннер","D",Temperament.TEAM_PLAYER,Stats.of(3,6,4,4,3),"speedster_travel",100),
 hero("granite","Гранит","D",Temperament.LONER,Stats.of(6,2,3,3,6),"static_shield",100),
 hero("whisper","Шепот","D",Temperament.SKEPTIC,Stats.of(2,4,6,5,3),"telepathy",100),
 hero("blaze_fist","Пылающий Кулак","C",Temperament.BERSERKER,Stats.of(7,5,2,3,5),"quick_recovery",200),
 hero("cyber_owl","Кибер-Сова","C",Temperament.SKEPTIC,Stats.of(3,5,7,4,4),"tactical_genius",200),
 hero("paladin_lux","Паладин Люкс","C",Temperament.TEAM_PLAYER,Stats.of(5,4,4,7,5),"stress_proof",200),
 hero("wraith_zero","Фантом Зеро","B",Temperament.LONER,Stats.of(6,8,6,3,4),"solo_surge",350),
 hero("titan_rex","Титан Рекс","B",Temperament.BERSERKER,Stats.of(8,3,3,4,8),"invulnerable",350),
 hero("aegis_prime","Эгида Прайм","A",Temperament.TEAM_PLAYER,Stats.of(7,6,6,8,7),"team_haste",600),
 hero("oracle_x","Оракул Икс","A",Temperament.SKEPTIC,Stats.of(4,6,9,8,6),"telepathy",600))
 val perkNames=mapOf("speedster_travel" to "Сверхскорость: полёт −40%","telepathy" to "Телепатия: +2 Харизма, подсказки","invulnerable" to "Неуязвимость: иммунитет к травмам","quick_recovery" to "Регенерация: отдых 22.5с","static_shield" to "Статический щит: +1 Сила, +1.5 Стойкость","team_haste" to "Командный рывок: +1.5 Ловкость, быстрый полёт от 2 героев","solo_surge" to "Пик одиночки: +1.5 ко всему в одиночку","tactical_genius" to "Тактический гений: +2 Интеллект, снимает его кап","stress_proof" to "Хладнокровие: иммунитет к стрессу и конфликту")
 val perks = listOf("speedster_travel","telepathy","invulnerable","quick_recovery","static_shield","team_haste","solo_surge","tactical_genius","stress_proof").map { Perk("perk_$it",perkNames[it]?:it) }
 // Mission content and balance are authored for this prototype: source supplies no mission table.
 val missions = List(20) { i ->
 val tier=i/4; val type=MissionType.entries[i%4]; val axis=StatAxis.entries[i%5]
 val req=Stats(List(5) { if(it==axis.ordinal) 4.0+tier else 2.0+tier*.8 })
 MissionConfig("mission_$i",listOf("Заложники","Сбой реактора","Патруль набережной","Перехват конвоя","Пожар в башне")[i%5],listOf("D","C","B","A","S")[tier],type,District.entries[i%4],req,
 Stats(List(5){if(it==axis.ordinal) .4 else .15}),axis,1+i%5,12.0+tier*3,if(type==MissionType.URGENT)18.0 else 32.0,300+tier*100,8+tier*3,5.0+tier,3.0,if(type==MissionType.CHAIN)ChainConfig(req) else null)
 }
 val dilemmas = List(8) { i -> DilemmaConfig("dilemma_$i",listOf("Гражданские на линии огня","Закрытый шлюз","Нестабильный источник","Ложный сигнал","Переговоры сорваны","Опасный груз","Заблокированный выход","Неизвестный противник")[i],listOf(
 DilemmaChoice("Договориться",StatAxis.CHARISMA,5.0,"perk_telepathy",true),
 DilemmaChoice("Применить силу",StatAxis.MIGHT,5.5,force=true),
 DilemmaChoice("Тактический обход",StatAxis.INTELLECT,5.0,"perk_tactical_genius",true))) }
}
