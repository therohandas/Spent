package com.rohan.expensetracker.widget

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import com.rohan.expensetracker.data.local.AppDatabase
import com.rohan.expensetracker.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.NumberFormat
import java.util.*

/**
 * Shared helper for all widgets — handles DB access, date calculations, and formatting.
 */
object WidgetDataHelper {

    fun formatAmount(amount: Double): String {
        return if (amount >= 1_000_000) {
            String.format("%.1fM", amount / 1_000_000)
        } else if (amount >= 1_000) {
            String.format("%,.0f", amount)
        } else {
            String.format("%.2f", amount)
        }
    }

    fun formatCurrency(amount: Double): String {
        return NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }.format(amount.toLong())
    }

    suspend fun getCurrencySymbol(context: Context): String {
        return try {
            val dataStore = androidx.datastore.preferences.preferencesDataStore(name = "settings").getValue(context, String::javaClass)
            dataStore.data.map { prefs ->
                prefs[stringPreferencesKey("currency")] ?: "₹"
            }.first()
        } catch (e: Exception) {
            "₹"
        }
    }

    fun startOfDay(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun endOfDay(): Long = startOfDay() + (24 * 60 * 60 * 1000) - 1

    fun startOfWeek(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun startOfMonth(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    suspend fun getTodayExpenses(context: Context): List<ExpenseEntity> {
        val db = AppDatabase.getDatabase(context)
        return db.expenseDao().getExpensesByDateRange(startOfDay(), endOfDay()).first()
    }

    suspend fun getWeekExpenses(context: Context): List<ExpenseEntity> {
        val db = AppDatabase.getDatabase(context)
        return db.expenseDao().getExpensesByDateRange(startOfWeek(), endOfDay()).first()
    }

    suspend fun getMonthExpenses(context: Context): List<ExpenseEntity> {
        val db = AppDatabase.getDatabase(context)
        return db.expenseDao().getExpensesByDateRange(startOfMonth(), endOfDay()).first()
    }

    suspend fun getRecentExpenses(context: Context, limit: Int = 5): List<ExpenseEntity> {
        val db = AppDatabase.getDatabase(context)
        val all = db.expenseDao().getAllExpenses().first()
        return all.take(limit)
    }

    suspend fun getMonthlyBudgetInfo(context: Context): BudgetInfo? {
        val db = AppDatabase.getDatabase(context)
        val budget = db.budgetDao().getOverallBudgetByPeriod("MONTHLY") ?: return null
        val spent = getMonthExpenses(context).sumOf { it.amount.toDouble() }
        return BudgetInfo(
            limit = budget.limit,
            spent = spent,
            remaining = budget.limit - spent,
            progress = if (budget.limit > 0) (spent / budget.limit).coerceIn(0.0, 1.0) else 0.0
        )
    }

    data class BudgetInfo(
        val limit: Double,
        val spent: Double,
        val remaining: Double,
        val progress: Double
    )
}
