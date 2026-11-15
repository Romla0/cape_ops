package com.capeops.data
import com.capeops.engine.model.*
object SeedDatabase {
 private fun hero(id: String,name: String,rarity: Rarity,t: Temperament,s: Stats,perk: String?,tag: PowerTag,kind: SignatureKind,power: String,description: String)=
     Hero("hero_$id",name,when(rarity){Rarity.COMMON->"D";Rarity.RARE->"C";Rarity.EPIC->"B";Rarity.LEGENDARY->"A";Rarity.MYTHIC->"S"},t,s,perk?.let{setOf("perk_$it")}?:emptySet(),rarity.hire,rarity.salary,rarity=rarity,powerTag=tag,signature=SignaturePower(kind,power,description),level=when(rarity){Rarity.COMMON->1;Rarity.RARE->3;Rarity.EPIC->6;Rarity.LEGENDARY,Rarity.MYTHIC->9},xp=when(rarity){Rarity.COMMON->0;Rarity.RARE->60;Rarity.EPIC->150;Rarity.LEGENDARY,Rarity.MYTHIC->240},catalogVersion=1)
 private fun stats(vararg v: Double)=Stats(v.toList())
 val heroes=listOf(
 hero("volt_runner","Вольт-Раннер",Rarity.COMMON,Temperament.TEAM_PLAYER,stats(1.0,3.0,1.0,2.0,1.0),"speedster_travel",PowerTag.ELECTRIC,SignatureKind.TELEPORT,"Импульсный Разряд","Мгновенно доставляет летящий отряд на точку."),
 hero("granite","Гранит",Rarity.COMMON,Temperament.LONER,stats(3.0,1.0,3.0,1.0,3.0),"invulnerable",PowerTag.SEISMIC,SignatureKind.BASTION,"Каменный Бастион","Отряд не получает травм и не теряет безопасность при провале текущей миссии."),
 hero("whisper","Шепот",Rarity.COMMON,Temperament.SKEPTIC,stats(1.0,3.0,3.0,2.0,1.0),null,PowerTag.SHADOW_VOID,SignatureKind.PSI_SCAN,"План в тени","Мгновенно выигрывает текущую дилемму независимо от проверки."),
 hero("blaze_fist","Пылающий Кулак",Rarity.RARE,Temperament.BERSERKER,stats(3.0,5.0,2.0,3.0,4.0),"quick_recovery",PowerTag.SOLAR_FIRE,SignatureKind.SUPERNOVA,"Сверхновая","Выполнение вдвое быстрее; +3 Сила отряду на текущей миссии."),
 hero("cyber_owl","Кибер-Сова",Rarity.RARE,Temperament.SKEPTIC,stats(3.0,5.0,7.5,4.0,4.0),"tactical_genius",PowerTag.CYBER_HACK,SignatureKind.PROTOCOL_FREEZE,"Перехват Протокола","Замораживает ожидание всех текущих вызовов на 15 секунд."),
 hero("paladin_lux","Паладин Люкс",Rarity.LEGENDARY,Temperament.TEAM_PLAYER,stats(8.5,7.0,6.5,8.5,8.5),"stress_proof",PowerTag.PHOTON_SHIELD,SignatureKind.LUX_CLEANSE,"Свет Эгиды","Снимает усталость и стресс со всего отряда."),
 hero("cryo_valkyrie","Крио-Валькирия",Rarity.LEGENDARY,Temperament.TEAM_PLAYER,stats(8.5,7.0,2.5,4.0,8.0),null,PowerTag.CRYO,SignatureKind.ABSOLUTE_ZERO,"Память мышц","Древняя боевая выучка обнуляет требование Стойкости на текущей миссии."),
 hero("wraith_zero","Фантом Зеро",Rarity.EPIC,Temperament.LONER,stats(6.5,8.5,7.0,3.0,5.0),"solo_surge",PowerTag.SHADOW_VOID,SignatureKind.SHADOW_DOUBLE,"Точный заход","В одиночку получает +3 к командному броску: точная стрельба и работа катаной."),
 hero("titan_rex","Титан Рекс",Rarity.LEGENDARY,Temperament.BERSERKER,stats(8.5,4.0,3.5,4.5,8.5),"invulnerable",PowerTag.GRAVITY,SignatureKind.GRAVITY_STRIKE,"Гравитационный Удар","Компенсирует недостающие статы своей эффективной Силой."),
 hero("siren_nova","Сирена Нова",Rarity.EPIC,Temperament.SKEPTIC,stats(4.0,6.5,7.5,8.5,5.5),null,PowerTag.PSIONIC,SignatureKind.CITY_VOICE,"Рентген-разведка","Видит скрытую угрозу: +3 Интеллекта отряду на текущей миссии. Свинец блокирует способность."),
 hero("aegis_prime","Эгида Прайм",Rarity.MYTHIC,Temperament.TEAM_PLAYER,stats(8.5,7.5,7.0,9.0,8.5),"team_haste",PowerTag.PHOTON_SHIELD,SignatureKind.AVANGUARD,"Небесный Авангард","+4 к командному броску и преимущество на текущей миссии. Помеха может погасить преимущество."),
 hero("chronos_rex","Хронос-Прайм",Rarity.MYTHIC,Temperament.SKEPTIC,stats(6.0,9.0,9.5,7.5,7.0),null,PowerTag.CHRONO,SignatureKind.TIME_LOOP,"Остановка времени","Раз в смену мгновенно завершает работу отряда на месте; при выполненных требованиях гарантирован успех, иначе скрытая проверка."),
 hero("arachnid_stealth","Арахнид-Стелс",Rarity.LEGENDARY,Temperament.LONER,stats(7.0,8.5,7.0,6.0,3.0),"solo_surge",PowerTag.SHADOW_VOID,SignatureKind.WALL_CRAWL,"Вертикальный маршрут","Хождение по стенам обнуляет требование Ловкости на текущей операции."))
 val villains=listOf(
 Villain("villain_dr_overclock","Доктор Оверклок",3,District.DOWNTOWN,"B",stats(6.0,7.0,8.0,4.0,6.0),StatAxis.INTELLECT,
 BossAura("Рой глушилок: −1.5 Ловкость / Интеллект",stats(0.0,-1.5,-1.5,0.0,0.0)),setOf(PowerTag.ELECTRIC,PowerTag.CYBER_HACK),1100,30,6.0,15.0),
 Villain("villain_magma_colossus","Магма-Колосс",6,District.INDUSTRIAL_ZONE,"A",stats(8.5,6.0,5.0,4.0,8.5),StatAxis.ENDURANCE,
 BossAura("Пекло 2000°C: −2 Сила / Стойкость",stats(-2.0,0.0,0.0,0.0,-2.0)),setOf(PowerTag.CRYO,PowerTag.GRAVITY),1600,40,8.0,18.0),
 Villain("villain_mind_weaver","Архитектор Кошмаров",9,District.SUBURBS,"A",stats(5.0,7.0,8.5,8.5,7.0),StatAxis.CHARISMA,
 BossAura("Массовая Иллюзия: −2 Харизма / Интеллект",stats(0.0,0.0,-2.0,-2.0,0.0),setOf(PowerTag.PSIONIC,PowerTag.PHOTON_SHIELD)),setOf(PowerTag.PSIONIC,PowerTag.PHOTON_SHIELD),2000,50,10.0,20.0),
 Villain("villain_omega_zero","Император Пустоты ОМЕГА",14,District.PORT,"S",stats(9.5,8.5,9.0,8.0,9.5),StatAxis.MIGHT,
 BossAura("Сингулярность: −1.5 ко всем статам",Stats.all(-1.5)),setOf(PowerTag.SHADOW_VOID,PowerTag.CHRONO,PowerTag.PHOTON_SHIELD),3500,80,15.0,25.0))
 fun bossForDay(day: Int,mode: Mode): Villain? {
     if(if(mode==Mode.CONTRACT)day !in setOf(3,6,9,12,14) else day<3 || day%3!=0)return null
     return when{day<6->villains[0];day<9->villains[1];day<14->villains[2];mode==Mode.CONTRACT->villains[3];else->villains[((day/3-5)%4+3)%4]}
 }
 fun bossMission(v: Villain)=MissionConfig("boss_${v.id}","УГРОЗА ОМЕГА: ${v.name}",v.rank,MissionType.BOSS_VILLAIN,v.district,v.requirements,
     weights(v.critical),v.critical,5,22.0,45.0,v.cash,v.reputation,v.safetyFail,v.safetyFail,
     ChainConfig(v.requirements,26.0,20.0,v.critical,weights(v.critical),"Ярость: ${v.name}"),
     "Двухфазный рейд. Подавите ауру подходящей силой и подготовьтесь к дилемме второй фазы.",boss=v)
 fun bossDilemma(v: Villain)=DilemmaConfig("rage_${v.id}","Ярость: ${v.name}",listOf(
     DilemmaChoice("Сбить концентрацию злодея",StatAxis.CHARISMA,7.0,"perk_telepathy",true,.20,-.15),
     DilemmaChoice("Принять удар и открыть брешь",StatAxis.MIGHT,6.5,"perk_invulnerable",successMod=.20,failureMod=-.20,force=true),
     DilemmaChoice("Разобрать схему защиты",StatAxis.INTELLECT,6.5,"perk_tactical_genius",true,.15,-.10)),
     "Первая защита разрушена. Злодей меняет тактику: решение определит шансы второй фазы.",setOf(MissionType.BOSS_VILLAIN))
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
     val req=Stats(List(5){if(it==axis.ordinal)(if(tier==0)2.5 else 4.0+tier) else (if(tier==0)1.5 else 2.0+tier*.8)})
     val nextAxis=StatAxis.entries[(axis.ordinal+2)%5]
     val chain=if(type==MissionType.CHAIN)ChainConfig(
         Stats(List(5){if(it==nextAxis.ordinal)(if(tier==0)2.5 else 4.0+tier) else (if(tier==0)1.5 else 2.0+tier*.8)}),
         critical=nextAxis, weights=weights(nextAxis), title=titles[i]+" • Развязка") else null
     MissionConfig("mission_$i",titles[i],listOf("D","C","B","A","S")[tier],type,
         District.entries[(i%4+tier)%4],req,weights(axis),axis,1+i%5,12.0+tier*3,
         if(type==MissionType.URGENT)18.0 else 32.0,300+tier*100,8+tier*3,5.0+tier,3.0,chain,briefings[i],conditions=when(i){
          1->setOf(MissionCondition.ELECTRIC_FIELD);2,10->setOf(MissionCondition.STEALTH)
          4->setOf(MissionCondition.HEAVY_LIFTING);5->setOf(MissionCondition.STORM,MissionCondition.WET_SURFACE)
          8->setOf(MissionCondition.LEAD,MissionCondition.STEALTH);9->setOf(MissionCondition.WET_SURFACE)
          13->setOf(MissionCondition.WATER);15->setOf(MissionCondition.WATER,MissionCondition.HEAVY_LIFTING)
          16,18->setOf(MissionCondition.SUPERHUMANS);17->setOf(MissionCondition.BLACKOUT)
          19->setOf(MissionCondition.SAND);else->emptySet()})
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
