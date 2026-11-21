using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using CapeOps.Core;
using CapeOps.Game;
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
        public static void VerifyGameSaveBatch()
        {
            checks = 0;
            var path = Path.Combine(Path.GetTempPath(), "cape-ops-save-" + Guid.NewGuid() + ".json");
            try
            {
                VerifySliceUpgrade(path);
                VerifyEncounterResume(path);
                Debug.Log("CAPE OPS GAME SAVE VERIFICATION PASSED: " + checks + " checks.");
            }
            finally
            {
                foreach (var suffix in new[] { "", ".bak", ".tmp" })
                    if (File.Exists(path + suffix)) File.Delete(path + suffix);
            }
        }
        static void VerifySliceUpgrade(string path)
        {
            var old = CampaignState.NewGame();
            old.day = 4;
            old.districtIndex = 2;
            old.bossIntel = 2;
            old.endless = true;
            old.hq = "media";
            old.cash = 230;
            old.agency.Add(new CheckLevel { key = "media", value = 2 });
            old.pairs.Add(new CheckLevel { key = "granite|volt_runner", value = 3 });
            old.reports.Add(new ShiftReport { day = 3, completed = 2, failed = 1, missed = 1,
                cash = 60, results = new List<string> { "Day three" } });
            CampaignEngine.BeginShift(old);
            var mission = old.missions[0];
            Check(CampaignEngine.Dispatch(old, mission, old.heroes.Select(h => h.id).ToList()) == null, "legacy dispatch");
            CampaignEngine.Tick(old, 2, () => 10);
            old.heroes[0].level = 3;
            old.heroes[0].xp = 42;
            var v1 = JsonUtility.ToJson(old);
            File.WriteAllText(path, v1);
            var upgraded = SaveSystem.LoadGameFrom(path);
            var c = upgraded.campaign;
            var s = upgraded.shift;
            var m = s.missions.Single(call => call.config.id == mission.id);
            Check(upgraded.saveVersion == 2 && upgraded.hasShift && c.day == 4 && c.cash == 230, "v1 campaign upgrade");
            Check(Rules.Current(c) == 2 && c.bossIntel[2] == 2 && c.mode == "ENDLESS" && s.hq == "media", "v1 progress");
            Check(c.agency[0].value == 2 && c.pairs[0].key == "hero_granite|hero_volt_runner", "v1 agency and pair ids");
            Check(c.roster[0].id == "hero_volt_runner" && c.roster[0].level == 3 && c.roster[0].xp == 42, "v1 hero");
            Check(m.state == "EXECUTING" && m.remaining == mission.remaining && m.squad.SequenceEqual(c.active) &&
                s.heroes.All(h => h.deployment == "EXECUTING") && s.elapsed == 2, "v1 active deployment");
            Check(m.config.cash == CapeOpsData.Mission(mission.definitionId).reward && m.mapX == mission.x, "v1 call definition");
            Check(c.reports.Single().resultLines.Single() == "Day three", "v1 report history");
            SaveSystem.SaveTo(path, upgraded);
            Check(File.ReadAllText(path + ".bak") == v1 && !File.ReadAllText(path).Contains("\"saveVersion\": 1"), "v1 archived on upgrade");
            var view = SaveSystem.LoadFrom(path);
            Check(view.missions[0].definitionId == mission.definitionId && view.shiftRemaining == old.shiftRemaining &&
                view.reports[0].missed == 1 && view.reports[0].failed == 1, "slice UI can reopen upgraded file");
            view.cash++;
            SaveSystem.SaveTo(path, view);
            Check(SaveSystem.LoadGameFrom(path).shift.cash == 231, "slice UI writes canonical file");
            File.WriteAllText(path, "{broken");
            var recovered = SaveSystem.LoadGameFrom(path);
            Check(recovered.shift.cash == 230 && recovered.shift.missions[0].remaining == mission.remaining, "recover previous shift");
            var goodBackup = File.ReadAllText(path + ".bak");
            SaveSystem.SaveTo(path, recovered);
            Check(File.ReadAllText(path + ".bak") == goodBackup && SaveSystem.LoadGameFrom(path).hasShift, "recovery preserves good backup");

            CampaignEngine.EndShift(view);
            SaveSystem.SaveTo(path, view);
            var report = SaveSystem.LoadGameFrom(path);
            Check(!report.hasShift && report.shift == null && report.reportPending && report.campaign.day == 5 &&
                report.campaign.reports.Last().shift.finished, "pending slice report restores after settlement");
        }
        static void VerifyEncounterResume(string path)
        {
            var save = GameSave.New();
            var c = save.campaign;
            var definition = GameData.All.bosses[0].mission;
            c.reputation = 1000;
            c.roster = GameData.All.heroes.Where(h => !h.Injured && Rules.Blocked(h, definition) == null)
                .Take(5).Select(h => GameData.Copy(h)).ToList();
            c.active = c.roster.Select(h => h.id).ToList();
            var shift = GameEngine.StartBoss(c, 0);
            Check(shift != null && shift.missions.Count == 1, "entered real first boss");
            save.shift = shift;
            save.hasShift = save.bossFight = true;
            save.language = "en";
            save.music = false;
            save.screen = "boss";
            var call = shift.missions[0];
            GameEngine.PrepareDice(shift, call);
            shift.pendingDice.automatic = true;
            shift.pendingDice.face = 20;
            GameEngine.ResolveDice(shift);
            SaveSystem.SaveTo(path, save);
            var restored = SaveSystem.LoadGameFrom(path);
            var s = restored.shift;
            var m = s.missions.Single();
            Check(restored.bossFight && restored.screen == "boss" && !restored.music && restored.language == "en", "boss navigation and settings");
            Check(s.isBossEncounter && s.encounterId == shift.encounterId && m.config.unlocksZone == definition.unlocksZone, "boss encounter identity");
            Check(m.stage == 2 && m.state == "STAGE2_WAIT" && m.hasDilemma && s.pendingDilemma == call.config.id &&
                m.dilemma.choices[0].title == call.dilemma.choices[0].title && m.squad.SequenceEqual(call.squad), "boss phase and pending dilemma");
            var choice = Array.FindIndex(m.dilemma.choices, item => !Rules.Locked(Rules.Squad(s, m), item));
            Check(choice >= 0 && GameEngine.Choose(s, choice), "resume dilemma using engine");
            var dice = s.pendingDice;
            dice.presentationRemaining = 1.25;
            SaveSystem.SaveTo(path, restored);
            var pending = SaveSystem.LoadGameFrom(path).shift;
            var loadedDice = pending.pendingDice;
            Check(pending.hasDice && loadedDice.missionId == dice.missionId && loadedDice.faces.SequenceEqual(dice.faces) &&
                loadedDice.face == dice.face && loadedDice.choiceIndex == choice && loadedDice.presentationRemaining == 1.25 &&
                pending.random == s.random, "dice faces, choice, presentation timer and RNG");
            GameEngine.ResolveDice(s);
            GameEngine.ResolveDice(pending);
            Check(!pending.hasDice && string.IsNullOrEmpty(pending.pendingDilemma) && pending.random == s.random &&
                pending.events.Last().diceOutcome == s.events.Last().diceOutcome, "restored roll resolves identically");
            GameEngine.ResolveDice(pending);
            Check(pending.events.Count == s.events.Count, "restored roll resolves only once");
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
