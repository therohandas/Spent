package com.rohan.expensetracker.domain.streak

import com.rohan.expensetracker.data.preferences.UserPreferences
import com.rohan.expensetracker.data.repository.BudgetRepository
import com.rohan.expensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

data class StreakInfo(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastCheckDate: Long = 0,
    val isTodayUnderBudget: Boolean = false,
    val streakType: StreakType = StreakType.UNDER_BUDGET
)

enum class StreakType {
    UNDER_BUDGET,      // Days under daily budget average
    NO_SPEND,          // Days with zero spending
    SAVINGS_GOAL       // Days meeting savings target
}

@Singleton
class StreakManager @Inject constructor(
    private val userPreferences: UserPreferences,
    private val expenseRepository: ExpenseRepository,
    private val budgetRepository: BudgetRepository
) {
    
    fun getStreakInfo(): Flow<StreakInfo> {
        return combine(
            userPreferences.currentStreak,
            userPreferences.longestStreak,
            userPreferences.lastStreakCheckDate
        ) { current, longest, lastCheck ->
            StreakInfo(
                currentStreak = current,
                longestStreak = longest,
                lastCheckDate = lastCheck
            )
        }
    }
    
    suspend fun checkAndUpdateStreak(): StreakInfo {
        val today = getStartOfDay(System.currentTimeMillis())
        val lastCheck = userPreferences.lastStreakCheckDate.first()
        val lastCheckDay = getStartOfDay(lastCheck)
        
        // Already checked today
        if (today == lastCheckDay) {
            return StreakInfo(
                currentStreak = userPreferences.currentStreak.first(),
                longestStreak = userPreferences.longestStreak.first(),
                lastCheckDate = lastCheck,
                isTodayUnderBudget = true
            )
        }
        
        // Check yesterday's spending
        val yesterday = today - 24 * 60 * 60 * 1000
        val isTodayNew = lastCheckDay < yesterday
        
        val isUnderBudget = checkIfUnderBudget(yesterday)
        
        var currentStreak = userPreferences.currentStreak.first()
        var longestStreak = userPreferences.longestStreak.first()
        
        if (isUnderBudget) {
            // Continue or start streak
            currentStreak = if (isTodayNew && lastCheckDay > 0) 1 else currentStreak + 1
            if (currentStreak > longestStreak) {
                longestStreak = currentStreak
            }
        } else {
            // Reset streak
            currentStreak = 0
        }
        
        // Save updated values
        userPreferences.setCurrentStreak(currentStreak)
        userPreferences.setLongestStreak(longestStreak)
        userPreferences.setLastStreakCheckDate(today)
        
        return StreakInfo(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastCheckDate = today,
            isTodayUnderBudget = isUnderBudget
        )
    }
    
    private suspend fun checkIfUnderBudget(date: Long): Boolean {
        val startOfDay = getStartOfDay(date)
        val endOfDay = startOfDay + 24 * 60 * 60 * 1000 - 1
        
        // Get daily spending
        val dayExpenses = expenseRepository.getExpensesByDateRange(startOfDay, endOfDay).first()
        val dayTotal = dayExpenses.sumOf { it.amount.toDouble() }
        
        // Get monthly budget and calculate daily allowance
        val budgets = budgetRepository.getAllBudgets().first()
        val overallBudget = budgets.find { it.categoryId == null }
        
        if (overallBudget != null) {
            val dailyBudget = overallBudget.limit / 30.0 // Approximate daily budget
            return dayTotal <= dailyBudget
        }
        
        // If no budget set, consider under budget if spending is below average
        val monthStart = getStartOfMonth(date)
        val monthExpenses = expenseRepository.getExpensesByDateRange(monthStart, date).first()
        val avgDaily = if (monthExpenses.isNotEmpty()) {
            monthExpenses.sumOf { it.amount.toDouble() } / getDayOfMonth(date).toDouble()
        } else {
            0.0
        }
        
        return dayTotal <= avgDaily || dayTotal == 0.0
    }
    
    private fun getStartOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    private fun getStartOfMonth(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    private fun getDayOfMonth(timestamp: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar.get(Calendar.DAY_OF_MONTH)
    }
    
    fun getStreakMessage(streak: Int): String {
        return when {
            streak == 0 -> "Start your streak today!"
            streak == 1 -> "1 day streak! Keep it up!"
            streak < 7 -> "$streak day streak! 🔥"
            streak < 14 -> "$streak day streak! Amazing! 🔥🔥"
            streak < 30 -> "$streak day streak! You're on fire! 🔥🔥🔥"
            else -> "$streak day streak! LEGENDARY! 🏆🔥"
        }
    }
    
    fun getStreakBadge(streak: Int): String {
        return when {
            streak >= 30 -> "🏆"
            streak >= 14 -> "⭐"
            streak >= 7 -> "🔥"
            streak >= 3 -> "✨"
            else -> ""
        }
    }
}
