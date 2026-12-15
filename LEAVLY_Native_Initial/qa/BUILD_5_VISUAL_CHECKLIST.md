# Android v0.4.0 · Build 5 (checkpoint 2)

Includes Build 4 onboarding checklist and Build 3 transaction regressions. All device checks below are NOT RUN. No production credentials or live payments.

| Check | Expected |
|---|---|
| Cold start | Native launcher icon and splash, then animated branding; welcome or persisted session |
| New demo account | Onboarding, select sample Ava, consent, dashboard |
| Dashboard | Bold branded header, premium cards, labeled quick actions; actual state values |
| Narrow width | Metric cards stack below 320 dp content width; no clipping |
| Transactions | Existing buy/list/cancel/send/donate/invalid paths and receipts unchanged |
| Balance transition | Values animate when state changes on a composed screen; final exact amount matches engine |
| Navigation | Subtle fade between tabs; back behavior retained |
| Confirmation | Saved checkmark animation and native confirm haptic when supported; errors differentiated |
| Appearance | System, Light, Dark options; legacy dark toggle remains; saved mode survives relaunch |
| Accessibility | TalkBack, enlarged type, animation scale zero, haptics disabled, rotation |
| Appium | Fresh-install demo enrollment before original dashboard check; all old tags retained plus three mode selectors |

Use a debug APK from GitHub CI after compilation. Verify at least Android 26, 31 and 35 if devices are available. Full Material 3 Expressive API migration is pending; this checkpoint uses the existing Material 3 dependency with expressive styling and native motion. Actual UI, animation timing and haptics are unverified.
