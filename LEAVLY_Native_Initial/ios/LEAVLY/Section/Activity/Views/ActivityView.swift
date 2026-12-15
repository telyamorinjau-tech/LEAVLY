import SwiftUI
import Charts
struct ActivityView:View{
    let vm:ActivityViewModel
    @State private var filter="All"
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    var body:some View{
        LeavlyScreen{
            Text("Activity").font(.largeTitle.bold())
            Text("Shared demo ledger across sample employees.").foregroundStyle(.secondary)
            LeavlyPanel{
                Text("Transaction analytics").font(.headline)
                let counts=Dictionary(grouping:vm.state.receipts){LeavlyInsights.category($0.text)}
                if counts.isEmpty{Text("No activity to summarize yet.").foregroundStyle(.secondary)}
                else{
                    Chart(counts.keys.sorted(),id:\.self){ category in
                        BarMark(x:.value("Count",counts[category]?.count ?? 0),y:.value("Category",category)).foregroundStyle(leavlyTeal)
                    }.frame(height:160).accessibilityIdentifier("activity_analytics_chart")
                }
                Text("Counts by category, not monetary totals.").font(.caption).foregroundStyle(.secondary)
            }
            Picker("Activity type",selection:$filter){
                ForEach(["All","Purchases","Listings","PTO gifts","Payments","Other"],id:\.self){Text($0)}
            }.accessibilityIdentifier("activity_filter_category")
            let items=vm.state.receipts.reversed().filter{filter=="All" || LeavlyInsights.category($0.text)==filter}
            if items.isEmpty{LeavlyPanel{Text("No activity yet").font(.headline);Text("Your transactions will appear here.").foregroundStyle(.secondary)}}
            ForEach(items){r in
                LeavlyPanel{NavigationLink{LeavlyReceiptDetail(receipt:r)}label:{Label(r.text,systemImage:"clock").accessibilityIdentifier(ActivityIDs.receipt(r.id))}}
                    .transition(reduceMotion ? .identity : .opacity.combined(with:.move(edge:.top)))
            }
        }.animation(reduceMotion ? nil : .easeInOut(duration:0.25),value:vm.state.receipts.count).navigationTitle("Activity").navigationBarTitleDisplayMode(.inline)
    }
}
