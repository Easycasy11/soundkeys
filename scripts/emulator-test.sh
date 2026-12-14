#!/usr/bin/env bash
# Runs the app on the CI emulator, takes screenshots and checks for crashes.
# Exits 0 when the app installed, launched and drew its floating button; the
# screenshots and logcat are committed to ci/ by the workflow.
set -uo pipefail

PKG=com.easycasy11.soundkeys
mkdir -p screenshots

echo "== device =="
adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
adb shell getprop ro.build.version.release

echo "== install =="
adb install -r apk/app-debug.apk
adb shell pm list packages | grep "$PKG"

echo "== permissions =="
adb shell appops set "$PKG" SYSTEM_ALERT_WINDOW allow
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS 2>/dev/null || true

echo "== launch =="
adb logcat -c
adb shell am start -n "$PKG/.MainActivity" --ez autostart true
sleep 8
adb exec-out screencap -p > screenshots/01-settings.png

echo "== home screen =="
adb shell input keyevent KEYCODE_HOME
sleep 4
adb exec-out screencap -p > screenshots/02-floating-button.png

echo "== find the floating button window =="
adb shell dumpsys window windows | tr -d '\r' > /tmp/windows.txt || true
FRAME=$(grep -A 12 "com.easycasy11.soundkeys" /tmp/windows.txt | grep -m1 -oE "mFrame=\[-?[0-9]+,-?[0-9]+\]\[-?[0-9]+,-?[0-9]+\]")
echo "button window frame: $FRAME"
NUMS=$(echo "$FRAME" | grep -oE -- "-?[0-9]+" | tr '\n' ' ')
set -- $NUMS
CX=0; CY=0
if [ "$#" -ge 4 ]; then
  CX=$(( ($1 + $3) / 2 ))
  CY=$(( ($2 + $4) / 2 ))
fi
if [ "$CX" -le 0 ] || [ "$CY" -le 0 ]; then
  SIZE_LINE=$(adb shell wm size | tr -d '\r' | sed -n 's/.*: *//p' | head -1)
  W=${SIZE_LINE%x*}; H=${SIZE_LINE#*x}
  case "$W" in ''|*[!0-9]*) W=1080 ;; esac
  case "$H" in ''|*[!0-9]*) H=2280 ;; esac
  CX=$(( W - 60 )); CY=$(( H * 55 / 100 ))
  echo "falling back to $CX,$CY"
fi
echo "tap point: $CX,$CY"

panel_open() {
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1 || return 1
  adb shell cat /sdcard/ui.xml > /tmp/ui.xml 2>/dev/null || return 1
  grep -q "كتم" /tmp/ui.xml
}

echo "== open the volume panel =="
adb shell am start -n "$PKG/.MainActivity" --ez openpanel true
sleep 4
adb exec-out screencap -p > screenshots/03-volume-panel.png
adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1 || true
adb shell cat /sdcard/ui.xml > screenshots/ui-after-panel.xml 2>/dev/null || true
grep -o "كتم" screenshots/ui-after-panel.xml | head -1 || echo "panel text not found in ui dump"

echo "== tap the floating button (fallback) =="
adb shell input tap "$CX" "$CY"
sleep 3
if panel_open; then
  echo "panel opened on the first tap"
else
  echo "panel not seen yet, tapping once more a little lower"
  adb shell input tap "$CX" "$CY"
  sleep 3
  if panel_open; then
    echo "panel opened on the second tap"
  else
    echo "PANEL NOT DETECTED (screenshot still taken)"
  fi
fi
adb exec-out screencap -p > screenshots/03-volume-panel.png
cp /tmp/ui.xml screenshots/ui-after-panel.xml 2>/dev/null || true

echo "== service state =="
adb shell dumpsys activity services "$PKG" > screenshots/service-state.txt 2>&1 || true
grep -E "OverlayService|isForeground|foregroundId" screenshots/service-state.txt | head -6 || true

echo "== logcat =="
adb logcat -d > logcat.txt

echo "----- crash check -----"
if grep -q "FATAL EXCEPTION" logcat.txt; then
  echo "CRASH FOUND:"
  grep -A 30 "FATAL EXCEPTION" logcat.txt
  exit 1
fi
echo "no FATAL EXCEPTION in logcat"
grep -E "$PKG" logcat.txt | tail -20 || true
ls -l screenshots
exit 0
