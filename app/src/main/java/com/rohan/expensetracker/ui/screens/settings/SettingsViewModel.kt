package com.rohan.expensetracker.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.preferences.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class SettingsUiState(
    val themeConfig: ThemeConfig = ThemePresets.OCEAN_MIST,
    val currentThemeName: String = "Ocean Mist",
    val isDarkMode: Boolean = false,
    val darkModeSetting: DarkModeSetting = DarkModeSetting.SYSTEM,
    val isAmoledDark: Boolean = false,
    // Design options
    val fontScale: FontScale = FontScale.MEDIUM,
    val cornerStyle: CornerStyle = CornerStyle.ROUNDED,
    val layoutDensity: LayoutDensity = LayoutDensity.COMFORTABLE,
    val cardStyle: CardStyle = CardStyle.ELEVATED,
    val animationsEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    // Other settings
    val notificationsEnabled: Boolean = true,
    val budgetAlertsEnabled: Boolean = true,
    val lastBackupTime: Long? = null,
    val currency: String = "₹"
) {
    val lastBackupText: String
        get() = lastBackupTime?.let {
            "Last backup: ${SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(it))}"
        } ?: "Never backed up"
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            // Combine theme config + dark mode settings
            val themeFlow = combine(
                userPreferences.themeConfig,
                userPreferences.isDarkMode,
                userPreferences.darkModeSetting,
                userPreferences.isAmoledDark
            ) { config, isDark, darkSetting, amoled ->
                SettingsUiState(
                    themeConfig = config,
                    currentThemeName = config.name,
                    isDarkMode = isDark,
                    darkModeSetting = darkSetting,
                    isAmoledDark = amoled
                )
            }
            
            // Design settings
            val designFlow = combine(
                userPreferences.fontScale,
                userPreferences.cornerStyle,
                userPreferences.layoutDensity,
                userPreferences.cardStyle
            ) { font, corner, density, card ->
                DesignSettings(font, corner, density, card)
            }
            
            val motionFlow = combine(
                userPreferences.animationsEnabled,
                userPreferences.hapticFeedbackEnabled
            ) { animations, haptic ->
                Pair(animations, haptic)
            }
            
            // Notification settings
            val notificationFlow = combine(
                userPreferences.notificationsEnabled,
                userPreferences.budgetAlertsEnabled,
                userPreferences.lastBackupTime,
                userPreferences.currency
            ) { notifications, budget, backup, currency ->
                NotificationSettings(notifications, budget, backup, currency)
            }
            
            // Combine all flows
            combine(themeFlow, designFlow, motionFlow, notificationFlow) { theme, design, motion, notification ->
                theme.copy(
                    fontScale = design.fontScale,
                    cornerStyle = design.cornerStyle,
                    layoutDensity = design.layoutDensity,
                    cardStyle = design.cardStyle,
                    animationsEnabled = motion.first,
                    hapticFeedbackEnabled = motion.second,
                    notificationsEnabled = notification.notificationsEnabled,
                    budgetAlertsEnabled = notification.budgetAlertsEnabled,
                    lastBackupTime = notification.lastBackupTime,
                    currency = notification.currency
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    // ===== Theme Config =====
    
    fun setThemeConfig(config: ThemeConfig) {
        viewModelScope.launch {
            userPreferences.setThemeConfig(config)
        }
    }
    
    fun updateTextureType(type: TextureType) {
        viewModelScope.launch {
            val current = _uiState.value.themeConfig
            userPreferences.setThemeConfig(current.copy(textureType = type))
        }
    }
    
    fun updateTextureIntensity(intensity: Float) {
        viewModelScope.launch {
            val current = _uiState.value.themeConfig
            userPreferences.setThemeConfig(current.copy(textureIntensity = intensity))
        }
    }
    
    fun toggleGradient() {
        viewModelScope.launch {
            val current = _uiState.value.themeConfig
            userPreferences.setThemeConfig(current.copy(enableGradient = !current.enableGradient))
        }
    }
    
    fun toggleGlass() {
        viewModelScope.launch {
            val current = _uiState.value.themeConfig
            userPreferences.setThemeConfig(current.copy(enableGlass = !current.enableGlass))
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            userPreferences.setDarkMode(!_uiState.value.isDarkMode)
        }
    }
    
    fun setDarkModeSetting(setting: DarkModeSetting) {
        viewModelScope.launch {
            userPreferences.setDarkModeSetting(setting)
            when (setting) {
                DarkModeSetting.LIGHT -> userPreferences.setDarkMode(false)
                DarkModeSetting.DARK -> userPreferences.setDarkMode(true)
                DarkModeSetting.SYSTEM -> {}
            }
        }
    }
    
    fun toggleAmoledDark() {
        viewModelScope.launch {
            userPreferences.setAmoledDark(!_uiState.value.isAmoledDark)
        }
    }
    
    fun setFontScale(scale: FontScale) {
        viewModelScope.launch {
            userPreferences.setFontScale(scale)
        }
    }
    
    fun setCornerStyle(style: CornerStyle) {
        viewModelScope.launch {
            userPreferences.setCornerStyle(style)
        }
    }
    
    fun setLayoutDensity(density: LayoutDensity) {
        viewModelScope.launch {
            userPreferences.setLayoutDensity(density)
        }
    }
    
    fun setCardStyle(style: CardStyle) {
        viewModelScope.launch {
            userPreferences.setCardStyle(style)
        }
    }
    
    fun toggleAnimations() {
        viewModelScope.launch {
            userPreferences.setAnimationsEnabled(!_uiState.value.animationsEnabled)
        }
    }
    
    fun toggleHapticFeedback() {
        viewModelScope.launch {
            userPreferences.setHapticFeedbackEnabled(!_uiState.value.hapticFeedbackEnabled)
        }
    }

    fun toggleNotifications() {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(!_uiState.value.notificationsEnabled)
        }
    }

    fun toggleBudgetAlerts() {
        viewModelScope.launch {
            userPreferences.setBudgetAlertsEnabled(!_uiState.value.budgetAlertsEnabled)
        }
    }

    fun setCurrency(symbol: String) {
        viewModelScope.launch {
            userPreferences.setCurrency(symbol)
        }
    }
    
    // Type-safe data holders
    private data class DesignSettings(
        val fontScale: FontScale,
        val cornerStyle: CornerStyle,
        val layoutDensity: LayoutDensity,
        val cardStyle: CardStyle
    )
    
    private data class NotificationSettings(
        val notificationsEnabled: Boolean,
        val budgetAlertsEnabled: Boolean,
        val lastBackupTime: Long?,
        val currency: String
    )
}
