using System;
using System.Collections.Generic;
using System.Linq;
using CapeOps.Game;
using UnityEngine;

namespace CapeOps.Core
{
    // The slice UI still edits CampaignState. Both APIs persist the same GameSave.
    internal static class SliceSaveAdapter
    {
        static string FullId(string id) => "hero_" + id;
        static string SliceId(string id) => id.StartsWith("hero_", StringComparison.Ordinal) ? id.Substring(5) : id;
        static string PairKey(string key, Func<string, string> convert) =>
            string.Join("|", key.Split('|').Select(convert));

        public static GameSave Upgrade(CampaignState old)
        {
            var source = old.source;
            if (source != null && JsonUtility.ToJson(old) == JsonUtility.ToJson(Project(source)))
                return source;
            // Full-engine decisions have no corresponding slice action. Protect an
            // outstanding encounter if an older UI tries to edit its projected view.
            if (source != null && source.hasShift && (source.shift.hasDice || source.shift.isBossEncounter ||
                !string.IsNullOrEmpty(source.shift.pendingDilemma) ||
                source.shift.missions.Any(m => string.IsNullOrEmpty(m.sliceDefinitionId))))
                throw new InvalidOperationException("Resume this encounter through the full game save API.");

            var save = source == null ? new GameSave { campaign = new Campaign() } : GameData.Copy(source);
            var c = save.campaign;
            c.day = old.day;
            c.cash = old.cash;
            c.reputation = old.reputation;
            c.cityReputation = Math.Max(c.cityReputation, c.reputation);
            c.mode = old.endless ? "ENDLESS" : "CONTRACT";
            c.hq = old.hq;
            for (int i = 0; i < old.districtIndex; i++) c.defeated[i] = true;
            c.bossIntel[old.districtIndex] = old.bossIntel;
            c.agency = old.agency.Select(x => new Level { key = x.key, value = x.value }).ToList();
            c.pairs = old.pairs.Select(x => new Level { key = PairKey(x.key, FullId), value = x.value }).ToList();

            var priorHeroes = c.roster.ToDictionary(h => h.id);
            c.roster = old.heroes.Select(h =>
            {
                var id = FullId(h.id);
                var hero = priorHeroes.TryGetValue(id, out var previous) ? previous : GameData.Hero(id);
                hero.level = h.level;
                hero.xp = h.xp;
                hero.stress = h.stress;
                hero.fatigue = h.fatigue;
                hero.perks = h.perks.ToList();
                hero.statuses = h.statuses.ToList();
                if (h.injured) hero.Status("INJURED");
                return hero;
            }).ToList();
            c.capacity = Math.Max(c.capacity, c.roster.Count);
            if (source == null) c.active = c.roster.Take(5).Select(h => h.id).ToList();
            else c.active.RemoveAll(id => c.roster.All(h => h.id != id));

            var history = c.reports.GroupBy(r => r.day).ToDictionary(g => g.Key, g => new Queue<Report>(g));
            c.reports = old.reports.Select(r => history.TryGetValue(r.day, out var existing) && existing.Count > 0
                ? existing.Dequeue() : ImportReport(r)).ToList();
            save.hasShift = old.shiftActive;
            save.reportPending = old.reportPending;
            save.bossFight = false;
            save.shift = old.shiftActive ? ImportShift(old, c) : null;
            if (!old.shiftActive && old.missions.Count > 0 && c.reports.Count > 0)
            {
                var report = c.reports.Last();
                var shift = ImportShift(old, c);
                shift.day = report.day;
                shift.finished = true;
                report.shift = shift;
            }
            save.screen = old.shiftActive ? "shift" : old.reportPending ? "report" : "menu";
            return save;
        }

        static Report ImportReport(ShiftReport r) => new Report
        {
            day = r.day, income = r.cash, reputationEarned = r.reputation,
            missed = r.missed, clues = r.clues, resultLines = r.results.ToList(),
            shift = new Shift { day = r.day, finished = true, successes = r.completed, partials = r.partials, failures = r.failed + r.missed }
        };

        static Shift ImportShift(CampaignState old, Campaign c)
        {
            var shift = new Shift
            {
                day = c.day, elapsed = 90d - old.shiftRemaining, intakeEndsAt = 90, cash = old.cash,
                reputation = old.reputation, cityReputation = c.cityReputation, hq = c.hq, mode = c.mode,
                random = c.day * 917L, safety = c.safety, heroes = GameData.Copy(c.roster),
                pairs = GameData.Copy(c.pairs), agency = GameData.Copy(c.agency),
                defeated = (bool[])c.defeated.Clone(), bossIntel = (int[])c.bossIntel.Clone(),
                bossRepTargets = (int[])c.bossRepTargets.Clone()
            };
            foreach (var oldMission in old.missions)
            {
                var m = ImportMission(oldMission, old.districtIndex);
                shift.missions.Add(m);
                if (m.state == "EXECUTING")
                {
                    foreach (var hero in shift.heroes.Where(h => m.squad.Contains(h.id)))
                    {
                        hero.deployment = "EXECUTING";
                        hero.timer = m.remaining;
                    }
                }
                if (oldMission.success) shift.successes++;
                else if (oldMission.partial) shift.partials++;
                else if (oldMission.resolved) shift.failures++;
            }
            shift.opening = new Opening
            {
                cash = shift.cash - old.missions.Sum(m => m.cashEarned),
                reputation = shift.reputation - old.missions.Sum(m => m.reputationEarned), safety = shift.safety
            };
            return shift;
        }

        static Mission ImportMission(MissionState old, int district)
        {
            var definition = CapeOpsData.Mission(old.definitionId);
            var check = CampaignChecks.Mission(old);
            var config = new MissionConfig
            {
                id = old.id, title = definition.title, briefing = definition.description,
                tier = check.tier, type = "STANDARD", maxSlots = CapeOpsData.Heroes.Length,
                cash = definition.reward, reputation = definition.reputation, execution = 8, wait = 90,
                critical = GameData.Axes[check.critical], requirements = new Stats { values = check.requirements },
                weights = new Stats { values = check.weights }, art = definition.art.Substring("Art/".Length),
                cityZone = GameData.All.bosses[district].zone,
                intelTarget = old.clue ? GameData.All.bosses[district].zone : null
            };
            var state = old.dispatched ? "EXECUTING" : "WAITING";
            if (old.resolved) state = old.success || old.partial ? "SUCCESS" : old.dispatched ? "FAILED" : "IGNORED";
            return new Mission
            {
                config = config, state = state, remaining = old.remaining, successful = old.success || old.partial,
                squad = old.squad.Select(FullId).ToList(), dilemmaChecked = true, interceptionChecked = true,
                sliceDefinitionId = old.definitionId, mapX = old.x, mapY = old.y,
                sliceDispatched = old.dispatched, slicePartial = old.partial, sliceResult = old.result,
                sliceOutcome = old.outcome, cashEarned = old.cashEarned, reputationEarned = old.reputationEarned
            };
        }

        public static CampaignState Project(GameSave save)
        {
            var c = save.campaign;
            var s = save.hasShift ? save.shift : null;
            var district = Rules.Current(c);
            var displayedShift = s ?? c.reports.LastOrDefault()?.shift;
            var state = new CampaignState
            {
                source = save, day = c.day, cash = s?.cash ?? c.cash, reputation = s?.reputation ?? c.reputation,
                districtIndex = district, bossIntel = (s?.bossIntel ?? c.bossIntel)[district], endless = c.mode == "ENDLESS",
                hq = s?.hq ?? c.hq, shiftActive = save.hasShift, reportPending = save.reportPending,
                shiftRemaining = displayedShift == null ? 90 : (float)(displayedShift.duration - displayedShift.elapsed),
                agency = (s?.agency ?? c.agency).Select(l => new CheckLevel { key = l.key, value = l.value }).ToList(),
                pairs = (s?.pairs ?? c.pairs).Select(l => new CheckLevel { key = PairKey(l.key, SliceId), value = l.value }).ToList()
            };
            foreach (var rosterHero in c.roster)
            {
                var h = s?.heroes.Find(hero => hero.id == rosterHero.id) ?? rosterHero;
                state.heroes.Add(new HeroState
                {
                    id = SliceId(h.id), level = h.level, xp = h.xp, fatigue = h.fatigue, stress = h.stress,
                    injured = h.Injured, statuses = h.statuses.ToList(), perks = h.perks.ToList()
                });
            }
            if (displayedShift != null)
            {
                foreach (var m in displayedShift.missions.Where(m => !string.IsNullOrEmpty(m.sliceDefinitionId)))
                    state.missions.Add(new MissionState
                    {
                        id = m.config.id, definitionId = m.sliceDefinitionId, x = m.mapX, y = m.mapY,
                        clue = !string.IsNullOrEmpty(m.config.intelTarget), remaining = (float)m.remaining,
                        dispatched = m.sliceDispatched, resolved = m.state == "SUCCESS" || m.state == "FAILED" || m.state == "IGNORED",
                        success = m.successful && !m.slicePartial, partial = m.slicePartial,
                        result = m.sliceResult, outcome = m.sliceOutcome, cashEarned = m.cashEarned,
                        reputationEarned = m.reputationEarned, squad = m.squad.Select(SliceId).ToList()
                    });
            }
            foreach (var r in c.reports)
                state.reports.Add(new ShiftReport
                {
                    day = r.day, completed = r.shift.successes, partials = r.shift.partials, failed = r.shift.failures - r.missed,
                    missed = r.missed, clues = r.clues, cash = r.income, reputation = r.reputationEarned,
                    results = r.resultLines?.ToList() ?? new List<string>()
                });
            return state;
        }
    }
}
