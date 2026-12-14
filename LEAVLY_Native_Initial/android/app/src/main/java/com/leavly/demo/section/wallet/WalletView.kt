package com.leavly.demo.section.wallet
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.leavly.demo.core.*
@Composable fun WalletView(vm:WalletViewModel){
    var recipient by remember{mutableStateOf("")};var amount by remember{mutableStateOf("")};var pto by remember{mutableStateOf(false)};var confirm by remember{mutableStateOf(false)}
    Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
        Text("Exchange directly",style=MaterialTheme.typography.headlineMedium)
        vm.state.employees.filter{it.id!=vm.state.current}.forEach{e->Row{RadioButton(recipient==e.id,{recipient=e.id},modifier=Modifier.testTag(WalletIDs.recipient(e.id)));Text(e.name)}}
        Row{Switch(pto,{pto=it},modifier=Modifier.testTag(WalletIDs.PTO));Text(if(pto)"Donate PTO" else "Send demo money",Modifier.padding(12.dp))}
        OutlinedTextField(amount,{amount=it},label={Text(if(pto)"Hours" else "Amount (cents)")},modifier=Modifier.fillMaxWidth().testTag(WalletIDs.AMOUNT))
        Button(onClick={confirm=true},enabled=recipient.isNotEmpty(),modifier=Modifier.testTag(WalletIDs.SEND)){Text("Review transfer")}
    }
    if(confirm)AlertDialog(onDismissRequest={confirm=false},title={Text("Confirm transfer")},text={Text(if(pto)"Donate $amount PTO hours?" else "Send $amount demo cents?")},confirmButton={TextButton(onClick={vm.transfer(recipient,amount,pto);confirm=false},modifier=Modifier.testTag(WalletIDs.CONFIRM)){Text("Confirm")}},dismissButton={TextButton(onClick={confirm=false}){Text("Cancel")}})
}
