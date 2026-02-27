package com.rohan.expensetracker.ui.theme

import androidx.compose.ui.graphics.Color
import com.rohan.expensetracker.data.preferences.AccentColor
import com.rohan.expensetracker.data.preferences.ThemeConfig
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

// ===== CONTRAST ENGINE =====

/**
 * Theme engine that generates a full Material 3 color scheme from a compact
 * ThemeConfig. Includes automatic contrast correction for accessibility.
 */
object ContrastEngine {

    /** Minimum WCAG AA contrast ratio for normal text */
    private const val MIN_CONTRAST_RATIO = 4.5f
    /** Minimum contrast ratio for large text / icons */
    private const val MIN_CONTRAST_RATIO_LARGE = 3.0f

    /**
     * Build a generated color scheme from a ThemeConfig.
     */
    fun generateScheme(config: ThemeConfig): GeneratedScheme {
        val primary = Color(config.primaryAccent)
        val background = Color(config.backgroundBase)
        val surface = Color(config.surfaceBase)
        val surfaceVariant = Color(config.surfaceVariant)
        val textPrimary = Color(config.textPrimary)
        val textSecondary = Color(config.textSecondary)

        val isDark = config.isDarkPalette
        val hsl = colorToHsl(primary)
        val hue = hsl[0]
        val sat = hsl[1]

        // Derived colors
        val primaryContainer = if (isDark) {
            hslToColor(hue, min(sat, 0.5f), 0.20f)
        } else {
            hslToColor(hue, min(sat, 0.6f), 0.85f)
        }
        val secondary = hslToColor((hue + 30f) % 360f, sat * 0.6f, if (isDark) 0.60f else 0.50f)
        val secondaryContainer = if (isDark) {
            hslToColor((hue + 30f) % 360f, sat * 0.3f, 0.20f)
        } else {
            hslToColor((hue + 30f) % 360f, sat * 0.4f, 0.85f)
        }
        val tertiary = hslToColor((hue + 180f) % 360f, sat * 0.4f, if (isDark) 0.65f else 0.50f)
        val tertiaryContainer = if (isDark) {
            hslToColor((hue + 180f) % 360f, sat * 0.2f, 0.20f)
        } else {
            hslToColor((hue + 180f) % 360f, sat * 0.3f, 0.85f)
        }

        // Outline
        val outline = if (isDark) {
            hslToColor(hue, sat * 0.10f, 0.35f)
        } else {
            hslToColor(hue, sat * 0.08f, 0.70f)
        }
        val outlineVariant = if (isDark) {
            hslToColor(hue, sat * 0.08f, 0.25f)
        } else {
            hslToColor(hue, sat * 0.06f, 0.80f)
        }

        // Error colors
        val error = if (isDark) CommonColors.ErrorDark else CommonColors.Error
        val errorContainer = if (isDark) Color(0xFF93000A) else Color(0xFFFCDAD6)

        // Auto-correct text for readability
        val onPrimary = ensureContrast(
            if (isDark) Color.Black else Color.White, primary
        )
        val onBackground = ensureContrast(textPrimary, background)
        val onSurface = ensureContrast(textPrimary, surface)
        val onSurfaceVariant = ensureContrast(textSecondary, surfaceVariant)
        val onPrimaryContainer = ensureContrast(
            if (isDark) hslToColor(hue, min(sat, 0.5f), 0.85f) 
            else hslToColor(hue, min(sat, 0.7f), 0.15f),
            primaryContainer
        )
        val onSecondary = ensureContrast(
            if (isDark) Color.Black else Color.White, secondary
        )
        val onTertiary = ensureContrast(
            if (isDark) Color.Black else Color.White, tertiary
        )
        val onError = ensureContrast(Color.White, error)

        // Inverse colors for snackbars etc
        val inverseSurface = if (isDark) Color(0xFFE2E2E6) else Color(0xFF2F3033)
        val inverseOnSurface = if (isDark) Color(0xFF2F3033) else Color(0xFFE2E2E6)
        val inversePrimary = if (isDark) {
            hslToColor(hue, min(sat, 0.7f), 0.35f)
        } else {
            hslToColor(hue, min(sat, 0.7f), 0.75f)
        }

        return GeneratedScheme(
            primary = ensureAccentOnSurface(primary, background),
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = ensureContrast(
                if (isDark) hslToColor((hue+30f)%360f, sat*0.4f, 0.85f)
                else hslToColor((hue+30f)%360f, sat*0.5f, 0.15f),
                secondaryContainer
            ),
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = ensureContrast(
                if (isDark) hslToColor((hue+180f)%360f, sat*0.3f, 0.85f)
                else hslToColor((hue+180f)%360f, sat*0.4f, 0.15f),
                tertiaryContainer
            ),
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant,
            error = error,
            onError = onError,
            errorContainer = errorContainer,
            onErrorContainer = ensureContrast(
                if (isDark) Color(0xFFFFDAD6) else Color(0xFF410002),
                errorContainer
            ),
            inverseSurface = inverseSurface,
            inverseOnSurface = inverseOnSurface,
            inversePrimary = inversePrimary,
            surfaceTint = primary,
            isDark = isDark
        )
    }

    // ===== Contrast helpers =====

    /**
     * Ensure foreground has at least [MIN_CONTRAST_RATIO] contrast against background.
     * If not, nudge the foreground lighter or darker until it does.
     */
    fun ensureContrast(
        foreground: Color,
        background: Color,
        minRatio: Float = MIN_CONTRAST_RATIO
    ): Color {
        val ratio = contrastRatio(foreground, background)
        if (ratio >= minRatio) return foreground

        val bgLum = relativeLuminance(background)
        val fgHsl = colorToHsl(foreground)

        // Decide direction: if bg is dark, lighten fg; if bg is light, darken fg
        val step = if (bgLum < 0.5f) 0.05f else -0.05f
        var l = fgHsl[2]
        var best = foreground
        var bestRatio = ratio

        repeat(40) {
            l = (l + step).coerceIn(0f, 1f)
            val candidate = hslToColor(fgHsl[0], fgHsl[1], l)
            val cr = contrastRatio(candidate, background)
            if (cr > bestRatio) {
                best = candidate
                bestRatio = cr
            }
            if (cr >= minRatio) return candidate
        }
        return best
    }

    /**
     * Ensure an accent color has enough contrast on a surface.
     * If too similar, slightly adjust its brightness.
     */
    fun ensureAccentOnSurface(accent: Color, surface: Color): Color {
        return ensureContrast(accent, surface, MIN_CONTRAST_RATIO_LARGE)
    }

    /** WCAG relative luminance */
    fun relativeLuminance(color: Color): Float {
        fun linearize(c: Float): Float =
            if (c <= 0.03928f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)
        return 0.2126f * linearize(color.red) +
                0.7152f * linearize(color.green) +
                0.0722f * linearize(color.blue)
    }

    /** WCAG contrast ratio between two colors */
    fun contrastRatio(fg: Color, bg: Color): Float {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    /** Whether a color appears light (luminance > 0.5) */
    fun isLightColor(color: Color): Boolean {
        return relativeLuminance(color) > 0.179f
    }

    /** Adjust a color for hover state (slightly lighter/darker) */
    fun hoverState(color: Color): Color {
        val hsl = colorToHsl(color)
        val newL = if (hsl[2] > 0.5f) hsl[2] - 0.06f else hsl[2] + 0.06f
        return hslToColor(hsl[0], hsl[1], newL.coerceIn(0f, 1f))
    }

    /** Adjust a color for pressed state (more shift than hover) */
    fun pressedState(color: Color): Color {
        val hsl = colorToHsl(color)
        val newL = if (hsl[2] > 0.5f) hsl[2] - 0.12f else hsl[2] + 0.12f
        return hslToColor(hsl[0], hsl[1], newL.coerceIn(0f, 1f))
    }

    // ===== HSL color math =====

    fun colorToHsl(color: Color): FloatArray {
        val r = color.red
        val g = color.green
        val b = color.blue
        val cmax = max(r, max(g, b))
        val cmin = min(r, min(g, b))
        val l = (cmax + cmin) / 2f
        val delta = cmax - cmin

        val s = if (delta == 0f) 0f
        else delta / (1f - abs(2f * l - 1f))

        val h = when {
            delta == 0f -> 0f
            cmax == r -> 60f * (((g - b) / delta) % 6f)
            cmax == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }

        return floatArrayOf(
            if (h < 0) h + 360f else h,
            s.coerceIn(0f, 1f),
            l.coerceIn(0f, 1f)
        )
    }

    fun hslToColor(h: Float, s: Float, l: Float): Color {
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f

        val (r, g, b) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }

        return Color(
            red = (r + m).coerceIn(0f, 1f),
            green = (g + m).coerceIn(0f, 1f),
            blue = (b + m).coerceIn(0f, 1f)
        )
    }
}

/** Full generated color scheme from the contrast engine */
data class GeneratedScheme(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val inversePrimary: Color,
    val surfaceTint: Color,
    val isDark: Boolean
)

// ===== Legacy compat =====

fun getAccentPrimaryColor(accent: AccentColor): Color = Color(accent.hexColor)
fun getAccentSecondaryColor(accent: AccentColor): Color {
    val hsl = ContrastEngine.colorToHsl(Color(accent.hexColor))
    return ContrastEngine.hslToColor((hsl[0] + 30f) % 360f, hsl[1] * 0.5f, 0.55f)
}
fun getThemePrimaryColor(theme: AccentColor): Color = getAccentPrimaryColor(theme)
fun getThemeSecondaryColor(theme: AccentColor): Color = getAccentSecondaryColor(theme)

// ===== Legacy GeneratedPalette (backward compat) =====

data class GeneratedPalette(
    val primary: Color,
    val primaryDark: Color,
    val primaryLight: Color,
    val secondary: Color,
    val tertiary: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onPrimary: Color,
    val onSecondary: Color,
    val onBackground: Color,
    val onSurface: Color,
    val outline: Color,
    val error: Color = CommonColors.Error,
    val onError: Color = Color.White
)

object PaletteGenerator {
    fun generate(accent: Color, isDark: Boolean): GeneratedPalette {
        val config = ThemeConfig(
            primaryAccent = accent.toArgbLong(),
            isDarkPalette = isDark
        )
        val s = ContrastEngine.generateScheme(config)
        return GeneratedPalette(
            primary = s.primary,
            primaryDark = s.primaryContainer,
            primaryLight = s.onPrimaryContainer,
            secondary = s.secondary,
            tertiary = s.tertiary,
            background = s.background,
            surface = s.surface,
            surfaceVariant = s.surfaceVariant,
            onPrimary = s.onPrimary,
            onSecondary = s.onSecondary,
            onBackground = s.onBackground,
            onSurface = s.onSurface,
            outline = s.outline,
            error = s.error,
            onError = s.onError
        )
    }

    fun generateAmoled(accent: Color): GeneratedPalette = generate(accent, true)
}

private fun Color.toArgbLong(): Long {
    val a = (alpha * 255).toInt() and 0xFF
    val r = (red * 255).toInt() and 0xFF
    val g = (green * 255).toInt() and 0xFF
    val b = (blue * 255).toInt() and 0xFF
    return ((a.toLong() shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong())
}

// Common Colors
object CommonColors {
    val Error = Color(0xFFE53935)
    val ErrorDark = Color(0xFFEF5350)
    val Success = Color(0xFF43A047)
    val SuccessDark = Color(0xFF66BB6A)
    val Warning = Color(0xFFFFA000)
    val WarningDark = Color(0xFFFFB74D)

    // Category colors
    val CategoryFood = Color(0xFFFF5722)
    val CategoryTransport = Color(0xFF2196F3)
    val CategoryEntertainment = Color(0xFF9C27B0)
    val CategoryShopping = Color(0xFF4CAF50)
    val CategoryHealthcare = Color(0xFFF44336)
    val CategoryEducation = Color(0xFFFF9800)
    val CategoryHousing = Color(0xFF795548)
    val CategoryUtilities = Color(0xFF607D8B)
    val CategoryTravel = Color(0xFF00BCD4)
    val CategoryOther = Color(0xFF9E9E9E)
}

object LuxuriousColors {
    val Gold = Color(0xFFFFD700)
    val GoldLight = Color(0xFFFFECB3)
    val GoldDark = Color(0xFFFFC107)
    val DeepBlue = Color(0xFF1A1A2E)
    val DeepBlueVariant = Color(0xFF16213E)
    val RichPurple = Color(0xFF4A148C)
    val Champagne = Color(0xFFF7E7CE)
}
