import SwiftUI
struct DashboardView:View{@Environment(\.accessibilityReduceMotion) private var reduceMotion;let vm:DashboardViewModel;var browse:()->Void;var sell:()->Void;var wallet:()->Void;var activity:()->Void;var notifications:()->Void
 var body:some View{let s=vm.state;LeavlyScreen{
 Text("Good morning, \(vm.exchange.profile.displayName.isEmpty ? (s.me.name.split(separator:" ").first.map(String.init) ?? s.me.name) : vm.exchange.profile.displayName)").font(.largeTitle.bold());Text("Your time and money, together.").foregroundStyle(.secondary)
 Button(action:notifications){Label("Notifications (\(vm.exchange.unreadCount))",systemImage:"bell.badge")}.buttonStyle(.glass).accessibilityIdentifier("dashboard_btn_notifications")
 HStack(spacing:12){LeavlyMetric(label:"PTO balance",value:"\(s.me.hours) h",id:DashboardIDs.PTO);LeavlyMetric(label:"Available to exchange",value:"\(s.available(s.current)) h",alternate:true)}
 VStack(alignment:.leading,spacing:8){Text("Demo wallet").font(.subheadline).foregroundStyle(.white.opacity(0.8));Text(demoMoney(s.me.cents)).contentTransition(.numericText()).animation(reduceMotion ? nil : .easeInOut(duration:0.35),value:s.me.cents).monospacedDigit().font(.system(size:36,weight:.bold)).accessibilityIdentifier(DashboardIDs.WALLET);Text("\(s.me.hours-s.available(s.current)) h listed").font(.caption).foregroundStyle(leavlyMint)}.foregroundStyle(.white).padding(20).frame(maxWidth:.infinity,alignment:.leading).background(LinearGradient(colors:[leavlyDeep,leavlyViolet],startPoint:.topLeading,endPoint:.bottomTrailing),in:RoundedRectangle(cornerRadius:22))
 HStack{LeavlyAction(title:"Buy time",icon:"plus",id:"dashboard_home_btn_browse",action:browse);LeavlyAction(title:"Sell time",icon:"arrow.left.arrow.right",id:"dashboard_home_btn_sell",action:sell);LeavlyAction(title:"Send",icon:"paperplane.fill",id:"dashboard_home_btn_wallet",action:wallet);LeavlyAction(title:"Activity",icon:"clock",id:"dashboard_home_btn_activity",action:activity)}
 LeavlyGoalView(vm:vm.exchange)
 HStack{Text("Activity").font(.title2.bold());Spacer();Button("See all",action:activity)}
 LeavlyPanel{if s.receipts.isEmpty{Text("Your exchanges will appear here.").foregroundStyle(.secondary)};ForEach(Array(s.receipts.suffix(3).reversed())){r in Label(r.text,systemImage:"clock")}}
 HStack{Text("Available time").font(.title2.bold());Spacer();Button("See all",action:browse)}
 ForEach(Array(s.listings.filter{$0.owner != s.current}.prefix(3))){l in LeavlyPanel{HStack{Image(systemName:"calendar").font(.title2).foregroundStyle(leavlyTeal);VStack(alignment:.leading){Text("\(l.hours) hours PTO").font(.headline);Text("\(demoMoney(l.rate)) / hour").font(.subheadline).foregroundStyle(.secondary)};Spacer();Text(demoMoney(Int64(l.hours)*l.rate)).bold()};Button("View marketplace",action:browse).buttonStyle(.glassProminent)}}
 Text("Sample data · No real money or payroll connection").font(.caption).foregroundStyle(.secondary)
 }.navigationTitle("Leavly").navigationBarTitleDisplayMode(.inline)}
}
