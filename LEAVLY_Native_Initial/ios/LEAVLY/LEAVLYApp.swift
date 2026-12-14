import SwiftUI
@main struct LEAVLYApp:App{
    @State private var vm:ExchangeViewModel?
    @State private var errorMessage:String?
    var body:some Scene{WindowGroup{Group{if let vm{RootView(vm:vm)}else if let errorMessage{ContentUnavailableView("Unable to open demo",systemImage:"exclamationmark.triangle",description:Text(errorMessage))}else{ProgressView().task{do{vm=try ExchangeViewModel(service:SwiftDataService())}catch{errorMessage=error.localizedDescription}}}}.tint(Color(red:0,green:0.42,blue:0.33))}}
}
struct RootView:View{
    @Bindable var vm:ExchangeViewModel
    var body:some View{TabView{
        NavigationStack{DashboardView(vm:DashboardViewModel(exchange:vm))}.tabItem{Label("Home",systemImage:"house").accessibilityIdentifier("navigation_main_tab_dashboard")}
        NavigationStack{MarketplaceView(vm:MarketplaceViewModel(exchange:vm))}.tabItem{Label("Market",systemImage:"arrow.left.arrow.right").accessibilityIdentifier("navigation_main_tab_marketplace")}
        NavigationStack{WalletView(vm:WalletViewModel(exchange:vm))}.tabItem{Label("Wallet",systemImage:"wallet.bifold").accessibilityIdentifier("navigation_main_tab_wallet")}
        NavigationStack{ActivityView(vm:ActivityViewModel(exchange:vm))}.tabItem{Label("Activity",systemImage:"clock").accessibilityIdentifier("navigation_main_tab_activity")}
        NavigationStack{SettingsView(vm:SettingsViewModel(exchange:vm))}.tabItem{Label("Settings",systemImage:"gear").accessibilityIdentifier("navigation_main_tab_settings")}
    }.tabViewStyle(.sidebarAdaptable).alert("LEAVLY",isPresented:Binding(get:{vm.message != nil},set:{if !$0{vm.message=nil}})){Button("OK"){vm.message=nil}}message:{Text(vm.message ?? "").accessibilityIdentifier("common_action_status_message")}}
}
