using System;
using System.Collections.Generic;
using System.Linq;

namespace CapeOps.Core
{
    [Serializable] public sealed class CheckHero
    {
        public string id, temperament, rarity, powerTag;
        public double[] stats = new double[5];
        public string[] perks = Array.Empty<string>(), statuses = Array.Empty<string>();
        public int fatigue, stress;
    }
    [Serializable] public sealed class CheckPower
    {
        public double mightBonus, intellectBonus, shadowBonus, successFloor;
        public string substituteMightHero;
    }
    [Serializable] public sealed class CheckBoss
    {
        public double[] penalties = new double[5];
        public string[] weaknesses = Array.Empty<string>(), immuneTags = Array.Empty<string>();
    }
    [Serializable] public sealed class CheckMission
    {
        public string id, tier = "D";
        public int critical;
        public bool hasBoss;
        public double[] requirements = new double[5], weights = { .4, .15, .15, .15, .15 };
        public string[] conditions = Array.Empty<string>();
        public CheckPower powers = new CheckPower();
        public CheckBoss boss;
    }
    [Serializable] public sealed class CheckLevel { public string key; public int value; }
    [Serializable] public sealed class CheckContext
    {
        public string hq = "standard";
        public bool dilemmaFailed, endless;
        public int day = 1;
        public CheckLevel[] agency = Array.Empty<CheckLevel>(), pairs = Array.Empty<CheckLevel>();
        public int Level(string key) => Math.Clamp(agency.FirstOrDefault(x => x.key == key)?.value ?? 0, 0, 3);
    }
    public enum DiceOutcome { CRITICAL_SUCCESS, SUCCESS, PARTIAL_SUCCESS, FAILURE, CRITICAL_FAILURE }
    public sealed class DiceForecast
    {
        public double[] team;
        public int modifier, dc, advantage;
        public bool guaranteed;
        public int Needed => Math.Clamp(dc - modifier, 2, 20);
        public double Probability => guaranteed ? 1 : DiceMath.Probability(modifier, dc, advantage);
        public int Percent => (int)Math.Floor(Probability * 100 + 1e-9);
    }
    // Port of Android DiceMath.forecast and RadarMath.effective(diceRules=true).
    // Double precision and floor(x+.5) preserve Kotlin roundToInt, including negative ties.
    public static class DiceMath
    {
        public const int HighFatigue = 60;
        public static int Round(double value) => (int)Math.Floor(value + .5);
        static bool Has(string[] values, string value) => values != null && values.Contains(value);
        public static bool Suppressed(CheckHero[] squad, CheckBoss boss) => boss != null && squad.Any(h =>
            Has(boss.weaknesses, h.powerTag) || (h.rarity == "LEGENDARY" && (h.powerTag == "CHRONO" || h.powerTag == "PHOTON_SHIELD")));
        static double AgencyStat(CheckContext context, int axis)
        {
            switch (axis)
            {
                case 0: case 4: return .5 * context.Level("training");
                case 1: return .5 * context.Level("helicopters");
                case 2: return context.Level("tech");
                default: return context.Level("media");
            }
        }
        public static double[][] Effective(CheckHero[] squad, CheckMission mission, CheckContext context, bool diceRules = true)
        {
            var suppressed = Suppressed(squad, mission.boss);
            var skeptics = squad.Count(h => h.temperament == "SKEPTIC");
            var aura = diceRules ? 0 : squad.Length>=2 && squad.Any(h=>h.id=="aegis_prime") ? 1.5 : squad.Length>=3 && squad.Any(h=>h.temperament=="TEAM_PLAYER") ? 1 : 0;
            var conflict = !squad.Any(h=>h.id=="paladin_lux") && squad.Any(h=>h.temperament=="SKEPTIC") && squad.Any(h=>h.temperament=="BERSERKER");
            return squad.Select(h => Enumerable.Range(0, 5).Select(axis =>
            {
                var value = h.stats[axis] + AgencyStat(context, axis) + aura;
                if (h.id == "volt_runner" && Has(mission.conditions,"WET_SURFACE") && axis == 1) value -= 3;
                else if (h.id == "paladin_lux" && (Has(mission.conditions,"STORM") || Has(mission.conditions,"ELECTRIC_FIELD")) && axis == 1) value -= 4;
                else if (h.id == "siren_nova" && axis == 2 && !Has(mission.conditions,"LEAD")) value += 2;
                else if (h.id == "wraith_zero" && Has(mission.conditions,"SUPERHUMANS") && axis == 0) value -= 4;
                else if ((h.id == "arachnid_stealth" || h.id == "whisper") && Has(mission.conditions,"STEALTH") && axis == 1) value += 2;
                if ((context.hq == "tech" && axis == 2) || (context.hq == "media" && axis == 3)) value++;
                if (!diceRules && Has(h.perks,"perk_telepathy") && axis == 3) value += 2;
                if (!diceRules && h.temperament=="LONER") value += squad.Length==1 ? 2.5 : -(squad.Length-1);
                if (!diceRules && conflict && (h.temperament=="SKEPTIC" || h.temperament=="BERSERKER") && !Has(h.perks,"perk_stress_proof")) value-=1.5;
                if (Has(h.perks,"perk_static_shield")) value += axis == 4 ? 1.5 : axis == 0 ? 1 : 0;
                if (Has(h.perks,"perk_team_haste") && axis == 1) value += 1.5;
                if (Has(h.perks,"perk_solo_surge") && squad.Length == 1) value += 1.5;
                if (Has(h.perks,"perk_tactical_genius") && axis == 2) value += 2;
                if (Has(h.statuses,"FATIGUED")) value -= 1.5;
                if (Has(h.statuses,"INJURED") && (axis == 0 || axis == 1)) value -= 2.5;
                if (Has(h.statuses,"STRESSED") && (axis == 2 || axis == 3)) value -= 2;
                if (h.temperament == "BERSERKER" && Has(h.statuses,"INJURED") && (axis == 0 || axis == 4)) value += 2;
                if (h.temperament == "SKEPTIC" && axis == 2 && skeptics >= 2) value += 1.5;
                if (mission.boss != null && !suppressed && !Has(mission.boss.immuneTags,h.powerTag)) value += mission.boss.penalties[axis];
                return Math.Max(0, value);
            }).ToArray()).ToArray();
        }
        public static DiceOutcome Outcome(int face, int modifier, int dc)
        {
            if (face < 1 || face > 20) throw new ArgumentOutOfRangeException(nameof(face));
            var margin = face + modifier - dc;
            if (face == 1) return DiceOutcome.CRITICAL_FAILURE;
            if (face == 20 || margin >= 5) return DiceOutcome.CRITICAL_SUCCESS;
            if (margin >= 0) return DiceOutcome.SUCCESS;
            return margin >= -2 ? DiceOutcome.PARTIAL_SUCCESS : DiceOutcome.FAILURE;
        }
        public static bool Win(DiceOutcome outcome) => outcome == DiceOutcome.SUCCESS || outcome == DiceOutcome.CRITICAL_SUCCESS;
        public static double Probability(int modifier, int dc, int advantage)
        {
            int wins = 0;
            for (int first = 1; first <= 20; first++)
            {
                if (advantage == 0) { if (Win(Outcome(first,modifier,dc))) wins++; }
                else for (int second = 1; second <= 20; second++)
                    if (Win(Outcome(advantage > 0 ? Math.Max(first,second) : Math.Min(first,second),modifier,dc))) wins++;
            }
            return wins / (advantage == 0 ? 20.0 : 400.0);
        }
        public static DiceForecast Forecast(CheckHero[] squad, CheckMission mission, CheckContext context = null)
        {
            if (squad.Length == 0) throw new ArgumentException("A forecast needs a non-empty squad.");
            context = context ?? new CheckContext();
            var effective = Effective(squad, mission, context);
            var substituteIndex = Array.FindIndex(squad, h => h.id == mission.powers.substituteMightHero);
            var team = new double[5];
            for (var axis = 0; axis < 5; axis++)
            {
                var value = effective.Max(v => v[axis]) + (axis == 0 ? mission.powers.mightBonus : axis == 2 ? mission.powers.intellectBonus : 0);
                if (substituteIndex >= 0 && value < mission.requirements[axis]) value = Math.Max(value,effective[substituteIndex][0]);
                team[axis] = Math.Clamp(value,0,10);
            }
            double weighted = 0, required = 0;
            for (var axis = 0; axis < 5; axis++) { weighted += team[axis] * mission.weights[axis]; required += mission.requirements[axis] * mission.weights[axis]; }
            var criticalGap = Math.Max(0,mission.requirements[mission.critical] - team[mission.critical]);
            var stats = Math.Clamp(Round(2*(weighted-required)-criticalGap),-8,8);
            var size = squad.Length >= 3 && squad.Length <= 5 ? squad.Length-2 : 0;
            double synergy = 0;
            for (var i=0;i<squad.Length;i++) for(var j=i+1;j<squad.Length;j++)
            {
                var key = string.CompareOrdinal(squad[i].id,squad[j].id) < 0 ? squad[i].id+"|"+squad[j].id : squad[j].id+"|"+squad[i].id;
                var wins = context.pairs.FirstOrDefault(p => p.key == key)?.value ?? 0;
                synergy = Math.Max(synergy,wins >= 7 ? 1.5 : wins >= 4 ? 1 : wins >= 2 ? .5 : 0);
            }
            var leader = squad.Length >= 3 && squad.Any(h => h.temperament == "TEAM_PLAYER") ? 1 : 0;
            var telepathy = mission.critical == 3 && squad.Any(h => Has(h.perks,"perk_telepathy")) ? 2 : 0;
            var stress = squad.Max(h => Math.Clamp(Math.Max(h.stress,Has(h.statuses,"STRESSED") ? 1 : 0),0,3));
            var fatigue = (int)Math.Floor(squad.Average(h => h.fatigue)/25);
            var boss = Suppressed(squad,mission.boss) ? 2 : 0;
            var power = mission.powers.successFloor > 0 ? 4 : mission.powers.shadowBonus > 0 ? 3 : 0;
            var modifier = Math.Clamp(Round(stats+size+leader+telepathy-stress-fatigue+boss+power+(synergy >= 1.5 ? 0 : synergy)+context.Level("negotiator")),-10,12);
            var advantage = synergy >= 1.5 || squad.Any(h => h.temperament == "LONER") ||
                (squad.Length >= 3 && squad.Any(h => Has(h.perks,"perk_inspiring"))) || mission.powers.successFloor > 0 ||
                (Has(mission.conditions,"STEALTH") && squad.Any(h => h.id == "arachnid_stealth" || h.id == "whisper"));
            var conflict = !squad.Any(h => h.id == "paladin_lux") && squad.Any(h => h.temperament == "BERSERKER") && squad.Any(h => h.temperament == "SKEPTIC");
            var deficit = mission.requirements[mission.critical] > 0 && team[mission.critical]/mission.requirements[mission.critical] < .5;
            var disadvantage = deficit || conflict || stress >= 2 || context.dilemmaFailed || squad.Any(h => h.fatigue >= 80);
            var tiers = new Dictionary<string,int>{{"D",9},{"C",11},{"B",14},{"A",17},{"S",20}};
            var dc = (tiers.TryGetValue(mission.tier,out var threshold) ? threshold : 11) + (context.endless ? (int)Math.Floor((context.day-1)*.25) : 0);
            var automatic = !squad.Any(h => h.fatigue >= HighFatigue) && Enumerable.Range(0,5).All(a => team[a]+1e-9 >= mission.requirements[a]);
            if (mission.id == "tutorial_02") return new DiceForecast {team=team, modifier=0, dc=7, advantage=0, guaranteed=false};
            return new DiceForecast {team=team,modifier=modifier,dc=dc,advantage=advantage == disadvantage ? 0 : advantage ? 1 : -1,guaranteed=automatic};
        }
    }
}
