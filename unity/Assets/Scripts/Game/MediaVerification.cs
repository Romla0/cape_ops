#if UNITY_EDITOR
using System;
using System.IO;
using System.Linq;
using UnityEngine;

namespace CapeOps.Game
{
    public static class MediaVerification
    {
        static void Require(bool value, string message)
        {
            if (!value) throw new InvalidOperationException("Stage 5.i FAIL: " + message);
        }
        static void Compare(string source, string target)
        {
            Require(File.Exists(target), "missing media " + target);
            Require(File.ReadAllBytes(source).SequenceEqual(File.ReadAllBytes(target)), "Android bytes differ: " + target);
        }
        public static void Run()
        {
            try
            {
                var repository = Path.GetFullPath(Path.Combine(Application.dataPath, "../.."));
                var reference = Path.Combine(repository, "app/src/main/res");
                // Android art sources include WebP files converted to PNG for Unity.
                var imageDirectory = Path.Combine(repository, "art/source");
                var images = Directory.GetFiles(imageDirectory).Where(path =>
                    string.Equals(Path.GetExtension(path), ".png", StringComparison.OrdinalIgnoreCase) ||
                    string.Equals(Path.GetExtension(path), ".webp", StringComparison.OrdinalIgnoreCase)).ToArray();
                Require(images.Length == 118, "expected 118 Android source images in " + imageDirectory + ", actual " + images.Length);
                var importedCount = Resources.LoadAll<Texture2D>("Art").Length;
                Require(importedCount == images.Length, "expected " + images.Length + " imported images, actual " + importedCount);
                foreach (var source in images)
                {
                    var name = Path.GetFileNameWithoutExtension(source);
                    var target = Path.Combine(Application.dataPath, "Resources/Art", name + ".png");
                    Require(File.Exists(target), "missing media " + target);
                    if (string.Equals(Path.GetExtension(source), ".png", StringComparison.OrdinalIgnoreCase))
                        Compare(source, target);
                    var texture = Resources.Load<Texture2D>("Art/" + name);
                    Require(texture != null && texture.width > 0 && texture.height > 0, "image import " + name);
                }
                Compare(Path.Combine(reference, "raw/priority_response.mp3"), Path.Combine(Application.dataPath, "Resources/Audio/priority_response.mp3"));
                Require(Resources.Load<AudioClip>("Audio/priority_response") != null, "music import");
                foreach (var hero in new[] { "volt_runner", "cyber_owl" })
                {
                    var filename = "hero_motion_" + hero + ".mp4";
                    Compare(Path.Combine(reference, "raw", filename), Path.Combine(Application.streamingAssetsPath, filename));
                }
                var roster = File.ReadAllText(Path.Combine(Application.dataPath, "Scripts/UI/CapeOpsPlayable.cs"));
                Require(roster.Contains("ShowVideo(\"volt_runner\",false)") && roster.Contains("ShowVideo(\"cyber_owl\",true)"), "Android motion availability and loop settings");
                Debug.Log("Stage 5.i PASS: 118 source images imported (PNG bytes match; WebP conversions present); music and two videos match source bytes; imports and motion bindings verified");
                UnityEditor.EditorApplication.Exit(0);
            }
            catch (Exception error) { Debug.LogException(error); UnityEditor.EditorApplication.Exit(1); }
        }
    }
}
#endif
