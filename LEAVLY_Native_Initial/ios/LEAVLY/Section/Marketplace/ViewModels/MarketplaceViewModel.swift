import SwiftUI
@MainActor struct MarketplaceViewModel {
let exchange:ExchangeViewModel
var state:ExchangeState{exchange.state}
func list(hours:String,rate:String,anonymous:Bool){exchange.perform{try ExchangeRules.list($0,hours:Int(hours) ?? 0,rate:parseDemoUSD(rate) ?? 0,anonymous:anonymous)}}
func buy(_ id:String){exchange.perform{try ExchangeRules.buy($0,id:id)}}
func cancel(_ id:String){exchange.perform{try ExchangeRules.cancel($0,id:id)}}
}
