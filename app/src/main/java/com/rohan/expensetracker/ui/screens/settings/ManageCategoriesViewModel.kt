package com.rohan.expensetracker.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.repository.CategoryRepository
import com.rohan.expensetracker.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManageCategoriesUiState(
    val categories: List<Category> = emptyList(),
    val visibleCount: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class ManageCategoriesViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageCategoriesUiState())
    val uiState: StateFlow<ManageCategoriesUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getAllCategories().collect { categories ->
                _uiState.value = ManageCategoriesUiState(
                    categories = categories,
                    visibleCount = categories.count { it.isVisible },
                    isLoading = false
                )
            }
        }
    }

    fun addCategory(name: String, icon: String, color: String) {
        viewModelScope.launch {
            val maxOrder = _uiState.value.categories.maxOfOrNull { it.displayOrder } ?: 0
            categoryRepository.insertCategory(
                Category(
                    name = name,
                    icon = icon,
                    color = color,
                    isDefault = false,
                    isVisible = true,
                    displayOrder = maxOrder + 1
                )
            )
        }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.updateCategory(category)
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(category)
        }
    }
    
    fun toggleCategoryVisibility(category: Category) {
        viewModelScope.launch {
            categoryRepository.updateCategoryVisibility(category.id, !category.isVisible)
        }
    }
    
    fun moveCategoryUp(category: Category) {
        viewModelScope.launch {
            val categories = _uiState.value.categories.sortedBy { it.displayOrder }
            val currentIndex = categories.indexOfFirst { it.id == category.id }
            if (currentIndex > 0) {
                val prevCategory = categories[currentIndex - 1]
                categoryRepository.updateCategoryOrder(category.id, prevCategory.displayOrder)
                categoryRepository.updateCategoryOrder(prevCategory.id, category.displayOrder)
            }
        }
    }
    
    fun moveCategoryDown(category: Category) {
        viewModelScope.launch {
            val categories = _uiState.value.categories.sortedBy { it.displayOrder }
            val currentIndex = categories.indexOfFirst { it.id == category.id }
            if (currentIndex < categories.size - 1) {
                val nextCategory = categories[currentIndex + 1]
                categoryRepository.updateCategoryOrder(category.id, nextCategory.displayOrder)
                categoryRepository.updateCategoryOrder(nextCategory.id, category.displayOrder)
            }
        }
    }
}
