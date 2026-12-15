# LEAVLY iOS 0.4.0 — first implementation increment

Branch ios/v0.4.0. Baseline Build 3. Android and transaction rules unchanged.

## Source increment
- Version/build 0.4.0/4 and Codemagic simulator artifact label.
- Animated splash and first-run three-page onboarding (provisional system leaf mark, demo entry).
- Native glass buttons on onboarding, numeric transitions for dashboard balances, selection haptics on dashboard actions.
- Reduce Motion handling for splash, programmatic transitions and balances.
- New onboarding accessibility IDs; legacy identifiers untouched. Existing Appium iOS smoke passes explicit UI-test launch argument to bypass onboarding.

## Pending / not verified
- Compile and run on Xcode simulator; no verified build yet.
- Approved final logo artwork and app icon; authentication and registration (actual account service required).
- Broader Liquid Glass treatment, transaction-specific motion, notification center, APNs entitlement/server/device integration.
- Update full eight-field JSON/CSV locator registry, Figma, DFD and automation for new functionality.
- Verify first/return launch, skip, page navigation, dynamic type, VoiceOver, reduce motion, existing smoke and every pre-existing transaction flow on simulator/device.
- Signed IPA/TestFlight requires signing credentials; simulator build is unsigned.
- P1/P2 deferred per release scope.
