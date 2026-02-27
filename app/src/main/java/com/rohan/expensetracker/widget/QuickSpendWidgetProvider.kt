package com.rohan.expensetracker.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.rohan.expensetracker.MainActivity
import com.rohan.expensetracker.R
import androidx.glance.appwidget.cornerRadius
import androidx.compose.ui.graphics.Color

/**
 * Widget 1: Quick Spend — compact card showing today's total + expense count.
 */
class QuickSpendGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val todayExpenses = WidgetDataHelper.getTodayExpenses(context)
        val todayTotal = todayExpenses.sumOf { it.amount.toDouble() }
        val count = todayExpenses.size
        val currency = WidgetDataHelper.getCurrencySymbol(context)

        provideContent {
            QuickSpendContent(
                amount = "${currency}${WidgetDataHelper.formatAmount(todayTotal)}",
                count = "$count expenses today"
            )
        }
    }
}

@Composable
private fun QuickSpendContent(amount: String, count: String) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(ColorProvider(Color(0xFF1E1B2E)))
            .clickable(actionStartActivity<MainActivity>())
            .padding(20.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "💸",
                    style = TextStyle(fontSize = 18.sp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = "Today's Spending",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFB0A8D0)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = amount,
                style = TextStyle(
                    color = ColorProvider(Color.White),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = count,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF8B80B0)),
                    fontSize = 12.sp
                )
            )
        }
    }
}

class QuickSpendWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickSpendGlanceWidget()
}
