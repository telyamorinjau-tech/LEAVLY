import SwiftUI
struct LeavlyReceiptDetail:View{
    let receipt:Receipt
    var body:some View{
        LeavlyScreen{
            Text("Demo receipt").font(.largeTitle.bold())
            LeavlyPanel{
                Label(receipt.text,systemImage:"checkmark.seal.fill").font(.title2)
                LabeledContent("Reference",value:receipt.id).font(.caption)
                LabeledContent("Category",value:LeavlyInsights.category(receipt.text))
                Text("Fictional sample transaction. Not proof of real payment.").font(.caption).foregroundStyle(.secondary)
                ShareLink(item:"LEAVLY demo receipt\n\(receipt.text)\nReference: \(receipt.id)\nSample data only").accessibilityIdentifier("activity_receipt_btn_share")
            }
        }.navigationTitle("Receipt")
    }
}
