package com.capeops.engine
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
object WaveDirector {
 fun capacity(n: Int)=n*155.0*.75
 fun squads(heroes: List<Hero>, cap: Int): List<List<Hero>> = (1 until (1 shl heroes.size)).map { mask->heroes.filterIndexed{i,_->mask and (1 shl i)!=0} }.filter{it.size<=cap}
 fun schedule(heroes: List<Hero>, day: Int, mode: Mode, hq: String, dispatcher: Set<String>): List<Mission> {
 require(heroes.size in 1..5)
 val crisis=if(mode==Mode.ENDLESS)(day-1)/3 else 0
 val crimes=(crisis+2)/3;val tech=(crisis+1)/3
 val candidates=SeedDatabase.missions.filter { it.tier in if(day<4)listOf("D","C") else if(day<8)listOf("D","C","B") else listOf("D","C","B","A","S") }.map{m->
 if(tech>0)m.copy(requirements=Stats(m.requirements.values.mapIndexed{i,v->v+if(i==2)tech.toDouble() else 0.0}))else m
 }.map{if(crimes>0)it.copy(wait=it.wait*Math.pow(.85,crimes.toDouble()))else it}
 var budget=capacity(heroes.size)*Math.pow(1.15,crimes.toDouble())
 val result=mutableListOf<Mission>()
 // Each phase receives its own hero-second budget; select only feasible mission/squad combinations.
 for((phase,range) in listOf(.25 to (0.0 to 50.0),.55 to (50.0 to 130.0),.20 to (130.0 to 155.0)).withIndex()) {
 var phaseBudget=budget*range.first;var index=0
 while(index<8){
 val pool=candidates.mapNotNull{m->val best=squads(heroes,m.maxSlots).filter{RadarMath.calculate(it,m,hq=hq).percent>=75}.minByOrNull{it.size*(2*TravelMath.duration(it,m.district,hq,dispatcher)+m.execution+(m.chain?.execution?:0.0))};best?.let{m to (it.size*(2*TravelMath.duration(it,m.district,hq,dispatcher)+m.execution+(m.chain?.execution?:0.0)))}}.filter{it.second<=phaseBudget}
 if(pool.isEmpty())break
 val chosen=pool[(day+phase*3+index)%pool.size];phaseBudget-=chosen.second
 val t=range.second.first+index*(range.second.second-range.second.first)/8
 result+=Mission(chosen.first.copy(id="d${day}_p${phase}_$index"),t)
 index++
 }
 }
 return result.sortedBy{it.spawnAt}
 }
}
