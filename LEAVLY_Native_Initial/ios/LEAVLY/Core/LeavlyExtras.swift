import Foundation
struct LeavlyProfile:Codable{
    var displayName=""
    var goalHours=0
    var alerts=false
}
struct LeavlyNotice:Codable,Identifiable{
    let id:String,employee:String,category:String,title:String,body:String,destination:String
    var read=false
}
struct BalanceSample:Codable,Identifiable{
    var id=UUID()
    let hours:Int,cents:Int64,date:Date
}
struct LeavlyExtras:Codable{
    var profiles:[String:LeavlyProfile]=[:]
    var readReceiptIDs:Set<String>=[]
    var notices:[LeavlyNotice]=[]
    var history:[String:[BalanceSample]]=[:]
    init(){}
    enum CodingKeys:String,CodingKey{case profiles,readReceiptIDs,notices,history}
    init(from decoder:Decoder)throws{
        let c=try decoder.container(keyedBy:CodingKeys.self)
        profiles=try c.decodeIfPresent([String:LeavlyProfile].self,forKey:.profiles) ?? [:]
        readReceiptIDs=try c.decodeIfPresent(Set<String>.self,forKey:.readReceiptIDs) ?? []
        notices=try c.decodeIfPresent([LeavlyNotice].self,forKey:.notices) ?? []
        history=try c.decodeIfPresent([String:[BalanceSample]].self,forKey:.history) ?? [:]
    }
}
enum LeavlyInsights{
    static func recommendations(_ s:ExchangeState,goal:Int)->[Listing]{
        let remaining=max(0,goal-s.me.hours)
        return s.listings.filter{$0.owner != s.current && Int64($0.hours)*$0.rate<=s.me.cents}.sorted{
            let a=remaining>0 ? abs($0.hours-remaining):0,b=remaining>0 ? abs($1.hours-remaining):0
            if a != b{return a<b};if $0.rate != $1.rate{return $0.rate<$1.rate};return $0.id<$1.id
        }
    }
    static func category(_ text:String)->String{
        if text.hasPrefix("Purchased"){return "Purchases"}
        if text.hasPrefix("Listed"){return "Listings"}
        if text.hasPrefix("Cancelled"){return "Cancellations"}
        if text.hasPrefix("Donated"){return "Donations"}
        if text.hasPrefix("Sent"){return "Payments"}
        return "Other"
    }
    static func events(before:ExchangeState,after:ExchangeState)->[LeavlyNotice]{
        guard let r=after.receipts.last,!before.receipts.contains(where:{$0.id==r.id}) else{return []}
        var result:[LeavlyNotice]=[]
        for e in after.employees{
            guard let old=before.employees.first(where:{$0.id==e.id}) else{continue}
            let h=e.hours-old.hours,c=e.cents-old.cents
            let title:String
            if h>0 && c<0{title="PTO purchased"}else if h<0 && c>0{title="PTO sold"}else if h>0{title="PTO received"}else if h<0{title="PTO donated"}else if c>0{title="Money received"}else if c<0{title="Money sent"}else{continue}
            let parts=[h==0 ? nil:"\(h>0 ? "+" : "")\(h) h",c==0 ? nil:"\(c>0 ? "+" : "-")\(demoMoney(abs(c)))"].compactMap{$0}
            result.append(.init(id:r.id+"-"+e.id,employee:e.id,category:"Transactions",title:title,body:parts.joined(separator:" · "),destination:"activity"))
        }
        if r.text.hasPrefix("Listed "){
            for e in after.employees where e.id != after.current{
                result.append(.init(id:r.id+"-"+e.id,employee:e.id,category:"Market",title:"New PTO listing",body:"A coworker listed time for exchange.",destination:"market"))
            }
        }
        if !result.contains(where:{$0.employee==after.current}){
            result.append(.init(id:r.id+"-"+after.current,employee:after.current,category:"Transactions",title:"Exchange updated",body:r.text,destination:"activity"))
        }
        return result
    }
    static func record(before:ExchangeState,after:ExchangeState,extras:inout LeavlyExtras){
        for e in after.employees{
            guard let old=before.employees.first(where:{$0.id==e.id}),old.hours != e.hours || old.cents != e.cents else{continue}
            let now=Date()
            var samples=extras.history[e.id] ?? []
            if samples.isEmpty{samples.append(.init(hours:old.hours,cents:old.cents,date:now.addingTimeInterval(-1)))}
            samples.append(.init(hours:e.hours,cents:e.cents,date:now))
            extras.history[e.id]=Array(samples.suffix(100))
        }
    }
}
