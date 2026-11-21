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
            var heroes = CampaignChecks.Heroes(state,squad);
            var effective = DiceMath.Effective(heroes,new CheckMission(),CampaignChecks.Context(state));
            var result = new float[5];
            for(var axis=0;axis<5;axis++) foreach(var values in effective) result[axis]=Math.Max(result[axis],(float)values[axis]);
            return result;
        }
        public static bool Automatic(CampaignState state, MissionState mission, List<string> squad) =>
            squad.Count >= CapeOpsData.Mission(mission.definitionId).minHeroes && CampaignChecks.Forecast(state,mission,squad).guaranteed;
        public static int Modifier(CampaignState state, MissionState mission, List<string> squad) => CampaignChecks.Forecast(state,mission,squad).modifier;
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
                if (mission.dispatched)
                {
                    var forecast = CampaignChecks.Forecast(state,mission,mission.squad);
                    var first = forecast.guaranteed ? 0 : roll();
                    var second = forecast.guaranteed || forecast.advantage == 0 ? first : roll();
                    Resolve(state,mission,first,second);
                }
                else { mission.resolved = true; mission.result = "Вызов пропущен"; }
            }
            foreach (var hero in state.heroes)
                if (!Busy(state, hero.id)) hero.fatigue = Mathf.Max(0, hero.fatigue - Mathf.FloorToInt(seconds));
            if (state.shiftRemaining <= 0) { EndShift(state); return true; }
            return changed;
        }
        public static void Resolve(CampaignState state, MissionState mission, int first, int? second = null)
        {
            if (mission.resolved || !mission.dispatched) return;
            var definition = CapeOpsData.Mission(mission.definitionId);
            var forecast = CampaignChecks.Forecast(state,mission,mission.squad);
            var face = forecast.advantage > 0 ? Math.Max(first,second ?? first) : forecast.advantage < 0 ? Math.Min(first,second ?? first) : first;
            var outcome = forecast.guaranteed ? DiceOutcome.SUCCESS : DiceMath.Outcome(face,forecast.modifier,forecast.dc);
            mission.success = DiceMath.Win(outcome); mission.partial = outcome == DiceOutcome.PARTIAL_SUCCESS;
            mission.outcome = outcome.ToString(); mission.resolved = true;
            var title = mission.partial ? "частичный успех" : mission.success ? "успех" : "провал";
            mission.result = forecast.guaranteed ? "Автоуспех: требования закрыты" : "d20: " + face + " + (" + forecast.modifier + ") / " + forecast.dc + " · " + title;
            var paid = mission.success || mission.partial;
            var critical = outcome == DiceOutcome.CRITICAL_SUCCESS;
            mission.cashEarned = paid ? DiceMath.Round(definition.reward*(critical ? 1.5 : mission.partial ? .5 : 1)) : 0;
            mission.reputationEarned = paid ? DiceMath.Round(definition.reputation*(mission.partial ? .5 : 1))+(critical ? 1 : 0) : -3;
            state.cash += mission.cashEarned; state.reputation += mission.reputationEarned;
            if(mission.success && mission.clue) state.bossIntel = Mathf.Min(3,state.bossIntel+1);
            foreach (var id in mission.squad)
            {
                var hero = state.heroes.Find(h => h.id == id);
                hero.fatigue = Mathf.Min(100, hero.fatigue + 15);
                if(mission.partial && !hero.perks.Contains("perk_stress_proof"))
                {
                    hero.stress = Mathf.Min(3,hero.stress+1);
                    if(!hero.statuses.Contains("STRESSED"))hero.statuses.Add("STRESSED");
                }
                if(mission.success) { hero.xp += 10; hero.level = 1+hero.xp/30; }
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
                    if (mission.clue) report.clues++;
                }
                else if(mission.partial) report.partials++;
                else if (mission.dispatched) report.failed++; else report.missed++;
                report.cash += mission.cashEarned; report.reputation += mission.reputationEarned;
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
