import SwiftUI
struct LeavlyAccountGate<Content:View>:View{
    @Bindable var vm:ExchangeViewModel
    @AppStorage("leavly.activeEmployee") private var activeEmployee=""
    @AppStorage("leavly.biometricLock") private var biometricLock=false
    @Environment(\.scenePhase) private var phase
    @State private var unlocked=false
    @State private var initialized=false
    @State private var auth=LeavlyAccountViewModel()
    @ViewBuilder var content:()->Content
    var body:some View{
        Group{
            if testMode || (!activeEmployee.isEmpty && unlocked && initialized){content()}
            else if !initialized{ProgressView()}
            else if !activeEmployee.isEmpty{
                LeavlyScreen{
                    Text("LEAVLY is locked").font(.largeTitle.bold())
                    Button("Unlock"){Task{if await auth.authenticate(biometricsOnly:true){unlocked=true}}}.leavlyButton(prominent:true).disabled(auth.busy).accessibilityIdentifier("auth_biometric_unlock")
                    if !auth.error.isEmpty{Text(auth.error)}
                    Button("Sign out of demo",action:signOut).accessibilityIdentifier("auth_biometric_sign_out")
                }
            }else{LeavlyAccountView{employee in
                if vm.selectEmployee(employee){activeEmployee=employee;unlocked = !biometricLock}
            }}
        }.task{
            if !activeEmployee.isEmpty && !vm.selectEmployee(activeEmployee){activeEmployee=""}
            unlocked = !biometricLock;initialized=true
        }.onChange(of:phase){_,value in if value == .background && biometricLock{unlocked=false;LeavlyCompanionSync.shared.clear()}}
        .onReceive(NotificationCenter.default.publisher(for:Notification.Name("leavly.lockDemo"))){_ in unlocked=false;LeavlyCompanionSync.shared.clear()}
        .onReceive(NotificationCenter.default.publisher(for:Notification.Name("leavly.signOut"))){_ in signOut()}
    }
    private func signOut(){
        activeEmployee="";unlocked=false
        LeavlyCompanionSync.shared.clear()
        NotificationCenter.default.post(name:Notification.Name("leavly.disableRemote"),object:nil)
    }
    private var testMode:Bool{
        #if DEBUG
        ProcessInfo.processInfo.arguments.contains("--leavly-ui-test")
        #else
        false
        #endif
    }
}
