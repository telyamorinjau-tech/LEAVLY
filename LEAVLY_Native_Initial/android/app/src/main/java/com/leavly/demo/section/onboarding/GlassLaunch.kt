package com.leavly.demo.section.onboarding

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leavly.demo.R
import kotlinx.coroutines.delay

private val Night = Color(0xFF061526)
private val Emerald = Color(0xFF37F5B3)
private val Aqua = Color(0xFF91FFE6)
private val Amethyst = Color(0xFFA578FF)

/** Native, layered glass-inspired launch scene. No external bitmap or network dependency. */
@Composable fun LaunchAnimation(onFinished: () -> Unit) {
    val motion = remember { Animatable(0f) }
    val finish by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        // Compose's animation clock honors the system animator-duration scale.
        motion.animateTo(1f, tween(durationMillis = 1450, easing = FastOutSlowInEasing))
        delay(120)
        finish()
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF10223C), Night, Color(0xFF080E22))))
            .testTag("launch_splash"),
        contentAlignment = Alignment.Center
    ) {
        val tileSize = minOf(178.dp, maxWidth * .43f, maxHeight * .36f)
        // Soft luminous backdrop. On Android 12+ this layer additionally uses GPU blur;
        // older devices keep the smoothly feathered radial gradients.
        Canvas(Modifier.matchParentSize().then(if (Build.VERSION.SDK_INT >= 31) Modifier.blur(22.dp) else Modifier)) {
            val p = motion.value
            val w = size.width
            val h = size.height
            val span = maxOf(w,h)
            fun glow(at: Offset, r: Float, color: Color) {
                drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = .22f), Color.Transparent), center = at, radius = r), radius = r, center = at)
            }
            glow(Offset(-w*.10f, h*(.12f+.05f*p)), span*.50f, Emerald.copy(alpha=.66f))
            glow(Offset(w*1.05f, h*(.78f-.04f*p)), span*.48f, Amethyst.copy(alpha=.60f))
            glow(Offset(w*.86f, h*.98f), span*.34f, Aqua.copy(alpha=.36f))
            glow(Offset(w*.48f, h*.41f), span*.22f, Emerald.copy(alpha=.14f))
        }
        // Oversized translucent curved ribbons, with bright specular edges and a moving reflection.
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val p = motion.value
            fun ribbon(y: Float, angle: Float, accent: Color, edge: Color) {
                val left = -w*.36f
                val top = y-h*.16f
                val width = w*1.72f
                val height = h*.32f
                val corner = CornerRadius(minOf(width,height)*.47f)
                val start = Offset(left,top)
                val end = Offset(left+width,top+height)
                rotate(angle, pivot = Offset(w*.5f,y)) {
                    drawRoundRect(Brush.linearGradient(listOf(Color.White.copy(alpha=.20f),accent.copy(alpha=.13f),Color(0xFF09162B).copy(alpha=.53f),accent.copy(alpha=.26f)), start = start, end = end), topLeft = start, size = Size(width,height), cornerRadius = corner)
                    drawRoundRect(Brush.linearGradient(listOf(edge.copy(alpha=.78f),Color.White.copy(alpha=.12f),accent.copy(alpha=.48f),edge.copy(alpha=.72f)), start = start, end = end), topLeft = start, size = Size(width,height), cornerRadius = corner, style = Stroke(width = 1.2.dp.toPx()))
                    val shineX = left + width*(.18f+.64f*p)
                    drawRoundRect(Brush.linearGradient(listOf(Color.Transparent,Color.White.copy(alpha=.18f),Color.Transparent),start=Offset(shineX-width*.13f,top),end=Offset(shineX+width*.13f,top+height)), topLeft=start,size=Size(width,height),cornerRadius=corner)
                }
            }
            ribbon(h*(.03f+.035f*p), -24f, Emerald, Aqua)
            ribbon(h*(.91f-.032f*p), -25f, Amethyst, Color(0xFFD7BAFF))
            ribbon(h*1.13f, -42f, Emerald, Aqua)
        }
        Column(
            Modifier.systemBarsPadding().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val shape = RoundedCornerShape(tileSize * .29f)
            Box(
                Modifier.size(tileSize).graphicsLayer {
                    val p = motion.value
                    alpha = .12f + .88f*p
                    scaleX = .84f + .16f*p
                    scaleY = scaleX
                    translationY = (1f-p)*12.dp.toPx()
                }.clip(shape)
                    .background(Brush.linearGradient(listOf(Color.White.copy(alpha=.19f),Color(0xFF103747).copy(alpha=.64f),Color(0xFF131934).copy(alpha=.78f))))
                    .border(1.2.dp,Brush.linearGradient(listOf(Aqua.copy(alpha=.88f),Color.White.copy(alpha=.18f),Amethyst.copy(alpha=.76f))),shape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(Brush.radialGradient(listOf(Emerald.copy(alpha=.28f),Color.Transparent),center=Offset(size.width*.43f,size.height*.43f),radius=size.minDimension*.48f),radius=size.minDimension*.48f,center=Offset(size.width*.43f,size.height*.43f))
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha=.16f),Color.Transparent),startY=0f,endY=size.height*.55f),size=Size(size.width,size.height*.55f),cornerRadius=CornerRadius(size.width*.28f))
                }
                Image(painterResource(R.drawable.leavly_logo),contentDescription=null,modifier=Modifier.fillMaxSize(.85f))
            }
            Row(verticalAlignment = Alignment.CenterVertically,modifier=Modifier.graphicsLayer { alpha=motion.value }) {
                Text("leavly",color=Color(0xFFF6FFF9),fontWeight=FontWeight.ExtraBold,fontSize=48.sp,letterSpacing=(-2).sp)
                Text(".",color=Emerald,fontWeight=FontWeight.ExtraBold,fontSize=48.sp,letterSpacing=(-2).sp)
            }
            Text("TIME HAS VALUE",color=Color(0xFFC2D8E6),fontSize=10.sp,letterSpacing=3.sp,fontWeight=FontWeight.Medium,modifier=Modifier.graphicsLayer { alpha=motion.value })
            Canvas(Modifier.padding(top=4.dp).width(66.dp).height(3.dp)) {
                val r=CornerRadius(size.height/2f)
                drawRoundRect(Color.White.copy(alpha=.16f),cornerRadius=r)
                drawRoundRect(Brush.horizontalGradient(listOf(Amethyst,Emerald)),size=Size(size.width*motion.value,size.height),cornerRadius=r)
            }
        }
    }
}
