import SwiftUI
@MainActor struct ActivityViewModel {
let exchange:ExchangeViewModel
var state:ExchangeState{exchange.state}
}
