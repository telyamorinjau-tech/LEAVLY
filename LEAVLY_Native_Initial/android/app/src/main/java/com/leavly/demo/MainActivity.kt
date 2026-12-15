package com.leavly.demo
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.fragment.app.FragmentActivity
import android.content.Intent
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.leavly.demo.premium.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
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
import com.leavly.demo.core.ExchangeRules
import com.leavly.demo.section.onboarding.*
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import com.leavly.demo.section.dashboard.*
import com.leavly.demo.section.marketplace.*
import com.leavly.demo.section.wallet.*
import com.leavly.demo.section.activity.*
import com.leavly.demo.section.settings.*
import com.leavly.demo.ui.*
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MainActivity : FragmentActivity() {
    var destination by mutableIntStateOf(-1)
        private set
    override fun onNewIntent(intent:Intent){super.onNewIntent(intent);setIntent(intent);destination=route(intent)}
    fun consumeDestination(){destination=-1}
    private fun route(intent:Intent)=when(intent.action){"com.leavly.demo.OPEN_MARKET"->1;"com.leavly.demo.OPEN_NOTIFICATIONS"->6;else->intent.getIntExtra("destination",-1)}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        destination=route(intent)
        setContent {
            val preferences = remember { getSharedPreferences("leavly-appearance", MODE_PRIVATE) }
            var appearance by rememberSaveable { mutableStateOf(AppearanceMode.restore(preferences.getString("appearance",null),if(preferences.contains("dark")) preferences.getBoolean("dark",true) else null).name) }
            val mode=AppearanceMode.restore(appearance,null)
            val dark=mode.isDark(isSystemInDarkTheme())
            val setMode: (AppearanceMode)->Unit = { appearance=it.name; preferences.edit().putString("appearance",it.name).apply() }
            MaterialExpressiveTheme(colorScheme = if (dark) darkColorScheme(primary=Mint,background=Ink,surface=Color(0xFF142A38),onSurface=Color(0xFFF1F6F4),onPrimary=Ink,onBackground=Color.White,onSurfaceVariant=Color(0xFFB9C9D5),secondaryContainer=Color(0xFF174B4A)) else lightColorScheme(primary=Teal,background=Color(0xFFF3F5F4),surface=Color.White,onSurface=Ink,onBackground=Ink,secondaryContainer=Color(0xFFDFF4E9))) {
                LeavlyRoot(dark=dark, appearance=mode, onAppearanceChange=setMode, onThemeChange={setMode(if(it) AppearanceMode.DARK else AppearanceMode.LIGHT)})
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable private fun LeavlyRoot(dark: Boolean, appearance:AppearanceMode, onAppearanceChange:(AppearanceMode)->Unit, onThemeChange: (Boolean) -> Unit, vm: ExchangeViewModel = viewModel()) {
    val context = LocalContext.current
    val host=context as FragmentActivity
    val premium=remember(context){PremiumStore(context)}
    var unlocked by remember{mutableStateOf(!premium.enabled("biometric-lock"))}
    val auth=remember(context){if(FirebaseApp.getApps(context).isNotEmpty())FirebaseAuth.getInstance()else null}
    var accountId by remember { mutableStateOf(auth?.currentUser?.uid) }
    var accountName by remember { mutableStateOf(auth?.currentUser?.displayName.orEmpty()) }
    var launchComplete by rememberSaveable { mutableStateOf(false) }
    var sessionError by remember { mutableStateOf("") }
    var setupName by remember { mutableStateOf("") }
    var setupBusy by remember { mutableStateOf(false) }
    fun signOut(){
        premium.toggle("remote-notifications",false);premium.toggle("widget-share",false);premium.toggle("wear-share",false)
        PlatformServices.configureRemote(context,false);auth?.signOut();vm.disconnect();accountId=null;accountName="";unlocked=!premium.enabled("biometric-lock");PlatformServices.publish(context,null)
    }
    DisposableEffect(host){val observer=LifecycleEventObserver{_,event->if(event==Lifecycle.Event.ON_STOP&&premium.enabled("biometric-lock"))unlocked=false};host.lifecycle.addObserver(observer);onDispose{host.lifecycle.removeObserver(observer)}}
    LaunchedEffect(accountId,accountName){val id=accountId;if(id!=null&&accountName.isNotBlank())vm.connect(id,accountName)}
    LaunchedEffect(accountId,vm.ready,vm.state,unlocked){PlatformServices.publish(context,if(accountId!=null&&vm.ready&&unlocked)vm.state else null)}
    Box(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
        when {
            !launchComplete -> LaunchAnimation { launchComplete = true }
            accountId==null -> OnboardingView(auth=auth,onAuthenticated={accountId=auth?.currentUser?.uid;accountName=auth?.currentUser?.displayName.orEmpty();unlocked=!premium.enabled("biometric-lock")})
            accountName.isBlank() -> Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.Center){
                Heading("Complete your profile","Choose a display name to initialize your simulated account.")
                OutlinedTextField(setupName,{setupName=it},label={Text("Display name")},modifier=Modifier.fillMaxWidth())
                Button(enabled=!setupBusy&&setupName.trim().length in 1..60,onClick={setupBusy=true;auth?.currentUser?.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(setupName.trim()).build())?.addOnCompleteListener{task->setupBusy=false;if(task.isSuccessful)accountName=setupName.trim()else sessionError="Unable to save profile"}}){Text("Continue")}
                TextButton(onClick={signOut()}){Text("Sign out")}
            }
            !vm.ready -> Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
                Heading("Opening your account","Connecting to your simulated exchange.")
                if(vm.connectionError.isBlank())CircularProgressIndicator() else {
                    Text(vm.connectionError,color=MaterialTheme.colorScheme.error)
                    Button(onClick={accountId?.let{vm.connect(it,accountName)}}){Text("Retry")}
                }
                TextButton(onClick={signOut()}){Text("Sign out")}
            }
            !unlocked -> Column(Modifier.fillMaxSize().padding(24.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){Heading("LEAVLY is locked","Use your enrolled device biometric.");Spacer(Modifier.height(18.dp));PrimaryAction("Unlock",Modifier.testTag("auth_biometric_unlock")){PlatformServices.authenticate(host,{unlocked=true},{sessionError=it})};TextButton(onClick={signOut()},modifier=Modifier.testTag("auth_biometric_sign_out")){Text("Sign out")}}
            else -> LeavlyApp(vm=vm,premium=premium,onLock={unlocked=false},dark=dark,appearance=appearance,onAppearanceChange=onAppearanceChange,onThemeChange=onThemeChange,onSignOut={signOut()})
        }
        if(sessionError.isNotBlank())AlertDialog(onDismissRequest={sessionError=""},title={Text("Account error")},text={Text(sessionError)},confirmButton={TextButton(onClick={sessionError=""}){Text("OK")}})
    }
}

@OptIn(ExperimentalComposeUiApi::class,ExperimentalMaterial3Api::class)
@Composable fun LeavlyApp(vm:ExchangeViewModel=viewModel(),dark:Boolean=true,onThemeChange:(Boolean)->Unit={},onSignOut:()->Unit={},appearance:AppearanceMode=AppearanceMode.DARK,onAppearanceChange:(AppearanceMode)->Unit={},premium:PremiumStore,onLock:()->Unit={}){
 val context=LocalContext.current
 val activity=context as MainActivity
 val notices=rememberNotices(premium)
 val unread=notices.count{it.employee==vm.state.current&&!it.read}
 var tab by rememberSaveable{mutableIntStateOf(0)}
 LaunchedEffect(activity.destination){if(activity.destination in 0..8){tab=activity.destination;activity.consumeDestination()}}
 BackHandler(enabled=tab!=0){tab=if(tab==5)1 else 0}
 val tabs=listOf("Home","Market","Payments","Activity","More");val ids=listOf("dashboard","marketplace","wallet","activity","settings");val icons=listOf(Icons.Default.Home,Icons.Default.Search,Icons.Default.Send,Icons.Default.List,Icons.Default.MoreVert)
 Scaffold(containerColor=MaterialTheme.colorScheme.background,modifier=Modifier.semantics{testTagsAsResourceId=true},topBar={TopAppBar(colors=TopAppBarDefaults.topAppBarColors(containerColor=MaterialTheme.colorScheme.background),title={Row(verticalAlignment=Alignment.CenterVertically){Image(painterResource(R.drawable.leavly_logo),contentDescription=null,modifier=Modifier.size(34.dp));Spacer(Modifier.width(5.dp));Text("leavly.",fontWeight=FontWeight.ExtraBold,fontSize=28.sp,letterSpacing=(-1.5).sp);Spacer(Modifier.width(10.dp));Text("DEMO",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary)}},actions={IconButton(onClick={tab=6},modifier=Modifier.testTag("dashboard_notifications")){BadgedBox(badge={if(unread>0)Badge{Text(unread.toString())}}){Icon(Icons.Default.Notifications,contentDescription="Notifications")}};IconButton(onClick={tab=4},modifier=Modifier.testTag("dashboard_home_btn_profile")){Icon(Icons.Default.AccountCircle,contentDescription="Profile and settings",modifier=Modifier.size(32.dp))}})},bottomBar={NavigationBar(containerColor=MaterialTheme.colorScheme.surface){tabs.forEachIndexed{i,t->NavigationBarItem(selected=tab==i||(tab==5&&i==1),onClick={tab=i},icon={Icon(icons[i],contentDescription=null)},label={Text(t)},modifier=Modifier.testTag("navigation_main_tab_${ids[i]}"))}}}){insets->
 Box(Modifier.fillMaxSize().padding(insets),contentAlignment=Alignment.TopCenter){key(tab){val fade=remember{Animatable(0f)};LaunchedEffect(Unit){fade.animateTo(1f,spring(dampingRatio=Spring.DampingRatioNoBouncy,stiffness=Spring.StiffnessMediumLow))};Column(Modifier.alpha(fade.value).widthIn(max=760.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=12.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){when(tab){0->{DashboardView(DashboardViewModel(vm),{tab=1},{tab=5},{tab=2},{tab=3});Recommendations(vm.state,premium,{tab=1});Panel{Text("Plan your time",style=MaterialTheme.typography.titleLarge);PrimaryAction("PTO goals",Modifier.testTag("dashboard_goals")){tab=7};OutlinedButton(onClick={tab=8},modifier=Modifier.fillMaxWidth().testTag("dashboard_analytics")){Text("Analytics")}}};1->MarketplaceView(MarketplaceViewModel(vm),{tab=5});2->WalletView(WalletViewModel(vm));3->ActivityView(ActivityViewModel(vm));4->{SettingsView(SettingsViewModel(vm),dark,onThemeChange,appearance,onAppearanceChange);PremiumSettings(vm.state,premium,onLock);Panel{Text("Account",style=MaterialTheme.typography.titleMedium);SmallLabel("${vm.state.me.name} · simulated exchange");OutlinedButton(onClick=onSignOut,modifier=Modifier.fillMaxWidth().testTag("settings_account_btn_sign_out")){Text("Sign out")}}};5->SellView(MarketplaceViewModel(vm));6->NotificationCenter(vm.state,premium,{tab=it});7->GoalView(vm.state,premium);8->AnalyticsView(vm.state,premium);else->Unit}}}}
 }
 if(vm.alert.isNotEmpty()) {
    val success=vm.alert=="Saved"
    val view=LocalView.current
    val pulse=remember(vm.alert){Animatable(.76f)}
    LaunchedEffect(vm.alert) {
        if (Build.VERSION.SDK_INT >= 30) view.performHapticFeedback(if(success) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.REJECT)
        else if(success) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        pulse.animateTo(1f,tween(260))
    }
    AlertDialog(onDismissRequest=vm::clear,
        icon={Icon(if(success) Icons.Default.CheckCircle else Icons.Default.Info,contentDescription=null,tint=if(success) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,modifier=Modifier.size(58.dp).scale(pulse.value))},
        title={Text(if(success)"Done" else "Check your details",fontWeight=FontWeight.Bold)},
        text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text(vm.alert,Modifier.semantics{testTagsAsResourceId=true}.testTag("common_action_status_message"));if(success) SmallLabel("Your demo changes have been saved.")}},
        confirmButton={TextButton(onClick=vm::clear){Text("OK")}})
 }
}
