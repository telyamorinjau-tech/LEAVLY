package com.leavly.demo.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
val Ink=Color(0xFF071822)
val Mint=Color(0xFF53F4AC)
val Teal=Color(0xFF007B62)
val DeepTeal=Color(0xFF07505B)
val Violet=Color(0xFF383378)
@Composable fun Heading(title:String,subtitle:String){Column(verticalArrangement=Arrangement.spacedBy(6.dp)){Text(title,fontSize=30.sp,fontWeight=FontWeight.Bold,letterSpacing=(-1).sp);Text(subtitle,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.bodyMedium)}}
@Composable fun Panel(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit){Surface(modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp),color=MaterialTheme.colorScheme.surface){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)}}
@Composable fun BalancePanel(label:String,value:String,modifier:Modifier=Modifier,detail:String="",content:@Composable ColumnScope.()->Unit={}){Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(DeepTeal,Violet)),RoundedCornerShape(22.dp)).padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(label,color=Color(0xFFD7EEEF),fontSize=14.sp);Text(value,modifier,color=Color.White,fontWeight=FontWeight.Bold,fontSize=36.sp,letterSpacing=(-1).sp);if(detail.isNotEmpty())Text(detail,color=Mint);content()}}
@Composable fun Metric(label:String,value:String,modifier:Modifier=Modifier,valueModifier:Modifier=Modifier,alternate:Boolean=false){Column(modifier.background(Brush.linearGradient(if(alternate)listOf(Color(0xFF17395C),Violet) else listOf(Color(0xFF0B3D4C),DeepTeal)),RoundedCornerShape(18.dp)).padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){Text(label,color=Color(0xFFD7EEEF),fontSize=13.sp);Text(value,valueModifier,color=Color.White,fontWeight=FontWeight.Bold,fontSize=28.sp)}}
@Composable fun SmallLabel(text:String){Text(text,style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)}
@Composable fun PrimaryAction(text:String,modifier:Modifier=Modifier,enabled:Boolean=true,onClick:()->Unit){Button(onClick=onClick,modifier=modifier.fillMaxWidth().heightIn(min=52.dp),enabled=enabled,shape=RoundedCornerShape(28.dp)){Text(text,fontWeight=FontWeight.SemiBold)}}
