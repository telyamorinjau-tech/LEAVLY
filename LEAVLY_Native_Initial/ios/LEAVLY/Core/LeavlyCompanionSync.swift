import Foundation
import WatchConnectivity
import WidgetKit

@MainActor final class LeavlyCompanionSync:NSObject,WCSessionDelegate{
    static let shared=LeavlyCompanionSync()
    private var latest:[String:Any]=[:]
    private override init(){super.init();if WCSession.isSupported(){WCSession.default.delegate=self;WCSession.default.activate()}}
    func publish(state:ExchangeState,goal:Int){
        let defaults=UserDefaults.standard
        let permitted = !defaults.bool(forKey:"leavly.biometricLock") && !(defaults.string(forKey:"leavly.activeEmployee") ?? "").isEmpty
        let data:[String:Any]=["hours":state.me.hours,"available":state.available(state.current),"goal":goal,"wallet":demoMoney(state.me.cents),"updated":Date().timeIntervalSince1970]
        let hidden:[String:Any]=["updated":Date().timeIntervalSince1970,"shared":false]
        latest=permitted && defaults.bool(forKey:"leavly.watchShare") ? data : hidden
        writeWidget(permitted && defaults.bool(forKey:"leavly.widgetShare") ? data : nil)
        if permitted && defaults.bool(forKey:"leavly.siriShare"){defaults.set(["employee":state.current,"hours":state.me.hours],forKey:"leavly.siriSnapshot")}
        else{defaults.removeObject(forKey:"leavly.siriSnapshot")}
        send()
    }
    func clear(){UserDefaults.standard.removeObject(forKey:"leavly.siriSnapshot");LeavlyLiveActivity.clear();latest=["updated":Date().timeIntervalSince1970,"shared":false];writeWidget(nil);send()}
    private func writeWidget(_ data:[String:Any]?){let d=UserDefaults(suiteName:"group.com.leavly.demo");d?.set(data,forKey:"demoSnapshot");WidgetCenter.shared.reloadAllTimelines()}
    private func send(){guard WCSession.isSupported(),WCSession.default.activationState == .activated,!latest.isEmpty else{return};try? WCSession.default.updateApplicationContext(latest)}
    nonisolated func session(_ session:WCSession,activationDidCompleteWith activationState:WCSessionActivationState,error:(any Error)?){Task{@MainActor in self.send()}}
    nonisolated func sessionDidBecomeInactive(_ session:WCSession){}
    nonisolated func sessionDidDeactivate(_ session:WCSession){session.activate()}
    nonisolated func session(_ session:WCSession,didReceiveMessage message:[String:Any]){Task{@MainActor in
        // Refresh from the current snapshot only while sharing is still permitted.
        if self.latest["hours"] != nil {
            self.latest["updated"]=Date().timeIntervalSince1970
        }
        self.send()
    }}
}
