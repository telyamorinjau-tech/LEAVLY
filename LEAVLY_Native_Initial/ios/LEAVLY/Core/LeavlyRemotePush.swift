import Foundation
import UIKit
import SwiftUI
import UserNotifications
@preconcurrency import FirebaseCore
@preconcurrency import FirebaseMessaging
@MainActor @Observable final class LeavlyRemotePush {
    static let shared=LeavlyRemotePush()
    weak var receiver:ExchangeViewModel?
    var configured:Bool{FirebaseApp.app() != nil}
    var token=""
    var status=""
    var enabled:Bool{UserDefaults.standard.bool(forKey:"leavly.remotePush")}
    func initialize(){
        if FirebaseApp.app()==nil,Bundle.main.path(forResource:"GoogleService-Info",ofType:"plist") != nil{FirebaseApp.configure()}
        if configured{Messaging.messaging().delegate=LeavlyPushDelegate.messagingProxy}
    }
    func restore(){
        guard configured,enabled,!(UserDefaults.standard.string(forKey:"leavly.activeEmployee") ?? "").isEmpty else{return}
        Messaging.messaging().isAutoInitEnabled=true
        UIApplication.shared.registerForRemoteNotifications()
    }
    func toggle(_ value:Bool)async{
        if !value{disable();return}
        guard configured else{status="Firebase client configuration required.";return}
        do{
            guard try await UNUserNotificationCenter.current().requestAuthorization(options:[.alert,.sound,.badge]) else{status="Permission denied.";return}
            guard !(UserDefaults.standard.string(forKey:"leavly.activeEmployee") ?? "").isEmpty else{return}
            UserDefaults.standard.set(true,forKey:"leavly.remotePush");restore();status="Registration requested. Live APNs delivery requires Apple signing."
        }catch{status=error.localizedDescription}
    }
    func disable(){
        UserDefaults.standard.set(false,forKey:"leavly.remotePush");token=""
        if configured{Messaging.messaging().isAutoInitEnabled=false;Messaging.messaging().deleteToken{_ in}}
        UIApplication.shared.unregisterForRemoteNotifications();status="Remote push disabled."
    }
    func receive(_ data:[String:String],simulated:Bool=false){
        let active=UserDefaults.standard.string(forKey:"leavly.activeEmployee") ?? ""
        guard let employee=data["employee"],!active.isEmpty,employee==active,["ava","leo","maya"].contains(employee),simulated || enabled,let receiver,receiver.state.current==employee else{return}
        let category=["Transactions","Market","Account"].contains(data["category"] ?? "") ? (data["category"] ?? "Account"):"Account"
        let destination=category=="Market" ? "market":category=="Transactions" ? "activity":"settings"
        let n=LeavlyNotice(id:(data["id"] ?? UUID().uuidString)+"-"+employee,employee:employee,category:category,title:String((data["title"] ?? "New update").prefix(80)),body:String((data["body"] ?? "Open LEAVLY for details.").prefix(240)),destination:destination)
        receiver.updateExtras{if !$0.notices.contains(where:{$0.id==n.id}){$0.notices=Array(($0.notices+[n]).suffix(200))}}
    }
}
final class LeavlyMessagingProxy:NSObject,MessagingDelegate{
    nonisolated func messaging(_ messaging:Messaging,didReceiveRegistrationToken fcmToken:String?){
        let token=fcmToken ?? ""
        Task{@MainActor in if LeavlyRemotePush.shared.enabled{LeavlyRemotePush.shared.token=token}}
    }
}
@MainActor final class LeavlyPushDelegate:NSObject,UIApplicationDelegate,UNUserNotificationCenterDelegate{
    static let messagingProxy=LeavlyMessagingProxy()
    func application(_ application:UIApplication,didFinishLaunchingWithOptions launchOptions:[UIApplication.LaunchOptionsKey:Any]?=nil)->Bool{
        UNUserNotificationCenter.current().delegate=self;LeavlyRemotePush.shared.initialize();return true
    }
    func application(_ application:UIApplication,didRegisterForRemoteNotificationsWithDeviceToken deviceToken:Data){
        if LeavlyRemotePush.shared.configured && LeavlyRemotePush.shared.enabled{Messaging.messaging().apnsToken=deviceToken}
    }
    func application(_ application:UIApplication,didFailToRegisterForRemoteNotificationsWithError error:any Error){LeavlyRemotePush.shared.status=error.localizedDescription}
    func application(_ application:UIApplication,didReceiveRemoteNotification userInfo:[AnyHashable:Any],fetchCompletionHandler completionHandler:@escaping(UIBackgroundFetchResult)->Void){
        LeavlyRemotePush.shared.receive(Self.extract(userInfo));completionHandler(.newData)
    }
    nonisolated private static func extract(_ info:[AnyHashable:Any])->[String:String]{
        var result:[String:String]=[:]
        for key in ["employee","category","title","body","destination","id"]{result[key]=info[key] as? String}
        result["id"]=result["id"] ?? info["gcm.message_id"] as? String
        return result
    }
    nonisolated func userNotificationCenter(_ center:UNUserNotificationCenter,willPresent notification:UNNotification,withCompletionHandler completionHandler:@escaping(UNNotificationPresentationOptions)->Void){
        let data=Self.extract(notification.request.content.userInfo)
        let active=UserDefaults.standard.string(forKey:"leavly.activeEmployee") ?? ""
        if !active.isEmpty && data["employee"]==active{completionHandler([.banner,.sound]);if data["category"] != nil{Task{@MainActor in LeavlyRemotePush.shared.receive(data)}}}
        else{completionHandler([])}
    }
    nonisolated func userNotificationCenter(_ center:UNUserNotificationCenter,didReceive response:UNNotificationResponse,withCompletionHandler completionHandler:@escaping()->Void){
        let data=Self.extract(response.notification.request.content.userInfo)
        let active=UserDefaults.standard.string(forKey:"leavly.activeEmployee") ?? ""
        if !active.isEmpty && data["employee"]==active{
            let destination=data["destination"] ?? (data["category"]=="Market" ? "market":data["category"]=="Transactions" ? "activity":"settings")
            Task{@MainActor in UserDefaults.standard.set(destination,forKey:"leavly.pendingRoute");NotificationCenter.default.post(name:Notification.Name("leavly.openRoute"),object:nil)}
        }
        completionHandler()
    }
}
