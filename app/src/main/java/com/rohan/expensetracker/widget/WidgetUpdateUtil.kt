package com.rohan.expensetracker.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll

/**
 * Utility to trigger updates for all home screen widgets at once.
 * Call this whenever expense data changes (add, edit, delete).
 */
object WidgetUpdateUtil {
    suspend fun refreshAllWidgets(context: Context) {
        try {
            QuickSpendGlanceWidget().updateAll(context)
            SummaryGlanceWidget().updateAll(context)
            BudgetGlanceWidget().updateAll(context)
            RecentExpensesGlanceWidget().updateAll(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
