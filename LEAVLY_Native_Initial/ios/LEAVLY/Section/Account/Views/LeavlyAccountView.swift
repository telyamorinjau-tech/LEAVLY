import SwiftUI
struct LeavlyAccountView: View {
    @State private var vm=LeavlyAccountViewModel()
    @AppStorage("leavly.demoAlias") private var savedAlias=""
    var finish:()->Void
    var body:some View{
        LeavlyScreen{
            Image("LeavlyBrandMark").resizable().scaledToFit().frame(width:76,height:76).clipShape(RoundedRectangle(cornerRadius:18)).accessibilityHidden(true)
            Text("Welcome to LEAVLY").font(.largeTitle.bold())
            Text("Local demo account. No employee identity, email verification or real payroll connection.").foregroundStyle(.secondary)
            if savedAlias.isEmpty || vm.recovering {
                LeavlyPanel{
                    Text("Create a demo profile").font(.headline)
                    TextField("Fictional display name",text:$vm.alias).textContentType(.nickname).accessibilityIdentifier("account_demo_input_alias")
                    if vm.registering{
                        Text("On-device demonstration code: \(vm.challenge)").font(.headline).accessibilityIdentifier("account_demo_code")
                        TextField("Enter demo code",text:$vm.answer).keyboardType(.numberPad).accessibilityIdentifier("account_demo_input_code")
                        Button("Verify demo profile"){
                            if vm.verifyDemoCode(){savedAlias=vm.alias.trimmingCharacters(in:.whitespacesAndNewlines);finish()}
                        }.buttonStyle(.glassProminent).accessibilityIdentifier("account_demo_btn_verify")
                    }else{
                        Button("Create demo profile"){vm.beginRegistration()}.buttonStyle(.glassProminent).accessibilityIdentifier("account_demo_btn_register")
                    }
                }
            }else{
                LeavlyPanel{
                    Text("Welcome back, \(savedAlias)").font(.headline)
                    Button("Unlock with device authentication"){
                        Task{if await vm.authenticate(){finish()}}
                    }.buttonStyle(.glassProminent).disabled(vm.busy).accessibilityIdentifier("account_demo_btn_login")
                    Button("Use Face ID / Touch ID"){
                        Task{if await vm.authenticate(biometricsOnly:true){finish()}}
                    }.buttonStyle(.glass).disabled(vm.busy).accessibilityIdentifier("account_demo_btn_biometrics")
                    Button("Recover demo profile"){
                        Task{if await vm.authenticate(){vm.alias=savedAlias;vm.recovering=true}}
                    }.buttonStyle(.glass).disabled(vm.busy).accessibilityIdentifier("account_demo_btn_recover")
                }
            }
            if !vm.error.isEmpty{Text(vm.error).foregroundStyle(.red).accessibilityIdentifier("account_demo_error")}
            Button("Continue with sample data",action:finish).buttonStyle(.glass).accessibilityIdentifier("account_demo_btn_guest")
            Text("Guest access is intentionally available for fictional sample data. Production Microsoft Entra sign-in is not connected.").font(.caption).foregroundStyle(.secondary)
        }
    }
}
