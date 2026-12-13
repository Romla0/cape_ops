using System.Collections.Generic;
using CapeOps.Core;
using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;
using UnityEngine.Video;

namespace CapeOps.UI
{
    public sealed partial class CapeOpsBootstrap : MonoBehaviour
    {
        static readonly Color Bg = Hex("041f27"), Panel = Hex("073740"), Cyan = CapeOpsStyle.ActiveZone, Amber = CapeOpsStyle.Reward, Paper = Hex("f4e8ce"), Muted = Hex("b8aa8c");
        CampaignState state;
        RectTransform root, safeRoot, shell;
        Text cashHud, reputationHud;
        Font font;
        AudioSource music;
        VideoPlayer video;
        RenderTexture videoTexture;
        readonly Dictionary<string, Sprite> sprites = new Dictionary<string, Sprite>();
        readonly Dictionary<MissionState, Text> markers = new Dictionary<MissionState, Text>();
        readonly List<string> selected = new List<string>();
        readonly Dictionary<string, Button> heroButtons = new Dictionary<string, Button>();
        MissionState openedMission;
        Text clock, advice;
        string view;
        bool modal, suspended;
        float accumulated, saveTimer;
        Rect lastSafeArea;
        DistrictDefinition District => CapeOpsData.Districts[state.districtIndex];
        void Awake()
        {
            Application.targetFrameRate = 60;
            Screen.orientation = ScreenOrientation.Portrait;
            font = Resources.GetBuiltinResource<Font>("LegacyRuntime.ttf");
            gameSave = SaveSystem.LoadGame();
            state = SliceSaveAdapter.Project(gameSave);
            UiLocale.Set(PlayerPrefs.GetString("language",gameSave.language));
            gameSave.language=UiLocale.Language;
            new GameObject("EventSystem", typeof(EventSystem), typeof(StandaloneInputModule));
            var canvasObject = new GameObject("Runtime UI", typeof(Canvas), typeof(CanvasScaler), typeof(GraphicRaycaster));
            canvasObject.GetComponent<Canvas>().renderMode = RenderMode.ScreenSpaceOverlay;
            var scaler = canvasObject.GetComponent<CanvasScaler>();
            scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;
            scaler.referenceResolution = new Vector2(430, 932); scaler.matchWidthOrHeight = .5f;
            var background = ImagePanel("Screen background", canvasObject.transform, Bg, Vector2.zero, Vector2.one);
            background.raycastTarget = false;
            safeRoot = Rect("Safe area", canvasObject.transform, Vector2.zero, Vector2.one);
            root = Rect("Screen content", safeRoot, V(0,.085f), V(1,.92f));
            shell = Rect("Persistent shell", safeRoot, Vector2.zero, Vector2.one);
            ApplySafeArea();
            music = gameObject.AddComponent<AudioSource>();
            music.clip = Resources.Load<AudioClip>("Audio/priority_response"); music.loop = true; music.volume = .13f; music.playOnAwake = false;
            gameObject.AddComponent<AudioListener>();
            ResumePlayable();
        }
        void ApplySafeArea()
        {
            if (Screen.width == 0 || Screen.height == 0) return;
            lastSafeArea = Screen.safeArea;
            safeRoot.anchorMin = new Vector2(lastSafeArea.xMin / Screen.width, lastSafeArea.yMin / Screen.height);
            safeRoot.anchorMax = new Vector2(lastSafeArea.xMax / Screen.width, lastSafeArea.yMax / Screen.height);
        }
        void Update()
        {
            RefreshHud();
            if (Screen.safeArea != lastSafeArea) ApplySafeArea();
            if (gameSave != null) { UpdatePlayable(); return; }
            if (suspended || view != "shift" || modal || !state.shiftActive) return;
            accumulated += Time.unscaledDeltaTime * 2;
            if (accumulated < 1) return;
            var seconds = Mathf.Floor(accumulated); accumulated -= seconds;
            var changed = CampaignEngine.Tick(state, seconds, () => Random.Range(1, 21));
            saveTimer += seconds;
            if (changed || saveTimer >= 5) { Persist(); saveTimer = 0; }
            if (!state.shiftActive) { ShowReport(); return; }
            if (changed)
            {
                var result = state.missions.Find(m => m.resolved && m.dispatched && !shownResults.Contains(m.id));
                if (result != null) { shownResults.Add(result.id); ShowResult(result); } else ShowShift();
                return;
            }
            UpdateClock();
        }
        readonly HashSet<string> shownResults = new HashSet<string>();
        void OnApplicationPause(bool paused) { suspended = paused; Persist(); UpdateMusic(); }
        void OnApplicationFocus(bool focused) { suspended = !focused; Persist(); UpdateMusic(); }
        void OnApplicationQuit() => Persist();
        void Persist() { if (gameSave != null) SaveSystem.Save(gameSave); else if (state != null) SaveSystem.Save(state); }
        void UpdateMusic()
        {
            if (music == null) return;
            if (suspended || view == "home" || (gameSave != null && !gameSave.music)) music.Pause();
            else if (!music.isPlaying) { if (music.time > 0) music.UnPause(); else music.Play(); }
        }
        void Clear(string nextView)
        {
            view = nextView; modal = false; openedMission = null; selected.Clear(); heroButtons.Clear(); markers.Clear();
            if (video != null) { video.Stop(); Destroy(video); video = null; }
            if (videoTexture != null) { videoTexture.Release(); Destroy(videoTexture); videoTexture = null; }
            for (var i = root.childCount - 1; i >= 0; i--) { var child = root.GetChild(i).gameObject; child.SetActive(false); Destroy(child); }
            RebuildShell();
            UpdateMusic();
        }
        void Heading(string eyebrow, string title)
        {
            ImagePanel("Background", root, Bg, Vector2.zero, Vector2.one);
            Label(eyebrow, root, 12, Cyan, V(.07f,.91f), V(.93f,.96f));
            Label(title, root, 30, Paper, V(.07f,.83f), V(.93f,.91f), TextAnchor.MiddleLeft, FontStyle.Bold);
        }
        void ShowHome()
        {
            if (gameSave != null) { ShowAgency(); return; }
            Clear("home"); Heading("ДИСПЕТЧЕРСКАЯ СЛУЖБА", "CAPE / OPS");
            Art("Art/hq_level_1", root, V(.05f,.55f), V(.95f,.81f));
            Label("ДЕНЬ " + state.day + "   ·   $" + state.cash + "   ·   " + state.reputation + " REP", root, 18, Cyan, V(.07f,.48f), V(.93f,.55f));
            Label(District.name + "\nБосс: " + District.boss + " · Улики " + state.bossIntel + "/3", root, 15, Muted, V(.07f,.38f), V(.93f,.48f));
            Button("НАЧАТЬ СМЕНУ", root, V(.07f,.28f), V(.93f,.36f), Amber, Bg, () => { CampaignEngine.BeginShift(state); shownResults.Clear(); Persist(); ShowShift(); }, 20);
            Button("КОМАНДА", root, V(.07f,.18f), V(.48f,.25f), Panel, Paper, ShowTeam, 15);
            Button("ДОСЬЕ", root, V(.52f,.18f), V(.93f,.25f), Panel, Paper, ShowIntel, 15);
            if (state.reports.Count > 0) Button("ПОСЛЕДНИЙ ОТЧЁТ", root, V(.07f,.09f), V(.93f,.15f), Panel, Muted, ShowReport, 13);
            Label("Unity · первый этап переноса", root, 11, Muted, V(.07f,.02f), V(.93f,.07f), TextAnchor.MiddleCenter);
        }
        void ShowTeam()
        {
            if (gameSave != null) { ShowRoster(); return; }
            Clear("team"); Heading("АГЕНТСТВО", "Команда");
            for (var i = 0; i < state.heroes.Count; i++)
            {
                var hero = state.heroes[i]; var def = CapeOpsData.Hero(hero.id); var y = .62f - i * .18f;
                Art(def.art, root, V(.06f,y), V(.31f,y+.16f));
                Label(def.name + "\nУр. " + hero.level + " · XP " + hero.xp + " · Усталость " + hero.fatigue + "%", root, 15, Paper, V(.35f,y+.06f), V(.94f,y+.16f));
                Label(Stats(def.stats), root, 11, Muted, V(.35f,y), V(.94f,y+.07f));
            }
            Button("ВОЛЬТ-РАННЕР · ВИДЕО", root, V(.07f,.17f), V(.93f,.24f), Panel, Cyan, () => ShowVideo("volt_runner", false), 13);
            Back();
        }
        void ShowVideo(string hero, bool loop)
        {
            Clear("team"); Heading("ЛИЧНОЕ ДЕЛО", CapeOpsData.Hero(hero).name);
            var fallback = Art(CapeOpsData.Hero(hero).art, root, V(.05f,.35f), V(.95f,.8f));
            var frame = Rect("Motion frame", root, V(.05f,.35f), V(.95f,.8f));
            var rect = Rect("Hero motion", frame, Vector2.zero, Vector2.one);
            var raw = rect.gameObject.AddComponent<RawImage>(); raw.color = Color.clear; raw.raycastTarget = false;
            rect.gameObject.AddComponent<AspectRatioFitter>().aspectMode = AspectRatioFitter.AspectMode.FitInParent;
            rect.GetComponent<AspectRatioFitter>().aspectRatio = 16f / 9;
            videoTexture = new RenderTexture(1280,720,0); videoTexture.Create();
            video = gameObject.AddComponent<VideoPlayer>(); video.playOnAwake = false; video.isLooping = loop;
            video.audioOutputMode = VideoAudioOutputMode.None; video.renderMode = VideoRenderMode.RenderTexture; video.targetTexture = videoTexture;
            video.url = Application.streamingAssetsPath + "/hero_motion_" + hero + ".mp4";
            raw.texture = videoTexture;
            video.prepareCompleted += player => { if (raw != null) raw.color = Color.white; if (fallback != null) fallback.enabled = false; player.Play(); };
            video.errorReceived += (player, error) => { if (raw != null) raw.color = Color.clear; if (fallback != null) fallback.enabled = true; Debug.LogWarning("Hero video fallback: " + error); };
            video.Prepare();
            Button("К КОМАНДЕ", root, V(.07f,.1f), V(.93f,.18f), Panel, Paper, ShowTeam, 16);
        }
        void ShowIntel()
        {
            if (gameSave != null) { ShowBossIntel(); return; }
            Clear("intel"); Heading("ЛИГА ПУСТОТЫ", "Досье района");
            Art(District.art, root, V(.05f,.46f), V(.95f,.8f));
            Label(District.name + "\n" + District.boss, root, 22, Paper, V(.07f,.35f), V(.93f,.46f));
            var fragments = new[] { "Маршрут патрулей установлен.", "Канал связи банды обнаружен.", "Расположение командного узла подтверждено." };
            for (var i = 0; i < 3; i++) Label((i < state.bossIntel ? "◆ " + fragments[i] : "◇ Фрагмент " + (i+1) + " не найден"), root, 14, i < state.bossIntel ? Amber : Muted, V(.07f,.28f-i*.055f), V(.93f,.33f-i*.055f));
            Label("Бой с боссом — следующий этап переноса.", root, 12, Muted, V(.07f,.12f), V(.93f,.17f)); Back();
        }
        void Back() => Button("В АГЕНТСТВО", root, V(.07f,.035f), V(.93f,.1f), Panel, Paper, ShowHome, 15);
        void ShowShift()
        {
            if (gameSave != null) { ShowPlayableShift(); return; }
            Clear("shift");
            Art(District.art, root, Vector2.zero, Vector2.one);
            ImagePanel("Shade", root, new Color(0,0,0,.2f), Vector2.zero, Vector2.one).raycastTarget = false;
            var header = ImagePanel("Header", root, Panel, V(.03f,.87f), V(.97f,.98f)).rectTransform;
            Label("ДЕНЬ " + state.day + " · ×2\n" + District.name, header, 17, Paper, V(.04f,.1f), V(.72f,.9f), TextAnchor.MiddleLeft, FontStyle.Bold);
            clock = Label("", header, 25, Amber, V(.73f,.1f), V(.96f,.9f), TextAnchor.MiddleRight);
            foreach (var mission in state.missions)
            {
                if (mission.resolved) continue;
                var color = mission.clue ? Amber : mission.dispatched ? Cyan : Hex("ef5260");
                var b = Button("", root, V(mission.x-.11f,mission.y-.033f), V(mission.x+.11f,mission.y+.033f), color, Bg, () => OpenMission(mission), 12);
                markers[mission] = b.GetComponentInChildren<Text>();
                Label(CapeOpsData.Mission(mission.definitionId).title, root, 11, Paper, V(mission.x-.2f,mission.y-.082f), V(mission.x+.2f,mission.y-.035f), TextAnchor.UpperCenter, FontStyle.Bold);
            }
            var dock = ImagePanel("Team", root, Panel, V(.02f,.09f), V(.98f,.205f)).rectTransform;
            for (var i = 0; i < state.heroes.Count; i++)
            {
                var h = state.heroes[i]; var def = CapeOpsData.Hero(h.id); var x = i / (float)state.heroes.Count; var w = 1f / state.heroes.Count;
                Art(def.art, dock, V(x+.02f,.3f), V(x+w-.02f,.96f));
                Label((CampaignEngine.Busy(state,h.id) ? "В РАБОТЕ" : "ГОТОВ") + " · " + h.fatigue + "%", dock, 9, Paper, V(x,.02f), V(x+w,.3f), TextAnchor.MiddleCenter);
            }
            Button("ЗАВЕРШИТЬ ДЕНЬ", root, V(.05f,.015f), V(.95f,.078f), Amber, Bg, ConfirmEnd, 16);
            UpdateClock();
        }
        void UpdateClock()
        {
            if (clock != null) clock.text = Mathf.CeilToInt(state.shiftRemaining) + "с";
            foreach (var pair in markers) if (pair.Value != null)
                pair.Value.text = (pair.Key.clue ? "◆ " : "") + (pair.Key.dispatched ? "В РАБОТЕ" : Mathf.CeilToInt(pair.Key.remaining) + "с");
        }
        void ConfirmEnd()
        {
            if (modal) return;
            modal = true;
            ImagePanel("Modal blocker", root, new Color(0,0,0,.65f), Vector2.zero, Vector2.one);
            var p = ImagePanel("Confirm",root,Bg,V(.04f,.3f),V(.96f,.7f)).rectTransform;
            Label("Завершить смену?\nНевыполненные вызовы попадут в отчёт.",p,20,Paper,V(.07f,.5f),V(.93f,.9f));
            Button("ЗАВЕРШИТЬ",p,V(.07f,.25f),V(.93f,.43f),Amber,Bg,()=>{CampaignEngine.EndShift(state);Persist();ShowReport();},16);
            Button("ПРОДОЛЖИТЬ СМЕНУ",p,V(.07f,.04f),V(.93f,.21f),Panel,Paper,ShowShift,14);
        }
        void OpenMission(MissionState mission)
        {
            if (mission.resolved || mission.dispatched || modal) return;
            modal = true; openedMission = mission; selected.Clear(); heroButtons.Clear();
            ImagePanel("Modal blocker", root, new Color(0,0,0,.65f), Vector2.zero, Vector2.one);
            var overlay = ImagePanel("Mission overlay",root,Bg,V(.025f,.1f),V(.975f,.87f)).rectTransform;
            var def = CapeOpsData.Mission(mission.definitionId);
            Art(def.art,overlay,V(.04f,.68f),V(.96f,.96f));
            Label(def.title,overlay,22,Paper,V(.05f,.59f),V(.95f,.68f),TextAnchor.MiddleLeft,FontStyle.Bold);
            Label(def.description,overlay,14,Muted,V(.05f,.48f),V(.95f,.59f));
            Label("Требования: " + Stats(def.requirements) + "\n$"+def.reward+" · "+def.reputation+" REP · Отряд от "+def.minHeroes+(mission.clue?" · +1 улика":""),overlay,12,Cyan,V(.05f,.37f),V(.95f,.48f));
            for(var i=0;i<state.heroes.Count;i++)
            {
                var h=state.heroes[i]; var x=.05f+i*.305f;
                var available=!h.injured && h.fatigue<80 && !CampaignEngine.Busy(state,h.id);
                var b=Button(CapeOpsData.Hero(h.id).name+"\n"+(available?h.fatigue+"%":"ЗАНЯТ / ОТДЫХ"),overlay,V(x,.23f),V(x+.285f,.35f),Panel,Paper,()=>ToggleHero(h.id),11);
                b.interactable=available; heroButtons[h.id]=b;
            }
            advice=Label("Выберите отряд. Время остановлено.",overlay,12,Muted,V(.05f,.15f),V(.95f,.23f));
            Button("ОТПРАВИТЬ",overlay,V(.05f,.035f),V(.7f,.13f),Amber,Bg,DispatchOpened,16);
            Button("×",overlay,V(.76f,.035f),V(.95f,.13f),Panel,Paper,ShowShift,22);
        }
        void ToggleHero(string id)
        {
            if(selected.Contains(id))selected.Remove(id);else selected.Add(id);
            heroButtons[id].GetComponent<Image>().color=selected.Contains(id)?Cyan:Panel;
            if(selected.Count==0){advice.text="Выберите отряд.";return;}
            var def=CapeOpsData.Mission(openedMission.definitionId);
            advice.text=selected.Count<def.minHeroes?"Нужно героев: "+def.minHeroes:ForecastText(openedMission,selected);
        }
        string ForecastText(MissionState mission,List<string> squad)
        {
            var forecast=CampaignChecks.Forecast(state,mission,squad);
            if(forecast.guaranteed)return "Автоуспех: все требования закрыты.";
            return "d20 + ("+forecast.modifier+") ≥ "+forecast.dc+" · "+forecast.Percent+"%"+(forecast.advantage>0?" · преимущество":forecast.advantage<0?" · помеха":"");
        }
        void DispatchOpened()
        {
            var error=CampaignEngine.Dispatch(state,openedMission,selected);
            if(error!=null){advice.text=error;return;}
            Persist();ShowShift();
        }
        void ShowResult(MissionState mission)
        {
            Clear("result");Heading(mission.partial?"ЧАСТИЧНЫЙ УСПЕХ":mission.success?"ОПЕРАЦИЯ ВЫПОЛНЕНА":"ОПЕРАЦИЯ НЕ УДАЛАСЬ",CapeOpsData.Mission(mission.definitionId).title);
            var def=CapeOpsData.Mission(mission.definitionId);
            Art(def.art,root,V(.05f,.44f),V(.95f,.8f));
            Label(mission.result,root,19,Paper,V(.07f,.32f),V(.93f,.44f));
            Label(mission.success || mission.partial?"+$"+mission.cashEarned+" · +"+mission.reputationEarned+" REP"+(mission.success && mission.clue?"\nПолучен фрагмент досье босса.":""):"Отряд возвращается в штаб. −3 REP",root,17,Cyan,V(.07f,.21f),V(.93f,.32f));
            Button("К КАРТЕ",root,V(.07f,.08f),V(.93f,.17f),Amber,Bg,ShowShift,18);
        }
        void ShowReport()
        {
            if (gameSave != null) { ShowPlayableReport(); return; }
            Clear("report");Heading("СМЕНА ЗАВЕРШЕНА","Итоги дня");
            if(state.reports.Count==0){Back();return;}
            var r=state.reports[state.reports.Count-1];
            Label("День "+r.day+" · Выполнено "+r.completed+" / "+state.missions.Count+"\nЧастично "+r.partials+" · Провалы "+r.failed+" · Пропущено "+r.missed+"\n+$"+r.cash+" · +"+r.reputation+" REP · Улики +"+r.clues,root,20,Cyan,V(.07f,.61f),V(.93f,.81f));
            Label(string.Join("\n\n",r.results),root,14,Muted,V(.07f,.25f),V(.93f,.61f));
            Label("Баланс $"+state.cash+" · "+state.reputation+" REP",root,17,Paper,V(.07f,.17f),V(.93f,.24f));
            Button("ПРОДОЛЖИТЬ",root,V(.07f,.06f),V(.93f,.14f),Amber,Bg,()=>{state.reportPending=false;Persist();ShowHome();},18);
        }
        static string Stats(float[] values) => "СИЛ "+values[0].ToString("0.#")+" · ЛОВ "+values[1].ToString("0.#")+" · ИНТ "+values[2].ToString("0.#")+" · ХАР "+values[3].ToString("0.#")+" · СТО "+values[4].ToString("0.#");
        RectTransform Rect(string name,Transform parent,Vector2 min,Vector2 max)
        {
            var go=new GameObject(name,typeof(RectTransform));go.transform.SetParent(parent,false);
            var rect=go.GetComponent<RectTransform>();rect.anchorMin=min;rect.anchorMax=max;rect.offsetMin=rect.offsetMax=Vector2.zero;return rect;
        }
        Image ImagePanel(string name,Transform parent,Color color,Vector2 min,Vector2 max)
        {
            var rect=Rect(name,parent,min,max);var image=rect.gameObject.AddComponent<Image>();image.color=color;
            if (modal && name != "Modal blocker" && parent == root) StartCoroutine(SlideUp(rect));
            return image;
        }
        Image Art(string resource,Transform parent,Vector2 min,Vector2 max)
        {
            var image=ImagePanel(resource,parent,Color.white,min,max);image.sprite=LoadSprite(resource);image.preserveAspect=true;image.raycastTarget=false;return image;
        }
        Text Label(string text,Transform parent,int size,Color color,Vector2 min,Vector2 max,TextAnchor alignment=TextAnchor.MiddleLeft,FontStyle style=FontStyle.Normal)
        {
            var rect=Rect("Text",parent,min,max);var label=rect.gameObject.AddComponent<Text>();label.text=text;label.font=font;label.fontSize=Mathf.Max(CapeOpsStyle.SmallLabel,size);label.color=color;label.alignment=alignment;label.fontStyle=style;label.raycastTarget=false;label.resizeTextForBestFit=true;label.resizeTextMinSize=CapeOpsStyle.SmallLabel;label.resizeTextMaxSize=Mathf.Max(CapeOpsStyle.SmallLabel,size);rect.gameObject.AddComponent<LocalizedLabel>().Initialize(label,text);return label;
        }
        Button Button(string text,Transform parent,Vector2 min,Vector2 max,Color color,Color textColor,UnityEngine.Events.UnityAction action,int size)
        {
            var image=ImagePanel(text,parent,color,min,max);var button=image.gameObject.AddComponent<Button>();button.targetGraphic=image;button.onClick.AddListener(action);
            var caption=Label(text,image.transform,Mathf.Max(CapeOpsStyle.StatusLabel,size),textColor,Vector2.zero,Vector2.one,TextAnchor.MiddleCenter,FontStyle.Bold);
            caption.rectTransform.offsetMin=Vector2.one*CapeOpsStyle.CardPadding;caption.rectTransform.offsetMax=-Vector2.one*CapeOpsStyle.CardPadding;return button;
        }
        Sprite LoadSprite(string resource)
        {
            if(sprites.TryGetValue(resource,out var sprite))return sprite;
            var texture=Resources.Load<Texture2D>(resource);if(texture==null){Debug.LogError("Missing art: "+resource);return null;}
            sprite=Sprite.Create(texture,new Rect(0,0,texture.width,texture.height),V(.5f,.5f),100);sprites[resource]=sprite;return sprite;
        }
        void OnDestroy(){foreach(var sprite in sprites.Values)if(sprite!=null)Destroy(sprite);if(videoTexture!=null){videoTexture.Release();Destroy(videoTexture);}}
        static Vector2 V(float x,float y)=>new Vector2(x,y);
        static Color Hex(string value){ColorUtility.TryParseHtmlString("#"+value,out var color);return color;}
    }
}
