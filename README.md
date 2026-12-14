# Sound Keys / أزرار الصوت

A tiny Android app that puts a floating button on top of every app so you can change the
phone's sound channels when the physical volume buttons stop working.

- Kotlin, `minSdk 24`, `targetSdk 34`, no third-party libraries
- No internet permission, no ads, no tracking, no analytics
- Arabic and English UI (in-app language switch), RTL aware
- 4 sliders: media, ring, notifications, alarms — plus mute / vibrate / silent
- Draggable floating button: size, opacity and position are customisable
- Foreground service with one quiet notification, optional start after reboot

## Build

```bash
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

The debug APK is signed with the standard Android debug key, so it installs directly.
CI (GitHub Actions) builds the APK and runs it on an Android emulator; the screenshots and
logcat end up in `ci/` on the `main` branch.

## Permissions

| Permission | Why |
| --- | --- |
| `SYSTEM_ALERT_WINDOW` | draw the floating button above other apps |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | keep the button alive in the background |
| `POST_NOTIFICATIONS` | show the single service notification (Android 13+) |
| `RECEIVE_BOOT_COMPLETED` | bring the button back after a reboot |
| `MODIFY_AUDIO_SETTINGS` | change stream volumes |
| `ACCESS_NOTIFICATION_POLICY` | let the "Silent" button work after the user allows Do Not Disturb access |

## Install

1. Open `soundkeys-debug.apk` on the phone and allow "install unknown apps" for your file manager.
2. Open the app, tap "منح الصلاحية" / "Grant permission" and turn on "Display over other apps".
3. Tap the switch to start the floating button.

Telegram channel: <https://t.me/Easycash26> (change it in `Links.kt`).
