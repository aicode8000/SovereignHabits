#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOG_DIR="$ROOT_DIR/tools/logs"
TIMESTAMP="$(date +"%Y%m%d_%H%M%S")"
LOG_PATH="$LOG_DIR/webdav_smoke_${TIMESTAMP}.log"

mkdir -p "$LOG_DIR"

echo "==> Building debug APKs"
(cd "$ROOT_DIR" && ./gradlew :uhabits-android:assembleDebug :uhabits-android:assembleDebugAndroidTest)

APK_PATH="$ROOT_DIR/uhabits-android/build/outputs/apk/debug/uhabits-android-debug.apk"
TEST_APK_PATH="$ROOT_DIR/uhabits-android/build/outputs/apk/androidTest/debug/uhabits-android-debug-androidTest.apk"
if [[ ! -f "$APK_PATH" ]]; then
  echo "APK not found at $APK_PATH"
  exit 1
fi
if [[ ! -f "$TEST_APK_PATH" ]]; then
  echo "Test APK not found at $TEST_APK_PATH"
  exit 1
fi

ADB_BIN="${ADB_PATH:-}"
if [[ -z "$ADB_BIN" ]]; then
  if command -v adb >/dev/null 2>&1; then
    ADB_BIN="adb"
  elif [[ -n "${ANDROID_HOME:-}" && -x "${ANDROID_HOME}/platform-tools/adb" ]]; then
    ADB_BIN="${ANDROID_HOME}/platform-tools/adb"
  elif [[ -n "${ANDROID_SDK_ROOT:-}" && -x "${ANDROID_SDK_ROOT}/platform-tools/adb" ]]; then
    ADB_BIN="${ANDROID_SDK_ROOT}/platform-tools/adb"
  fi
fi

if [[ -z "$ADB_BIN" ]]; then
  echo "adb not found. Set PATH to include adb or set ADB_PATH, ANDROID_HOME, or ANDROID_SDK_ROOT."
  exit 1
fi

echo "==> Installing APK"
"$ADB_BIN" install -r -d "$APK_PATH"
echo "==> Installing test APK"
"$ADB_BIN" install -r -d "$TEST_APK_PATH"

PACKAGE="org.isoron.uhabits"
TEST_PACKAGE="${PACKAGE}.test"
RUNNER="androidx.test.runner.AndroidJUnitRunner"
TEST_CLASS="org.isoron.uhabits.webdav.WebDavSettingsSmokeTest"

echo "==> Clearing logcat"
"$ADB_BIN" logcat -c

echo "==> Running WebDAV smoke test"
if "$ADB_BIN" shell am instrument -w \
  -e WEBDAV_URL "${WEBDAV_URL:-}" \
  -e WEBDAV_USER "${WEBDAV_USER:-}" \
  -e WEBDAV_PASS "${WEBDAV_PASS:-}" \
  -e class "$TEST_CLASS" \
  "${TEST_PACKAGE}/${RUNNER}" \
  | tee "$LOG_PATH"; then
  if rg -n "FAILURES!!!|INSTRUMENTATION_FAILED|java.lang.AssertionError|UiObjectNotFoundException" "$LOG_PATH" >/dev/null 2>&1; then
    echo "==> Smoke test failed. Recent failure lines:"
    rg -n "FAILURES!!!|INSTRUMENTATION_FAILED|java.lang.AssertionError|UiObjectNotFoundException|FATAL EXCEPTION|WebDavSettingsSmokeTest" "$LOG_PATH" || true
    exit 1
  fi
  echo "==> Smoke test completed"
else
  echo "==> Smoke test failed. Recent failure lines:"
  rg -n "FAILURES!!!|java.lang.AssertionError|Process crashed|FATAL EXCEPTION|WebDavSettingsSmokeTest" "$LOG_PATH" || true
  exit 1
fi
