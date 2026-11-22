using System;
using System.Collections.Generic;
using System.Linq;
using System.Text.RegularExpressions;
using UnityEngine;
using UnityEngine.UI;

namespace CapeOps.UI
{
    // Uses the same source strings, numbered arguments and fallback strategy as Android UiLocale.
    public static class UiLocale
    {
        [Serializable] public sealed class Entry { public string ru, en; }
        [Serializable] sealed class Catalog { public Entry[] entries; }
        sealed class Template { public string value; public Regex pattern; public int[] indexes; }
        static readonly Regex Slot = new Regex(@"%([0-9]+)\$s");
        static readonly Dictionary<string,string> exact = new Dictionary<string,string>();
        static readonly List<Template> templates = new List<Template>();
        static Entry[] replacements;
        static int importedEntryCount;
        public static string Language { get; private set; } = "ru";
        // Count all imported rows, including templates and duplicate source strings.
        public static int EntryCount { get { Load(); return importedEntryCount; } }
        public static bool Set(string language)
        {
            if(language!="ru" && language!="en")return false;
            Language=language;return true;
        }
        static string Normalize(string value) => Regex.Replace(value,@"\s+"," ").Trim();
        static void Load()
        {
            if(replacements!=null)return;
            var asset=Resources.Load<TextAsset>("Localization/ru_en");
            if(asset==null)throw new InvalidOperationException("Missing RU/EN catalog");
            var catalog=JsonUtility.FromJson<Catalog>(asset.text);
            if(catalog==null || catalog.entries==null || catalog.entries.Length==0)
                throw new InvalidOperationException("RU/EN catalog must contain a nonempty entries array");
            var entries=catalog.entries;
            for(var i=0;i<entries.Length;i++)
                if(entries[i]==null || string.IsNullOrWhiteSpace(entries[i].ru) || entries[i].en==null)
                    throw new InvalidOperationException("Invalid RU/EN catalog entry at index "+i);
            foreach(var e in entries)
            {
                var source=Normalize(e.ru);var matches=Slot.Matches(source);
                if(matches.Count==0){exact[source]=e.en;continue;}
                var pattern="^";var start=0;var indexes=new List<int>();
                foreach(Match m in matches)
                {
                    pattern+=Regex.Escape(source.Substring(start,m.Index-start))+"(.*?)";
                    start=m.Index+m.Length;indexes.Add(int.Parse(m.Groups[1].Value));
                }
                pattern+=Regex.Escape(source.Substring(start))+"$";
                templates.Add(new Template{value=e.en,pattern=new Regex(pattern,RegexOptions.Singleline),indexes=indexes.ToArray()});
            }
            importedEntryCount=entries.Length;
            replacements=exact.Select(e=>new Entry{ru=e.Key,en=e.Value}).OrderByDescending(e=>e.ru.Length).ToArray();
        }
        public static string Translate(string text,int depth=0)
        {
            if(Language!="en" || string.IsNullOrEmpty(text) || depth>3)return text;
            Load();var normalized=Normalize(text);
            if(exact.TryGetValue(normalized,out var value))return value;
            foreach(var t in templates)
            {
                var match=t.pattern.Match(normalized);if(!match.Success)continue;
                var arguments=new Dictionary<int,string>();
                for(var i=0;i<t.indexes.Length;i++)arguments[t.indexes[i]]=match.Groups[i+1].Value;
                return Slot.Replace(t.value,m=>arguments.TryGetValue(int.Parse(m.Groups[1].Value),out var arg)?Translate(arg,depth+1):"");
            }
            // Keep layout line breaks intact when translating composite Unity labels.
            var result=text;
            foreach(var e in replacements)
                if(e.ru.Length>=3)result=Regex.Replace(result,@"(?<![\p{L}\p{N}_])"+Regex.Escape(e.ru)+@"(?![\p{L}\p{N}_])",m=>e.en);
            return result;
        }
    }

    // Retains original text so switching back to Russian and live clock/forecast updates work.
    public sealed class LocalizedLabel : MonoBehaviour
    {
        Text label;string source, rendered;
        public void Initialize(Text target,string text){label=target;source=text;Refresh();}
        void LateUpdate(){RefreshTranslation();}
        internal void RefreshTranslation()
        {
            if(label.text!=rendered)source=label.text;
            Refresh();
        }
        void Refresh(){rendered=UiLocale.Translate(source);label.text=rendered;}
    }
}
