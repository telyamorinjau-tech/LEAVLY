package com.leavly.demo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leavly.demo.core.ExchangeViewModel
import com.leavly.demo.section.dashboard.*
import com.leavly.demo.section.marketplace.*
import com.leavly.demo.section.wallet.*
import com.leavly.demo.section.activity.*
import com.leavly.demo.section.settings.*
import com.leavly.demo.ui.*
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{var dark by rememberSaveable{mutableStateOf(true)};MaterialTheme(colorScheme=if(dark)darkColorScheme(primary=Mint,background=Ink,surface=Color(0xFF142A38),onSurface=Color(0xFFF1F6F4),onPrimary=Ink,onBackground=Color.White,onSurfaceVariant=Color(0xFFB9C9D5),secondaryContainer=Color(0xFF174B4A))else lightColorScheme(primary=Teal,background=Color(0xFFF3F5F4),surface=Color.White,onSurface=Ink,onBackground=Ink,secondaryContainer=Color(0xFFDFF4E9))){LeavlyApp(dark=dark,onThemeChange={dark=it})}}}}
@OptIn(ExperimentalComposeUiApi::class,ExperimentalMaterial3Api::class)
@Composable fun LeavlyApp(vm:ExchangeViewModel=viewModel(),dark:Boolean=true,onThemeChange:(Boolean)->Unit={}){
 var tab by rememberSaveable{mutableIntStateOf(0)}
 val tabs=listOf("Home","Market","Payments","Activity","More");val ids=listOf("dashboard","marketplace","wallet","activity","settings");val icons=listOf(Icons.Default.Home,Icons.Default.Search,Icons.Default.Send,Icons.Default.List,Icons.Default.MoreHoriz)
 Scaffold(containerColor=MaterialTheme.colorScheme.background,modifier=Modifier.semantics{testTagsAsResourceId=true},topBar={TopAppBar(colors=TopAppBarDefaults.topAppBarColors(containerColor=MaterialTheme.colorScheme.background),title={Row(verticalAlignment=Alignment.CenterVertically){Text("Leavly",fontWeight=FontWeight.ExtraBold,fontSize=28.sp,letterSpacing=(-1.5).sp);Spacer(Modifier.width(10.dp));Text("DEMO",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)}},actions={IconButton(onClick={tab=4},modifier=Modifier.testTag("dashboard_home_btn_profile")){Icon(Icons.Default.AccountCircle,contentDescription="Profile and settings",modifier=Modifier.size(32.dp))}})},bottomBar={NavigationBar(containerColor=MaterialTheme.colorScheme.surface){tabs.forEachIndexed{i,t->NavigationBarItem(selected=tab==i||(tab==5&&i==1),onClick={tab=i},icon={Icon(icons[i],contentDescription=null)},label={Text(t)},modifier=Modifier.testTag("navigation_main_tab_${ids[i]}"))}}}){insets->
 Box(Modifier.fillMaxSize().padding(insets),contentAlignment=Alignment.TopCenter){key(tab){Column(Modifier.widthIn(max=760.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){when(tab){0->DashboardView(DashboardViewModel(vm),{tab=1},{tab=5},{tab=2},{tab=3});1->MarketplaceView(MarketplaceViewModel(vm),{tab=5});2->WalletView(WalletViewModel(vm));3->ActivityView(ActivityViewModel(vm));4->SettingsView(SettingsViewModel(vm),dark,onThemeChange);else->SellView(MarketplaceViewModel(vm))}}}}
 }
 if(vm.alert.isNotEmpty())AlertDialog(onDismissRequest=vm::clear,title={Text(if(vm.alert=="Saved")"Done" else "Check your details")},text={Text(vm.alert,Modifier.semantics{testTagsAsResourceId=true}.testTag("common_action_status_message"))},confirmButton={TextButton(onClick=vm::clear){Text("OK")}})
}
