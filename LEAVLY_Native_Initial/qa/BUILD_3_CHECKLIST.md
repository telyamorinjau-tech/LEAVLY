# LEAVLY 0.3.0 — approved fintech visual direction
All cases below are NOT RUN on native devices. Build 1 remains separate. Retest existing dry-run cases with dollar inputs (e.g. 15.00, not 1500). Use sample data only.

| ID | Scenario | Expected |
|---|---|---|
| UX-01 | Clean install and launch | Dark theme, two PTO metrics, gradient wallet, quick actions, activity, available time |
| UX-02 | Home, Market, Payments, Activity, More | Correct destination; selected tab; no stale screen |
| UX-03 | Home Buy/Sell/Send/Activity | Each action opens correct flow |
| UX-04 | Marketplace search / My listings | Results filtered; anonymous identity hidden |
| UX-05 | Sell 8h at $15.00 | Preview $120.00; available hours decrease by 8; wallet unchanged |
| UX-06 | Buy seed listing | Preview $120.00, Ava 80→88h, $500→$380; actual matches |
| UX-07 | Send $25.00 | Wallet $500→$475, recipient $500→$525 |
| UX-08 | Donate 5h | Ava 80→75h, Maya 24→29h; wallet unchanged |
| UX-09 | Cancel previews or invalid entry | No balance changes; clear error if invalid |
| UX-10 | Switch employee and reset | Original values restored after confirmed reset |
| UX-11 | Switch light/dark in More | Readable cards, labels, navigation and controls |
| UX-12 | Small/large phone, tablet/foldable, rotation | No clipping, usable navigation; verify actual adaptive layout |
| UX-13 | Accessibility / font scale / TalkBack / VoiceOver | Readable values, actionable controls, logical focus |
| UX-14 | Appium Inspector | Verify all current registry IDs including sheets and theme toggle |
| UX-15 | Compare screens with approved concept | Assess visual hierarchy, spacing, color, transaction review and iconography; attach screenshots |

Not implemented: auctions, offers, lending, requests, leave bank, split expenses, messaging, push, widgets, HR admin controls, simulation clock, web. Final visual parity and full feature completion require separate acceptance.
