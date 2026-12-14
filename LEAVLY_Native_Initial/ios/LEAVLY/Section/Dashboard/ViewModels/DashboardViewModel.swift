import SwiftUI
@MainActor struct DashboardViewModel {
let exchange:ExchangeViewModel
var state:ExchangeState{exchange.state}
}
