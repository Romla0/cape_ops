package com.capeops.engine
import com.capeops.data.VoidLeague
import com.capeops.engine.model.*
import kotlin.random.Random
object BossIntel {
 const val REQUIRED=3
 const val CHANCE=.25
 fun count(c: CampaignState,z: CityZone)=if(z in c.defeatedDistrictBosses)REQUIRED else (c.bossIntel[z]?:0).coerceIn(0,REQUIRED)
 fun merge(a: Map<CityZone,Int>,b: Map<CityZone,Int>)=(a.keys+b.keys).associateWith{maxOf(a[it]?:0,b[it]?:0).coerceIn(0,REQUIRED)}
 fun target(c: CampaignState)=CityZone.entries.firstOrNull{it !in c.defeatedDistrictBosses}?.takeIf{count(c,it)<REQUIRED}
 /** One independent 25% roll per scheduled call, at most one intel call per shift. */
 fun schedule(c: CampaignState,calls: List<Mission>): List<Mission> {
  val target=target(c)?:return calls
  val random=Random(c.day*7919+target.ordinal*101+421)
  val index=calls.indices.firstOrNull{i->(c.day>1 || i>0) && random.nextDouble()<CHANCE}?:return calls
  return calls.mapIndexed{i,m->if(i==index)m.copy(config=m.config.copy(intelTarget=target))else m}
 }
 fun clues(z: CityZone): List<String> = when(z){
  CityZone.FINANCIAL->listOf("Квартальные терминалы передают записи в один наблюдательный узел.","Дроны контролёра связаны общей сетью. Кибервзлом или электричество нарушат её работу.","Найден серый узел в Нулевом квартале. Вход открывает путь к Смотрителю Ноль.")
  CityZone.GREENWICH->listOf("В доках пропадают цепи и детали судовых механизмов. След ведёт к старому сухому доку.","Экзоскелет противника использует магнитные лебёдки. Подойдут электричество и кибервзлом.","Расписание портовых кранов расшифровано. Адмирал Ржавчина появится в сухом доке.")
  CityZone.CHINATOWN->listOf("Свидетели описывают разных подозреваемых в одной и той же неоновой маске.","Иллюзии зависят от света и связи. Часть отражений не отбрасывает правильную тень.","Найден настоящий маршрут хозяйки Неон-стрит. Можно выйти на Неон-Мираж.")
  CityZone.HELLS_KITCHEN->listOf("Из цехов Котла вывозят заготовки с эмблемой разорванного круга.","В промышленном комплексе накапливается жар. Нужна команда для работы под давлением.","Установлено время переплавки. Горн будет у центральной печи.")
  CityZone.MIDTOWN->listOf("Подставные фирмы скупают кварталы Корп-Плазы через одинаковые договоры.","В документах скрыты псионические команды. Обычные переговоры здесь опасны.","Разобран последний контракт. Найден кабинет и защищённый маршрут Канцлера Векса.")
  CityZone.PARK->listOf("В Био-Эдеме обнаружены корни, повторяющие контур подземных коммуникаций.","Споры передают сигналы между очагами. Для входа понадобится защита команды.","Найдено центральное споровое гнездо. След ведёт к Матроне Спор.")
  CityZone.WEST_SIDE->listOf("В Вест-Хайтс люди слышат команды, но записи содержат лишь тишину.","Сигнал подавления идёт от резонансных колец. Бой потребует устойчивой координации.","Найден изолированный зал Архонта Глушителя. Частота доступа расшифрована.")
  CityZone.EAST_SIDE->listOf("У Шпиля обнаружены обломки, зависшие над землёй без видимой опоры.","Гравитационные импульсы идут волнами. Тяжёлая команда может потерять манёвренность.","Вычислено окно между импульсами. Можно добраться до Барона Обрыва.")
  CityZone.HARLEM->listOf("Приказы всем ячейкам Лиги сходятся к одному зашифрованному источнику.","Символ разорванного круга оказался частью протокола Пустоты, а не просто эмблемой.","Раскрыт последний канал связи. Путь к Императору Ноксу открыт.")
 }
}
