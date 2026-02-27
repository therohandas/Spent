package com.rohan.expensetracker.ui.screens.analytics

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
import java.util.Calendar
import javax.inject.Inject

data class CategorySpending(
    val category: Category,
    val amount: Double,
    val percentage: Float
)

data class DailySpending(
    val date: Long,
    val amount: Double
)

data class SpendingTrend(
    val label: String,
    val currentAmount: Double,
    val previousAmount: Double,
    val changePercentage: Float
)

data class TopExpense(
    val title: String,
    val amount: Double,
    val categoryName: String,
    val categoryIcon: String,
    val category: Category,
    val date: Long
)

data class AnalyticsUiState(
    val categorySpending: List<CategorySpending> = emptyList(),
    val weeklySpending: List<DailySpending> = emptyList(),
    val monthlySpending: List<DailySpending> = emptyList(),
    val totalThisWeek: Double = 0.0,
    val totalThisMonth: Double = 0.0,
    val totalLastMonth: Double = 0.0,
    val averageDailySpending: Double = 0.0,
    val highestSpendingDay: Pair<Long, Double>? = null,
    val lowestSpendingDay: Pair<Long, Double>? = null,
    val weekOverWeekTrend: SpendingTrend? = null,
    val monthOverMonthTrend: SpendingTrend? = null,
    val topExpense: TopExpense? = null,
    val totalTransactions: Int = 0,
    val currency: String = "₹",
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.MONTH,
    val dailySpendingHeatmap: Map<Long, Double> = emptyMap(),
    val maxDailySpending: Double = 0.0,
    val isLoading: Boolean = true
)

enum class AnalyticsPeriod {
    WEEK, MONTH
}

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    private val selectedPeriod = MutableStateFlow(AnalyticsPeriod.MONTH)

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val now = System.currentTimeMillis()
            
            // Use end-of-today as the query upper bound so new expenses added
            // later in the day are captured by Room's reactive Flow
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val queryEnd = calendar.timeInMillis
            
            // Week start
            calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val weekStart = calendar.timeInMillis
            
            // Last week start
            calendar.add(Calendar.WEEK_OF_YEAR, -1)
            val lastWeekStart = calendar.timeInMillis
            val lastWeekEnd = weekStart
            
            // Month start
            calendar.timeInMillis = now
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val monthStart = calendar.timeInMillis
            
            // Last month start
            calendar.add(Calendar.MONTH, -1)
            val lastMonthStart = calendar.timeInMillis
            calendar.add(Calendar.MONTH, 1)
            val lastMonthEnd = monthStart

            // Safe combine: split into two groups to avoid the 7-flow Array<Any> overload
            val expenseFlows = combine(
                expenseRepository.getExpensesByDateRange(monthStart, queryEnd),
                expenseRepository.getExpensesByDateRange(weekStart, queryEnd),
                expenseRepository.getExpensesByDateRange(lastWeekStart, lastWeekEnd),
                expenseRepository.getExpensesByDateRange(lastMonthStart, lastMonthEnd)
            ) { month, week, lastWeek, lastMonth ->
                ExpenseData(month, week, lastWeek, lastMonth)
            }

            val metaFlows = combine(
                categoryRepository.getAllCategories(),
                userPreferences.currency,
                selectedPeriod
            ) { categories, currency, period ->
                MetaData(categories, currency, period)
            }

            combine(expenseFlows, metaFlows) { expenses, meta ->
                buildUiState(expenses, meta, monthStart, weekStart, System.currentTimeMillis())
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    private fun buildUiState(
        expenses: ExpenseData,
        meta: MetaData,
        monthStart: Long,
        weekStart: Long,
        now: Long
    ): AnalyticsUiState {
        val monthExpenses = expenses.month
        val weekExpenses = expenses.week
        val lastWeekExpenses = expenses.lastWeek
        val lastMonthExpenses = expenses.lastMonth
        val categories = meta.categories
        val currency = meta.currency
        val period = meta.period

        // Category spending
        val categoryTotals = monthExpenses.groupBy { it.category?.id }
            .map { (categoryId, exps) ->
                val category = categories.find { it.id == categoryId }
                    ?: Category(
                        id = -1L,
                        name = "Uncategorized",
                        icon = "💰",
                        color = "#9E9E9E",
                        isDefault = false
                    )
                val total = exps.sumOf { it.amount }
                Pair(category, total)
            }
            .sortedByDescending { it.second }

        val totalSpent = categoryTotals.sumOf { it.second }
        val categorySpending = categoryTotals.map { (category, amount) ->
            CategorySpending(
                category = category,
                amount = amount,
                percentage = if (totalSpent > 0) (amount / totalSpent * 100).toFloat() else 0f
            )
        }

        // Daily spending
        val weeklySpending = calculateDailySpending(weekExpenses, weekStart, now)
        val monthlySpending = calculateDailySpending(monthExpenses, monthStart, now)

        // Highest & lowest spending days
        val highestDay = monthlySpending.maxByOrNull { it.amount }?.let { it.date to it.amount }
        val lowestDay = monthlySpending.filter { it.amount > 0 }.minByOrNull { it.amount }?.let { it.date to it.amount }

        // Average daily spending
        val daysInMonth = ((now - monthStart) / (24 * 60 * 60 * 1000)).coerceAtLeast(1)
        val avgDaily = totalSpent / daysInMonth

        // Trends
        val weekTotal = weekExpenses.sumOf { it.amount }
        val lastWeekTotal = lastWeekExpenses.sumOf { it.amount }
        val lastMonthTotal = lastMonthExpenses.sumOf { it.amount }

        val weekOverWeekTrend = if (lastWeekTotal > 0) {
            SpendingTrend(
                label = "Week over Week",
                currentAmount = weekTotal,
                previousAmount = lastWeekTotal,
                changePercentage = ((weekTotal - lastWeekTotal) / lastWeekTotal * 100).toFloat()
            )
        } else null

        val monthOverMonthTrend = if (lastMonthTotal > 0) {
            SpendingTrend(
                label = "Month over Month",
                currentAmount = totalSpent,
                previousAmount = lastMonthTotal,
                changePercentage = ((totalSpent - lastMonthTotal) / lastMonthTotal * 100).toFloat()
            )
        } else null

        // Top single expense this month
        val topExpenseItem = monthExpenses.maxByOrNull { it.amount }
        val topExpense = topExpenseItem?.let {
            TopExpense(
                title = it.title,
                amount = it.amount,
                categoryName = it.category?.name ?: "Uncategorized",
                categoryIcon = it.category?.icon ?: "💰",
                category = it.category ?: Category(
                    id = -1L,
                    name = "Uncategorized",
                    icon = "💰",
                    color = "#9E9E9E",
                    isDefault = false
                ),
                date = it.date
            )
        }

        // Heatmap: daily spending aggregation
        val heatmapData = monthExpenses
            .groupBy { expense ->
                val cal = Calendar.getInstance().apply { timeInMillis = expense.date }
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            .mapValues { it.value.sumOf { e -> e.amount } }
        val maxDaily = heatmapData.values.maxOrNull() ?: 0.0

        return AnalyticsUiState(
            categorySpending = categorySpending,
            weeklySpending = weeklySpending,
            monthlySpending = monthlySpending,
            totalThisWeek = weekTotal,
            totalThisMonth = totalSpent,
            totalLastMonth = lastMonthTotal,
            averageDailySpending = avgDaily,
            highestSpendingDay = highestDay,
            lowestSpendingDay = lowestDay,
            weekOverWeekTrend = weekOverWeekTrend,
            monthOverMonthTrend = monthOverMonthTrend,
            topExpense = topExpense,
            totalTransactions = monthExpenses.size,
            currency = currency,
            selectedPeriod = period,
            dailySpendingHeatmap = heatmapData,
            maxDailySpending = maxDaily,
            isLoading = false
        )
    }

    fun updatePeriod(period: AnalyticsPeriod) {
        selectedPeriod.value = period
    }

    private fun calculateDailySpending(
        expenses: List<Expense>,
        startDate: Long,
        endDate: Long
    ): List<DailySpending> {
        val result = mutableListOf<DailySpending>()
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = startDate
        
        while (calendar.timeInMillis <= endDate) {
            val dayStart = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val dayEnd = calendar.timeInMillis
            
            val dayTotal = expenses
                .filter { it.date >= dayStart && it.date < dayEnd }
                .sumOf { it.amount }
            
            result.add(DailySpending(dayStart, dayTotal))
        }
        
        return result
    }

    // Type-safe data holders to avoid Array<Any> casts
    private data class ExpenseData(
        val month: List<Expense>,
        val week: List<Expense>,
        val lastWeek: List<Expense>,
        val lastMonth: List<Expense>
    )

    private data class MetaData(
        val categories: List<Category>,
        val currency: String,
        val period: AnalyticsPeriod
    )
}
