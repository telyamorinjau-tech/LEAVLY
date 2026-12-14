package com.leavly.demo.section.activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.leavly.demo.core.*
@Composable fun ActivityView(vm:ActivityViewModel){Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text("Activity",style=MaterialTheme.typography.headlineMedium);if(vm.state.receipts.isEmpty())Text("No activity yet");vm.state.receipts.asReversed().forEach{Text(it.text,Modifier.testTag(ActivityIDs.receipt(it.id)))}}}
