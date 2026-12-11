package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.ReservationItem

interface ReminderScheduler {
  fun ensureNotificationChannel()

  fun hasNotificationPermission(): Boolean

  fun scheduleReminder(reservation: ReservationItem, triggerAtMillis: Long)

  fun showImmediateReminder(reservation: ReservationItem)

  fun cancelReminder(notificationId: Int)
}

class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {

  override fun ensureNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val existing = manager.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        val channel =
          NotificationChannel(
              CHANNEL_ID,
              context.getString(R.string.notification_channel_name),
              NotificationManager.IMPORTANCE_HIGH,
            )
            .apply {
              description =
                context.getString(R.string.notification_channel_description)
            }
        manager.createNotificationChannel(channel)
      }
    }
  }

  override fun hasNotificationPermission(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  override fun scheduleReminder(
    reservation: ReservationItem,
    triggerAtMillis: Long,
  ) {
    ensureNotificationChannel()
    val alarmManager =
      context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntent(reservation)

    val canExact =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        alarmManager.canScheduleExactAlarms()
      } else {
        true
      }

    if (canExact) {
      alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerAtMillis,
        pendingIntent,
      )
    } else {
      alarmManager.setAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerAtMillis,
        pendingIntent,
      )
    }
  }

  override fun showImmediateReminder(reservation: ReservationItem) {
    postNotification(context, reservation)
  }

  override fun cancelReminder(notificationId: Int) {
    val alarmManager =
      context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, ReservationReminderReceiver::class.java).apply {
        action = ACTION_RESERVATION_REMINDER
      }
    val existingPendingIntent =
      PendingIntent.getBroadcast(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (existingPendingIntent != null) {
      alarmManager.cancel(existingPendingIntent)
      existingPendingIntent.cancel()
    }
    NotificationManagerCompat.from(context).cancel(notificationId)
  }

  private fun buildPendingIntent(reservation: ReservationItem): PendingIntent {
    val intent =
      Intent(context, ReservationReminderReceiver::class.java).apply {
        action = ACTION_RESERVATION_REMINDER
        putExtra(EXTRA_RESERVATION_ID, reservation.id)
        putExtra(EXTRA_DATE_ISO, reservation.date.toIsoString())
        putExtra(EXTRA_START_HOUR, reservation.startHour)
        putExtra(EXTRA_NOTIFICATION_ID, reservation.notificationId)
      }
    return PendingIntent.getBroadcast(
      context,
      reservation.notificationId,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  companion object {
    const val CHANNEL_ID = "reservas_lembretes"
    const val ACTION_RESERVATION_REMINDER =
      "com.example.notifications.ACTION_RESERVATION_REMINDER"
    const val EXTRA_RESERVATION_ID = "extra_reservation_id"
    const val EXTRA_DATE_ISO = "extra_date_iso"
    const val EXTRA_START_HOUR = "extra_start_hour"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun buildReminderText(reservation: ReservationItem): String =
      "30min para pegar sua sala: ${reservation.roomName} (${reservation.dateDisplay}, ${reservation.timeRangeLabel})"

    fun postNotification(context: Context, reservation: ReservationItem) {
      if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
          ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
          ) != PackageManager.PERMISSION_GRANTED
      ) {
        return
      }

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager =
          context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
          val channel =
            NotificationChannel(
              CHANNEL_ID,
              context.getString(R.string.notification_channel_name),
              NotificationManager.IMPORTANCE_HIGH,
            )
          manager.createNotificationChannel(channel)
        }
      }

      val openAppIntent =
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val contentPendingIntent =
        PendingIntent.getActivity(
          context,
          reservation.notificationId,
          openAppIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val message = buildReminderText(reservation)
      val notification =
        NotificationCompat.Builder(context, CHANNEL_ID)
          .setSmallIcon(R.drawable.ic_notification_book)
          .setContentTitle(context.getString(R.string.app_name))
          .setContentText(message)
          .setStyle(NotificationCompat.BigTextStyle().bigText(message))
          .setPriority(NotificationCompat.PRIORITY_HIGH)
          .setAutoCancel(true)
          .setContentIntent(contentPendingIntent)
          .build()

      try {
        NotificationManagerCompat.from(context)
          .notify(reservation.notificationId, notification)
      } catch (_: SecurityException) {
        // Permissão revogada; não interrompe o funcionamento do aplicativo.
      }
    }
  }
}
