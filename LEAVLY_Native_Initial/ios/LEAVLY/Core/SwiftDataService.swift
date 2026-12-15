import Foundation
import SwiftData
@Model final class DemoRecord {
    @Attribute(.unique) var key:String
    var payload:Data
    init(key:String,payload:Data){self.key=key;self.payload=payload}
}
@MainActor final class SwiftDataService {
    private let container:ModelContainer
    private let context:ModelContext
    init(inMemory:Bool=false)throws{let schema=Schema([DemoRecord.self]);let c=try ModelContainer(for:schema,configurations:[ModelConfiguration(schema:schema,isStoredInMemoryOnly:inMemory)]);container=c;context=c.mainContext;context.autosaveEnabled=false}
    private func record(_ key:String="demo")throws->DemoRecord?{try context.fetch(FetchDescriptor<DemoRecord>()).first{$0.key==key}}
    func readExtras()throws->LeavlyExtras{guard let r=try record("extras") else{return LeavlyExtras()};return try JSONDecoder().decode(LeavlyExtras.self,from:r.payload)}
    func saveExtras(_ extras:LeavlyExtras)throws{let payload=try JSONEncoder().encode(extras);do{if let r=try record("extras"){r.payload=payload}else{context.insert(DemoRecord(key:"extras",payload:payload))};try context.save()}catch{context.rollback();throw error}}
    func read()throws->ExchangeState{guard let record=try record()else{return ExchangeRules.initial()};return try JSONDecoder().decode(ExchangeState.self,from:record.payload)}
    @discardableResult func change(_ operation:(ExchangeState)throws->ExchangeState)throws->ExchangeState{let next=try operation(read());let payload=try JSONEncoder().encode(next);do{if let record=try record(){record.payload=payload}else{context.insert(DemoRecord(key:"demo",payload:payload))};try context.save();return next}catch{context.rollback();throw error}}
}
