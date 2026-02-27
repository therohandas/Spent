package com.rohan.expensetracker.ui.screens.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.preferences.UserPreferences
import com.rohan.expensetracker.data.repository.CategoryRepository
import com.rohan.expensetracker.data.repository.ExpenseRepository
import com.rohan.expensetracker.domain.model.Category
import com.rohan.expensetracker.domain.model.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExpensesUiState(
    val expenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val currency: String = "₹",
    val isLoading: Boolean = true
)

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpensesUiState())
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")
    private val selectedCategoryId = MutableStateFlow<Long?>(null)

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                expenseRepository.getAllExpenses(),
                categoryRepository.getAllCategories(),
                userPreferences.currency,
                searchQuery,
                selectedCategoryId
            ) { expenses, categories, currency, query, categoryId ->
                val filtered = expenses.filter { expense ->
                    val matchesQuery = query.isEmpty() || 
                        expense.title.contains(query, ignoreCase = true) ||
                        expense.notes?.contains(query, ignoreCase = true) == true
                    
                    val matchesCategory = categoryId == null || expense.category?.id == categoryId
                    
                    matchesQuery && matchesCategory
                }
                
                ExpensesUiState(
                    expenses = expenses,
                    filteredExpenses = filtered,
                    categories = categories,
                    searchQuery = query,
                    selectedCategoryId = categoryId,
                    currency = currency,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateCategoryFilter(categoryId: Long?) {
        selectedCategoryId.value = categoryId
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }
}
