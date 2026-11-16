package com.capeops.engine

import com.capeops.data.SeedDatabase
import com.capeops.engine.model.*
import kotlin.random.Random

data class MarketRefresh(val campaign: CampaignState,val offers: List<String>,val seed: Int,val note: String)

object MarketEngine {
    fun available(c: CampaignState)=DemoRules.heroPool(c).filter{h->c.roster.none{it.id==h.id} && (h.rarity.ordinal<Rarity.LEGENDARY.ordinal || c.reputation>=120 || c.eliteMarketUnlocked)}

    fun refresh(c: CampaignState,offers: List<String>,seed: Int,reroll: Boolean=false,axis: StatAxis?=null): MarketRefresh {
        val pool=available(c)
        val current=offers.distinct().filter{id->pool.any{it.id==id}}.take(3)
        val cost=if(axis!=null)300 else if(reroll)100 else 0
        if(pool.isEmpty())return MarketRefresh(c,emptyList(),seed,"Все герои уже в агентстве. Деньги не списаны.")
        if(pool.size<=3)return MarketRefresh(c,pool.map{it.id},seed,"Показаны все оставшиеся кандидаты — бесплатно.")
        if(c.cash<cost)return MarketRefresh(c,current,seed,"Недостаточно денег: требуется $$cost.")
        if(cost==0 && current.isNotEmpty())return MarketRefresh(c,current+pool.filter{it.id !in current}.take(3-current.size).map{it.id},seed,"")
        val nextSeed=seed+1
        var selected=if(axis!=null)pool.sortedWith(compareByDescending<Hero>{it.stats[axis]}.thenBy{it.id}).take(3)
            else pool.shuffled(Random(nextSeed)).take(3)
        if(axis!=null && selected.map{it.id}.toSet()==current.toSet())
            return MarketRefresh(c,selected.map{it.id},seed,"Лучшие по выбранному стату уже в предложении. Деньги не списаны.")
        if(reroll && axis==null && selected.map{it.id}.toSet()==current.toSet()){
            val outsider=pool.first{it.id !in current}
            selected=listOf(outsider)+selected.take(2)
        }
        return MarketRefresh(c.copy(cash=c.cash-cost),selected.map{it.id},nextSeed,
            if(axis!=null)"Целевой поиск выполнен. Расход $300." else if(reroll)"Новый набор кандидатов. Расход $100." else "")
    }

    fun elite(c: CampaignState,seed: Int): MarketRefresh {
        if(c.cash<500)return MarketRefresh(c,emptyList(),seed,"Для элитного поиска нужно $500.")
        val legends=SeedDatabase.heroes.filter{h->h.rarity.ordinal>=Rarity.LEGENDARY.ordinal && c.roster.none{it.id==h.id}}
        if(legends.isEmpty())return MarketRefresh(c,emptyList(),seed,"Все легенды уже в агентстве. Деньги не списаны.")
        if(c.eliteMarketUnlocked)return MarketRefresh(c,legends.map{it.id},seed,"Легенды уже открыты элитным поиском. Деньги не списаны.")
        return MarketRefresh(c.copy(cash=c.cash-500,eliteMarketUnlocked=true),legends.map{it.id},seed+1,"Элитный поиск: легенды доступны для найма. Расход $500.")
    }

    fun hire(c: CampaignState,offers: List<String>,seed: Int,id: String): MarketRefresh {
        if(id !in offers)return MarketRefresh(c,offers,seed,"Кандидат отсутствует в текущем предложении.")
        val next=BaseEngine.recruit(c,id)
        if(next==c)return MarketRefresh(c,offers,seed,if(c.roster.size>=c.capacity)"Штаб заполнен. Сначала расширьте ростер." else "Найм недоступен: проверьте баланс.")
        val remaining=offers.filter{it!=id}
        val pool=available(next)
        val normalized=if(pool.size<=3)pool.map{it.id}else remaining
        return MarketRefresh(next,normalized,seed,"Герой принят. Зарплаты: $${next.roster.sumOf{it.salary}} в день.")
    }
}
