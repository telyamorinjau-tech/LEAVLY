import SwiftUI
import Charts
struct ActivityView:View{
    let vm:ActivityViewModel
    @State private var filter="All"
    @State private var wallet=false
    @State private var selected=0
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    var body:some View{
        LeavlyScreen{
            Text("Activity").font(.largeTitle.bold())
            Text("Shared demo ledger across sample employees.").foregroundStyle(.secondary)
            LeavlyPanel{
                Text("Balance history").font(.headline)
                Picker("Balance",selection:$wallet){Text("PTO").tag(false);Text("Wallet").tag(true)}.pickerStyle(.segmented).accessibilityIdentifier("analytics_balance_type")
                let history=Array((vm.exchange.extras.history[vm.state.current] ?? []).suffix(8))
                let samples=history.isEmpty ? [BalanceSample(hours:vm.state.me.hours,cents:vm.state.me.cents,date:.distantPast)]:history
                Chart(Array(samples.indices),id:\.self){i in
                    BarMark(x:.value("Sample",String(i+1)),y:.value("Balance",wallet ? Double(samples[i].cents)/100 : Double(samples[i].hours))).foregroundStyle(selected==i ? leavlyTeal:leavlyTeal.opacity(0.35))
                }.frame(height:150)
                Picker("Sample",selection:$selected){ForEach(Array(samples.indices),id:\.self){i in Text("\(i+1)").tag(i)}}
                let sample=samples[min(max(0,selected),samples.count-1)]
                Text(wallet ? demoMoney(sample.cents):"\(sample.hours) h")
                Text("Recent changes on this device.").font(.caption)
            }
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
                ForEach(["All","Purchases","Listings","Cancellations","Payments","Donations","Other"],id:\.self){Text($0)}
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
