using System;
using CapeOps.Game;

namespace CapeOps.UI
{
    public sealed partial class CapeOpsBootstrap
    {
        int agencyPage;

        void ShowAgencyUpgrades()
        {
            if (gameSave.hasShift || gameSave.reportPending) { ShowAgency(); return; }
            PlayableView("upgrades", "АГЕНТСТВО · $" + Campaign.cash, "Улучшения");
            int hq = Rules.HQ(Campaign), hqPrice = Rules.HQPrice(Campaign);
            Label("Штаб · ур. " + hq + "/5", root, 17, Paper, V(.07f,.74f), V(.60f,.81f));
            Button(hqPrice == 0 ? "МАКСИМУМ" : "$" + hqPrice, root, V(.63f,.74f), V(.93f,.81f), Amber, Bg,
                () => ApplyAgencyUpgrade(() => Agency.UpgradeHQ(Campaign)), 13).interactable = hqPrice > 0 && Campaign.cash >= hqPrice;

            int capacityPrice = Campaign.capacity == 6 ? 1000 : 2000;
            bool canExpand = Campaign.capacity < 15 && Campaign.capacity < Rules.Capacity(Campaign);
            Label("Мест: " + Campaign.roster.Count + "/" + Campaign.capacity + "\n" +
                (Campaign.capacity >= 15 ? "Максимальная вместимость" : canExpand ? "Расширение до " + Math.Min(15, Campaign.capacity + 3) : "Сначала улучшите штаб"),
                root, 13, Paper, V(.07f,.65f), V(.60f,.72f));
            Button(Campaign.capacity >= 15 ? "МАКСИМУМ" : "$" + capacityPrice, root, V(.63f,.65f), V(.93f,.72f), Panel, Cyan,
                () => ApplyAgencyUpgrade(() => Agency.Expand(Campaign)), 13).interactable = canExpand && Campaign.cash >= capacityPrice;

            for (int row = 0; row < 3; row++)
            {
                int i = agencyPage * 3 + row;
                string key = Agency.Keys[i];
                int level = Rules.Level(Campaign.agency, key);
                int required = Rules.RequiredHQ(key, level + 1);
                int price = level >= 3 ? 0 : new[] { 100, 250, 500 }[level];
                float y = .51f - row * .14f;
                Label(Agency.Names[i] + " · " + level + "/3\n" +
                    (level >= 3 ? "Максимальный уровень" : "Нужен штаб ур. " + required) + "\n" +
                    DepartmentEffect(key, level >= 3 ? level : level + 1),
                    root, 12, Paper, V(.07f,y), V(.67f,y+.12f));
                Button(level >= 3 ? "МАКСИМУМ" : "$" + price, root, V(.70f,y+.025f), V(.93f,y+.095f), Panel, Cyan,
                    () => ApplyAgencyUpgrade(() => Agency.Upgrade(Campaign,key)), 12).interactable =
                    level < 3 && hq >= required && Campaign.cash >= price;
            }
            Button("◀", root, V(.07f,.17f), V(.27f,.22f), Panel, Paper,
                () => { agencyPage = 0; ShowAgencyUpgrades(); }, 14).interactable = agencyPage > 0;
            Label((agencyPage + 1) + " / 2 · эффект следующего уровня", root, 11, Muted, V(.29f,.17f), V(.71f,.22f));
            Button("▶", root, V(.73f,.17f), V(.93f,.22f), Panel, Paper,
                () => { agencyPage = 1; ShowAgencyUpgrades(); }, 14).interactable = agencyPage < 1;
            Label("АПТЕЧКИ · " + Campaign.medkits + "/3 · лечение в команде", root, 11, Paper, V(.07f,.105f), V(.59f,.16f));
            Button("КУПИТЬ · $" + Rules.MedicinePrice(Campaign), root, V(.61f,.105f), V(.93f,.16f), Panel, Cyan,
                () => ApplyAgencyUpgrade(() => Agency.BuyMedicine(Campaign)), 11).interactable =
                !gameSave.hasShift && Campaign.medkits < 3 && Campaign.cash >= Rules.MedicinePrice(Campaign);
            AgencyBack();
            Persist();
        }

        static string DepartmentEffect(string key, int level)
        {
            switch (key)
            {
                case "training": return "+" + (level * .5).ToString("0.#") + " к Силе и Стойкости каждого героя";
                case "tech": return "+" + level + " к Интеллекту каждого героя";
                case "media": return "+" + level + " к Харизме · +" + level * 20 + "% оплаты вызовов";
                case "helicopters": return "+" + (level * .5).ToString("0.#") + " к Ловкости · путь короче на " + (5 + level * 10) + "%";
                case "negotiator": return "+" + level + " к скрытой проверке · штраф городу меньше на " + (15 + level * 10) + "%";
                default: return "−" + level * 2 + " усталости за этап · отдых быстрее на " + level * 10 + "%";
            }
        }

        void ApplyAgencyUpgrade(Func<string> upgrade)
        {
            string error = upgrade();
            Persist();
            ShowAgencyUpgrades();
            Feedback(error);
        }
    }
}
