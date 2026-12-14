package com.leavly.demo.section.settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.leavly.demo.core.*
@Composable fun SettingsView(vm:SettingsViewModel){var confirm by remember{mutableStateOf(false)};Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Demo settings",style=MaterialTheme.typography.headlineMedium);vm.state.employees.forEach{e->Row{RadioButton(vm.state.current==e.id,{vm.switch(e.id)},modifier=Modifier.testTag(SettingsIDs.user(e.id)));Text(e.name)}};Button(onClick={confirm=true},modifier=Modifier.testTag(SettingsIDs.RESET)){Text("Reset demo")}};if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text("Reset all demo data?")},confirmButton={TextButton(onClick={vm.reset();confirm=false},modifier=Modifier.testTag(SettingsIDs.CONFIRM)){Text("Reset")}},dismissButton={TextButton(onClick={confirm=false}){Text("Cancel")}})}
