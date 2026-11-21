package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import kotlinx.serialization.json.*
import org.junit.Test
import java.io.File
import java.util.Random

// Opt-in golden fixture generator. Calls the production Android engine unchanged.
class UnityDiceParityExportTest {
 @Test fun exportAndroidForecasts() {
  val output=System.getenv("CAPE_OPS_PARITY_OUTPUT")?:return
  val rng=Random(273)
  fun keyValues(values: Map<String,Int>)=buildJsonArray{values.forEach{(k,v)->add(buildJsonObject{put("key",k);put("value",v)})}}
  fun stats(values: List<Double>)=JsonArray(values.map{JsonPrimitive(it)})
  fun strings(values: Iterable<String>)=JsonArray(values.map{JsonPrimitive(it)})
  val rows=buildJsonArray {
   for(index in 0 until 256) {
    val size=1+index%5
    val heroes=SeedDatabase.heroes.shuffled(kotlin.random.Random(index+273)).take(size).mapIndexed{i,h->
     h.copy(fatigue=if(index<13)0 else rng.nextInt(101),stress=if(index<13)0 else rng.nextInt(4),
      statuses=if(index<13)emptySet()else HeroStatus.entries.filter{rng.nextInt(4)==0}.toSet(),
      perks=if(index%7==0)h.perks+setOf("perk_static_shield","perk_solo_surge","perk_telepathy","perk_inspiring")else h.perks)
    }
    val original=SeedDatabase.missions[index%SeedDatabase.missions.size]
    val boss=if(index%3==0)SeedDatabase.villains[index%SeedDatabase.villains.size]else null
    val powers=MissionPowers(mightBonus=if(index%11==0)3.0 else 0.0,intellectBonus=if(index%13==0)3.0 else 0.0,
     shadowBonus=if(index%17==0).15 else 0.0,successFloor=if(index%19==0).2 else 0.0,
     substituteMightHero=if(index%23==0)heroes[0].id else null)
    val mission=original.copy(boss=boss,powers=powers)
    val agency=if(index<13)emptyMap()else mapOf("training" to rng.nextInt(5),"helicopters" to rng.nextInt(5),"tech" to rng.nextInt(5),"media" to rng.nextInt(5),"negotiator" to rng.nextInt(5))
    val pairs=buildMap{for(i in heroes.indices)for(j in i+1 until heroes.size)put(pairKey(heroes[i].id,heroes[j].id),listOf(0,2,4,7)[rng.nextInt(4)])}
    val hq=listOf("standard","tech","media")[index%3];val dilemma=index%5==0;val day=1+index%24;val mode=if(index%2==0)Mode.CONTRACT else Mode.ENDLESS
    val forecast=DiceMath.forecast(heroes,mission,pairs,hq,dilemma,day,mode,agency)
    val effective=RadarMath.effective(heroes,hq,mission,diceRules=true,agency=agency)
    add(buildJsonObject {
     put("name","android_$index")
     put("heroes",buildJsonArray{heroes.forEach{h->add(buildJsonObject{
      put("id",h.id.removePrefix("hero_"));put("temperament",h.temperament.name);put("rarity",h.rarity.name);put("powerTag",h.powerTag?.name?:"")
      put("stats",stats(h.stats.values));put("perks",strings(h.perks));put("statuses",strings(h.statuses.map{it.name}));put("fatigue",h.fatigue);put("stress",h.stress)
     })}})
     put("mission",buildJsonObject {
      put("id",mission.id);put("tier",mission.tier);put("critical",mission.critical.ordinal);put("requirements",stats(mission.requirements.values));put("weights",stats(mission.weights.values));put("conditions",strings(mission.conditions.map{it.name}));put("hasBoss",boss!=null)
      put("powers",buildJsonObject{put("mightBonus",powers.mightBonus);put("intellectBonus",powers.intellectBonus);put("shadowBonus",powers.shadowBonus);put("successFloor",powers.successFloor);put("substituteMightHero",powers.substituteMightHero?.removePrefix("hero_")?:"")})
      if(boss!=null)put("boss",buildJsonObject{put("penalties",stats(boss.aura.penalties.values));put("weaknesses",strings(boss.weaknessPowerTags.map{it.name}));put("immuneTags",strings(boss.aura.immuneTags.map{it.name}))})
     })
     put("context",buildJsonObject{put("hq",hq);put("day",day);put("endless",mode==Mode.ENDLESS);put("dilemmaFailed",dilemma);put("agency",keyValues(agency));put("pairs",keyValues(pairs.mapKeys{it.key.replace("hero_","")}))})
     put("team",stats(forecast.team.values));put("effective",buildJsonArray{effective.forEach{add(buildJsonObject{put("values",stats(it.values))})}})
     put("modifier",forecast.modifier);put("dc",forecast.dc);put("advantage",forecast.advantage);put("automatic",forecast.guaranteed);put("probability",forecast.probability);put("percent",forecast.percent)
     put("outcomes",strings((1..20).map{DiceMath.outcome(it,forecast.modifier,forecast.dc).name}))
    })
   }
  }
  File(output).apply{parentFile?.mkdirs();writeText(buildJsonObject{put("source","Android DiceMath + RadarMath, production config 2.0");put("cases",rows)}.toString())}
  println("Exported ${rows.size} Android forecasts to $output")
 }
}
