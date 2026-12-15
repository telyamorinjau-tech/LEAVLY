import SwiftUI
let leavlyMint = Color(red:0.32,green:0.96,blue:0.67)
let leavlyTeal = Color(red:0,green:0.48,blue:0.38)
let leavlyDeep = Color(red:0.03,green:0.27,blue:0.34)
let leavlyViolet = Color(red:0.22,green:0.20,blue:0.47)
struct LeavlyPanel<Content:View>:View {
 @Environment(\.colorScheme) private var scheme
 @ViewBuilder var content:()->Content
 var body:some View{VStack(alignment:.leading,spacing:12,content:content).padding(16).frame(maxWidth:.infinity,alignment:.leading).background(scheme == .dark ? Color(red:0.08,green:0.16,blue:0.22):Color(uiColor:.secondarySystemGroupedBackground),in:RoundedRectangle(cornerRadius:20)).glassEffect(.regular,in:.rect(cornerRadius:20))}
}
struct LeavlyMetric:View{@Environment(\.accessibilityReduceMotion) private var reduceMotion;let label:String;let value:String;var id:String="";var alternate=false
 var body:some View{VStack(alignment:.leading,spacing:9){Text(label).font(.subheadline).foregroundStyle(.white.opacity(0.8));Text(value).contentTransition(.numericText()).animation(reduceMotion ? nil : .easeInOut(duration:0.35),value:value).font(.system(size:30,weight:.bold)).monospacedDigit().foregroundStyle(.white).accessibilityIdentifier(id)}.padding(16).frame(maxWidth:.infinity,alignment:.leading).background(LinearGradient(colors:alternate ? [Color(red:0.09,green:0.22,blue:0.36),leavlyViolet]:[leavlyDeep,Color(red:0.03,green:0.35,blue:0.36)],startPoint:.topLeading,endPoint:.bottomTrailing),in:RoundedRectangle(cornerRadius:18))}}
struct LeavlyScreen<Content:View>:View{@Environment(\.colorScheme) private var scheme;@ViewBuilder var content:()->Content
 var body:some View{ScrollView{VStack(alignment:.leading,spacing:18,content:content).padding(20).frame(maxWidth:760)}.frame(maxWidth:.infinity).background(scheme == .dark ? Color(red:0.025,green:0.085,blue:0.13):Color(uiColor:.systemGroupedBackground))}}
struct LeavlyAction:View{@State private var taps=0;let title:String;let icon:String;let id:String;let action:()->Void
 var body:some View{Button(action:{taps += 1;action()}){VStack(spacing:7){Image(systemName:icon).font(.title2.weight(.semibold)).frame(width:48,height:48).background(.thinMaterial,in:Circle());Text(title).font(.caption.weight(.medium))}.frame(maxWidth:.infinity)}.buttonStyle(.plain).sensoryFeedback(.selection,trigger:taps).accessibilityIdentifier(id)}}
