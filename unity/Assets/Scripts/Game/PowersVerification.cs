#if UNITY_EDITOR
using System;
using System.Linq;
using UnityEngine;

namespace CapeOps.Game
{
    public static class PowersVerification
    {
        static void Require(bool condition, string message)
        {
            if (!condition) throw new InvalidOperationException("Stage 5.d FAIL: " + message);
        }

        static Shift State(string id, string phase = "EXECUTING")
        {
            var h=GameData.Hero("hero_"+id);
            h.deployment=phase; h.timer=12;
            var config=GameData.Copy(GameData.All.missions[0]);
            config.id="power_test"; config.execution=20; config.hasChain=false;
            config.hasBoss=false; config.conditions=Array.Empty<string>(); config.powers=new Powers();
            var s=new Shift(); s.heroes.Add(h);
            s.missions.Add(new Mission { config=config, state=phase, remaining=12,
                squad={h.id}, incomingSquad={h.id}, dilemmaChecked=true, rageChecked=true });
            return s;
        }

        static void Use(Shift s)
        {
            Require(GameEngine.Activate(s,s.missions[0],s.heroes[0]),s.heroes[0].id+" activation");
            Require(s.events.Any(e=>e.type=="SIGNATURE_USED"),"activation event");
        }

        public static void Run()
        {
            try
            {
                Require(GameData.All.heroes.Length==13 && GameData.All.heroes.All(h=>h.signature!=null),"13 catalog powers");
                foreach(var hero in GameData.All.heroes)
                {
                    var s=State(hero.id.Substring(5),hero.signature.kind=="TELEPORT"?"EN_ROUTE":"EXECUTING");
                    if(hero.signature.kind=="PSI_SCAN") s.pendingDilemma="power_test";
                    var h=s.heroes[0]; var m=s.missions[0];
                    Require(GameEngine.CanUse(s,m,h),hero.id+" initial availability");
                    s.hasDice=true; Require(!GameEngine.CanUse(s,m,h),"dice blocks powers"); s.hasDice=false;
                    h.Status("INJURED"); Require(!GameEngine.CanUse(s,m,h),"injury blocks powers"); h.statuses.Clear();
                    h.intercepted=true; Require(!GameEngine.CanUse(s,m,h),"intercepted hero"); h.intercepted=false;
                    m.interception=true; Require(!GameEngine.CanUse(s,m,h),"interception mission"); m.interception=false;
                    s.finished=true; Require(!GameEngine.CanUse(s,m,h),"finished shift"); s.finished=false;
                    m.squad.Clear(); Require(!GameEngine.CanUse(s,m,h),"squad membership"); m.squad.Add(h.id);
                    h.signatureUsed=true; Require(!GameEngine.CanUse(s,m,h),"legacy used flag"); h.signatureUsed=false;
                }

                var volt=State("volt_runner","EN_ROUTE"); var vm=volt.missions[0];
                vm.config.conditions=new[]{"WET_SURFACE"}; Require(!GameEngine.CanUse(volt,vm,volt.heroes[0]),"wet surface");
                vm.config.conditions=Array.Empty<string>(); Use(volt);
                Require(vm.state=="EXECUTING" && vm.remaining==20 && vm.incomingSquad.Count==0 && volt.heroes[0].timer==20,"teleport arrival");
                Require(!GameEngine.Activate(volt,vm,volt.heroes[0]),"single-use power cannot repeat");

                var blaze=State("blaze_fist"); Use(blaze); Use(blaze);
                Require(blaze.missions[0].remaining==3 && Rules.Stage(blaze.missions[0]).execution==5 && blaze.missions[0].config.powers.mightBonus==6,"two supernovas stack");
                Require(GameEngine.UsesLeft(blaze.heroes[0])==0 && !GameEngine.Activate(blaze,blaze.missions[0],blaze.heroes[0]),"two-use limit");
                var saved=GameData.Copy(new GameSave { campaign=Campaign.New(), hasShift=true, shift=blaze });
                Require(GameEngine.UsesLeft(saved.shift.heroes[0])==0 && saved.shift.missions[0].config.powers.mightBonus==6,"save restores charges and effects");
                var campaign=new Campaign(); campaign.roster.Add(blaze.heroes[0]); campaign.active.Add(blaze.heroes[0].id);
                Require(GameEngine.UsesLeft(GameEngine.Start(campaign).heroes[0])==2,"new shift resets charges");

                var arachnid=State("arachnid_stealth"); Use(arachnid);
                Require(Rules.Stage(arachnid.missions[0]).requirements.values[1]==0,"wall crawl");
                var granite=State("granite"); Use(granite); Require(granite.missions[0].config.powers.bastion,"bastion");
                var cryo=State("cryo_valkyrie"); Use(cryo);
                Require(Rules.Stage(cryo.missions[0]).requirements.values[4]==0,"absolute zero");
                var wraith=State("wraith_zero");
                wraith.missions[0].squad.Add("partner"); Require(!GameEngine.CanUse(wraith,wraith.missions[0],wraith.heroes[0]),"shadow double requires solo squad");
                wraith.missions[0].squad.Remove("partner"); Use(wraith);
                Require(wraith.missions[0].config.powers.shadowBonus==.15,"shadow double");
                var titan=State("titan_rex"); Use(titan);
                Require(titan.missions[0].config.powers.substituteMightHero==titan.heroes[0].id,"gravity strike");
                var siren=State("siren_nova");
                siren.missions[0].config.conditions=new[]{"LEAD"}; Require(!GameEngine.CanUse(siren,siren.missions[0],siren.heroes[0]),"lead blocks city voice");
                siren.missions[0].config.conditions=Array.Empty<string>(); Use(siren);
                Require(siren.missions[0].config.powers.intellectBonus==3,"current Android city voice");
                var aegis=State("aegis_prime"); Use(aegis); Require(aegis.missions[0].config.powers.successFloor==.95,"avanguard");
                var chronos=State("chronos_rex"); Use(chronos);
                Require(chronos.missions[0].remaining==0 && chronos.heroes[0].signatureUsed && chronos.missions[0].incomingSquad.Count==0,"current Android time loop completes execution");

                var lux=State("paladin_lux"); var tired=GameData.Hero("hero_blaze_fist");
                tired.Status("FATIGUED"); tired.Status("STRESSED"); tired.fatigue=70; tired.stress=2; tired.consecutive=3;
                lux.heroes.Add(tired); lux.missions[0].squad.Add(tired.id); Use(lux);
                Require(tired.statuses.Count==0 && tired.fatigue==0 && tired.stress==0 && tired.consecutive==0,"lux cleans squad");

                var cyber=State("cyber_owl");
                cyber.missions.Add(new Mission { config=new MissionConfig { id="waiting" }, remaining=20 });
                cyber.missions.Add(new Mission { config=new MissionConfig { id="future" }, remaining=20, spawnAt=1 });
                Use(cyber); GameEngine.Tick(cyber,1);
                Require(cyber.elapsed==1 && cyber.waitFreezeRemaining==14 && cyber.missions[1].remaining==20 && !cyber.frozenMissionIds.Contains("future"),"freeze snapshots waiting calls without stopping clock");

                var whisper=State("whisper"); var wm=whisper.missions[0];
                wm.hasDilemma=true; wm.dilemma=new Dilemma { choices=new[] {
                    new Choice { title="Locked", isPeacefulOrTactical=true, successMod=.25 },
                    new Choice { title="Other", successMod=.1 } } };
                whisper.heroes[0].Status("STRESSED"); whisper.pendingDilemma=wm.config.id;
                whisper.dilemmaQueue.Add("next"); Use(whisper);
                Require(whisper.pendingDilemma=="next" && wm.dilemmaMod==.25 && whisper.events.Last().checkPassed,"psi scan wins locked best choice and advances queue");

                Debug.Log("Stage 5.d PASS: 13 powers, restrictions, charges, reset, save restoration and dilemma access");
                UnityEditor.EditorApplication.Exit(0);
            }
            catch(Exception error)
            {
                Debug.LogException(error);
                UnityEditor.EditorApplication.Exit(1);
            }
        }
    }
}
#endif
