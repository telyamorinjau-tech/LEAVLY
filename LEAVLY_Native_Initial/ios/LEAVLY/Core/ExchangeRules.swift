import Foundation
struct Employee:Codable,Identifiable { let id:String;let name:String;var hours:Int;var cents:Int64 }
struct Listing:Codable,Identifiable { let id:String;let owner:String;let hours:Int;let rate:Int64;let anonymous:Bool }
struct Receipt:Codable,Identifiable { let id:String;let text:String }
struct ExchangeState:Codable {
    var employees:[Employee];var listings:[Listing];var receipts:[Receipt];var current:String
    var me:Employee { employees.first{$0.id==current}! }
    func available(_ id:String)->Int{(employees.first{$0.id==id}?.hours ?? 0)-listings.filter{$0.owner==id}.reduce(0){$0+$1.hours}}
}
struct DemoFailure:LocalizedError{let message:String;var errorDescription:String?{message}}
enum ExchangeRules {
    static func initial()->ExchangeState{ExchangeState(employees:[Employee(id:"ava",name:"Ava Chen",hours:80,cents:50000),Employee(id:"leo",name:"Leo Patel",hours:48,cents:50000),Employee(id:"maya",name:"Maya Reed",hours:24,cents:50000)],listings:[Listing(id:"seed-1",owner:"leo",hours:8,rate:1500,anonymous:false)],receipts:[],current:"ava")}
    static func switched(_ s:ExchangeState,id:String)throws->ExchangeState{guard s.employees.contains(where:{$0.id==id})else{throw DemoFailure(message:"Unknown employee")};var n=s;n.current=id;return n}
    static func list(_ s:ExchangeState,hours:Int,rate:Int64,anonymous:Bool=false)throws->ExchangeState{guard hours>0,hours<=s.available(s.current),(1...100000).contains(rate)else{throw DemoFailure(message:"Invalid hours or price")};var n=s;n.listings.append(Listing(id:UUID().uuidString,owner:s.current,hours:hours,rate:rate,anonymous:anonymous));n.receipts.append(Receipt(id:UUID().uuidString,text:"Listed \(hours) hours"));return n}
    static func cancel(_ s:ExchangeState,id:String)throws->ExchangeState{guard let l=s.listings.first(where:{$0.id==id && $0.owner==s.current})else{throw DemoFailure(message:"Listing unavailable")};var n=s;n.listings.removeAll{$0.id==id};n.receipts.append(Receipt(id:UUID().uuidString,text:"Cancelled listing of \(l.hours) hours"));return n}
    static func buy(_ s:ExchangeState,id:String)throws->ExchangeState{guard let l=s.listings.first(where:{$0.id==id}),l.owner != s.current else{throw DemoFailure(message:"Listing unavailable")};let cost=Int64(l.hours)*l.rate;guard s.me.cents>=cost else{throw DemoFailure(message:"Insufficient demo funds")};var n=s;for i in n.employees.indices{if n.employees[i].id==s.current{n.employees[i].hours+=l.hours;n.employees[i].cents-=cost}else if n.employees[i].id==l.owner{n.employees[i].hours-=l.hours;n.employees[i].cents+=cost}};n.listings.removeAll{$0.id==id};n.receipts.append(Receipt(id:UUID().uuidString,text:"Purchased \(l.hours) hours for \(demoMoney(cost))"));return n}
    static func transfer(_ s:ExchangeState,to:String,amount:Int64,pto:Bool)throws->ExchangeState{guard to != s.current,s.employees.contains(where:{$0.id==to}),amount>0,amount<=(pto ? Int64(s.available(s.current)):s.me.cents)else{throw DemoFailure(message:"Invalid recipient, amount or insufficient balance")};var n=s;for i in n.employees.indices{let id=n.employees[i].id;let delta=id==s.current ? -amount : id==to ? amount : 0;if pto{n.employees[i].hours+=Int(delta)}else{n.employees[i].cents+=delta}};n.receipts.append(Receipt(id:UUID().uuidString,text:pto ? "Donated \(amount) hours":"Sent \(demoMoney(amount))"));return n}
}
func demoMoney(_ cents:Int64)->String{(Decimal(cents)/100).formatted(.currency(code:"USD"))}

func parseDemoUSD(_ input:String)->Int64? {
 let value=input.trimmingCharacters(in:.whitespacesAndNewlines)
 guard value.range(of:"^[0-9]+(\\.[0-9]{1,2})?$",options:.regularExpression) != nil else{return nil}
 let parts=value.split(separator:".",omittingEmptySubsequences:false)
 guard let whole=Int64(parts[0]),whole <= (Int64.max-99)/100 else{return nil}
 let fraction=parts.count==2 ? Int64(String(parts[1])+(parts[1].count==1 ? "0":"")) ?? 0 : 0
 return whole*100+fraction
}
