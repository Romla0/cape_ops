using System;
using System.Collections.Generic;
using System.Linq;
using UnityEngine;

namespace CapeOps.Game
{
    [Serializable] public sealed class Stats { public double[] values = new double[5]; }
    [Serializable] public sealed class Perk { public string id, name; }
    [Serializable] public sealed class Signature { public string kind, name, description; }
    [Serializable] public sealed class Hero
    {
        public string id, name, rank, temperament, rarity, powerTag;
        public Stats stats = new Stats();
        public List<string> perks = new List<string>(), statuses = new List<string>();
        public int hire, salary, consecutive, xp, level=1, statPoints, perkPoints, stress, fatigue, deploymentsToday, signatureUses;
        public string deployment="READY";
        public double timer;
        public Signature signature;
        public bool signatureUsed, intercepted;
        public bool Has(string perk)=>perks.Contains(perk);
        public bool Injured=>statuses.Contains("INJURED");
        public bool Ready=>deployment=="READY" && !Injured;
        public void Status(string status){if(!statuses.Contains(status))statuses.Add(status);}
    }
    [Serializable] public sealed class Powers
    {
        public bool bastion, zeroAgility, zeroEndurance, rewindArmed;
        public double mightBonus, intellectBonus, shadowBonus, successFloor, safetyBonus, executionMultiplier=1;
        public string substituteMightHero;
    }
    [Serializable] public sealed class Chain
    {
        public Stats requirements=new Stats(), weights;
        public double execution=16, wait=20;
        public string critical, title;
    }
    [Serializable] public sealed class Aura {public string name;public Stats penalties=new Stats();public string[] immuneTags=Array.Empty<string>();}
    [Serializable] public sealed class Villain
    {
        public string id,name,rank,district,critical;
        public Stats requirements=new Stats();
        public Aura aura=new Aura();
        public string[] weaknessPowerTags=Array.Empty<string>();
        public int minDay,cash,reputation;
        public double safetyReward,safetyFail;
    }
    [Serializable] public sealed class MissionConfig
    {
        public string id,title,tier,type,district,critical,briefing,cityZone,sourceDistrict,unlocksZone,intelTarget,art;
        public Stats requirements=new Stats(),weights=new Stats();
        public int maxSlots,cash,reputation;
        public double execution,wait,safetyFail,safetyIgnore;
        public bool hasChain,hasBoss;
        public Chain chain;
        public Powers powers=new Powers();
        public Villain boss;
        public string[] conditions=Array.Empty<string>();
    }
    [Serializable] public sealed class Choice
    {
        public string title,axis,perk;
        public double threshold,successMod=.15,failureMod=-.15;
        public bool isPeacefulOrTactical,force;
    }
    [Serializable] public sealed class Dilemma {public string id,title,description;public Choice[] choices;public string[] missionTypes;}
    [Serializable] public sealed class BossProfile
    {
        public string zone,title,epithet,origin,personality,combat,appearance;
        public int index;
        public Villain villain;
        public MissionConfig mission;
        public string[] clues;
    }
    [Serializable] public sealed class Story {public string key,title,success,partial,failure,phaseSuccess,phasePartial;}
    [Serializable] public sealed class Catalog
    {
        public string sourceCommit,sourceVersion;
        public Hero[] heroes;public MissionConfig[] missions;public Dilemma[] dilemmas;
        public BossProfile[] bosses;public Story[] stories;public Perk[] perks;
    }
    public static class GameData
    {
        static Catalog cached;
        public static Catalog All => cached ?? (cached=JsonUtility.FromJson<Catalog>(Resources.Load<TextAsset>("Data/cape_ops_2_8").text));
        public static readonly string[] Axes={"MIGHT","AGILITY","INTELLECT","CHARISMA","ENDURANCE"};
        public static int Axis(string name)=>Array.IndexOf(Axes,name);
        public static int Zone(string name)=>Array.FindIndex(All.bosses,x=>x.zone==name);
        public static List<T> Copy<T>(List<T> values)=>values.Select(value=>Copy(value)).ToList();
        public static T Copy<T>(T value)=>JsonUtility.FromJson<T>(JsonUtility.ToJson(value));
        public static Hero Hero(string id)=>Copy(All.heroes.First(h=>h.id==id));
        public static string Portrait(string id)=>"Art/"+id;
        // Android CityZone titles, in the exported boss catalog order.
        public static string ZoneTitle(int i)=>new[]{"Нулевой квартал","Доки","Неон-стрит","Котёл","Корп-Плаза","Био-Эдем","Вест-Хайтс","Шпиль","Колизей"}[i];
        public static string DistrictArt(int i)=>"Art/"+new[]{"district_01_zero_quarter","district_02_docks","district_03_neon_strip","district_04_furnace","district_05_civic_center","district_06_spore_gardens","district_07_west_heights","district_08_fractured_spire","district_09_nox_citadel"}[i];
    }
    [Serializable] public sealed class Mission
    {
        public MissionConfig config;
        public double spawnAt,remaining,flightDuration,dilemmaMod;
        public string state="WAITING",interceptionTarget;
        public List<string> squad=new List<string>(),incomingSquad=new List<string>();
        public int stage=1;
        public bool interceptionChecked,rageChecked,dilemmaChecked,successful,interception,cancelled;
        public Dilemma dilemma;
        public bool hasDilemma;
        // Presentation and reward receipt from missions created by the Unity slice.
        public string sliceDefinitionId, sliceResult, sliceOutcome;
        public float mapX, mapY;
        public int cashEarned, reputationEarned;
        public bool slicePartial, sliceDispatched;
    }
    [Serializable] public sealed class DiceCheck
    {
        public string missionId;
        public List<int> faces=new List<int>();
        public int face,modifier,dc,advantage,choiceIndex=-1;
        public bool automatic,rerolled;
        public double presentationRemaining=2.5;
    }
    [Serializable] public sealed class GameEvent
    {
        public double at;
        public string type,missionId,title,reason,choiceTitle,injuredHeroId,diceOutcome;
        public List<string> heroIds=new List<string>();
        public int stage=1,cashDelta,reputationDelta;
        public double safetyDelta,duration;
        public bool checkPassed,hasDice;
        public DiceCheck dice;
    }
    [Serializable] public sealed class Level {public string key;public int value;}
    [Serializable] public sealed class Opening {public int cash,reputation;public double safety;}
    [Serializable] public sealed class Shift
    {
        public List<Hero> heroes=new List<Hero>();public List<Mission> missions=new List<Mission>();
        public double elapsed,duration=90,intakeEndsAt=70,safety=70,reputationFactor=1,waitFreezeRemaining;
        public int day=1,cash,reputation,cityReputation,inspiration=3,successes,partials,failures,lastInterceptionDay=-100,headquartersLevel=1;
        public long random=1;
        public bool isDemo;
        public bool finished,isBossEncounter,endedEarly,interceptionUsed,awaitingBoss,hasDice,retreated,practice;
        public string pendingDilemma,assistantNotice,assistantArt,hq="standard",mode="CONTRACT",encounterId;
        public List<string> dilemmaQueue=new List<string>(),frozenMissionIds=new List<string>();
        public List<Level> pairs=new List<Level>(),agency=new List<Level>();
        public List<GameEvent> events=new List<GameEvent>();
        public List<string> dispatcher=new List<string>();
        public int[] bossIntel=new int[9],bossRepTargets=new int[9];
        public bool[] defeated=new bool[9];
        public DiceCheck pendingDice;
        public Opening opening=new Opening();
    }
    [Serializable] public sealed class Report
    {
        public int day,openingCash,income,payroll,bonusCash,bonusReputation,closingCash,closingReputation;
        public bool perfect;
        public Shift shift;
        public int missed, clues, reputationEarned;
        public bool hasSnapshot;
        public double closingSafety;
        public int capacity;
        public string mode, outcome;
        public List<Hero> roster = new List<Hero>();
        public List<string> resultLines = new List<string>();
    }
    [Serializable] public sealed class Campaign
    {
        public int day=1,cash,reputation,capacity=6,headquartersLevel=1,medkits,manualClosures,inspirationBonus,lastInterceptionDay=-100,cityReputation;
        public double safety=70;
        public string outcome="PLAYING",mode="CONTRACT",hq="standard";
        public List<Hero> roster=new List<Hero>();
        public List<string> active=new List<string>(),unlocks=new List<string>(),offers=new List<string>();
        public List<Level> agency=new List<Level>(),pairs=new List<Level>();
        public bool[] defeated=new bool[9],revealed=new bool[9];
        public int[] bossIntel=new int[9],bossRepTargets=new int[9],bossCooldowns=new int[9],challengeDays=new int[9];
        public bool isDemo, tutorialCompleted, demoCompleted;
        public bool eliteMarketUnlocked;
        public int marketSeed;
        public List<Report> reports=new List<Report>();public List<Shift> bossHistory=new List<Shift>();
        public static Campaign New()
        {
            var c=new Campaign();
            foreach(var h in GameData.All.heroes.Take(3)){c.roster.Add(GameData.Copy(h));c.active.Add(h.id);}
            return c;
        }
    }
    [Serializable] public sealed class GameSave
    {
        public const int CurrentVersion = 2;
        public int saveVersion = CurrentVersion;
        public Campaign campaign;
        public bool hasShift,bossFight,reportPending;
        public Shift shift;
        public string screen="menu",language="ru";
        public bool music=true;
        public static GameSave New() => new GameSave { campaign = Campaign.New() };
    }
}
