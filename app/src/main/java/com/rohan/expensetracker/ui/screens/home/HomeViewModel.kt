package com.rohan.expensetracker.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rohan.expensetracker.data.preferences.UserPreferences
import com.rohan.expensetracker.data.repository.BudgetRepository
import com.rohan.expensetracker.data.repository.ExpenseRepository
import com.rohan.expensetracker.domain.model.Budget
import com.rohan.expensetracker.domain.model.BudgetPeriod
import com.rohan.expensetracker.domain.model.Expense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class SpendingInsight(
    val title: String,
    val description: String,
    val type: InsightType,
    val percentageChange: Float? = null
)

enum class InsightType {
    POSITIVE, NEGATIVE, NEUTRAL, WARNING
}

data class HomeUiState(
    val todayExpenses: List<Expense> = emptyList(),
    val recentExpenses: List<Expense> = emptyList(),
    val totalSpentToday: Double = 0.0,
    val totalSpentThisWeek: Double = 0.0,
    val totalSpentThisMonth: Double = 0.0,
    val totalSpentLastMonth: Double = 0.0,
    val dailyBudget: Budget? = null,
    val monthlyBudget: Budget? = null,
    val weeklyBudget: Budget? = null,
    val currency: String = "₹",
    val insights: List<SpendingInsight> = emptyList(),
    val userName: String = "there",
    val streak: Int = 0,
    val isLoading: Boolean = true,
    val dailySpending: Map<Long, Double> = emptyMap(),
    val maxDailySpending: Double = 0.0,
    val categorySpending: List<Pair<String, Double>> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    // Trigger to refresh data
    private val refreshTrigger = MutableStateFlow(0L)

    init {
        observeExpenses()
        observeCurrency()
        observeBudgets()
    }
    
    private fun observeExpenses() {
        viewModelScope.launch {
            // Use flatMapLatest to react to both refresh triggers and expense changes
            expenseRepository.getAllExpenses()
                .combine(refreshTrigger) { expenses, _ -> expenses }
                .collect { allExpenses ->
                    updateSpendingTotals(allExpenses)
                }
        }
    }
    
    private fun observeCurrency() {
        viewModelScope.launch {
            userPreferences.currency.collect { currency ->
                _uiState.update { it.copy(currency = currency) }
            }
        }
    }
    
    private fun observeBudgets() {
        viewModelScope.launch {
            // React to both budget table changes AND expense changes
            // When expenses change, re-fetch budgets (which recalculates `spent`)
            expenseRepository.getAllExpenses()
                .combine(refreshTrigger) { _, _ -> Unit }
                .flatMapLatest {
                    combine(
                        budgetRepository.getBudgetsByPeriod(BudgetPeriod.DAILY),
                        budgetRepository.getBudgetsByPeriod(BudgetPeriod.MONTHLY),
                        budgetRepository.getBudgetsByPeriod(BudgetPeriod.WEEKLY)
                    ) { daily, monthly, weekly ->
                        Triple(daily, monthly, weekly)
                    }
                }.collect { (daily, monthly, weekly) ->
                    val prevDaily = _uiState.value.dailyBudget
                    val prevMonthly = _uiState.value.monthlyBudget
                    val prevWeekly = _uiState.value.weeklyBudget
                    
                    val newDaily = daily.find { b -> b.categoryId == null }
                    val newMonthly = monthly.find { b -> b.categoryId == null }
                    val newWeekly = weekly.find { b -> b.categoryId == null }
                    
                    _uiState.update { 
                        it.copy(
                            dailyBudget = newDaily,
                            monthlyBudget = newMonthly,
                            weeklyBudget = newWeekly
                        )
                    }
                    
                    // Check for budget exceeded and fire notification
                    checkBudgetExceeded(prevDaily, newDaily, "Daily")
                    checkBudgetExceeded(prevMonthly, newMonthly, "Monthly")
                    checkBudgetExceeded(prevWeekly, newWeekly, "Weekly")
                }
        }
    }
    
    private fun checkBudgetExceeded(prev: Budget?, current: Budget?, label: String) {
        if (current == null) return
        val wasExceeded = prev?.isExceeded ?: false
        if (current.isExceeded && !wasExceeded) {
            // Budget just crossed the limit — notify
            budgetExceededCallback?.invoke(label, current)
        }
    }
    
    // Callback set by the UI to show notifications
    var budgetExceededCallback: ((String, Budget) -> Unit)? = null
    
    private fun updateSpendingTotals(allExpenses: List<Expense>) {
        val calendar = Calendar.getInstance()
        val now = System.currentTimeMillis()
        
        // Today's range
        calendar.timeInMillis = now
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis
        
        // Week's range
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        val weekStart = calendar.timeInMillis
        
        // Month's range
        calendar.timeInMillis = now
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val monthStart = calendar.timeInMillis
        
        // Last month's range
        calendar.add(Calendar.MONTH, -1)
        val lastMonthStart = calendar.timeInMillis
        calendar.add(Calendar.MONTH, 1)
        calendar.add(Calendar.MILLISECOND, -1)
        val lastMonthEnd = calendar.timeInMillis
        
        // Calculate totals by filtering in-memory (reactive to all changes)
        val todayTotal = allExpenses
            .filter { it.date in todayStart..now }
            .sumOf { it.amount }
            
        val weekTotal = allExpenses
            .filter { it.date in weekStart..now }
            .sumOf { it.amount }
            
        val monthTotal = allExpenses
            .filter { it.date in monthStart..now }
            .sumOf { it.amount }
            
        val lastMonthTotal = allExpenses
            .filter { it.date in lastMonthStart..lastMonthEnd }
            .sumOf { it.amount }
        
        val todayExpenses = allExpenses
            .filter { it.date in todayStart..now }
            .sortedByDescending { it.date }
            
        val recentExpenses = allExpenses
            .sortedByDescending { it.date }
            .take(5)
        
        // Generate insights
        val insights = generateInsights(monthTotal, lastMonthTotal, weekTotal, allExpenses)
        
        // Calculate streak (days under budget)
        val streak = calculateStreak(allExpenses)
        
        // Compute daily spending for heatmap (last 90 days)
        val ninetyDaysAgo = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -90)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        val dailySpending = allExpenses
            .filter { it.date >= ninetyDaysAgo }
            .groupBy { expense ->
                val cal = Calendar.getInstance().apply { timeInMillis = expense.date }
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }
            .mapValues { it.value.sumOf { e -> e.amount } }
        
        val maxDaily = dailySpending.values.maxOrNull() ?: 0.0
        
        // Compute category spending for pie chart (this month)
        val monthExpenses = allExpenses.filter { it.date in monthStart..now }
        val categorySpending = monthExpenses
            .groupBy { it.category?.name ?: "Others" }
            .mapValues { it.value.sumOf { e -> e.amount } }
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
        
        _uiState.update {
            it.copy(
                todayExpenses = todayExpenses,
                recentExpenses = recentExpenses,
                totalSpentToday = todayTotal,
                totalSpentThisWeek = weekTotal,
                totalSpentThisMonth = monthTotal,
                totalSpentLastMonth = lastMonthTotal,
                insights = insights,
                streak = streak,
                isLoading = false,
                dailySpending = dailySpending,
                maxDailySpending = maxDaily,
                categorySpending = categorySpending
            )
        }
    }
    
    private fun generateInsights(
        monthTotal: Double,
        lastMonthTotal: Double,
        weekTotal: Double,
        allExpenses: List<Expense>
    ): List<SpendingInsight> {
        val insights = mutableListOf<SpendingInsight>()
        
        // Month-over-month comparison
        if (lastMonthTotal > 0) {
            val percentChange = ((monthTotal - lastMonthTotal) / lastMonthTotal * 100).toFloat()
            if (percentChange > 10) {
                insights.add(SpendingInsight(
                    title = "Spending Up",
                    description = "You've spent ${String.format("%.0f", percentChange)}% more than last month",
                    type = InsightType.WARNING,
                    percentageChange = percentChange
                ))
            } else if (percentChange < -10) {
                insights.add(SpendingInsight(
                    title = "Great Savings!",
                    description = "You've spent ${String.format("%.0f", -percentChange)}% less than last month",
                    type = InsightType.POSITIVE,
                    percentageChange = percentChange
                ))
            }
        }
        
        // Find top spending category this week
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        val weekStart = calendar.timeInMillis
        
        val weekExpenses = allExpenses.filter { it.date >= weekStart }
        if (weekExpenses.isNotEmpty()) {
            val topCategory = weekExpenses
                .groupBy { it.category?.name ?: "Others" }
                .mapValues { it.value.sumOf { e -> e.amount } }
                .maxByOrNull { it.value }
            
            topCategory?.let {
                insights.add(SpendingInsight(
                    title = "Top Category",
                    description = "${it.key} is your biggest expense this week",
                    type = InsightType.NEUTRAL
                ))
            }
        }
        
        // Daily average — always show as average spending per day this month
        if (allExpenses.isNotEmpty()) {
            val daysInMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
            val dailyAvg = monthTotal / daysInMonth
            val currency = _uiState.value.currency
            insights.add(SpendingInsight(
                title = "Daily Average",
                description = "You're averaging ${currency}${String.format("%.0f", dailyAvg)}/day this month",
                type = InsightType.NEUTRAL
            ))
        }
        
        return insights.take(3) // Limit to 3 insights
    }
    
    private fun calculateStreak(allExpenses: List<Expense>): Int {
        val calendar = Calendar.getInstance()
        var streak = 0
        val dailyBudget = _uiState.value.monthlyBudget?.let { it.limit / 30 } ?: 500.0
        
        // Check last 30 days
        for (i in 0 until 30) {
            calendar.timeInMillis = System.currentTimeMillis()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val dayStart = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            val dayEnd = calendar.timeInMillis
            
            val dayTotal = allExpenses
                .filter { it.date in dayStart until dayEnd }
                .sumOf { it.amount }
            
            if (dayTotal <= dailyBudget) {
                streak++
            } else {
                break
            }
        }
        
        return streak
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }
    
    fun refresh() {
        refreshTrigger.value = System.currentTimeMillis()
    }
}
