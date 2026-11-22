#if UNITY_EDITOR
using System;
using System.Collections.Generic;
using UnityEngine;

namespace CapeOps.Game
{
    public static class MedicineVerification
    {
        static void Require(bool condition, string message)
        {
            if (!condition) throw new InvalidOperationException("Stage 5.b FAIL: " + message);
        }

        static void Reject(Campaign c, Func<string> action, string message)
        {
            string before = JsonUtility.ToJson(c);
            Require(action() != null && JsonUtility.ToJson(c) == before, message);
        }

        public static void Run()
        {
            try
            {
                for (int hq = 1; hq <= 5; hq++)
                {
                    int price = hq == 5 ? 50 : 75;
                    var c = new Campaign { headquartersLevel = hq, cash = price - 1 };
                    Require(Rules.MedicinePrice(c) == price, "HQ price " + hq);
                    Reject(c, () => Agency.BuyMedicine(c), "Unaffordable purchase");
                    for (int stock = 1; stock <= 3; stock++)
                    {
                        c.cash = price;
                        Require(Agency.BuyMedicine(c) == null && c.cash == 0 && c.medkits == stock, "Purchase price/stock");
                    }
                    c.cash = 1000;
                    Reject(c, () => Agency.BuyMedicine(c), "Three-kit cap");
                    c.medkits = 6;
                    Agency.NormalizeMedicine(c);
                    Require(c.medkits == 3 && c.cash == 1000 + 3 * price, "Excess refund at current HQ price");
                    string normalized = JsonUtility.ToJson(c);
                    Agency.NormalizeMedicine(c);
                    Require(JsonUtility.ToJson(c) == normalized, "Normalization idempotence");
                    c.medkits = 2;
                    normalized = JsonUtility.ToJson(c);
                    Agency.NormalizeMedicine(c);
                    Require(JsonUtility.ToJson(c) == normalized, "Stock below cap unchanged");

                    var injured = new Hero { id = "patient", deployment = "RESTING", timer = 12.5,
                        fatigue = 70, stress = 2, xp = 123, level = 3, statPoints = 2, perkPoints = 1,
                        statuses = new List<string> { "INJURED", "STRESSED", "INSPIRED" } };
                    injured.stats.values[0] = 7;
                    injured.perks.Add("existing-perk");
                    var other = new Hero { id = "other", statuses = new List<string> { "INJURED" } };
                    c.roster.Add(injured); c.roster.Add(other); c.active.Add(injured.id);
                    string otherBefore = JsonUtility.ToJson(other);
                    c.cash = 0; c.medkits = 1;
                    Reject(c, () => Agency.Heal(c, "missing"), "Unknown hero unchanged");
                    var expected = GameData.Copy(injured);
                    expected.statuses.Remove("INJURED"); expected.deployment = "BENCHED"; expected.timer = 0;
                    Require(Agency.Heal(c, injured.id) == null && c.medkits == 0 && c.cash == 0, "Stock healing without cash");
                    Require(JsonUtility.ToJson(injured) == JsonUtility.ToJson(expected) &&
                        JsonUtility.ToJson(other) == otherBefore && c.active.Count == 1 && c.active[0] == injured.id,
                        "Healing preserves other statuses, stats, heroes and active team");
                    Reject(c, () => Agency.Heal(c, injured.id), "Healthy hero unchanged");
                    injured.Status("INJURED"); c.cash = price - 1;
                    Reject(c, () => Agency.Heal(c, injured.id), "Unaffordable auto-buy unchanged");
                    c.cash = price;
                    Require(Agency.Heal(c, injured.id) == null && c.cash == 0 && c.medkits == 0 && !injured.Injured,
                        "Auto-buy consumes exactly one kit");
                    c.medkits = 2;
                    var restored = GameData.Copy(c);
                    Require(JsonUtility.ToJson(restored) == JsonUtility.ToJson(c), "Medicine/healed hero serialization");
                }
                var legacy = new Campaign { cash = 50 };
                legacy.agency.Add(new Level { key = "tech", value = 3 });
                Require(Rules.MedicinePrice(legacy) == 50 && Agency.BuyMedicine(legacy) == null &&
                    legacy.cash == 0 && legacy.medkits == 1, "Effective legacy HQ discount");
                Debug.Log("Stage 5.b PASS: medicine prices, cap, purchases, healing, preservation, refunds, serialization");
                UnityEditor.EditorApplication.Exit(0);
            }
            catch (Exception error)
            {
                Debug.LogException(error);
                UnityEditor.EditorApplication.Exit(1);
            }
        }
    }
}
#endif
