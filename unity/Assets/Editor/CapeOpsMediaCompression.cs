using System;
using System.IO;
using CapeOps.Game;
using UnityEditor;
using UnityEngine;

namespace CapeOps.Editor
{
    public static class CapeOpsMediaCompression
    {
        internal const string MusicPath = "Assets/Resources/Audio/priority_response.mp3";

        internal static bool Configure(AudioImporter importer)
        {
            var settings = importer.GetOverrideSampleSettings("Android");
            if (importer.ContainsSampleSettingsOverride("Android") &&
                settings.compressionFormat == AudioCompressionFormat.Vorbis &&
                settings.loadType == AudioClipLoadType.Streaming &&
                settings.sampleRateSetting == AudioSampleRateSetting.PreserveSampleRate &&
                Mathf.Approximately(settings.quality, 0.5f) && !settings.preloadAudioData)
                return false;
            settings.compressionFormat = AudioCompressionFormat.Vorbis;
            settings.loadType = AudioClipLoadType.Streaming;
            settings.sampleRateSetting = AudioSampleRateSetting.PreserveSampleRate;
            settings.quality = 0.5f;
            settings.preloadAudioData = false;
            if (!importer.SetOverrideSampleSettings("Android", settings))
                throw new InvalidOperationException("Stage 8.b FAIL: could not set Android music override");
            return true;
        }

        [MenuItem("CAPE OPS/Apply Android Music Compression")]
        public static void Apply()
        {
            var importer = AssetImporter.GetAtPath(MusicPath) as AudioImporter;
            if (importer == null) throw new InvalidOperationException("Stage 8.b FAIL: missing music importer");
            if (Configure(importer)) importer.SaveAndReimport();
            importer = (AudioImporter)AssetImporter.GetAtPath(MusicPath);
            if (Configure(importer))
                throw new InvalidOperationException("Stage 8.b FAIL: Android music settings did not persist");
            AssetDatabase.SaveAssets();
            MediaVerification.Verify();
            Debug.Log("Stage 8.b PASS: Android music Vorbis quality 0.5, Streaming, preload disabled; source bytes verified");
            foreach (var path in new[] { MusicPath,
                "Assets/StreamingAssets/hero_motion_volt_runner.mp4",
                "Assets/StreamingAssets/hero_motion_cyber_owl.mp4" })
                Debug.Log("Stage 8.b PASS: source audit " + path + " = " + new FileInfo(path).Length + " bytes; videos retained as byte-identical StreamingAssets");
        }

        public static void ApplyBatch()
        {
            try { Apply(); }
            catch (Exception error)
            {
                Debug.LogException(error);
                EditorApplication.Exit(1);
                return;
            }
            EditorApplication.Exit(0);
        }
    }

    public sealed class CapeOpsAndroidAudioPostprocessor : AssetPostprocessor
    {
        void OnPreprocessAudio()
        {
            if (assetPath == CapeOpsMediaCompression.MusicPath)
                CapeOpsMediaCompression.Configure((AudioImporter)assetImporter);
        }
    }
}
