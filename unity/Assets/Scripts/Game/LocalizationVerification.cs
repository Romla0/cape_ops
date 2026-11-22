#if UNITY_EDITOR
using System;
using CapeOps.UI;
using UnityEngine;

namespace CapeOps.Game
{
    public static class LocalizationVerification
    {
        static void Require(bool value,string message){if(!value)throw new InvalidOperationException("Stage 5.h FAIL: "+message);}
        public static void Run()
        {
            var original=UiLocale.Language;
            GameObject go=null;
            try
            {
                var imported=UiLocale.EntryCount;
                Require(imported==1164,"Android catalog imported: expected 1164 rows, got "+imported);
                UiLocale.Set("ru");Require(UiLocale.Translate("Команда")=="Команда","Russian passthrough");
                Require(!UiLocale.Set("fr") && UiLocale.Language=="ru","unsupported language rejected");
                UiLocale.Set("en");
                Require(UiLocale.Translate("Команда")=="Team","English exact label");
                Require(UiLocale.Translate("Начать день 7")=="Start day 7","numbered dynamic argument");
                Require(UiLocale.Translate("ДЕНЬ 3 · $200")=="DAY 3 · $200","composite label");
                go=new GameObject("Localization verification");
                var text=go.AddComponent<UnityEngine.UI.Text>();
                var binding=go.AddComponent<LocalizedLabel>();binding.Initialize(text,"Команда");
                Require(text.text=="Team","label translated on creation");
                UiLocale.Set("ru");go.SendMessage("LateUpdate");
                Require(text.text=="Команда","Russian source restored");
                text.text="Команда";UiLocale.Set("en");go.SendMessage("LateUpdate");
                Require(text.text=="Team","dynamic label translated");
                var save=new GameSave{language="en"};
                Require(JsonUtility.FromJson<GameSave>(JsonUtility.ToJson(save)).language=="en","language save roundtrip");
                Debug.Log("Stage 5.h PASS: Android catalog, RU/EN labels, dynamic arguments, switching and save roundtrip");
                UnityEditor.EditorApplication.Exit(0);
            }
            catch(Exception error){Debug.LogException(error);UnityEditor.EditorApplication.Exit(1);}
            finally{UiLocale.Set(original);if(go!=null)UnityEngine.Object.DestroyImmediate(go);}
        }
    }
}
#endif
