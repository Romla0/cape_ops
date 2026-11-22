using System;
using System.IO;
using UnityEditor;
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

        static TextureImporterFormat FormatFor(string path, out int maxSize)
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
