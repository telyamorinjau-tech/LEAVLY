# LEAVLY iOS v0.4.0 — consolidated release readiness

**NOT a release candidate.** All agreed iOS upgrades remain in the single 0.4.0 scope. Android counterparts are tracked separately.

| Requirement | Status | Evidence / remaining gap |
|---|---|---|
| Final approved logo and app icon | partial | Provisional SF Symbol leaf only |
| Animated branded splash | partial | Source exists; runtime unverified and final brand pending |
| Cinematic onboarding | partial | Three pages exist; runtime and design acceptance pending |
| Registration and verification | partial | Local demo alias registration with displayed on-device code. Real Entra and verification not configured. |
| Secure login and recovery | partial | Local device-owner unlock/recovery and guest demo; real secure employee account/Entra login not configured. |
| Native iOS Liquid Glass UI | partial | Native glass panels and buttons; full visual QA pending. |
| Enhanced dashboard | partial | Notifications, profile display name, PTO goal, and rule-based guidance. |
| Live animated PTO and wallet balances | partial | Dashboard numeric transitions present; full flows unverified |
| Transaction-specific animations | partial | Animated activity insertion and success/error haptics; full motion acceptance pending. |
| APNs push notifications | partial | Local alerts and permission flow; APNs/Firebase provider not configured. |
| Interactive notification center | partial | Unread filter, read tracking, mark all, local alert controls. |
| Haptic feedback and microinteractions | partial | Success/error feedback and dashboard selection feedback; device verification pending. |
| Face ID / biometric authentication | partial | Face ID/Touch ID via LocalAuthentication; physical device validation pending. |
| PTO savings goals | partial | Persistent per-sample-employee goals and progress. |
| Transaction analytics | partial | Shared demo ledger counts with Swift Charts and category filters. |
| iOS widgets | partial | WidgetKit target and app-group snapshot; signing and Xcode validation pending. |
| Enhanced marketplace and payments | partial | Hourly-price sorting, purchase affordability, transfer validation. |
| Transaction details and shareable receipts | partial | Reference, category and shareable demo receipt. |
| Profile and preferences | partial | Persistent per-employee nickname; local demo profile lock. |
| Appearance enhancements | partial | System, light and dark choices; visual QA pending. |
| Relevant smart recommendations | partial | Rule-based PTO and affordability guidance. |
| Apple Watch companion | partial | WatchConnectivity snapshot publisher and separate watchOS target; embedding, pairing and signing pending. |
| App shortcuts | partial | App Intents to open wallet and activity; runtime validation pending. |
| Preserve v0.3.0 business rules and automation identifiers | partial | Existing rules untouched; regression execution pending |
| Figma, eight-field JSON/CSV locators, DFD, QA and test coverage | partial | Locator registry expanded; DFD and tests added; Figma and runtime evidence pending. |

## Release acceptance
- Existing ExchangeRules.swift must remain unchanged. Verify original fixed-price, listing cancellation, purchase, direct PTO gift, wallet transfer, history, user switch and reset flows.
- First/return launch, onboarding skip and swipe, guest demo, local verification, device unlock/recovery, goals across employees/relaunch, alerts/read states, receipt details/share, analytics, pricing and transfers, profile, appearance, shortcuts, widget and paired watch must be tested.
- Actual Entra configuration (tenant/client, approved redirect and account flow) and APNs/Firebase provider configuration plus device signing are outstanding. Demo local flows are not production identity or remote push.
- Final approved brand assets, Figma, node mapping, accessibility checks (VoiceOver, Dynamic Type, Reduce Motion), runtime QA evidence, signing and watch embedding must be completed.
- The release-candidate scope gate checks the manifest. A development build is not a release candidate; do not mark requirements implemented without acceptance evidence.
- Previous GitHub run 49632397224: Android passed; iOS cancelled before compilation. Codemagic status unverified.

## Branding decision
Option 1 — Glassmorphic approved. Original splash retained unchanged. App icon and header mark use square crop of original emblem, 1024x1024 RGB. SwiftUI splash uses original aspect ratio and Reduce Motion. XcodeGen prepares asset catalog from LEAVLY-iOS-Brand-Assets.zip using checksum validation. Binary upload and compilation/runtime verification remain pending. Do not advance the release gate based only on design approval.
