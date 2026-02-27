package com.rohan.expensetracker.ui.screens.networth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.local.dao.ExpenseDao
import com.rohan.expensetracker.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class MonthlyBalance(
    val month: String,       // "Jan", "Feb", etc.
    val year: Int,
    val totalSpent: Double,
    val cumulativeSpent: Double
)

data class NetWorthUiState(
    val monthlyData: List<MonthlyBalance> = emptyList(),
    val totalAllTime: Double = 0.0,
    val thisMonthSpent: Double = 0.0,
    val lastMonthSpent: Double = 0.0,
    val averageMonthly: Double = 0.0,
    val currency: String = "₹",
    val isLoading: Boolean = true
)

@HiltViewModel
class NetWorthViewModel @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(NetWorthUiState())
    val uiState: StateFlow<NetWorthUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                expenseDao.getAllExpenses(),
                userPreferences.currency
            ) { expenses, currency ->
                val now = Calendar.getInstance()
                val monthNames = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun",
                    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

                // Group expenses by month
                val monthlyMap = mutableMapOf<String, Double>()
                val monthKeys = mutableListOf<Pair<Int, Int>>() // year, month

                expenses.forEach { expense ->
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = expense.date
                    val key = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}"
                    monthlyMap[key] = (monthlyMap[key] ?: 0.0) + expense.amount
                    val pair = Pair(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
                    if (pair !in monthKeys) monthKeys.add(pair)
                }

                monthKeys.sortWith(compareBy({ it.first }, { it.second }))

                var cumulative = 0.0
                val monthlyData = monthKeys.takeLast(12).map { (year, month) ->
                    val key = "$year-$month"
                    val spent = monthlyMap[key] ?: 0.0
                    cumulative += spent
                    MonthlyBalance(
                        month = monthNames[month],
                        year = year,
                        totalSpent = spent,
                        cumulativeSpent = cumulative
                    )
                }

                val totalAllTime = expenses.sumOf { it.amount }
                val thisMonthKey = "${now.get(Calendar.YEAR)}-${now.get(Calendar.MONTH)}"
                val thisMonth = monthlyMap[thisMonthKey] ?: 0.0
                
                val lastCal = Calendar.getInstance()
                lastCal.add(Calendar.MONTH, -1)
                val lastMonthKey = "${lastCal.get(Calendar.YEAR)}-${lastCal.get(Calendar.MONTH)}"
                val lastMonth = monthlyMap[lastMonthKey] ?: 0.0

                val avg = if (monthKeys.isNotEmpty()) totalAllTime / monthKeys.size else 0.0

                NetWorthUiState(
                    monthlyData = monthlyData,
                    totalAllTime = totalAllTime,
                    thisMonthSpent = thisMonth,
                    lastMonthSpent = lastMonth,
                    averageMonthly = avg,
                    currency = currency,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
