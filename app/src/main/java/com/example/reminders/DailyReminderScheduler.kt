package com.example.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.R
import com.example.data.DailyReminderEntity
import java.util.Calendar

object DailyReminderScheduler {
  const val CHANNEL_ID = "awaaz_daily_reminders"
  const val EXTRA_REMINDER_ID = "extra_reminder_id"
  const val EXTRA_TITLE = "extra_title"
  const val EXTRA_MESSAGE = "extra_message"
  const val EXTRA_HOUR = "extra_hour"
  const val EXTRA_MINUTE = "extra_minute"

  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
      val existing = manager.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          context.getString(R.string.notification_channel_reminders),
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = context.getString(R.string.notification_channel_reminders_desc)
          enableVibration(true)
        }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun computeNextTriggerMillis(
    hour: Int,
    minute: Int,
    nowMillis: Long = System.currentTimeMillis(),
  ): Long {
    val calendar = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
      set(Calendar.MINUTE, minute.coerceIn(0, 59))
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    if (calendar.timeInMillis <= nowMillis) {
      calendar.add(Calendar.DAY_OF_YEAR, 1)
    }
    return calendar.timeInMillis
  }

  fun scheduleReminder(context: Context, reminder: DailyReminderEntity) {
    ensureNotificationChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = buildPendingIntent(context, reminder)

    if (!reminder.isEnabled) {
      alarmManager.cancel(pendingIntent)
      return
    }

    val triggerAtMillis = computeNextTriggerMillis(reminder.hour, reminder.minute)
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
      } else {
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
      }
    }
  }

  fun cancelReminder(context: Context, reminder: DailyReminderEntity) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    alarmManager.cancel(buildPendingIntent(context, reminder))
  }

  private fun buildPendingIntent(context: Context, reminder: DailyReminderEntity): PendingIntent {
    val intent = Intent(context, DailyReminderReceiver::class.java).apply {
      putExtra(EXTRA_REMINDER_ID, reminder.id)
      putExtra(EXTRA_TITLE, reminder.title)
      putExtra(EXTRA_MESSAGE, reminder.message)
      putExtra(EXTRA_HOUR, reminder.hour)
      putExtra(EXTRA_MINUTE, reminder.minute)
    }
    val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    return PendingIntent.getBroadcast(
      context,
      reminder.id.hashCode(),
      intent,
      flags,
    )
  }
}
