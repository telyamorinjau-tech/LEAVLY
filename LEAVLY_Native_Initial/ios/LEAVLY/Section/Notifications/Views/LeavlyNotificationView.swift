import SwiftUI
import UserNotifications
struct LeavlyNotificationView:View{
    @Bindable var vm:ExchangeViewModel
    @State private var onlyUnread=false
    @State private var authorizationMessage=""
    var body:some View{
        LeavlyScreen{
            Text("Notifications").font(.largeTitle.bold())
            Text("Sample activity alerts · no remote push service").foregroundStyle(.secondary)
            Toggle("Unread only",isOn:$onlyUnread).accessibilityIdentifier("notifications_filter_unread")
            Button("Mark all read"){vm.markAllRead()}.buttonStyle(.glass).accessibilityIdentifier("notifications_btn_read_all")
            Button(vm.profile.alerts ? "Disable local alerts":"Enable local alerts"){
                Task{
                    let employee=vm.state.current
                    var profile=vm.profile
                    if profile.alerts{profile.alerts=false;vm.saveProfile(profile);authorizationMessage="Local alerts disabled.";return}
                    do {
                        let allowed=try await UNUserNotificationCenter.current().requestAuthorization(options:[.alert,.sound,.badge])
                        guard employee==vm.state.current else{return}
                        profile.alerts=allowed;vm.saveProfile(profile)
                        authorizationMessage=allowed ? "Local alerts enabled.":"Permission denied. Change it in iOS Settings."
                    }catch{authorizationMessage=error.localizedDescription}
                }
            }.buttonStyle(.glassProminent).accessibilityIdentifier("notifications_btn_local_alerts")
            if !authorizationMessage.isEmpty{Text(authorizationMessage).font(.caption)}
            let receipts=vm.state.receipts.reversed().filter{!onlyUnread || !vm.extras.readReceiptIDs.contains($0.id)}
            if receipts.isEmpty{ContentUnavailableView("No alerts",systemImage:"bell.slash")}
            ForEach(receipts){receipt in
                LeavlyPanel{
                    Button{vm.markRead(receipt.id)}label:{
                        HStack{Image(systemName:vm.extras.readReceiptIDs.contains(receipt.id) ? "bell":"bell.badge.fill");Text(receipt.text);Spacer();Text(vm.extras.readReceiptIDs.contains(receipt.id) ? "Read":"New").font(.caption)}
                    }.buttonStyle(.plain).accessibilityIdentifier("notifications_receipt_\(receipt.id)")
                }
            }
        }.navigationTitle("Notifications").navigationBarTitleDisplayMode(.inline)
    }
}
