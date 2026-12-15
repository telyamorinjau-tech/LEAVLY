package com.leavly.demo.section.settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.leavly.demo.ui.*
@Composable fun SettingsView(vm:SettingsViewModel,dark:Boolean,onThemeChange:(Boolean)->Unit,appearance:AppearanceMode=AppearanceMode.DARK,onAppearanceChange:(AppearanceMode)->Unit={}){var confirm by remember{mutableStateOf(false)};Heading("More","Manage your demo experience.");Panel{Text("Sample employees",style=MaterialTheme.typography.titleMedium);vm.state.employees.forEach{e->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(vm.state.current==e.id,{vm.switch(e.id)},modifier=Modifier.testTag(SettingsIDs.user(e.id)));Text(e.name)}}};Panel{Text("Appearance",style=MaterialTheme.typography.titleMedium);AppearanceMode.entries.forEach{mode->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(appearance==mode,{onAppearanceChange(mode)},modifier=Modifier.testTag("settings_appearance_${mode.name.lowercase()}"));Text(mode.name.lowercase().replaceFirstChar{it.uppercase()})}};Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text("Dark appearance",Modifier.weight(1f));Switch(dark,onThemeChange,modifier=Modifier.testTag("settings_appearance_toggle_dark"))}};Panel{Text("Sample data only");Text("Reset restores the original demo balances.");OutlinedButton(onClick={confirm=true},modifier=Modifier.fillMaxWidth().testTag(SettingsIDs.RESET)){Text("Reset demo")}};if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text("Reset all demo data?")},confirmButton={TextButton(onClick={vm.reset();confirm=false},modifier=Modifier.testTag(SettingsIDs.CONFIRM)){Text("Reset")}},dismissButton={TextButton(onClick={confirm=false}){Text("Cancel")}})}
