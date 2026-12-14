# LEAVLY — native experimental build
Fictional sample data only. No network, payroll or real money. Initial native slice: user switching, PTO balances, fixed-price listings, purchases, direct PTO gifts, wallet transfers, transaction history and reset. Remaining flows (auctions, offers, loans, requests, bank, expenses, admin policy, messages, widgets and notifications) are not yet implemented. Figma is deferred.

- Android: Kotlin, Jetpack Compose, MVVM, local JSON persistence, resource-id tags.
- iOS: Swift, SwiftUI, MVVM, SwiftData accessed exclusively through SwiftDataService; iOS 26 Liquid Glass.
- Shared QA locator specification under qa/. Figma node IDs are intentionally null until design mapping. Appium runtime verification is pending.
- GitHub Actions template under .github/workflows/native-build.yml. Android debug APK, iOS unsigned simulator build. Device IPA requires Apple signing. Existing build-check workflow is not modified.
- The domain engine is independently testable. Native UI compilation and device testing are not yet verified.
