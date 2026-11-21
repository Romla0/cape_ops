#!/bin/sh
set -eu
CAPE_OPS_ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
UNITY_EDITOR=${UNITY_EDITOR:-/Applications/Unity/Hub/Editor/6000.1.1f1/Unity.app/Contents/MacOS/Unity}
export CAPE_OPS_ANDROID_SDK=${CAPE_OPS_ANDROID_SDK:-"$HOME/Library/Android/sdk"}
export CAPE_OPS_JDK=${CAPE_OPS_JDK:-/Library/Java/JavaVirtualMachines/openjdk-17.jdk/Contents/Home}
export CAPE_OPS_APK=${CAPE_OPS_APK:-"$CAPE_OPS_ROOT/build/unity/cape-ops-unity-0.1.0.apk"}
CAPE_OPS_LOG=${CAPE_OPS_LOG:-"$CAPE_OPS_ROOT/build/unity/android-build.log"}
mkdir -p "$(dirname -- "$CAPE_OPS_LOG")"
python3 "$CAPE_OPS_ROOT/tools/sync_unity_assets.py" --verify
exec "$UNITY_EDITOR" -batchmode -nographics -quit -buildTarget Android \
    -projectPath "$CAPE_OPS_ROOT/unity" \
    -executeMethod CapeOps.Editor.CapeOpsProjectSetup.BuildAndroidBatch \
    -logFile "$CAPE_OPS_LOG"
