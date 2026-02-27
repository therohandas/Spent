package com.rohan.expensetracker.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Re-schedule any pending notifications after device reboot
            // This would typically reschedule recurring expense reminders
        }
    }
}
