import SwiftUI
struct LeavlyAccountGate<Content:View>:View{
    @State private var unlocked=false
    @ViewBuilder var content:()->Content
    var body:some View{
        Group{
            if unlocked || testMode{content()}
            else{LeavlyAccountView{unlocked=true}}
        }.onReceive(NotificationCenter.default.publisher(for:Notification.Name("leavly.lockDemo"))){_ in unlocked=false}
    }
    private var testMode:Bool{
        #if DEBUG
        ProcessInfo.processInfo.arguments.contains("--leavly-ui-test")
        #else
        false
        #endif
    }
}
