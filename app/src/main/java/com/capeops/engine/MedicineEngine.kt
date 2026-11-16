package com.capeops.engine
import com.capeops.engine.model.*
object MedicineEngine {
 fun price(c: CampaignState)=if(AgencyEngine.hqLevel(c)>=5)50 else 75
 fun normalize(c: CampaignState)=if(c.medkits>3)c.copy(cash=c.cash+(c.medkits-3)*price(c),medkits=3)else c
 fun buy(c: CampaignState): CampaignState = if(c.cash<price(c) || c.medkits>=3)c else c.copy(cash=c.cash-price(c),medkits=c.medkits+1)
 fun heal(c: CampaignState,id: String): CampaignState {
  if(c.roster.none{it.id==id && HeroStatus.INJURED in it.statuses})return c
  val stocked=if(c.medkits>0)c else buy(c)
  if(stocked.medkits<=0)return c
  return stocked.copy(medkits=stocked.medkits-1,roster=stocked.roster.map{if(it.id==id)it.copy(statuses=it.statuses-HeroStatus.INJURED,deployment=DeploymentState.BENCHED,timer=0.0)else it})
 }
}
object DistrictBalance {
 fun tune(m: MissionConfig): MissionConfig {
  if(m.id.startsWith("tutorial_") || m.id.startsWith("demo_") || m.boss!=null)return m
  val region=(m.cityZone?:CityZone.FINANCIAL).ordinal
  val required=Stats(StatAxis.entries.map{if(it==m.critical)(if(it==StatAxis.CHARISMA)2.0 else 3.0)+region*.75 else 2.0+region*.5})
  val tier=when(region){0->"D";1,2->"C";3,4->"B";5,6->"A";else->"S"}
  return m.copy(requirements=required,tier=tier,cash=80+region*25,reputation=6+region*2,wait=if(region==0)32.0 else (30-region).toDouble(),execution=(8+region).toDouble(),maxSlots=if(region==0)maxOf(2,m.maxSlots)else m.maxSlots,
   safetyFail=2.0+region*.6,safetyIgnore=1.0+region*.4,chain=m.chain?.let{it.copy(requirements=Stats(StatAxis.entries.map{axis->if(axis==it.critical)3.0+region*.75 else 2.0+region*.5}))})
 }
 fun injury(m: MissionConfig,hero: Hero,critical: Boolean=false): Double {
  if(m.id.startsWith("demo_") || m.id.startsWith("practice_"))return 0.0
  val region=(m.cityZone?:CityZone.FINANCIAL).ordinal
  if(region==0)return if(m.boss==null)0.0 else .025
  val base=if(m.boss!=null).12+region*.015 else .04+region*.025
  return ((base-hero.stats[StatAxis.ENDURANCE]*.007).coerceAtLeast(.01)*(if(critical)1.5 else 1.0)).coerceAtMost(.3)
 }
 fun migrate(c: CampaignState): CampaignState {
  if(c.balanceVersion>=1)return c
  val learning=c.outcome==Outcome.PLAYING && CityProgress.unlocked(c).all{it==CityZone.FINANCIAL}
  return c.copy(balanceVersion=1,roster=if(learning)c.roster.map{it.copy(statuses=it.statuses-HeroStatus.INJURED-HeroStatus.STRESSED,stress=0)}else c.roster)
 }
}
