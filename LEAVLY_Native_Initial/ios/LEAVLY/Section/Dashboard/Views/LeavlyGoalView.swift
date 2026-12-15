import SwiftUI
struct LeavlyGoalView:View{
    @Bindable var vm:ExchangeViewModel
    @State private var input=""
    @State private var error=""
    var body:some View{
        LeavlyPanel{
            Text("PTO goals").font(.headline)
            let target=vm.profile.goalHours,hours=vm.state.me.hours
            if target>0{
                ProgressView(value:min(Double(max(0,hours))/Double(target),1)).accessibilityIdentifier("goals_progress")
                Text("\(hours) of \(target) hours")
                Text(hours>=target ? "Goal achieved!":"\(target-hours) hours remaining").font(.caption)
            }else{Text("Set a PTO target")}
            TextField("Target hours",text:$input).keyboardType(.numberPad).accessibilityIdentifier("goals_target_input")
            Button("Save goal"){
                guard let n=Int(input),(1...10000).contains(n) else{error="Enter 1–10,000 hours";return}
                var p=vm.profile;p.goalHours=n;vm.saveProfile(p);error=""
            }.leavlyButton().accessibilityIdentifier("goals_save")
            if target>0{Button("Clear goal"){var p=vm.profile;p.goalHours=0;vm.saveProfile(p);input="";error=""}.accessibilityIdentifier("goals_clear")}
            if !error.isEmpty{Text(error).foregroundStyle(.red)}
            Divider()
            Text("Recommended for you").font(.headline)
            let matches=LeavlyInsights.recommendations(vm.state,goal:target).prefix(3)
            if matches.isEmpty{Text("No affordable listings right now.")}
            ForEach(Array(matches)){l in Text("\(l.hours) h · \(demoMoney(l.rate))/h · \(demoMoney(Int64(l.hours)*l.rate)) total")}
            if !matches.isEmpty{Button("Explore marketplace"){UserDefaults.standard.set("market",forKey:"leavly.pendingRoute");NotificationCenter.default.post(name:Notification.Name("leavly.openRoute"),object:nil)}.accessibilityIdentifier("recommendations_open_market")}
            Text("Rule-based guidance using sample balances.").font(.caption).foregroundStyle(.secondary)
        }.onAppear{load()}.onChange(of:vm.state.current){_,_ in load()}
    }
    private func load(){input=vm.profile.goalHours>0 ? String(vm.profile.goalHours):"";error=""}
}
