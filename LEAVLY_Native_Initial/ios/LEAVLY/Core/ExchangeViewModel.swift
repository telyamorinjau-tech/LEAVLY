import SwiftUI
import UserNotifications
@MainActor @Observable final class ExchangeViewModel{
    let service:SwiftDataService
    var state:ExchangeState
    var extras:LeavlyExtras
    var message:String?
    var successCount=0
    var failureCount=0
    init(service:SwiftDataService)throws{self.service=service;state=try service.read();extras=try service.readExtras()}
    var profile:LeavlyProfile{extras.profiles[state.current] ?? LeavlyProfile()}
    var notices:[LeavlyNotice]{extras.notices.filter{$0.employee==state.current}}
    var unreadCount:Int{notices.filter{!$0.read}.count}
    func updateExtras(_ operation:(inout LeavlyExtras)->Void){
        var next=extras;operation(&next)
        do{try service.saveExtras(next);extras=next}catch{message=error.localizedDescription}
    }
    func saveProfile(_ value:LeavlyProfile){let id=state.current;updateExtras{$0.profiles[id]=value}}
    func markRead(_ id:String){let employee=state.current;updateExtras{for i in $0.notices.indices where $0.notices[i].employee==employee && $0.notices[i].id==id{$0.notices[i].read=true}}}
    func markAllRead(){let employee=state.current;updateExtras{for i in $0.notices.indices where $0.notices[i].employee==employee{$0.notices[i].read=true}}}
    func dismiss(_ id:String){let employee=state.current;updateExtras{$0.notices.removeAll{$0.employee==employee && $0.id==id}}}
    func selectEmployee(_ id:String)->Bool{
        do{state=try service.change{try ExchangeRules.switched($0,id:id)};return true}catch{message=error.localizedDescription;return false}
    }
    func reset(){
        do{state=try service.change{_ in ExchangeRules.initial()};try service.saveExtras(LeavlyExtras());extras=LeavlyExtras();UserDefaults.standard.set(state.current,forKey:"leavly.activeEmployee");LeavlyCompanionSync.shared.clear();message="Saved"}catch{message=error.localizedDescription}
    }
    func perform(_ operation:(ExchangeState)throws->ExchangeState){
        let before=state
        do{
            state=try service.change(operation);message="Saved"
            let events=LeavlyInsights.events(before:before,after:state)
            if !events.isEmpty{
                let after=state
                updateExtras{next in
                    LeavlyInsights.record(before:before,after:after,extras:&next)
                    let ids=Set(next.notices.map(\.id))
                    next.notices=Array((next.notices+events.filter{!ids.contains($0.id)}).suffix(200))
                }
                successCount += 1
                LeavlyLiveActivity.show()
                if profile.alerts{
                    for notice in events where notice.employee==state.current{
                        let content=UNMutableNotificationContent();content.title=notice.title;content.body=notice.body;content.sound = .default;content.userInfo=["destination":notice.destination,"employee":notice.employee]
                        let request=UNNotificationRequest(identifier:notice.id,content:content,trigger:nil)
                        Task{try? await UNUserNotificationCenter.current().add(request)}
                    }
                }
            }
            LeavlyCompanionSync.shared.publish(state:state,goal:profile.goalHours)
        }catch{failureCount += 1;message=error.localizedDescription}
    }
}
