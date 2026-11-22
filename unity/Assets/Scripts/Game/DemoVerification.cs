#if UNITY_EDITOR
using System;
using System.Linq;
using UnityEngine;

namespace CapeOps.Game
{
    public static class DemoVerification
    {
        static void Require(bool value,string message){if(!value)throw new InvalidOperationException("Stage 5.g FAIL: "+message);}
        public static void Run()
        {
            try
            {
                var c=DemoRules.Initial();
                Require(c.isDemo && c.day==0 && !c.tutorialCompleted,"tutorial initial state");
                Require(c.roster.All(h=>DemoRules.HeroIds.Contains(h.id)),"initial demo roster");
                var s=GameEngine.Start(c);
                Require(s.isDemo && s.duration==150 && s.intakeEndsAt==140 && s.missions.Count==2,"tutorial schedule");
                var one=s.missions[0];var two=s.missions[1];
                Require(one.config.id=="tutorial_01" && two.spawnAt==24 && one.config.execution==5 && one.config.wait==300,"tutorial calls");
                foreach(var m in s.missions)
                {
                    m.squad.Add(s.heroes[0].id);
                    Require(Rules.Forecast(s,m).guaranteed==(m==one),"automatic versus d20 lesson");
                }
                GameEngine.PrepareDice(s,two);
                Require(s.pendingDice.face==12 && s.pendingDice.modifier==0 && s.pendingDice.dc==7 && !s.pendingDice.automatic,"fixed tutorial roll and forecast");
                s.hasDice=false;s.pendingDice=null;
                GameEngine.Finish(s,one,true,injuryAllowed:false);
                Require(two.spawnAt==2,"tutorial second call accelerated");
                c.day=1;s=GameEngine.Start(c);
                Require(s.duration==100 && s.intakeEndsAt==80 && s.missions.Select(m=>m.spawnAt).SequenceEqual(new[]{3.0,23,43,63}),"day one schedule");
                Require(s.missions[0].hasDilemma && !s.missions[0].dilemmaChecked && s.missions.Skip(1).All(m=>m.dilemmaChecked),"first call dilemma only");
                c.day=2;DemoRules.PrepareDay(c);DemoRules.PrepareDay(c);
                Require(c.roster.Count(h=>h.id=="hero_chronos_rex")==1 && c.roster.Single(h=>h.id=="hero_chronos_rex").salary==40 && c.active.Count==4,"idempotent free day two gift");
                s=GameEngine.Start(c);var sand=s.missions[0];
                Require(s.duration==120 && sand.config.id=="demo_sand_01" && sand.dilemma.id=="demo_perk" && Rules.Blocked(c.roster.Single(h=>h.id=="hero_chronos_rex"),sand.config)!=null,"sand and perk lesson");
                Require(GameEngine.BossGate(c,0)!=null,"boss locked before day three");
                c.day=3;Require(GameEngine.Start(c).missions.Count==0,"day three contains no ordinary calls");
                Require(GameEngine.BossGate(c,0)==null && GameEngine.BossGate(c,1)!=null,"demo district gate ignores reputation");
                var battle=GameEngine.StartBoss(c,0);var boss=battle.missions.Single();
                Require(battle.isDemo && !boss.config.hasChain && boss.config.maxSlots==4 && boss.config.execution==18 && boss.config.cash==200 && boss.config.reputation==20,"single phase demo boss");
                Require(boss.hasDilemma && !boss.dilemmaChecked && boss.config.boss.aura.penalties.values[2]==-.5,"boss lesson and aura");
                var chronos=battle.heroes.Single(h=>h.id=="hero_chronos_rex");
                Require(!GameEngine.CanUse(battle,boss,chronos),"rewind waits for teaching dilemma");
                boss.dilemmaChecked=true;Require(GameEngine.CanUse(battle,boss,chronos),"rewind available after teaching dilemma");
                battle.finished=true;battle.successes=1;GameEngine.SettleBoss(c,battle);
                Require(c.demoCompleted && PlayablePath.Begin(new GameSave{campaign=c})!=null,"demo completion blocks further shifts");
                var normal=Campaign.New();Require(!normal.isDemo && GameEngine.Start(normal).missions.Count==4,"full campaign preserved");
                Debug.Log("Stage 5.g PASS: tutorial dice, schedules, gifts, sand, dilemmas, boss and demo completion");
                UnityEditor.EditorApplication.Exit(0);
            }
            catch(Exception error){Debug.LogException(error);UnityEditor.EditorApplication.Exit(1);}
        }
    }
}
#endif
