import SwiftUI
struct LeavlyProfileView:View{
    @Bindable var vm:ExchangeViewModel
    @State private var name=""
    @AppStorage("leavly.systemAppearance") private var systemAppearance=false
    var body:some View{
        LeavlyPanel{
            Text("Profile & preferences").font(.headline)
            LabeledContent("Sample employee",value:vm.state.me.name)
            TextField("Display nickname",text:$name).accessibilityIdentifier("settings_profile_input_name")
            Button("Save nickname"){
                var p=vm.profile;p.displayName=String(name.trimmingCharacters(in:.whitespacesAndNewlines).prefix(60));vm.saveProfile(p)
            }.buttonStyle(.glass).accessibilityIdentifier("settings_profile_btn_save")
            Toggle("Follow system appearance",isOn:$systemAppearance).accessibilityIdentifier("settings_appearance_toggle_system")
            Button("Lock demo profile"){NotificationCenter.default.post(name:Notification.Name("leavly.lockDemo"),object:nil)}.buttonStyle(.glass).accessibilityIdentifier("settings_profile_btn_lock")
        }.onAppear{name=vm.profile.displayName}.onChange(of:vm.state.current){_,_ in name=vm.profile.displayName}
    }
}
