using System;
using System.Linq;
using CapeOps.Game;
using CapeOpsData = CapeOps.Core.CapeOpsData;
using UnityEngine;

namespace CapeOps.UI
{
    public sealed partial class CapeOpsBootstrap
    {
        GameSave gameSave;
        int rosterPage, marketPage;
        Campaign Campaign => gameSave.campaign;
        void ResumePlayable()
        {
            Agency.NormalizeMedicine(Campaign);
            if (gameSave.hasShift) { PlayablePath.Complete(gameSave); Persist(); ShowPlayableShift(); }
            else if (gameSave.reportPending) ShowPlayableReport();
            else if (gameSave.screen == "archive") ShowArchive();
            else if (gameSave.screen == "team") ShowRoster();
            else if (gameSave.screen == "districts") ShowDistricts();
            else if (gameSave.screen == "intel") ShowBossIntel();
            else if (gameSave.screen == "upgrades") ShowAgencyUpgrades();
            else ShowAgency();
        }
        void PlayableView(string screen, string eyebrow, string title)
        {
            Clear(screen);
            // Preserve the report kind across Clear and persistence.
            if (!gameSave.reportPending) gameSave.screen = screen;
            Heading(eyebrow, title);
        }
        void Feedback(string text)
        {
            if (!string.IsNullOrEmpty(text)) Label(text, root, 12, Amber, V(.07f,.105f), V(.93f,.16f));
        }
        void AgencyBack() => Button("В АГЕНТСТВО", root, V(.07f,.025f), V(.93f,.09f), Panel, Paper, ShowAgency, 15);
        void ChangeLanguage()
        {
            UiLocale.Set(UiLocale.Language=="ru"?"en":"ru");
            gameSave.language=UiLocale.Language;
            PlayerPrefs.SetString("language",UiLocale.Language);PlayerPrefs.Save();
            Persist();ShowAgency();
        }
        void ShowAgency()
        {
            if (gameSave.hasShift) { ShowPlayableShift(); return; }
            if (gameSave.reportPending) { ShowPlayableReport(); return; }
            DemoRules.PrepareDay(Campaign);
            if(Campaign.demoCompleted){ShowDemoEnd();return;}
            PlayableView("home", "ДИСПЕТЧЕРСКАЯ СЛУЖБА", Campaign.isDemo?"CAPE / OPS · DEMO":"CAPE / OPS");
            if(!Campaign.isDemo && Campaign.day==1 && Campaign.reports.Count==0)Button("УЧЕБНАЯ ДЕМО-КАМПАНИЯ",root,V(.07f,.91f),V(.93f,.97f),Panel,Cyan,()=>{gameSave=new GameSave{campaign=DemoRules.Initial(PlayerPrefs.GetInt("tutorial_completed",0)==1)};Persist();ShowAgency();},12);
            if(Campaign.isDemo && Campaign.day==0)Button("ПРОПУСТИТЬ ОБУЧЕНИЕ",root,V(.07f,.91f),V(.93f,.97f),Panel,Cyan,()=>{DemoRules.Skip(gameSave);Persist();ShowAgency();},12);
            Button("RU / EN",root,V(.73f,.835f),V(.95f,.875f),Panel,Cyan,ChangeLanguage,11);
            var region = Rules.Current(Campaign);
            Art("Art/hq_level_1", root, V(.05f,.57f), V(.95f,.81f));
            Label("ДЕНЬ " + Campaign.day + " · $" + Campaign.cash + " · " + Campaign.reputation + " REP", root, 18, Cyan, V(.07f,.49f), V(.93f,.56f));
            Label(GameData.ZoneTitle(region) + "\nКоманда: " + Campaign.active.Count + (Campaign.isDemo?"/4":"/5") + (Campaign.isDemo?" · Смотритель Ноль: день 3":" · Босс: " + Rules.Required(Campaign,region) + " REP"), root, 15, Muted, V(.07f,.38f), V(.93f,.49f));
            Button("НАЧАТЬ СМЕНУ", root, V(.07f,.29f), V(.93f,.37f), Amber, Bg, () => BeginPlayable(false), 18);
            Button("КОМАНДА / НАЙМ", root, V(.07f,.20f), V(.54f,.27f), Panel, Paper, ShowRoster, 13);
            Button("РАЙОНЫ / БОСС", root, V(.57f,.20f), V(.93f,.27f), Panel, Cyan, ShowDistricts, 13);
            Button("УЛУЧШЕНИЯ АГЕНТСТВА", root, V(.07f,.11f), V(.93f,.18f), Panel, Cyan, ShowAgencyUpgrades, 13);
            if (Campaign.reports.Count > 0 || Campaign.bossHistory.Count > 0)
                Button("АРХИВ / ПОСЛЕДНИЙ ОТЧЁТ", root, V(.07f,.025f), V(.93f,.09f), Panel, Muted, ShowArchive, 13);
            Persist();
        }
        void ShowDemoEnd()
        {
            PlayableView("demo_end","ДЕМО ЗАВЕРШЕНО","Смотритель Ноль побеждён");
            Label("Спасибо за игру! Остальные районы доступны в полной кампании.",root,20,Cyan,V(.07f,.45f),V(.93f,.75f));
            Button("НОВАЯ ПОЛНАЯ КАМПАНИЯ",root,V(.07f,.10f),V(.93f,.19f),Amber,Bg,()=>{gameSave=GameSave.New();Persist();ShowAgency();},15);
            Persist();
        }
        void BeginPlayable(bool boss)
        {
            var error = PlayablePath.Begin(gameSave, boss);
            if (error != null) { Feedback(error); return; }
            accumulated = 0;
            Persist(); ShowPlayableShift();
        }
        void ShowRoster()
        {
            PlayableView("team", "АГЕНТСТВО · $" + Campaign.cash, "Команда " + Campaign.active.Count + (Campaign.isDemo?"/4":"/5"));
            rosterPage = Mathf.Clamp(rosterPage, 0, (Campaign.roster.Count - 1) / 4);
            var heroes = Campaign.roster.Skip(rosterPage * 4).Take(4).ToArray();
            for (int i = 0; i < heroes.Length; i++)
            {
                var h = heroes[i]; var y = .70f - i * .125f;
                Art(GameData.Portrait(h.id), root, V(.05f,y), V(.22f,y+.11f));
                Label(h.name + " · ур." + h.level + "\n" + (h.Injured ? "ТРАВМА" : Campaign.active.Contains(h.id) ? "В КОМАНДЕ" : "РЕЗЕРВ"), root, 13, Paper, V(.24f,y), V(.65f,y+.11f));
                Button(h.Injured ? "ЛЕЧИТЬ" : Campaign.active.Contains(h.id) ? "УБРАТЬ" : "В КОМАНДУ", root, V(.67f,y+.01f), V(.94f,y+.10f), Panel, Cyan, () =>
                {
                    var error = h.Injured ? Agency.Heal(Campaign,h.id) : Agency.ToggleActive(Campaign,h.id);
                    Persist(); ShowRoster(); Feedback(error);
                }, 11);
            }
            Button("◀", root, V(.07f,.245f), V(.23f,.30f), Panel, Paper, () => { rosterPage--; ShowRoster(); }, 14);
            Label((rosterPage+1) + " / " + ((Campaign.roster.Count+3)/4), root, 12, Muted, V(.25f,.245f), V(.48f,.30f));
            Button("▶", root, V(.49f,.245f), V(.65f,.30f), Panel, Paper, () => { rosterPage++; ShowRoster(); }, 14);
            Button("НАЙМ", root, V(.68f,.245f), V(.93f,.30f), Amber, Bg, ShowMarket, 13);
            Button(CapeOpsData.Hero("volt_runner").name, root, V(.07f,.17f), V(.48f,.23f), Panel, Cyan, () => ShowVideo("volt_runner",false), 12);
            Button(CapeOpsData.Hero("cyber_owl").name, root, V(.52f,.17f), V(.93f,.23f), Panel, Cyan, () => ShowVideo("cyber_owl",true), 12);
            Button("ДЕНЬ ВОССТАНОВЛЕНИЯ", root, V(.07f,.105f), V(.93f,.16f), Panel, Paper, () =>
            {
                var error=Agency.RecoveryDay(Campaign); Persist(); ShowRoster(); Feedback(error);
            },12);
            AgencyBack(); Persist();
        }
        void ShowMarket()
        {
            var error = Agency.Market(Campaign);
            PlayableView("market", "АГЕНТСТВО · $" + Campaign.cash, "Найм героев");
            marketPage = Mathf.Clamp(marketPage, 0, Math.Max(0,(Campaign.offers.Count-1)/3));
            var offers = Campaign.offers.Skip(marketPage*3).Take(3).ToArray();
            for (int i=0; i<offers.Length; i++)
            {
                var h = GameData.All.heroes.First(x=>x.id==offers[i]); var y=.64f-i*.15f;
                Art(GameData.Portrait(h.id),root,V(.05f,y),V(.24f,y+.13f));
                Label(h.name+"\n$"+h.hire+" · Зарплата $"+h.salary,root,14,Paper,V(.26f,y+.04f),V(.69f,y+.13f));
                Button("НАНЯТЬ",root,V(.71f,y+.02f),V(.94f,y+.12f),Amber,Bg,()=>
                {
                    var hireError=Agency.Hire(Campaign,h.id); Persist(); ShowMarket(); Feedback(hireError);
                },12);
            }
            Button("ОБНОВИТЬ · $100",root,V(.07f,.22f),V(.93f,.29f),Panel,Cyan,()=>
            {
                var marketError=Agency.Market(Campaign,true); Persist(); ShowMarket(); Feedback(marketError);
            },13);
            Button("К КОМАНДЕ",root,V(.07f,.025f),V(.93f,.09f),Panel,Paper,ShowRoster,15);
            Feedback(error); Persist();
        }
        void ShowDistricts()
        {
            PlayableView("districts", "ГОРОД · 9 РАЙОНОВ", "Районы");
            var current = Rules.Current(Campaign);
            for (int i = 0; i < GameData.All.bosses.Length; i++)
            {
                var region = i;
                var y = .735f - i * .068f;
                var status = Campaign.defeated[i] ? "ОСВОБОЖДЁН" : i == current ? "ТЕКУЩИЙ" : "ЗАКРЫТ";
                Button((i + 1) + ". " + GameData.ZoneTitle(i) + " · " + status,
                    root, V(.07f,y), V(.93f,y+.06f), Panel, i == current ? Cyan : Muted,
                    () => ShowDistrict(region), 12);
            }
            AgencyBack(); Persist();
        }
        void ShowDistrict(int region)
        {
            var boss = GameData.All.bosses[region];
            PlayableView("districts", GameData.ZoneTitle(region), boss.title);
            Art(GameData.DistrictArt(region), root, V(.05f,.46f), V(.95f,.81f));
            var status = Campaign.defeated[region] ? "Район освобождён" :
                region == Rules.Current(Campaign) ? "Текущий район" : "Сначала освободите предыдущие районы";
            Label(boss.villain.name + "\n" + status + "\nБосс: " + Rules.Required(Campaign,region) + " REP",
                root, 18, Paper, V(.07f,.26f), V(.93f,.45f));
            if (region == Rules.Current(Campaign) && !Campaign.defeated[region])
                Button("ДОСЬЕ / БОЙ", root, V(.07f,.17f), V(.93f,.24f), Panel, Cyan, ShowBossIntel, 15);
            Button("ВСЕ РАЙОНЫ", root, V(.07f,.09f), V(.93f,.16f), Panel, Paper, ShowDistricts, 15);
            AgencyBack(); Persist();
        }
        void ShowBossIntel()
        {
            var region=Rules.Current(Campaign); var boss=GameData.All.bosses[region];
            PlayableView("intel",GameData.ZoneTitle(region),boss.title);
            Art(GameData.DistrictArt(region),root,V(.05f,.49f),V(.95f,.81f));
            Label(boss.villain.name+"\nУлики: "+Campaign.bossIntel[region]+"/3",root,19,Cyan,V(.07f,.39f),V(.93f,.49f));
            Label(string.Join("\n",boss.clues.Take(Campaign.bossIntel[region])),root,13,Muted,V(.07f,.24f),V(.93f,.39f));
            var gate=GameEngine.BossGate(Campaign,region);
            Label(gate??"Отряд готов к штурму",root,14,Amber,V(.07f,.16f),V(.93f,.24f));
            Button("БОЙ С БОССОМ",root,V(.07f,.09f),V(.93f,.16f),Amber,Bg,()=>BeginPlayable(true),16).interactable=gate==null;
            Button("В АГЕНТСТВО",root,V(.07f,.015f),V(.93f,.075f),Panel,Paper,ShowAgency,15);
            Persist();
        }
        void UpdatePlayable()
        {
            if (suspended || view!="shift" || modal || !gameSave.hasShift) { accumulated=0; return; }
            var delta=Time.unscaledDeltaTime;
            if (float.IsNaN(delta) || float.IsInfinity(delta) || delta<=0) return;
            accumulated=Mathf.Min(8,accumulated+delta*2);
            if (accumulated<1) return;
            PlayablePath.Advance(gameSave,accumulated); accumulated=0;
            Persist(); ShowPlayableShift();
        }
        void ShowPlayableShift()
        {
            if (!gameSave.hasShift) { if(gameSave.reportPending) ShowPlayableReport(); else ShowAgency(); return; }
            var s=gameSave.shift;
            if (s.finished) { PlayablePath.Complete(gameSave); Persist(); ShowPlayableReport(); return; }
            if (!string.IsNullOrEmpty(s.assistantNotice)) { ShowNotice(); return; }
            if (s.hasDice) { ShowDice(); return; }
            if (!string.IsNullOrEmpty(s.pendingDilemma)) { ShowDilemma(); return; }
            PlayableView("shift", "ДЕНЬ "+s.day+" · ×2 · "+Math.Ceiling(Math.Max(0,s.duration-s.elapsed))+"с",s.isBossEncounter?"Бой с боссом":"Карта вызовов");
            var missions=s.missions.Where(m=>GameEngine.Visible(m,s)).ToArray();
            for (int i=0; i<missions.Length; i++)
            {
                var m=missions[i]; var y=.74f-i*.075f;
                Button(m.config.title+" · "+m.state+" · "+Math.Ceiling(m.remaining)+"с",root,V(.05f,y),V(.95f,y+.065f),Panel,m.config.intelTarget!=null?Amber:Paper,()=>OpenPlayableMission(m),12);
            }
            Label(string.Join(" · ",s.heroes.Select(h=>h.name+": "+h.deployment)),root,11,Cyan,V(.07f,.16f),V(.93f,.23f));
            var last=s.events.LastOrDefault(e=>e.type=="MISSION_SUCCEEDED" || e.type=="MISSION_FAILED" || e.hasDice);
            if(last!=null)Label(last.title+" · "+last.diceOutcome,root,12,Muted,V(.07f,.24f),V(.93f,.31f));
            Button("ОТДЫХ СВОБОДНЫХ ГЕРОЕВ",root,V(.07f,.095f),V(.93f,.15f),Panel,Cyan,()=>
            {
                foreach(var h in s.heroes.Where(h=>h.Ready && h.fatigue>0).ToArray())GameEngine.Rest(s,h.id);
                Persist(); ShowPlayableShift();
            },12);
            if(s.isDemo && s.day==0)Button("ПРОПУСТИТЬ ОБУЧЕНИЕ",root,V(.07f,.025f),V(.93f,.09f),Amber,Bg,()=>{DemoRules.Skip(gameSave);Persist();ShowAgency();},15);
            else Button(s.isBossEncounter?"ОТСТУПИТЬ":"ЗАВЕРШИТЬ ДЕНЬ",root,V(.07f,.025f),V(.93f,.09f),Amber,Bg,ConfirmPlayableEnd,15);
        }
        void OpenPlayableMission(Mission mission)
        {
            var s=gameSave.shift;
            PlayableView("mission",mission.state,mission.config.title);
            selected.Clear();
            Label(mission.config.briefing,root,14,Muted,V(.07f,.66f),V(.93f,.81f));
            Label("Мест: "+mission.config.maxSlots+" · $"+mission.config.cash+" · "+mission.config.reputation+" REP",root,14,Cyan,V(.07f,.59f),V(.93f,.66f));
            for(int i=0;i<s.heroes.Count;i++)
            {
                var h=s.heroes[i]; var y=.50f-i*.068f;
                var b=Button(h.name+" · "+h.fatigue+"% · "+h.deployment,root,V(.07f,y),V(.93f,y+.06f),Panel,Paper,()=>
                {
                    if(selected.Contains(h.id))selected.Remove(h.id);else selected.Add(h.id);
                    heroButtons[h.id].GetComponent<UnityEngine.UI.Image>().color=selected.Contains(h.id)?Cyan:Panel;
                    if(selected.Count==0) { advice.text="Выберите отряд"; return; }
                    var forecast=Rules.Forecast(s,mission,s.heroes.Where(x=>selected.Contains(x.id)));
                    advice.text=forecast.guaranteed?"Автоуспех":"d20 + "+forecast.modifier+" ≥ "+forecast.dc;
                },12);
                b.interactable=(mission.state=="WAITING" && h.Ready) || (mission.state=="STAGE2_WAIT" && mission.squad.Contains(h.id) && !h.Injured);
                heroButtons[h.id]=b;
            }
            advice=Label("Время остановлено",root,13,Muted,V(.07f,.125f),V(.93f,.18f));
            Button(mission.state=="STAGE2_WAIT"?"ПРОДОЛЖИТЬ ФАЗУ":"ОТПРАВИТЬ",root,V(.07f,.065f),V(.70f,.125f),Amber,Bg,()=>
            {
                var error=GameEngine.Dispatch(s,mission,selected); Persist();
                if(error!=null)advice.text=error;else ShowPlayableShift();
            },14).interactable=mission.state=="WAITING" || mission.state=="STAGE2_WAIT";
            Button("К КАРТЕ",root,V(.72f,.065f),V(.93f,.125f),Panel,Paper,ShowPlayableShift,11);
            if (Rules.Squad(s,mission).Any(h=>h.signature!=null))
                Button("СИГНАТУРНЫЕ СИЛЫ",root,V(.07f,.005f),V(.93f,.06f),Panel,Cyan,()=>ShowPowers(mission),12);
        }
        void ShowNotice()
        {
            PlayableView("notice","СООБЩЕНИЕ","Диспетчер");
            Label(gameSave.shift.assistantNotice,root,19,Paper,V(.07f,.3f),V(.93f,.8f));
            Button("ПРОДОЛЖИТЬ",root,V(.07f,.08f),V(.93f,.17f),Amber,Bg,()=>{gameSave.shift.assistantNotice=null;Persist();ShowPlayableShift();},16);
        }
        void ShowDilemma()
        {
            var s=gameSave.shift;var m=s.missions.First(x=>x.config.id==s.pendingDilemma);var dilemma=GameEngine.Dilemma(s,m);
            PlayableView("dilemma",m.config.title,dilemma.title);
            Label(dilemma.description,root,16,Muted,V(.07f,.56f),V(.93f,.80f));
            for(int i=0;i<dilemma.choices.Length;i++)
            {
                var index=i;var choice=dilemma.choices[i];var y=.46f-i*.105f;
                Button(choice.title,root,V(.07f,y),V(.93f,y+.09f),Panel,Paper,()=>{GameEngine.Choose(s,index);Persist();ShowPlayableShift();},14).interactable=!Rules.Locked(Rules.Squad(s,m),choice);
            }
            if (Rules.Squad(s,m).Any(h=>h.signature!=null))
                Button("СИГНАТУРНЫЕ СИЛЫ",root,V(.07f,.025f),V(.93f,.09f),Panel,Cyan,()=>ShowPowers(m),12);
        }
        void ShowDice()
        {
            var s=gameSave.shift;var dice=s.pendingDice;
            PlayableView("dice","ПРОВЕРКА",dice.automatic?"Автоуспех":"d20: "+dice.face);
            Label("d20 + "+dice.modifier+" ≥ "+dice.dc,root,26,Cyan,V(.07f,.45f),V(.93f,.65f));
            Button("ПРИНЯТЬ РЕЗУЛЬТАТ",root,V(.07f,.08f),V(.93f,.17f),Amber,Bg,()=>{GameEngine.ResolveDice(s);Persist();ShowPlayableShift();},16);
        }
        void ConfirmPlayableEnd()
        {
            modal=true;
            ImagePanel("Modal blocker",root,new Color(0,0,0,.8f),Vector2.zero,Vector2.one);
            Label("Завершить операцию?\nНезавершённые задания будут потеряны.",root,21,Paper,V(.07f,.4f),V(.93f,.7f));
            Button("ЗАВЕРШИТЬ",root,V(.07f,.26f),V(.93f,.35f),Amber,Bg,()=>
            {
                if(gameSave.shift.isBossEncounter)GameEngine.Retreat(gameSave.shift);else GameEngine.EndEarly(gameSave.shift);
                PlayablePath.Complete(gameSave);Persist();ShowPlayableReport();
            },16);
            Button("ПРОДОЛЖИТЬ",root,V(.07f,.14f),V(.93f,.23f),Panel,Paper,ShowPlayableShift,16);
        }
        void ShowPlayableReport()
        {
            var latestBoss=Campaign.bossHistory.LastOrDefault();
            bool boss=gameSave.reportPending ? gameSave.screen=="bossReport" :
                latestBoss!=null && (Campaign.reports.Count==0 || latestBoss.day>=Campaign.reports.Last().day);
            var report=Campaign.reports.LastOrDefault();
            var s=boss?Campaign.bossHistory.LastOrDefault():report?.shift;
            PlayableView("report","ОПЕРАЦИЯ ЗАВЕРШЕНА",boss?(s!=null && GameEngine.Won(s)?"Босс побеждён":"Итоги боя") : "Итоги дня");
            if(s!=null)
            {
                Label("День "+s.day+" · Успехи "+s.successes+" · Частично "+s.partials+" · Провалы "+s.failures+"\nБаланс $"+(boss?Campaign.cash:report.closingCash)+" · "+(boss?Campaign.reputation:report.closingReputation)+" REP",root,19,Cyan,V(.07f,.61f),V(.93f,.81f));
                Label(string.Join("\n",s.events.Where(e=>e.hasDice).TakeLast(6).Select(e=>e.title+" · "+e.diceOutcome)),root,13,Muted,V(.07f,.27f),V(.93f,.61f));
                Label("Район: "+GameData.All.bosses[Rules.Current(Campaign)].zone,root,17,Paper,V(.07f,.18f),V(.93f,.26f));
            }
            Button("ПРОДОЛЖИТЬ",root,V(.07f,.06f),V(.93f,.14f),Amber,Bg,()=>{PlayablePath.Continue(gameSave);Persist();ShowAgency();},18);
        }
    }
}
