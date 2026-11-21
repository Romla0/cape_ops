#!/bin/bash
set -e

cd "$(dirname "$0")"                       # всегда в папке скрипта
export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 17 2>/dev/null || echo /opt/homebrew/opt/openjdk@17)}"

./gradlew clean assembleDebug

TARGET_DIR="app/build/outputs/apk/debug"
echo "=========================================="
echo " Сборка успешно завершена! Переходим в:"
echo " $PWD/$TARGET_DIR"
echo "=========================================="

cd "$TARGET_DIR"
if command -v open >/dev/null; then open .; else xdg-open . 2>/dev/null || true; fi