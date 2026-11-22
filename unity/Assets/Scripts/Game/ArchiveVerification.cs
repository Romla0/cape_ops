#if UNITY_EDITOR
using System;
using System.Linq;
using UnityEngine;

namespace CapeOps.Game
{
    public static class ArchiveVerification
    {
        static void Require(bool condition, string message)
        {
            if (!condition) throw new InvalidOperationException("Stage 5.e FAIL: " + message);
        }
        public static void Run()
        {
            try
            {
                var c = Campaign.New();
                for (int day = 1; day <= 35; day++)
                {
                    c.day = day;
                    var s = new Shift { day = day, finished = true, cash = 5000, reputation = 300,
                        successes = 1, heroes = GameData.Copy(c.roster), mode = c.mode };
                    s.events.Add(new GameEvent { type = "MISSION_SUCCEEDED", title = "Archive fixture" });
                    GameEngine.Settle(c, s);
                    var cash = c.cash; var reputation = c.reputation;
                    // Complete advances the campaign day before a duplicate receipt may arrive.
                    c.day++;
                    GameEngine.Settle(c, s);
                    Require(c.cash == cash && c.reputation == reputation, "duplicate settlement pays nothing");
                    s.events.Clear(); s.heroes[0].salary = 999;
                    Require(c.reports.Last().shift.events.Count == 1, "journal is a deep snapshot");
                }
                Require(c.reports.Count == 30 && c.reports.First().day == 6 && c.reports.Last().day == 35, "latest thirty retention");
                var first = c.reports.First(); var salary = first.roster[0].salary;
                c.cash = 1; c.roster[0].salary = 12345;
                Require(first.closingCash != c.cash && first.roster[0].salary == salary, "economy and roster isolation");
                var restored = GameData.Copy(c);
                Require(restored.reports.Count == 30 && restored.reports.First().roster[0].salary == salary &&
                    restored.reports.First().shift.events.Count == 1, "save roundtrip");
                Require(JsonUtility.FromJson<Campaign>("{}").reports.Count == 0, "legacy empty archive");
                bool rejected = false;
                try { GameEngine.Settle(c, new Shift()); } catch (InvalidOperationException) { rejected = true; }
                Require(rejected, "active shift rejected");
                Debug.Log("Stage 5.e PASS: archive retention, idempotence, snapshots, journal and save roundtrip");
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
