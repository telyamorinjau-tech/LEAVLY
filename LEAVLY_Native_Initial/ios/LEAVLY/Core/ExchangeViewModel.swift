import SwiftUI
import UserNotifications
@MainActor @Observable final class ExchangeViewModel {
    let service:SwiftDataService
    var state:ExchangeState
    var extras:LeavlyExtras
    var message:String?
    var successCount=0
    var failureCount=0
    init(service:SwiftDataService)throws{
        self.service=service
        state=try service.read()
        extras=try service.readExtras()
    }
    var profile:LeavlyProfile{extras.profiles[state.current] ?? LeavlyProfile()}
    var unreadCount:Int{state.receipts.filter{!extras.readReceiptIDs.contains($0.id)}.count}
    func updateExtras(_ operation:(inout LeavlyExtras)->Void){
        var next=extras;operation(&next)
        do{try service.saveExtras(next);extras=next}catch{message=error.localizedDescription}
    }
    func saveProfile(_ value:LeavlyProfile){let id=state.current;updateExtras{$0.profiles[id]=value}}
    func markRead(_ id:String){updateExtras{$0.readReceiptIDs.insert(id)}}
    func markAllRead(){let ids=state.receipts.map(\.id);updateExtras{$0.readReceiptIDs.formUnion(ids)}}
    func selectEmployee(_ id:String)->Bool{
        do{state=try service.change{try ExchangeRules.switched($0,id:id)};return true}
        catch{message=error.localizedDescription;return false}
    }
    func perform(_ operation:(ExchangeState)throws->ExchangeState){
        let previous=state.receipts.last?.id
        do{
            state=try service.change(operation);message="Saved"
            LeavlyCompanionSync.shared.publish(state:state,goal:profile.goalHours)
            if let receipt=state.receipts.last,receipt.id != previous{
                successCount += 1
                if profile.alerts {
                    let content=UNMutableNotificationContent()
                    content.title="LEAVLY demo activity";content.body=receipt.text;content.sound = .default
                    let request=UNNotificationRequest(identifier:receipt.id,content:content,trigger:nil)
                    Task { try? await UNUserNotificationCenter.current().add(request) }
                }
            }
        }catch{failureCount += 1;message=error.localizedDescription}
    }
}
