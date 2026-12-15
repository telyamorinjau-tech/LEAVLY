import ActivityKit
import Foundation
@MainActor enum LeavlyLiveActivity{
    static func show(){
        guard UserDefaults.standard.bool(forKey:"leavly.liveActivityShare"),!UserDefaults.standard.bool(forKey:"leavly.biometricLock"),ActivityAuthorizationInfo().areActivitiesEnabled else{return}
        Task{
            for item in Activity<LeavlyActivityAttributes>.activities{await item.end(nil,dismissalPolicy:.immediate)}
            let state=LeavlyActivityAttributes.ContentState(status:"Demo exchange saved")
            let content=ActivityContent(state:state,staleDate:Date().addingTimeInterval(60))
            if let item=try? Activity.request(attributes:LeavlyActivityAttributes(reference:UUID().uuidString),content:content,pushType:nil){
                try? await Task.sleep(for:.seconds(20))
                await item.end(content,dismissalPolicy:.immediate)
            }
        }
    }
    static func clear(){Task{for item in Activity<LeavlyActivityAttributes>.activities{await item.end(nil,dismissalPolicy:.immediate)}}}
}
