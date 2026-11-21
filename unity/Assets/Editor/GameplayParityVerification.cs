using System;
using System.Collections;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Reflection;
using CapeOps.Game;
using UnityEngine;

namespace CapeOps.Editor
{
    [Serializable] public sealed class GameplayParityCase
    {
        public string name, action;
        public Shift initial, expected;
        public Campaign campaign, expectedCampaign;
        public string[] ids;
        public int index;
        public double dt;
    }
    [Serializable] public sealed class GameplayParityFile { public string source; public GameplayParityCase[] cases; }
    public static class GameplayParityVerification
    {
        // Narrative wording/art and legacy archive representation are outside engine-state parity.
        static readonly HashSet<string> Excluded = new HashSet<string> {
            "title", "name", "description", "briefing", "art", "assistantNotice", "assistantArt",
            "reports", "bossHistory", "challengeDays", "revealed", "cancelled"
        };
        static int assertions;
        static void Equal(object actual, object expected, string path)
        {
            assertions++;
            if(actual==null || expected==null)
            {
                if(actual==null && expected==null)return;
                if(actual is string sa && sa=="" && expected==null || expected is string se && se=="" && actual==null)return;
                throw new InvalidOperationException(path+": null mismatch");
            }
            var type=expected.GetType();
            if(type==typeof(double))
            {
                if(Math.Abs((double)actual-(double)expected)<1e-8)return;
                throw new InvalidOperationException(path+": "+actual+" != "+expected);
            }
            if(type.IsPrimitive || type==typeof(string))
            {
                if(actual.Equals(expected))return;
                throw new InvalidOperationException(path+": "+actual+" != "+expected);
            }
            if(expected is IList list)
            {
                var values=(IList)actual;
                if(values.Count!=list.Count)throw new InvalidOperationException(path+": count "+values.Count+" != "+list.Count);
                for(int i=0;i<list.Count;i++)Equal(values[i],list[i],path+"["+i+"]");
                return;
            }
            foreach(var field in type.GetFields(BindingFlags.Public|BindingFlags.Instance))
            {
                if(Excluded.Contains(field.Name))continue;
                // JsonUtility may materialize an absent optional object as an empty
                // instance. These flags are the model's source of truth for presence.
                if(field.Name=="dice" && expected is GameEvent gameEvent && !gameEvent.hasDice)continue;
                if(field.Name=="pendingDice" && expected is Shift shift && !shift.hasDice)continue;
                Equal(field.GetValue(actual),field.GetValue(expected),path+"."+field.Name);
            }
        }
        public static void VerifyBatch()
        {
            assertions=0;
            var path=Path.Combine(Application.dataPath,"Editor/Fixtures/android-gameplay-fixtures.json");
            var fixture=JsonUtility.FromJson<GameplayParityFile>(File.ReadAllText(path));
            if(fixture.cases.Length<40)throw new InvalidOperationException("Missing gameplay scenarios");
            var failures=new List<string>();
            foreach(var row in fixture.cases)
            {
                try
                {
                    var s=row.initial;var c=row.campaign;var m=s.missions.FirstOrDefault();
                    switch(row.action)
                    {
                        case "dispatch":GameEngine.Dispatch(s,m,row.ids.ToList());break;
                        case "tick":GameEngine.Tick(s,row.dt);break;
                        case "resolve":GameEngine.ResolveDice(s);break;
                        case "prepare":GameEngine.PrepareDice(s,m);break;
                        case "choose":GameEngine.Choose(s,row.index);break;
                        case "power":GameEngine.Activate(s,m,s.heroes.First(h=>h.id==row.ids.Single()));break;
                        case "rest":GameEngine.Rest(s,row.ids.Single());break;
                        case "continue":GameEngine.AutoContinue(s);break;
                        case "end":GameEngine.EndEarly(s);break;
                        case "settleBoss":GameEngine.SettleBoss(c,s);break;
                        case "settle":GameEngine.Settle(c,s);break;
                        default:throw new InvalidOperationException("Unknown action "+row.action);
                    }
                    Equal(s,row.expected,row.name+".shift");
                    Equal(c,row.expectedCampaign,row.name+".campaign");
                    // Notices gate the simulation even when their presentation differs.
                    Equal(!string.IsNullOrEmpty(s.assistantNotice),!string.IsNullOrEmpty(row.expected.assistantNotice),row.name+".notice");
                }
                catch(Exception error){failures.Add(error.Message);}
            }
            if(failures.Count>0)throw new InvalidOperationException("GAMEPLAY PARITY FAILURES:\n"+string.Join("\n",failures));
            Debug.Log("CAPE OPS GAMEPLAY PARITY PASSED: "+fixture.cases.Length+" Android scenarios, "+assertions+" state assertions.");
        }
    }
}
