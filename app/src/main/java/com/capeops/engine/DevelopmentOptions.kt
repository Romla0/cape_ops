package com.capeops.engine
import com.capeops.engine.model.*
import com.capeops.data.SeedDatabase
data class DevelopmentOption(val target: String,val text: String)
object DevelopmentOptions {
 fun available(c: CampaignState): List<DevelopmentOption> = buildList{
  val stats=c.roster.sumOf{it.statPoints};val perks=c.roster.sumOf{it.perkPoints}
  if(stats>0)add(DevelopmentOption("morning","Характеристики героев: $stats очк. развития"))
  if(perks>0)add(DevelopmentOption("morning","Способности героев: $perks очк. перков"))
  val hire=SeedDatabase.heroes.count{h->c.roster.none{it.id==h.id} && c.cash>=h.hire && c.roster.size<c.capacity && (h.rarity.ordinal<Rarity.LEGENDARY.ordinal || c.reputation>=120 || c.eliteMarketUnlocked)}
  if(hire>0)add(DevelopmentOption("morning","Можно нанять героев: $hire"))
  val upgrades=AgencyEngine.departments.count{d->val n=AgencyEngine.level(AgencyEngine.levels(c),d.id);val price=AgencyEngine.price(n);price!=null && c.cash>=price && AgencyEngine.hqLevel(c)>=AgencyEngine.requiredHQ(d.id,n+1)}
  if(upgrades>0)add(DevelopmentOption("agency","Доступны улучшения отделов: $upgrades"))
  if(AgencyEngine.hqPrice(c)?.let{c.cash>=it}==true)add(DevelopmentOption("agency","Можно повысить уровень штаб-квартиры"))
  if((c.medkits>0 || c.cash>=MedicineEngine.price(c)) && c.roster.any{HeroStatus.INJURED in it.statuses})add(DevelopmentOption("morning","Можно вылечить травмированных героев"))
  if(c.cash>=BaseEngine.treatmentCost(c) && c.roster.any{HeroMissionRules.stress(it)>0})add(DevelopmentOption("morning","Доступно снятие стресса"))
 }
}
