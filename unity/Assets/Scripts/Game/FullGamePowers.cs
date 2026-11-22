using System;
using System.Linq;
using System.Collections.Generic;

namespace CapeOps.Game
{
    public static partial class GameEngine
    {
        static int MaxUses(Hero h)=>h.id=="hero_blaze_fist"?2:1;
        public static int UsesLeft(Hero h)=>Math.Max(0,MaxUses(h)-Math.Max(h.signatureUses,h.signatureUsed?MaxUses(h):0));
        public static bool CanUse(Shift s,Mission m,Hero h)
        {
            if(m.interception || h.intercepted || s.finished || h.Injured || UsesLeft(h)==0 || !m.squad.Contains(h.id) || h.signature==null || s.hasDice)return false;
            if(h.id=="hero_volt_runner" && m.config.conditions.Contains("WET_SURFACE") || h.id=="hero_siren_nova" && m.config.conditions.Contains("LEAD"))return false;
            switch(h.signature.kind)
            {
                case "TELEPORT":return m.state=="EN_ROUTE";
                case "PSI_SCAN":return s.pendingDilemma==m.config.id;
                case "SHADOW_DOUBLE":return m.squad.Count==1 && (m.state=="EN_ROUTE" || m.state=="EXECUTING" || m.state=="STAGE2_WAIT");
                case "TIME_LOOP":return !(s.isDemo && m.config.hasBoss && !m.dilemmaChecked) && !m.config.powers.rewindArmed && (m.state=="EN_ROUTE" || m.state=="EXECUTING" || m.state=="STAGE2_WAIT");
                default:return m.state=="EN_ROUTE" || m.state=="EXECUTING" || m.state=="STAGE2_WAIT";
            }
        }
        public static bool Activate(Shift s,Mission m,Hero h)
        {
            if(!CanUse(s,m,h))return false;
            string kind=h.signature.kind;
            if(kind!="TIME_LOOP"){h.signatureUses++;h.signatureUsed=h.signatureUses>=MaxUses(h);}
            Event(s,"SIGNATURE_USED",m,h.signature.name,new List<string>{h.id});
            switch(kind)
            {
                case "TELEPORT":
                    m.state="EXECUTING";m.remaining=Rules.Stage(m).execution;m.incomingSquad.Clear();foreach(var hero in Rules.Squad(s,m)){hero.deployment="EXECUTING";hero.timer=m.remaining;}Event(s,"ARRIVED",m);break;
                case "WALL_CRAWL":m.config.powers.zeroAgility=true;break;
                case "BASTION":m.config.powers.bastion=true;break;
                case "PSI_SCAN":
                    var choices=Dilemma(s,m).choices;int choice=Enumerable.Range(0,choices.Length).OrderByDescending(i=>choices[i].successMod).First();
                    Random(s); // Android's force-win choice consumes the same single RNG step.
                    m.dilemmaMod+=choices[choice].successMod;AdvanceDilemma(s);Event(s,"DILEMMA_RESOLVED",m);s.events.Last().choiceTitle=choices[choice].title;s.events.Last().checkPassed=true;break;
                case "SUPERNOVA":m.config.powers.mightBonus+=3;m.config.powers.executionMultiplier*=.5;if(m.state=="EXECUTING"){m.remaining*=.5;foreach(var hero in Rules.Squad(s,m))hero.timer=m.remaining;}break;
                case "PROTOCOL_FREEZE":s.waitFreezeRemaining=15;s.frozenMissionIds=s.missions.Where(x=>x.spawnAt<=s.elapsed && (x.state=="WAITING" || x.state=="STAGE2_WAIT")).Select(x=>x.config.id).ToList();break;
                case "LUX_CLEANSE":foreach(var hero in Rules.Squad(s,m)){hero.statuses.Remove("FATIGUED");hero.statuses.Remove("STRESSED");hero.consecutive=0;hero.fatigue=0;hero.stress=0;}break;
                case "ABSOLUTE_ZERO":m.config.powers.zeroEndurance=true;break;
                case "SHADOW_DOUBLE":m.config.powers.shadowBonus=.15;break;
                case "GRAVITY_STRIKE":m.config.powers.substituteMightHero=h.id;break;
                case "CITY_VOICE":m.config.powers.intellectBonus=3;break;
                case "AVANGUARD":m.config.powers.successFloor=.95;break;
                case "TIME_LOOP":m.state="EXECUTING";m.remaining=0;m.incomingSquad.Clear();h.signatureUsed=true;h.signatureUses=1;break;
            }
            return true;
        }
    }
}
