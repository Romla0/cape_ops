package com.capeops.engine
import com.capeops.engine.model.*
data class AgencyDepartment(val id: String,val name: String,val purpose: String,val badge: String)
object AgencyEngine {
 val departments=listOf(
  AgencyDepartment("training","Тренировочный зал","Физические задания и спасательные операции","СИЛ"),
  AgencyDepartment("tech","Аналитический центр","Взлом, расследования и технические задачи","ИНТ"),
  AgencyDepartment("media","Школа переговоров","Дипломатия и дополнительная оплата вызовов","ХАР"),
  AgencyDepartment("helicopters","Транспортный отдел","Ловкость и быстрый путь к месту вызова","ЛОВ"),
  AgencyDepartment("negotiator","Тактическая связь","Помощь в сложных проверках и защита города","СВЯЗЬ"),
  AgencyDepartment("recovery","Центр восстановления","Меньше усталости и быстрее отдых","ОТДЫХ")
 )
 const val MAX_LEVEL=3
 fun requiredHQ(id: String,next: Int)=when(id){
  "training","recovery"->listOf(1,2,4)[(next-1).coerceIn(0,2)]
  "tech","media"->listOf(2,3,5)[(next-1).coerceIn(0,2)]
  "helicopters"->listOf(3,4,5)[(next-1).coerceIn(0,2)]
  else->if(next==1)4 else 5
 }
 fun hqLevel(c: CampaignState)=maxOf(c.headquartersLevel.coerceIn(1,5),when{c.capacity>=15->4;c.capacity>=12->3;c.capacity>=9->2;else->1},levels(c).maxOfOrNull{requiredHQ(it.key,it.value)}?:1)
 fun hqPrice(c: CampaignState)=listOf(300,700,1400,2400).getOrNull(hqLevel(c)-1)
 fun capacityLimit(c: CampaignState)=listOf(6,9,12,15,15)[hqLevel(c)-1]
 fun upgradeHQ(c: CampaignState): CampaignState {
  val cost=hqPrice(c)?:return c
  if(c.cash<cost)return c
  return c.copy(cash=c.cash-cost,headquartersLevel=hqLevel(c)+1)
 }
 fun hqFeature(level: Int)=when(level){
  1->"Тренировочный зал и восстановление I • до 6 мест"
  2->"Аналитика и переговоры • базовые отделы до II • до 9 мест"
  3->"Транспорт • аналитика и переговоры до II • до 12 мест"
  4->"Тактическая связь • физподготовка и восстановление до III • до 15 мест"
  else->"Все отделы до III • аптечки за $50"
 }

 fun level(levels: Map<String,Int>,key: String)=(levels[key]?:0).coerceIn(0,MAX_LEVEL)
 fun levels(c: CampaignState): Map<String,Int> = departments.associate{it.id to maxOf(level(c.agencyLevels,it.id),if(it.id in c.unlocks && it.id in BaseEngine.prices)1 else 0)}.filterValues{it>0}
 fun price(level: Int)=listOf(100,250,500).getOrNull(level)
 fun buy(c: CampaignState,id: String): CampaignState {
  if(departments.none{it.id==id})return c
  val levels=levels(c);val current=level(levels,id);val cost=price(current)?:return c
  if(c.cash<cost || hqLevel(c)<requiredHQ(id,current+1))return c
  return c.copy(cash=c.cash-cost,agencyLevels=levels+(id to current+1))
 }
 fun stat(levels: Map<String,Int>,axis: StatAxis)=when(axis){
  StatAxis.MIGHT,StatAxis.ENDURANCE->.5*level(levels,"training")
  StatAxis.INTELLECT->level(levels,"tech").toDouble()
  StatAxis.CHARISMA->level(levels,"media").toDouble()
  StatAxis.AGILITY->.5*level(levels,"helicopters")
 }
 fun travel(levels: Map<String,Int>)=level(levels,"helicopters").let{if(it==0)1.0 else 1-(.05+.1*it)}
 fun safety(levels: Map<String,Int>)=level(levels,"negotiator").let{if(it==0)1.0 else 1-(.15+.1*it)}
 fun rest(levels: Map<String,Int>)=1-.1*level(levels,"recovery")
 fun income(levels: Map<String,Int>)=1+.2*level(levels,"media")
 fun fatigue(levels: Map<String,Int>)=2*level(levels,"recovery")
 fun funding(s: ShiftState)=if(!s.agencyFunding || s.isBossEncounter)0 else 2*s.successes+s.partials+if(s.failures==0 && s.partials==0 && s.successes>0)3 else 0
 fun effect(id: String,level: Int): String {
  if(level==0)return "Не улучшено"
  return when(id){
   "training"->"+${level*.5} к Силе и Стойкости каждого героя"
   "tech"->"+$level к Интеллекту каждого героя"
   "media"->"+$level к Харизме • +${level*20}% оплаты вызовов"
   "helicopters"->"+${level*.5} к Ловкости • путь короче на ${5+level*10}%"
   "negotiator"->"+$level к скрытой проверке • штраф городу меньше на ${15+level*10}%"
   else->"−${level*2} усталости за этап • отдых быстрее на ${level*10}%"
  }
 }
}
