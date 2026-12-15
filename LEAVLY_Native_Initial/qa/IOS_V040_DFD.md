# LEAVLY iOS 0.4.0 — source data flow

```mermaid
flowchart TD
  User --> SwiftUI
  SwiftUI --> Account[Local demo account / LocalAuthentication]
  SwiftUI --> VM[Exchange and section view models]
  VM --> Rules[Unchanged ExchangeRules]
  Rules --> Store[SwiftDataService]
  VM --> Store
  Store --> Ledger[(Demo ledger)]
  Store --> Extras[(Profiles, goals, read IDs)]
  Ledger --> VM
  Extras --> VM
  VM --> Center[Local notification center]
  VM --> Local[UserNotifications local alerts]
  VM --> Sync[Read-only sample snapshot]
  Sync --> Group[App Group]
  Group --> Widget[WidgetKit]
  Sync --> Watch[WatchConnectivity / separate watchOS target]
  Shortcuts[App Intents] --> SwiftUI
```

No live money, identity, payroll or push network exists in this source. Real Entra and remote APNs provider are external integration gaps. Widget/watch snapshots are fictional sample data. Receipts contain ID and text, not structured dates or financial attribution; analytics are shared demo category counts only.
