using System;
using System.IO;
using CapeOps.UI;
using UnityEditor;
using UnityEditor.Build;
using UnityEditor.Build.Reporting;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.Rendering;

namespace CapeOps.Editor
{
    public static class CapeOpsProjectSetup
    {
        [MenuItem("CAPE OPS/Setup Project")]
        public static void Setup()
        {
            PlayerSettings.companyName = "Cape Ops";
            PlayerSettings.productName = "CAPE OPS Unity";
            PlayerSettings.bundleVersion = "0.1.0";
            PlayerSettings.SetApplicationIdentifier(NamedBuildTarget.Android, "com.capeops.unity");
            PlayerSettings.defaultInterfaceOrientation = UIOrientation.Portrait;
            PlayerSettings.allowedAutorotateToPortrait = true;
            ConfigureScene();
        }
        static void ConfigureScene()
        {
            PlayerSettings.allowedAutorotateToPortraitUpsideDown = false;
            PlayerSettings.allowedAutorotateToLandscapeLeft = false;
            PlayerSettings.allowedAutorotateToLandscapeRight = false;
            PlayerSettings.defaultScreenWidth = 430;
            PlayerSettings.defaultScreenHeight = 932;
            PlayerSettings.Android.minSdkVersion = AndroidSdkVersions.AndroidApiLevel26;
            PlayerSettings.Android.targetSdkVersion = AndroidSdkVersions.AndroidApiLevel35;
            PlayerSettings.Android.bundleVersionCode = 1;
            PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64;
            PlayerSettings.SetScriptingBackend(NamedBuildTarget.Android, ScriptingImplementation.IL2CPP);
            PlayerSettings.SetApiCompatibilityLevel(NamedBuildTarget.Android, ApiCompatibilityLevel.NET_Standard);
            PlayerSettings.stripEngineCode = false;
            PlayerSettings.SetUseDefaultGraphicsAPIs(BuildTarget.Android, false);
            PlayerSettings.SetGraphicsAPIs(BuildTarget.Android, new[] { GraphicsDeviceType.OpenGLES3 });
            var scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);
            new GameObject("CAPE OPS", typeof(CapeOpsBootstrap));
            const string scenePath = "Assets/Scenes/CapeOps.unity";
            Directory.CreateDirectory("Assets/Scenes");
            EditorSceneManager.SaveScene(scene, scenePath);
            EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene(scenePath, true) };
            AssetDatabase.SaveAssets();
            Debug.Log("CAPE OPS SETUP PASSED: portrait scene configured.");
        }
        public static void SetupBatch() => Setup();
        public static void BuildAndroidBatch()
        {
            Setup();
            var sdk = Environment.GetEnvironmentVariable("CAPE_OPS_ANDROID_SDK");
            var jdk = Environment.GetEnvironmentVariable("CAPE_OPS_JDK");
            var ndk = Environment.GetEnvironmentVariable("CAPE_OPS_ANDROID_NDK");
            if (!string.IsNullOrEmpty(sdk)) UnityEditor.Android.AndroidExternalToolsSettings.sdkRootPath = sdk;
            if (!string.IsNullOrEmpty(jdk)) UnityEditor.Android.AndroidExternalToolsSettings.jdkRootPath = jdk;
            if (!string.IsNullOrEmpty(ndk)) UnityEditor.Android.AndroidExternalToolsSettings.ndkRootPath = ndk;
            CapeOpsVerification.VerifyBatch();
            var path = Environment.GetEnvironmentVariable("CAPE_OPS_APK");
            if (string.IsNullOrEmpty(path)) path = Path.Combine(Application.dataPath, "../../build/unity/cape-ops-unity-0.1.0.apk");
            path = Path.GetFullPath(path);
            if (!string.Equals(Path.GetExtension(path), ".apk", StringComparison.OrdinalIgnoreCase))
                throw new InvalidOperationException("CAPE OPS APK build requires an .apk output path.");
            Directory.CreateDirectory(Path.GetDirectoryName(path));
            EditorUserBuildSettings.buildAppBundle = false;
            var report = BuildPipeline.BuildPlayer(new BuildPlayerOptions
            {
                scenes = new[] { "Assets/Scenes/CapeOps.unity" }, locationPathName = path,
                target = BuildTarget.Android, options = BuildOptions.Development | BuildOptions.CleanBuildCache
            });
            if (report.summary.result != BuildResult.Succeeded || !File.Exists(path) || new FileInfo(path).Length == 0)
                throw new InvalidOperationException("CAPE OPS APK build failed: " + report.summary.result);
            Debug.Log("CAPE OPS APK BUILD PASS: " + path + " (" + report.summary.totalSize + " bytes; ARM64/IL2CPP)");
        }
    }
}
