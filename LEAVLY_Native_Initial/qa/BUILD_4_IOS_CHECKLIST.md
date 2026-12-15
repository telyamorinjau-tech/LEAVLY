# LEAVLY iOS v0.4.0 — consolidated release readiness

**NOT a release candidate.** The first increment only covers initial splash, onboarding, balance transitions and haptics. The original consolidated approval includes P0/P1/P2 features in v0.4.0; earlier deferral language was incorrect. Android counterparts are tracked on the Android branch. The following rows group related iOS requirements and engineering deliverables rather than redefine the original 24-item cross-platform scope.

| Requirement | Source status | Gap |
|---|---|---|
| Final approved logo and app icon | partial | Provisional SF Symbol leaf only |
| Animated branded splash | partial | Source exists; runtime unverified and final brand pending |
| Cinematic onboarding | partial | Three pages exist; runtime and design acceptance pending |
| Registration and verification | pending | No flow; Microsoft Entra required for real employee authentication |
| Secure login and recovery | pending | No flow; demo session and real identity must be clearly differentiated |
| Native iOS Liquid Glass UI | partial | Initial buttons and existing baseline; full screen audit pending |
| Enhanced dashboard | partial | Baseline dashboard and initial motion only |
| Live animated PTO and wallet balances | partial | Dashboard numeric transitions present; full flows unverified |
| Transaction-specific animations | pending | No dedicated transaction motion |
| APNs push notifications | pending | Requires signing, entitlements and provider/backend integration |
| Interactive notification center | pending | No center implementation |
| Haptic feedback and microinteractions | partial | Dashboard actions only |
| Face ID / biometric authentication | pending | Not implemented |
| PTO savings goals | pending | Not implemented |
| Transaction analytics | pending | Not implemented |
| iOS widgets | pending | Not implemented |
| Enhanced marketplace and payments | pending | Baseline functionality only; enhancements pending |
| Transaction details and shareable receipts | pending | Baseline activity only; enhancements pending |
| Profile and preferences | pending | Baseline settings only |
| Appearance enhancements | pending | Baseline theme only |
| Relevant smart recommendations | pending | Not implemented |
| Apple Watch companion | pending | Not implemented |
| App shortcuts | pending | Not implemented |
| Preserve v0.3.0 business rules and automation identifiers | partial | Existing rules untouched; regression execution pending |
| Figma, eight-field JSON/CSV locators, DFD, QA and test coverage | pending | Initial IDs and smoke bypass only; deliverables incomplete |

## Release process
- The development simulator workflow may be run explicitly for engineering validation; its artifact is labelled development and is not a release candidate.
- The release-candidate simulator workflow must pass the source-scope gate before Xcode compilation. Every required row in release-readiness.json must be marked implemented and have a concrete evidence reference. The gate checks declarations, not the correctness of implementation.
- After compilation, verify the complete functional scope, VoiceOver, Dynamic Type, Reduce Motion, device/simulator coverage, legacy transaction rules, Appium smoke and expanded cases. Complete real authentication and APNs integration tests on supported signed devices. Unsigned simulator output is not a signed IPA or TestFlight release.
- No partial feature scope, placeholder service, or successful compile alone qualifies as a complete release. Do not merge or publish until acceptance evidence is recorded.

## Latest observed CI
GitHub Actions run 49632397224: Android passed, iOS job cancelled before build steps; overall failure. Codemagic execution not independently verified.
