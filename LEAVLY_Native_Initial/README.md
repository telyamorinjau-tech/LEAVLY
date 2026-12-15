# LEAVLY Android / Wear OS v0.4.0 — Build 8 source candidate

This cumulative Android-only package supersedes Build 7. No iOS source changes. It includes the glass-inspired launch animation, adaptive icon, local sample-account onboarding, dashboard, exchange flows, Material 3 Expressive theme, native and in-app notifications, FCM client, biometric app lock, goals, analytics, recommendations, widgets, shareable receipts, launcher shortcuts and Wear OS companion. Source implementations are not proof of device behavior. Employee signup/login is still a sample session, not real authentication.

## Build 8 audit changes
- Aligns Compose BOM 2026.12.00 and Kotlin 2.4.10, AGP 9.4.0, Gradle 9.6.0, Android SDK 37, JDK 17. Both app modules remain version 0.4.0, code 8. These are documented toolchain versions, not a verified compilation.
- Remote messaging only accepts the selected active opted-in sample recipient. Registration is off by default. Signing out turns off remote push and requests token deletion. Test-token copy control and HTTP v1 test sender added.
- CI optionally loads Firebase client configuration from repository secret `LEAVLY_FIREBASE_ANDROID_CONFIG`; validates Android package name and removes local config after build. Never commit service account keys or tokens.
- CI requires phone/watch APK artifacts to exist. New remote-message acceptance checks included in Gradle unit tests.

## Before upload
1. Create or select an authorized **demo** Firebase project and register Android package `com.leavly.demo`.
2. Download its `google-services.json`; copy the JSON contents into GitHub Actions repository secret `LEAVLY_FIREBASE_ANDROID_CONFIG`. Do not put a service-account JSON key there.
3. Keep real employee login/recovery and automatic transaction push on the open gate list: an approved identity provider, authorized employee directory and transaction/token backend must be selected and integrated. This package does not implement those services.
4. When authorized to build, upload only `.github` and `LEAVLY_Native_Initial` at the repository root on `android/v0.4.0`. Retain `ios/` and `main`. The Android branch workflow builds both phone and watch debug APKs. Device tests cannot precede compilation.

## Acceptance
See `qa/BUILD_8_AUDIT.md`, `qa/BUILD_7_GLASS_SPLASH_CHECKLIST.md`, and `qa/BUILD_6_RELEASE_GATES.md` (the Build 8 document supersedes earlier setup/version details). Keep the v0.3.0 QA handoff unchanged. Do not label this package a release or assert all eight features are fully tested. The sample-data application does not move actual money or PTO.
