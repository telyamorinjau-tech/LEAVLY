import SwiftUI
import WidgetKit
struct WatchPTOEntry:TimelineEntry{
    let date:Date
    let hours:Int?
}
struct WatchPTOProvider:TimelineProvider{
    func placeholder(in context:Context)->WatchPTOEntry{.init(date:.now,hours:nil)}
    func getSnapshot(in context:Context,completion:@escaping(WatchPTOEntry)->Void){completion(entries().first ?? placeholder(in:context))}
    func getTimeline(in context:Context,completion:@escaping(Timeline<WatchPTOEntry>)->Void){
        completion(Timeline(entries:entries(),policy:.atEnd))
    }
    private func entries()->[WatchPTOEntry]{
        let now=Date()
        let s=UserDefaults(suiteName:"group.com.leavly.demo")?.dictionary(forKey:"watchSnapshot")
        guard let h=s?["hours"] as? Int,let t=s?["updated"] as? Double else{return [.init(date:now,hours:nil)]}
        let expiry=Date(timeIntervalSince1970:t+600)
        guard now<expiry,now.timeIntervalSince1970>=t else{return [.init(date:now,hours:nil)]}
        return [.init(date:now,hours:h),.init(date:expiry,hours:nil)]
    }
}
@main struct LeavlyWatchComplication:Widget{
    var body:some WidgetConfiguration{
        StaticConfiguration(kind:"LeavlyWatchPTO",provider:WatchPTOProvider()){entry in
            VStack(spacing:2){
                Text("PTO").font(.caption2)
                Text(entry.hours.map{"\($0) h"} ?? "—").font(.headline).privacySensitive()
            }.containerBackground(.fill.tertiary,for:.widget)
        }.configurationDisplayName("LEAVLY PTO").description("Opt-in sample PTO balance.").supportedFamilies([.accessoryCircular,.accessoryRectangular,.accessoryInline])
    }
}
