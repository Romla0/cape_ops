package com.capeops.engine
import com.capeops.data.*
import com.capeops.engine.model.*
object DemoRules {
 val heroIds=setOf("hero_volt_runner","hero_granite","hero_whisper","hero_chronos_rex")
 fun heroPool(c: CampaignState)=if(c.isDemo)SeedDatabase.heroes.filter{it.id in heroIds}else SeedDatabase.heroes
 fun initial(skipTutorial: Boolean=false)=CampaignEngine.initial().copy(day=if(skipTutorial)1 else 0,isDemo=true,tutorialCompleted=skipTutorial,balanceVersion=1)
 fun prepareDay(c: CampaignState): CampaignState {
  if(!c.isDemo)return c
  var next=c
  val gift=if(c.day>=2)heroPool(c).first{it.id=="hero_chronos_rex"}.copy(salary=40)else null
  if(gift!=null && next.roster.none{it.id==gift.id})next=next.copy(roster=next.roster+gift,active=(next.active+gift.id).distinct().take(4),formation=emptyList())
  if(c.day>=3 && next.roster.none{it.id=="hero_volt_runner"}){val volt=SeedDatabase.heroes.first();next=next.copy(roster=next.roster+volt,active=(next.active+volt.id).distinct().take(4),formation=emptyList())}
  return next
 }
 val tutorialOne get()=SeedDatabase.missions[2].copy(id="tutorial_01",title="Учебный патруль",requirements=Stats.all(1.0),critical=StatAxis.AGILITY,maxSlots=3,wait=300.0,execution=5.0,cash=100,reputation=0,chain=null,conditions=emptySet(),cityZone=CityZone.FINANCIAL,briefing="Все требования закрыты → миссия пройдёт без броска. Выберите любого героя и отправьте его на патруль.")
 val tutorialTwo get()=tutorialOne.copy(id="tutorial_02",title="Учебная проверка d20",requirements=Stats.of(4,1,1,1,1),critical=StatAxis.MIGHT,briefing="Не хватает Силы. Нужно 7+, шанс 70%. Этот учебный бросок гарантированно успешен; дальше результат будет случайным.")
 val sand get()=SeedDatabase.missions[4].copy(id="demo_sand_01",title="Песчаный завал",cityZone=CityZone.FINANCIAL,requirements=Stats.of(3,2,2,1,2),critical=StatAxis.MIGHT,conditions=setOf(MissionCondition.SAND),chain=null,maxSlots=3,wait=45.0,execution=10.0,cash=100,reputation=10,briefing="Освободите людей из перехода, засыпанного песком. Хронос не может работать в песке: выберите других героев.")
 val statDilemma=DilemmaConfig("demo_stat","Паника у выхода",listOf(DilemmaChoice("Успокоить людей и вывести по одному",StatAxis.CHARISMA,2.0),DilemmaChoice("Найти безопасный обход",StatAxis.INTELLECT,2.5)),"Толпа перекрыла проход. Выберите план — проверяется одна характеристика отряда.")
 val perkDilemma=DilemmaConfig("demo_perk","Падающая опора",listOf(DilemmaChoice("Удержать опору",StatAxis.MIGHT,3.0,"perk_invulnerable"),DilemmaChoice("Найти слабое крепление",StatAxis.INTELLECT,3.0)),"Опора падает на проход. Неуязвимость поможет удержать её, а Интеллект — убрать угрозу другим способом.")
 fun dilemmaFor(m: MissionConfig): DilemmaConfig?=when{m.id==sand.id->perkDilemma;m.id.startsWith("demo_")->statDilemma;else->null}
 fun plan(c: CampaignState): ShiftPlan {
  if(c.day==0)return ShiftPlan(150.0,140.0,listOf(Mission(tutorialOne,0.0,dilemmaChecked=true),Mission(tutorialTwo,24.0,dilemmaChecked=true)))
  if(c.day>=3)return ShiftPlan(120.0,100.0,emptyList())
  val duration=if(c.day==1)100.0 else 120.0
  val patrol=DistrictBalance.tune(SeedDatabase.missions[2].copy(cityZone=CityZone.FINANCIAL)).copy(id="demo_patrol",wait=40.0,maxSlots=3)
  val circuit=DistrictBalance.tune(SeedDatabase.missions[1].copy(cityZone=CityZone.FINANCIAL)).copy(id="demo_circuit",wait=40.0,maxSlots=3)
  val bank=DistrictBalance.tune(SeedDatabase.missions[0].copy(cityZone=CityZone.FINANCIAL)).copy(id="demo_bank",wait=40.0,maxSlots=3)
  val configs=if(c.day==1)listOf(patrol,circuit,patrol,circuit)else listOf(sand,bank,circuit,patrol)
  return ShiftPlan(duration,duration-20,configs.mapIndexed{i,m->Mission(m.copy(id=if(m.id==sand.id)m.id else m.id+"_$i"),3.0+i*20,dilemmaChecked=i!=0,dilemma=if(i==0)if(c.day==2)perkDilemma else statDilemma else null)})
 }
 fun boss(c: CampaignState): MissionConfig {
  val original=VoidLeague.mission(CityZone.FINANCIAL,c.day)
  val villain=original.boss!!.copy(requirements=Stats(original.requirements.values.map{it*.7}),aura=BossAura("Аура: −0.5 Интеллекта; электричество подавляет её",Stats(listOf(0.0,0.0,-.5,0.0,0.0))))
  return original.copy(id="demo_sentinel_zero",title="Смотритель Ноль",requirements=villain.requirements,boss=villain,chain=null,maxSlots=4,execution=18.0,cash=200,reputation=20,briefing="Одна фаза. Одна дилемма. Аура снижает Интеллект на 0.5, но электричество Вольта подавляет её.")
 }
 fun gate(c: CampaignState,zone: CityZone): String?=when{
  zone!=CityZone.FINANCIAL->"Этот район доступен в полной версии"
  c.day<3->"Смотритель Ноль появится на третьем дне"
  c.active.size !in 3..4->"Выберите от трёх до четырёх героев"
  c.active.any{id->c.roster.none{it.id==id && HeroStatus.INJURED !in it.statuses}}->"Вылечите героев перед боем"
  else->null
 }
 fun settleTutorial(c: CampaignState,s: ShiftState): CampaignState=ArchiveMath.record(c.copy(cash=s.cash,reputation=s.reputation,tutorialCompleted=true,roster=c.roster.map{h->s.heroes.firstOrNull{it.id==h.id}?.copy(fatigue=0,statuses=emptySet(),deployment=DeploymentState.READY,timer=0.0)?:h}),s)
}
