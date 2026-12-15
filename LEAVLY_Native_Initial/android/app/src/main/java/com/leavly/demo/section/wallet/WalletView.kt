package com.leavly.demo.section.wallet
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.leavly.demo.core.*
import com.leavly.demo.ui.*
@OptIn(ExperimentalMaterial3Api::class,ExperimentalComposeUiApi::class)
@Composable fun WalletView(vm:WalletViewModel){
 var recipient by remember{mutableStateOf("")};var amount by remember{mutableStateOf("")};var pto by remember{mutableStateOf(false)};var confirm by remember{mutableStateOf(false)}
 val s=vm.state;val parsed=if(pto)amount.toLongOrNull() else parseUsd(amount);val target=s.employees.firstOrNull{it.id==recipient}
 Heading("Payments","Send money or share time with coworkers.")
 BalancePanel("Demo wallet balance",AnimatedAmount(s.me.cents,true),detail="${s.available(s.current)}h PTO available to donate")
 Panel{Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Switch(pto,{pto=it;amount=""},modifier=Modifier.testTag(WalletIDs.PTO));Text(if(pto)"Donate PTO" else "Send money",fontWeight=FontWeight.Bold)};Text("Choose recipient",style=MaterialTheme.typography.titleMedium);s.employees.filter{it.id!=s.current}.forEach{e->Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){RadioButton(recipient==e.id,{recipient=e.id},modifier=Modifier.testTag(WalletIDs.recipient(e.id)));Text(e.name)}};OutlinedTextField(amount,{amount=it},label={Text(if(pto)"PTO hours" else "Amount (USD)")},prefix={if(!pto)Text("$")},placeholder={Text(if(pto)"5" else "25.00")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=if(pto)KeyboardType.Number else KeyboardType.Decimal),modifier=Modifier.fillMaxWidth().testTag(WalletIDs.AMOUNT));PrimaryAction("Review transfer",Modifier.testTag(WalletIDs.SEND),target!=null){confirm=true}}
 if(confirm)ModalBottomSheet(onDismissRequest={confirm=false},modifier=Modifier.semantics{testTagsAsResourceId=true}){Column(Modifier.fillMaxWidth().padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){Heading(if(pto)"Review donation" else "Review payment","To ${target?.name ?: "recipient"}");Text(if(parsed==null||parsed<=0)"Invalid amount" else if(pto)"${parsed}h" else money(parsed),style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.Bold);PrimaryAction("Confirm transfer",Modifier.testTag(WalletIDs.CONFIRM)){vm.transfer(recipient,amount,pto);confirm=false};TextButton(onClick={confirm=false}){Text("Cancel")}}}
}
