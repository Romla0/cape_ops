using System;
using CapeOps.Game;
using UnityEditor;
using UnityEngine;

namespace CapeOps.Editor
{
    public static class CapeOpsSmokeSuite
    {
        public static void RunAll()
        {
            var current = "core verification and dice parity";
            string loggedError = null;
            Application.LogCallback rejectErrors = (message, trace, type) =>
            {
                if (type == LogType.Error || type == LogType.Exception || type == LogType.Assert)
                    loggedError = loggedError ?? message;
            };
            Application.logMessageReceived += rejectErrors;
            Action<Action> check = verify =>
            {
                verify();
                if (loggedError != null) throw new InvalidOperationException(loggedError);
            };
            try
            {
                current = "P1 branding and shell";
                check(CapeOpsBranding.Verify);
                check(CapeOpsVerification.VerifyBatch);
                current = "gameplay parity";
                check(GameplayParityVerification.VerifyBatch);
                current = "save roundtrip and upgrade";
                check(CapeOpsVerification.VerifyGameSaveBatch);
                current = "localization";
                check(LocalizationVerification.Verify);
                current = "media";
                check(MediaVerification.Verify);
                current = "atlas and ASTC";
                check(AtlasVerification.Verify);
            }
            catch (Exception error)
            {
                Application.logMessageReceived -= rejectErrors;
                Debug.LogError("Stage 8.a FAIL: " + current);
                Debug.LogException(error);
                EditorApplication.Exit(1);
                return;
            }
            Application.logMessageReceived -= rejectErrors;
            Debug.Log("Stage 8.a PASS: unified smoke suite completed all checks");
            EditorApplication.Exit(0);
        }
    }
}
