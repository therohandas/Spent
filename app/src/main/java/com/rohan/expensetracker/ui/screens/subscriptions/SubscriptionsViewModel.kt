package com.rohan.expensetracker.ui.screens.subscriptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.entity.ExpenseEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SubscriptionsUiState(
    val subscriptions: List<ExpenseEntity> = emptyList(),
    val monthlyTotal: Double = 0.0
)

@HiltViewModel
class SubscriptionsViewModel @Inject constructor(
    private val expenseDao: ExpenseDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionsUiState())
    val uiState: StateFlow<SubscriptionsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            expenseDao.getRecurringExpenses().collect { expenses ->
                val monthly = expenses.sumOf { expense ->
                    when (expense.recurringType) {
                        "DAILY" -> expense.amount * 30
                        "WEEKLY" -> expense.amount * 4.33
                        "MONTHLY" -> expense.amount
                        "YEARLY" -> expense.amount / 12
                        else -> expense.amount
                    }
                }
                _uiState.update {
                    it.copy(subscriptions = expenses, monthlyTotal = monthly)
                }
            }
        }
    }
}
