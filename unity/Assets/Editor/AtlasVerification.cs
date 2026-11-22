using System;
using System.Collections.Generic;
using System.IO;
using UnityEditor;
using UnityEditor.U2D;
using UnityEngine;

namespace CapeOps.Editor
{
    public static class AtlasVerification
    {
        const long BaselineBytes = 574059783;

        static void Require(bool condition, string message)
        {
            if (!condition) throw new InvalidOperationException("Stage 7.c FAIL: " + message);
        }

        // Throws on failure; leaves process lifetime and APK builds to the caller.
        public static void Verify()
        {
            Require(EditorSettings.spritePackerMode == SpritePackerMode.SpriteAtlasV2, "Sprite Atlas V2 is disabled");
            foreach (var name in new[] { "UI", "Heroes", "Districts", "Cards" })
            {
                var path = "Assets/Atlases/" + name + "_Atlas.spriteatlasv2";
                var importer = AssetImporter.GetAtPath(path) as SpriteAtlasImporter;
                Require(importer != null, "missing atlas importer: " + path);
                var packing = importer.packingSettings;
                var android = importer.GetPlatformSettings("Android");
                var expected = name == "Districts" ? TextureImporterFormat.ASTC_8x8 : TextureImporterFormat.ASTC_6x6;
                Require(!packing.enableRotation && !packing.enableTightPacking && importer.includeInBuild &&
                    !importer.textureSettings.generateMipMaps && android.overridden && android.format == expected &&
                    android.maxTextureSize == 2048 && !android.crunchedCompression, "atlas settings: " + path);
            }

            var count = 0;
            foreach (var guid in AssetDatabase.FindAssets("t:Texture2D", new[] { CapeOpsAtlasSetup.ArtRoot.TrimEnd('/') }))
            {
                var path = AssetDatabase.GUIDToAssetPath(guid);
                if (!CapeOpsAtlasSetup.IsArtTexture(path)) continue;
                var importer = AssetImporter.GetAtPath(path) as TextureImporter;
                Require(importer != null, "missing texture importer: " + path);
                var android = importer.GetPlatformTextureSettings("Android");
                var format = CapeOpsAtlasSetup.FormatFor(path, out var maxSize);
                Require(!importer.mipmapEnabled && android.overridden && android.format == format &&
                    android.maxTextureSize == maxSize && !android.crunchedCompression, "texture override: " + path);
                count++;
            }
            Require(count == 118, "expected 118 art textures, found " + count);

            var errors = new List<string>();
            Application.LogCallback capture = (message, trace, type) =>
            {
                if (type == LogType.Error || type == LogType.Exception || type == LogType.Assert)
                    errors.Add(message);
            };
            Application.logMessageReceived += capture;
            try { SpriteAtlasUtility.PackAllAtlases(BuildTarget.Android, false); }
            finally { Application.logMessageReceived -= capture; }
            Require(errors.Count == 0, "Android atlas packing errors: " + string.Join("; ", errors));
            Debug.Log("Stage 8.a PASS: atlas packing and 118 ASTC texture overrides");
        }

        public static void Run()
        {
            try
            {
                Verify();
                CapeOps.Game.MediaVerification.Verify();
                CapeOpsProjectSetup.BuildAndroidBatch();
                var pathOverride = Environment.GetEnvironmentVariable("CAPE_OPS_APK");
                var apk = Path.GetFullPath(string.IsNullOrEmpty(pathOverride)
                    ? Path.Combine(Application.dataPath, "../../build/unity/cape-ops-unity-0.1.0.apk") : pathOverride);
                var bytes = new FileInfo(apk).Length;
                var delta = bytes - BaselineBytes;
                Debug.Log(string.Format(System.Globalization.CultureInfo.InvariantCulture,
                    "Stage 7.c PASS: V2 atlas packing completed with 0 errors (empty groups allowed); 118 ASTC textures; media parity; ARM64/IL2CPP APK: {0}; size {1} bytes; Stage 6 baseline {2} bytes; change {3:+0;-0;0} bytes ({4:+0.00;-0.00;0.00}%).",
                    apk, bytes, BaselineBytes, delta, 100.0 * delta / BaselineBytes));
            }
            catch (Exception error)
            {
                Debug.LogException(error);
                EditorApplication.Exit(1);
            }
        }
    }
}
