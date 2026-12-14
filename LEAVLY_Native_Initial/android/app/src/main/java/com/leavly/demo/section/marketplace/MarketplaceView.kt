package com.leavly.demo.section.marketplace
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.leavly.demo.core.*
@Composable fun MarketplaceView(vm:MarketplaceViewModel){
    var hours by remember{mutableStateOf("")};var rate by remember{mutableStateOf("")};var anonymous by remember{mutableStateOf(false)};var pending by remember{mutableStateOf<Listing?>(null)}
    Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
        Text("Marketplace",style=MaterialTheme.typography.headlineMedium)
        vm.state.listings.forEach{l->ElevatedCard(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text("${l.hours} hours · ${money(l.rate)}/hr");Text(if(l.anonymous && l.owner!=vm.state.current)"Anonymous" else vm.state.employees.first{it.id==l.owner}.name);if(l.owner!=vm.state.current)Button(onClick={pending=l},modifier=Modifier.testTag(MarketplaceIDs.buy(l.id))){Text("Buy for ${money(l.hours*l.rate)}")}else OutlinedButton(onClick={vm.cancel(l.id)},modifier=Modifier.testTag(MarketplaceIDs.cancel(l.id))){Text("Cancel listing")}}}}
        if(vm.state.listings.isEmpty())Text("No listings")
        Text("List your PTO",style=MaterialTheme.typography.titleLarge)
        OutlinedTextField(hours,{hours=it},label={Text("Hours")},modifier=Modifier.fillMaxWidth().testTag(MarketplaceIDs.HOURS))
        OutlinedTextField(rate,{rate=it},label={Text("Price per hour (cents)")},modifier=Modifier.fillMaxWidth().testTag(MarketplaceIDs.RATE))
        Row{Switch(anonymous,{anonymous=it},modifier=Modifier.testTag(MarketplaceIDs.ANON));Text("Anonymous listing",Modifier.padding(12.dp))}
        Button(onClick={vm.list(hours,rate,anonymous)},modifier=Modifier.testTag(MarketplaceIDs.PUBLISH)){Text("Publish listing")}
    }
    pending?.let{l->AlertDialog(onDismissRequest={pending=null},title={Text("Confirm purchase")},text={Text("PTO: ${vm.state.me.hours} → ${vm.state.me.hours+l.hours} hours\nWallet: ${money(vm.state.me.cents)} → ${money(vm.state.me.cents-l.hours*l.rate)}")},confirmButton={TextButton(onClick={vm.buy(l.id);pending=null},modifier=Modifier.testTag(MarketplaceIDs.CONFIRM)){Text("Confirm")}},dismissButton={TextButton(onClick={pending=null}){Text("Cancel")}})}
}
