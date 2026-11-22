using System;
using System.Collections.Generic;
using System.Linq;
using CapeOps.Core;

namespace CapeOps.Game
{
    public static partial class GameEngine
    {
        static double Random(Shift s){s.random=(s.random*1664525L+1013904223L)&0xffffffffL;return s.random/4294967296.0;}
        public static int Hash(string value){unchecked{int hash=0;foreach(char c in value)hash=31*hash+c;return hash;}}
        static bool Running(string state)=>state=="EN_ROUTE" || state=="EXECUTING" || state=="STAGE2_WAIT" || state=="RETURNING";
        static bool Conflict(Hero[] squad)=>!squad.Any(h=>h.id=="hero_paladin_lux") && squad.Any(h=>h.temperament=="SKEPTIC") && squad.Any(h=>h.temperament=="BERSERKER");
        static void Event(Shift s,string type,Mission m=null,string title=null,List<string> ids=null)
        {
            s.events.Add(new GameEvent{at=s.elapsed,type=type,missionId=m?.config.id,title=title??m?.config.title??"",heroIds=ids??m?.squad.ToList()??new List<string>(),stage=m?.stage??1});
        }
        public static Shift Start(Campaign c)
        {
            DemoRules.PrepareDay(c);
            if(c.active.Count<1 || c.active.Count>(c.isDemo?4:5) || c.active.Distinct().Count()!=c.active.Count)throw new InvalidOperationException("Выберите от одного до пяти героев");
            var s=new Shift{isDemo=c.isDemo,day=c.day,cash=c.cash,reputation=c.reputation,safety=c.safety,mode=c.mode,random=c.day*917L,
                cityReputation=Math.Max(c.cityReputation,c.reputation),duration=c.day==1?90:c.day==2?105:120,intakeEndsAt=c.day==1?70:c.day==2?85:100,inspiration=3+c.inspirationBonus,
                defeated=(bool[])c.defeated.Clone(),bossIntel=(int[])c.bossIntel.Clone(),bossRepTargets=(int[])c.bossRepTargets.Clone(),agency=GameData.Copy(c.agency),pairs=GameData.Copy(c.pairs),
                lastInterceptionDay=c.lastInterceptionDay,headquartersLevel=Rules.HQ(c),awaitingBoss=Rules.Enraged(c),reputationFactor=c.mode=="ENDLESS"?Math.Pow(1.5,(c.day-1)/9):1,
                opening=new Opening{cash=c.cash,reputation=c.reputation,safety=c.safety}};
            foreach(string id in c.active)
            {
                var h=GameData.Copy(c.roster.First(x=>x.id==id));h.statuses.Remove("FATIGUED");h.deployment=h.Injured?"BENCHED":"READY";
                h.timer=0;h.fatigue=0;h.consecutive=0;h.signatureUsed=false;h.signatureUses=0;h.deploymentsToday=0;h.intercepted=false;s.heroes.Add(h);
            }
            if(c.isDemo){DemoRules.Plan(c,s);return s;}
            if(s.awaitingBoss)return s;
            int region=Rules.Current(c),unlocked=Enumerable.Range(0,9).Count(i=>(i==0 || c.defeated[i-1]) && Math.Max(c.cityReputation,c.reputation)>=i*50);
            string[] tiers=c.day==1?new[]{"D"}:unlocked<3?new[]{"D","C"}:unlocked<6?new[]{"C","B"}:new[]{"B","A"};
            var pool=GameData.All.missions.Where(m=>tiers.Contains(m.tier) && (unlocked>1 || m.type!="CHAIN") && (c.day>1 || m.type=="PATROL" || m.type=="STANDARD")).Where(m=>
            {
                for(int mask=1;mask<(1<<s.heroes.Count);mask++)
                {
                    var crew=s.heroes.Where((h,i)=>(mask&(1<<i))!=0).ToArray();
                    if(crew.Length<=m.maxSlots && crew.All(h=>!h.Injured && Rules.Blocked(h,m)==null) && DiceMath.Forecast(crew.Select(Rules.Check).ToArray(),Rules.Check(m)).Probability>=.5)return true;
                }
                return false;
            }).ToArray();
            if(pool.Length==0){var fallback=GameData.Copy(GameData.All.missions[2]);fallback.requirements.values=Enumerable.Repeat(1.0,5).ToArray();pool=new[]{fallback};}
            int count=c.day==1?4:c.day==2?5:c.day<7?6:7;
            var intel=new KotlinRandom(c.day*7919+region*101+421);bool intelUsed=false;
            for(int i=0;i<count;i++)
            {
                var original=c.day==1 && i==0?pool.FirstOrDefault(m=>m.type=="PATROL")??pool[0]:pool[(i+c.day-1)%pool.Length];
                var config=Rules.Tune(original,region);config.id="d"+c.day+"_call_"+i;
                if(!intelUsed && c.bossIntel[region]<3 && (c.day>1 || i>0) && intel.Double()<.25){config.intelTarget=GameData.All.bosses[region].zone;intelUsed=true;}
                s.missions.Add(new Mission{config=config,spawnAt=3+i*(s.intakeEndsAt-11)/(count-1),remaining=config.wait});
            }
            return s;
        }
        public static string Dispatch(Shift s,Mission m,List<string> ids)
        {
            if(s.finished || s.hasDice || !string.IsNullOrEmpty(s.pendingDilemma) || !string.IsNullOrEmpty(s.assistantNotice) || m.spawnAt>s.elapsed || m.remaining<=0 || (m.state!="WAITING" && m.state!="STAGE2_WAIT") || (s.elapsed>=s.duration && m.state=="WAITING"))return "Вызов недоступен";
            if(m.state=="STAGE2_WAIT" && ids.Any(id=>!m.squad.Contains(id)))return "Продолжает исходный отряд";
            var onSite=m.squad.Where(id=>s.heroes.Any(h=>h.id==id && !h.Injured));var merged=onSite.Concat(ids).Distinct().ToList();
            if(merged.Count==0 || merged.Count>m.config.maxSlots)return "Выберите от 1 до "+m.config.maxSlots+" героев";
            var added=merged.Except(m.squad).ToArray();
            foreach(string id in merged)
            {
                var h=s.heroes.FirstOrDefault(x=>x.id==id);if(h==null || h.Injured || (added.Contains(id) && !h.Ready))return "Герой недоступен";
                if(added.Contains(id)){var blocked=Rules.Blocked(h,m.config);if(blocked!=null)return blocked;}
            }
            foreach(string id in added)
            {
                var h=s.heroes.First(x=>x.id==id);double chance=Math.Min(.75,Math.Max(0,h.fatigue-40)/80.0);
                if(chance>0 && Random(s)<chance)
                {
                    h.deployment="RESTING";h.timer=45;s.assistantArt="system_hero_refusal";s.assistantNotice=h.name+" отказывается от выезда: усталость "+h.fatigue+"%. Герой отправлен отдыхать на 45 секунд. Остальной отряд не отправлен.";
                    Event(s,"HERO_REFUSED",m,h.name,new List<string>{id});return s.assistantNotice;
                }
            }
            var crew=s.heroes.Where(h=>merged.Contains(h.id)).ToArray();double travel=added.Length==0?0:Rules.Travel(crew.Where(h=>added.Contains(h.id)).ToArray(),m.config,s);
            bool conflict=Conflict(crew);m.squad=merged;m.incomingSquad=added.ToList();m.flightDuration=travel;m.state=travel==0?"EXECUTING":"EN_ROUTE";m.remaining=travel==0?Rules.Stage(m).execution:travel;
            foreach(var h in crew)
            {
                if(added.Contains(h.id))
                {
                    if(conflict && (h.temperament=="SKEPTIC" || h.temperament=="BERSERKER") && !h.Has("perk_stress_proof"))h.stress=Math.Min(3,Rules.Stress(h)+1);
                    h.fatigue=Math.Min(100,h.fatigue+Rules.FatigueCost(h,s.agency));h.deploymentsToday++;
                }
                if(conflict && (h.temperament=="SKEPTIC" || h.temperament=="BERSERKER") && !h.Has("perk_stress_proof"))h.Status("STRESSED");
                h.deployment=travel==0 || !added.Contains(h.id)?"EXECUTING":"EN_ROUTE";h.timer=m.remaining;
            }
            Event(s,"DISPATCHED",m);s.events.Last().duration=travel;return null;
        }
        public static string Rest(Shift s,string id)
        {
            var h=s.heroes.FirstOrDefault(x=>x.id==id);if(h==null || !h.Ready || s.finished || (h.fatigue==0 && !h.statuses.Contains("FATIGUED")))return "Отдых недоступен";
            h.deployment="RESTING";h.timer=(h.Has("perk_quick_recovery")?22.5:45)*(1-.1*Rules.Level(s.agency,"recovery"));Event(s,"REST_STARTED",null,h.name,new List<string>{h.id});s.events.Last().duration=h.timer;return null;
        }
        public static Dilemma Dilemma(Shift s,Mission m)
        {
            if(m.hasDilemma)return m.dilemma;
            var list=GameData.All.dilemmas.Where(d=>d.missionTypes.Contains(m.config.type)).ToArray();
            return GameData.Copy(list[(Hash(m.config.id)&int.MaxValue)%list.Length]);
        }
        public static void PrepareDice(Shift s,Mission m,int choice=-1)
        {
            if(s.hasDice)return;
            if(choice<0 && !m.rageChecked)
            {
                m.rageChecked=true;
                var titan=s.heroes.FirstOrDefault(h=>h.id=="hero_titan_rex" && m.squad.Contains(h.id));
                var partners=Rules.Squad(s,m).Where(h=>h.id!=titan?.id && !h.Has("perk_invulnerable")).ToArray();
                if(titan!=null && partners.Length>0 && !(GameData.Zone(m.config.cityZone)==0 && !m.config.hasBoss))
                {
                    var roll=Random(s);if(roll<.2)
                    {
                        var victim=partners[Math.Min(partners.Length-1,(int)(roll/.2*partners.Length))];victim.Status("INJURED");victim.deployment="BENCHED";victim.timer=0;m.squad.Remove(victim.id);m.incomingSquad.Remove(victim.id);
                        s.assistantArt="system_titan_loss_of_control";s.assistantNotice="Титан Рекс потерял контроль и травмировал "+victim.name+". Герой эвакуирован; остальные продолжают операцию.";
                    }
                }
            }
            if(m.squad.Count==0){Finish(s,m,false,injuryAllowed:false);return;}
            var forecast=choice<0?Rules.Forecast(s,m):Rules.ChoiceForecast(s,m,Dilemma(s,m).choices[choice]);
            var check=new DiceCheck{missionId=m.config.id,modifier=forecast.modifier,dc=forecast.dc,advantage=forecast.advantage,choiceIndex=choice,automatic=forecast.guaranteed};
            if(!check.automatic)for(int i=0;i<(check.advantage==0?1:2);i++)check.faces.Add(1+(int)(Random(s)*20));
            if(m.config.id=="tutorial_02" && choice<0){check.faces.Clear();check.faces.Add(12);}
            check.face=check.automatic?20:check.advantage<0?check.faces.Min():check.faces.Max();s.pendingDice=check;s.hasDice=true;
        }
        public static bool Reroll(Shift s)
        {
            if(!s.hasDice || s.inspiration<=0)return false;var old=s.pendingDice;
            if(old.automatic || old.rerolled || old.presentationRemaining>1.5 || old.presentationRemaining<=0)return false;
            var m=s.missions.First(x=>x.config.id==old.missionId);s.hasDice=false;PrepareDice(s,m,old.choiceIndex);s.pendingDice.rerolled=true;s.inspiration--;return true;
        }
        static void AdvanceDilemma(Shift s){s.pendingDilemma=s.dilemmaQueue.FirstOrDefault();if(s.dilemmaQueue.Count>0)s.dilemmaQueue.RemoveAt(0);}
        public static bool Choose(Shift s,int index,bool force=false)
        {
            var m=s.missions.FirstOrDefault(x=>x.config.id==s.pendingDilemma);if(m==null)return false;var dilemma=Dilemma(s,m);
            if(index<0 || index>=dilemma.choices.Length || (!force && Rules.Locked(Rules.Squad(s,m),dilemma.choices[index])))return false;
            PrepareDice(s,m,index);if(force){s.pendingDice.automatic=true;s.pendingDice.face=20;ResolveDice(s);}return true;
        }
        public static void ResolveDice(Shift s)
        {
            if(!s.hasDice)return;var check=s.pendingDice;var m=s.missions.FirstOrDefault(x=>x.config.id==check.missionId);s.hasDice=false;s.pendingDice=null;if(m==null)return;
            var outcome=check.automatic?DiceOutcome.SUCCESS:DiceMath.Outcome(check.face,check.modifier,check.dc);bool success=DiceMath.Win(outcome),partial=outcome==DiceOutcome.PARTIAL_SUCCESS;
            if(check.choiceIndex>=0)
            {
                var choice=Dilemma(s,m).choices[check.choiceIndex];string injured=null;
                var vulnerable=Rules.Squad(s,m).Where(h=>!h.Has("perk_invulnerable")).ToArray();
                if(!success && !partial && !m.config.powers.bastion && vulnerable.Length>0)
                {
                    double roll=Random(s);var victim=vulnerable[(int)(roll*vulnerable.Length)];if(roll<Rules.Injury(Rules.Stage(m),victim,outcome==DiceOutcome.CRITICAL_FAILURE)){injured=victim.id;victim.Status("INJURED");victim.deployment="BENCHED";victim.timer=0;m.squad.Remove(injured);m.incomingSquad.Remove(injured);}
                }
                m.dilemmaMod=success?0:-1;AdvanceDilemma(s);Event(s,"DILEMMA_RESOLVED",m);var e=s.events.Last();e.choiceTitle=choice.title;e.checkPassed=success;e.injuredHeroId=injured;e.hasDice=true;e.dice=check;e.diceOutcome=outcome.ToString();
                if(m.squad.Count==0)Finish(s,m,false,injuryAllowed:false);return;
            }
            if((success || partial) && m.stage==1 && m.config.hasChain)
            {
                Event(s,"STAGE_COMPLETED",m,Rules.Stage(m).title);var e=s.events.Last();e.hasDice=true;e.dice=check;e.diceOutcome=outcome.ToString();
                m.stage=2;m.state="STAGE2_WAIT";m.remaining=m.config.chain.wait;m.dilemmaChecked=m.config.hasBoss;m.dilemmaMod=partial?-1:0;
                if(partial)foreach(var h in Rules.Squad(s,m))if(!h.Has("perk_stress_proof")){h.stress=Math.Min(3,Rules.Stress(h)+1);h.Status("STRESSED");}
                if(m.config.hasBoss)
                {
                    m.hasDilemma=true;m.dilemma=BossDilemma(m.config.boss);
                    if(string.IsNullOrEmpty(s.pendingDilemma))s.pendingDilemma=m.config.id;else s.dilemmaQueue.Add(m.config.id);
                }
                return;
            }
            Finish(s,m,success,dice:check);
        }
        public static void Finish(Shift s,Mission m,bool success,bool ignored=false,string reason=null,bool injuryAllowed=true,DiceCheck dice=null)
        {
            if(m.config.id=="tutorial_01")foreach(var next in s.missions.Where(x=>x.config.id=="tutorial_02"))next.spawnAt=Math.Min(next.spawnAt,s.elapsed+2);
            var degree=dice==null?DiceOutcome.FAILURE:dice.automatic?DiceOutcome.SUCCESS:DiceMath.Outcome(dice.face,dice.modifier,dice.dc);
            bool partial=dice!=null && degree==DiceOutcome.PARTIAL_SUCCESS,critical=dice!=null && degree==DiceOutcome.CRITICAL_SUCCESS,fumble=dice!=null && degree==DiceOutcome.CRITICAL_FAILURE;
            var squad=Rules.Squad(s,m);var config=Rules.Stage(m);
            if(success)for(int i=0;i<squad.Length;i++)for(int j=i+1;j<squad.Length;j++)
            {
                var key=string.CompareOrdinal(squad[i].id,squad[j].id)<0?squad[i].id+"|"+squad[j].id:squad[j].id+"|"+squad[i].id;
                var pair=s.pairs.FirstOrDefault(p=>p.key==key);if(pair==null)s.pairs.Add(new Level{key=key,value=1});else pair.value++;
            }
            var roll=Random(s);var victim=squad.Where(h=>!h.Has("perk_invulnerable")).OrderBy(h=>h.stats.values[4]).FirstOrDefault();string injured=null;
            if(injuryAllowed && !s.practice && !success && !partial && !ignored && !m.config.powers.bastion && m.config.type!="PATROL" && victim!=null)
            {
                var adjusted=GameData.Copy(victim);adjusted.stats.values[4]+=.5*Rules.Level(s.agency,"training");
                if(roll<Rules.Injury(config,adjusted,fumble))injured=victim.id;
            }
            double flight=squad.Length>0?Rules.Travel(squad,m.config,s):0;
            int baseCash=Rules.Round(m.config.cash*(1+.2*Rules.Level(s.agency,"media"))*(s.hq=="media"?1.2:1)*(squad.Any(h=>h.id=="hero_siren_nova")?1.3:1));
            int baseRep=Rules.Round((m.config.reputation+(squad.Any(h=>h.id=="hero_siren_nova")?5:0))*s.reputationFactor);
            int reward=success || partial?Rules.Round(baseCash*(critical?1.5:partial?.5:1)):0;
            int rep=success || partial?Rules.Round(baseRep*(partial?.5:1))+(critical?1:0):Rules.Round(-3*s.reputationFactor);
            var safety=s.safety;
            double penaltyMultiplier=Rules.Level(s.agency,"negotiator")==0?1:1-(.15+.1*Rules.Level(s.agency,"negotiator"));
            s.safety=Math.Clamp(s.safety+(partial?1:success?(m.config.hasBoss?m.config.boss.safetyReward:dice!=null?3:2)+m.config.powers.safetyBonus+(critical?1:0):m.config.powers.bastion?0:-(ignored?m.config.safetyIgnore:m.config.safetyFail)*penaltyMultiplier*(s.dispatcher.Contains("negotiator")?.75:1)*(fumble?2:1)),0,100);
            Event(s,success || partial?"MISSION_SUCCEEDED":ignored?"MISSION_IGNORED":"MISSION_FAILED",m,config.title);var e=s.events.Last();e.cashDelta=reward;e.reputationDelta=rep;e.safetyDelta=s.safety-safety;e.reason=reason??(dice!=null && !success && !partial?"ROLL_FAILED":null);e.injuredHeroId=injured;e.hasDice=dice!=null;e.dice=dice;e.diceOutcome=dice!=null?degree.ToString():null;
            int intel=GameData.Zone(m.config.intelTarget);if(success && intel>=0)s.bossIntel[intel]=Math.Min(3,s.bossIntel[intel]+1);
            s.cash+=reward;s.reputation+=rep;s.cityReputation=Math.Max(s.cityReputation,s.reputation);if(success)s.successes++;if(partial)s.partials++;if(!success && !partial)s.failures++;
            m.successful=success || partial;m.state=squad.Length>0?"RETURNING":ignored?"IGNORED":success || partial?"SUCCESS":"FAILED";m.remaining=flight;m.flightDuration=flight;
            foreach(var h in squad)
            {
                h.fatigue=Math.Min(100,h.fatigue+Rules.FatigueCost(h,s.agency));h.deployment="RETURNING";h.timer=flight;
                if(h.id==injured)h.Status("INJURED");
                if(partial && !h.Has("perk_stress_proof")){h.stress=Math.Min(3,Rules.Stress(h)+1);h.Status("STRESSED");}
                if(success){int old=h.level;h.xp+=10;h.level=1+h.xp/30;h.statPoints+=h.level-old;for(int lv=old+1;lv<=h.level;lv++)if(lv==3 || lv==6 || lv==9)h.perkPoints++;}
            }
        }
        public static void AutoContinue(Shift s)
        {
            if(s.hasDice)
            {
                var m=s.missions.FirstOrDefault(x=>x.config.id==s.pendingDice.missionId);var outcome=s.pendingDice.automatic?DiceOutcome.SUCCESS:DiceMath.Outcome(s.pendingDice.face,s.pendingDice.modifier,s.pendingDice.dc);
                if(s.pendingDice.choiceIndex<0 && m!=null && m.stage==1 && m.config.hasChain && (DiceMath.Win(outcome) || outcome==DiceOutcome.PARTIAL_SUCCESS))ResolveDice(s);
            }
            if(s.finished || s.hasDice || !string.IsNullOrEmpty(s.pendingDilemma) || !string.IsNullOrEmpty(s.assistantNotice))return;
            foreach(var m in s.missions.Where(x=>x.state=="STAGE2_WAIT").ToArray())Dispatch(s,m,new List<string>());
        }
        public static Dilemma BossDilemma(Villain boss)=>new Dilemma
        {
            id="rage_"+boss.id,title="Ярость: "+boss.name,description="Первая защита разрушена. Злодей меняет тактику: решение определит шансы второй фазы.",missionTypes=new[]{"BOSS_VILLAIN"},
            choices=new[]{new Choice{title="Сбить концентрацию злодея",axis="CHARISMA",threshold=7,perk="perk_telepathy",isPeacefulOrTactical=true,successMod=.2},new Choice{title="Принять удар и открыть брешь",axis="MIGHT",threshold=6.5,perk="perk_invulnerable",successMod=.2,failureMod=-.2,force=true},new Choice{title="Разобрать схему защиты",axis="INTELLECT",threshold=6.5,perk="perk_tactical_genius",isPeacefulOrTactical=true,failureMod=-.1}}
        };
        public static void EndEarly(Shift s)
        {
            if(s.finished)return;s.hasDice=false;s.pendingDice=null;s.pendingDilemma=null;s.dilemmaQueue.Clear();s.assistantNotice=null;s.waitFreezeRemaining=0;s.frozenMissionIds.Clear();
            foreach(var m in s.missions.ToArray())
            {
                if(m.interception){m.state="SUCCESS";m.remaining=0;continue;}
                if(m.spawnAt>s.elapsed){m.state="IGNORED";m.remaining=0;m.cancelled=true;continue;}
                if(m.state=="WAITING" || m.state=="EN_ROUTE" || m.state=="EXECUTING" || m.state=="STAGE2_WAIT")Finish(s,m,false,m.state=="WAITING","DAY_ENDED_EARLY",false);
                if(m.state=="RETURNING"){m.state=m.successful?"SUCCESS":"FAILED";m.remaining=0;}
            }
            foreach(var h in s.heroes){h.timer=0;h.intercepted=false;h.deployment=h.Injured?"BENCHED":"READY";}
            s.finished=true;s.endedEarly=true;
        }
        public static void Settle(Campaign c,Shift s)
        {
            if(!s.finished)throw new InvalidOperationException("Смена ещё идёт");if(s.isBossEncounter){SettleBoss(c,s);return;}
            if(s.isDemo && s.day==0){DemoRules.SettleTutorial(c,s);return;}
            if(c.reports.Any(r=>r.day==s.day && r.shift?.mode==s.mode))return;
            bool perfect=s.failures==0 && s.partials==0 && s.successes>0;int payroll=s.heroes.Sum(h=>h.salary),bonus=perfect?75:0,repBonus=perfect?5:0;
            c.cash=s.cash-payroll+bonus;c.reputation=s.reputation+repBonus;c.safety=s.safety;c.cityReputation=Math.Max(c.cityReputation,Math.Max(c.reputation,s.cityReputation));
            if(s.endedEarly)c.manualClosures++;if(c.manualClosures>=3)c.outcome="DEFEAT";
            c.inspirationBonus=perfect?1:0;c.pairs=GameData.Copy(s.pairs);if(s.interceptionUsed)c.lastInterceptionDay=Math.Max(c.lastInterceptionDay,s.day);
            for(int i=0;i<9;i++){c.bossIntel[i]=Math.Max(c.bossIntel[i],s.bossIntel[i]);c.defeated[i]|=s.defeated[i];if(!s.endedEarly)c.bossCooldowns[i]=Math.Max(0,c.bossCooldowns[i]-1);}
            c.roster=c.roster.Select(h=>
            {
                var active=s.heroes.FirstOrDefault(x=>x.id==h.id);
                if(active!=null){var next=GameData.Copy(active);next.deployment="READY";next.timer=0;if(perfect)next.statuses.Remove("FATIGUED");return next;}
                if(s.endedEarly){h.deployment="BENCHED";h.timer=0;}else{h.statuses.Clear();h.stress=0;h.fatigue=0;h.deployment="BENCHED";}
                return h;
            }).ToList();
            if(c.reputation>=250 && !c.unlocks.Contains("endless"))c.unlocks.Add("endless");
            c.reports.Add(new Report{day=s.day,hasSnapshot=true,closingSafety=c.safety,capacity=c.capacity,mode=c.mode,outcome=c.outcome,roster=GameData.Copy(c.roster),openingCash=s.opening.cash,income=s.cash-s.opening.cash,payroll=payroll,bonusCash=bonus,bonusReputation=repBonus,closingCash=c.cash,closingReputation=c.reputation,perfect=perfect,shift=GameData.Copy(s)});
            if(c.reports.Count>30)c.reports.RemoveAt(0);Rules.Discover(c);
        }
    }
}
