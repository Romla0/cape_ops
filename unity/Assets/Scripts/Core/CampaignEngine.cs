using System;
using System.Collections.Generic;
using UnityEngine;

namespace CapeOps.Core
{
    // First migration slice. Advanced Android perks, dilemmas and boss phases follow separately.
    public static class CampaignEngine
    {
        public static void BeginShift(CampaignState state)
        {
            if (state.shiftActive || state.reportPending) return;
            state.shiftActive = true;
            state.shiftRemaining = 90;
            state.missions.Clear();
            var points = new[] { new Vector2(.25f, .69f), new Vector2(.72f, .55f), new Vector2(.31f, .39f), new Vector2(.69f, .27f) };
            for (var i = 0; i < points.Length; i++)
            {
                var clue = i == 2 && state.bossIntel < 3;
                var definition = clue ? CapeOpsData.Mission("boss_clue") : CapeOpsData.Missions[(state.day + i - 1) % (CapeOpsData.Missions.Length - 1)];
                state.missions.Add(new MissionState { id = "d" + state.day + "_" + i, definitionId = definition.id,
                    x = points[i].x, y = points[i].y, clue = clue, remaining = 30 + i * 12 });
            }
        }
        public static bool Busy(CampaignState state, string id) => state.missions.Exists(m => m.dispatched && !m.resolved && m.squad.Contains(id));
        public static string Dispatch(CampaignState state, MissionState mission, List<string> squad)
        {
            if (!state.shiftActive || !state.missions.Contains(mission) || mission.resolved || mission.dispatched) return "Вызов недоступен.";
            var definition = CapeOpsData.Mission(mission.definitionId);
            if (squad.Count < definition.minHeroes) return "Выберите героев: минимум " + definition.minHeroes + ".";
            var unique = new HashSet<string>();
            foreach (var id in squad)
            {
                var hero = state.heroes.Find(h => h.id == id);
                if (hero == null || !unique.Add(id)) return "Некорректный состав.";
                if (hero.injured || hero.fatigue >= 80 || Busy(state, id)) return "Герой занят или нуждается в отдыхе.";
            }
            mission.squad = new List<string>(squad);
            mission.dispatched = true;
            mission.remaining = 8;
            return null;
        }
        public static float[] Team(CampaignState state, List<string> squad)
        {
            var team = new float[5];
            foreach (var id in squad)
            {
                var hero = state.heroes.Find(h => h.id == id);
                if (hero == null) continue;
                var stats = CapeOpsData.Hero(id).stats;
                for (var axis = 0; axis < 5; axis++) team[axis] = Mathf.Max(team[axis], stats[axis] * (1 - hero.fatigue / 200f));
            }
            return team;
        }
        public static bool Automatic(CampaignState state, MissionState mission, List<string> squad)
        {
            if (squad.Count < CapeOpsData.Mission(mission.definitionId).minHeroes) return false;
            foreach (var id in squad) if (state.heroes.Find(h => h.id == id).fatigue >= 60) return false;
            var team = Team(state, squad);
            var requirements = CapeOpsData.Mission(mission.definitionId).requirements;
            for (var axis = 0; axis < 5; axis++) if (team[axis] + .0001f < requirements[axis]) return false;
            return true;
        }
        public static int Modifier(CampaignState state, MissionState mission, List<string> squad)
        {
            var team = Team(state, squad);
            var requirements = CapeOpsData.Mission(mission.definitionId).requirements;
            float gap = 0;
            for (var axis = 0; axis < 5; axis++) gap += team[axis] - requirements[axis];
            return Mathf.Clamp(Mathf.RoundToInt(gap / 2) + squad.Count - 1, -6, 6);
        }
        public static bool Tick(CampaignState state, float seconds, Func<int> roll)
        {
            if (!state.shiftActive || seconds <= 0) return false;
            seconds = Mathf.Min(seconds, state.shiftRemaining);
            state.shiftRemaining = Mathf.Max(0, state.shiftRemaining - seconds);
            var changed = false;
            foreach (var mission in state.missions)
            {
                if (mission.resolved) continue;
                mission.remaining -= seconds;
                if (mission.remaining > 0) continue;
                changed = true;
                if (mission.dispatched) Resolve(state, mission, roll());
                else { mission.resolved = true; mission.result = "Вызов пропущен"; }
            }
            foreach (var hero in state.heroes)
                if (!Busy(state, hero.id)) hero.fatigue = Mathf.Max(0, hero.fatigue - Mathf.FloorToInt(seconds));
            if (state.shiftRemaining <= 0) { EndShift(state); return true; }
            return changed;
        }
        public static void Resolve(CampaignState state, MissionState mission, int face)
        {
            if (mission.resolved || !mission.dispatched) return;
            var definition = CapeOpsData.Mission(mission.definitionId);
            var automatic = Automatic(state, mission, mission.squad);
            var modifier = Modifier(state, mission, mission.squad);
            mission.success = automatic || face == 20 || (face != 1 && face + modifier >= 11);
            mission.resolved = true;
            mission.result = automatic ? "Автоуспех: требования закрыты" : "d20: " + face + " + (" + modifier + ") / 11 · " + (mission.success ? "успех" : "провал");
            if (mission.success)
            {
                state.cash += definition.reward;
                state.reputation += definition.reputation;
                if (mission.clue) state.bossIntel = Mathf.Min(3, state.bossIntel + 1);
            }
            foreach (var id in mission.squad)
            {
                var hero = state.heroes.Find(h => h.id == id);
                hero.fatigue = Mathf.Min(100, hero.fatigue + 15);
                if (mission.success) { hero.xp += 10; hero.level = 1 + hero.xp / 30; }
            }
        }
        public static void EndShift(CampaignState state)
        {
            if (!state.shiftActive) return;
            var report = new ShiftReport { day = state.day };
            foreach (var mission in state.missions)
            {
                if (!mission.resolved)
                {
                    mission.resolved = true;
                    mission.result = mission.dispatched ? "Отряд отозван при завершении смены" : "Вызов пропущен";
                }
                if (mission.success)
                {
                    report.completed++;
                    var definition = CapeOpsData.Mission(mission.definitionId);
                    report.cash += definition.reward; report.reputation += definition.reputation;
                    if (mission.clue) report.clues++;
                }
                else if (mission.dispatched) report.failed++; else report.missed++;
                report.results.Add(CapeOpsData.Mission(mission.definitionId).title + ": " + mission.result);
            }
            state.reports.Add(report);
            if (state.reports.Count > 30) state.reports.RemoveAt(0);
            state.shiftActive = false;
            state.reportPending = true;
            state.day++;
            foreach (var hero in state.heroes) hero.fatigue = Mathf.Max(0, hero.fatigue - 20);
        }
    }
}
