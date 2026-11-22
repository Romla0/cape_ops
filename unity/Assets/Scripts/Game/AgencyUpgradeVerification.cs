#if UNITY_EDITOR
using System;
using UnityEngine;

namespace CapeOps.Game
{
    public static class AgencyUpgradeVerification
    {
        static void Require(bool condition, string message)
        {
            if (!condition) throw new InvalidOperationException(message);
        }

        static void RejectWithoutChange(Campaign c, Func<string> action, string message)
        {
            string before = JsonUtility.ToJson(c);
            Require(action() != null, message + ": expected rejection");
            Require(JsonUtility.ToJson(c) == before, message + ": campaign changed");
        }

        public static void Run()
        {
            try
            {
                var c = new Campaign();
                RejectWithoutChange(c, () => Agency.UpgradeHQ(c), "Unaffordable HQ");
                RejectWithoutChange(c, () => Agency.Expand(c), "HQ capacity gate");
                RejectWithoutChange(c, () => Agency.Upgrade(c, "unknown"), "Unknown department");
                int[][] gates = { new[] { 1, 2, 4 }, new[] { 2, 3, 5 }, new[] { 2, 3, 5 },
                    new[] { 3, 4, 5 }, new[] { 4, 5, 5 }, new[] { 1, 2, 4 } };
                int department = 0;
                foreach (string key in Agency.Keys)
                {
                    for (int level = 1; level <= 3; level++)
                    {
                        int required = gates[department][level-1];
                        Require(Rules.RequiredHQ(key, level) == required, key + " Android HQ prerequisite");
                        if (required > 1)
                        {
                            c.headquartersLevel = required - 1;
                            c.cash = 10000;
                            int inferred = level > 1 ? gates[department][level-2] : 1;
                            Require(Rules.HQ(c) == Math.Max(required - 1, inferred), key + " Android effective HQ");
                            if (inferred < required)
                                RejectWithoutChange(c, () => Agency.Upgrade(c,key), key + " HQ gate");
                            else
                            {
                                // Android infers HQ 5 from negotiator II, allowing III even when stored HQ is 4.
                                var probe = JsonUtility.FromJson<Campaign>(JsonUtility.ToJson(c));
                                Require(Agency.Upgrade(probe,key) == null && Rules.Level(probe.agency,key) == level &&
                                    probe.cash == 10000 - new[] { 100, 250, 500 }[level-1], key + " inferred HQ purchase");
                            }
                        }
                        c.headquartersLevel = required;
                        int price = new[] { 100, 250, 500 }[level-1];
                        c.cash = price-1;
                        RejectWithoutChange(c, () => Agency.Upgrade(c,key), key + " cash gate");
                        c.cash = price;
                        Require(Agency.Upgrade(c,key) == null && c.cash == 0 && Rules.Level(c.agency,key) == level,
                            key + " price/level");
                    }
                    RejectWithoutChange(c, () => Agency.Upgrade(c,key), key + " cap");
                    // Isolate the next department's HQ prerequisite from legacy HQ inference.
                    c.agency.Clear();
                    department++;
                }

                c = new Campaign();
                int[] hqPrices = { 300, 700, 1400, 2400 };
                for (int level = 2; level <= 5; level++)
                {
                    c.cash = hqPrices[level-2]-1;
                    RejectWithoutChange(c, () => Agency.UpgradeHQ(c), "HQ cash gate");
                    c.cash = hqPrices[level-2];
                    Require(Agency.UpgradeHQ(c) == null && c.cash == 0 && Rules.HQ(c) == level, "HQ price/level");
                    if (level <= 4)
                    {
                        int price = level == 2 ? 1000 : 2000;
                        c.cash = price-1;
                        RejectWithoutChange(c, () => Agency.Expand(c), "Expansion cash gate");
                        c.cash = price;
                        Require(Agency.Expand(c) == null && c.cash == 0 && c.capacity == 3 * level + 3, "Expansion price/capacity");
                        RejectWithoutChange(c, () => Agency.Expand(c), "Expansion HQ gate/cap");
                    }
                }
                RejectWithoutChange(c, () => Agency.UpgradeHQ(c), "HQ cap");
                c.cash = 10000;
                foreach (string key in Agency.Keys)
                    for (int level = 0; level < 3; level++) Require(Agency.Upgrade(c,key) == null, "Department upgrade");
                var restored = JsonUtility.FromJson<Campaign>(JsonUtility.ToJson(c));
                Require(restored.cash == c.cash && Rules.HQ(restored) == 5 && restored.capacity == 15, "HQ/capacity serialization");
                foreach (string key in Agency.Keys) Require(Rules.Level(restored.agency,key) == 3, "Department serialization");
                var legacy = new Campaign { capacity = 12, cash = 1400 };
                Require(Rules.HQ(legacy) == 3 && Agency.UpgradeHQ(legacy) == null &&
                    Rules.HQ(legacy) == 4 && legacy.cash == 0, "Legacy capacity HQ inference");
                legacy = new Campaign();
                legacy.agency.Add(new Level { key = "tech", value = 3 });
                Require(Rules.HQ(legacy) == 5 && Rules.Capacity(legacy) == 15, "Legacy department HQ inference");
                Debug.Log("Stage 5.a PASS: HQ, capacity, six departments, prices, gates, caps, serialization");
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
