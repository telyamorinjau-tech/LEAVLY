package com.leavly.demo.section.dashboard
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import com.leavly.demo.core.*
import com.leavly.demo.ui.*
@Composable private fun QuickAction(label:String,icon:ImageVector,id:String,onClick:()->Unit){Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp)){FilledTonalIconButton(onClick=onClick,modifier=Modifier.size(54.dp).testTag(id),shape=RoundedCornerShape(18.dp)){Icon(icon,contentDescription=label)};Text(label,style=MaterialTheme.typography.labelMedium)}}
@Composable fun DashboardView(vm:DashboardViewModel,browse:()->Unit,sell:()->Unit,wallet:()->Unit,activity:()->Unit){
 val s=vm.state
 SmallLabel("YOUR TIME WALLET · DEMO")
 Heading("Hello, ${s.me.name.substringBefore(' ')}","Make more of the time you have.")
 BoxWithConstraints(Modifier.fillMaxWidth()){ if(maxWidth < 320.dp){Column(verticalArrangement=Arrangement.spacedBy(12.dp)){Metric("PTO balance",AnimatedAmount(s.me.hours.toLong(),false),Modifier.fillMaxWidth(),Modifier.testTag(DashboardIDs.PTO));Metric("Available to exchange",AnimatedAmount(s.available(s.current).toLong(),false),Modifier.fillMaxWidth(),alternate=true)}}else Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){Metric("PTO balance",AnimatedAmount(s.me.hours.toLong(),false),Modifier.weight(1f),Modifier.testTag(DashboardIDs.PTO));Metric("Available to exchange",AnimatedAmount(s.available(s.current).toLong(),false),Modifier.weight(1f),alternate=true)}}
 BalancePanel("Demo wallet",AnimatedAmount(s.me.cents,true),Modifier.testTag(DashboardIDs.WALLET),"${s.me.hours-s.available(s.current)} h listed")
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){QuickAction("Buy time",Icons.Default.Add,"dashboard_home_btn_browse",browse);QuickAction("Sell time",Icons.Default.Refresh,"dashboard_home_btn_sell",sell);QuickAction("Send",Icons.Default.Send,"dashboard_home_btn_wallet",wallet);QuickAction("Activity",Icons.Default.List,"dashboard_home_btn_activity",activity)}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("Activity",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);TextButton(onClick=activity){Text("See all")}}
 Panel{if(s.receipts.isEmpty())SmallLabel("Your exchanges will appear here.");s.receipts.takeLast(3).asReversed().forEach{r->Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Icon(Icons.Default.List,contentDescription=null,tint=MaterialTheme.colorScheme.primary);Text(r.text)}}}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){Text("Available time",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);TextButton(onClick=browse){Text("See all")}}
 s.listings.filter{it.owner!=s.current}.take(3).forEach{l->Panel{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)){Icon(Icons.Default.DateRange,contentDescription=null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(32.dp));Column(Modifier.weight(1f)){Text("${l.hours} hours PTO",fontWeight=FontWeight.Bold);SmallLabel("${money(l.rate)} / hour")};Text(money(l.rate*l.hours),fontWeight=FontWeight.Bold)};PrimaryAction("View marketplace",onClick=browse)}}
 SmallLabel("Sample data · No real money or payroll connection")
}
