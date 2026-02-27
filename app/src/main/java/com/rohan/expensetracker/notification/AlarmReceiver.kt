package com.rohan.expensetracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.rohan.expensetracker.ExpenseTrackerApp
import com.rohan.expensetracker.R

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Expense Reminder"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "You have a recurring expense due"
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 0)
        
        showNotification(context, title, message, notificationId)
    }
    
    private fun showNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int
    ) {
        val notification = NotificationCompat.Builder(context, ExpenseTrackerApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.wallet_logo)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (e: SecurityException) {
            // Handle permission not granted
        }
    }
    
    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
