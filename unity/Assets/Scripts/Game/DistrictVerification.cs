#if UNITY_EDITOR
using System;
using System.Linq;
using UnityEngine;

namespace CapeOps.Game
{
    public static class DistrictVerification
    {
        static void Require(bool condition, string message)
        {
            if (!condition) throw new InvalidOperationException("Stage 5.f FAIL: " + message);
        }
        public static void Run()
        {
            try
            {
                var zones = new[]{"FINANCIAL","GREENWICH","CHINATOWN","HELLS_KITCHEN","MIDTOWN","PARK","WEST_SIDE","EAST_SIDE","HARLEM"};
                var districts = new[]{"DOWNTOWN","SUBURBS","DOWNTOWN","INDUSTRIAL_ZONE","DOWNTOWN","SUBURBS","PORT","DOWNTOWN","SUBURBS"};
                Require(GameData.All.bosses.Length == 9, "nine Android districts");
                var c = new Campaign { day = 2, cash = 10000 };
                // Pick five heroes compatible with every boss's environmental conditions.
                foreach (var h in GameData.All.heroes.Where(h => GameData.All.bosses.All(b => Rules.Blocked(h,b.mission) == null)).Take(5))
                {
                    c.roster.Add(GameData.Copy(h)); c.active.Add(h.id);
                }
                Require(c.active.Count == 5, "compatible verification team");
                for (int i = 0; i < 9; i++)
                {
                    var b = GameData.All.bosses[i];
                    Require(b.zone == zones[i] && b.villain.district == districts[i] && b.mission.unlocksZone == zones[i], "Android district and boss mapping " + i);
                    Require(!string.IsNullOrEmpty(GameData.ZoneTitle(i)), "district title " + i);
                    // Match CapeOpsBootstrap.LoadSprite: art is imported as a texture,
                    // then wrapped in a runtime sprite, not imported as a Sprite asset.
                    var artPath = GameData.DistrictArt(i);
                    var texture = Resources.Load<Texture2D>(artPath);
                    Require(texture != null && texture.width > 0 && texture.height > 0,
                        "district artwork " + i + " (Texture2D: " + artPath + ")");
                    Require(Rules.Current(c) == i, "sequential territory " + i);
                    c.reputation = Rules.Required(c,i) - 1;
                    Require(GameEngine.BossGate(c,i) != null, "reputation gate " + i);
                    // Normal shifts must remain assigned to the current district.
                    var shift = GameEngine.Start(c);
                    Require(shift.missions.Count > 0 && shift.missions.All(m => m.config.cityZone == zones[i] && m.config.district == districts[i]), "mission assignment " + i);
                    c.reputation++;
                    Require(GameEngine.BossGate(c,i) == null, "boss available " + i);
                    var battle = GameEngine.StartBoss(c,i);
                    Require(battle != null && battle.missions.Single().config.unlocksZone == zones[i], "dedicated boss mission " + i);
                    battle.finished = true; battle.successes = 1;
                    battle.reputation += 15; battle.cash += 200 + i * 50;
                    GameEngine.SettleBoss(c,battle);
                    Require(c.defeated[i] && GameEngine.BossGate(c,i) != null, "victory and repeat gate " + i);
                    if (i < 8) Require(Rules.Required(c,i+1) == c.reputation + 100, "next target " + i);
                    c = GameData.Copy(c);
                    Require(c.defeated.Take(i+1).All(x => x), "saved territory " + i);
                }
                Require(c.defeated.All(x => x) && c.bossHistory.Count == 9 && Rules.Current(c) == 8, "all districts liberated");
                Debug.Log("Stage 5.f PASS: nine district mappings, artwork, mission assignment, gates, victories and saved progression");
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
