import SwiftUI
@MainActor struct SettingsViewModel {
let exchange:ExchangeViewModel
var state:ExchangeState{exchange.state}
func select(_ id:String){exchange.perform{try ExchangeRules.switched($0,id:id)}}
func reset(){exchange.perform{_ in ExchangeRules.initial()}}
}
