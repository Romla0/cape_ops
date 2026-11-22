using System;
using System.Linq;
using UnityEngine;

namespace CapeOps.Game
{
    // Android DemoRules.kt: isolated opt-in demo campaign; ordinary saves retain full rules.
    public static class DemoRules
    {
        public static readonly string[] HeroIds={"hero_volt_runner","hero_granite","hero_whisper","hero_chronos_rex"};
        public static Campaign Initial(bool skip=false){var c=Campaign.New();c.isDemo=true;c.day=skip?1:0;c.tutorialCompleted=skip;return c;}
        public static void PrepareDay(Campaign c)
        {
            if(!c.isDemo)return;
            foreach(var id in HeroIds.Where(id=>(id=="hero_chronos_rex" && c.day>=2) || (id=="hero_volt_runner" && c.day>=3)))
            {
                if(c.roster.Any(h=>h.id==id))continue;
                var h=GameData.Hero(id);if(id=="hero_chronos_rex")h.salary=40;c.roster.Add(h);
                if(c.active.Count<4)c.active.Add(id);
            }
            if(c.day>=3)c.revealed[0]=true;
        }
        public static void Skip(GameSave save)
        {
            if(!save.campaign.isDemo || save.campaign.day!=0)return;
            save.campaign.day=1;save.campaign.tutorialCompleted=true;save.hasShift=false;save.shift=null;save.reportPending=false;save.screen="home";
            PlayerPrefs.SetInt("tutorial_completed",1);PlayerPrefs.Save();
        }
        public static Dilemma StatDilemma()=>new Dilemma{id="demo_stat",title="Паника у выхода",description="Толпа перекрыла проход. Выберите план.",choices=new[]{new Choice{title="Успокоить людей и вывести по одному",axis="CHARISMA",threshold=2},new Choice{title="Найти безопасный обход",axis="INTELLECT",threshold=2.5}}};
        public static Dilemma PerkDilemma()=>new Dilemma{id="demo_perk",title="Падающая опора",description="Неуязвимость поможет удержать опору.",choices=new[]{new Choice{title="Удержать опору",axis="MIGHT",threshold=3,perk="perk_invulnerable"},new Choice{title="Найти слабое крепление",axis="INTELLECT",threshold=3}}};
        static MissionConfig Tutorial(bool dice)
        {
            var m=GameData.Copy(GameData.All.missions[2]);m.id=dice?"tutorial_02":"tutorial_01";m.title=dice?"Учебная проверка d20":"Учебный патруль";
            m.requirements.values=dice?new[]{4.0,1,1,1,1}:Enumerable.Repeat(1.0,5).ToArray();m.critical=dice?"MIGHT":"AGILITY";m.maxSlots=3;m.wait=300;m.execution=5;m.cash=100;m.reputation=0;m.hasChain=false;m.chain=null;m.conditions=Array.Empty<string>();m.cityZone="FINANCIAL";
            m.briefing=dice?"Нужно 7+, шанс 70%. Учебный бросок гарантированно успешен.":"Все требования закрыты: выберите любого героя для автоматического успеха.";return m;
        }
        public static void Plan(Campaign c,Shift s)
        {
            s.awaitingBoss=false;s.duration=c.day==0?150:c.day==1?100:120;s.intakeEndsAt=c.day==0?140:s.duration-20;s.missions.Clear();
            if(c.day==0){s.missions.Add(new Mission{config=Tutorial(false),remaining=300,dilemmaChecked=true});s.missions.Add(new Mission{config=Tutorial(true),spawnAt=24,remaining=300,dilemmaChecked=true});return;}
            if(c.day>=3)return;
            var indices=c.day==1?new[]{2,1,2,1}:new[]{4,0,1,2};var names=c.day==1?new[]{"patrol","circuit","patrol","circuit"}:new[]{"sand","bank","circuit","patrol"};
            for(int i=0;i<4;i++)
            {
                var m=Rules.Tune(GameData.All.missions[indices[i]],0);m.id="demo_"+names[i]+"_"+i;m.wait=40;m.maxSlots=3;
                if(c.day==2 && i==0){m.id="demo_sand_01";m.title="Песчаный завал";m.requirements.values=new[]{3.0,2,2,1,2};m.critical="MIGHT";m.conditions=new[]{"SAND"};m.hasChain=false;m.chain=null;m.wait=45;m.execution=10;m.cash=100;m.reputation=10;}
                s.missions.Add(new Mission{config=m,spawnAt=3+i*20,remaining=m.wait,dilemmaChecked=i!=0,hasDilemma=i==0,dilemma=i==0?(c.day==2?PerkDilemma():StatDilemma()):null});
            }
        }
        public static MissionConfig Boss()
        {
            var m=GameData.Copy(GameData.All.bosses[0].mission);m.id="demo_sentinel_zero";m.requirements.values=m.requirements.values.Select(v=>v*.7).ToArray();m.boss.requirements=GameData.Copy(m.requirements);
            m.boss.aura=new Aura{name="Аура: −0.5 Интеллекта; электричество подавляет её",penalties=new Stats{values=new[]{0.0,0,-.5,0,0}}};m.hasChain=false;m.chain=null;m.maxSlots=4;m.execution=18;m.cash=200;m.reputation=20;return m;
        }
        public static string Gate(Campaign c,int zone)
        {
            if(zone!=0)return "Этот район доступен в полной версии";
            if(c.demoCompleted)return "Демо завершено";
            if(c.day<3)return "Смотритель Ноль появится на третьем дне";
            if(c.active.Count<3 || c.active.Count>4 || c.active.Distinct().Count()!=c.active.Count)return "Выберите от трёх до четырёх героев";
            if(c.active.Any(id=>!c.roster.Any(h=>h.id==id && !h.Injured)))return "Вылечите героев перед боем";
            return null;
        }
        public static void SettleTutorial(Campaign c,Shift s)
        {
            if(c.tutorialCompleted)return;
            c.cash=s.cash;c.reputation=s.reputation;c.tutorialCompleted=true;
            c.roster=c.roster.Select(h=>{var next=GameData.Copy(s.heroes.FirstOrDefault(x=>x.id==h.id)??h);next.fatigue=0;next.statuses.Clear();next.deployment="READY";next.timer=0;return next;}).ToList();
            c.reports.Add(new Report{day=0,hasSnapshot=true,shift=GameData.Copy(s),roster=GameData.Copy(c.roster),closingCash=c.cash,closingReputation=c.reputation});
            PlayerPrefs.SetInt("tutorial_completed",1);PlayerPrefs.Save();
        }
    }
}
