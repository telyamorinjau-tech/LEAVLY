package com.leavly.demo.section.settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.leavly.demo.ui.*
@Composable fun SettingsView(vm:SettingsViewModel,dark:Boolean,onThemeChange:(Boolean)->Unit,appearance:AppearanceMode=AppearanceMode.DARK,onAppearanceChange:(AppearanceMode)->Unit={}){
    val person=vm.state.me
    var name by remember(person.name){mutableStateOf(person.name)}
    Heading("More","Manage your account and demo preferences.")
    Panel{Text("Your profile",style=MaterialTheme.typography.titleMedium)
        SmallLabel(FirebaseAuth.getInstance().currentUser?.email.orEmpty())
        OutlinedTextField(name,{name=it},label={Text("Display name")},singleLine=true,modifier=Modifier.fillMaxWidth().testTag("profile_input_name"))
        Button(onClick={vm.rename(name)},enabled=name.trim().length in 1..60&&name.trim()!=person.name,modifier=Modifier.fillMaxWidth().testTag("profile_btn_save")){Text("Save profile")}
        SmallLabel("Your display name is visible to other demo users. Email and password are not part of the shared ledger.")
    }
    Panel{Text("Appearance",style=MaterialTheme.typography.titleMedium);AppearanceMode.entries.forEach{mode->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(appearance==mode,{onAppearanceChange(mode)},modifier=Modifier.testTag("settings_appearance_${mode.name.lowercase()}"));Text(mode.name.lowercase().replaceFirstChar{it.uppercase()})}};Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text("Dark appearance",Modifier.weight(1f));Switch(dark,onThemeChange,modifier=Modifier.testTag("settings_appearance_toggle_dark"))}}
    Panel{Text("Simulated balances");SmallLabel("No real money, banking, PTO entitlement or payroll integration. Starting balances are granted only once.")}
}
