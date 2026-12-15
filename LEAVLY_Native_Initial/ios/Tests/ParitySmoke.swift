import Foundation
@main struct ParitySmoke{
    static func main()throws{
        let initial=ExchangeRules.initial()
        let purchased=try ExchangeRules.buy(initial,id:"seed-1")
        precondition(purchased.me.hours==88 && purchased.me.cents==38000)
        let notices=LeavlyInsights.events(before:initial,after:purchased)
        precondition(notices.count==2 && notices.contains{$0.employee=="ava" && $0.title=="PTO purchased"} && notices.contains{$0.employee=="leo" && $0.title=="PTO sold"})
        precondition(LeavlyInsights.events(before:purchased,after:purchased).isEmpty)
        var extras=LeavlyExtras()
        LeavlyInsights.record(before:initial,after:purchased,extras:&extras)
        precondition(extras.history["ava"]?.count==2 && extras.history["leo"]?.count==2)
        precondition(extras.history["maya"]==nil)
        precondition(LeavlyInsights.recommendations(initial,goal:100).map(\.id)==["seed-1"])
        precondition(LeavlyInsights.recommendations(purchased,goal:100).isEmpty)
        let sent=try ExchangeRules.transfer(purchased,to:"maya",amount:500,pto:false)
        precondition(LeavlyInsights.events(before:purchased,after:sent).contains{$0.employee=="maya" && $0.title=="Money received"})
        let listed=try ExchangeRules.list(sent,hours:1,rate:100,anonymous:true)
        precondition(LeavlyInsights.events(before:sent,after:listed).count==3)
        let oldJSON=Data("{\"profiles\":{},\"readReceiptIDs\":[]}".utf8)
        let migrated=try JSONDecoder().decode(LeavlyExtras.self,from:oldJSON)
        precondition(migrated.notices.isEmpty && migrated.history.isEmpty)
        print("LEAVLY parity smoke assertions passed")
    }
}
