import SwiftUI
import LocalAuthentication

@MainActor @Observable final class LeavlyAccountViewModel {
    var alias=""
    var challenge=""
    var answer=""
    var error=""
    var busy=false
    var registering=false
    var recovering=false
    func beginRegistration(){
        let value=alias.trimmingCharacters(in:.whitespacesAndNewlines)
        guard !value.isEmpty,value.count<=60,!value.contains("@") else{error="Enter a fictional demo name, not an email address.";return}
        challenge=String(Int.random(in:100000...999999));answer="";registering=true;error=""
    }
    func verifyDemoCode()->Bool{
        guard registering,!challenge.isEmpty,answer==challenge else{error="The demo code does not match.";return false}
        challenge="";answer="";registering=false;error="";return true
    }
    func authenticate(biometricsOnly:Bool=false) async -> Bool {
        busy=true;defer{busy=false}
        let context=LAContext()
        let policy:LAPolicy=biometricsOnly ? .deviceOwnerAuthenticationWithBiometrics : .deviceOwnerAuthentication
        var issue:NSError?
        guard context.canEvaluatePolicy(policy,error:&issue) else{error=issue?.localizedDescription ?? "Device authentication unavailable.";return false}
        do {
            let ok=try await context.evaluatePolicy(policy,localizedReason:"Unlock your LEAVLY demo profile")
            if !ok{error="Authentication was not completed."}
            return ok
        } catch { self.error=error.localizedDescription;return false }
    }
}
