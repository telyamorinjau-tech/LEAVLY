import Foundation
struct LeavlyProfile: Codable {
    var displayName = ""
    var goalHours = 40
    var alerts = false
}
struct LeavlyExtras: Codable {
    var profiles: [String: LeavlyProfile] = [:]
    var readReceiptIDs: Set<String> = []
}
enum LeavlyInsights {
    static func recommendation(_ state: ExchangeState, goal: Int) -> String {
        let available = state.available(state.current)
        if available < goal { return "Consider retaining PTO until your \(goal)-hour goal is reached." }
        if state.listings.contains(where: { $0.owner != state.current && Int64($0.hours) * $0.rate <= state.me.cents }) {
            return "You can explore affordable demo listings. Review your PTO needs first."
        }
        return "Your available PTO meets your goal. Review your balance before an exchange."
    }
    static func category(_ text: String) -> String {
        if text.hasPrefix("Purchased") { return "Purchases" }
        if text.hasPrefix("Listed") || text.hasPrefix("Cancelled") { return "Listings" }
        if text.hasPrefix("Donated") { return "PTO gifts" }
        if text.hasPrefix("Sent") { return "Payments" }
        return "Other"
    }
}
