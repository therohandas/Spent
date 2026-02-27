package com.rohan.expensetracker.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.preferences.UserPreferences
import com.rohan.expensetracker.data.repository.BudgetRepository
import com.rohan.expensetracker.data.repository.CategoryRepository
import com.rohan.expensetracker.domain.model.Budget
import com.rohan.expensetracker.domain.model.BudgetPeriod
import com.rohan.expensetracker.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManageBudgetsUiState(
    val budgets: List<Budget> = emptyList(),
    val categories: List<Category> = emptyList(),
    val currency: String = "₹",
    val isLoading: Boolean = true
)

@HiltViewModel
class ManageBudgetsViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageBudgetsUiState())
    val uiState: StateFlow<ManageBudgetsUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                budgetRepository.getAllBudgets(),
                categoryRepository.getAllCategories(),
                userPreferences.currency
            ) { budgets, categories, currency ->
                ManageBudgetsUiState(
                    budgets = budgets,
                    categories = categories,
                    currency = currency,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun addBudget(categoryId: Long?, limit: Double, period: BudgetPeriod) {
        viewModelScope.launch {
            budgetRepository.insertBudget(
                Budget(
                    categoryId = categoryId,
                    limit = limit,
                    period = period
                )
            )
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(budget)
        }
    }
}
