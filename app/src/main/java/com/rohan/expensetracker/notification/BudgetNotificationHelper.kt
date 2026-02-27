package com.rohan.expensetracker.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.rohan.expensetracker.MainActivity
import com.rohan.expensetracker.R
import com.rohan.expensetracker.domain.model.Budget

object BudgetNotificationHelper {

    private const val CHANNEL_ID = "budget_alerts"
    private const val CHANNEL_NAME = "Budget Alerts"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when spending exceeds budget limits"
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    fun showBudgetExceededNotification(context: Context, periodLabel: String, budget: Budget, currency: String) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val spentFormatted = String.format("%.0f", budget.spent)
        val limitFormatted = String.format("%.0f", budget.limit)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("⚠️ $periodLabel Budget Exceeded!")
            .setContentText("You've spent $currency$spentFormatted of your $currency$limitFormatted $periodLabel budget")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("You've spent $currency$spentFormatted of your $currency$limitFormatted ${periodLabel.lowercase()} budget. Consider reviewing your expenses.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // Use different IDs for different budget periods
        val notificationId = when (periodLabel) {
            "Daily" -> 1001
            "Weekly" -> 1002
            "Monthly" -> 1003
            else -> 1000
        }
        notificationManager.notify(notificationId, notification)
    }
}
