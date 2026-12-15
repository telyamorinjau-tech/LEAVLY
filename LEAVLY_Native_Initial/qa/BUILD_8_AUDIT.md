# Build 8 pre-upload audit — release remains blocked

| Gate | Evidence / status |
|---|---|
| Glass-inspired splash, onboarding | Retained from Build 7; visual/device verification open. |
| Notifications | Local events and FCM client present; recipient gating tested on JVM; actual native notification permission/tap behavior unverified. |
| Remote push | Test token and authorized HTTP v1 sender added; project registration, test delivery, automatic server-driven delivery not verified. |
| Biometrics | Device biometric lock source retained; enrolled hardware and rejection/background paths untested. Not employee identity verification. |
| Material 3 Expressive | Official native theme and expressive controls present. Toolchain updated to documented versions; compile and full-screen visual checks open. |
| PTO goals | Rule checks pass; storage, UI and device lifecycle untested. |
| Interactive analytics | Rule checks pass; UI/selection/history persistence untested. |
| Recommendations | Rule checks pass; rule-based, not AI; UI verification open. |
| Widgets | Native widget provider present; launcher installation, visibility and refresh untested. |
| Wear OS | Companion source present; same-ID, same-signature paired phone/watch sync untested; system notification mirroring depends on watch settings. |
| Remaining scope | Marketplace sorting, receipt sharing, shortcuts and appearance source retained. Full profile/recovery and real employee authentication remain unresolved. iOS and Figma are separate pending workstreams. |
| Compile / QA | No Android SDK, Gradle or dependency network access in the local execution environment. GitHub CI and device testing are mandatory. |

## Firebase test
Use a dedicated authorized demo project. Register `com.leavly.demo` in the Firebase console, download `google-services.json`, add the full client JSON to GitHub Actions repository secret `LEAVLY_FIREBASE_ANDROID_CONFIG`. The included workflow injects it during compilation. The config is not a service account key. Never commit private service credentials or tokens. Client options are packaged into the APK by the Google Services plugin; the app configuration itself is not secret from APK recipients.

Install the compiled phone APK, enter a sample account, enable Android notifications and Remote push in More, then select Copy push test token. An authorized Firebase operator with FCM send permission and Cloud CLI application-default credentials can run `python qa/send_demo_push.py --project YOUR_PROJECT_ID --employee ava` after installing `google-auth` and `requests`. Enter the token at the private prompt. The employee must match the selected sample user. Verify foreground/background receipt, tap routing, wrong-recipient drop, sign-out and opt-out. Never include real personal data. FCM acceptance does not prove device delivery. Server-triggered multi-employee push still needs a transaction backend and authenticated token registration. The test script is not that backend.

## Source verification
Pure Kotlin smoke checks cover 79 assertions (19 transaction, 10 appearance, 12 enrollment, 27 premium logic, 11 push routing). They do not exercise Android APIs. Actual APK compilation and hardware execution are unverified. Use current release gates and do not send to Asana as a completed release.

References for build and messaging configuration:
- https://developer.android.com/build/releases/agp-9-4-0-release-notes
- https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler
- https://firebase.google.com/docs/cloud-messaging/android/get-started
