package com.leavly.demo.section.marketplace
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.Alignment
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
@Composable fun MarketplaceView(vm:MarketplaceViewModel,sell:()->Unit){
 var query by remember{mutableStateOf("")};var mine by remember{mutableStateOf(false)};var pending by remember{mutableStateOf<Listing?>(null)}
 val s=vm.state
 Heading("Marketplace","Find the time you need, from coworkers.")
 OutlinedTextField(query,{query=it},label={Text("Search hours or sellers")},singleLine=true,modifier=Modifier.fillMaxWidth().testTag("marketplace_browse_input_search"),shape=androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically){FilterChip(!mine,{mine=false},label={Text("All listings")},modifier=Modifier.testTag("marketplace_browse_filter_all"));FilterChip(mine,{mine=true},label={Text("My listings")},modifier=Modifier.testTag("marketplace_browse_filter_mine"));TextButton(onClick=sell,modifier=Modifier.testTag("navigation_main_tab_sell")){Text("Sell time")}}
 var sort by remember{mutableStateOf("Recent")};Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Recent","Price","Hours").forEach{order->FilterChip(sort==order,{sort=order},label={Text(order)},modifier=Modifier.testTag("marketplace_sort_${order.lowercase()}"))}}
 val filtered=s.listings.filter{!mine||it.owner==s.current}.filter{l->val name=if(l.anonymous&&l.owner!=s.current)"Anonymous" else s.employees.first{it.id==l.owner}.name;query.isBlank()||"${l.hours} hours $name ${money(l.rate)}".contains(query,ignoreCase=true)}
 val results=when(sort){"Price"->filtered.sortedBy{it.rate};"Hours"->filtered.sortedByDescending{it.hours};else->filtered.asReversed()}
 SmallLabel("${results.size} listings")
 results.forEach{l->Panel{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Surface(shape=androidx.compose.foundation.shape.RoundedCornerShape(14.dp),color=MaterialTheme.colorScheme.secondaryContainer){Icon(Icons.Default.DateRange,contentDescription=null,modifier=Modifier.padding(14.dp).size(28.dp))};Column(Modifier.weight(1f)){Text("${l.hours} hours PTO",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);SmallLabel("${money(l.rate)} / hour");SmallLabel(if(l.anonymous&&l.owner!=s.current)"Anonymous" else s.employees.first{it.id==l.owner}.name)};Text(money(l.rate*l.hours),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)};if(l.owner!=s.current)PrimaryAction("Buy now",Modifier.testTag(MarketplaceIDs.buy(l.id))){pending=l}else OutlinedButton(onClick={vm.cancel(l.id)},modifier=Modifier.fillMaxWidth().testTag(MarketplaceIDs.cancel(l.id))){Text("Cancel listing")}}}
 if(results.isEmpty())Panel{Text("No listings found",fontWeight=FontWeight.Bold);SmallLabel("Try another search or publish your own listing.");TextButton(onClick=sell){Text("Sell PTO")}}
 pending?.let{l->ModalBottomSheet(onDismissRequest={pending=null},modifier=Modifier.semantics{testTagsAsResourceId=true}){Column(Modifier.fillMaxWidth().padding(24.dp),verticalArrangement=Arrangement.spacedBy(16.dp)){Heading("Review purchase","${l.hours} hours · ${money(l.rate)} per hour");Text(money(l.hours*l.rate),style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.Bold);Panel{Text("PTO: ${s.me.hours}h → ${s.me.hours+l.hours}h");Text("Wallet: ${money(s.me.cents)} → ${money(s.me.cents-l.hours*l.rate)}")};PrimaryAction("Confirm purchase",Modifier.testTag(MarketplaceIDs.CONFIRM)){vm.buy(l.id);pending=null};TextButton(onClick={pending=null}){Text("Cancel")}}}}
}
@Composable fun SellView(vm:MarketplaceViewModel){
 var hours by remember{mutableStateOf("")};var price by remember{mutableStateOf("")};var anonymous by remember{mutableStateOf(false)}
 val available=vm.state.available(vm.state.current);val cents=parseUsd(price);val qty=hours.toIntOrNull()
 Heading("Sell your PTO","Set your price and publish a listing.")
 Panel{SmallLabel("AVAILABLE TO SELL");Text("${available}h",style=MaterialTheme.typography.displaySmall,fontWeight=FontWeight.Bold)}
 Panel{Text("Listing details",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);OutlinedTextField(hours,{hours=it},label={Text("PTO hours")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth().testTag(MarketplaceIDs.HOURS));OutlinedTextField(price,{price=it},label={Text("Price per hour (USD)")},prefix={Text("$")},placeholder={Text("15.00")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),modifier=Modifier.fillMaxWidth().testTag(MarketplaceIDs.RATE));Row(horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){Switch(anonymous,{anonymous=it},modifier=Modifier.testTag(MarketplaceIDs.ANON));Text("List anonymously")}}
 Panel{SmallLabel("Estimated proceeds");Text(if(qty!=null&&qty in 1..available&&cents!=null&&cents in 1..100000)money(qty*cents) else "—",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold);SmallLabel("Demo dollars · No real settlement");PrimaryAction("Publish listing",Modifier.testTag(MarketplaceIDs.PUBLISH)){vm.list(hours,price,anonymous)}}
}
