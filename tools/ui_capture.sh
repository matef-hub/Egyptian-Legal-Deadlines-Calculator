#!/usr/bin/env bash
# Runs the UI capture test on the emulator at a few screen sizes and font
# scales and pulls the PNGs into shots/. Called by the verification workflow.
set -u

PACKAGE=com.ateflaw.legaldeadlines.legalreview
APK=app/build/outputs/apk/debug/app-debug.apk
TEST_APK=app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
TEST_CLASS=com.ateflaw.legaldeadlines.presentation.UiCaptureTest
RUNNER="$PACKAGE.test/androidx.test.runner.AndroidJUnitRunner"

adb install -r -t "$APK" || exit 1
adb install -r -t "$TEST_APK" || exit 1

mkdir -p shots
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

run_case() {
  name="$1"; size="$2"; density="$3"; font="$4"
  echo "== $name: $size at ${density}dpi, font_scale $font"
  adb shell wm size "$size"
  adb shell wm density "$density"
  adb shell settings put system font_scale "$font"
  adb shell wm size
  adb shell wm density
  adb shell pm clear "$PACKAGE" >/dev/null 2>&1
  sleep 2
  adb shell am instrument -w -e class "$TEST_CLASS" "$RUNNER" | tail -n 12
  mkdir -p "shots/$name"
  adb pull "/sdcard/Android/data/$PACKAGE/files/shots" "shots/$name"
  adb shell wm size reset
  adb shell wm density reset
  adb shell settings put system font_scale 1.0
  ls -l "shots/$name"
}

run_case a35 1080x2340 440 1.0
run_case narrow 880x1560 440 1.0
run_case a35_font130 1080x2340 440 1.3
run_case narrow_font200 880x1560 440 2.0

echo "== captured:"
find shots -name '*.png' | sort
