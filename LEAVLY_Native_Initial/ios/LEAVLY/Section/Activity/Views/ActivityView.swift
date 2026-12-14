import SwiftUI
struct ActivityView:View{let vm:ActivityViewModel;var body:some View{List{if vm.state.receipts.isEmpty{Text("No activity yet")};ForEach(Array(vm.state.receipts.reversed())){r in Text(r.text).accessibilityIdentifier(ActivityIDs.receipt(r.id))}}.navigationTitle("Activity")}}
