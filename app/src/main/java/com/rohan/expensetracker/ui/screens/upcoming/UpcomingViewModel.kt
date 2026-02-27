package com.rohan.expensetracker.ui.screens.upcoming

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.local.dao.RecurringExpenseDao
import com.rohan.expensetracker.data.local.entity.RecurringExpenseEntity
import com.rohan.expensetracker.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class UpcomingItem(
    val id: Long,
    val title: String,
    val amount: Double,
    val frequency: String,
    val nextDueDate: Long,
    val categoryIcon: String?,
    val isOverdue: Boolean
)

data class UpcomingUiState(
    val upcomingItems: List<UpcomingItem> = emptyList(),
    val overdueItems: List<UpcomingItem> = emptyList(),
    val currency: String = "₹",
    val isLoading: Boolean = true
)

@HiltViewModel
class UpcomingViewModel @Inject constructor(
    private val recurringExpenseDao: RecurringExpenseDao,
    private val expenseDao: ExpenseDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(UpcomingUiState())
    val uiState: StateFlow<UpcomingUiState> = _uiState.asStateFlow()

    init {
        loadUpcoming()
    }

    private fun loadUpcoming() {
        viewModelScope.launch {
            combine(
                recurringExpenseDao.getActiveRecurringExpenses(),
                userPreferences.currency
            ) { recurring, currency ->
                val now = System.currentTimeMillis()
                val thirtyDaysLater = now + 30L * 24 * 60 * 60 * 1000

                val items = recurring.mapNotNull { rec ->
                    val expense = expenseDao.getExpenseById(rec.baseExpenseId) ?: return@mapNotNull null
                    UpcomingItem(
                        id = rec.id,
                        title = expense.title,
                        amount = expense.amount,
                        frequency = rec.frequency,
                        nextDueDate = rec.nextDueDate,
                        categoryIcon = null,
                        isOverdue = rec.nextDueDate < now
                    )
                }.sortedBy { it.nextDueDate }

                val overdue = items.filter { it.isOverdue }
                val upcoming = items.filter { !it.isOverdue && it.nextDueDate <= thirtyDaysLater }

                UpcomingUiState(
                    upcomingItems = upcoming,
                    overdueItems = overdue,
                    currency = currency,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun markAsPaid(itemId: Long) {
        viewModelScope.launch {
            val rec = recurringExpenseDao.getRecurringExpenseById(itemId) ?: return@launch
            val cal = Calendar.getInstance()
            cal.timeInMillis = rec.nextDueDate
            when (rec.frequency) {
                "DAILY" -> cal.add(Calendar.DAY_OF_MONTH, 1)
                "WEEKLY" -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                "MONTHLY" -> cal.add(Calendar.MONTH, 1)
                "YEARLY" -> cal.add(Calendar.YEAR, 1)
            }
            recurringExpenseDao.updateNextDueDate(itemId, cal.timeInMillis)
        }
    }
}
