import SwiftUI
import UserNotifications
struct LeavlyNotificationView:View{
    @Bindable var vm:ExchangeViewModel
    @Environment(\.dismiss) private var close
    @State private var category="All"
    @State private var authorizationMessage=""
    var body:some View{
        LeavlyScreen{
            Text("Notifications").font(.largeTitle.bold())
            Text("Updates for \(vm.state.me.name)").foregroundStyle(.secondary)
            Button("Mark all as read"){vm.markAllRead()}.leavlyButton().accessibilityIdentifier("notifications_mark_all")
            Picker("Category",selection:$category){ForEach(["All","Transactions","Market","Account"],id:\.self){Text($0)}}.pickerStyle(.segmented)
            Button(vm.profile.alerts ? "Disable local alerts":"Enable local alerts"){
                Task{
                    let employee=vm.state.current;var profile=vm.profile
                    if profile.alerts{profile.alerts=false;vm.saveProfile(profile);return}
                    do{let allowed=try await UNUserNotificationCenter.current().requestAuthorization(options:[.alert,.sound,.badge]);guard employee==vm.state.current else{return};profile.alerts=allowed;vm.saveProfile(profile);authorizationMessage=allowed ? "Local alerts enabled.":"Permission denied."}catch{authorizationMessage=error.localizedDescription}
                }
            }.leavlyButton().accessibilityIdentifier("notifications_btn_local_alerts")
            if !authorizationMessage.isEmpty{Text(authorizationMessage)}
            let items=vm.notices.reversed().filter{category=="All" || $0.category==category}
            if items.isEmpty{ContentUnavailableView("You're all caught up",systemImage:"bell.slash")}
            ForEach(items){n in
                LeavlyPanel{
                    Text(n.read ? n.category:"NEW · \(n.category)").font(.caption)
                    Text(n.title).font(.headline);Text(n.body)
                    HStack{
                        Button("Open"){vm.markRead(n.id);UserDefaults.standard.set(n.destination,forKey:"leavly.pendingRoute");close();NotificationCenter.default.post(name:Notification.Name("leavly.openRoute"),object:nil)}.accessibilityIdentifier("notifications_open_\(n.id)")
                        Spacer();Button("Dismiss"){vm.dismiss(n.id)}.accessibilityIdentifier("notifications_dismiss_\(n.id)")
                    }
                }
            }
        }.navigationTitle("Notifications")
    }
}
