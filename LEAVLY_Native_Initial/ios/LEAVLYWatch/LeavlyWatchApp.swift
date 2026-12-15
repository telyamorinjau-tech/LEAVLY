import SwiftUI
import Combine
import WidgetKit
import WatchConnectivity
@MainActor final class LeavlyWatchModel:NSObject,ObservableObject,WCSessionDelegate{
    @Published var hours:Int?
    @Published var goal:Int?
    @Published var wallet:String?
    @Published var updated:Date?
    @Published var connection="Connect your iPhone"
    override init(){super.init();if WCSession.isSupported(){WCSession.default.delegate=self;WCSession.default.activate()}}
    func refresh(){
        guard WCSession.isSupported(),WCSession.default.activationState == .activated,WCSession.default.isReachable else{connection="Phone disconnected";hours=nil;wallet=nil;return}
        connection="Refreshing…";WCSession.default.sendMessage(["refresh":true],replyHandler:nil,errorHandler:{_ in Task{@MainActor in self.connection="Connection unavailable"}})
    }
    nonisolated func session(_ session:WCSession,activationDidCompleteWith activationState:WCSessionActivationState,error:(any Error)?){consume(session.receivedApplicationContext)}
    nonisolated func session(_ session:WCSession,didReceiveApplicationContext applicationContext:[String:Any]){consume(applicationContext)}
    nonisolated private func consume(_ s:[String:Any]){
        let hours=s["hours"] as? Int,goal=s["goal"] as? Int,wallet=s["wallet"] as? String,date=(s["updated"] as? Double).map{Date(timeIntervalSince1970:$0)}
        Task{@MainActor in
            self.hours=hours;self.goal=goal;self.wallet=wallet;self.updated=date;self.connection=hours==nil ? "Sharing disabled":"Last balance received"
            let d=UserDefaults(suiteName:"group.com.leavly.demo")
            if let hours,let date{d?.set(["hours":hours,"updated":date.timeIntervalSince1970],forKey:"watchSnapshot")}
            else{d?.removeObject(forKey:"watchSnapshot")}
            WidgetCenter.shared.reloadAllTimelines()
        }
    }
}
@main struct LeavlyWatchApp:App{
    @StateObject private var vm=LeavlyWatchModel()
    var body:some Scene{WindowGroup{
        TimelineView(.periodic(from:.now,by:1)){context in
            ScrollView{
                VStack(spacing:8){
                    Text("leavly.").font(.headline).foregroundStyle(.mint)
                    if let hours=vm.hours,let date=vm.updated,context.date.timeIntervalSince(date)>=0,context.date.timeIntervalSince(date)<600{
                        Text("\(hours) h PTO").font(.title.bold())
                        if let wallet=vm.wallet{Text(wallet)}
                        if let goal=vm.goal,goal>0{ProgressView(value:min(Double(hours)/Double(goal),1));Text("Goal \(goal) h").font(.caption)}
                        Text("Demo · synced").font(.caption2)
                    }else{Text("Balances hidden");Text("Enable watch sharing on your iPhone.").font(.caption2)}
                    Button("Refresh"){vm.refresh()}
                    Text(vm.connection).font(.caption2)
                }
            }
        }
    }}
}
