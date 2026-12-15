import SwiftUI
struct LeavlyGoalView:View{
    @Bindable var vm:ExchangeViewModel
    @State private var goal=40
    var body:some View{
        LeavlyPanel{
            Text("PTO savings goal").font(.headline)
            let available=max(0,vm.state.available(vm.state.current))
            let target=max(1,vm.profile.goalHours)
            ProgressView(value:min(Double(available)/Double(target),1)).accessibilityIdentifier("dashboard_goal_progress")
            Text("\(available) of \(target) available hours")
            Stepper("Target: \(goal) h",value:$goal,in:1...1000).accessibilityIdentifier("dashboard_goal_target")
            Button("Save goal"){var p=vm.profile;p.goalHours=goal;vm.saveProfile(p)}.buttonStyle(.glass).accessibilityIdentifier("dashboard_goal_btn_save")
            Divider()
            Label("Time insights",systemImage:"sparkles").font(.headline)
            Text(LeavlyInsights.recommendation(vm.state,goal:target)).accessibilityIdentifier("dashboard_recommendation_text")
            Text("Rule-based guidance using sample balances.").font(.caption).foregroundStyle(.secondary)
        }.onAppear{goal=vm.profile.goalHours}.onChange(of:vm.state.current){_,_ in goal=vm.profile.goalHours}
    }
}
