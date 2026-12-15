import ActivityKit
import WidgetKit
import SwiftUI
struct LeavlyTransactionActivity:Widget{
    var body:some WidgetConfiguration{
        ActivityConfiguration(for:LeavlyActivityAttributes.self){context in
            HStack{Image(systemName:"checkmark.circle.fill");VStack(alignment:.leading){Text("LEAVLY demo");Text(context.state.status)};Spacer()}
                .padding().activityBackgroundTint(.black.opacity(0.85)).activitySystemActionForegroundColor(.white)
        } dynamicIsland:{context in
            DynamicIsland{
                DynamicIslandExpandedRegion(.leading){Image(systemName:"leaf.fill")}
                DynamicIslandExpandedRegion(.trailing){Text("Demo")}
                DynamicIslandExpandedRegion(.bottom){Text(context.state.status)}
            } compactLeading:{Image(systemName:"leaf.fill")} compactTrailing:{Image(systemName:"checkmark")} minimal:{Image(systemName:"leaf.fill")}
            .widgetURL(URL(string:"leavly://activity"))
        }
    }
}
