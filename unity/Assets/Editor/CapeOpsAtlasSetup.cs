using System;
using System.IO;
using System.Collections.Generic;
using UnityEditor;
using UnityEditor.U2D;
using UnityEngine;

namespace CapeOps.Editor
{
    public static class CapeOpsAtlasSetup
    {
        internal const string ArtRoot = "Assets/Resources/Art/";

        internal static bool IsArtTexture(string path)
        {
            var extension = Path.GetExtension(path);
            return path.StartsWith(ArtRoot, StringComparison.Ordinal) &&
                (extension.Equals(".png", StringComparison.OrdinalIgnoreCase) ||
                 extension.Equals(".webp", StringComparison.OrdinalIgnoreCase));
        }

        internal static TextureImporterFormat FormatFor(string path, out int maxSize)
        {
            var name = Path.GetFileNameWithoutExtension(path);
            // Scene art uses larger blocks; character and event cards use the middle tier.
            if (name.StartsWith("district_", StringComparison.Ordinal) ||
                name.StartsWith("arena_", StringComparison.Ordinal) ||
                name.StartsWith("hq_", StringComparison.Ordinal) ||
                name == "villains" || name == "villains_dark")
            {
                maxSize = 2048;
                return TextureImporterFormat.ASTC_8x8;
            }
            maxSize = 1024;
            if (name.StartsWith("agency_", StringComparison.Ordinal) ||
                name.StartsWith("power_", StringComparison.Ordinal) ||
                name.StartsWith("outcome_", StringComparison.Ordinal) ||
                name.StartsWith("system_", StringComparison.Ordinal))
                return TextureImporterFormat.ASTC_4x4;
            return TextureImporterFormat.ASTC_6x6;
        }

        internal static bool Configure(TextureImporter importer)
        {
            var format = FormatFor(importer.assetPath, out var maxSize);
            var android = importer.GetPlatformTextureSettings("Android");
            var changed = importer.mipmapEnabled || !android.overridden ||
                android.format != format || android.maxTextureSize != maxSize ||
                android.crunchedCompression;
            if (!changed) return false;
            importer.mipmapEnabled = false;
            android.name = "Android";
            android.overridden = true;
            android.format = format;
            android.maxTextureSize = maxSize;
            android.crunchedCompression = false;
            importer.SetPlatformTextureSettings(android);
            return true;
        }

        [MenuItem("CAPE OPS/Apply Android ASTC Import Settings")]
        public static void Apply()
        {
            var count = 0;
            foreach (var guid in AssetDatabase.FindAssets("t:Texture2D", new[] { ArtRoot.TrimEnd('/') }))
            {
                var path = AssetDatabase.GUIDToAssetPath(guid);
                if (!IsArtTexture(path)) continue;
                var importer = AssetImporter.GetAtPath(path) as TextureImporter;
                if (importer == null) throw new InvalidOperationException("Stage 7.a FAIL: missing texture importer: " + path);
                if (Configure(importer)) importer.SaveAndReimport();
                // Re-read persisted settings after import rather than only checking assigned values.
                importer = (TextureImporter)AssetImporter.GetAtPath(path);
                var android = importer.GetPlatformTextureSettings("Android");
                var format = FormatFor(path, out var maxSize);
                if (importer.mipmapEnabled || !android.overridden || android.format != format ||
                    android.maxTextureSize != maxSize || android.crunchedCompression)
                    throw new InvalidOperationException("Stage 7.a FAIL: Android ASTC settings: " + path);
                count++;
            }
            if (count != 118) throw new InvalidOperationException("Stage 7.a FAIL: expected 118 art textures, found " + count);
            AssetDatabase.SaveAssets();
            Debug.Log("Stage 7.a PASS: Android ASTC overrides verified on 118 art textures; mipmaps disabled; source images untouched.");
        }

        [MenuItem("CAPE OPS/Apply Sprite Atlas V2 Groups")]
        public static void ApplyAtlases()
        {
            EditorSettings.spritePackerMode = SpritePackerMode.SpriteAtlasV2;
            const string root = "Assets/Atlases";
            if (!AssetDatabase.IsValidFolder(root)) AssetDatabase.CreateFolder("Assets", "Atlases");
            var groups = new Dictionary<string, List<UnityEngine.Object>>
            {
                { "UI_Atlas", new List<UnityEngine.Object>() },
                { "Heroes_Atlas", new List<UnityEngine.Object>() },
                { "Districts_Atlas", new List<UnityEngine.Object>() },
                { "Cards_Atlas", new List<UnityEngine.Object>() }
            };
            var skipped = 0;
            foreach (var guid in AssetDatabase.FindAssets("t:Texture2D", new[] { ArtRoot.TrimEnd('/') }))
            {
                var path = AssetDatabase.GUIDToAssetPath(guid);
                if (!IsArtTexture(path)) continue;
                var importer = AssetImporter.GetAtPath(path) as TextureImporter;
                // RawImage/Resources.Load<Texture2D> consumers must retain their original imports.
                if (importer == null || importer.textureType != TextureImporterType.Sprite)
                {
                    skipped++;
                    continue;
                }
                var format = FormatFor(path, out _);
                var name = Path.GetFileNameWithoutExtension(path);
                var group = format == TextureImporterFormat.ASTC_8x8 ? "Districts_Atlas" :
                    format == TextureImporterFormat.ASTC_4x4 ? "UI_Atlas" :
                    name.StartsWith("hero_", StringComparison.Ordinal) ||
                    name.StartsWith("boss_", StringComparison.Ordinal) ? "Heroes_Atlas" : "Cards_Atlas";
                groups[group].Add(AssetDatabase.LoadAssetAtPath<Texture2D>(path));
            }
            foreach (var group in groups)
            {
                var path = root + "/" + group.Key + ".spriteatlasv2";
                var asset = File.Exists(path) ? SpriteAtlasAsset.Load(path) : new SpriteAtlasAsset();
                if (asset == null) throw new InvalidOperationException("Stage 7.b FAIL: cannot load " + path);
                try
                {
                    // Preserve any manually added packables when updating an existing atlas.
                    asset.Add(group.Value.ToArray());
                    SpriteAtlasAsset.Save(asset, path);
                }
                finally { UnityEngine.Object.DestroyImmediate(asset); }
                AssetDatabase.ImportAsset(path, ImportAssetOptions.ForceSynchronousImport);
                var importer = AssetImporter.GetAtPath(path) as SpriteAtlasImporter;
                if (importer == null) throw new InvalidOperationException("Stage 7.b FAIL: missing atlas importer: " + path);
                var packing = importer.packingSettings;
                packing.enableRotation = false;
                packing.enableTightPacking = false;
                packing.padding = 4;
                importer.packingSettings = packing;
                var texture = importer.textureSettings;
                texture.generateMipMaps = false;
                importer.textureSettings = texture;
                var android = importer.GetPlatformSettings("Android");
                android.name = "Android";
                android.overridden = true;
                android.format = group.Key == "Districts_Atlas" ? TextureImporterFormat.ASTC_8x8 : TextureImporterFormat.ASTC_6x6;
                android.maxTextureSize = 2048;
                android.crunchedCompression = false;
                importer.SetPlatformSettings(android);
                importer.includeInBuild = true;
                importer.SaveAndReimport();
            }
            AssetDatabase.SaveAssets();
            Debug.Log("Stage 7.b PASS: four Sprite Atlas V2 groups configured; rotation/tight packing disabled; " +
                skipped + " non-Sprite textures preserved (empty groups are intentional).");
        }

        public static void ApplyAtlasesBatch()
        {
            try
            {
                ApplyAtlases();
                CapeOps.Game.MediaVerification.Run();
            }
            catch (Exception error)
            {
                Debug.LogException(error);
                EditorApplication.Exit(1);
            }
        }

        public static void ApplyBatch()
        {
            try
            {
                Apply();
                CapeOps.Game.MediaVerification.Run();
            }
            catch (Exception error)
            {
                Debug.LogException(error);
                EditorApplication.Exit(1);
            }
        }
    }

    // Keep subsequent imports consistent without changing source image bytes or texture types.
    public sealed class CapeOpsAndroidTexturePostprocessor : AssetPostprocessor
    {
        void OnPreprocessTexture()
        {
            if (CapeOpsAtlasSetup.IsArtTexture(assetPath))
                CapeOpsAtlasSetup.Configure((TextureImporter)assetImporter);
        }
    }
}
