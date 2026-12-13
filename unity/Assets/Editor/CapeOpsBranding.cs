using System;
using System.IO;
using System.Reflection;
using CapeOps.Core;
using CapeOps.UI;
using UnityEditor;
using UnityEditor.Android;
using UnityEditor.Build;
using UnityEngine;
using UnityEngine.UI;

namespace CapeOps.Editor
{
    public static class CapeOpsBranding
    {
        const string Folder = "Assets/Branding";
        public static void Apply()
        {
            PlayerSettings.productName = "CAPE OPS";
            var art = AssetDatabase.LoadAssetAtPath<Texture2D>("Assets/Resources/Art/cape_ops_launcher_art.png");
            if (art == null) throw new InvalidOperationException("P1 FAIL: original launcher art missing");
            if (!AssetDatabase.IsValidFolder(Folder)) AssetDatabase.CreateFolder("Assets", "Branding");
            var foreground = Layer(art, "Foreground", true);
            var background = Layer(art, "Background", false);
            foreach (var kind in new[] { AndroidPlatformIconKind.Adaptive, AndroidPlatformIconKind.Legacy, AndroidPlatformIconKind.Round })
            {
                var icons = PlayerSettings.GetPlatformIcons(NamedBuildTarget.Android, kind);
                if (icons.Length == 0) throw new InvalidOperationException("P1 FAIL: Android icon slots unavailable; use -buildTarget Android");
                foreach (var icon in icons)
                    if (kind == AndroidPlatformIconKind.Adaptive) icon.SetTextures(new[] { background, foreground });
                    else icon.SetTexture(art);
                PlayerSettings.SetPlatformIcons(NamedBuildTarget.Android, kind, icons);
            }
            AssetDatabase.SaveAssets();
        }
        static Texture2D Layer(Texture2D art, string name, bool foreground)
        {
            string path = Folder + "/Launcher" + name + ".asset";
            var existing = AssetDatabase.LoadAssetAtPath<Texture2D>(path);
            if (existing != null) return existing;
            const int size = 432, inset = 26;
            var texture = new Texture2D(size, size, TextureFormat.RGBA32, false);
            var pixels = new Color[size * size];
            for (int i = 0; i < pixels.Length; i++) pixels[i] = foreground ? Color.clear : new Color32(5,45,52,255);
            texture.SetPixels(pixels);
            if (foreground)
            {
                var previous = RenderTexture.active;
                var target = RenderTexture.GetTemporary(size - inset*2, size - inset*2, 0);
                try
                {
                    Graphics.Blit(art, target); RenderTexture.active = target;
                    texture.ReadPixels(new Rect(0,0,target.width,target.height), inset, inset);
                }
                finally { RenderTexture.active = previous; RenderTexture.ReleaseTemporary(target); }
            }
            texture.Apply(); texture.name = "CAPE OPS " + name;
            AssetDatabase.CreateAsset(texture, path);
            return texture;
        }
        public static void Verify()
        {
            Apply();
            if (PlayerSettings.productName != "CAPE OPS") throw new InvalidOperationException("P1 FAIL: app name");
            foreach (var kind in new[] { AndroidPlatformIconKind.Adaptive, AndroidPlatformIconKind.Legacy })
                foreach (var icon in PlayerSettings.GetPlatformIcons(NamedBuildTarget.Android, kind))
                    for (int layer = 0; layer < (kind == AndroidPlatformIconKind.Adaptive ? 2 : 1); layer++)
                        if (icon.GetTexture(layer) == null) throw new InvalidOperationException("P1 FAIL: launcher layer");
            var go = new GameObject("P1 shell verification");
            go.SetActive(false);
            try
            {
                var bootstrap = go.AddComponent<CapeOpsBootstrap>();
                var shellObject = new GameObject("Shell", typeof(RectTransform));
                shellObject.transform.SetParent(go.transform, false);
                var flags = BindingFlags.Instance | BindingFlags.NonPublic;
                var type = typeof(CapeOpsBootstrap);
                type.GetField("shell", flags).SetValue(bootstrap, shellObject.GetComponent<RectTransform>());
                type.GetField("font", flags).SetValue(bootstrap, Resources.GetBuiltinResource<Font>("LegacyRuntime.ttf"));
                type.GetField("state", flags).SetValue(bootstrap, new CampaignState { cash = 123, reputation = 45 });
                type.GetField("view", flags).SetValue(bootstrap, "home");
                type.GetMethod("RebuildShell", flags).Invoke(bootstrap, null);
                if (go.GetComponentsInChildren<Button>(true).Length != 3) throw new InvalidOperationException("P1 FAIL: three shell tabs required");
                foreach (var label in go.GetComponentsInChildren<Text>(true))
                    if (label.fontSize < 12 || label.resizeTextMinSize < 12) throw new InvalidOperationException("P1 FAIL: label minimum");
                if (shellObject.transform.Find("Resource HUD") == null || shellObject.transform.Find("Bottom tabs") == null)
                    throw new InvalidOperationException("P1 FAIL: persistent shell missing");
            }
            finally { UnityEngine.Object.DestroyImmediate(go); }
            Debug.Log("Stage P1 PASS: Android branding, launcher layers, resource HUD, three tabs and typography");
        }
    }
}
