import SwiftUI
import UIKit
struct LeavlyProfileView:View{
    @Bindable var vm:ExchangeViewModel
    @State private var name=""
    @AppStorage("leavly.biometricLock") private var biometricLock=false
    @AppStorage("leavly.widgetShare") private var widgetShare=false
    @AppStorage("leavly.watchShare") private var watchShare=false
    @AppStorage("leavly.siriShare") private var siriShare=false
    @AppStorage("leavly.liveActivityShare") private var liveActivityShare=false
    @State private var remote=LeavlyRemotePush.shared
    @AppStorage("leavly.remotePush") private var remoteEnabled=false
    @State private var auth=LeavlyAccountViewModel()
    @AppStorage("leavly.systemAppearance") private var systemAppearance=false
    var body:some View{
        LeavlyPanel{
            Text("Profile & preferences").font(.headline)
            LabeledContent("Sample employee",value:vm.state.me.name)
            TextField("Display nickname",text:$name).accessibilityIdentifier("settings_profile_input_name")
            Button("Save nickname"){
                var p=vm.profile;p.displayName=String(name.trimmingCharacters(in:.whitespacesAndNewlines).prefix(60));vm.saveProfile(p)
            }.leavlyButton().accessibilityIdentifier("settings_profile_btn_save")
            Toggle("Follow system appearance",isOn:$systemAppearance).accessibilityIdentifier("settings_appearance_toggle_system")
            Toggle("Biometric app lock",isOn:Binding(get:{biometricLock},set:{value in Task{if await auth.authenticate(biometricsOnly:true){biometricLock=value;LeavlyCompanionSync.shared.publish(state:vm.state,goal:vm.profile.goalHours)}}})).accessibilityIdentifier("settings_biometric_lock")
            if biometricLock{Button("Lock now"){NotificationCenter.default.post(name:Notification.Name("leavly.lockDemo"),object:nil)}.leavlyButton().accessibilityIdentifier("settings_lock_now")}
            if !auth.error.isEmpty{Text(auth.error).font(.caption)}
            Toggle("Show balances in widgets",isOn:$widgetShare).accessibilityIdentifier("settings_widget_share").onChange(of:widgetShare){_,_ in LeavlyCompanionSync.shared.publish(state:vm.state,goal:vm.profile.goalHours)}
            Toggle("Sync balances to Apple Watch",isOn:$watchShare).accessibilityIdentifier("settings_wear_share").onChange(of:watchShare){_,_ in LeavlyCompanionSync.shared.publish(state:vm.state,goal:vm.profile.goalHours)}
            Toggle("Allow Siri to read demo PTO",isOn:$siriShare).onChange(of:siriShare){_,_ in LeavlyCompanionSync.shared.publish(state:vm.state,goal:vm.profile.goalHours)}.accessibilityIdentifier("settings_siri_share")
            Toggle("Show demo exchange status on Lock Screen",isOn:$liveActivityShare).onChange(of:liveActivityShare){_,enabled in if !enabled{LeavlyLiveActivity.clear()}}.accessibilityIdentifier("settings_live_activity")
            Toggle("Remote push (Firebase)",isOn:Binding(get:{remoteEnabled},set:{value in Task{await remote.toggle(value)}})).accessibilityIdentifier("settings_remote_notifications")
            Text(remote.configured ? "Firebase configured; delivery not verified.":"Remote delivery not configured.").font(.caption)
            if !remote.token.isEmpty && remoteEnabled{Button("Copy push test token"){UIPasteboard.general.string=remote.token}.accessibilityIdentifier("settings_copy_push_token")}
            if !remote.status.isEmpty{Text(remote.status).font(.caption)}
            #if DEBUG
            Button("Simulate recipient push"){remote.receive(["employee":vm.state.current,"category":"Account","title":"LEAVLY test","body":"Simulated local test payload."],simulated:true)}.accessibilityIdentifier("settings_simulate_push")
            #endif
            Button("Sign out of demo"){NotificationCenter.default.post(name:Notification.Name("leavly.signOut"),object:nil)}.leavlyButton().accessibilityIdentifier("settings_account_btn_sign_out")
        }.onAppear{name=vm.profile.displayName}.onChange(of:vm.state.current){_,_ in name=vm.profile.displayName}
    }
}
