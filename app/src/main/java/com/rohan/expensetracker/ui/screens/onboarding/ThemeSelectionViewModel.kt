package com.rohan.expensetracker.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.preferences.ThemeConfig
import com.rohan.expensetracker.data.preferences.UserPreferences
import com.rohan.expensetracker.data.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeSelectionViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    fun selectThemeConfig(config: ThemeConfig) {
        viewModelScope.launch {
            userPreferences.setThemeConfig(config)
            userPreferences.setFirstLaunchComplete()
            // Initialize default categories on first launch
            categoryRepository.initializeDefaultCategories()
        }
    }
}
