import SwiftUI

@MainActor @Observable final class LeavlyOnboardingViewModel {
    struct Page {
        let title: String
        let subtitle: String
        let symbol: String
    }
    let pages = [
        Page(title: "Make your time count", subtitle: "See your PTO and available balance in one place.", symbol: "calendar"),
        Page(title: "Exchange with confidence", subtitle: "Explore the PTO marketplace, buy or sell available time and review each exchange.", symbol: "arrow.left.arrow.right"),
        Page(title: "Stay in control", subtitle: "Review your wallet and activity. This preview uses demo data, not real money or payroll.", symbol: "wallet.bifold")
    ]
    var index = 0
    var isLast: Bool { index == pages.count - 1 }
    func advance() { if !isLast { index += 1 } }
}
