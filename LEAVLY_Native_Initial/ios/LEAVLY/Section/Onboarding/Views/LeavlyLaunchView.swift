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
        GeometryReader { geometry in
            ZStack {
                Color(red: 0.02, green: 0.07, blue: 0.16)
                Image("LeavlyBrandSplash")
                    .resizable()
                    .scaledToFit()
                    .frame(width: geometry.size.width, height: geometry.size.height)
                    .scaleEffect(appeared || reduceMotion ? 1 : 0.97)
                    .opacity(appeared || reduceMotion ? 1 : 0)
                    .accessibilityHidden(true)
            }
        }
        .ignoresSafeArea()
        .accessibilityElement(children: .ignore)
        .accessibilityLabel("leavly")
        .accessibilityIdentifier("onboarding_splash_brand")
        .onAppear {
            withAnimation(reduceMotion ? nil : .easeOut(duration: 0.55)) { appeared = true }
        }
    }
}
