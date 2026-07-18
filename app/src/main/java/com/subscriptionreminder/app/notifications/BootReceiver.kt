package com.subscriptionreminder.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.subscriptionreminder.app.data.SubscriptionRepository

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (
            intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            SubscriptionRepository(context).load().forEach {
                ReminderScheduler.schedule(context, it)
            }
        }
    }
}
