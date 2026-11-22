using System;
using System.Linq;
using CapeOps.Game;

namespace CapeOps.UI
{
    public sealed partial class CapeOpsBootstrap
    {
        // Three cards per page keep all five squad members reachable on portrait screens.
        void ShowPowers(Mission mission, int page = 0)
        {
            var s = gameSave.shift;
            var squad = Rules.Squad(s,mission).Where(h=>h.signature!=null).ToArray();
            page = Math.Clamp(page,0,Math.Max(0,(squad.Length-1)/3));
            PlayableView("powers",mission.config.title,"Сигнатурные силы");
            Label("Время остановлено · применения за смену",root,13,Muted,V(.07f,.76f),V(.93f,.82f));
            var listed = squad.Skip(page*3).Take(3).ToArray();
            for (int i=0;i<listed.Length;i++)
            {
                var h=listed[i]; var y=.57f-i*.20f;
                bool usable=GameEngine.CanUse(s,mission,h);
                int remaining=GameEngine.UsesLeft(h);
                Label(h.name+" · "+h.signature.name+" · "+remaining+"/"+(h.id=="hero_blaze_fist"?2:1),root,14,Paper,V(.07f,y+.10f),V(.93f,y+.17f));
                Label(remaining==0?"КД: до следующей смены":h.signature.description,root,12,Muted,V(.07f,y+.045f),V(.93f,y+.10f));
                Button(usable?"ПРИМЕНИТЬ":"НЕДОСТУПНО",root,V(.07f,y),V(.93f,y+.045f),Panel,Cyan,()=>
                {
                    if (!GameEngine.Activate(s,mission,h)) return;
                    Persist(); ShowPlayableShift();
                },12).interactable=usable;
            }
            if(squad.Length>3)
            {
                Button("◀",root,V(.07f,.105f),V(.27f,.16f),Panel,Paper,()=>ShowPowers(mission,page-1),14).interactable=page>0;
                Label((page+1)+" / "+((squad.Length+2)/3),root,12,Muted,V(.32f,.105f),V(.65f,.16f));
                Button("▶",root,V(.73f,.105f),V(.93f,.16f),Panel,Paper,()=>ShowPowers(mission,page+1),14).interactable=(page+1)*3<squad.Length;
            }
            Button("НАЗАД",root,V(.07f,.025f),V(.93f,.09f),Panel,Paper,()=>
            {
                if(!string.IsNullOrEmpty(s.pendingDilemma)) ShowDilemma();
                else OpenPlayableMission(mission);
            },14);
        }
    }
}
