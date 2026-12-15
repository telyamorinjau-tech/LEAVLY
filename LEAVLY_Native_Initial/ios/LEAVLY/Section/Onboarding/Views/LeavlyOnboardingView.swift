import SwiftUI

struct LeavlyOnboardingView: View {
    @State private var vm = LeavlyOnboardingViewModel()
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    var finish: () -> Void
    var body: some View {
        ZStack {
            LinearGradient(colors: [leavlyDeep, .black, leavlyViolet], startPoint: .topLeading, endPoint: .bottomTrailing).ignoresSafeArea()
            VStack(spacing: 18) {
                HStack {
                    HStack(spacing: 8) {
                        Image("LeavlyBrandMark").resizable().scaledToFit().frame(width: 36, height: 36).clipShape(RoundedRectangle(cornerRadius: 9)).accessibilityHidden(true)
                        Text("leavly.").font(.title3.weight(.heavy))
                    }
                    Spacer()
                    Button("Skip", action: finish).buttonStyle(.glass).accessibilityIdentifier("onboarding_intro_btn_skip")
                }
                TabView(selection: $vm.index) {
                    ForEach(vm.pages.indices, id: \.self) { i in
                        ScrollView {
                            VStack(spacing: 24) {
                                Image(systemName: vm.pages[i].symbol)
                                    .font(.system(size: 70, weight: .light)).foregroundStyle(leavlyMint)
                                    .frame(width: 144, height: 144).glassEffect(in: .circle).accessibilityHidden(true)
                                Text(vm.pages[i].title).font(.largeTitle.bold()).accessibilityAddTraits(.isHeader)
                                    .accessibilityIdentifier("onboarding_intro_title_\(i)")
                                Text(vm.pages[i].subtitle).font(.body).foregroundStyle(.white.opacity(0.85))
                            }.multilineTextAlignment(.center).padding(28).frame(maxWidth: .infinity)
                        }.tag(i)
                    }
                }.tabViewStyle(.page(indexDisplayMode: .always))
                Button {
                    if vm.isLast { finish() }
                    else { withAnimation(reduceMotion ? nil : .easeInOut(duration: 0.3)) { vm.advance() } }
                } label: {
                    Text(vm.isLast ? "Explore demo" : "Continue").frame(maxWidth: .infinity).padding(.vertical, 8)
                }.buttonStyle(.glassProminent).tint(leavlyMint).accessibilityIdentifier("onboarding_intro_btn_continue")
                Text("Demo preview · No real money or payroll connection").font(.caption).foregroundStyle(.white.opacity(0.8)).multilineTextAlignment(.center)
            }.foregroundStyle(.white).padding(24)
        }
    }
}
