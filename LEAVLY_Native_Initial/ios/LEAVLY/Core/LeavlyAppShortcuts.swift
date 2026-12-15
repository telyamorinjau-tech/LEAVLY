import AppIntents
import Foundation
enum LeavlyRoute:String,AppEnum{
    case market,notifications,wallet,activity
    static let typeDisplayRepresentation:TypeDisplayRepresentation="LEAVLY destination"
    static let caseDisplayRepresentations:[Self:DisplayRepresentation]=[.market:"Marketplace",.notifications:"Notifications",.wallet:"Wallet",.activity:"Activity"]
}
struct LeavlyOpenIntent:AppIntent{
    static let title:LocalizedStringResource="Open LEAVLY"
    static let openAppWhenRun=true
    @Parameter(title:"Destination") var destination:LeavlyRoute
    init(){destination = .market}
    init(_ destination:LeavlyRoute){self.destination=destination}
    @MainActor func perform()async throws->some IntentResult{
        UserDefaults.standard.set(destination.rawValue,forKey:"leavly.pendingRoute")
        NotificationCenter.default.post(name:Notification.Name("leavly.openRoute"),object:nil)
        return .result()
    }
}
struct LeavlyShortcuts:AppShortcutsProvider{
    static var appShortcuts:[AppShortcut]{
        AppShortcut(intent:LeavlyOpenIntent(.market),phrases:["Open marketplace in \(.applicationName)"],shortTitle:"Marketplace",systemImageName:"arrow.left.arrow.right")
        AppShortcut(intent:LeavlyOpenIntent(.notifications),phrases:["Open notifications in \(.applicationName)"],shortTitle:"Notifications",systemImageName:"bell")
        AppShortcut(intent:LeavlyOpenIntent(.wallet),phrases:["Open wallet in \(.applicationName)"],shortTitle:"Wallet",systemImageName:"wallet.bifold")
        AppShortcut(intent:LeavlyOpenIntent(.activity),phrases:["Open activity in \(.applicationName)"],shortTitle:"Activity",systemImageName:"clock")
    }
}
