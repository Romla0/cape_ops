using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using CapeOps.Game;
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
        [NonSerialized] internal GameSave source;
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
        [Serializable] sealed class Header { public int saveVersion; }
        static readonly object fileLock = new object();
        public static string PathName => Path.Combine(Application.persistentDataPath, "cape_ops_unity.json");
        public static CampaignState Load() => LoadFrom(PathName);
        public static void Save(CampaignState state) => SaveTo(PathName, state);
        public static GameSave LoadGame() => LoadGameFrom(PathName);
        public static void Save(GameSave save) => SaveTo(PathName, save);
        public static CampaignState LoadFrom(string path) => SliceSaveAdapter.Project(LoadGameFrom(path));
        public static GameSave LoadGameFrom(string path)
        {
            lock (fileLock)
            {
                foreach (var candidate in new[] { path, path + ".bak" })
                {
                    if (File.Exists(candidate) && TryRead(candidate, out var save)) return save;
                }
                return GameSave.New();
            }
        }
        static bool TryRead(string path, out GameSave result)
        {
            try
            {
                var json = File.ReadAllText(path);
                var version = JsonUtility.FromJson<Header>(json)?.saveVersion ?? 0;
                if (version > GameSave.CurrentVersion)
                    throw new NotSupportedException("Save version " + version + " requires a newer game.");
                if (version == 1)
                {
                    var old = JsonUtility.FromJson<CampaignState>(json);
                    Validate(old);
                    result = SliceSaveAdapter.Upgrade(old);
                }
                else if (version == GameSave.CurrentVersion)
                    result = JsonUtility.FromJson<GameSave>(json);
                else throw new InvalidDataException("Missing or invalid save version");
                Validate(result);
                // Unity can materialize inline serializable classes for a null field.
                if (!result.hasShift) result.shift = null;
                else if (!result.shift.hasDice) result.shift.pendingDice = null;
                return true;
            }
            catch (Exception error) when (error is ArgumentException || error is InvalidDataException)
            {
                Debug.LogWarning("CAPE OPS save recovery: " + error.Message);
                result = null;
                return false;
            }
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
            var missionIds = new HashSet<string>();
            foreach (var mission in state.missions)
            {
                if (mission == null || !CapeOpsData.HasMission(mission.definitionId) || mission.squad == null)
                    throw new InvalidDataException("Invalid mission");
                // Older slice builds did not require an instance ID.
                if (string.IsNullOrEmpty(mission.id) || !missionIds.Add(mission.id))
                {
                    int index = missionIds.Count;
                    do { mission.id = "slice_" + state.day + "_" + index++; }
                    while (!missionIds.Add(mission.id));
                }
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
            if (state.reports.Any(r => r == null) ||
                state.agency.Concat(state.pairs).Any(l => l == null || string.IsNullOrEmpty(l.key)))
                throw new InvalidDataException("Invalid slice history or upgrades");
            foreach (var report in state.reports)
                report.results = report.results ?? new List<string>();
        }
        public static void SaveTo(string path, CampaignState state)
        {
            Validate(state);
            var save = SliceSaveAdapter.Upgrade(state);
            SaveTo(path, save);
            state.source = save;
        }
        public static void SaveTo(string path, GameSave save)
        {
            Validate(save);
            var json = JsonUtility.ToJson(save, true);
            lock (fileLock)
            {
                Directory.CreateDirectory(Path.GetDirectoryName(Path.GetFullPath(path)));
                var temporary = path + ".tmp";
                try
                {
                    File.WriteAllText(temporary, json);
                    if (!File.Exists(path)) File.Move(temporary, path);
                    else
                    {
                        // Keep the last good backup when the primary needed recovery.
                        var backup = TryRead(path, out _) ? path + ".bak" : null;
                        File.Replace(temporary, path, backup);
                    }
                }
                finally { if (File.Exists(temporary)) File.Delete(temporary); }
            }
        }
        static bool Districts(Array values) => values != null && values.Length == 9;
        static HashSet<string> HeroIds(List<Hero> heroes)
        {
            var ids = new HashSet<string>();
            if (heroes == null || heroes.Any(h => h == null || string.IsNullOrEmpty(h.id)
                || !ids.Add(h.id) || h.stats?.values?.Length != 5 || h.perks == null || h.statuses == null))
                throw new InvalidDataException("Invalid saved heroes");
            return ids;
        }
        public static void Validate(GameSave save)
        {
            var c = save?.campaign;
            if (c == null || save.saveVersion != GameSave.CurrentVersion || c.day < 1 ||
                !Districts(c.defeated) || !Districts(c.revealed) || !Districts(c.bossIntel) ||
                !Districts(c.bossRepTargets) || !Districts(c.bossCooldowns) || !Districts(c.challengeDays) ||
                c.active == null || c.agency == null || c.pairs == null || c.reports == null ||
                c.bossHistory == null || c.unlocks == null || c.offers == null)
                throw new InvalidDataException("Invalid campaign");
            var roster = HeroIds(c.roster);
            if (roster.Count == 0 || c.active.Any(id => !roster.Contains(id)) || c.active.Distinct().Count() != c.active.Count)
                throw new InvalidDataException("Invalid campaign roster");
            foreach (var report in c.reports)
            {
                if (report == null || report.day < 1) throw new InvalidDataException("Invalid report");
                ValidateShift(report.shift);
            }
            foreach (var battle in c.bossHistory) ValidateShift(battle);
            if (save.hasShift) ValidateShift(save.shift);
            if (save.bossFight && (!save.hasShift || !save.shift.isBossEncounter))
                throw new InvalidDataException("Missing boss encounter");
        }
        static void ValidateShift(Shift s)
        {
            if (s == null || s.day < 1 || s.duration <= 0 || s.missions == null || s.dilemmaQueue == null ||
                s.events == null || s.pairs == null || s.agency == null || s.opening == null ||
                s.dispatcher == null || s.frozenMissionIds == null ||
                !Districts(s.defeated) || !Districts(s.bossIntel) || !Districts(s.bossRepTargets))
                throw new InvalidDataException("Invalid saved shift");
            var heroes = HeroIds(s.heroes);
            var missions = new HashSet<string>();
            foreach (var m in s.missions)
            {
                var config = m?.config;
                if (config == null || string.IsNullOrEmpty(config.id) || !missions.Add(config.id) ||
                    string.IsNullOrEmpty(m.state) || config.requirements?.values?.Length != 5 ||
                    config.weights?.values?.Length != 5 || config.powers == null ||
                    (config.hasBoss && (string.IsNullOrEmpty(config.boss?.id) || config.boss.aura?.penalties?.values?.Length != 5)) ||
                    (config.hasChain && config.chain?.requirements?.values?.Length != 5) ||
                    m.squad == null || m.incomingSquad == null ||
                    m.squad.Concat(m.incomingSquad).Any(id => !heroes.Contains(id)) ||
                    (m.hasDilemma && (m.dilemma?.choices == null || m.dilemma.choices.Length == 0 ||
                        m.dilemma.choices.Any(choice => choice == null))))
                    throw new InvalidDataException("Invalid saved mission");
            }
            var dilemmas = new HashSet<string>(s.missions.Where(m => m.hasDilemma).Select(m => m.config.id));
            if ((!string.IsNullOrEmpty(s.pendingDilemma) && !dilemmas.Contains(s.pendingDilemma)) ||
                s.dilemmaQueue.Any(id => !dilemmas.Contains(id)))
                throw new InvalidDataException("Missing saved dilemma");
            if (s.hasDice)
            {
                var dice = s.pendingDice;
                var mission = s.missions.Find(m => m.config.id == dice?.missionId);
                if (mission == null || dice.face < 1 || dice.face > 20 || dice.faces == null ||
                    dice.faces.Any(face => face < 1 || face > 20) || dice.choiceIndex < -1 ||
                    (dice.choiceIndex >= 0 && (!mission.hasDilemma || mission.dilemma.choices.Length <= dice.choiceIndex)))
                    throw new InvalidDataException("Invalid pending dice check");
            }
            if (s.isBossEncounter && (string.IsNullOrEmpty(s.encounterId) || !s.missions.Any(m => m.config.hasBoss)))
                throw new InvalidDataException("Invalid saved boss encounter");
        }
    }
}
