package com.rohan.expensetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

/**
 * GitHub-style spending heatmap showing daily spending intensity over the past 3 months.
 */
@Composable
fun SpendingHeatmap(
    dailySpending: Map<Long, Double>, // date timestamp -> amount
    maxSpending: Double,
    modifier: Modifier = Modifier
) {
    val calendar = Calendar.getInstance()
    val today = calendar.timeInMillis
    calendar.add(Calendar.DAY_OF_YEAR, -90) // 90 days back
    val startDate = calendar.timeInMillis

    val weeks = mutableListOf<List<Pair<Long, Double>>>()
    val cal = Calendar.getInstance().apply { timeInMillis = startDate }

    // Fill days into weeks
    var currentWeek = mutableListOf<Pair<Long, Double>>()
    // Pad first week
    val startDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1
    repeat(startDayOfWeek) { currentWeek.add(Pair(-1L, 0.0)) }

    while (cal.timeInMillis <= today) {
        val dayStart = cal.timeInMillis
        val amount = findSpendingForDay(dailySpending, dayStart)
        currentWeek.add(Pair(dayStart, amount))
        if (currentWeek.size == 7) {
            weeks.add(currentWeek.toList())
            currentWeek = mutableListOf()
        }
        cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    if (currentWeek.isNotEmpty()) {
        weeks.add(currentWeek.toList())
    }

    val dayLabels = listOf("", "M", "", "W", "", "F", "")
    val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Spending Activity",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            // Day labels
            Column(
                modifier = Modifier.padding(end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                dayLabels.forEach { label ->
                    Box(
                        modifier = Modifier.size(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, fontSize = 7.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Grid
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                weeks.forEach { week ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        week.forEach { (date, amount) ->
                            val intensity = if (date < 0 || maxSpending == 0.0) 0f
                            else (amount / maxSpending).coerceIn(0.0, 1.0).toFloat()

                            val color = getHeatmapColor(intensity)
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(color)
                            )
                        }
                        // Pad incomplete weeks
                        repeat(7 - week.size) {
                            Box(modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        // Legend
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Less", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(4.dp))
            listOf(0f, 0.25f, 0.5f, 0.75f, 1.0f).forEach { intensity ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(getHeatmapColor(intensity))
                )
                Spacer(Modifier.width(2.dp))
            }
            Spacer(Modifier.width(4.dp))
            Text("More", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun getHeatmapColor(intensity: Float): Color {
    val primary = MaterialTheme.colorScheme.primary
    return if (intensity == 0f) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    } else {
        primary.copy(alpha = 0.15f + (intensity * 0.85f))
    }
}

private fun findSpendingForDay(dailySpending: Map<Long, Double>, dayTimestamp: Long): Double {
    val cal = Calendar.getInstance().apply { timeInMillis = dayTimestamp }
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    val dayStart = cal.timeInMillis

    return dailySpending.entries.find { entry ->
        val entryCal = Calendar.getInstance().apply { timeInMillis = entry.key }
        entryCal.set(Calendar.HOUR_OF_DAY, 0)
        entryCal.set(Calendar.MINUTE, 0)
        entryCal.set(Calendar.SECOND, 0)
        entryCal.set(Calendar.MILLISECOND, 0)
        entryCal.timeInMillis == dayStart
    }?.value ?: 0.0
}
