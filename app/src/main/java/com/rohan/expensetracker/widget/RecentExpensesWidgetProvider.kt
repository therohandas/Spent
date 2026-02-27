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
import java.text.SimpleDateFormat
import java.util.*

/**
 * Widget 4: Recent Expenses — last 3 expenses.
 */
class RecentExpensesGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val recent = WidgetDataHelper.getRecentExpenses(context, 3)
        val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
        val currency = WidgetDataHelper.getCurrencySymbol(context)

        val items = recent.map { expense ->
            RecentItem(
                title = expense.title,
                amount = "${currency}${WidgetDataHelper.formatAmount(expense.amount.toDouble())}",
                date = dateFormat.format(Date(expense.date))
            )
        }

        provideContent {
            RecentContent(items)
        }
    }
}

private data class RecentItem(val title: String, val amount: String, val date: String)

@Composable
private fun RecentContent(items: List<RecentItem>) {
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
                    text = "🧾",
                    style = TextStyle(fontSize = 18.sp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = "Recent Expenses",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFB0A8D0)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Spacer(modifier = GlanceModifier.height(14.dp))

            if (items.isEmpty()) {
                Text(
                    text = "No expenses yet",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF9990B8)),
                        fontSize = 14.sp
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = "Tap to add one →",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF7C6FE0)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            } else {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                text = item.title,
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = item.date,
                                style = TextStyle(
                                    color = ColorProvider(Color(0xFF8B80B0)),
                                    fontSize = 11.sp
                                )
                            )
                        }
                        Text(
                            text = item.amount,
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFE57373)),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    if (index < items.size - 1) {
                        Spacer(modifier = GlanceModifier.height(10.dp))
                    }
                }
            }
        }
    }
}

class RecentExpensesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RecentExpensesGlanceWidget()
}
