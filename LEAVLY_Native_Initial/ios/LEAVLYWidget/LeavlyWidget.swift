import SwiftUI
import WidgetKit
import AppIntents
struct LeavlyWidgetEntry:TimelineEntry{
    let date:Date
    let hours:Int?
    let goal:Int?
    let wallet:String?
}
struct LeavlyWidgetProvider:TimelineProvider{
    func placeholder(in context:Context)->LeavlyWidgetEntry{.init(date:.now,hours:nil,goal:nil,wallet:nil)}
    func getSnapshot(in context:Context,completion:@escaping(LeavlyWidgetEntry)->Void){completion(entry())}
    func getTimeline(in context:Context,completion:@escaping(Timeline<LeavlyWidgetEntry>)->Void){completion(Timeline(entries:[entry()],policy:.after(Date().addingTimeInterval(900))))}
    private func entry()->LeavlyWidgetEntry{
        let s=UserDefaults(suiteName:"group.com.leavly.demo")?.dictionary(forKey:"demoSnapshot")
        return .init(date:.now,hours:s?["hours"] as? Int,goal:s?["goal"] as? Int,wallet:s?["wallet"] as? String)
    }
}
struct LeavlyWidgetView:View{
    @Environment(\.widgetFamily) private var family
    let entry:LeavlyWidgetEntry
    var body:some View{
        VStack(alignment:.leading,spacing:4){
            Text("LEAVLY demo").font(.caption.bold())
            if let hours=entry.hours{
                Text("\(hours) h PTO").font(.headline).privacySensitive()
                if let wallet=entry.wallet,family == .systemMedium || family == .systemSmall{Text(wallet).font(.caption).privacySensitive()}
                if let goal=entry.goal,goal>0{ProgressView(value:min(Double(hours)/Double(goal),1));Text("Goal \(goal) h").font(.caption2).privacySensitive()}
            }else{Text("Balances hidden").font(.caption)}
            if family == .systemMedium{HStack{Link("Marketplace",destination:URL(string:"leavly://market")!);Button(intent:RefreshLeavlyWidgetIntent()){Image(systemName:"arrow.clockwise").accessibilityLabel("Refresh display")}}.font(.caption)}
        }.containerBackground(.fill.tertiary,for:.widget).widgetURL(URL(string:"leavly://home"))
    }
}
struct LeavlyWidget:Widget{
    var body:some WidgetConfiguration{
        StaticConfiguration(kind:"LeavlyDemoPTO",provider:LeavlyWidgetProvider()){LeavlyWidgetView(entry:$0)}
            .configurationDisplayName("LEAVLY demo PTO").description("Sample PTO, wallet and savings goal.")
            .supportedFamilies([.systemSmall,.systemMedium,.accessoryRectangular,.accessoryCircular,.accessoryInline])
    }
}
@available(iOS 18.0, *)
struct LeavlyMarketControl:ControlWidget{
    var body:some ControlWidgetConfiguration{
        StaticControlConfiguration(kind:"com.leavly.demo.marketcontrol"){
            ControlWidgetButton(action:OpenLeavlyMarketIntent()){Label("LEAVLY Market",systemImage:"arrow.left.arrow.right")}
        }.displayName("LEAVLY Market").description("Open the sample marketplace.")
    }
}
struct OpenLeavlyMarketIntent:AppIntent{
    static let title:LocalizedStringResource="Open LEAVLY Market"
    static let openAppWhenRun=true
    func perform()async throws->some IntentResult{
        UserDefaults(suiteName:"group.com.leavly.demo")?.set("market",forKey:"pendingRoute")
        return .result()
    }
}
@main struct LeavlyWidgetBundle:WidgetBundle{
    var body:some Widget{
        LeavlyWidget()
        LeavlyTransactionActivity()
        if #available(iOS 18.0, *){LeavlyMarketControl()}
    }
}

struct RefreshLeavlyWidgetIntent:AppIntent{
    static let title:LocalizedStringResource="Refresh LEAVLY display"
    func perform()async throws->some IntentResult{WidgetCenter.shared.reloadTimelines(ofKind:"LeavlyDemoPTO");return .result()}
}
