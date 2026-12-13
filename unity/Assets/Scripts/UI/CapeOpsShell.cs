using System.Collections;
using UnityEngine;
using UnityEngine.UI;

namespace CapeOps.UI
{
    public static class CapeOpsStyle
    {
        public static readonly Color Failure = new Color32(239, 68, 68, 255);
        public static readonly Color Success = new Color32(16, 185, 129, 255);
        public static readonly Color Reward = new Color32(245, 158, 11, 255);
        public static readonly Color ActiveZone = new Color32(56, 189, 248, 255);
        public const int SmallLabel = 12, StatusLabel = 14, CardPadding = 10;
    }

    public sealed partial class CapeOpsBootstrap
    {
        void RebuildShell()
        {
            if (shell == null) return;
            for (int i = shell.childCount - 1; i >= 0; i--)
            {
                var child = shell.GetChild(i).gameObject;
                child.SetActive(false); Destroy(child);
            }
            var hud = ImagePanel("Resource HUD", shell, Panel, V(0,.92f), Vector2.one).rectTransform;
            Label(UiLocale.Language == "en" ? "● MONEY" : "● ДЕНЬГИ", hud, 12, Amber, V(.04f,.55f), V(.48f,.95f));
            Label(UiLocale.Language == "en" ? "★ REPUTATION" : "★ РЕПУТАЦИЯ", hud, 12, Paper, V(.53f,.55f), V(.97f,.95f));
            cashHud = Label("", hud, 18, Paper, V(.04f,.05f), V(.48f,.55f));
            reputationHud = Label("", hud, 18, Paper, V(.53f,.05f), V(.97f,.55f));
            var tabs = ImagePanel("Bottom tabs", shell, Panel, Vector2.zero, V(1,.085f)).rectTransform;
            var active = view == "upgrades" ? 0 : view == "team" || view == "market" ? 2 : 1;
            var names = UiLocale.Language == "en" ? new[] { "AGENCY", "GAME", "TEAM" } : new[] { "АГЕНТСТВО", "ИГРА", "КОМАНДА" };
            for (int i = 0; i < 3; i++)
            {
                int tab = i;
                var button = Button(names[i], tabs, V(i/3f,0), V((i+1)/3f,1), Panel, active == i ? Amber : Paper, () => NavigateTab(tab), 14);
                // Keep modal decisions and pending dice/report flow intact.
                button.interactable = !modal && view != "dice" && view != "report" && view != "bossReport";
                if (active == i) ImagePanel("Active amber underline", button.transform, Amber, V(.12f,.06f), V(.88f,.11f)).raycastTarget = false;
            }
            RefreshHud();
        }
        void NavigateTab(int tab)
        {
            if (modal || view == "dice" || gameSave == null) return;
            if (tab == 0) ShowAgencyUpgrades();
            else if (tab == 2) ShowRoster();
            else ShowAgency();
        }
        void RefreshHud()
        {
            if (cashHud == null || reputationHud == null) return;
            cashHud.text = (gameSave != null ? Campaign.cash : state.cash).ToString("N0");
            reputationHud.text = (gameSave != null ? Campaign.reputation : state.reputation).ToString("N0");
            // Modal overlays are contained in the content area, so lock the outer tabs too.
            foreach (var button in shell.GetComponentsInChildren<Button>())
                button.interactable = !modal && view != "dice" && view != "report" && view != "bossReport";
        }
        IEnumerator SlideUp(RectTransform panel)
        {
            var destination = panel.anchoredPosition;
            for (float elapsed = 0; elapsed < .2f; elapsed += Time.unscaledDeltaTime)
            {
                if (panel == null) yield break;
                float t = Mathf.Clamp01(elapsed / .2f);
                panel.anchoredPosition = destination + Vector2.down * (48 * (1-t) * (1-t));
                yield return null;
            }
            if (panel != null) panel.anchoredPosition = destination;
        }
    }
}
