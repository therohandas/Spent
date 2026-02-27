package com.rohan.expensetracker.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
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

/**
 * Welcome screen — premium onboarding experience.
 *  Phase 0: Cinematic splash with logo, rings, and counting animation
 *  Phase 1: Feature showcase carousel with interactive slide cards
 */
@Composable
fun WelcomeScreen(
    onContinue: () -> Unit
) {
    var phase by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(3500)
        phase = 1
    }

    // Background gradient — deep space feel
    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val gradientAngle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(20000, easing = LinearEasing)),
        label = "gradient"
    )

    // Particle system
    val particles = remember {
        List(30) {
            WelcomeParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 3f + 1f,
                speed = Random.nextFloat() * 0.3f + 0.08f,
                phase = Random.nextFloat() * 360f,
                color = listOf(
                    Color(0xFF26A69A),
                    Color(0xFF4DD0E1),
                    Color(0xFF80CBC4),
                    Color(0xFF00BFA5),
                    Color(0xFF64FFDA)
                ).random()
            )
        }
    }
    val tick by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(15000, easing = LinearEasing)),
        label = "tick"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val cx = size.width / 2
                val cy = size.height / 2
                val angle = Math.toRadians(gradientAngle.toDouble())
                val dx = (cos(angle) * size.width * 0.5f).toFloat()
                val dy = (sin(angle) * size.height * 0.5f).toFloat()

                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0A0E21),
                            Color(0xFF0D1B2A),
                            Color(0xFF112240),
                            Color(0xFF0A192F)
                        ),
                        start = Offset(cx - dx, cy - dy),
                        end = Offset(cx + dx, cy + dy)
                    )
                )
            }
    ) {
        // Particle + shimmer canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Particles
            particles.forEach { p ->
                val time = tick * p.speed
                val yOff = sin(Math.toRadians((time + p.phase).toDouble())).toFloat() * 30f
                val xOff = cos(Math.toRadians((time * 0.6 + p.phase * 1.3).toDouble())).toFloat() * 15f
                val pulse = (0.4f + sin(Math.toRadians((time * 2 + p.phase).toDouble())).toFloat() * 0.4f)
                    .coerceIn(0.05f, 0.8f)

                // Glow
                drawCircle(
                    color = p.color.copy(alpha = pulse * 0.15f),
                    radius = p.size * 4f,
                    center = Offset(p.x * size.width + xOff, p.y * size.height + yOff)
                )
                // Core
                drawCircle(
                    color = p.color.copy(alpha = pulse * 0.5f),
                    radius = p.size,
                    center = Offset(p.x * size.width + xOff, p.y * size.height + yOff)
                )
            }

            // Subtle shimmer band
            val shimmerPos = ((tick * 0.1f) % 3f - 0.5f)
            val shimmerX = shimmerPos * size.width
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.015f),
                        Color.White.copy(alpha = 0.04f),
                        Color.White.copy(alpha = 0.015f),
                        Color.Transparent
                    ),
                    startX = shimmerX - 300f,
                    endX = shimmerX + 300f
                )
            )
        }

        // Phase 0: Cinematic Splash
        AnimatedVisibility(
            visible = phase == 0,
            enter = fadeIn(tween(600)),
            exit = fadeOut(tween(500)) + scaleOut(tween(500), targetScale = 0.85f)
        ) {
            SplashContent()
        }

        // Phase 1: Carousel
        AnimatedVisibility(
            visible = phase == 1,
            enter = fadeIn(tween(700, delayMillis = 100)) +
                    slideInVertically(tween(600, delayMillis = 100)) { 60 }
        ) {
            CarouselContent(onContinue = onContinue)
        }
    }
}

// ═══════════════════════════════════════════
// Phase 0: Cinematic Splash
// ═══════════════════════════════════════════
@Composable
private fun SplashContent() {
    var showLogo by remember { mutableStateOf(false) }
    var showTitle by remember { mutableStateOf(false) }
    var showTagline by remember { mutableStateOf(false) }
    var showCounter by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(400)
        showLogo = true
        delay(600)
        showTitle = true
        delay(400)
        showTagline = true
        delay(300)
        showCounter = true
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "splash")

        // === Orbital rings ===
        val ring1Rot by infiniteTransition.animateFloat(
            initialValue = 0f, targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
            label = "ring1"
        )
        val ring2Rot by infiniteTransition.animateFloat(
            initialValue = 360f, targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing)),
            label = "ring2"
        )
        val ring3Rot by infiniteTransition.animateFloat(
            initialValue = 0f, targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
            label = "ring3"
        )

        // Ring 1 — large, faint
        Canvas(
            modifier = Modifier
                .size(300.dp)
                .rotate(ring1Rot)
                .alpha(0.08f)
        ) {
            drawCircle(
                color = Color(0xFF4DD0E1),
                style = Stroke(width = 1.5f, cap = StrokeCap.Round),
                radius = size.minDimension / 2
            )
            // Orbiting dot
            val dotAngle = Math.toRadians(0.0)
            drawCircle(
                color = Color(0xFF4DD0E1),
                radius = 4f,
                center = Offset(
                    (size.width / 2 + cos(dotAngle) * size.minDimension / 2).toFloat(),
                    (size.height / 2 + sin(dotAngle) * size.minDimension / 2).toFloat()
                )
            )
        }

        // Ring 2 — medium
        Canvas(
            modifier = Modifier
                .size(240.dp)
                .rotate(ring2Rot)
                .alpha(0.06f)
        ) {
            drawCircle(
                color = Color(0xFF80CBC4),
                style = Stroke(width = 1f, cap = StrokeCap.Round),
                radius = size.minDimension / 2
            )
        }

        // Ring 3 — tight, dashed feel
        Canvas(
            modifier = Modifier
                .size(180.dp)
                .rotate(ring3Rot)
                .alpha(0.1f)
        ) {
            val radius = size.minDimension / 2
            val cx = size.width / 2
            val cy = size.height / 2
            // Draw arc segments
            for (i in 0 until 8) {
                val startAngle = i * 45f + 10f
                drawArc(
                    color = Color(0xFF00BFA5),
                    startAngle = startAngle,
                    sweepAngle = 25f,
                    useCenter = false,
                    style = Stroke(width = 2f, cap = StrokeCap.Round),
                    topLeft = Offset(cx - radius, cy - radius),
                    size = Size(radius * 2, radius * 2)
                )
            }
        }

        // === Pulsing glow ===
        val glowPulse by infiniteTransition.animateFloat(
            initialValue = 0.1f, targetValue = 0.45f,
            animationSpec = infiniteRepeatable(tween(3000, easing = EaseInOutSine), RepeatMode.Reverse),
            label = "glow"
        )
        Box(
            modifier = Modifier
                .size(320.dp)
                .alpha(glowPulse * 0.3f)
                .blur(90.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF00BFA5), Color(0xFF4DD0E1), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Logo
            AnimatedVisibility(
                visible = showLogo,
                enter = fadeIn(tween(900)) + scaleIn(
                    tween(900, easing = EaseOutBack),
                    initialScale = 0.2f
                )
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(160.dp)
                ) {
                    // Radial blend for logo edges
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF1A3040).copy(alpha = 0.8f),
                                        Color(0xFF0D1B2A).copy(alpha = 0.3f),
                                        Color.Transparent
                                    ),
                                    radius = 260f
                                ),
                                shape = CircleShape
                            )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.wallet_logo),
                        contentDescription = "Spent",
                        modifier = Modifier.size(120.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // "Spent" title
            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(tween(700)) + slideInVertically(tween(600, easing = EaseOutCubic)) { 30 }
            ) {
                Text(
                    text = "Spent",
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 4.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tagline
            AnimatedVisibility(
                visible = showTagline,
                enter = fadeIn(tween(600)) + slideInVertically(tween(500)) { 15 }
            ) {
                Text(
                    text = "Track smarter. Spend wiser.",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Light,
                    color = Color(0xFF4DD0E1).copy(alpha = 0.7f),
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Animated counter — shows savings mock
            AnimatedVisibility(
                visible = showCounter,
                enter = fadeIn(tween(500)) + scaleIn(tween(500), initialScale = 0.8f)
            ) {
                AnimatedSavingsCounter()
            }
        }
    }
}

@Composable
private fun AnimatedSavingsCounter() {
    var currentValue by remember { mutableIntStateOf(0) }
    val targetValue = 12450

    LaunchedEffect(Unit) {
        val steps = 40
        val stepDelay = 1500L / steps
        val increment = targetValue / steps
        for (i in 1..steps) {
            delay(stepDelay)
            currentValue = (increment * i).coerceAtMost(targetValue)
        }
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "₹",
                fontSize = 18.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFF64FFDA).copy(alpha = 0.6f)
            )
            Text(
                text = String.format("%,d", currentValue),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.9f),
                letterSpacing = 1.sp
            )
            Text(
                text = "saved",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.35f)
            )
        }
    }
}

// ═══════════════════════════════════════════
// Phase 1: Feature Carousel
// ═══════════════════════════════════════════
private data class FeatureSlide(
    val emoji: String,
    val icon: ImageVector,
    val title: String,
    val description: String,
    val accentColor: Color,
    val glowColor: Color,
    val mockBadge: String
)

private val slides = listOf(
    FeatureSlide(
        emoji = "💸",
        icon = Icons.Default.ReceiptLong,
        title = "Track Every Rupee",
        description = "Log expenses in seconds with smart categories, quick-add shortcuts, and barcode scanning.",
        accentColor = Color(0xFF26A69A),
        glowColor = Color(0xFF00897B),
        mockBadge = "12 categories"
    ),
    FeatureSlide(
        emoji = "📊",
        icon = Icons.Default.Insights,
        title = "Smart Analytics",
        description = "See where your money flows with beautiful charts, trends, and spending breakdowns.",
        accentColor = Color(0xFF5C6BC0),
        glowColor = Color(0xFF3F51B5),
        mockBadge = "Live charts"
    ),
    FeatureSlide(
        emoji = "🎯",
        icon = Icons.Default.AccountBalanceWallet,
        title = "Budget Control",
        description = "Set spending limits, receive alerts, and stay on top of your financial goals.",
        accentColor = Color(0xFFEF5350),
        glowColor = Color(0xFFC62828),
        mockBadge = "Smart alerts"
    ),
    FeatureSlide(
        emoji = "🎨",
        icon = Icons.Default.Palette,
        title = "Make It Yours",
        description = "Pick from curated themes, textures, fonts, and corner styles. Your app, your look.",
        accentColor = Color(0xFFFF7043),
        glowColor = Color(0xFFE64A19),
        mockBadge = "15+ themes"
    )
)

@Composable
private fun CarouselContent(onContinue: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { slides.size })
    var showButton by remember { mutableStateOf(false) }
    var showHeader by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(200)
        showHeader = true
        delay(1500)
        showButton = true
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage == slides.lastIndex) {
            delay(400)
            showButton = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(top = 28.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header — logo + name
        AnimatedVisibility(
            visible = showHeader,
            enter = fadeIn(tween(500)) + slideInVertically(tween(400)) { -20 }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.wallet_logo),
                    contentDescription = "Spent",
                    modifier = Modifier.size(26.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Spent",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.5f),
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Feature pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            FeatureSlideCard(slide = slides[page], pageIndex = page)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Page indicator dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            slides.forEachIndexed { index, slide ->
                val isActive = pagerState.currentPage == index
                val width by animateDpAsState(
                    targetValue = if (isActive) 32.dp else 8.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "dot"
                )
                val dotColor by animateColorAsState(
                    targetValue = if (isActive) slide.accentColor else Color.White.copy(alpha = 0.12f),
                    label = "dotColor"
                )
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Get Started button — with glow
        AnimatedVisibility(
            visible = showButton,
            enter = fadeIn(tween(500)) + slideInVertically(tween(400)) { 40 }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
            ) {
                // Button glow
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .alpha(0.3f)
                        .blur(20.dp)
                        .background(
                            Color(0xFF26A69A),
                            RoundedCornerShape(20.dp)
                        )
                )

                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF26A69A)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 12.dp,
                        pressedElevation = 4.dp
                    )
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Skip text
        AnimatedVisibility(
            visible = showButton,
            enter = fadeIn(tween(400, delayMillis = 200))
        ) {
            TextButton(onClick = onContinue) {
                Text(
                    text = "Skip for now",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@Composable
private fun FeatureSlideCard(slide: FeatureSlide, pageIndex: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "slide$pageIndex")

    // Floating animation for emoji
    val floatY by infiniteTransition.animateFloat(
        initialValue = -6f, targetValue = 6f,
        animationSpec = infiniteRepeatable(
            tween(2800 + pageIndex * 200, easing = EaseInOutSine),
            RepeatMode.Reverse
        ),
        label = "float"
    )

    // Rotate for icon
    val iconRotate by infiniteTransition.animateFloat(
        initialValue = -5f, targetValue = 5f,
        animationSpec = infiniteRepeatable(
            tween(4000, easing = EaseInOutSine),
            RepeatMode.Reverse
        ),
        label = "iconRotate"
    )

    // Staggered entrance
    var showEmoji by remember { mutableStateOf(false) }
    var showTitle by remember { mutableStateOf(false) }
    var showDesc by remember { mutableStateOf(false) }
    var showBadge by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(200)
        showEmoji = true
        delay(250)
        showTitle = true
        delay(200)
        showDesc = true
        delay(200)
        showBadge = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // === Emoji hero with layered glow ===
        AnimatedVisibility(
            visible = showEmoji,
            enter = fadeIn(tween(600)) + scaleIn(tween(600, easing = EaseOutBack), initialScale = 0.4f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.offset(y = floatY.dp)
            ) {
                // Outer glow ring
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .alpha(0.06f)
                        .blur(50.dp)
                        .background(slide.glowColor, CircleShape)
                )

                // Middle ring
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .border(
                            1.dp,
                            slide.accentColor.copy(alpha = 0.12f),
                            CircleShape
                        )
                )

                // Inner circle with emoji
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    slide.accentColor.copy(alpha = 0.15f),
                                    slide.accentColor.copy(alpha = 0.05f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = slide.emoji,
                        fontSize = 52.sp
                    )
                }

                // Small orbiting icon
                Box(
                    modifier = Modifier
                        .offset(x = 55.dp, y = (-40).dp)
                        .rotate(iconRotate)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(slide.accentColor.copy(alpha = 0.15f))
                        .border(1.dp, slide.accentColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = slide.icon,
                        contentDescription = null,
                        tint = slide.accentColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Title
        AnimatedVisibility(
            visible = showTitle,
            enter = fadeIn(tween(500)) + slideInVertically(tween(400)) { 20 }
        ) {
            Text(
                text = slide.title,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        AnimatedVisibility(
            visible = showDesc,
            enter = fadeIn(tween(400)) + slideInVertically(tween(350)) { 15 }
        ) {
            Text(
                text = slide.description,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.45f),
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Feature badge — glassmorphism chip
        AnimatedVisibility(
            visible = showBadge,
            enter = fadeIn(tween(400)) + scaleIn(tween(400), initialScale = 0.8f)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(slide.accentColor.copy(alpha = 0.1f))
                    .border(1.dp, slide.accentColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = slide.accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = slide.mockBadge,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = slide.accentColor,
                        letterSpacing = 0.3.sp
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────
// Data
// ─────────────────────────────────────────
private data class WelcomeParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val phase: Float,
    val color: Color
)
