package com.leavly.demo.premium
import android.Manifest
import android.content.Intent
import android.content.ClipboardManager
import android.content.ClipData
import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.fragment.app.FragmentActivity
import com.leavly.demo.core.*
import com.leavly.demo.ui.*
import kotlinx.coroutines.delay

@Composable fun rememberNotices(store:PremiumStore):List<Notice>{var items by remember{mutableStateOf(store.notices())};LaunchedEffect(store){while(true){items=store.notices();delay(500)}};return items}
@Composable fun NotificationCenter(s:ExchangeState,p:PremiumStore,open:(Int)->Unit){
    val items=rememberNotices(p).filter{it.employee==s.current}.asReversed();var filter by remember{mutableStateOf("All")}
    Heading("Notifications","Updates for ${s.me.name}")
    TextButton(onClick={p.read(s.current)},modifier=Modifier.testTag("notifications_mark_all")){Text("Mark all as read")}
    Row(Modifier.fillMaxWidth().then(Modifier.horizontalScroll(rememberScrollState())),horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("All","Transactions","Market","Account").forEach{f->FilterChip(selected=filter==f,onClick={filter=f},label={Text(f)},modifier=Modifier.testTag("notifications_filter_${f.lowercase()}"))}}
    val shown=items.filter{filter=="All"||it.category==filter};if(shown.isEmpty())Panel{Text("You're all caught up")}
    shown.forEach{n->Panel{SmallLabel(if(n.read)n.category else "NEW · ${n.category}");Text(n.title,fontWeight=FontWeight.Bold);Text(n.body);Row{TextButton(onClick={p.read(s.current,n.id);open(n.destination)},modifier=Modifier.testTag("notifications_open_${n.id}")){Text("Open")};TextButton(onClick={p.dismiss(s.current,n.id)},modifier=Modifier.testTag("notifications_dismiss_${n.id}")){Text("Dismiss")}}}}
}
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable fun GoalView(s:ExchangeState,p:PremiumStore){
    var target by remember(s.current){mutableIntStateOf(p.goal(s.current))};var input by remember(s.current){mutableStateOf(if(target>0)target.toString() else "")};var error by remember{mutableStateOf("")}
    Heading("PTO goals","Build time for what matters.")
    Panel{Text(if(target>0)"${s.me.hours} of $target hours" else "Set a PTO target",style=MaterialTheme.typography.headlineMedium);if(target>0){LinearWavyProgressIndicator(progress={PremiumRules.progress(s.me.hours,target)},modifier=Modifier.fillMaxWidth().height(12.dp).testTag("goals_progress"));SmallLabel(if(s.me.hours>=target)"Goal achieved! 🎉" else "${target-s.me.hours} hours remaining")};OutlinedTextField(input,{input=it;error=""},label={Text("Target hours")},singleLine=true,isError=error.isNotEmpty(),modifier=Modifier.fillMaxWidth().testTag("goals_target_input"));if(error.isNotEmpty())Text(error,color=MaterialTheme.colorScheme.error);PrimaryAction("Save goal",Modifier.testTag("goals_save")){val value=input.toIntOrNull();if(value==null||value !in 1..10000)error="Enter 1–10,000 hours" else {p.setGoal(s.current,value);target=value}};if(target>0)TextButton(onClick={p.setGoal(s.current,0);target=0;input=""},modifier=Modifier.testTag("goals_clear")){Text("Clear goal")}}
}
@Composable fun AnalyticsView(s:ExchangeState,p:PremiumStore){
    var filter by remember{mutableStateOf("All")};Heading("Analytics","Explore the sample exchange ledger.")
    Panel{Text("Your current balances",style=MaterialTheme.typography.titleLarge);Text("${s.me.hours} h PTO · ${money(s.me.cents)}");Text("${s.available(s.current)} h available · ${s.me.hours-s.available(s.current)} h reserved")}
    var wallet by remember{mutableStateOf(false)};val samples=p.history(s.current).ifEmpty{listOf(BalanceSample(s.me.hours,s.me.cents,0L))}.takeLast(8);val values=samples.map{if(wallet)it.cents.toFloat()/100 else it.hours.toFloat()};val high=(values.maxOrNull()?:1f).coerceAtLeast(1f);var selected by remember(s.current,wallet){mutableIntStateOf(samples.lastIndex)}
    Panel{Text("Balance history",style=MaterialTheme.typography.titleLarge);Row{FilterChip(!wallet,{wallet=false},label={Text("PTO")},modifier=Modifier.testTag("analytics_balance_pto"));Spacer(Modifier.width(8.dp));FilterChip(wallet,{wallet=true},label={Text("Wallet")},modifier=Modifier.testTag("analytics_balance_wallet"))};Row(Modifier.fillMaxWidth().height(112.dp),horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.Bottom){values.forEachIndexed{i,value->Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally){Box(Modifier.fillMaxWidth().height((88*value/high).coerceAtLeast(4f).dp).background(if(selected==i)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,RoundedCornerShape(7.dp)).clickable{selected=i}.testTag("analytics_balance_sample_$i"));SmallLabel("${i+1}")}}};val sample=samples[selected.coerceIn(0,samples.lastIndex)];Text(if(wallet)money(sample.cents) else "${sample.hours} h");SmallLabel("Recent changes on this device. Select a bar to inspect its balance.")}
    val counts=PremiumRules.counts(s);val max=counts.values.maxOrNull()?.coerceAtLeast(1)?:1
    Panel{Text("Transaction mix · all demo employees",style=MaterialTheme.typography.titleLarge);counts.forEach{(category,count)->Column{TextButton(onClick={filter=if(filter==category)"All" else category},modifier=Modifier.testTag("analytics_filter_${category.lowercase()}")){Text("$category · $count")};Box(Modifier.fillMaxWidth().height(12.dp).background(MaterialTheme.colorScheme.surfaceVariant,RoundedCornerShape(12.dp))){Box(Modifier.fillMaxWidth(count.toFloat()/max).fillMaxHeight().background(MaterialTheme.colorScheme.primary,RoundedCornerShape(12.dp)))}}};TextButton(onClick={filter="All"},modifier=Modifier.testTag("analytics_filter_all")){Text("Show all")}}
    val prefixes=mapOf("Purchases" to "Purchased","Listings" to "Listed","Cancellations" to "Cancelled","Payments" to "Sent","Donations" to "Donated");Text("$filter transactions",style=MaterialTheme.typography.titleLarge);val receipts=s.receipts.asReversed().filter{filter=="All"||it.text.startsWith(prefixes[filter]?:"")};if(receipts.isEmpty())SmallLabel("No matching activity");receipts.forEach{Panel{Text(it.text)}}
}
@Composable fun Recommendations(s:ExchangeState,p:PremiumStore,open:()->Unit){val recommended=PremiumRules.recommendations(s,p.goal(s.current)).take(3);Panel{Text("Recommended for you",style=MaterialTheme.typography.titleLarge);SmallLabel("Matched to your goal, available funds and listing prices.");if(recommended.isEmpty())SmallLabel("No affordable listings right now.");recommended.forEach{Text("${it.hours} h · ${money(it.rate)}/h · ${money(it.rate*it.hours)} total")};if(recommended.isNotEmpty())TextButton(onClick=open,modifier=Modifier.testTag("recommendations_open_market")){Text("Explore marketplace")}}}
@Composable fun PremiumSettings(s:ExchangeState,p:PremiumStore,lock:()->Unit){
    val c=LocalContext.current;val activity=c as FragmentActivity;var status by remember{mutableStateOf("")};var refresh by remember{mutableIntStateOf(0)};val request=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->p.toggle("native-notifications",granted);refresh++;status=if(granted)"Notifications enabled" else "Notification permission denied"}
    Panel{Text("Privacy & native features",style=MaterialTheme.typography.titleLarge);val enabled=refresh.let{p.enabled("biometric-lock")};Row(verticalAlignment=Alignment.CenterVertically){Text("Biometric app lock",Modifier.weight(1f));Switch(enabled,{value->PlatformServices.authenticate(activity,{p.toggle("biometric-lock",value);PlatformServices.publish(c,s);refresh++;status=if(value)"Lock enabled" else "Lock disabled"},{status=it})},modifier=Modifier.testTag("settings_biometric_lock"))};if(enabled)TextButton(onClick=lock,modifier=Modifier.testTag("settings_lock_now")){Text("Lock now")};listOf("native-notifications" to "Android notifications","notify-Transactions" to "Transaction alerts","notify-Market" to "Marketplace alerts","notify-Account" to "Account alerts","remote-notifications" to "Remote push (Firebase)","widget-share" to "Show balances in widget","wear-share" to "Sync balances to Wear OS").forEach{(key,label)->val checked=refresh.let{p.enabled(key)};Row(verticalAlignment=Alignment.CenterVertically){Text(label,Modifier.weight(1f));Switch(checked,{value->if(key=="native-notifications"&&value&&Build.VERSION.SDK_INT>=33)request.launch(Manifest.permission.POST_NOTIFICATIONS) else if(key=="remote-notifications"&&value&&!PlatformServices.firebaseReady(c)){status="Firebase configuration required"}else{p.toggle(key,value);if(key=="remote-notifications")PlatformServices.configureRemote(c,value);refresh++;PlatformServices.publish(c,s)}},modifier=Modifier.testTag("settings_${key.replace('-','_')}"))}};SmallLabel("Widget and watch balances are hidden when app lock is enabled. The watch may retain its last snapshot until connected.");SmallLabel(if(PlatformServices.firebaseReady(c))"Firebase initialized; server delivery not verified" else "Remote delivery not configured");if(refresh.let{p.enabled("remote-notifications")}&&PlatformServices.firebaseReady(c)){OutlinedButton(onClick={PlatformServices.testToken(c){token,error->if(token!=null&&p.enabled("remote-notifications")){(c.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("LEAVLY demo FCM token",token));status="Test token copied. Use only with your authorized test sender."}else status=error?:"Remote push disabled"}},modifier=Modifier.fillMaxWidth().testTag("settings_copy_push_token")){Text("Copy push test token")}};if(status.isNotBlank())Text(status)}
}
