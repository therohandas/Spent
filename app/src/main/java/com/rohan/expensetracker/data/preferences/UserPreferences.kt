package com.rohan.expensetracker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_THEME = stringPreferencesKey("theme")
        private val KEY_THEME_CONFIG = stringPreferencesKey("theme_config")
        private val KEY_IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        private val KEY_IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
        private val KEY_CURRENCY = stringPreferencesKey("currency")
        private val KEY_LAST_BACKUP_TIME = longPreferencesKey("last_backup_time")
        private val KEY_NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        private val KEY_BUDGET_ALERTS_ENABLED = booleanPreferencesKey("budget_alerts_enabled")
        private val KEY_AMOLED_DARK = booleanPreferencesKey("amoled_dark")
        private val KEY_DARK_MODE_SETTING = stringPreferencesKey("dark_mode_setting")
        
        // Design customization keys
        private val KEY_FONT_SCALE = stringPreferencesKey("font_scale")
        private val KEY_CORNER_STYLE = stringPreferencesKey("corner_style")
        private val KEY_LAYOUT_DENSITY = stringPreferencesKey("layout_density")
        private val KEY_ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        private val KEY_HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        private val KEY_CARD_STYLE = stringPreferencesKey("card_style")
        
        // Streak tracking keys
        private val KEY_CURRENT_STREAK = intPreferencesKey("current_streak")
        private val KEY_LONGEST_STREAK = intPreferencesKey("longest_streak")
        private val KEY_LAST_STREAK_CHECK = longPreferencesKey("last_streak_check")
    }

    // ===== THEME CONFIG =====
    
    val themeConfig: Flow<ThemeConfig> = dataStore.data.map { preferences ->
        val json = preferences[KEY_THEME_CONFIG]
        if (json != null) {
            ThemeConfig.fromJson(json)
        } else {
            // Backward compat: try to map old AccentColor to a preset
            val oldTheme = preferences[KEY_THEME]
            if (oldTheme != null) {
                migrateOldTheme(oldTheme, preferences[KEY_AMOLED_DARK] ?: false)
            } else {
                ThemePresets.OCEAN_MIST
            }
        }
    }

    suspend fun setThemeConfig(config: ThemeConfig) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_CONFIG] = config.toJson()
        }
    }

    // Legacy theme accessor (for backward compat with files that still use AccentColor)
    val theme: Flow<AccentColor> = dataStore.data.map { preferences ->
        try {
            AccentColor.valueOf(preferences[KEY_THEME] ?: AccentColor.COBALT.name)
        } catch (e: Exception) {
            AccentColor.COBALT
        }
    }

    suspend fun setTheme(theme: AccentColor) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME] = theme.name
        }
    }

    // Dark Mode
    val isDarkMode: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_IS_DARK_MODE] ?: false
    }

    suspend fun setDarkMode(isDark: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_IS_DARK_MODE] = isDark
        }
    }
    
    // Dark Mode Setting (System, Light, Dark)
    val darkModeSetting: Flow<DarkModeSetting> = dataStore.data.map { preferences ->
        try {
            DarkModeSetting.valueOf(preferences[KEY_DARK_MODE_SETTING] ?: DarkModeSetting.SYSTEM.name)
        } catch (e: Exception) {
            DarkModeSetting.SYSTEM
        }
    }
    
    suspend fun setDarkModeSetting(setting: DarkModeSetting) {
        dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE_SETTING] = setting.name
        }
    }
    
    // AMOLED Dark Mode
    val isAmoledDark: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_AMOLED_DARK] ?: false
    }
    
    suspend fun setAmoledDark(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_AMOLED_DARK] = enabled
        }
    }
    
    // Font Scale
    val fontScale: Flow<FontScale> = dataStore.data.map { preferences ->
        try {
            FontScale.valueOf(preferences[KEY_FONT_SCALE] ?: FontScale.MEDIUM.name)
        } catch (e: Exception) {
            FontScale.MEDIUM
        }
    }
    
    suspend fun setFontScale(scale: FontScale) {
        dataStore.edit { preferences ->
            preferences[KEY_FONT_SCALE] = scale.name
        }
    }
    
    // Corner Style
    val cornerStyle: Flow<CornerStyle> = dataStore.data.map { preferences ->
        try {
            CornerStyle.valueOf(preferences[KEY_CORNER_STYLE] ?: CornerStyle.ROUNDED.name)
        } catch (e: Exception) {
            CornerStyle.ROUNDED
        }
    }
    
    suspend fun setCornerStyle(style: CornerStyle) {
        dataStore.edit { preferences ->
            preferences[KEY_CORNER_STYLE] = style.name
        }
    }
    
    // Layout Density
    val layoutDensity: Flow<LayoutDensity> = dataStore.data.map { preferences ->
        try {
            LayoutDensity.valueOf(preferences[KEY_LAYOUT_DENSITY] ?: LayoutDensity.COMFORTABLE.name)
        } catch (e: Exception) {
            LayoutDensity.COMFORTABLE
        }
    }
    
    suspend fun setLayoutDensity(density: LayoutDensity) {
        dataStore.edit { preferences ->
            preferences[KEY_LAYOUT_DENSITY] = density.name
        }
    }
    
    // Animations
    val animationsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_ANIMATIONS_ENABLED] ?: true
    }
    
    suspend fun setAnimationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_ANIMATIONS_ENABLED] = enabled
        }
    }
    
    // Haptic Feedback
    val hapticFeedbackEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_HAPTIC_FEEDBACK] ?: true
    }
    
    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_HAPTIC_FEEDBACK] = enabled
        }
    }
    
    // Card Style
    val cardStyle: Flow<CardStyle> = dataStore.data.map { preferences ->
        try {
            CardStyle.valueOf(preferences[KEY_CARD_STYLE] ?: CardStyle.ELEVATED.name)
        } catch (e: Exception) {
            CardStyle.ELEVATED
        }
    }
    
    suspend fun setCardStyle(style: CardStyle) {
        dataStore.edit { preferences ->
            preferences[KEY_CARD_STYLE] = style.name
        }
    }

    // First Launch
    val isFirstLaunch: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_IS_FIRST_LAUNCH] ?: true
    }

    suspend fun setFirstLaunchComplete() {
        dataStore.edit { preferences ->
            preferences[KEY_IS_FIRST_LAUNCH] = false
        }
    }

    // Currency
    val currency: Flow<String> = dataStore.data.map { preferences ->
        preferences[KEY_CURRENCY] ?: "₹"
    }

    suspend fun setCurrency(currency: String) {
        dataStore.edit { preferences ->
            preferences[KEY_CURRENCY] = currency
        }
    }

    // Last Backup Time
    val lastBackupTime: Flow<Long?> = dataStore.data.map { preferences ->
        preferences[KEY_LAST_BACKUP_TIME]
    }

    suspend fun setLastBackupTime(time: Long) {
        dataStore.edit { preferences ->
            preferences[KEY_LAST_BACKUP_TIME] = time
        }
    }

    // Notifications
    val notificationsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_NOTIFICATIONS_ENABLED] ?: true
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    // Budget Alerts
    val budgetAlertsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[KEY_BUDGET_ALERTS_ENABLED] ?: true
    }

    suspend fun setBudgetAlertsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_BUDGET_ALERTS_ENABLED] = enabled
        }
    }
    
    // Streak Tracking
    val currentStreak: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_CURRENT_STREAK] ?: 0
    }
    
    suspend fun setCurrentStreak(streak: Int) {
        dataStore.edit { preferences ->
            preferences[KEY_CURRENT_STREAK] = streak
        }
    }
    
    val longestStreak: Flow<Int> = dataStore.data.map { preferences ->
        preferences[KEY_LONGEST_STREAK] ?: 0
    }
    
    suspend fun setLongestStreak(streak: Int) {
        dataStore.edit { preferences ->
            preferences[KEY_LONGEST_STREAK] = streak
        }
    }
    
    val lastStreakCheckDate: Flow<Long> = dataStore.data.map { preferences ->
        preferences[KEY_LAST_STREAK_CHECK] ?: 0L
    }
    
    suspend fun setLastStreakCheckDate(date: Long) {
        dataStore.edit { preferences ->
            preferences[KEY_LAST_STREAK_CHECK] = date
        }
    }

    // ===== Migration =====
    
    private fun migrateOldTheme(oldThemeName: String, amoled: Boolean): ThemeConfig {
        return when (oldThemeName) {
            "EMERALD", "FOREST" -> ThemePresets.FOREST_DEW
            "AMBER", "SUNSET", "CORAL" -> ThemePresets.WARM_SAND
            "ROSE", "CHERRY" -> ThemePresets.ROSE_QUARTZ
            "VIOLET", "LAVENDER", "INDIGO" -> ThemePresets.NEON_NIGHT
            "SLATE", "MIDNIGHT" -> ThemePresets.CHARCOAL
            "TEAL", "MINT" -> ThemePresets.MINT_LEAF
            else -> ThemePresets.OCEAN_MIST
        }
    }
}

// ===== THEME CONFIG =====

enum class TextureType(val displayName: String) {
    NONE("None"),
    NOISE("Soft Grain"),
    MATTE("Matte"),
    GRADIENT("Gradient Wash"),
    FROSTED("Frosted Glass"),
    TRANSLUCENT("Translucent")
}

data class ThemeConfig(
    val name: String = "Custom",
    val primaryAccent: Long = 0xFF2563EB,
    val backgroundBase: Long = 0xFFF0F9FF,
    val surfaceBase: Long = 0xFFFFFFFF,
    val surfaceVariant: Long = 0xFFE0F2FE,
    val textPrimary: Long = 0xFF0F172A,
    val textSecondary: Long = 0xFF64748B,
    val textureType: TextureType = TextureType.NONE,
    val textureIntensity: Float = 0.08f,
    val enableGradient: Boolean = false,
    val enableGlass: Boolean = false,
    val isDarkPalette: Boolean = false
) {
    fun toJson(): String {
        return JSONObject().apply {
            put("name", name)
            put("primaryAccent", primaryAccent)
            put("backgroundBase", backgroundBase)
            put("surfaceBase", surfaceBase)
            put("surfaceVariant", surfaceVariant)
            put("textPrimary", textPrimary)
            put("textSecondary", textSecondary)
            put("textureType", textureType.name)
            put("textureIntensity", textureIntensity.toDouble())
            put("enableGradient", enableGradient)
            put("enableGlass", enableGlass)
            put("isDarkPalette", isDarkPalette)
        }.toString()
    }

    companion object {
        fun fromJson(json: String): ThemeConfig {
            return try {
                val obj = JSONObject(json)
                ThemeConfig(
                    name = obj.optString("name", "Custom"),
                    primaryAccent = obj.optLong("primaryAccent", 0xFF2563EB),
                    backgroundBase = obj.optLong("backgroundBase", 0xFFF0F9FF),
                    surfaceBase = obj.optLong("surfaceBase", 0xFFFFFFFF),
                    surfaceVariant = obj.optLong("surfaceVariant", 0xFFE0F2FE),
                    textPrimary = obj.optLong("textPrimary", 0xFF0F172A),
                    textSecondary = obj.optLong("textSecondary", 0xFF64748B),
                    textureType = try {
                        TextureType.valueOf(obj.optString("textureType", "NONE"))
                    } catch (e: Exception) { TextureType.NONE },
                    textureIntensity = obj.optDouble("textureIntensity", 0.08).toFloat(),
                    enableGradient = obj.optBoolean("enableGradient", false),
                    enableGlass = obj.optBoolean("enableGlass", false),
                    isDarkPalette = obj.optBoolean("isDarkPalette", false)
                )
            } catch (e: Exception) {
                ThemePresets.OCEAN_MIST
            }
        }
    }
}

// ===== PRESET PALETTES =====

object ThemePresets {
    val OCEAN_MIST = ThemeConfig(
        name = "Ocean Mist",
        primaryAccent = 0xFF2563EB,
        backgroundBase = 0xFFF0F9FF,
        surfaceBase = 0xFFFFFFFF,
        surfaceVariant = 0xFFE0F2FE,
        textPrimary = 0xFF0F172A,
        textSecondary = 0xFF64748B,
        isDarkPalette = false
    )

    val FOREST_DEW = ThemeConfig(
        name = "Forest Dew",
        primaryAccent = 0xFF059669,
        backgroundBase = 0xFFF0FDF4,
        surfaceBase = 0xFFFFFFFF,
        surfaceVariant = 0xFFD1FAE5,
        textPrimary = 0xFF052E16,
        textSecondary = 0xFF4B5563,
        isDarkPalette = false
    )

    val WARM_SAND = ThemeConfig(
        name = "Warm Sand",
        primaryAccent = 0xFFD97706,
        backgroundBase = 0xFFFFFBEB,
        surfaceBase = 0xFFFFFFFF,
        surfaceVariant = 0xFFFEF3C7,
        textPrimary = 0xFF1C1917,
        textSecondary = 0xFF78716C,
        isDarkPalette = false
    )

    val ROSE_QUARTZ = ThemeConfig(
        name = "Rose Quartz",
        primaryAccent = 0xFFE11D48,
        backgroundBase = 0xFFFFF1F2,
        surfaceBase = 0xFFFFFFFF,
        surfaceVariant = 0xFFFFE4E6,
        textPrimary = 0xFF1C1917,
        textSecondary = 0xFF71717A,
        isDarkPalette = false
    )

    val NEON_NIGHT = ThemeConfig(
        name = "Neon Night",
        primaryAccent = 0xFFA78BFA,
        backgroundBase = 0xFF0F0B1E,
        surfaceBase = 0xFF1A1428,
        surfaceVariant = 0xFF231D35,
        textPrimary = 0xFFF5F3FF,
        textSecondary = 0xFFA5B4FC,
        isDarkPalette = true
    )

    val MIDNIGHT_BLUE = ThemeConfig(
        name = "Midnight Blue",
        primaryAccent = 0xFF3B82F6,
        backgroundBase = 0xFF0C1222,
        surfaceBase = 0xFF131B2E,
        surfaceVariant = 0xFF1E293B,
        textPrimary = 0xFFE2E8F0,
        textSecondary = 0xFF94A3B8,
        isDarkPalette = true
    )

    val CHARCOAL = ThemeConfig(
        name = "Charcoal",
        primaryAccent = 0xFF94A3B8,
        backgroundBase = 0xFF0F172A,
        surfaceBase = 0xFF1E293B,
        surfaceVariant = 0xFF334155,
        textPrimary = 0xFFE2E8F0,
        textSecondary = 0xFF94A3B8,
        isDarkPalette = true
    )

    val SAKURA = ThemeConfig(
        name = "Sakura",
        primaryAccent = 0xFFF472B6,
        backgroundBase = 0xFFFDF2F8,
        surfaceBase = 0xFFFFFFFF,
        surfaceVariant = 0xFFFCE7F3,
        textPrimary = 0xFF1C1917,
        textSecondary = 0xFF78716C,
        isDarkPalette = false
    )

    val MINT_LEAF = ThemeConfig(
        name = "Mint Leaf",
        primaryAccent = 0xFF10B981,
        backgroundBase = 0xFFECFDF5,
        surfaceBase = 0xFFFFFFFF,
        surfaceVariant = 0xFFD1FAE5,
        textPrimary = 0xFF064E3B,
        textSecondary = 0xFF6B7280,
        isDarkPalette = false
    )

    val AMOLED_DARK = ThemeConfig(
        name = "AMOLED Dark",
        primaryAccent = 0xFF60A5FA,
        backgroundBase = 0xFF000000,
        surfaceBase = 0xFF0A0A0A,
        surfaceVariant = 0xFF141414,
        textPrimary = 0xFFE5E7EB,
        textSecondary = 0xFF9CA3AF,
        isDarkPalette = true
    )

    val ROYAL_GOLD = ThemeConfig(
        name = "Royal Gold",
        primaryAccent = 0xFFFFD700, // Gold
        backgroundBase = 0xFF0F1218, // Deep dark blue/black
        surfaceBase = 0xFF1A1F2C, // Slightly lighter dark blue
        surfaceVariant = 0xFF242B3D,
        textPrimary = 0xFFF7E7CE, // Champagne
        textSecondary = 0xFF94A3B8,
        enableGradient = true,
        enableGlass = true,
        textureType = TextureType.NOISE,
        isDarkPalette = true
    )

    val all = listOf(
        OCEAN_MIST, FOREST_DEW, WARM_SAND, ROSE_QUARTZ,
        SAKURA, MINT_LEAF, NEON_NIGHT, MIDNIGHT_BLUE,
        CHARCOAL, AMOLED_DARK, ROYAL_GOLD
    )
}

// ===== LEGACY ENUMS (kept for backward compat) =====

enum class AccentColor(val displayName: String, val hexColor: Long) {
    COBALT("Cobalt", 0xFF2563EB),
    EMERALD("Emerald", 0xFF059669),
    AMBER("Amber", 0xFFD97706),
    ROSE("Rose", 0xFFE11D48),
    VIOLET("Violet", 0xFF7C3AED),
    TEAL("Teal", 0xFF0D9488),
    SLATE("Slate", 0xFF475569),
    CORAL("Coral", 0xFFF97316),
    INDIGO("Indigo", 0xFF4338CA),
    MINT("Mint", 0xFF10B981)
}

typealias AppTheme = AccentColor

enum class DarkModeSetting(val displayName: String) {
    SYSTEM("Follow System"),
    LIGHT("Always Light"),
    DARK("Always Dark")
}

enum class FontScale(val displayName: String, val scale: Float) {
    SMALL("Small", 0.85f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("Extra Large", 1.3f)
}

enum class CornerStyle(val displayName: String, val radiusDp: Int) {
    SHARP("Sharp", 4),
    ROUNDED("Rounded", 16),
    EXTRA_ROUNDED("Pill", 28)
}

enum class LayoutDensity(val displayName: String, val paddingMultiplier: Float) {
    COMPACT("Compact", 0.75f),
    COMFORTABLE("Comfortable", 1.0f),
    SPACIOUS("Spacious", 1.25f)
}

enum class CardStyle(val displayName: String) {
    FLAT("Flat"),
    ELEVATED("Elevated"),
    OUTLINED("Outlined")
}
