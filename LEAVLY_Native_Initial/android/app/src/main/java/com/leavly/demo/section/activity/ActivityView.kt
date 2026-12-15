package com.leavly.demo.section.activity
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.leavly.demo.core.Receipt
import com.leavly.demo.ui.*
@Composable fun ActivityView(vm:ActivityViewModel){val c=LocalContext.current;var selected by remember{mutableStateOf<Receipt?>(null)};Heading("Activity","A record of your demo exchanges.");if(vm.state.receipts.isEmpty())Panel{Text("No transactions yet",fontWeight=FontWeight.Bold);SmallLabel("Your listings, purchases and transfers will appear here.")};vm.state.receipts.asReversed().forEach{r->Panel{SmallLabel("DEMO TRANSACTION");Text(r.text,Modifier.testTag(ActivityIDs.receipt(r.id)),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold);TextButton(onClick={selected=r},modifier=Modifier.testTag("activity_details_${r.id}")){Text("View receipt")}}};selected?.let{r->AlertDialog(onDismissRequest={selected=null},title={Text("Demo receipt")},text={Column{Text(r.text);SmallLabel("Reference: ${r.id}");SmallLabel("Sample exchange · no real settlement")}},confirmButton={TextButton(onClick={c.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,"LEAVLY demo receipt\n${r.text}\nReference: ${r.id}\nNo real settlement"),"Share demo receipt"))},modifier=Modifier.testTag("activity_receipt_share")){Text("Share")}},dismissButton={TextButton(onClick={selected=null}){Text("Close")}})}}
