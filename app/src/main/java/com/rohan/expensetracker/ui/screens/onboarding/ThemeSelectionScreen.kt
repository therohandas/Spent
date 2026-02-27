package com.rohan.expensetracker.ui.screens.onboarding

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rohan.expensetracker.data.preferences.ThemeConfig
import com.rohan.expensetracker.data.preferences.ThemePresets
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

data class Sparkle(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val phase: Float,
    val color: Color
)

@Composable
fun ThemeSelectionScreen(
    onThemeSelected: () -> Unit,
    viewModel: ThemeSelectionViewModel = hiltViewModel()
) {
    var selectedPreset by remember { mutableStateOf<ThemeConfig?>(null) }

    // Staggered animation triggers
    var showWelcome by remember { mutableStateOf(false) }
    var showTitle by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }
    var showCards by remember { mutableStateOf(false) }
    var showButton by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        showWelcome = true
        delay(250)
        showTitle = true
        delay(250)
        showSubtitle = true
        delay(300)
        showCards = true
        delay(400)
        showButton = true
    }

    // Sparkle particles
    val presetColors = remember {
        ThemePresets.all.map { Color(it.primaryAccent) }
    }
    val sparkles = remember {
        List(20) {
            Sparkle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                size = Random.nextFloat() * 3f + 1.5f,
                speed = Random.nextFloat() * 0.2f + 0.05f,
                phase = Random.nextFloat() * 360f,
                color = presetColors.random()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "onboarding")

    val gradientShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradientShift"
    )

    val sparkleTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkleTime"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0D0D1A),
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(
                        1000f * kotlin.math.cos(Math.toRadians(gradientShift.toDouble())).toFloat(),
                        1000f * kotlin.math.sin(Math.toRadians(gradientShift.toDouble())).toFloat()
                    )
                )
            )
    ) {
        // Sparkle layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            sparkles.forEach { sparkle ->
                val alpha = (sin(Math.toRadians((sparkleTime + sparkle.phase).toDouble())) * 0.5 + 0.5).toFloat()
                drawCircle(
                    color = sparkle.color.copy(alpha = alpha * 0.6f),
                    radius = sparkle.size,
                    center = Offset(sparkle.x * size.width, sparkle.y * size.height)
                )
            }
        }

        // Main content column (scrollable area)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp)
                .padding(top = 48.dp, bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Welcome
            AnimatedVisibility(
                visible = showWelcome,
                enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { -30 }
            ) {
                Text(
                    text = "Welcome to",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.6f),
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Title
            AnimatedVisibility(
                visible = showTitle,
                enter = fadeIn(tween(500)) + scaleIn(tween(500), initialScale = 0.8f)
            ) {
                Text(
                    text = "Spent",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            AnimatedVisibility(
                visible = showSubtitle,
                enter = fadeIn(tween(400))
            ) {
                Text(
                    text = "Choose your palette",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Preset palette grid
            AnimatedVisibility(
                visible = showCards,
                enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { 50 }
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    itemsIndexed(ThemePresets.all) { index, preset ->
                        // Stagger each card
                        var cardVisible by remember { mutableStateOf(false) }
                        LaunchedEffect(showCards) {
                            if (showCards) {
                                delay(index * 80L)
                                cardVisible = true
                            }
                        }

                        AnimatedVisibility(
                            visible = cardVisible,
                            enter = fadeIn(tween(300)) + scaleIn(tween(300), initialScale = 0.9f)
                        ) {
                            PresetPaletteCard(
                                preset = preset,
                                isSelected = selectedPreset == preset,
                                onClick = { selectedPreset = preset }
                            )
                        }
                    }
                }
            }
        }

        // Continue button — pinned to bottom, always visible
        AnimatedVisibility(
            visible = showButton,
            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { 30 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            val glowColor = selectedPreset?.let { Color(it.primaryAccent) } ?: Color.Gray
            val buttonAlpha by animateFloatAsState(
                targetValue = if (selectedPreset != null) 1f else 0.4f,
                label = "buttonAlpha"
            )

            Button(
                onClick = {
                    selectedPreset?.let { preset ->
                        viewModel.selectThemeConfig(preset)
                        onThemeSelected()
                    }
                },
                enabled = selectedPreset != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .alpha(buttonAlpha)
                    .shadow(
                        elevation = if (selectedPreset != null) 12.dp else 0.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = glowColor,
                        spotColor = glowColor
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = selectedPreset?.let { Color(it.primaryAccent) }
                        ?: Color.Gray,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = if (selectedPreset != null) "Continue with ${selectedPreset?.name}" else "Select a palette",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * A card that shows a mini-preview of a palette preset:
 * background strip + accent dot + name.
 */
@Composable
private fun PresetPaletteCard(
    preset: ThemeConfig,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accentColor = Color(preset.primaryAccent)
    val bgColor = Color(preset.backgroundBase)
    val surfaceColor = Color(preset.surfaceBase)
    val textColor = Color(preset.textPrimary)

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.03f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "cardScale"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) accentColor else Color.White.copy(alpha = 0.1f),
        label = "border"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E2E)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mini preview: bg + surface + accent strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Surface card mock
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(surfaceColor)
                    )
                    // Accent strip
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(accentColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Name + mode badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }

                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = Color.White.copy(alpha = if (isSelected) 1f else 0.7f),
                    maxLines = 1
                )
            }

            // Dark/Light badge
            Text(
                text = if (preset.isDarkPalette) "Dark" else "Light",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 10.sp
            )
        }
    }
}
