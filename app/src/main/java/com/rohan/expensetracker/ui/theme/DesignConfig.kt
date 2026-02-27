package com.rohan.expensetracker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rohan.expensetracker.data.preferences.CardStyle
import com.rohan.expensetracker.data.preferences.CornerStyle
import com.rohan.expensetracker.data.preferences.FontScale
import com.rohan.expensetracker.data.preferences.LayoutDensity

/**
 * Design configuration that holds all customizable design tokens
 */
data class DesignConfig(
    val fontScale: Float = 1.0f,
    val cornerRadius: Dp = 16.dp,
    val cardCornerRadius: Dp = 16.dp,
    val buttonCornerRadius: Dp = 12.dp,
    val chipCornerRadius: Dp = 8.dp,
    val spacing: Dp = 16.dp,
    val smallSpacing: Dp = 8.dp,
    val largeSpacing: Dp = 24.dp,
    val cardStyle: CardStyle = CardStyle.ELEVATED,
    val animationsEnabled: Boolean = true,
    val hapticEnabled: Boolean = true
) {
    val cardShape: RoundedCornerShape
        get() = RoundedCornerShape(cardCornerRadius)
    
    val buttonShape: RoundedCornerShape
        get() = RoundedCornerShape(buttonCornerRadius)
    
    val chipShape: RoundedCornerShape
        get() = RoundedCornerShape(chipCornerRadius)
    
    // Font sizes adjusted by scale
    val titleLarge = (22 * fontScale).sp
    val titleMedium = (16 * fontScale).sp
    val titleSmall = (14 * fontScale).sp
    val bodyLarge = (16 * fontScale).sp
    val bodyMedium = (14 * fontScale).sp
    val bodySmall = (12 * fontScale).sp
    val labelLarge = (14 * fontScale).sp
    val labelMedium = (12 * fontScale).sp
    val labelSmall = (11 * fontScale).sp
    
    companion object {
        fun fromPreferences(
            fontScale: FontScale,
            cornerStyle: CornerStyle,
            layoutDensity: LayoutDensity,
            cardStyle: CardStyle,
            animationsEnabled: Boolean,
            hapticEnabled: Boolean
        ): DesignConfig {
            val baseCorner = cornerStyle.radiusDp.dp
            val spacingMultiplier = layoutDensity.paddingMultiplier
            
            return DesignConfig(
                fontScale = fontScale.scale,
                cornerRadius = baseCorner,
                cardCornerRadius = baseCorner,
                buttonCornerRadius = (baseCorner.value * 0.75f).dp,
                chipCornerRadius = (baseCorner.value * 0.5f).dp,
                spacing = (16 * spacingMultiplier).dp,
                smallSpacing = (8 * spacingMultiplier).dp,
                largeSpacing = (24 * spacingMultiplier).dp,
                cardStyle = cardStyle,
                animationsEnabled = animationsEnabled,
                hapticEnabled = hapticEnabled
            )
        }
    }
}

val LocalDesignConfig = compositionLocalOf { DesignConfig() }

@Composable
fun ProvideDesignConfig(
    config: DesignConfig,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalDesignConfig provides config) {
        content()
    }
}

// Extension property to easily access design config
val designConfig: DesignConfig
    @Composable
    get() = LocalDesignConfig.current
