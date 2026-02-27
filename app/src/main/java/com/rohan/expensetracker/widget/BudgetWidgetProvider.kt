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
 * Widget 3: Budget Progress — monthly budget limit vs spent.
 */
class BudgetGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val budgetInfo = WidgetDataHelper.getMonthlyBudgetInfo(context)
        val currency = WidgetDataHelper.getCurrencySymbol(context)

        provideContent {
            BudgetContent(budgetInfo, currency)
        }
    }
}

@Composable
private fun BudgetContent(budgetInfo: WidgetDataHelper.BudgetInfo?, currency: String) {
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
                    text = "🎯",
                    style = TextStyle(fontSize = 18.sp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = "Monthly Budget",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFB0A8D0)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Spacer(modifier = GlanceModifier.height(12.dp))

            if (budgetInfo != null) {
                Text(
                    text = "${currency}${WidgetDataHelper.formatAmount(budgetInfo.spent)}",
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "of ${currency}${WidgetDataHelper.formatAmount(budgetInfo.limit)}",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF8B80B0)),
                        fontSize = 13.sp
                    )
                )

                Spacer(modifier = GlanceModifier.height(12.dp))

                // Progress bar background
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .cornerRadius(3.dp)
                        .background(ColorProvider(Color(0xFF2D2844)))
                ) {
                    val progressColor = if (budgetInfo.remaining < 0) Color(0xFFE57373) else Color(0xFF7C6FE0)
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .cornerRadius(3.dp)
                            .background(ColorProvider(progressColor))
                    ) {}
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                val remainingColor = if (budgetInfo.remaining < 0) Color(0xFFE57373) else Color(0xFF4ECDC4)
                val remainingText = if (budgetInfo.remaining < 0) 
                    "Over by ${currency}${WidgetDataHelper.formatAmount(-budgetInfo.remaining)}" 
                else 
                    "${currency}${WidgetDataHelper.formatAmount(budgetInfo.remaining)} remaining"
                Text(
                    text = remainingText,
                    style = TextStyle(
                        color = ColorProvider(remainingColor),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            } else {
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = "No budget set",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF9990B8)),
                        fontSize = 16.sp
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = "Tap to create one →",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF7C6FE0)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

class BudgetWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BudgetGlanceWidget()
}
