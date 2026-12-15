import SwiftUI

struct LeavlyLaunchView<Content: View>: View {
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var showSplash = true
    @ViewBuilder var content: () -> Content

    private var testMode:Bool {
        #if DEBUG
        ProcessInfo.processInfo.arguments.contains("--leavly-ui-test")
        #else
        false
        #endif
    }
    var body: some View {
        Group {
            if testMode {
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
                Circle().fill(.radialGradient(colors:[leavlyMint.opacity(0.24),.clear],center:.center,startRadius:0,endRadius:240)).offset(x:appeared ? 120:-120,y:-180).blur(radius:40)
                Circle().fill(.radialGradient(colors:[leavlyViolet.opacity(0.55),.clear],center:.center,startRadius:0,endRadius:270)).offset(x:appeared ? -120:120,y:180).blur(radius:35)
                Image("LeavlyBrandSplash")
                    .resizable()
                    .scaledToFit()
                    .frame(width: geometry.size.width, height: geometry.size.height)
                    .scaleEffect(appeared || reduceMotion ? 1 : 0.97)
                    .opacity(appeared || reduceMotion ? 1 : 0)
                    .accessibilityHidden(true)
                Capsule().fill(.linearGradient(colors:[.clear,.white.opacity(0.22),.clear],startPoint:.topLeading,endPoint:.bottomTrailing)).frame(width:80,height:geometry.size.height*1.2).rotationEffect(.degrees(25)).offset(x:appeared ? geometry.size.width:-geometry.size.width).allowsHitTesting(false)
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
