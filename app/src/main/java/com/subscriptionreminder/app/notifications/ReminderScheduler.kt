package com.subscriptionreminder.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.subscriptionreminder.app.data.Subscription
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    const val CHANNEL_ID = "subscription_reminders"
    const val EXTRA_TITLE = "title"
    const val EXTRA_BODY = "body"
    const val EXTRA_NOTIFICATION_ID = "notification_id"

    private data class Reminder(
        val key: String,
        val date: LocalDate,
        val title: String,
        val body: String
    )

    fun schedule(context: Context, subscription: Subscription) {
        cancel(context, subscription.id)
        val reminders = listOf(
            Reminder(
                "midpoint",
                subscription.midpointDate,
                "${subscription.name} 已使用一半周期",
                "现在确认一下，这项订阅是否仍然值得继续使用。"
            ),
            Reminder(
                "two-days",
                subscription.twoDaysBeforeDate,
                "${subscription.name} 将在 2 天后到期",
                "为续费或取消留出一点决定时间。"
            ),
            Reminder(
                "expiry",
                subscription.endDate,
                "${subscription.name} 今天到期",
                "这是本周期最后一次提醒。"
            )
        )

        reminders.forEach { reminder ->
            val triggerAt = reminder.date
                .atTime(LocalTime.of(10, 0))
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
            if (triggerAt > System.currentTimeMillis()) {
                setAlarm(context, subscription.id, reminder, triggerAt)
            }
        }
    }

    fun cancel(context: Context, subscriptionId: String) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        listOf("midpoint", "two-days", "expiry").forEach { key ->
            alarmManager.cancel(pendingIntent(context, subscriptionId, key, null))
        }
    }

    private fun setAlarm(context: Context, subscriptionId: String, reminder: Reminder, triggerAt: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pendingIntent = pendingIntent(context, subscriptionId, reminder.key, reminder)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    private fun pendingIntent(
        context: Context,
        subscriptionId: String,
        key: String,
        reminder: Reminder?
    ): PendingIntent {
        val requestCode = "$subscriptionId-$key".hashCode()
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = "com.subscriptionreminder.app.REMINDER.$subscriptionId.$key"
            reminder?.let {
                putExtra(EXTRA_TITLE, it.title)
                putExtra(EXTRA_BODY, it.body)
                putExtra(EXTRA_NOTIFICATION_ID, requestCode)
            }
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
