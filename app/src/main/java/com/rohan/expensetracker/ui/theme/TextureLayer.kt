package com.rohan.expensetracker.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.rohan.expensetracker.data.preferences.TextureType
import kotlin.random.Random

/**
 * A themed background that renders the layer stack:
 * base background → gradient (optional) → texture overlay (optional) → children
 *
 * Reads the current ThemeConfig from CompositionLocal to determine
 * which layers to render and at what intensity.
 */
@Composable
fun ThemedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val config = LocalThemeConfig.current
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // Layer 1: Gradient wash
        if (config.enableGradient) {
            GradientLayer(
                baseColor = bgColor,
                accentColor = Color(config.primaryAccent),
                intensity = config.textureIntensity
            )
        }

        // Layer 2: Texture overlay
        if (config.textureType != TextureType.NONE) {
            TextureOverlay(
                type = config.textureType,
                intensity = config.textureIntensity,
                tint = bgColor
            )
        }

        // Layer 3: Glass effect (frosted overlay)
        if (config.enableGlass) {
            GlassOverlay(
                intensity = config.textureIntensity,
                tint = bgColor
            )
        }

        // Layer 4: UI content
        content()
    }
}

/**
 * Subtle gradient wash overlay using accent color.
 */
@Composable
private fun GradientLayer(
    baseColor: Color,
    accentColor: Color,
    intensity: Float
) {
    val alpha = (intensity * 0.4f).coerceIn(0f, 0.15f)
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = alpha),
                    baseColor.copy(alpha = 0f),
                    accentColor.copy(alpha = alpha * 0.5f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )
    }
}

/**
 * Texture overlay composable. Renders subtle visual texture above
 * the base background. Low opacity, non-distracting, tintable.
 */
@Composable
private fun TextureOverlay(
    type: TextureType,
    intensity: Float,
    tint: Color
) {
    when (type) {
        TextureType.NOISE -> NoiseTexture(intensity, tint)
        TextureType.MATTE -> MatteTexture(intensity, tint)
        TextureType.GRADIENT -> GradientTexture(intensity, tint)
        TextureType.FROSTED -> FrostedTexture(intensity, tint)
        TextureType.TRANSLUCENT -> TranslucentTexture(intensity, tint)
        TextureType.NONE -> { /* no-op */ }
    }
}

/**
 * Soft noise / grain texture.
 */
@Composable
private fun NoiseTexture(intensity: Float, tint: Color) {
    val alpha = (intensity * 0.5f).coerceIn(0.02f, 0.12f)
    val isLight = ContrastEngine.isLightColor(tint)
    val dotColor = if (isLight) Color.Black.copy(alpha = alpha)
    else Color.White.copy(alpha = alpha)

    // Pre-generate random positions for noise dots
    val dots = remember {
        List(300) {
            Triple(
                Random.nextFloat(),
                Random.nextFloat(),
                Random.nextFloat() * 1.5f + 0.5f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        dots.forEach { (x, y, r) ->
            drawCircle(
                color = dotColor,
                radius = r,
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

/**
 * Matte texture: subtle radial gradient for a soft vignette effect.
 */
@Composable
private fun MatteTexture(intensity: Float, tint: Color) {
    val alpha = (intensity * 0.3f).coerceIn(0.02f, 0.08f)
    val isLight = ContrastEngine.isLightColor(tint)
    val overlayColor = if (isLight) Color.Black.copy(alpha = alpha)
    else Color.White.copy(alpha = alpha)

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    overlayColor
                ),
                center = Offset(size.width / 2, size.height / 2),
                radius = size.maxDimension * 0.8f
            )
        )
    }
}

/**
 * Gradient wash texture: diagonal multi-stop gradient.
 */
@Composable
private fun GradientTexture(intensity: Float, tint: Color) {
    val alpha = (intensity * 0.35f).coerceIn(0.02f, 0.10f)
    val isLight = ContrastEngine.isLightColor(tint)
    val overlayColor = if (isLight) Color.Black else Color.White

    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    overlayColor.copy(alpha = alpha * 0.3f),
                    Color.Transparent,
                    overlayColor.copy(alpha = alpha)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height * 0.7f)
            )
        )
    }
}

/**
 * Frosted glass effect: layered semi-transparent overlay.
 */
@Composable
private fun FrostedTexture(intensity: Float, tint: Color) {
    val alpha = (intensity * 0.25f).coerceIn(0.02f, 0.08f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tint.copy(alpha = alpha))
    )
}

/**
 * Translucent overlay: very subtle solid color wash.
 */
@Composable
private fun TranslucentTexture(intensity: Float, tint: Color) {
    val alpha = (intensity * 0.2f).coerceIn(0.01f, 0.06f)
    val isLight = ContrastEngine.isLightColor(tint)
    val overlayColor = if (isLight) Color.Black.copy(alpha = alpha)
    else Color.White.copy(alpha = alpha)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(overlayColor)
    )
}

/**
 * Glass overlay effect for the glass flag.
 */
@Composable
private fun GlassOverlay(intensity: Float, tint: Color) {
    val alpha = (intensity * 0.15f).coerceIn(0.01f, 0.05f)
    val isLight = ContrastEngine.isLightColor(tint)
    val glassColor = if (isLight) Color.White.copy(alpha = alpha)
    else Color.White.copy(alpha = alpha * 0.5f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Top highlight strip (glass reflection)
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    glassColor,
                    Color.Transparent
                ),
                startY = 0f,
                endY = size.height * 0.3f
            )
        )
    }
}
