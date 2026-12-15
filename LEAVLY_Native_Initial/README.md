# LEAVLY Android v0.4.0 — checkpoint 2 (Build 5 source)

Cumulative Android-only source update based on checkpoint 1. Version name 0.4.0, version code 5. No iOS changes. Existing exchange rules, persistence and previous locators are preserved. Provisional logo, adaptive icon, animated launch, onboarding and local demo sign-in from checkpoint 1 are included.

## Upload / build using the existing repository

1. Download and extract this archive. It contains `LEAVLY_Native_Initial/android/`, `qa/` and `tests/`.
2. In the LEAVLY GitHub repository, create/select a development branch (e.g. `v0.4.0-android`) from main using the GitHub web UI. Keep main and v0.3.0 untouched.
3. Merge the extracted `LEAVLY_Native_Initial` contents into the existing same-named directory. Do not delete `ios/`, `.github/`, or other repository content. Commit the updated files to the development branch. The existing push workflow builds both platforms; use the Android artifact for this checkpoint.
4. Check Actions → LEAVLY Native Builds → latest run → Android job. Existing CI uses JDK 17, SDK 35, Gradle 8.11.1. The Android artifact contains the debug APK only after a successful job.

## Checkpoint 2 additions
- Branded app bar and refreshed Material 3 dashboard cards, typography, buttons and quick actions.
- Animated balance presentation on dashboard and payments; final amounts come from the existing engine.
- Tab fade, animated transaction success/error feedback and Android haptics.
- System/light/dark appearance with migration of prior preference and legacy locator retained.
- Narrow-screen stacked metrics, three appearance locators, updated fresh-install Android Appium smoke entry and QA checklist.

The existing Compose BOM and SDK are retained to minimize build risk. These are expressive-style changes, not yet a migration to the official Material 3 Expressive APIs. All source UI changes remain uncompiled and untested on a device. Local JVM rule tests, enrollment and preference tests are separate from Android compilation. See tests/RESULTS_V04.txt.

## Remaining v0.4.0 scope
Full Material 3 Expressive APIs, native notification center/FCM, verified employee authentication/recovery, biometrics, goals, analytics, recommendations, widgets, Wear OS, shortcuts, final Figma/DFD sync, and comprehensive QA. No new release version is introduced. Real identity, notifications and settlement require approved service configuration. This remains a local demo.
