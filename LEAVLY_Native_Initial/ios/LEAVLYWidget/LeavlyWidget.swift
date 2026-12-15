import SwiftUI
import WidgetKit
struct LeavlyWidgetEntry:TimelineEntry{
    let date:Date
    let hours:Int?
    let goal:Int?
}
struct LeavlyWidgetProvider:TimelineProvider{
    func placeholder(in context:Context)->LeavlyWidgetEntry{.init(date:.now,hours:80,goal:40)}
    func getSnapshot(in context:Context,completion:@escaping(LeavlyWidgetEntry)->Void){completion(context.isPreview ? placeholder(in:context):entry())}
    func getTimeline(in context:Context,completion:@escaping(Timeline<LeavlyWidgetEntry>)->Void){
        completion(Timeline(entries:[entry()],policy:.after(Date().addingTimeInterval(900))))
    }
    private func entry()->LeavlyWidgetEntry{
        let snapshot=UserDefaults(suiteName:"group.com.leavly.demo")?.dictionary(forKey:"demoSnapshot")
        return .init(date:.now,hours:snapshot?["available"] as? Int,goal:snapshot?["goal"] as? Int)
    }
}
struct LeavlyWidgetView:View{
    let entry:LeavlyWidgetEntry
    var body:some View{
        VStack(alignment:.leading,spacing:8){
            Label("LEAVLY demo",systemImage:"leaf.fill").font(.caption.bold())
            if let hours=entry.hours,let goal=entry.goal{
                Text("\(hours) h").font(.largeTitle.bold()).privacySensitive()
                Text("Available PTO").font(.caption)
                ProgressView(value:min(Double(max(0,hours))/Double(max(1,goal)),1))
                Text("Goal \(goal) h").font(.caption2).privacySensitive()
            }else{Text("Open LEAVLY to sync sample data.").font(.caption)}
        }.containerBackground(.fill.tertiary,for:.widget)
    }
}
@main struct LeavlyWidget:Widget{
    var body:some WidgetConfiguration{
        StaticConfiguration(kind:"LeavlyDemoPTO",provider:LeavlyWidgetProvider()){LeavlyWidgetView(entry:$0)}
            .configurationDisplayName("LEAVLY demo PTO").description("Available sample PTO and savings goal.").supportedFamilies([.systemSmall,.systemMedium])
    }
}
