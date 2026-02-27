package com.rohan.expensetracker.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.cornerRadius
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.rohan.expensetracker.MainActivity

/**
 * Widget 2: Spending Summary — today / this week / this month totals.
 */
class SummaryGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val todayTotal = WidgetDataHelper.getTodayExpenses(context).sumOf { it.amount.toDouble() }
        val weekTotal = WidgetDataHelper.getWeekExpenses(context).sumOf { it.amount.toDouble() }
        val monthTotal = WidgetDataHelper.getMonthExpenses(context).sumOf { it.amount.toDouble() }
        val currency = WidgetDataHelper.getCurrencySymbol(context)

        provideContent {
            SummaryContent(
                today = "${currency}${WidgetDataHelper.formatAmount(todayTotal)}",
                week = "${currency}${WidgetDataHelper.formatAmount(weekTotal)}",
                month = "${currency}${WidgetDataHelper.formatAmount(monthTotal)}"
            )
        }
    }
}

@Composable
private fun SummaryContent(today: String, week: String, month: String) {
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(ColorProvider(Color(0xFF1E1B2E)))
            .clickable(actionStartActivity<MainActivity>())
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "📊",
                    style = TextStyle(fontSize = 18.sp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = "Spending Summary",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFB0A8D0)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Spacer(modifier = GlanceModifier.height(14.dp))

            SummaryRow("Today", today, Color(0xFF7C6FE0))
            Spacer(modifier = GlanceModifier.height(10.dp))
            SummaryRow("This Week", week, Color(0xFF5B8CF0))
            Spacer(modifier = GlanceModifier.height(10.dp))
            SummaryRow("This Month", month, Color(0xFF4ECDC4))
        }
    }
}

@Composable
private fun SummaryRow(label: String, amount: String, accentColor: Color) {
    Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Accent dot
        Box(
            modifier = GlanceModifier
                .size(8.dp)
                .cornerRadius(4.dp)
                .background(ColorProvider(accentColor))
        ) {}
        Spacer(modifier = GlanceModifier.width(10.dp))
        Text(
            text = label,
            modifier = GlanceModifier.defaultWeight(),
            style = TextStyle(
                color = ColorProvider(Color(0xFF9990B8)),
                fontSize = 13.sp
            )
        )
        Text(
            text = amount,
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

class SummaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SummaryGlanceWidget()
}
