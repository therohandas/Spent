package com.rohan.expensetracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.rohan.expensetracker.data.preferences.DarkModeSetting
import com.rohan.expensetracker.data.preferences.ThemeConfig
import com.rohan.expensetracker.data.preferences.ThemePresets

/**
 * CompositionLocal that provides the current ThemeConfig down the tree.
 * UI components can read this to access texture/gradient/glass settings.
 */
val LocalThemeConfig = staticCompositionLocalOf { ThemePresets.OCEAN_MIST }

@Composable
fun ExpenseTrackerTheme(
    themeConfig: ThemeConfig = ThemePresets.OCEAN_MIST,
    darkModeSetting: DarkModeSetting = DarkModeSetting.SYSTEM,
    amoledDark: Boolean = false,
    designConfig: DesignConfig = DesignConfig(),
    content: @Composable () -> Unit
) {
    // Resolve whether we should be in dark mode
    val shouldBeDark = when (darkModeSetting) {
        DarkModeSetting.SYSTEM -> isSystemInDarkTheme()
        DarkModeSetting.LIGHT -> false
        DarkModeSetting.DARK -> true
    }

    // Override the themeConfig's isDarkPalette based on user's dark mode preference
    val effectiveConfig = if (shouldBeDark != themeConfig.isDarkPalette) {
        // User wants dark but preset is light (or vice versa) — flip it
        if (shouldBeDark) {
            // Convert to dark: darken background/surface colors
            themeConfig.copy(
                isDarkPalette = true,
                backgroundBase = if (amoledDark) 0xFF000000 else 0xFF121212,
                surfaceBase = if (amoledDark) 0xFF000000 else 0xFF1E1E1E,
                surfaceVariant = if (amoledDark) 0xFF0A0A0A else 0xFF2C2C2C,
                textPrimary = 0xFFE0E0E0,
                textSecondary = 0xFF9E9E9E
            )
        } else {
            // Convert to light: lighten background/surface colors
            themeConfig.copy(
                isDarkPalette = false,
                backgroundBase = 0xFFF5F5F5,
                surfaceBase = 0xFFFFFFFF,
                surfaceVariant = 0xFFE8E8E8,
                textPrimary = 0xFF1C1C1C,
                textSecondary = 0xFF6B6B6B
            )
        }
    } else if (shouldBeDark && amoledDark) {
        // Already dark, just apply AMOLED black
        themeConfig.copy(
            backgroundBase = 0xFF000000,
            surfaceBase = 0xFF000000,
            surfaceVariant = 0xFF0A0A0A
        )
    } else {
        themeConfig
    }

    // Generate the color scheme from the effective config
    val scheme = ContrastEngine.generateScheme(effectiveConfig)

    val colorScheme = if (scheme.isDark) {
        darkColorScheme(
            primary = scheme.primary,
            onPrimary = scheme.onPrimary,
            primaryContainer = scheme.primaryContainer,
            onPrimaryContainer = scheme.onPrimaryContainer,
            secondary = scheme.secondary,
            onSecondary = scheme.onSecondary,
            secondaryContainer = scheme.secondaryContainer,
            onSecondaryContainer = scheme.onSecondaryContainer,
            tertiary = scheme.tertiary,
            onTertiary = scheme.onTertiary,
            tertiaryContainer = scheme.tertiaryContainer,
            onTertiaryContainer = scheme.onTertiaryContainer,
            background = scheme.background,
            onBackground = scheme.onBackground,
            surface = scheme.surface,
            onSurface = scheme.onSurface,
            surfaceVariant = scheme.surfaceVariant,
            onSurfaceVariant = scheme.onSurfaceVariant,
            outline = scheme.outline,
            outlineVariant = scheme.outlineVariant,
            error = scheme.error,
            onError = scheme.onError,
            errorContainer = scheme.errorContainer,
            onErrorContainer = scheme.onErrorContainer,
            inverseSurface = scheme.inverseSurface,
            inverseOnSurface = scheme.inverseOnSurface,
            inversePrimary = scheme.inversePrimary,
            surfaceTint = scheme.surfaceTint
        )
    } else {
        lightColorScheme(
            primary = scheme.primary,
            onPrimary = scheme.onPrimary,
            primaryContainer = scheme.primaryContainer,
            onPrimaryContainer = scheme.onPrimaryContainer,
            secondary = scheme.secondary,
            onSecondary = scheme.onSecondary,
            secondaryContainer = scheme.secondaryContainer,
            onSecondaryContainer = scheme.onSecondaryContainer,
            tertiary = scheme.tertiary,
            onTertiary = scheme.onTertiary,
            tertiaryContainer = scheme.tertiaryContainer,
            onTertiaryContainer = scheme.onTertiaryContainer,
            background = scheme.background,
            onBackground = scheme.onBackground,
            surface = scheme.surface,
            onSurface = scheme.onSurface,
            surfaceVariant = scheme.surfaceVariant,
            onSurfaceVariant = scheme.onSurfaceVariant,
            outline = scheme.outline,
            outlineVariant = scheme.outlineVariant,
            error = scheme.error,
            onError = scheme.onError,
            errorContainer = scheme.errorContainer,
            onErrorContainer = scheme.onErrorContainer,
            inverseSurface = scheme.inverseSurface,
            inverseOnSurface = scheme.inverseOnSurface,
            inversePrimary = scheme.inversePrimary,
            surfaceTint = scheme.surfaceTint
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                !scheme.isDark
        }
    }

    // Generate scaled Typography from DesignConfig
    val scaledTypography = remember(designConfig.fontScale) {
        scaledTypography(designConfig.fontScale)
    }

    // Generate Shapes from DesignConfig corner radius
    val shapes = remember(designConfig.cornerRadius) {
        Shapes(
            extraSmall = RoundedCornerShape(designConfig.chipCornerRadius),
            small = RoundedCornerShape(designConfig.chipCornerRadius),
            medium = RoundedCornerShape(designConfig.buttonCornerRadius),
            large = RoundedCornerShape(designConfig.cardCornerRadius),
            extraLarge = RoundedCornerShape(designConfig.cornerRadius)
        )
    }

    CompositionLocalProvider(LocalThemeConfig provides effectiveConfig) {
        ProvideDesignConfig(config = designConfig) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = scaledTypography,
                shapes = shapes,
                content = content
            )
        }
    }
}

/**
 * Generate Typography where every text style is scaled by [fontScale].
 */
private fun scaledTypography(fontScale: Float): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (57 * fontScale).sp,
            lineHeight = (64 * fontScale).sp,
            letterSpacing = (-0.25).sp
        ),
        displayMedium = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (45 * fontScale).sp,
            lineHeight = (52 * fontScale).sp
        ),
        displaySmall = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (36 * fontScale).sp,
            lineHeight = (44 * fontScale).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (32 * fontScale).sp,
            lineHeight = (40 * fontScale).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (28 * fontScale).sp,
            lineHeight = (36 * fontScale).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (24 * fontScale).sp,
            lineHeight = (32 * fontScale).sp
        ),
        titleLarge = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (22 * fontScale).sp,
            lineHeight = (28 * fontScale).sp
        ),
        titleMedium = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (16 * fontScale).sp,
            lineHeight = (24 * fontScale).sp,
            letterSpacing = 0.15.sp
        ),
        titleSmall = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14 * fontScale).sp,
            lineHeight = (20 * fontScale).sp,
            letterSpacing = 0.1.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16 * fontScale).sp,
            lineHeight = (24 * fontScale).sp,
            letterSpacing = 0.5.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14 * fontScale).sp,
            lineHeight = (20 * fontScale).sp,
            letterSpacing = 0.25.sp
        ),
        bodySmall = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12 * fontScale).sp,
            lineHeight = (16 * fontScale).sp,
            letterSpacing = 0.4.sp
        ),
        labelLarge = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14 * fontScale).sp,
            lineHeight = (20 * fontScale).sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12 * fontScale).sp,
            lineHeight = (16 * fontScale).sp,
            letterSpacing = 0.5.sp
        ),
        labelSmall = TextStyle(
            fontFamily = AppFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11 * fontScale).sp,
            lineHeight = (16 * fontScale).sp,
            letterSpacing = 0.5.sp
        )
    )
}
