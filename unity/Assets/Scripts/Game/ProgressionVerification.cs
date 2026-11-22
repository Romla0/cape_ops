#if UNITY_EDITOR
using System;
using UnityEngine;

namespace CapeOps.Game
{
    public static class ProgressionVerification
    {
        static void Require(bool condition, string message)
        {
            if (!condition) throw new InvalidOperationException("Stage 5.c FAIL: " + message);
        }

        public static void Run()
        {
            try
            {
                var c = new Campaign { reputation = 500, cityReputation = 500, cash = 1000 };
                for (int i = 0; i < 5; i++)
                {
                    var hero = GameData.Copy(GameData.All.heroes[i]);
                    c.roster.Add(hero); c.active.Add(hero.id);
                }
                Rules.Discover(c);
                Require(Rules.Required(c, 0) == 100 && Rules.Required(c, 8) == 900,
                    "district reputation thresholds");
                Require(GameEngine.BossGate(c, 1) == "Сначала освободите предыдущий район",
                    "reputation cannot skip a district boss");

                c.defeated[0] = true;
                Require(GameEngine.BossGate(c, 1) == null, "next district gate after previous victory");
                var battle = GameEngine.StartBoss(c, 1);
                Require(battle != null && battle.isBossEncounter && battle.missions.Count == 1,
                    "boss encounter starts with its dedicated mission");
                battle.finished = true; battle.successes = 1; battle.cash = c.cash + 200;
                battle.reputation = c.reputation + 15;
                GameEngine.SettleBoss(c, battle);
                Require(c.defeated[1] && c.cash == 1200 && c.reputation == 515 && c.cityReputation == 515,
                    "victory settlement preserves reputation and pays encounter rewards");
                Require(c.bossRepTargets[2] == 615 && Rules.Required(c, 2) == 615,
                    "next district target follows actual victory reputation plus 100");
                Require(GameEngine.BossGate(c, 2) == "Нужно 615 REP. Сейчас 515 REP",
                    "next district remains gated by its dynamic target");

                // Use a valid, unlocked boss encounter and verify loss settlement independently.
                c.reputation = 615;
                var lossBattle = GameEngine.StartBoss(c, 2);
                Require(lossBattle != null, "dynamic target admits the next boss");
                lossBattle.finished = true; lossBattle.failures = 1;
                GameEngine.SettleBoss(c, lossBattle);
                Require(c.reputation == 600 && c.bossCooldowns[2] == 1 && !c.defeated[2],
                    "loss penalty and retry cooldown");
                Debug.Log("Stage 5.c PASS: district order, reputation gates, victory targets, loss penalty and cooldown");
                UnityEditor.EditorApplication.Exit(0);
            }
            catch (Exception error)
            {
                Debug.LogException(error);
                UnityEditor.EditorApplication.Exit(1);
            }
        }
    }
}
#endif
