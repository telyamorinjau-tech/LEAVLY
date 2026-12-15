# Android v0.4.0 Build 6 — development candidate, not release-ready

## Eight mandatory feature gates

| Feature | Source evidence | Required verification |
|---|---|---|
| Notification center + push | `PremiumRules`, `PremiumStore`, `NotificationCenter`, `LeavlyMessagingService`, native channel | Buy, sell, send, donate, list; confirm actor/recipient events, unread count, read/dismiss, filter, persistence, native permission allow/deny, correct screen routing. FCM requires configured project and authenticated sender. |
| Biometrics | `PlatformServices.authenticate`, `PremiumSettings`, root gate | Enrolled fingerprint or strong supported face; successful unlock, reject/cancel, background and cold restart, lock setting disable, sign-out fallback. Local app lock only. |
| Material 3 Expressive | M3 1.5.0, `MaterialExpressiveTheme`, morphing primary buttons, wavy progress, loading indicator, spring transitions | Compile and inspect every screen, dark/light, small and large layout, reduced motion, contrast, large text, animations and navigation. |
| PTO goals | `GoalView`, persisted per fixture | Save 100 h; buy 8 h; progress 80→88%; switch employees; restart; invalid input, achieved state, clear/reset. |
| Interactive analytics | `AnalyticsView`, balance samples, transaction category filters | Create transactions and select PTO/wallet bars and category filters. Confirm only post-upgrade balance history is charted; transaction mix is explicitly global demo ledger. |
| Smart recommendations | `PremiumRules.recommendations` | Exclude owned/unaffordable listings, rank by remaining goal and price, verify after purchase/cancel, anonymous listings never expose seller. Rule-based, not AI. |
| Home-screen widget | `BalanceWidget`, widget layout/provider | Add widget, opt in, check changes after buy/donate/transfer, tap Home/Market, opt out, lock, sign out; verify hidden by default. Uses native RemoteViews rather than Glance. |
| Wear OS | `:wear`, watch Compose UI, Wearable Data Layer + phone listener | Install phone/watch builds signed with same key; pair; opt in; refresh, verify both balances, update after transaction, reconnect, opt out/sign out/lock. Watch hides stale snapshots after 10 min; Android notification mirroring depends on watch settings. |

## Additional source changes
Marketplace price/hour/recent sort; shareable demo receipts; launcher shortcuts; 41 new Android locator registry patterns. Existing onboarding and transaction rules retained. Real auth, account recovery, real employee profiles, payroll, settlement, authenticated remote sender, iOS parity and Figma update are still separate unresolved release gates. No external integration or device runtime has been verified.

## Firebase test setup
Configure a dedicated **demo** Firebase project, Android application ID `com.leavly.demo`. Place `google-services.json` locally at `android/app/google-services.json` (do not upload credentials or service-account keys to this public repository). Build with that configuration. Enable remote push and Android notifications in More. Copy the FCM test token in More. An authorized sender using Firebase Admin SDK/HTTP v1 sends a data-only message with `employee` (ava/leo/maya), `category` (Transactions/Market/Account), `title`, `body`. Use the current sample employee and non-sensitive test text. Test foreground/background, recipient isolation, permission denial and click routing. Token is a test-only manual registration mechanism; no production employee directory, secure token registry or transaction backend is implemented. Real employee-to-employee automatic push needs that backend; don't claim it is delivered just because the client exists.

## Build
From repository root: `gradle -p LEAVLY_Native_Initial/android :app:testDebugUnitTest :app:assembleDebug :wear:assembleDebug --no-daemon` using Gradle 9.4.1, JDK 17, Android SDK 37. Upload `.github/workflows/blank.yml` together with `LEAVLY_Native_Initial` on **android/v0.4.0 only**. Workflow produces separate APK artifacts. Do not merge into main or iOS. CI debug signing keys can change between runners; if upgrade signature fails, uninstall old demo build (data loss) or use the same controlled debug key. Phone/watch built in the same CI run share debug signing key.

## Release decision
All eight have source implementation, but all eight remain open for build/runtime verification. Full Material 3 visual conformity, remote push service, and real authentication have not passed. Keep existing v0.3 QA ticket unchanged.
