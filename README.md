# Auto Ad Watcher (Android)

A starter Android Studio project for an app-specific rewarded-ad prompt watcher.

## What it does
- Lets the user choose installed launchable apps.
- Provides a master ON/OFF switch.
- Uses Android Accessibility Service events to look for text commonly associated with opt-in rewarded ads.
- Sends a notification when a possible rewarded-ad prompt or completion message is detected.
- After recognizable completion text appears, attempts to tap only a visible, enabled, explicitly labeled Close / Close ad / Dismiss / Done control.

## Important limitation
This build does **not** click ad prompts, simulate ad views, or claim rewards. Ad engagement remains a real user action. After recognizable completion text appears, it attempts to tap only an explicitly labeled Close / Close ad / Dismiss / Done control. It will not click Watch, Claim, Continue, or ad creative. Detection is heuristic: apps use different wording and may render ad content in ways Accessibility cannot inspect. If completion text is absent or the close control is not exposed to Accessibility, it will not auto-close.

## Build
1. Open this folder in Android Studio (current stable version).
2. Allow Gradle sync to finish.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the debug APK on your Android device.
5. Open Auto Ad Watcher, select the apps, and turn on the master switch.
6. In Android Settings > Accessibility > Installed apps/services, enable Auto Ad Watcher.

## Notes
- Android may pause or restrict background services depending on battery settings.
- The Accessibility service can inspect visible UI text in selected apps. Only enable it if you are comfortable granting that access.
- The service checks the master switch and selected-app list before processing events.
- Android 13+ requires notification permission for alerts.
