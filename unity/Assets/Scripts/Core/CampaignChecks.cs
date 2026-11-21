using System;
using System.Linq;
using System.Collections.Generic;

namespace CapeOps.Core
{
    public static class CampaignChecks
    {
        public static CheckHero[] Heroes(CampaignState state, List<string> squad)
        {
            return squad.Select(id =>
            {
                var saved = state.heroes.Find(h => h.id == id);
                if (saved == null) throw new ArgumentException("Unknown hero: " + id);
                var hero = Canonical(id);
                hero.stats = CapeOpsData.Hero(id).stats.Select(x => (double)x).ToArray();
                hero.fatigue = saved.fatigue; hero.stress = saved.stress;
                hero.statuses = saved.statuses.Concat(saved.injured ? new[]{"INJURED"} : Array.Empty<string>()).Distinct().ToArray();
                hero.perks = hero.perks.Concat(saved.perks).Distinct().ToArray();
                return hero;
            }).ToArray();
        }
        public static CheckHero Canonical(string id)
        {
            switch (id)
            {
                case "volt_runner": return new CheckHero {id=id, rarity="COMMON", temperament="TEAM_PLAYER", powerTag="ELECTRIC", perks=new[]{"perk_speedster_travel"}};
                case "granite": return new CheckHero {id=id, rarity="COMMON", temperament="LONER", powerTag="SEISMIC", perks=new[]{"perk_invulnerable"}};
                case "whisper": return new CheckHero {id=id, rarity="COMMON", temperament="SKEPTIC", powerTag="SHADOW_VOID", perks=Array.Empty<string>()};
                case "blaze_fist": return new CheckHero {id=id, rarity="RARE", temperament="BERSERKER", powerTag="SOLAR_FIRE", perks=new[]{"perk_quick_recovery"}};
                case "cyber_owl": return new CheckHero {id=id, rarity="RARE", temperament="SKEPTIC", powerTag="CYBER_HACK", perks=new[]{"perk_tactical_genius"}};
                case "paladin_lux": return new CheckHero {id=id, rarity="LEGENDARY", temperament="TEAM_PLAYER", powerTag="PHOTON_SHIELD", perks=new[]{"perk_stress_proof"}};
                case "cryo_valkyrie": return new CheckHero {id=id, rarity="LEGENDARY", temperament="TEAM_PLAYER", powerTag="CRYO", perks=Array.Empty<string>()};
                case "wraith_zero": return new CheckHero {id=id, rarity="EPIC", temperament="LONER", powerTag="SHADOW_VOID", perks=new[]{"perk_solo_surge"}};
                case "titan_rex": return new CheckHero {id=id, rarity="LEGENDARY", temperament="BERSERKER", powerTag="GRAVITY", perks=new[]{"perk_invulnerable"}};
                case "siren_nova": return new CheckHero {id=id, rarity="EPIC", temperament="SKEPTIC", powerTag="PSIONIC", perks=Array.Empty<string>()};
                case "aegis_prime": return new CheckHero {id=id, rarity="MYTHIC", temperament="TEAM_PLAYER", powerTag="PHOTON_SHIELD", perks=new[]{"perk_team_haste"}};
                case "chronos_rex": return new CheckHero {id=id, rarity="MYTHIC", temperament="SKEPTIC", powerTag="CHRONO", perks=Array.Empty<string>()};
                case "arachnid_stealth": return new CheckHero {id=id, rarity="LEGENDARY", temperament="LONER", powerTag="SHADOW_VOID", perks=new[]{"perk_solo_surge"}};
                default: throw new ArgumentException("Unknown hero: " + id);
            }
        }
        public static CheckMission Mission(MissionState mission)
        {
            var definition = CapeOpsData.Mission(mission.definitionId);
            // The eight slice definitions remain separate from the Android mission catalog.
            var critical = definition.id == "rescue_cat" || definition.id == "buy_food" ? 1 : definition.id == "crossing" ? 3 : 2;
            var weights = Enumerable.Range(0,5).Select(a => a == critical ? .4 : .15).ToArray();
            return new CheckMission {id=definition.id, tier="D", critical=critical, weights=weights,
                requirements=definition.requirements.Select(x => (double)x).ToArray()};
        }
        public static CheckContext Context(CampaignState state) => new CheckContext
        {
            day=state.day, hq=state.hq, endless=state.endless,
            agency=state.agency.ToArray(), pairs=state.pairs.ToArray()
        };
        public static DiceForecast Forecast(CampaignState state, MissionState mission, List<string> squad) =>
            DiceMath.Forecast(Heroes(state,squad),Mission(mission),Context(state));
    }
}
