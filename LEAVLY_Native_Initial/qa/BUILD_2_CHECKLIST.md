# LEAVLY Android 0.2.0 — visual and USD regression
Status: proposed QA cases, not executed on Android. Reset the demo before independent cases.

| ID | Test | Expected |
|---|---|---|
| V2-01 | Launch, inspect Home | Branded header, PTO and USD balance card; Ava 80h/$500.00; marketplace discovery |
| V2-02 | Tap Browse, search Leo or 8 hours | Seed listing appears; anonymous sellers cannot be found by hidden name |
| V2-03 | Switch all/my listings | Correct filters and empty state |
| V2-04 | Sell 10 hours at 15.00 | Preview $150.00, 70h available after publish, no cash movement |
| V2-05 | Enter 0.01, 15, 15.5, 15.50 | Values interpreted as USD, exactly 1, 1500, 1550, 1550 internal cents |
| V2-06 | Enter 1.999, negative, letters, blank, very large number | No invalid transaction or crash |
| V2-07 | Buy seed listing | Review shows $120.00, 80→88h, $500→$380, confirm once |
| V2-08 | Send 25.00 to Maya | Ava $475, Maya $525; not 25 cents |
| V2-09 | Donate 5 hours | Ava 75h, Maya 29h; money unchanged |
| V2-10 | Switch money/PTO input | Correct unit and keyboard, stale amount cleared |
| V2-11 | Review and dismiss purchase/payment sheet | No balance or receipt changes |
| V2-12 | Navigate profile, reset and activity | Correct user, history and reset behavior |
| V2-13 | Dark mode, rotation, font scaling, tablet/foldable | No unreadable or unreachable controls; record defects |
| V2-14 | Appium Inspector | Existing IDs retained, new Android IDs visible; verify sheet IDs and updated Sell navigation |
| V2-15 | Compare UI to design direction | Consistent cards, type hierarchy, spacing, navigation, dollar formatting; review real device screenshots |

Original dry-run cases remain applicable, with Sell moved to its own tab, Settings via profile, and monetary entries in USD (e.g. $15/hour rather than 1500 cents). Figma mapping, full feature coverage and physical-device verification remain pending.
