using System;
using System.Collections.Generic;
using System.IO;
using CapeOps.Core;
using UnityEditor;
using UnityEngine;

namespace CapeOps.Editor
{
    public static class CapeOpsVerification
    {
        static int checks;
        static void Check(bool condition, string name)
        {
            if (!condition) throw new Exception("CAPE OPS CHECK FAILED: " + name);
            checks++;
        }
        public static void VerifyBatch()
        {
            checks = 0;
            DiceParityVerification.VerifyBatch();
            Check(Resources.LoadAll<Texture2D>("Art").Length == 118, "118 source images imported");
            foreach (var hero in CapeOpsData.Heroes)
            {
                Check(hero.stats.Length == 5, "hero stats " + hero.id);
                Check(Resources.Load<Texture2D>(hero.art) != null, "hero art " + hero.id);
            }
            foreach (var district in CapeOpsData.Districts) Check(Resources.Load<Texture2D>(district.art) != null, "district " + district.id);
            foreach (var mission in CapeOpsData.Missions) Check(Resources.Load<Texture2D>(mission.art) != null && mission.requirements.Length == 5, "mission " + mission.id);
            Check(Resources.Load<AudioClip>("Audio/priority_response") != null, "music imported");
            foreach (var id in new[] { "volt_runner", "cyber_owl" })
                Check(File.Exists(Path.Combine(Application.streamingAssetsPath, "hero_motion_" + id + ".mp4")), "video " + id);
            var state = CampaignState.NewGame();
            CampaignEngine.BeginShift(state);
            Check(state.shiftActive && state.missions.Count == 4, "shift begins");
            var first = state.missions[0];
            var squad = new List<string> { "volt_runner", "granite", "whisper" };
            Check(CampaignEngine.Dispatch(state, first, new List<string>()) != null, "empty squad refused");
            Check(CampaignEngine.Dispatch(state, first, new List<string> { "volt_runner", "volt_runner" }) != null, "duplicates refused");
            Check(CampaignEngine.Dispatch(state, first, squad) == null, "dispatch accepted");
            Check(CampaignEngine.Dispatch(state, state.missions[1], squad) != null, "busy heroes refused");
            CampaignEngine.Tick(state, 8, () => 1);
            Check(first.success && first.resolved && state.cash == 80, "covered requirements automatically succeed even on 1");
            var money = state.cash;
            CampaignEngine.Resolve(state, first, 20);
            Check(state.cash == money, "no duplicate rewards");
            Check(!CampaignEngine.Busy(state, "volt_runner"), "completed squad released");
            var clue = state.missions[2];
            Check(CampaignEngine.Dispatch(state, clue, squad) == null, "clue dispatch");
            CampaignEngine.Tick(state, 8, () => 20);
            Check(clue.success && state.bossIntel == 1, "clue awarded once");
            CampaignEngine.EndShift(state);
            Check(state.day == 2 && state.reportPending && !state.shiftActive && state.reports.Count == 1, "day report persisted");
            Check(state.reports[0].completed + state.reports[0].failed + state.reports[0].missed == 4, "all calls accounted");
            CampaignEngine.EndShift(state);
            Check(state.day == 2 && state.reports.Count == 1, "end idempotent");
            state.reportPending = false;
            CampaignEngine.BeginShift(state);
            state.heroes[0].fatigue = 80;
            Check(CampaignEngine.Dispatch(state, state.missions[0], squad) != null, "exhausted hero refused");
            CampaignEngine.Tick(state, 3, () => 10);
            Check(state.heroes[0].fatigue < 80, "idle recovery");
            state.heroes[0].fatigue = 60;
            Check(!CampaignEngine.Automatic(state,state.missions[0],squad), "high fatigue requires roll");
            var path = Path.Combine(Path.GetTempPath(), "cape-ops-check-" + Guid.NewGuid() + ".json");
            try
            {
                SaveSystem.SaveTo(path, state);
                var loaded = SaveSystem.LoadFrom(path);
                Check(loaded.shiftActive && loaded.shiftRemaining == state.shiftRemaining && loaded.reports.Count == 1, "active campaign roundtrip");
                loaded.cash++;
                SaveSystem.SaveTo(path, loaded);
                File.WriteAllText(path, "{broken");
                var recovered = SaveSystem.LoadFrom(path);
                Check(recovered.cash == state.cash && recovered.shiftActive, "backup recovery");
            }
            finally { foreach(var suffix in new[]{"", ".bak", ".tmp"}) if(File.Exists(path+suffix))File.Delete(path+suffix); }
            var dice = CampaignState.NewGame(); CampaignEngine.BeginShift(dice);
            Check(Math.Abs(CampaignEngine.Team(dice, squad)[0] - 3f) < .001f, "team takes best stat instead of sum");
            var naturalOne = dice.missions[0];
            Check(CampaignEngine.Dispatch(dice, naturalOne, squad) == null, "dice squad dispatch");
            Check(CampaignEngine.Automatic(dice, naturalOne, squad), "covered requirements automatic");
            Check(CampaignEngine.Dispatch(dice, dice.missions[1], squad) != null, "busy heroes refused");
            dice.heroes[0].fatigue = 60;
            Check(!CampaignEngine.Automatic(dice, naturalOne, squad), "fatigue 60 requires roll");
            CampaignEngine.Resolve(dice, naturalOne, 1);
            Check(!naturalOne.success && dice.cash == 0, "natural 1 fails with no reward");
            var naturalTwenty = dice.missions[1];
            dice.heroes[0].fatigue = 0;
            Check(CampaignEngine.Dispatch(dice, naturalTwenty, squad) == null, "heroes released after resolution");
            dice.heroes[0].fatigue = 60;
            CampaignEngine.Resolve(dice, naturalTwenty, 20);
            Check(naturalTwenty.success && dice.cash > 0, "natural 20 wins");
            var rewarded = dice.cash; CampaignEngine.Resolve(dice, naturalTwenty, 20);
            Check(dice.cash == rewarded, "result cannot pay twice");
            CampaignEngine.EndShift(dice); CampaignEngine.EndShift(dice);
            Check(dice.day == 2 && dice.reports.Count == 1, "end shift idempotent");
            var timeout = CampaignState.NewGame(); CampaignEngine.BeginShift(timeout);
            CampaignEngine.Tick(timeout, 200, () => 10);
            Check(!timeout.shiftActive && timeout.reports[0].missed == 4, "clock automatically ends shift");
            Debug.Log("CAPE OPS VERIFICATION PASSED: " + checks + " checks.");
        }
    }
}
