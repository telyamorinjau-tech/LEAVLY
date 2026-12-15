package com.leavly.demo.section.onboarding

import androidx.activity.compose.BackHandler
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leavly.demo.R
import com.leavly.demo.ui.*

private enum class Stage { WELCOME, INTRO, ACCOUNT, CONSENT }
private data class Slide(val kicker: String, val title: String, val detail: String, val metric: String, val unit: String)
private val slides = listOf(
    Slide("01  /  TIME", "Make your time work for you.", "Exchange eligible PTO with coworkers and see your available time in one place.", "40", "starting PTO hours"),
    Slide("02  /  EXCHANGE", "More flexibility. More possibilities.", "Browse sample listings, compare prices and review the cost before confirming an exchange.", "8 h", "sample marketplace listing"),
    Slide("03  /  TOGETHER", "A little time goes a long way.", "Send demo money or donate eligible time to another registered user.", "5 h", "sample donation")
)

@Composable private fun BrandMark(size: Int = 128, alpha: Float = 1f, scale: Float = 1f) {
    Box(Modifier.size(size.dp).scale(scale).alpha(alpha).background(Brush.radialGradient(listOf(Color(0xFF164A40), Ink)), CircleShape), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.leavly_logo), contentDescription = "LEAVLY", modifier = Modifier.fillMaxSize(.86f))
    }
}

@Composable fun OnboardingView(auth: FirebaseAuth?, onAuthenticated: () -> Unit) {
    var stage by rememberSaveable { mutableStateOf(Stage.WELCOME.name) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var email by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf("") }
    var consent by rememberSaveable { mutableStateOf(false) }
    var existing by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current
    fun back() { error = ""; when (Stage.valueOf(stage)) {
        Stage.WELCOME -> Unit
        Stage.INTRO -> if (index > 0) index-- else stage = Stage.WELCOME.name
        Stage.ACCOUNT -> stage = if (existing) Stage.WELCOME.name else Stage.INTRO.name
        Stage.CONSENT -> stage = Stage.ACCOUNT.name
    } }
    BackHandler(enabled = stage != Stage.WELCOME.name) { back() }
    Surface(color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize().systemBarsPadding().imePadding(), contentAlignment = Alignment.TopCenter) {
            AnimatedContent(targetState = stage, label = "onboarding-stage") { screen ->
                Column(Modifier.widthIn(max = 520.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    if (screen != Stage.WELCOME.name) TextButton(onClick = { back() }, modifier = Modifier.testTag("onboarding_btn_back")) { Text("‹ Back") }
                    Text("leavly.", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, letterSpacing = (-1.3).sp)
                    when (Stage.valueOf(screen)) {
                        Stage.WELCOME -> {
                            Box(Modifier.fillMaxWidth().height(218.dp), contentAlignment = Alignment.Center) { BrandMark(200) }
                            SmallLabel("TIME HAS VALUE")
                            Text("Make your time\nwork for you.", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                            Text("Exchange time, support coworkers and make the most of your employee benefits.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            PrimaryAction("Get started", Modifier.testTag("onboarding_btn_get_started")) { existing = false; index = 0; stage = Stage.INTRO.name }
                            OutlinedButton(onClick = { existing = true; stage = Stage.ACCOUNT.name }, modifier = Modifier.fillMaxWidth().testTag("onboarding_btn_sign_in")) { Text("Sign in") }
                            SmallLabel("Real sign-in · simulated balances and exchanges. No real payments.")
                        }
                        Stage.INTRO -> {
                            val slide = slides[index]
                            LinearProgressIndicator(progress = { (index + 1) / 3f }, modifier = Modifier.fillMaxWidth().testTag("onboarding_intro_progress"))
                            SmallLabel(slide.kicker)
                            Box(Modifier.fillMaxWidth().height(180.dp).background(Brush.linearGradient(listOf(DeepTeal, Violet)), RoundedCornerShape(30.dp)), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(slide.metric, fontSize = 54.sp, color = Mint, fontWeight = FontWeight.Bold); Text(slide.unit, color = Color.White) }
                            }
                            Text(slide.title, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                            Text(slide.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            PrimaryAction(if (index == 2) "Continue" else "Next", Modifier.testTag("onboarding_btn_next")) { if (index == 2) stage = Stage.ACCOUNT.name else index++ }
                            TextButton(onClick = { stage = Stage.ACCOUNT.name }, modifier = Modifier.fillMaxWidth().testTag("onboarding_btn_skip")) { Text("Skip introduction") }
                        }
                        Stage.ACCOUNT -> {
                            Heading(if(existing)"Welcome back" else "Create your account",if(existing)"Sign in to your LEAVLY demo account." else "Start with 40 hours of simulated PTO and a randomized demo wallet.")
                            if(!existing)OutlinedTextField(name,{name=it},label={Text("Display name")},singleLine=true,enabled=!busy,modifier=Modifier.fillMaxWidth().testTag("auth_input_name"))
                            OutlinedTextField(email,{email=it;error=""},label={Text("Email address")},singleLine=true,enabled=!busy,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Email),modifier=Modifier.fillMaxWidth().testTag("auth_input_email"))
                            OutlinedTextField(password,{password=it;error=""},label={Text("Password")},singleLine=true,enabled=!busy,visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Password),modifier=Modifier.fillMaxWidth().testTag("auth_input_password"))
                            if(!existing)Row(verticalAlignment=Alignment.CenterVertically){Checkbox(consent,{consent=it},enabled=!busy,modifier=Modifier.testTag("auth_checkbox_demo_consent"));Text("I understand all balances and exchanges are simulated.",Modifier.weight(1f))}
                            if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,modifier=Modifier.testTag("auth_status_message"))
                            if(info.isNotBlank())Text(info)
                            if(auth==null)Text("Firebase configuration is required.")
                            if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
                            PrimaryAction(if(existing)"Sign in" else "Create account",Modifier.testTag("auth_btn_continue"),!busy&&auth!=null&&email.contains("@")&&password.length>=6&&(existing||(consent&&name.trim().length in 1..60))){
                                val service=auth?:return@PrimaryAction
                                busy=true;error="";info=""
                                val task=if(existing)service.signInWithEmailAndPassword(email.trim(),password)else service.createUserWithEmailAndPassword(email.trim(),password)
                                task.addOnCompleteListener{result->
                                    if(!result.isSuccessful){busy=false;error=result.exception?.localizedMessage?:"Authentication failed"}
                                    else if(existing){password="";busy=false;onAuthenticated()}
                                    else {
                                        val user=service.currentUser
                                        if(user==null){busy=false;error="Account unavailable"}
                                        else user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()).addOnCompleteListener{profile->
                                            password="";busy=false
                                            if(profile.isSuccessful)onAuthenticated()
                                            else{service.signOut();existing=true;error="Account created. Sign in again to finish your profile."}
                                        }
                                    }
                                }
                            }
                            if(existing)TextButton(enabled=!busy&&auth!=null&&email.contains("@"),onClick={
                                busy=true;error="";info=""
                                auth?.sendPasswordResetEmail(email.trim())?.addOnCompleteListener{task->busy=false;info=if(task.isSuccessful)"If this email has an account, check your inbox for reset instructions." else "Unable to request reset. Check your connection."}
                            },modifier=Modifier.testTag("auth_btn_reset_password")){Text("Forgot password?")}
                            TextButton(enabled=!busy,onClick={existing=!existing;error="";info="";password=""}){Text(if(existing)"Create a new account" else "Already have an account? Sign in")}
                        }
                        Stage.CONSENT -> Unit
                    }
                }
            }
        }
    }
}
