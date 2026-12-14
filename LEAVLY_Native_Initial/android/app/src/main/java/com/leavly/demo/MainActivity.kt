package com.leavly.demo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.leavly.demo.core.ExchangeViewModel
import com.leavly.demo.section.dashboard.*
import com.leavly.demo.section.marketplace.*
import com.leavly.demo.section.wallet.*
import com.leavly.demo.section.activity.*
import com.leavly.demo.section.settings.*
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{MaterialTheme(colorScheme=if(androidx.compose.foundation.isSystemInDarkTheme())darkColorScheme(primary=Color(0xFF7ADAC0))else lightColorScheme(primary=Color(0xFF006B55))){LeavlyApp()}}}}
@OptIn(ExperimentalComposeUiApi::class,ExperimentalMaterial3Api::class)
@Composable fun LeavlyApp(vm:ExchangeViewModel=viewModel()){
    var tab by rememberSaveable{mutableIntStateOf(0)}
    val tabs=listOf("Home","Market","Wallet","Activity","Settings");val ids=listOf("dashboard","marketplace","wallet","activity","settings")
    Scaffold(modifier=Modifier.semantics{testTagsAsResourceId=true},topBar={TopAppBar(title={Text("LEAVLY · Demo")})},bottomBar={NavigationBar{tabs.forEachIndexed{i,t->NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Text(listOf("⌂","⇄","$","≡","⚙")[i])},label={Text(t)},modifier=Modifier.testTag("navigation_main_tab_${ids[i]}"))}}}){insets->
        Box(Modifier.fillMaxSize().padding(insets),contentAlignment=Alignment.TopCenter){Column(Modifier.widthIn(max=720.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)){when(tab){0->DashboardView(DashboardViewModel(vm));1->MarketplaceView(MarketplaceViewModel(vm));2->WalletView(WalletViewModel(vm));3->ActivityView(ActivityViewModel(vm));else->SettingsView(SettingsViewModel(vm))}}}
    }
    if(vm.alert.isNotEmpty())AlertDialog(onDismissRequest=vm::clear,title={Text("LEAVLY")},text={Text(vm.alert,Modifier.semantics{testTagsAsResourceId=true}.testTag("common_action_status_message"))},confirmButton={TextButton(onClick=vm::clear){Text("OK")}})
}
