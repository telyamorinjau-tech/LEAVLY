package com.leavly.demo.section.activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leavly.demo.ui.*
@Composable fun ActivityView(vm:ActivityViewModel){Heading("Activity","A record of your demo exchanges.");if(vm.state.receipts.isEmpty())Panel{Text("No transactions yet",fontWeight=FontWeight.Bold);SmallLabel("Your listings, purchases and transfers will appear here.")};vm.state.receipts.asReversed().forEach{Panel{SmallLabel("DEMO TRANSACTION");Text(it.text,Modifier.testTag(ActivityIDs.receipt(it.id)),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)}}}
