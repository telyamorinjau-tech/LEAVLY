import SwiftUI
@MainActor struct SettingsViewModel {
let exchange:ExchangeViewModel
var state:ExchangeState{exchange.state}
func select(_ id:String){if exchange.selectEmployee(id){UserDefaults.standard.set(id,forKey:"leavly.activeEmployee")}}
func reset(){exchange.perform{_ in ExchangeRules.initial()}}
}
