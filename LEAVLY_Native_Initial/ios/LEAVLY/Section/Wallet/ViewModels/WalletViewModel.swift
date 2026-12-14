import SwiftUI
@MainActor struct WalletViewModel {
let exchange:ExchangeViewModel
var state:ExchangeState{exchange.state}
func transfer(to:String,amount:String,pto:Bool){exchange.perform{try ExchangeRules.transfer($0,to:to,amount:(pto ? Int64(amount) : parseDemoUSD(amount)) ?? 0,pto:pto)}}
}
