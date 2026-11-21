using System;
using System.IO;
using CapeOps.Core;
using UnityEngine;

namespace CapeOps.Editor
{
    [Serializable] public sealed class ParityStats { public double[] values; }
    [Serializable] public sealed class ParityCase
    {
        public string name;
        public CheckHero[] heroes;
        public CheckMission mission;
        public CheckContext context;
        public double[] team;
        public ParityStats[] effective;
        public int modifier, dc, advantage, percent;
        public bool automatic;
        public double probability;
        public string[] outcomes;
    }
    [Serializable] public sealed class ParityFile { public string source; public ParityCase[] cases; }
    public static class DiceParityVerification
    {
        static void Equal(bool equal, string name)
        {
            if (!equal) throw new InvalidOperationException("Android/Unity parity failed: " + name);
        }
        public static void VerifyBatch()
        {
            var path = Path.Combine(Application.dataPath,"Editor/Fixtures/android-dice-fixtures.json");
            var file = JsonUtility.FromJson<ParityFile>(File.ReadAllText(path));
            Equal(file.cases.Length == 256,"fixture count");
            foreach (var row in file.cases)
            {
                if (!row.mission.hasBoss) row.mission.boss = null;
                var actual = DiceMath.Forecast(row.heroes,row.mission,row.context);
                Equal(actual.modifier == row.modifier,row.name+" modifier: "+actual.modifier+" != "+row.modifier);
                Equal(actual.dc == row.dc,row.name+" dc");
                Equal(actual.advantage == row.advantage,row.name+" advantage");
                Equal(actual.guaranteed == row.automatic,row.name+" automatic");
                Equal(actual.Percent == row.percent,row.name+" percent");
                Equal(Math.Abs(actual.Probability-row.probability)<1e-9,row.name+" probability");
                var effective = DiceMath.Effective(row.heroes,row.mission,row.context);
                for(var axis=0;axis<5;axis++)
                {
                    Equal(Math.Abs(actual.team[axis]-row.team[axis])<1e-9,row.name+" team axis "+axis);
                    for(var h=0;h<row.heroes.Length;h++)
                        Equal(Math.Abs(effective[h][axis]-row.effective[h].values[axis])<1e-9,row.name+" hero "+h+" axis "+axis);
                }
                for(var face=1;face<=20;face++) Equal(DiceMath.Outcome(face,row.modifier,row.dc).ToString()==row.outcomes[face-1],row.name+" outcome "+face);
            }
            Equal(DiceMath.Round(-.5)==0 && DiceMath.Round(.5)==1,"Kotlin half ties");
            Debug.Log("CAPE OPS ANDROID PARITY PASSED: 256 forecasts, 5120 d20 outcomes.");
        }
    }
}
