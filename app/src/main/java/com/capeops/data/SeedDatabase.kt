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
 // Original prototype content; the source document supplies no mission/dilemma records.
 private val titles = listOf(
 "Заложники в банке", "Короткое замыкание", "Патруль складов", "След контрабанды",
 "Обрушение перехода", "Пожар в доках", "Поиск пропавшего", "Перехват конвоя",
 "Захват лаборатории", "Авария магистрали", "Ночное наблюдение", "Чёрный передатчик",
 "Эвакуация стадиона", "Утечка реагента", "Охрана свидетеля", "Операция «Шлюз»",
 "Штурм небоскрёба", "Каскадный сбой", "Периметр угрозы", "Последний сигнал")
 private val briefings = listOf(
 "Выведите посетителей из банка, пока охрана удерживает вход.",
 "Отключите повреждённую электросеть до повторного разряда.",
 "Проверьте склады и найдите источник ночных тревог. Патруль не вызывает травм при провале.",
 "Найдите тайник; затем перехватите организатора на второй точке.",
 "Укрепите переход и освободите людей под завалом.",
 "Огонь приближается к топливным резервуарам. Счёт идёт на секунды.",
 "Осмотрите район и установите местонахождение пропавшего связного.",
 "Остановите транспорт; затем обезвредьте опасный груз.",
 "Проникните в лабораторию и освободите сотрудников.",
 "Восстановите управление магистралью, не допустив столкновения.",
 "Проследите за подозреваемыми, сохраняя дистанцию.",
 "Найдите передатчик; затем взломайте защиту узла связи.",
 "Организуйте безопасный выход зрителей и сдержите панику.",
 "Изолируйте утечку до заражения жилого квартала.",
 "Защитите свидетеля во время прохода через людную площадь.",
 "Возьмите шлюз под контроль; затем восстановите автоматику.",
 "Освободите верхние этажи захваченной башни.",
 "Несколько городских систем отказали одновременно. Локализуйте первичный сбой.",
 "Удерживайте периметр, пока специалисты исследуют источник угрозы.",
 "Найдите источник сигнала; затем остановите запуск устройства.")
 private fun weights(axis: StatAxis)=Stats(List(5){if(it==axis.ordinal).4 else .15})
 val missions = List(20) { i ->
     val tier=i/4; val type=MissionType.entries[i%4]; val axis=StatAxis.entries[i%5]
     val req=Stats(List(5){if(it==axis.ordinal)4.0+tier else 2.0+tier*.8})
     val nextAxis=StatAxis.entries[(axis.ordinal+2)%5]
     val chain=if(type==MissionType.CHAIN)ChainConfig(
         Stats(List(5){if(it==nextAxis.ordinal)4.0+tier else 2.0+tier*.8}),
         critical=nextAxis, weights=weights(nextAxis), title=titles[i]+" • Развязка") else null
     MissionConfig("mission_$i",titles[i],listOf("D","C","B","A","S")[tier],type,
         District.entries[(i%4+tier)%4],req,weights(axis),axis,1+i%5,12.0+tier*3,
         if(type==MissionType.URGENT)18.0 else 32.0,300+tier*100,8+tier*3,5.0+tier,3.0,chain,briefings[i])
 }
 val dilemmas = listOf(
     DilemmaConfig("dilemma_0","Гражданские на линии огня",listOf(
         DilemmaChoice("Уговорить людей покинуть укрытие",StatAxis.CHARISMA,5.0,"perk_telepathy",true,.20,-.15),
         DilemmaChoice("Прикрыть эвакуацию силовым щитом",StatAxis.MIGHT,5.5,"perk_static_shield",successMod=.15,failureMod=-.20,force=true),
         DilemmaChoice("Вывести группу по служебному коридору",StatAxis.INTELLECT,5.0,"perk_tactical_genius",true,.10,-.05)),
         "В проходе остались гражданские. Прямой штурм подвергнет их опасности."),
     DilemmaConfig("dilemma_1","Закрытый шлюз",listOf(
         DilemmaChoice("Запросить аварийный код",StatAxis.INTELLECT,5.5,"perk_tactical_genius",true,.20,-.10),
         DilemmaChoice("Разжать створки вручную",StatAxis.MIGHT,6.0,"perk_invulnerable",successMod=.25,failureMod=-.25,force=true),
         DilemmaChoice("Пробраться через сервисную шахту",StatAxis.AGILITY,5.0,"perk_speedster_travel",true,.10,-.05)),
         "Автоматика заблокировала проход. За створками остаётся основная цель."),
     DilemmaConfig("dilemma_2","Нестабильный источник",listOf(
         DilemmaChoice("Рассчитать безопасное отключение",StatAxis.INTELLECT,6.0,"perk_tactical_genius",true,.25,-.20),
         DilemmaChoice("Удержать перегрузку на себе",StatAxis.ENDURANCE,6.0,"perk_static_shield",successMod=.20,failureMod=-.25,force=true),
         DilemmaChoice("Увести людей за защитный контур",StatAxis.CHARISMA,4.5,"perk_telepathy",true,.05,-.05)),
         "Источник энергии нестабилен. Ошибка усилит угрозу для отряда.",setOf(MissionType.STANDARD,MissionType.URGENT,MissionType.CHAIN)),
     DilemmaConfig("dilemma_3","Ложный сигнал",listOf(
         DilemmaChoice("Сопоставить записи камер",StatAxis.INTELLECT,4.5,"perk_tactical_genius",true,.15,-.05),
         DilemmaChoice("Перехватить убегающего наблюдателя",StatAxis.AGILITY,5.5,"perk_speedster_travel",successMod=.25,failureMod=-.15,force=true),
         DilemmaChoice("Опрашивать очевидцев без нажима",StatAxis.CHARISMA,4.0,"perk_telepathy",true,.10,-.05)),
         "Сигнал отвлекал патруль от настоящей цели. Нужно быстро восстановить картину.",setOf(MissionType.PATROL,MissionType.CHAIN)),
     DilemmaConfig("dilemma_4","Переговоры сорваны",listOf(
         DilemmaChoice("Найти аргумент для лидера группы",StatAxis.CHARISMA,6.0,"perk_telepathy",true,.25,-.20),
         DilemmaChoice("Провести короткий силовой захват",StatAxis.MIGHT,6.0,"perk_invulnerable",successMod=.20,failureMod=-.25,force=true),
         DilemmaChoice("Предложить поэтапный обмен",StatAxis.INTELLECT,5.0,"perk_stress_proof",true,.10,-.05)),
         "Противник требует немедленного ответа. Отряд должен выбрать единый подход."),
     DilemmaConfig("dilemma_5","Опасный груз",listOf(
         DilemmaChoice("Разобрать схему транспортного контейнера",StatAxis.INTELLECT,5.5,"perk_tactical_genius",true,.20,-.15),
         DilemmaChoice("Изолировать контейнер под нагрузкой",StatAxis.ENDURANCE,5.5,"perk_invulnerable",successMod=.20,failureMod=-.20,force=true),
         DilemmaChoice("Синхронно перенести груз в безопасную зону",StatAxis.AGILITY,5.0,"perk_team_haste",true,.15,-.10)),
         "Внутри груза активен неизвестный механизм. Обычная транспортировка опасна.",setOf(MissionType.STANDARD,MissionType.URGENT,MissionType.CHAIN)),
     DilemmaConfig("dilemma_6","Заблокированный выход",listOf(
         DilemmaChoice("Найти путь по технической схеме",StatAxis.INTELLECT,4.5,"perk_tactical_genius",true,.15,-.05),
         DilemmaChoice("Пробить проход через завал",StatAxis.MIGHT,5.5,"perk_static_shield",successMod=.25,failureMod=-.20,force=true),
         DilemmaChoice("Быстро проложить спасательную линию",StatAxis.AGILITY,5.0,"perk_speedster_travel",true,.15,-.10)),
         "Основной выход перекрыт. Задержка даст противнику время перегруппироваться."),
     DilemmaConfig("dilemma_7","Неизвестный противник",listOf(
         DilemmaChoice("Изучить характер его атак",StatAxis.INTELLECT,6.0,"perk_tactical_genius",true,.25,-.15),
         DilemmaChoice("Выдержать первый удар и контратаковать",StatAxis.ENDURANCE,6.0,"perk_quick_recovery",successMod=.25,failureMod=-.25,force=true),
         DilemmaChoice("Отвлечь противника и разделить его силы",StatAxis.CHARISMA,5.0,"perk_telepathy",true,.15,-.10)),
         "Способности противника не опознаны. Выбранный подход определит исход столкновения.")
 )
 fun legacyDilemma(missionId: String): DilemmaConfig {
     val old=dilemmas[(missionId.hashCode() and Int.MAX_VALUE)%dilemmas.size]
     return DilemmaConfig(old.id,old.title,listOf(
         DilemmaChoice("Договориться",StatAxis.CHARISMA,5.0,"perk_telepathy",true),
         DilemmaChoice("Применить силу",StatAxis.MIGHT,5.5,force=true),
         DilemmaChoice("Тактический обход",StatAxis.INTELLECT,5.0,"perk_tactical_genius",true)))
 }
 fun dilemmaFor(mission: MissionConfig): DilemmaConfig {
     val eligible=dilemmas.filter{mission.type in it.missionTypes}
     return eligible[(mission.id.hashCode() and Int.MAX_VALUE)%eligible.size]
 }
}
