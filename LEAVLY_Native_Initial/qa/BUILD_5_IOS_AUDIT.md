# iOS v0.4.0 Build 5 — development source candidate
Reference Android Build 8 commit 65c6976. iOS deployment 17; Liquid Glass only on 26+, sidebar adaptive style on 18+; watchOS 10 target. All platform availability and signed hardware behavior still need verification.

- Build: Codemagic development workflow compiles unsigned phone/widget and separately watch/complication; no Apple account required. Watch embedding into iPhone package remains unverified (XcodeGen/Xcode 26 issue #1613).
- Exact branding: put LEAVLY-iOS-Brand-Assets.zip in ios/ unchanged. Development fallback derives vector from Android logo; release workflow must reject missing exact artwork.
- Firebase: optional protected Codemagic variable LEAVLY_FIREBASE_IOS_PLIST_BASE64; script checks bundle ID and project. No live APNs entitlement or key. Simulated local payload control debug only. Production sender/token registry, authenticated identity and remote background delivery not implemented.
- Account: sample fixture sign-in, consent, local session, optional biometric lock. Demo only. 
- Test both iOS 17 and 26, iPad, watchOS 10 and current. Exercise lock/signout, widget hidden state and stale watch data, incorrect recipients, full original exchanges, recommendations, analytics, receipts, appearance, Live Activity opt-in, controls and shortcuts.
- Interactive refresh-display button and Siri opt-in balance query added; actual widget reload and Siri authentication require runtime verification. No real credentials are collected; Keychain integration for production identity is deferred.
- Figma/DFD/locator synchronization deferred until UI stable.
- Do not label a development artifact a release. Release manifest remains gated.
Official references: https://developer.apple.com/documentation/swiftui/applying-liquid-glass-to-custom-views
https://developer.apple.com/documentation/widgetkit/
https://firebase.google.com/docs/cloud-messaging/ios/get-started
https://github.com/yonaskolb/XcodeGen/issues/1613
