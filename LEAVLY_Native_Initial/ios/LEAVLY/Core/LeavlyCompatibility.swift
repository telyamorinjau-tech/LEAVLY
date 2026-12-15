import SwiftUI
extension View {
    @ViewBuilder func leavlyButton(prominent:Bool=false)->some View {
        if #available(iOS 26.0, *) {
            if prominent { self.buttonStyle(.glassProminent) } else { self.buttonStyle(.glass) }
        } else {
            if prominent { self.buttonStyle(.borderedProminent) } else { self.buttonStyle(.bordered) }
        }
    }
    @ViewBuilder func leavlyGlass(circle:Bool=false)->some View {
        if #available(iOS 26.0, *) {
            if circle { self.glassEffect(.regular,in:.circle) } else { self.glassEffect(.regular,in:.rect(cornerRadius:20)) }
        } else {
            if circle { self.background(.ultraThinMaterial,in:Circle()) }
            else { self.background(.ultraThinMaterial,in:RoundedRectangle(cornerRadius:20)) }
        }
    }
    @ViewBuilder func leavlyTabStyle()->some View{
        if #available(iOS 18.0, *) { self.tabViewStyle(.sidebarAdaptable) }
        else { self }
    }
}
