package com.leavly.demo.section.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import kotlinx.coroutines.delay

private enum class Stage { WELCOME, INTRO, ACCOUNT, CONSENT }
private data class Slide(val kicker: String, val title: String, val detail: String, val metric: String, val unit: String)
private val slides = listOf(
    Slide("01  /  TIME", "Make your time work for you.", "Exchange eligible PTO with coworkers and see your available time in one place.", "80", "hours available"),
    Slide("02  /  EXCHANGE", "More flexibility. More possibilities.", "Browse sample listings, compare prices and review the cost before confirming an exchange.", "8 h", "sample marketplace listing"),
    Slide("03  /  TOGETHER", "A little time goes a long way.", "Send demo money or donate eligible time to another sample employee.", "5 h", "sample donation")
)

@Composable private fun BrandMark(size: Int = 128, alpha: Float = 1f, scale: Float = 1f) {
    Box(Modifier.size(size.dp).scale(scale).alpha(alpha).background(Brush.radialGradient(listOf(Color(0xFF164A40), Ink)), CircleShape), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.leavly_logo), contentDescription = "LEAVLY", modifier = Modifier.fillMaxSize(.86f))
    }
}

@Composable fun LaunchAnimation(onFinished: () -> Unit) {
    val a = remember { Animatable(0f) }
    val finish by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) { a.animateTo(1f, tween(540)); delay(180); finish() }
    Box(Modifier.fillMaxSize().background(Ink).systemBarsPadding().testTag("launch_splash"), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BrandMark(164, a.value, .82f + .18f * a.value)
            Text("leavly.", Modifier.alpha(a.value), color = Mint, fontWeight = FontWeight.ExtraBold, fontSize = 48.sp, letterSpacing = (-2).sp)
        }
    }
}

@Composable fun OnboardingView(onStart: (String) -> String?) {
    var stage by rememberSaveable { mutableStateOf(Stage.WELCOME.name) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var email by rememberSaveable { mutableStateOf("") }
    var employee by rememberSaveable { mutableStateOf("") }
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
                            OutlinedButton(onClick = { existing = true; stage = Stage.ACCOUNT.name }, modifier = Modifier.fillMaxWidth().testTag("onboarding_btn_sign_in")) { Text("Demo sign in") }
                            SmallLabel("Prototype · local sample data only. No real accounts or payments.")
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
                            Heading(if (existing) "Welcome back" else "Create your account", "Choose a sample employee to preview enrollment.")
                            Panel {
                                Text("Demo identity only", fontWeight = FontWeight.Bold)
                                Text("Real employee verification and account recovery require company authentication. Do not enter a real company address or password.", style = MaterialTheme.typography.bodySmall)
                            }
                            OutlinedTextField(email, { email = it; error = "" }, label = { Text("Sample employee email") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), isError = error.isNotBlank(), supportingText = { if (error.isNotBlank()) Text(error) else Text("Select a sample account below") }, modifier = Modifier.fillMaxWidth().testTag("auth_input_email"))
                            DemoEnrollment.sampleEmails.forEach { value ->
                                OutlinedButton(onClick = { email = value; error = "" }, modifier = Modifier.fillMaxWidth().testTag("auth_demo_employee_${DemoEnrollment.resolve(value)}")) { Text(value) }
                            }
                            PrimaryAction("Continue with sample account", Modifier.testTag("auth_btn_continue"), email.isNotBlank()) {
                                val id = DemoEnrollment.resolve(email)
                                if (id == null) error = "Choose one of the listed sample accounts." else { employee = id; consent = false; stage = Stage.CONSENT.name }
                            }
                        }
                        Stage.CONSENT -> {
                            Heading("You're almost there", "Confirm your sample account before entering LEAVLY.")
                            Panel { Text(DemoEnrollment.emailFor(employee) ?: "", fontWeight = FontWeight.Bold); SmallLabel("Local demo session · not an authenticated identity") }
                            Panel { Text("Demo use", style = MaterialTheme.typography.titleMedium); Text("Balances and transactions are simulated. No real PTO, money or payroll changes occur. No personal credentials are collected.")
                                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(consent, { consent = it }, modifier = Modifier.testTag("auth_checkbox_demo_consent")); Text("I understand this is a demo.", Modifier.weight(1f)) }
                            }
                            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("auth_status_message"))
                            PrimaryAction("Enter LEAVLY", Modifier.testTag("auth_btn_enter"), consent) { val problem = onStart(employee); if (problem != null) error = problem else haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
                        }
                    }
                }
            }
        }
    }
}
