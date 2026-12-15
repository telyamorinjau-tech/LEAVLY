import SwiftUI
import Combine
import WatchConnectivity
@MainActor final class LeavlyWatchModel:NSObject,ObservableObject,WCSessionDelegate{
    @Published var available:Int?
    @Published var goal:Int?
    @Published var wallet:String?
    @Published var updated:Date?
    override init(){
        super.init()
        if WCSession.isSupported(){WCSession.default.delegate=self;WCSession.default.activate()}
    }
    nonisolated func session(_ session:WCSession,activationDidCompleteWith activationState:WCSessionActivationState,error:(any Error)?){
        consume(session.receivedApplicationContext)
    }
    nonisolated func session(_ session:WCSession,didReceiveApplicationContext applicationContext:[String:Any]){consume(applicationContext)}
    nonisolated private func consume(_ snapshot:[String:Any]){
        let hours=snapshot["available"] as? Int
        let goal=snapshot["goal"] as? Int
        let wallet=snapshot["wallet"] as? String
        let timestamp=snapshot["updated"] as? Double
        Task{@MainActor in self.available=hours;self.goal=goal;self.wallet=wallet;self.updated=timestamp.map{Date(timeIntervalSince1970:$0)}}
    }
}
@main struct LeavlyWatchApp:App{
    @StateObject private var vm=LeavlyWatchModel()
    var body:some Scene{
        WindowGroup{
            ScrollView{
                VStack(alignment:.leading,spacing:10){
                    Label("LEAVLY demo",systemImage:"leaf.fill").font(.headline)
                    if let hours=vm.available{
                        Text("\(hours) h").font(.title.bold())
                        Text("Available PTO").font(.caption)
                        if let goal=vm.goal{ProgressView(value:min(Double(max(0,hours))/Double(max(1,goal)),1));Text("Goal \(goal) h").font(.caption2)}
                        if let wallet=vm.wallet{Text(wallet).font(.headline);Text("Demo wallet").font(.caption)}
                        if let updated=vm.updated{Text(updated,style:.relative).font(.caption2)}
                    }else{Text("Open LEAVLY on your paired iPhone to sync sample data.").font(.caption)}
                }
            }
        }
    }
}
