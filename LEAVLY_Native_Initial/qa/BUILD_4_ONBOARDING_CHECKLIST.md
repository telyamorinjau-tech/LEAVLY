# Android v0.4.0 — launch and enrollment checkpoint

Status: source only. Compile, install and Appium execution pending. This is a local demo, not production authentication.

| ID | Scenario | Expected |
|---|---|---|
| A01 | Fresh install / cold launch | Correct launcher icon, system splash on Android 12+, animated branded mark; then welcome |
| A02 | Tap Get started | Three intro pages, next/back/skip work, progress updates |
| A03 | Existing account entry | Demo sign-in opens sample selection, no real credential collection |
| A04 | Invalid or empty email | Blank disabled; unknown email rejected; no session started |
| A05 | Choose each sample identity | Matching employee selected on dashboard; existing balances preserved |
| A06 | Consent unchecked | Enter button disabled |
| A07 | Consent checked | Opens dashboard; no receipt or financial mutation |
| A08 | Force stop/relaunch | Local session persists and current sample employee is retained |
| A09 | Sign out | Welcome shown; force stop/relaunch does not restore session |
| A10 | Rotate during intro/account/consent | State retained, layout accessible |
| A11 | Android back | Intro/account navigates back; existing market/sell back path functions |
| A12 | Light/dark preference | Preserved on relaunch |
| A13 | Large text, TalkBack, animations disabled | No clipping; focus and launch continue correctly |
| A14 | Android 26, 31, 33, 35 | Icon mask, themed icon and splash correct by platform |
| A15 | Regression | Existing Build 3 purchase/list/cancel/transfer/donate/history/reset flows and original locators remain valid |

Use the previous test script only after adding the demo entry flow on fresh install. No new test is marked as an installed-app pass.
