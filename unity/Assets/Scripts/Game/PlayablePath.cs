using System;
using System.Linq;
using CapeOps.Core;

namespace CapeOps.Game
{
    // Shared by the runtime buttons and the host playthrough verifier.
    public static class PlayablePath
    {
        public static string Begin(GameSave save, bool boss = false)
        {
            if (save.hasShift || save.reportPending) return "Сначала завершите текущую смену и отчёт";
            var c = save.campaign;
            DemoRules.PrepareDay(c);
            if(c.isDemo && c.demoCompleted)return "Демо завершено";
            if (c.outcome != "PLAYING") return "Контракт завершён: " + c.outcome;
            if (c.active.Count == 0) return "Выберите команду";
            if (boss || (c.isDemo && c.day>=3) || Rules.Enraged(c))
            {
                var error = GameEngine.BossGate(c, Rules.Current(c));
                if (error != null) return error;
                save.shift = GameEngine.StartBoss(c, Rules.Current(c));
            }
            else save.shift = GameEngine.Start(c);
            save.hasShift = true;
            save.bossFight = save.shift.isBossEncounter;
            save.screen = "shift";
            return null;
        }

        public static bool Waiting(Shift s) => s.hasDice || !string.IsNullOrEmpty(s.pendingDilemma) ||
            !string.IsNullOrEmpty(s.assistantNotice);

        public static void Advance(GameSave save, double elapsed)
        {
            if (double.IsNaN(elapsed) || double.IsInfinity(elapsed) || elapsed <= 0) return;
            if (!save.hasShift) return;
            var s = save.shift;
            // Bound catch-up work after a stalled frame; never pass a multi-second dt.
            var remaining = Math.Min(elapsed, 8);
            while (remaining > 0 && !s.finished && !Waiting(s))
            {
                var step = Math.Min(1, remaining);
                GameEngine.Tick(s, step);
                remaining -= step;
            }
            if (s.finished) Complete(save);
        }

        public static void Complete(GameSave save)
        {
            if (!save.hasShift || !save.shift.finished) return;
            var s = save.shift;
            GameEngine.Settle(save.campaign, s);
            if (!s.isBossEncounter) save.campaign.day = Math.Max(save.campaign.day, s.day + 1);
            save.screen = s.isBossEncounter ? "bossReport" : "report";
            save.reportPending = true;
            save.bossFight = false;
            save.hasShift = false;
            save.shift = null;
        }

        public static void Continue(GameSave save)
        {
            if (save.hasShift) return;
            save.reportPending = false;
            save.screen = "home";
        }

#if UNITY_EDITOR
        // Host-only smoke test. Uses an isolated save and never writes player saves.
        public static void VerifyFirstBoss()
        {
            try
            {
                var save = GameSave.New();
                // Fund recruitment so this smoke test covers hiring without an economy grind.
                save.campaign.cash = 10000;
                while (save.campaign.roster.Count < 5)
                {
                    var marketError = Agency.Market(save.campaign);
                    if (marketError != null) throw new InvalidOperationException(marketError);
                    var hireError = Agency.Hire(save.campaign, save.campaign.offers[0]);
                    if (hireError != null) throw new InvalidOperationException(hireError);
                }
                for (int day = 0; day < 90 && !save.campaign.defeated[0]; day++)
                {
                    var c = save.campaign;
                    foreach (var h in c.roster.Where(h => h.Injured).ToArray())
                    {
                        var error = Agency.Heal(c, h.id);
                        if (error != null) throw new InvalidOperationException(error);
                    }
                    bool boss = GameEngine.BossGate(c, 0) == null;
                    var beginError = Begin(save, boss);
                    if (beginError != null) throw new InvalidOperationException(beginError);
                    for (int tick = 0; tick < 2000 && save.hasShift; tick++)
                    {
                        var s = save.shift;
                        if (!string.IsNullOrEmpty(s.assistantNotice)) s.assistantNotice = null;
                        if (s.hasDice) GameEngine.ResolveDice(s);
                        else if (!string.IsNullOrEmpty(s.pendingDilemma))
                        {
                            var m = s.missions.First(x => x.config.id == s.pendingDilemma);
                            var choices = GameEngine.Dilemma(s, m).choices;
                            var index = Enumerable.Range(0, choices.Length)
                                .Where(i => !Rules.Locked(Rules.Squad(s, m), choices[i]))
                                .OrderByDescending(i => Rules.ChoiceForecast(s, m, choices[i]).Probability).First();
                            if (!GameEngine.Choose(s, index)) throw new InvalidOperationException("Choice rejected");
                        }
                        else
                        {
                            foreach (var m in s.missions.Where(m => m.spawnAt <= s.elapsed &&
                                (m.state == "WAITING" || m.state == "STAGE2_WAIT")).ToArray())
                            {
                                if (m.state == "STAGE2_WAIT")
                                {
                                    GameEngine.Dispatch(s, m, new System.Collections.Generic.List<string>());
                                    continue;
                                }
                                var ready = s.heroes.Where(h => h.Ready && Rules.Blocked(h, m.config) == null).ToArray();
                                var squad = Enumerable.Range(1, (1 << ready.Length) - 1)
                                    .Select(mask => ready.Where((h, i) => (mask & (1 << i)) != 0).ToArray())
                                    .Where(team => team.Length <= m.config.maxSlots)
                                    .OrderByDescending(team => Rules.Forecast(s, m, team).Probability)
                                    .ThenBy(team => team.Length).FirstOrDefault();
                                if (squad != null) GameEngine.Dispatch(s, m, squad.Select(h => h.id).ToList());
                                if (Waiting(s)) break;
                            }
                            foreach (var h in s.heroes.Where(h => h.Ready && h.fatigue > 0).ToArray())
                                GameEngine.Rest(s, h.id);
                        }
                        Advance(save, 1);
                    }
                    if (save.hasShift || !save.reportPending) throw new InvalidOperationException("Shift/report did not complete");
                    Continue(save);
                }
                if (!save.campaign.defeated[0] || Rules.Current(save.campaign) != 1 ||
                    save.campaign.reports.Count == 0 || save.campaign.bossHistory.Count == 0)
                    throw new InvalidOperationException("Playthrough did not reach the next district");
                UnityEngine.Debug.Log("Stage 4 PASS: hiring, shifts, reports, first boss, next district");
                UnityEditor.EditorApplication.Exit(0);
            }
            catch (Exception error)
            {
                UnityEngine.Debug.LogException(error);
                UnityEditor.EditorApplication.Exit(1);
            }
        }
#endif
    }
}
