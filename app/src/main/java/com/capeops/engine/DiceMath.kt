package com.capeops.engine
import com.capeops.engine.model.*
import kotlin.math.*

data class DiceForecast(val team: Stats,val modifier: Int,val dc: Int,val advantage: Int,val lines: List<String>,val guaranteed: Boolean=false){
 val needed get()=(dc-modifier).coerceIn(2,20)
 val probability get()=if(guaranteed)1.0 else DiceMath.probability(modifier,dc,advantage)
 val percent get()=floor(probability*100+1e-9).toInt()
 val percentText get()="%.2f".format(java.util.Locale.US,probability*100).trimEnd('0').trimEnd('.')
}
object DiceMath {
 var configuration=DiceConfiguration()
  private set
 fun configure(value: DiceConfiguration){configuration=value}
 fun outcome(face: Int,modifier: Int,dc: Int): DiceOutcome {
  val margin=face+modifier-dc
  return when{face==1->DiceOutcome.CRITICAL_FAILURE;face==20 || margin>=configuration.critSuccessMargin->DiceOutcome.CRITICAL_SUCCESS; margin>=0->DiceOutcome.SUCCESS;margin>=configuration.partialBand[0]->DiceOutcome.PARTIAL_SUCCESS;else->DiceOutcome.FAILURE}
 }
 fun probability(modifier: Int,dc: Int,advantage: Int): Double {
  fun wins(face: Int)=outcome(face,modifier,dc) in setOf(DiceOutcome.SUCCESS,DiceOutcome.CRITICAL_SUCCESS)
  return if(advantage==0)(1..20).count{wins(it)}/20.0 else (1..20).sumOf{a->(1..20).count{b->wins(if(advantage>0)maxOf(a,b)else minOf(a,b))}}/400.0
 }
 const val HIGH_FATIGUE = 60
 fun requiresRoll(squad: List<Hero>,team: Stats,m: MissionConfig): Boolean =
  squad.any{it.fatigue>=HIGH_FATIGUE} || StatAxis.entries.any{team[it]+1e-9<m.requirements[it]}
 fun result(check: DiceCheck)=if(check.automatic)DiceOutcome.SUCCESS else outcome(check.face,check.modifier,check.dc)
 fun forecast(squad: List<Hero>,m: MissionConfig,pairs: Map<String,Int> = emptyMap(),hq: String="standard",dilemmaFailed: Boolean=false,day: Int=1,mode: Mode=Mode.CONTRACT,agency: Map<String,Int> = emptyMap()): DiceForecast {
  require(squad.isNotEmpty())
  val effective=RadarMath.effective(squad,hq,m,diceRules=true,agency=agency)
  val substitute=squad.indexOfFirst{it.id==m.powers.substituteMightHero}.takeIf{it>=0}?.let{effective[it][StatAxis.MIGHT]}
  val team=Stats(StatAxis.entries.map{a->
   var v=effective.maxOf{it[a]}+when(a){StatAxis.MIGHT->m.powers.mightBonus;StatAxis.INTELLECT->m.powers.intellectBonus;else->0.0}
   if(substitute!=null && v<m.requirements[a])v=maxOf(v,substitute)
   v.coerceIn(0.0,10.0)
  })
  val t=StatAxis.entries.sumOf{team[it]*m.weights[it]};val r=StatAxis.entries.sumOf{m.requirements[it]*m.weights[it]}
  val criticalGap=(m.requirements[m.critical]-team[m.critical]).coerceAtLeast(0.0)
  val stats=(configuration.modScale*(t-r)-criticalGap).roundToInt().coerceIn(-configuration.modStatsCap,configuration.modStatsCap)
  val size=configuration.sizeBonus[squad.size.toString()]?:0
  var synergy=0.0
  for(i in squad.indices)for(j in i+1 until squad.size){val wins=pairs[pairKey(squad[i].id,squad[j].id)]?:0;synergy=maxOf(synergy,when{wins>=7->1.5;wins>=4->1.0;wins>=2->.5;else->0.0})}
  val leader=if(squad.size>=3 && squad.any{it.temperament==Temperament.TEAM_PLAYER})1 else 0
  val telepathy=if(m.critical==StatAxis.CHARISMA && squad.any{"perk_telepathy" in it.perks})2 else 0
  val stress=squad.maxOf{HeroMissionRules.stress(it)}
  val fatigue=floor(squad.map{it.fatigue}.average()/25).toInt()
  val boss=if(BossMath.suppressed(squad,m.boss))2 else 0
  val power=if(m.powers.successFloor>0)4 else if(m.powers.shadowBonus>0)3 else 0
  val bonus=if(synergy>=1.5)0.0 else synergy
  val total=(stats+size+leader+telepathy-stress-fatigue+boss+power+bonus+AgencyEngine.level(agency,"negotiator")).roundToInt().coerceIn(configuration.modTotalCap[0],configuration.modTotalCap[1])
  val adv=synergy>=1.5 || squad.any{it.temperament==Temperament.LONER} || (squad.size>=3 && squad.any{"perk_inspiring" in it.perks}) || m.powers.successFloor>0 || (MissionCondition.STEALTH in m.conditions && squad.any{it.id in setOf("hero_arachnid_stealth","hero_whisper")})
  val conflict=DispatchAdvice.conflict(squad)
  val deficit=m.requirements[m.critical]>0 && team[m.critical]/m.requirements[m.critical]<.5
  val dis=deficit || conflict || stress>=2 || dilemmaFailed || squad.any{it.fatigue>=80}
  val advantage=if(adv==dis)0 else if(adv)1 else -1
  val dc=(configuration.dcByTier[m.tier]?:11)+if(mode==Mode.ENDLESS)floor((day-1)*configuration.dcPerDayEndless).toInt()else 0
  val lines=buildList{
   if(agency.isNotEmpty())add("Агентство: бонусы характеристик учтены • Связь +${AgencyEngine.level(agency,"negotiator")}")
   add("По каждой характеристике работает лучший показатель в отряде")
   add("Отряд T: ${"%.2f".format(java.util.Locale.US,t)} • Требование R: ${"%.2f".format(java.util.Locale.US,r)}")
   add("Характеристики: $stats • Численность: +$size • Лидер: +$leader")
   add("Синергия: ${if(synergy>=1.5)"преимущество" else "+$bonus"} • Телепатия: +$telepathy")
   add("Стресс: −$stress • Усталость: −$fatigue • Контрсила: +$boss • Способность: +$power")
   if(deficit)add("Помеха: ключевой стат закрыт менее чем наполовину")
   if(conflict)add("Помеха: конфликт темпераментов")
   if(dilemmaFailed)add("Помеха: неудачная дилемма")
   if(squad.any{it.fatigue>=80})add("Помеха: крайняя усталость")
   if(adv && dis)add("Преимущество и помеха взаимно погашены")
  }
  if(m.id=="tutorial_02")return DiceForecast(team,0,7,0,listOf("Учебный бросок: результат зафиксирован"),guaranteed=false)
  return DiceForecast(team,total,dc,advantage,lines,guaranteed=!requiresRoll(squad,team,m))
 }
 fun dilemma(squad: List<Hero>,m: MissionConfig,c: DilemmaChoice,hq: String,agency: Map<String,Int> = emptyMap()): Pair<DiceForecast,Boolean>{
  val stats=RadarMath.effective(squad,hq,m,diceRules=true,agency=agency)
  val value=c.axis?.let{axis->stats.maxOfOrNull{it[axis]}?:0.0}?:5.0
  val dc=when{c.threshold<5->10;c.threshold<6->13;else->16}
  val auto=(c.perk!=null && squad.any{c.perk in it.perks}) || (squad.none{it.fatigue>=HIGH_FATIGUE} && (c.axis==null || value>=c.threshold))
  return DiceForecast(Stats.all(value),(value-5).roundToInt()+AgencyEngine.level(agency,"negotiator"),dc,0,listOf("Лучший герой: ${value} • Модификатор: ${(value-5).roundToInt()}")) to auto
 }
}
