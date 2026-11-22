using System;
using System.Linq;
using System.Collections.Generic;

namespace CapeOps.Game
{
    public static class Agency
    {
        public static readonly string[] Keys={"training","tech","media","helicopters","negotiator","recovery"};
        public static readonly string[] Names={"Тренировочный зал","Аналитический центр","Школа переговоров","Транспортный отдел","Тактическая связь","Центр восстановления"};
        public static string UpgradeHQ(Campaign c)
        {
            int price=Rules.HQPrice(c);if(price==0)return "Штаб максимального уровня";
            if(c.cash<price)return "Недостаточно денег";
            c.cash-=price;c.headquartersLevel=Rules.HQ(c)+1;return null;
        }
        public static string Upgrade(Campaign c,string key)
        {
            if(!Keys.Contains(key))return "Неизвестный отдел";
            int level=Rules.Level(c.agency,key);if(level>=3)return "Максимальный уровень";
            int price=new[]{100,250,500}[level];
            if(Rules.HQ(c)<Rules.RequiredHQ(key,level+1))return "Нужен штаб уровня "+Rules.RequiredHQ(key,level+1);
            if(c.cash<price)return "Недостаточно денег";
            c.cash-=price;var entry=c.agency.FirstOrDefault(x=>x.key==key);
            if(entry==null)c.agency.Add(new Level{key=key,value=1});else entry.value++;
            return null;
        }
        public static string Expand(Campaign c)
        {
            if(c.capacity>=15 || c.capacity>=Rules.Capacity(c))return "Сначала улучшите штаб";
            int price=c.capacity==6?1000:2000;if(c.cash<price)return "Недостаточно денег";
            c.cash-=price;c.capacity=c.capacity==6?9:c.capacity==9?12:15;return null;
        }
        public static void NormalizeMedicine(Campaign c)
        {
            if(c.medkits<=3)return;
            c.cash+=(c.medkits-3)*Rules.MedicinePrice(c);c.medkits=3;
        }
        public static string BuyMedicine(Campaign c)
        {
            if(c.medkits>=3)return "Лимит аптечек: три";
            int price=Rules.MedicinePrice(c);if(c.cash<price)return "Недостаточно денег";
            c.cash-=price;c.medkits++;return null;
        }
        public static string Heal(Campaign c,string id)
        {
            var hero=c.roster.FirstOrDefault(h=>h.id==id);if(hero==null || !hero.Injured)return "Герой здоров";
            if(c.medkits<=0){var error=BuyMedicine(c);if(error!=null)return error;}
            if(c.medkits<=0)return "Нет аптечек";
            c.medkits--;hero.statuses.Remove("INJURED");hero.deployment="BENCHED";hero.timer=0;return null;
        }
        public static string TreatStress(Campaign c,string id)
        {
            var hero=c.roster.FirstOrDefault(h=>h.id==id);if(hero==null || !hero.statuses.Contains("STRESSED"))return "Стресса нет";
            int price=Rules.HQ(c)>=5?150:250;if(c.cash<price)return "Недостаточно денег";
            c.cash-=price;hero.stress=0;hero.statuses.Remove("STRESSED");return null;
        }
        public static string ToggleActive(Campaign c,string id)
        {
            if(c.active.Contains(id)){c.active.Remove(id);return null;}
            var hero=c.roster.FirstOrDefault(h=>h.id==id);if(hero==null)return "Герой не нанят";
            if(hero.Injured)return "Сначала вылечите героя";if(c.active.Count>=(c.isDemo?4:5))return "На смену выходят до пяти героев";
            c.active.Add(id);return null;
        }
        public static string Stat(Campaign c,string id,int axis)
        {
            var hero=c.roster.FirstOrDefault(h=>h.id==id);if(hero==null || axis<0 || axis>=5)return "Нет героя";
            if(hero.statPoints<=0)return "Нет очков характеристик";if(hero.stats.values[axis]>=10)return "Максимум: 10";
            hero.statPoints--;hero.stats.values[axis]=Math.Min(10,hero.stats.values[axis]+1);return null;
        }
        public static string Perk(Campaign c,string id,string perk)
        {
            var hero=c.roster.FirstOrDefault(h=>h.id==id);if(hero==null || !GameData.All.perks.Any(p=>p.id==perk))return "Нет перка";
            if(hero.perkPoints<=0 || hero.Has(perk))return "Перк недоступен";
            hero.perkPoints--;hero.perks.Add(perk);return null;
        }
        public static int RespecPrice(Hero h)=>100+h.level*25;
        public static string Respec(Campaign c,string id)
        {
            var hero=c.roster.FirstOrDefault(h=>h.id==id);if(hero==null)return "Нет героя";
            var canonical=GameData.All.heroes.First(h=>h.id==id);
            int stats=Rules.Round(Enumerable.Range(0,5).Sum(a=>Math.Max(0,hero.stats.values[a]-canonical.stats.values[a])));
            int perks=hero.perks.Except(canonical.perks).Count();
            if(stats+perks==0)return "Нет потраченных очков";
            if(c.cash<RespecPrice(hero))return "Недостаточно денег";
            c.cash-=RespecPrice(hero);hero.stats=GameData.Copy(canonical.stats);hero.perks=new List<string>(canonical.perks);hero.statPoints+=stats;hero.perkPoints+=perks;return null;
        }
        public static Hero[] Candidates(Campaign c)=>GameData.All.heroes.Where(h=>(!c.isDemo || DemoRules.HeroIds.Contains(h.id)) && (!c.isDemo || h.id!="hero_chronos_rex" || c.day>=2) && c.roster.All(r=>r.id!=h.id) && (h.rarity!="LEGENDARY" && h.rarity!="MYTHIC" || c.reputation>=120 || c.eliteMarketUnlocked)).ToArray();
        public static string Market(Campaign c,bool reroll=false,int axis=-1)
        {
            var pool=Candidates(c);int cost=axis>=0?300:reroll?100:0;
            var current=c.offers.Distinct().Where(id=>pool.Any(h=>h.id==id)).Take(3).ToList();
            if(pool.Length==0){c.offers.Clear();return "Все герои уже в агентстве";}
            if(pool.Length<=3){c.offers=pool.Select(h=>h.id).ToList();return null;}
            if(c.cash<cost)return "Недостаточно денег";
            if(cost==0 && current.Count>0){c.offers=current.Concat(pool.Where(h=>!current.Contains(h.id)).Take(3-current.Count).Select(h=>h.id)).ToList();return null;}
            int seed=c.marketSeed+1;
            var choices=pool.ToList();
            if(axis>=0)choices=choices.OrderByDescending(h=>h.stats.values[axis]).ThenBy(h=>h.id,StringComparer.Ordinal).ToList();
            else{var random=new KotlinRandom(seed);for(int i=choices.Count-1;i>0;i--){int j=random.Next(i+1);var temp=choices[i];choices[i]=choices[j];choices[j]=temp;}}
            var selected=choices.Take(3).Select(h=>h.id).ToList();
            bool same=selected.OrderBy(x=>x).SequenceEqual(current.OrderBy(x=>x));
            if(axis>=0 && same){c.offers=selected;return null;}
            if(reroll && axis<0 && same){var outsider=pool.First(h=>!current.Contains(h.id));selected=new[]{outsider.id}.Concat(selected.Take(2)).ToList();}
            c.cash-=cost;c.marketSeed=seed;c.offers=selected;return null;
        }
        public static string Elite(Campaign c)
        {
            if(c.cash<500)return "Для элитного поиска нужно $500";
            var legends=GameData.All.heroes.Where(h=>(h.rarity=="LEGENDARY" || h.rarity=="MYTHIC") && c.roster.All(r=>r.id!=h.id)).ToArray();
            if(legends.Length==0)return "Все легенды уже в агентстве";
            if(!c.eliteMarketUnlocked){c.cash-=500;c.eliteMarketUnlocked=true;c.marketSeed++;}
            c.offers=legends.Select(h=>h.id).ToList();return null;
        }
        public static string Hire(Campaign c,string id)
        {
            if(!c.offers.Contains(id))return "Кандидата нет в предложении";
            var template=Candidates(c).FirstOrDefault(h=>h.id==id);if(template==null)return "Кандидат недоступен";
            if(c.roster.Count>=c.capacity)return "Штаб заполнен";if(c.cash<template.hire)return "Недостаточно денег";
            c.cash-=template.hire;var hero=GameData.Copy(template);hero.deployment="BENCHED";c.roster.Add(hero);
            if(c.active.Count<(c.isDemo?4:5))c.active.Add(id);c.offers.Remove(id);
            var pool=Candidates(c);if(pool.Length<=3)c.offers=pool.Select(h=>h.id).ToList();return null;
        }
        public static string RecoveryDay(Campaign c)
        {
            if(!c.roster.Any(h=>h.Injured) || c.roster.Any(h=>!h.Injured) && !Rules.Enraged(c))return "День восстановления сейчас недоступен";
            c.day++;foreach(var h in c.roster){h.statuses.Clear();h.fatigue=0;h.stress=0;h.timer=0;h.deployment="READY";}
            if(c.active.Count==0)c.active=c.roster.Take(c.isDemo?4:5).Select(h=>h.id).ToList();return null;
        }
    }
    // Seed-compatible Kotlin Random(Int), independently expressed as five-word XorWow state.
    public sealed class KotlinRandom
    {
        readonly uint[] words=new uint[5];uint add;
        public KotlinRandom(int seed){words[0]=(uint)seed;words[1]=(uint)(seed>>31);words[4]=~(uint)seed;add=((uint)seed<<10)^(words[1]>>4);for(int i=0;i<64;i++)NextWord();}
        uint NextWord(){unchecked{uint mixed=words[0]^(words[0]>>2),last=words[4];for(int i=0;i<4;i++)words[i]=words[i+1];words[4]=mixed^(mixed<<1)^last^(last<<4);add+=362437;return words[4]+add;}}
        public double Double()=>(((ulong)(NextWord()>>6)<<27)+(NextWord()>>5))/9007199254740992.0;
        public int Next(int bound)
        {
            if(bound<=0)throw new ArgumentOutOfRangeException(nameof(bound));
            if((bound & -bound)==bound){int bits=0;for(int v=bound;v>1;v>>=1)bits++;var word=NextWord();return bits==0?0:(int)(word>>(32-bits));}
            int value,bits31;do{bits31=(int)(NextWord()>>1);value=bits31%bound;}while(unchecked(bits31-value+bound-1)<0);return value;
        }
    }
}
