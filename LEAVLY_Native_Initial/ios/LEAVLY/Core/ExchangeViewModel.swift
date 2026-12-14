import SwiftUI
@MainActor @Observable final class ExchangeViewModel {
    let service:SwiftDataService
    var state:ExchangeState
    var message:String?
    init(service:SwiftDataService)throws{self.service=service;state=try service.read()}
    func perform(_ operation:(ExchangeState)throws->ExchangeState){do{state=try service.change(operation);message="Saved"}catch{message=error.localizedDescription}}
}
