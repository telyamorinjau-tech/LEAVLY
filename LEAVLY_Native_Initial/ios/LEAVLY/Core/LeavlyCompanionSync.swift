import Foundation
import WatchConnectivity
import WidgetKit

@MainActor final class LeavlyCompanionSync: NSObject, WCSessionDelegate {
    static let shared = LeavlyCompanionSync()
    private var latest: [String: Any] = [:]
    private override init() {
        super.init()
        if WCSession.isSupported() { WCSession.default.delegate=self;WCSession.default.activate() }
    }
    func publish(state: ExchangeState, goal: Int) {
        latest=["hours":state.me.hours,"available":state.available(state.current),"goal":goal,"wallet":demoMoney(state.me.cents),"updated":Date().timeIntervalSince1970]
        if let defaults=UserDefaults(suiteName:"group.com.leavly.demo"){
            defaults.set(latest,forKey:"demoSnapshot")
            WidgetCenter.shared.reloadAllTimelines()
        }
        send()
    }
    private func send(){
        guard WCSession.isSupported(),WCSession.default.activationState == .activated,!latest.isEmpty else{return}
        try? WCSession.default.updateApplicationContext(latest)
    }
    nonisolated func session(_ session: WCSession, activationDidCompleteWith activationState: WCSessionActivationState, error: (any Error)?) {
        Task { @MainActor in self.send() }
    }
    nonisolated func sessionDidBecomeInactive(_ session: WCSession) {}
    nonisolated func sessionDidDeactivate(_ session: WCSession) { session.activate() }
}
