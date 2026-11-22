using System;
using System.Linq;
using CapeOps.Game;

namespace CapeOps.UI
{
    public sealed partial class CapeOpsBootstrap
    {
        int archivePage, journalPage;
        void ShowArchive()
        {
            PlayableView("archive", "АРХИВ КАМПАНИИ", "Закрытые смены");
            var reports = Campaign.reports.OrderByDescending(r => r.day).ToArray();
            archivePage = Math.Max(0, Math.Min(archivePage, (reports.Length - 1) / 5));
            Label("Последние 30 смен · суммы сохранены на дату отчёта", root, 12, Muted, V(.07f,.74f), V(.93f,.81f));
            if (reports.Length == 0) Label("Отчёты появятся после завершения смены.", root, 15, Paper, V(.07f,.5f), V(.93f,.7f));
            var page = reports.Skip(archivePage * 5).Take(5).ToArray();
            for (int i = 0; i < page.Length; i++)
            {
                var report = page[i]; var y = .62f - i * .095f;
                Button("ДЕНЬ " + report.day + " · " + report.shift?.mode + " · $" + report.closingCash + " · " + report.closingReputation + " REP", root, V(.07f,y), V(.93f,y+.08f), Panel, Cyan,
                    () => { journalPage = 0; ShowArchivedReport(report); }, 13);
            }
            Button("◀", root, V(.07f,.12f), V(.25f,.19f), Panel, Paper, () => { archivePage--; ShowArchive(); }, 14);
            Button("▶", root, V(.27f,.12f), V(.45f,.19f), Panel, Paper, () => { archivePage++; ShowArchive(); }, 14);
            Button("ПОСЛЕДНИЙ ОТЧЁТ", root, V(.47f,.12f), V(.93f,.19f), Panel, Paper, ShowPlayableReport, 12);
            AgencyBack(); Persist();
        }
        void ShowArchivedReport(Report report)
        {
            PlayableView("archive", "ДЕНЬ " + report.day + " · " + report.shift?.mode, "Отчёт и журнал");
            var s = report.shift;
            Label("Баланс $" + report.closingCash + " · " + report.closingReputation + " REP\nДоход $" + report.income + " · Зарплаты $" + report.payroll + " · Бонус $" + report.bonusCash +
                (s == null ? "" : "\nУспехи " + s.successes + " · Частично " + s.partials + " · Провалы " + Math.Max(0, s.failures - s.events.Count(e => e.type == "MISSION_IGNORED")) + " · Пропущено " + s.events.Count(e => e.type == "MISSION_IGNORED")), root, 14, Cyan, V(.07f,.62f), V(.93f,.81f));
            var roster = report.hasSnapshot ? report.roster : s?.heroes;
            Label("Состав: " + (roster == null ? "—" : string.Join(", ", roster.Select(h => h.name))), root, 12, Muted, V(.07f,.54f), V(.93f,.62f));
            var events = s?.events;
            journalPage = Math.Max(0, Math.Min(journalPage, Math.Max(0, ((events?.Count ?? 0) - 1) / 6)));
            Label(events == null ? "" : string.Join("\n", events.Skip(journalPage * 6).Take(6).Select(e => Math.Floor(e.at) + "с · " + e.type + " · " + e.title + " " + e.diceOutcome + " " + e.reason)), root, 12, Paper, V(.07f,.23f), V(.93f,.54f));
            Button("◀ ЖУРНАЛ", root, V(.07f,.13f), V(.48f,.21f), Panel, Paper, () => { journalPage--; ShowArchivedReport(report); }, 12);
            Button("ЖУРНАЛ ▶", root, V(.52f,.13f), V(.93f,.21f), Panel, Paper, () => { journalPage++; ShowArchivedReport(report); }, 12);
            Button("В АРХИВ", root, V(.07f,.025f), V(.93f,.09f), Panel, Paper, ShowArchive, 14);
        }
    }
}
