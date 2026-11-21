package com.capeops.engine

import com.capeops.data.*
import com.capeops.engine.model.*
import kotlinx.serialization.json.*
import org.junit.Test
import java.io.File

class UnityCatalogExportTest {
 @Test fun exportFullGameCatalog() {
  val output=System.getenv("CAPE_OPS_CATALOG_OUTPUT")?:return
  val json=Json{encodeDefaults=true}
  fun config(m: MissionConfig)=buildJsonObject{
   json.encodeToJsonElement(m).jsonObject.forEach{(k,v)->put(k,v)}
   put("hasChain",m.chain!=null);put("hasBoss",m.boss!=null)
   put("art",if(m.boss!=null)"arena_"+m.boss.id.removePrefix("league_")+"_stage1" else EventStories.entries.firstOrNull{m.title.startsWith(it.title)}?.let{"event_"+it.key}?:"event_warehouse_patrol")
  }
  val root=buildJsonObject{
   val revision=ProcessBuilder("git","rev-parse","HEAD").start()
   val sourceCommit=revision.inputStream.bufferedReader().readText().trim()
   check(revision.waitFor()==0 && sourceCommit.matches(Regex("[0-9a-f]{40}"))){"Cannot identify catalog source commit"}
   put("sourceCommit",sourceCommit)
   put("sourceVersion","2.8.0")
   put("heroes",json.encodeToJsonElement(SeedDatabase.heroes))
   put("missions",buildJsonArray{SeedDatabase.missions.forEach{add(config(it))}})
   put("dilemmas",json.encodeToJsonElement(SeedDatabase.dilemmas))
   put("perks",json.encodeToJsonElement(SeedDatabase.perks))
   put("bosses",buildJsonArray{VoidLeague.bosses.forEachIndexed{i,b->add(buildJsonObject{
    put("zone",b.zone.name);put("index",i);put("title",b.zone.title);put("villain",json.encodeToJsonElement(b.villain));put("mission",config(VoidLeague.mission(b.zone,1)))
    put("epithet",b.epithet);put("origin",b.origin);put("personality",b.personality);put("combat",b.combat);put("appearance",b.appearance)
    put("clues",JsonArray(BossIntel.clues(b.zone).map{JsonPrimitive(it)}))
   })}})
   put("stories",buildJsonArray{EventStories.entries.forEach{s->add(buildJsonObject{
    put("key",s.key);put("title",s.title);put("success",s.success);put("partial",s.partial);put("failure",s.failure);put("phaseSuccess",s.phaseSuccess);put("phasePartial",s.phasePartial)
   })}})
  }
  File(output).apply{parentFile?.mkdirs();writeText(root.toString())}
 }
}
