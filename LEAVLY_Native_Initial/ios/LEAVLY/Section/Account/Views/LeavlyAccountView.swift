import SwiftUI
struct LeavlyAccountView:View{
    var finish:(String)->Void
    @State private var stage=0
    @State private var email=""
    @State private var consent=false
    @State private var employee=""
    @State private var error=""
    private let fixtures=["ava@example.com":"ava","leo@example.com":"leo","maya@example.com":"maya"]
    var body:some View{
        LeavlyScreen{
            HStack{Image("LeavlyBrandMark").resizable().scaledToFit().frame(width:60,height:60);Text("leavly.").font(.largeTitle.bold())}
            if stage>0{Button("Back"){stage -= 1;error=""}.accessibilityIdentifier("onboarding_btn_back")}
            if stage==0{
                Text("Make your time work for you.").font(.largeTitle.bold())
                Text("Exchange time, support coworkers and make the most of your employee benefits.")
                Button("Get started"){stage=1}.leavlyButton(prominent:true).accessibilityIdentifier("onboarding_btn_get_started")
                Button("Demo sign in"){stage=2}.leavlyButton().accessibilityIdentifier("onboarding_btn_sign_in")
            }else if stage==1{
                LeavlyOnboardingView{stage=2}.frame(minHeight:520)
            }else if stage==2{
                Text("Choose a sample employee").font(.largeTitle.bold())
                Text("Demo identity only. Do not enter real company credentials.")
                TextField("Sample employee email",text:$email).textInputAutocapitalization(.never).keyboardType(.emailAddress).accessibilityIdentifier("auth_input_email")
                ForEach(fixtures.keys.sorted(),id:\.self){key in
                    Button(key){email=key;error=""}.leavlyButton().accessibilityIdentifier("auth_demo_employee_\(fixtures[key] ?? "")")
                }
                Button("Continue with sample account"){
                    if let id=fixtures[email.trimmingCharacters(in:.whitespacesAndNewlines).lowercased()]{employee=id;consent=false;stage=3}
                    else{error="Choose one of the listed sample accounts."}
                }.leavlyButton(prominent:true).disabled(email.isEmpty).accessibilityIdentifier("auth_btn_continue")
            }else{
                Text("You're almost there").font(.largeTitle.bold())
                Text(email).font(.headline)
                Text("Balances and transactions are simulated. No real PTO, money or payroll changes occur.")
                Toggle("I understand this is a demo.",isOn:$consent).accessibilityIdentifier("auth_checkbox_demo_consent")
                Button("Enter LEAVLY"){finish(employee)}.leavlyButton(prominent:true).disabled(!consent).accessibilityIdentifier("auth_btn_enter")
            }
            if !error.isEmpty{Text(error).foregroundStyle(.red).accessibilityIdentifier("auth_status_message")}
            Text("Local sample data only. No real employee authentication.").font(.caption).foregroundStyle(.secondary)
        }
    }
}
