#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROJECT="$ROOT/independent-player"
APK="$PROJECT/app/build/outputs/apk/debug/app-debug.apk"
AAPT="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}/build-tools/35.0.0/aapt"
OUT="$ROOT/dist"

cd "$PROJECT"
echo "== Java =="
java -version
echo "== Gradle =="
gradle --version
echo "== Android SDK =="
test -x "$AAPT"
"$AAPT" version

echo "== Building UMUT TV 1.8.53 =="
gradle --no-daemon --stacktrace assembleDebug

test -s "$APK"
echo "== Verifying package/version =="
BADGING="$("$AAPT" dump badging "$APK")"
printf '%s\n' "$BADGING" | grep -F "package: name='com.canlitv.independent' versionCode='77' versionName='1.8.53'"

mkdir -p "$OUT"
cp "$APK" "$OUT/UMUT-TV-debug-APK-v1.8.53-code77.apk"
(
  cd "$ROOT"
  git archive --format=zip --output="$OUT/UMUT-TV-source-v1.8.53-code77.zip" HEAD
)

echo "== Build complete =="
sha256sum "$OUT/UMUT-TV-debug-APK-v1.8.53-code77.apk"
ls -lh "$OUT/UMUT-TV-debug-APK-v1.8.53-code77.apk" "$OUT/UMUT-TV-source-v1.8.53-code77.zip"
