package com.rohan.expensetracker.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rohan.expensetracker.R
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class Particle(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val alpha: Float,
    val color: Color,
    val phase: Float
)

@Composable
fun SplashAnimationScreen(
    onAnimationComplete: () -> Unit
) {
    // Generate particles once
    val particles = remember {
        List(25) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                radius = Random.nextFloat() * 4f + 2f,
                speed = Random.nextFloat() * 0.3f + 0.1f,
                alpha = Random.nextFloat() * 0.5f + 0.2f,
                color = listOf(
                    Color(0xFF42A5F5),
                    Color(0xFF26C6DA),
                    Color(0xFF66BB6A),
                    Color(0xFFFFAB40),
                    Color(0xFFBA68C8)
                ).random(),
                phase = Random.nextFloat() * 360f
            )
        }
    }

    // Animation timeline
    var animationStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animationStarted = true
        delay(2800L)
        onAnimationComplete()
    }

    // Logo scale: spring bounce in
    val logoScale by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    // Logo pulse after appearing
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val logoPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoPulse"
    )

    // Ring expansion
    val ringScale by animateFloatAsState(
        targetValue = if (animationStarted) 3.5f else 0f,
        animationSpec = tween(2000, easing = EaseOutCubic),
        label = "ringScale"
    )
    val ringAlpha by animateFloatAsState(
        targetValue = if (animationStarted) 0f else 0.6f,
        animationSpec = tween(2000, easing = LinearEasing),
        label = "ringAlpha"
    )

    // Title fade in (delayed)
    val titleAlpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(800, delayMillis = 500, easing = EaseOutCubic),
        label = "titleAlpha"
    )
    val titleOffset by animateFloatAsState(
        targetValue = if (animationStarted) 0f else 30f,
        animationSpec = tween(800, delayMillis = 500, easing = EaseOutCubic),
        label = "titleOffset"
    )

    // Subtitle fade in (more delayed)
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(800, delayMillis = 900, easing = EaseOutCubic),
        label = "subtitleAlpha"
    )
    val subtitleOffset by animateFloatAsState(
        targetValue = if (animationStarted) 0f else 20f,
        animationSpec = tween(800, delayMillis = 900, easing = EaseOutCubic),
        label = "subtitleOffset"
    )

    // Particle time
    val particleTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing)
        ),
        label = "particleTime"
    )

    // Shimmer across background
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing)
        ),
        label = "shimmer"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A1929),
                        Color(0xFF0D2137),
                        Color(0xFF0F3460),
                        Color(0xFF16213E)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Floating particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                val time = particleTime * p.speed
                val px = p.x * size.width + sin((time + p.phase) * 0.02f) * 40f
                val py = (p.y * size.height - time * 0.5f).mod(size.height)
                val glowAlpha = p.alpha * (0.5f + 0.5f * sin(time * 0.05f + p.phase))

                // Outer glow
                drawCircle(
                    color = p.color.copy(alpha = glowAlpha * 0.3f),
                    radius = p.radius * 3f,
                    center = Offset(px, py)
                )
                // Core
                drawCircle(
                    color = p.color.copy(alpha = glowAlpha),
                    radius = p.radius,
                    center = Offset(px, py)
                )
            }

            // Shimmer band
            val shimmerX = shimmerOffset * size.width
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.03f),
                        Color.White.copy(alpha = 0.06f),
                        Color.White.copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    startX = shimmerX - 200f,
                    endX = shimmerX + 200f
                )
            )
        }

        // Ring glow behind logo
        Canvas(
            modifier = Modifier
                .size(120.dp)
                .scale(ringScale)
                .alpha(ringAlpha)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF42A5F5).copy(alpha = 0.4f),
                        Color(0xFF26C6DA).copy(alpha = 0.2f),
                        Color.Transparent
                    )
                ),
                radius = size.minDimension / 2
            )
        }

        // Center content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Extended logo image (wallet + "Spent" text)
            Image(
                painter = painterResource(id = R.drawable.wallet_logo),
                contentDescription = "Spent",
                modifier = Modifier
                    .width(280.dp)
                    .scale(logoScale * logoPulse)
                    .alpha(titleAlpha),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tagline
            Text(
                text = "Track smarter. Spend wiser.",
                fontSize = 16.sp,
                fontWeight = FontWeight.Light,
                color = Color.White.copy(alpha = 0.6f),
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(subtitleAlpha)
                    .offset(y = subtitleOffset.dp)
            )
        }

        // Bottom dots loading indicator
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(3) { index ->
                val dotAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(600, delayMillis = index * 200),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "dot$index"
                )
                Canvas(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(dotAlpha * titleAlpha)
                ) {
                    drawCircle(
                        color = Color(0xFF42A5F5),
                        radius = size.minDimension / 2
                    )
                }
            }
        }
    }
}

// Extension to handle modular float
private fun Float.mod(other: Float): Float {
    val result = this % other
    return if (result < 0) result + other else result
}
