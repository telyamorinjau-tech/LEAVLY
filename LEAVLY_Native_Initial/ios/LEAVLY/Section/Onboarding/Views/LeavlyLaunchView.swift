import SwiftUI

struct LeavlyLaunchView<Content: View>: View {
    @AppStorage("leavly.onboardingComplete") private var onboardingComplete = false
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var showSplash = true
    @ViewBuilder var content: () -> Content

    var body: some View {
        Group {
            if ProcessInfo.processInfo.arguments.contains("--leavly-ui-test") {
                content()
            } else if showSplash {
                LeavlySplashView()
                    .transition(reduceMotion ? .identity : .opacity)
                    .task {
                        do {
                            try await Task.sleep(for: .milliseconds(reduceMotion ? 100 : 950))
                            withAnimation(reduceMotion ? nil : .easeInOut(duration: 0.25)) { showSplash = false }
                        } catch { }
                    }
            } else if !onboardingComplete {
                LeavlyOnboardingView {
                    withAnimation(reduceMotion ? nil : .easeInOut(duration: 0.25)) { onboardingComplete = true }
                }
            } else {
                content()
            }
        }
    }
}

private struct LeavlySplashView: View {
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var appeared = false
    var body: some View {
        ZStack {
            LinearGradient(colors: [leavlyDeep, .black, leavlyViolet], startPoint: .topLeading, endPoint: .bottomTrailing).ignoresSafeArea()
            VStack(spacing: 14) {
                Image(systemName: "leaf").font(.system(size: 64, weight: .semibold)).foregroundStyle(leavlyMint).accessibilityHidden(true)
                Text("LEAVLY").font(.system(.largeTitle, design: .rounded, weight: .bold)).tracking(5).foregroundStyle(.white)
                Text("Your time. Your possibilities.").foregroundStyle(.white.opacity(0.8))
            }
            .scaleEffect(appeared || reduceMotion ? 1 : 0.90)
            .opacity(appeared || reduceMotion ? 1 : 0)
        }
        .accessibilityElement(children: .combine)
        .accessibilityIdentifier("onboarding_splash_brand")
        .onAppear { withAnimation(reduceMotion ? nil : .easeOut(duration: 0.55)) { appeared = true } }
    }
}
