import SwiftUI
@main struct LEAVLYApp:App{
    @UIApplicationDelegateAdaptor(LeavlyPushDelegate.self) private var pushDelegate
    @AppStorage("leavly.dark") private var dark=true
    @AppStorage("leavly.systemAppearance") private var systemAppearance=false
    @State private var vm:ExchangeViewModel?
    @State private var errorMessage:String?
    var body:some Scene{WindowGroup{Group{if let vm{LeavlyLaunchView { LeavlyAccountGate(vm:vm) { RootView(vm:vm) } }}else if let errorMessage{ContentUnavailableView("Unable to open demo",systemImage:"exclamationmark.triangle",description:Text(errorMessage))}else{ProgressView().task{do{vm=try ExchangeViewModel(service:SwiftDataService())}catch{errorMessage=error.localizedDescription}}}}.tint(dark ? leavlyMint : leavlyTeal).preferredColorScheme(systemAppearance ? nil : (dark ? .dark : .light))}}
}
struct RootView:View{
 @Bindable var vm:ExchangeViewModel
 @State private var tab=0
 @State private var showSell=false
 @State private var notifications=false
 @Environment(\.scenePhase) private var scenePhase
 var body:some View{TabView(selection:$tab){
 NavigationStack{DashboardView(vm:DashboardViewModel(exchange:vm),browse:{tab=1},sell:{tab=1;showSell=true},wallet:{tab=2},activity:{tab=3},notifications:{notifications=true})}.tabItem{Label("Home",systemImage:"house").accessibilityIdentifier("navigation_main_tab_dashboard")}.tag(0)
 NavigationStack{MarketplaceView(vm:MarketplaceViewModel(exchange:vm),showSell:$showSell)}.tabItem{Label("Market",systemImage:"arrow.left.arrow.right").accessibilityIdentifier("navigation_main_tab_marketplace")}.tag(1)
 NavigationStack{WalletView(vm:WalletViewModel(exchange:vm))}.tabItem{Label("Payments",systemImage:"wallet.bifold").accessibilityIdentifier("navigation_main_tab_wallet")}.tag(2)
 NavigationStack{ActivityView(vm:ActivityViewModel(exchange:vm))}.tabItem{Label("Activity",systemImage:"clock").accessibilityIdentifier("navigation_main_tab_activity")}.tag(3)
 NavigationStack{SettingsView(vm:SettingsViewModel(exchange:vm))}.tabItem{Label("More",systemImage:"ellipsis").accessibilityIdentifier("navigation_main_tab_settings")}.tag(4)
 }.leavlyTabStyle().sheet(isPresented:$notifications){NavigationStack{LeavlyNotificationView(vm:vm).toolbar{ToolbarItem(placement:.confirmationAction){Button("Done"){notifications=false}}}}}.onOpenURL{url in if url.scheme=="leavly"{UserDefaults.standard.set(url.host,forKey:"leavly.pendingRoute");routePending()}}.onAppear{syncCompanions();routePending();LeavlyRemotePush.shared.receiver=vm;LeavlyRemotePush.shared.restore()}.onChange(of:scenePhase){_,phase in if phase == .active{syncCompanions();routePending()}}.onChange(of:vm.profile.goalHours){_,_ in syncCompanions()}.onChange(of:vm.state.current){_,_ in syncCompanions()}.onReceive(NotificationCenter.default.publisher(for:Notification.Name("leavly.openRoute"))){_ in routePending()}.sensoryFeedback(.success,trigger:vm.successCount).sensoryFeedback(.error,trigger:vm.failureCount).alert("LEAVLY",isPresented:Binding(get:{vm.message != nil},set:{if !$0{vm.message=nil}})){Button("OK"){vm.message=nil}}message:{Text(vm.message ?? "").accessibilityIdentifier("common_action_status_message")}}
 private func syncCompanions(){LeavlyCompanionSync.shared.publish(state:vm.state,goal:vm.profile.goalHours)}
 private func routePending(){let group=UserDefaults(suiteName:"group.com.leavly.demo");let route=UserDefaults.standard.string(forKey:"leavly.pendingRoute") ?? group?.string(forKey:"pendingRoute");group?.removeObject(forKey:"pendingRoute");UserDefaults.standard.removeObject(forKey:"leavly.pendingRoute");switch route{case "home":tab=0;case "wallet":tab=2;case "activity":tab=3;case "market":tab=1;case "notifications":notifications=true;case "settings":tab=4;default:break}}
}
