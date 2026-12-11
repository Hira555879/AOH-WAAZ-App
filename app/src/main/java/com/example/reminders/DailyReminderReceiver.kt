package com.example.reminders

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.DailyReminderEntity

class DailyReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val reminderId = intent.getStringExtra(DailyReminderScheduler.EXTRA_REMINDER_ID) ?: "awaaz_reminder"
    val title = intent.getStringExtra(DailyReminderScheduler.EXTRA_TITLE) ?: "AWAAZ Daily Check-In"
    val message = intent.getStringExtra(DailyReminderScheduler.EXTRA_MESSAGE)
      ?: "Take a quiet minute to breathe, hydrate, and check in with yourself."
    val hour = intent.getIntExtra(DailyReminderScheduler.EXTRA_HOUR, 9)
    val minute = intent.getIntExtra(DailyReminderScheduler.EXTRA_MINUTE, 0)

    DailyReminderScheduler.ensureNotificationChannel(context)

    val canPost = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }

    if (canPost) {
      val launchIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
      val contentIntent = PendingIntent.getActivity(
        context,
        reminderId.hashCode(),
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

      val notification = NotificationCompat.Builder(context, DailyReminderScheduler.CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher_round)
        .setContentTitle(title)
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(contentIntent)
        .setAutoCancel(true)
        .build()

      runCatching {
        NotificationManagerCompat.from(context).notify(reminderId.hashCode(), notification)
      }
    }

    // Reschedule next day's reminder automatically
    DailyReminderScheduler.scheduleReminder(
      context,
      DailyReminderEntity(
        id = reminderId,
        userUid = "",
        title = title,
        message = message,
        hour = hour,
        minute = minute,
        isEnabled = true,
      ),
    )
  }
}
