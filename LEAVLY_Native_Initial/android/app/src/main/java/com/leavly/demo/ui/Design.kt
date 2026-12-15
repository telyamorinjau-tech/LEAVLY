package com.leavly.demo.ui
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leavly.demo.core.money
import kotlin.math.roundToLong
val Ink=Color(0xFF071822)
val Mint=Color(0xFF53F4AC)
val Teal=Color(0xFF007B62)
val DeepTeal=Color(0xFF07505B)
val Violet=Color(0xFF383378)
private val Pale=Color(0xFFD7EEEF)
@Composable fun Heading(title:String,subtitle:String){Column(verticalArrangement=Arrangement.spacedBy(8.dp)){Text(title,style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.ExtraBold,letterSpacing=(-1).sp);Text(subtitle,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodyMedium)}}
@Composable fun Panel(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit){Surface(modifier.fillMaxWidth(),shape=RoundedCornerShape(26.dp),color=MaterialTheme.colorScheme.surface){Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp),content=content)}}
// The exchange state remains authoritative. Animation is presentation-only, in whole hours/cents.
@Composable fun AnimatedAmount(amount:Long, currency:Boolean):String {
    val animated by animateFloatAsState(amount.toFloat(), animationSpec=tween(420), label="balance")
    val shown=if (animated == amount.toFloat()) amount else animated.roundToLong()
    return if(currency) money(shown) else "$shown h"
}
@Composable fun BalancePanel(label:String,value:String,modifier:Modifier=Modifier,detail:String="",content:@Composable ColumnScope.()->Unit={}){Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF075A52),Color(0xFF18434D),Violet)),RoundedCornerShape(32.dp)).padding(24.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text(label,color=Pale,style=MaterialTheme.typography.labelLarge);Text(value,modifier,color=Color.White,fontWeight=FontWeight.ExtraBold,style=MaterialTheme.typography.displaySmall,letterSpacing=(-1.5).sp);if(detail.isNotEmpty())Text(detail,color=Mint,style=MaterialTheme.typography.bodyMedium);content()}}
@Composable fun Metric(label:String,value:String,modifier:Modifier=Modifier,valueModifier:Modifier=Modifier,alternate:Boolean=false){Column(modifier.background(Brush.linearGradient(if(alternate)listOf(Color(0xFF35476B),Violet) else listOf(Color(0xFF116C60),DeepTeal)),RoundedCornerShape(26.dp)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text(label,color=Pale,style=MaterialTheme.typography.labelMedium);Text(value,valueModifier,color=Color.White,fontWeight=FontWeight.ExtraBold,style=MaterialTheme.typography.headlineMedium)}}
@Composable fun SmallLabel(text:String){Text(text,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)}
@Composable fun PrimaryAction(text:String,modifier:Modifier=Modifier,enabled:Boolean=true,onClick:()->Unit){val interaction=remember{MutableInteractionSource()};val pressed by interaction.collectIsPressedAsState();val corner by animateDpAsState(if(pressed)12.dp else 28.dp,label="expressive-button");Button(onClick=onClick,modifier=modifier.fillMaxWidth().heightIn(min=56.dp),enabled=enabled,shape=RoundedCornerShape(corner),interactionSource=interaction){Text(text,fontWeight=FontWeight.SemiBold)}}
