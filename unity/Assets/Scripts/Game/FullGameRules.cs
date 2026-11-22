using System;
using System.Collections.Generic;
using System.Linq;
using CapeOps.Core;

namespace CapeOps.Game
{
    public static class Rules
    {
        public static int Round(double x)=>DiceMath.Round(x);
        public static int Level(IEnumerable<Level> levels,string key)=>Math.Clamp(levels.FirstOrDefault(x=>x.key==key)?.value??0,0,3);
        public static int Current(Campaign c)=>Array.FindIndex(c.defeated,x=>!x) is int n && n>=0?n:8;
        public static int Current(Shift s)=>Array.FindIndex(s.defeated,x=>!x) is int n && n>=0?n:8;
        public static int Required(Campaign c,int zone)=>c.bossRepTargets[zone]>0?c.bossRepTargets[zone]:(zone+1)*100;
        public static bool Challenge(Campaign c)=>!c.isDemo && !c.defeated[Current(c)] && c.reputation>=Required(c,Current(c));
        public static bool Enraged(Campaign c)=>Challenge(c) && c.bossCooldowns[Current(c)]==0 && c.challengeDays[Current(c)]>0 && c.day>c.challengeDays[Current(c)];
        public static void Discover(Campaign c)
        {
            for(int i=0;i<9;i++)if(c.defeated[i] || c.reputation>=Required(c,i))c.revealed[i]=true;
            if(Challenge(c) && c.roster.Count(h=>!h.Injured)>=5 && c.challengeDays[Current(c)]==0)c.challengeDays[Current(c)]=c.day;
        }
        public static int RequiredHQ(string key,int next)
        {
            int i=Math.Clamp(next-1,0,2);
            switch(key){case "training":case "recovery":return new[]{1,2,4}[i];case "tech":case "media":return new[]{2,3,5}[i];case "helicopters":return new[]{3,4,5}[i];default:return next==1?4:5;}
        }
        public static int HQ(Campaign c)=>Math.Max(Math.Clamp(c.headquartersLevel,1,5),Math.Max(c.capacity>=15?4:c.capacity>=12?3:c.capacity>=9?2:1,c.agency.Count==0?1:c.agency.Max(x=>RequiredHQ(x.key,x.value))));
        public static int HQPrice(Campaign c)=>HQ(c)<5?new[]{300,700,1400,2400}[HQ(c)-1]:0;
        public static int Capacity(Campaign c)=>new[]{6,9,12,15,15}[HQ(c)-1];
        public static int MedicinePrice(Campaign c)=>HQ(c)>=5?50:75;
        public static int Stress(Hero h)=>Math.Clamp(Math.Max(h.stress,h.statuses.Contains("STRESSED")?1:0),0,3);
        public static int FatigueCost(Hero h,IEnumerable<Level> agency)=>Math.Max(5,(h.id=="hero_arachnid_stealth"?25:15)-2*Level(agency,"recovery"));
        public static string Blocked(Hero h,MissionConfig m)
        {
            if(h.id=="hero_aegis_prime" && h.deploymentsToday>=3)return "Лимит Эгиды: три миссии за смену";
            if(h.id=="hero_granite" && m.conditions.Contains("WATER"))return "Гранит не выходит на задания с погружением в воду";
            if(h.id=="hero_cyber_owl" && m.conditions.Contains("BLACKOUT"))return "Без питания костюм Кибер-Совы не работает";
            if(h.id=="hero_chronos_rex" && m.conditions.Contains("SAND"))return "Песок и земля выводят Хроноса из сознания";
            if(h.id=="hero_arachnid_stealth" && m.conditions.Contains("HEAVY_LIFTING"))return "Арахниду противопоказан подъём тяжестей";
            return null;
        }
        public static CheckHero Check(Hero h)=>new CheckHero{id=h.id.Replace("hero_",""),temperament=h.temperament,rarity=h.rarity,powerTag=h.powerTag,stats=h.stats.values,perks=h.perks.ToArray(),statuses=h.statuses.ToArray(),fatigue=h.fatigue,stress=h.stress};
        public static CheckContext Context(Shift s)=>new CheckContext{hq=s.hq,day=s.day,endless=s.mode=="ENDLESS",agency=s.agency.Select(x=>new CheckLevel{key=x.key,value=x.value}).ToArray(),pairs=s.pairs.Select(x=>new CheckLevel{key=x.key.Replace("hero_",""),value=x.value}).ToArray()};
        public static CheckContext Context(Campaign c)=>new CheckContext{day=c.day,agency=c.agency.Select(x=>new CheckLevel{key=x.key,value=x.value}).ToArray(),pairs=c.pairs.Select(x=>new CheckLevel{key=x.key.Replace("hero_",""),value=x.value}).ToArray()};
        public static CheckMission Check(MissionConfig m)=>new CheckMission{id=m.id,tier=m.tier,critical=GameData.Axis(m.critical),requirements=m.requirements.values,weights=m.weights.values,conditions=m.conditions,
            powers=new CheckPower{mightBonus=m.powers.mightBonus,intellectBonus=m.powers.intellectBonus,shadowBonus=m.powers.shadowBonus,successFloor=m.powers.successFloor,substituteMightHero=m.powers.substituteMightHero?.Replace("hero_","")},
            boss=m.hasBoss?new CheckBoss{penalties=m.boss.aura.penalties.values,weaknesses=m.boss.weaknessPowerTags,immuneTags=m.boss.aura.immuneTags}:null};
        public static MissionConfig Stage(Mission m)
        {
            var result=GameData.Copy(m.config);
            if(m.stage==2 && result.hasChain)
            {
                result.requirements=GameData.Copy(result.chain.requirements);result.execution=result.chain.execution;
                if(!string.IsNullOrEmpty(result.chain.critical))result.critical=result.chain.critical;
                if(result.chain.weights!=null && result.chain.weights.values.Any(x=>x!=0))result.weights=result.chain.weights;
                if(!string.IsNullOrEmpty(result.chain.title))result.title=result.chain.title;
            }
            result.execution*=result.powers.executionMultiplier;
            if(result.powers.zeroAgility)result.requirements.values[1]=0;
            if(result.powers.zeroEndurance)result.requirements.values[4]=0;
            return result;
        }
        public static Hero[] Squad(Shift s,Mission m)=>s.heroes.Where(h=>m.squad.Contains(h.id)).ToArray();
        public static DiceForecast Forecast(Shift s,Mission m,IEnumerable<Hero> squad=null)
        {
            var context=Context(s);context.dilemmaFailed=m.dilemmaMod<0;
            return DiceMath.Forecast((squad??Squad(s,m)).Select(Check).ToArray(),Check(Stage(m)),context);
        }
        public static bool Locked(IEnumerable<Hero> squad,Choice c)=>c.isPeacefulOrTactical && squad.Any(h=>h.statuses.Contains("STRESSED") || h.temperament=="BERSERKER");
        public static DiceForecast ChoiceForecast(Shift s,Mission m,Choice choice)
        {
            var squad=Squad(s,m);var effective=DiceMath.Effective(squad.Select(Check).ToArray(),Check(Stage(m)),Context(s));
            var axis=GameData.Axis(choice.axis);var value=axis<0?5:effective.Max(v=>v[axis]);
            var automatic=(!string.IsNullOrEmpty(choice.perk) && squad.Any(h=>h.Has(choice.perk))) || (squad.All(h=>h.fatigue<60) && (axis<0 || value>=choice.threshold));
            return new DiceForecast{team=Enumerable.Repeat(value,5).ToArray(),modifier=Round(value-5)+Level(s.agency,"negotiator"),dc=choice.threshold<5?10:choice.threshold<6?13:16,advantage=0,guaranteed=automatic};
        }
        public static double Travel(Hero[] squad,MissionConfig m,Shift s)
        {
            var agility=DiceMath.Effective(squad.Select(Check).ToArray(),Check(m),Context(s),false).Average(v=>v[1]);
            var speed=squad.Any(h=>(h.Has("perk_speedster_travel") && !m.conditions.Contains("WET_SURFACE")) || (squad.Length>=2 && h.Has("perk_team_haste")))?.6:1;
            var flight=m.district=="PORT"?9:m.district=="INDUSTRIAL_ZONE"?11:m.district=="SUBURBS"?14:6;
            int level=Level(s.agency,"helicopters");
            return Math.Max(2,flight*(1-.04*agility)*speed*(s.dispatcher.Contains("helicopters")?.85:1)*(level==0?1:1-(.05+.1*level)));
        }
        public static double Injury(MissionConfig m,Hero h,bool critical)
        {
            int region=Math.Max(0,GameData.Zone(m.cityZone));
            if(m.id.StartsWith("practice_"))return 0;
            if(region==0)return m.hasBoss?.025:0;
            var baseline=m.hasBoss?.12+region*.015:.04+region*.025;
            return Math.Min(.3,Math.Max(.01,baseline-h.stats.values[4]*.007)*(critical?1.5:1));
        }
        public static MissionConfig Tune(MissionConfig original,int region)
        {
            var m=GameData.Copy(original);var zone=GameData.All.bosses[region];m.cityZone=zone.zone;
            m.sourceDistrict=m.district;m.district=zone.villain.district;
            if(m.hasBoss)return m;
            int critical=GameData.Axis(m.critical);
            m.requirements.values=Enumerable.Range(0,5).Select(a=>a==critical?(a==3?2:3)+region*.75:2+region*.5).ToArray();
            m.tier=region==0?"D":region<=2?"C":region<=4?"B":region<=6?"A":"S";
            m.cash=80+region*25;m.reputation=6+region*2;m.wait=region==0?32:30-region;m.execution=8+region;
            m.maxSlots=region==0?Math.Max(2,m.maxSlots):m.maxSlots;m.safetyFail=2+region*.6;m.safetyIgnore=1+region*.4;
            if(m.hasChain)m.chain.requirements.values=Enumerable.Range(0,5).Select(a=>a==GameData.Axis(m.chain.critical)?3+region*.75:2+region*.5).ToArray();
            return m;
        }
    }
}
