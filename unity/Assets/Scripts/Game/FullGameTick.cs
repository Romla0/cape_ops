using System;
using System.Collections.Generic;
using System.Linq;

namespace CapeOps.Game
{
    public static partial class GameEngine
    {
        public static void Tick(Shift s,double dt)
        {
            if(dt<=0 || dt>1 || double.IsNaN(dt))throw new ArgumentOutOfRangeException(nameof(dt));
            if(s.finished || s.hasDice || !string.IsNullOrEmpty(s.pendingDilemma) || !string.IsNullOrEmpty(s.assistantNotice))return;
            double previous=s.elapsed,freeze=s.waitFreezeRemaining;
            var frozen=s.frozenMissionIds.ToArray();s.waitFreezeRemaining=Math.Max(0,freeze-dt);if(freeze<=dt)s.frozenMissionIds.Clear();s.elapsed+=dt;
            if(Math.Abs(s.elapsed-s.duration)<1e-9)s.elapsed=s.duration;if(Math.Abs(s.elapsed-s.intakeEndsAt)<1e-9)s.elapsed=s.intakeEndsAt;
            foreach(var h in s.heroes.Where(x=>x.deployment=="RESTING"))
            {
                h.timer=Math.Max(0,h.timer-dt);if(h.timer<1e-9)
                {
                    h.timer=0;h.deployment="READY";h.statuses.Remove("FATIGUED");h.fatigue=Math.Max(0,h.fatigue-60);h.consecutive=0;Event(s,"REST_COMPLETED",null,h.name,new List<string>{h.id});
                }
            }
            var waiting=s.missions.Where(m=>m.spawnAt<=s.elapsed && m.state=="WAITING").OrderBy(m=>m.spawnAt).ToList();
            while(waiting.Count>2){Finish(s,waiting[0],false,true,"QUEUE_OVERFLOW");waiting.RemoveAt(0);}
            foreach(var m in s.missions.ToArray())
            {
                if(m.spawnAt>s.elapsed)continue;
                if(m.interception)
                {
                    m.remaining=Math.Max(0,m.remaining-dt);bool ended=m.remaining<1e-8;m.state=ended?"SUCCESS":"EXECUTING";
                    foreach(var h in Rules.Squad(s,m)){h.intercepted=!ended;h.deployment=ended?"READY":"EXECUTING";h.timer=ended?0:m.remaining;}
                    if(ended)Event(s,"RETURNED",m,"Отряд вырвался из схватки");continue;
                }
                if(m.state=="SUCCESS" || m.state=="FAILED" || m.state=="IGNORED")continue;
                if(m.state=="WAITING" && s.elapsed>=s.duration){Finish(s,m,false,true,"SHIFT_ENDED");continue;}
                double step=m.spawnAt>previous?Math.Min(dt,Math.Max(0,s.elapsed-m.spawnAt)):dt;
                double waitStep=(m.state=="WAITING" || m.state=="STAGE2_WAIT") && frozen.Contains(m.config.id)?Math.Max(0,step-Math.Min(step,freeze)):step;
                if(!s.isBossEncounter && !s.interceptionUsed && s.day>=3 && s.day-s.lastInterceptionDay>=3 && !m.interceptionChecked && m.state=="EN_ROUTE" && m.stage==1 && m.remaining<=m.flightDuration*.55 && m.squad.Count>0)
                {
                    int face=1+(int)(Random(s)*20);m.interceptionChecked=true;
                    if(face<=2)
                    {
                        var roll=Random(s);int region=GameData.Zone(m.config.cityZone);if(region<0)region=Rules.Current(s);var villain=GameData.Copy(GameData.All.bosses[region].villain);
                        if(roll>=.35 || s.defeated[region]){villain.id="local_bandits";villain.name="Бандиты района";}
                        var crew=m.squad.ToList();var names=string.Join(", ",Rules.Squad(s,m).Select(h=>h.name));
                        double response=Math.Max(15,m.config.wait-(s.elapsed-m.spawnAt));m.spawnAt=s.elapsed;m.state="WAITING";m.squad.Clear();m.incomingSquad.Clear();m.remaining=response;m.flightDuration=0;m.interceptionChecked=false;
                        var config=GameData.Copy(m.config);config.id="intercept_"+m.config.id+"_"+s.events.Count;config.title="Схватка: "+villain.name;config.type="BOSS_VILLAIN";config.hasBoss=true;config.boss=villain;config.hasChain=false;config.execution=45;config.wait=45;config.cash=0;config.reputation=0;config.safetyFail=0;config.safetyIgnore=0;
                        var fight=new Mission{config=config,spawnAt=s.elapsed,state="EXECUTING",remaining=45,squad=crew,interception=true,interceptionTarget=m.config.id,dilemmaChecked=true,rageChecked=true,interceptionChecked=true};s.missions.Add(fight);
                        foreach(var h in s.heroes.Where(h=>crew.Contains(h.id))){h.deployment="EXECUTING";h.timer=45;h.intercepted=true;h.fatigue=Math.Min(100,h.fatigue+10);}
                        s.interceptionUsed=true;s.assistantArt="system_villain_interception";s.assistantNotice=villain.name+": перехвачен весь отряд — "+names+". Участники заняты на 45 секунд. Исходный вызов ждёт замену.";Event(s,"HERO_INTERCEPTED",fight,villain.name);return;
                    }
                }
                double old=m.remaining;m.remaining=Math.Max(0,m.remaining-waitStep);if(m.remaining<1e-9)m.remaining=0;
                if(m.state=="WAITING" && m.remaining==0){Finish(s,m,false,true,"WAIT_TIMEOUT");continue;}
                if(m.state=="STAGE2_WAIT" && m.remaining==0){Finish(s,m,false,reason:"STAGE2_TIMEOUT");continue;}
                if(m.state=="EN_ROUTE" && m.remaining==0)
                {
                    Event(s,"ARRIVED",m,Rules.Stage(m).title,m.incomingSquad.Count>0?m.incomingSquad.ToList():m.squad.ToList());m.state="EXECUTING";m.remaining=Rules.Stage(m).execution;m.incomingSquad.Clear();
                }
                if(m.state=="EXECUTING" && !m.dilemmaChecked && old>Rules.Stage(m).execution*.5 && m.remaining<=Rules.Stage(m).execution*.5)
                {
                    var roll=Random(s);m.dilemmaChecked=true;
                    if(s.isDemo || roll<.4)
                    {
                        m.dilemma=Dilemma(s,m);m.hasDilemma=true;if(string.IsNullOrEmpty(s.pendingDilemma))s.pendingDilemma=m.config.id;else s.dilemmaQueue.Add(m.config.id);
                    }
                }
                if(m.state=="EXECUTING" && m.remaining==0)
                {
                    if(!s.hasDice)PrepareDice(s,m);foreach(var h in Rules.Squad(s,m))h.timer=0;continue;
                }
                if(m.state=="RETURNING" && m.remaining==0)
                {
                    Event(s,"RETURNED",m,Rules.Stage(m).title);
                    foreach(var h in Rules.Squad(s,m)){h.deployment=h.Injured?"BENCHED":"READY";h.timer=0;h.consecutive++;if(h.fatigue>=40 || h.consecutive>=(h.id=="hero_chronos_rex"?4:2))h.Status("FATIGUED");}
                    m.state=m.successful?"SUCCESS":"FAILED";
                }
                else if(m.squad.Count>0)
                {
                    string deployment=m.state=="EN_ROUTE"?"EN_ROUTE":m.state=="RETURNING"?"RETURNING":"EXECUTING";
                    foreach(var h in Rules.Squad(s,m)){h.deployment=deployment=="EN_ROUTE" && m.incomingSquad.Count>0 && !m.incomingSquad.Contains(h.id)?"EXECUTING":deployment;h.timer=m.remaining;}
                }
            }
            s.finished=!s.awaitingBoss && (s.elapsed>=s.duration || s.elapsed>=s.intakeEndsAt) && !s.missions.Any(m=>Running(m.state) || m.state=="WAITING");
        }
        public static bool Visible(Mission m,Shift s)=>m.spawnAt<=s.elapsed && m.state!="SUCCESS" && m.state!="FAILED" && m.state!="IGNORED" && !((m.state=="WAITING" || m.state=="STAGE2_WAIT") && m.remaining<=0);
        public static string BossGate(Campaign c,int region)
        {
            if(c.isDemo)return DemoRules.Gate(c,region);
            if(c.defeated[region])return "Босс уже побеждён";
            if(c.bossCooldowns[region]>0)return "Пройдите одну полную штрафную смену";
            if(region>0 && !c.defeated[region-1])return "Сначала освободите предыдущий район";
            if(c.reputation<Rules.Required(c,region))return "Нужно "+Rules.Required(c,region)+" REP. Сейчас "+c.reputation+" REP";
            if(c.outcome!="PLAYING")return "Текущий контракт завершён";
            if(c.active.Count!=5 || c.active.Distinct().Count()!=5 || c.roster.Count(h=>c.active.Contains(h.id))!=5)return "Выберите пятерых героев в команде";
            if(c.roster.Any(h=>c.active.Contains(h.id) && h.Injured))return "Вылечите травмированных героев";
            var mission=GameData.All.bosses[region].mission;
            if(c.roster.Any(h=>c.active.Contains(h.id) && Rules.Blocked(h,mission)!=null))return "Слабость выбранного героя несовместима с условиями босса";
            return null;
        }
        public static Shift StartBoss(Campaign c,int region,bool practice=false)
        {
            if(practice)
            {
                if(!c.defeated[region])return null;
                var prepared=GameData.Copy(c);prepared.defeated[region]=false;prepared.bossCooldowns=new int[9];prepared.reputation=Math.Max(prepared.reputation,Rules.Required(prepared,region));
                var battle=StartBoss(prepared,region);if(battle!=null){battle.practice=true;battle.missions[0].config.id="practice_"+battle.missions[0].config.id;}
                return battle;
            }
            if(BossGate(c,region)!=null)return null;
            var config=GameData.Copy(GameData.All.bosses[region].mission);config.id=(practice?"practice_":"district_")+GameData.All.bosses[region].zone.ToLowerInvariant()+"_d"+c.day;config.cash=practice?0:200+region*50;config.reputation=practice?0:config.reputation;
            if(c.isDemo)config=DemoRules.Boss();
            var s=new Shift{isDemo=c.isDemo,isBossEncounter=true,practice=practice,day=c.day,mode=c.mode,duration=90,intakeEndsAt=0,cash=c.cash,reputation=c.reputation,safety=c.safety,random=c.day*1999L+region*101L,interceptionUsed=true,inspiration=3+c.inspirationBonus,
                defeated=(bool[])c.defeated.Clone(),bossIntel=(int[])c.bossIntel.Clone(),bossRepTargets=(int[])c.bossRepTargets.Clone(),pairs=GameData.Copy(c.pairs),agency=GameData.Copy(c.agency),opening=new Opening{cash=c.cash,reputation=c.reputation,safety=c.safety},encounterId="raid_"+c.day+"_"+region+"_"+(c.bossHistory.Count+1)};
            foreach(string id in c.active)
            {
                var h=GameData.Copy(c.roster.First(x=>x.id==id));h.deployment="EXECUTING";h.timer=config.execution;h.fatigue=0;h.statuses.Remove("FATIGUED");h.signatureUsed=false;h.signatureUses=0;h.consecutive=0;h.deploymentsToday=1;s.heroes.Add(h);
            }
            s.missions.Add(new Mission{config=config,state="EXECUTING",remaining=config.execution,squad=c.active.ToList(),dilemmaChecked=!c.isDemo,hasDilemma=c.isDemo,dilemma=c.isDemo?DemoRules.StatDilemma():null});return s;
        }
        public static bool Won(Shift s)=>s.isBossEncounter && s.finished && s.successes==1 && s.partials==0;
        public static void Retreat(Shift s)
        {
            if(!s.isBossEncounter || s.finished)return;
            var m=s.missions[0];bool safe=m.stage==1 && m.remaining>=Rules.Stage(m).execution*.5;
            EndEarly(s);s.retreated=safe;
        }
        public static void SettleBoss(Campaign c,Shift s)
        {
            if(!s.finished || !s.isBossEncounter)throw new InvalidOperationException("Бой ещё идёт");
            if(c.bossHistory.Any(x=>x.encounterId==s.encounterId))return;
            int region=GameData.Zone(s.missions[0].config.unlocksZone);if(region<0)return;
            if(!s.retreated && !s.practice)
            {
                bool won=Won(s);int cityPeak=Math.Max(c.cityReputation,c.reputation);c.reputation+=won?s.reputation-s.opening.reputation:-15;if(won)c.cash+=s.cash-s.opening.cash;c.cityReputation=Math.Max(cityPeak,c.reputation);
                if(won){c.defeated[region]=true;c.bossCooldowns[region]=0;if(region<8)c.bossRepTargets[region+1]=Math.Max((region+2)*100,c.reputation+100);}else if(!c.isDemo)c.bossCooldowns[region]=1;
                if(c.isDemo && won)c.demoCompleted=true;
                c.pairs=GameData.Copy(s.pairs);
            }
            c.roster=c.roster.Select(h=>{if(s.practice){h.deployment="READY";h.timer=0;return h;}var live=s.heroes.FirstOrDefault(x=>x.id==h.id);if(live==null)return h;var next=GameData.Copy(live);next.deployment=next.Injured?"BENCHED":"READY";next.timer=0;return next;}).ToList();
            c.bossHistory.Add(GameData.Copy(s));if(c.bossHistory.Count>20)c.bossHistory.RemoveAt(0);Rules.Discover(c);
        }
    }
}
