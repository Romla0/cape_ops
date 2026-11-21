using System;
using System.Collections.Generic;
using System.IO;
using UnityEngine;

namespace CapeOps.Core
{
    [Serializable] public sealed class HeroState
    {
        public string id;
        public int level = 1, xp, fatigue, stress;
        public List<string> statuses = new List<string>(), perks = new List<string>();
        public bool injured;
    }
    [Serializable] public sealed class MissionState
    {
        public string id, definitionId, result;
        public float x, y, remaining;
        public bool clue, dispatched, resolved, success, partial;
        public int cashEarned, reputationEarned;
        public string outcome;
        public List<string> squad = new List<string>();
    }
    [Serializable] public sealed class ShiftReport
    {
        public int day, completed, partials, failed, missed, cash, reputation, clues;
        public List<string> results = new List<string>();
    }
    [Serializable] public sealed class CampaignState
    {
        public int saveVersion = 1, day = 1, cash, reputation, districtIndex, bossIntel;
        public bool shiftActive, reportPending, endless;
        public string hq = "standard";
        public List<CheckLevel> agency = new List<CheckLevel>(), pairs = new List<CheckLevel>();
        public float shiftRemaining = 90f;
        public List<HeroState> heroes = new List<HeroState>();
        public List<MissionState> missions = new List<MissionState>();
        public List<ShiftReport> reports = new List<ShiftReport>();
        public static CampaignState NewGame()
        {
            var state = new CampaignState();
            foreach (var id in new[] { "volt_runner", "granite", "whisper" })
                state.heroes.Add(new HeroState { id = id });
            return state;
        }
    }
    public static class SaveSystem
    {
        public static string PathName => Path.Combine(Application.persistentDataPath, "cape_ops_unity.json");
        public static CampaignState Load() => LoadFrom(PathName);
        public static void Save(CampaignState state) => SaveTo(PathName, state);
        public static CampaignState LoadFrom(string path)
        {
            foreach (var candidate in new[] { path, path + ".bak" })
            {
                if (!File.Exists(candidate)) continue;
                try
                {
                    var state = JsonUtility.FromJson<CampaignState>(File.ReadAllText(candidate));
                    Validate(state);
                    return state;
                }
                catch (Exception error) { Debug.LogWarning("CAPE OPS save recovery: " + error.Message); }
            }
            return CampaignState.NewGame();
        }
        public static void Validate(CampaignState state)
        {
            if (state == null || state.saveVersion != 1 || state.day < 1 || state.heroes == null || state.heroes.Count == 0
                || state.missions == null || state.districtIndex < 0 || state.districtIndex >= CapeOpsData.Districts.Length)
                throw new InvalidDataException("Invalid campaign schema");
            var ids = new HashSet<string>();
            foreach (var hero in state.heroes)
            {
                if (hero == null || !CapeOpsData.HasHero(hero.id) || !ids.Add(hero.id)) throw new InvalidDataException("Invalid roster");
                hero.fatigue = Mathf.Clamp(hero.fatigue, 0, 100);
                hero.perks = hero.perks ?? new List<string>();
                hero.statuses = hero.statuses ?? new List<string>();
            }
            foreach (var mission in state.missions)
            {
                if (mission == null || !CapeOpsData.HasMission(mission.definitionId) || mission.squad == null)
                    throw new InvalidDataException("Invalid mission");
                foreach (var id in mission.squad) if (!ids.Contains(id)) throw new InvalidDataException("Unknown squad member");
                if (mission.resolved && mission.success && string.IsNullOrEmpty(mission.outcome))
                {
                    var definition = CapeOpsData.Mission(mission.definitionId);
                    mission.cashEarned = definition.reward; mission.reputationEarned = definition.reputation;
                    mission.outcome = "SUCCESS";
                }
            }
            state.bossIntel = Mathf.Clamp(state.bossIntel, 0, 3);
            state.reports = state.reports ?? new List<ShiftReport>();
            state.agency = state.agency ?? new List<CheckLevel>();
            state.pairs = state.pairs ?? new List<CheckLevel>();
            state.hq = state.hq ?? "standard";
        }
        public static void SaveTo(string path, CampaignState state)
        {
            Validate(state);
            Directory.CreateDirectory(Path.GetDirectoryName(path));
            var temporary = path + ".tmp";
            File.WriteAllText(temporary, JsonUtility.ToJson(state, true));
            if (File.Exists(path)) File.Replace(temporary, path, path + ".bak");
            else File.Move(temporary, path);
        }
    }
}
