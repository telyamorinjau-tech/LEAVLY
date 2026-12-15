import AppIntents
import Foundation
struct LeavlyOpenWalletIntent: AppIntent{
    static let title:LocalizedStringResource="Open demo wallet"
    static let openAppWhenRun=true
    @MainActor func perform() async throws -> some IntentResult{
        UserDefaults.standard.set("wallet",forKey:"leavly.pendingRoute")
        NotificationCenter.default.post(name:Notification.Name("leavly.openRoute"),object:nil)
        return .result()
    }
}
struct LeavlyOpenActivityIntent: AppIntent{
    static let title:LocalizedStringResource="Open demo activity"
    static let openAppWhenRun=true
    @MainActor func perform() async throws -> some IntentResult{
        UserDefaults.standard.set("activity",forKey:"leavly.pendingRoute")
        NotificationCenter.default.post(name:Notification.Name("leavly.openRoute"),object:nil)
        return .result()
    }
}
struct LeavlyShortcuts:AppShortcutsProvider{
    static var appShortcuts:[AppShortcut]{
        AppShortcut(intent:LeavlyOpenWalletIntent(),phrases:["Open wallet in \(.applicationName)"],shortTitle:"Demo wallet",systemImageName:"wallet.bifold")
        AppShortcut(intent:LeavlyOpenActivityIntent(),phrases:["Open activity in \(.applicationName)"],shortTitle:"Demo activity",systemImageName:"clock")
    }
}
