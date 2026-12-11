package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.BibliotecaApplication
import com.example.data.local.LibraryDatabase
import com.example.domain.LibraryDate
import com.example.domain.ReservationItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReservationReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != AndroidReminderScheduler.ACTION_RESERVATION_REMINDER) {
      return
    }

    val reservationId =
      intent.getLongExtra(AndroidReminderScheduler.EXTRA_RESERVATION_ID, -1L)
    val expectedDateIso =
      intent.getStringExtra(AndroidReminderScheduler.EXTRA_DATE_ISO)
    val expectedStartHour =
      intent.getIntExtra(AndroidReminderScheduler.EXTRA_START_HOUR, -1)

    if (reservationId <= 0L || expectedDateIso == null || expectedStartHour < 0) {
      return
    }

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val app = context.applicationContext as? BibliotecaApplication
        val db = app?.database ?: LibraryDatabase.create(context)
        val dao = db.reservationDao()
        val entity = dao.getById(reservationId) ?: return@launch

        // Protege contra disparos antigos após cancelamento ou reagendamento.
        if (
          entity.dateIso != expectedDateIso ||
            entity.startHour != expectedStartHour ||
            entity.reminderSent
        ) {
          return@launch
        }

        dao.updateReminderSent(entity.id, true)
        val item =
          ReservationItem(
            id = entity.id,
            roomId = entity.roomId,
            roomName = entity.roomName,
            date = LibraryDate.fromIsoString(entity.dateIso),
            startHour = entity.startHour,
            endHour = entity.endHour,
            reminderSent = true,
            notificationId = entity.notificationId,
          )
        AndroidReminderScheduler.postNotification(context, item)
      } finally {
        pendingResult.finish()
      }
    }
  }
}
