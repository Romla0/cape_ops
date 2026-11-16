package com.capeops.engine
import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import kotlin.math.roundToInt
object RespecEngine {
 fun price(h: Hero)=100+h.level*25
 fun spent(h: Hero): Int {val base=SeedDatabase.heroes.firstOrNull{it.id==h.id}?:return 0;return StatAxis.entries.sumOf{(h.stats[it]-base.stats[it]).coerceAtLeast(0.0)}.roundToInt()+(h.perks-base.perks).size}
 fun reset(c: CampaignState,id: String): CampaignState {
  val h=c.roster.firstOrNull{it.id==id}?:return c;val base=SeedDatabase.heroes.firstOrNull{it.id==id}?:return c
  if(c.cash<price(h) || spent(h)==0)return c
  val statRefund=StatAxis.entries.sumOf{(h.stats[it]-base.stats[it]).coerceAtLeast(0.0)}.roundToInt()
  return c.copy(cash=c.cash-price(h),roster=c.roster.map{if(it.id==id)it.copy(stats=base.stats,perks=base.perks,statPoints=h.statPoints+statRefund,perkPoints=h.perkPoints+(h.perks-base.perks).size)else it})
 }
}
