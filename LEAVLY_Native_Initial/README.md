# LEAVLY 0.3.0 — native fintech redesign
Approved visual direction: Revolut-inspired (not eBay). Native Kotlin/Compose and SwiftUI. Default dark appearance with a light-mode switch. Home: paired PTO cards, gradient wallet, quick actions and activity. Market: compact exchange listings and purchase review; sell flow; Payments: demo dollars or direct PTO donation; Activity and More. USD inputs, integer minor-unit arithmetic internally. Sample data only.

Existing architecture and transactional rules retained. iOS uses SwiftDataService exclusively for data persistence. Android local JSON store remains unchanged. No production backend or real settlement. Full prototype requirements, Figma mapping and native visual/device validation remain incomplete; see qa/BUILD_3_CHECKLIST.md.

Source revision 0.3.0, build 3. For existing GitHub repo, replace the contents of LEAVLY_Native_Initial/ with this folder; existing .github/workflows/blank.yml at repo root builds both platforms on push. This archive is not an APK or IPA. Do not replace Fred's QA build until native compilation and visual verification pass.
