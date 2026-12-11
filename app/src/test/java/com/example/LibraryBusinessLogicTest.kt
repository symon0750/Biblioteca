package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppThemeMode
import com.example.data.LibraryRepository
import com.example.data.SharedPrefsThemePreferences
import com.example.data.local.LibraryDatabase
import com.example.domain.FixedTimeProvider
import com.example.domain.HistoryOperationType
import com.example.domain.LibraryDate
import com.example.domain.OperationResult
import com.example.domain.ReservationItem
import com.example.domain.SlotStatus
import com.example.domain.TimeSlotCatalog
import com.example.notifications.AndroidReminderScheduler
import com.example.notifications.ReminderScheduler
import com.example.notifications.ReservationReminderReceiver
import java.util.TimeZone
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

private class RecordingReminderScheduler : ReminderScheduler {
  data class ScheduledCall(
    val reservationId: Long,
    val roomName: String,
    val dateIso: String,
    val startHour: Int,
    val notificationId: Int,
    val triggerAtMillis: Long,
  )

  val scheduled = mutableListOf<ScheduledCall>()
  val immediateSent = mutableListOf<ReservationItem>()
  val cancelledIds = mutableListOf<Int>()
  var channelEnsured = false

  override fun ensureNotificationChannel() {
    channelEnsured = true
  }

  override fun hasNotificationPermission(): Boolean = true

  override fun scheduleReminder(
    reservation: ReservationItem,
    triggerAtMillis: Long,
  ) {
    scheduled.add(
      ScheduledCall(
        reservationId = reservation.id,
        roomName = reservation.roomName,
        dateIso = reservation.date.toIsoString(),
        startHour = reservation.startHour,
        notificationId = reservation.notificationId,
        triggerAtMillis = triggerAtMillis,
      )
    )
  }

  override fun showImmediateReminder(reservation: ReservationItem) {
    immediateSent.add(reservation)
  }

  override fun cancelReminder(notificationId: Int) {
    cancelledIds.add(notificationId)
  }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LibraryBusinessLogicTest {

  private lateinit var context: Context
  private lateinit var database: LibraryDatabase
  private lateinit var timeProvider: FixedTimeProvider
  private lateinit var scheduler: RecordingReminderScheduler
  private lateinit var repository: LibraryRepository

  private val tz = TimeZone.getTimeZone("America/Sao_Paulo")
  private val baseDate = LibraryDate(2026, 11, 27)

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    database = LibraryDatabase.createInMemory(context)
    timeProvider =
      FixedTimeProvider(
        fixedMillis = baseDate.toEpochMillis(7, 0, tz),
        timeZone = tz,
      )
    scheduler = RecordingReminderScheduler()
    repository = LibraryRepository(database, timeProvider, scheduler)
    runBlocking { repository.ensureInitialized(seedExamples = true) }
  }

  @After
  fun tearDown() {
    database.close()
  }

  @Test
  fun `inicializacao com 5 salas, 10 horarios incluindo 12h-13h, estados distribuidos e sem reservas ou historico`() =
    runBlocking {
      val rooms = repository.observeRooms().first()
      val reservations = repository.observeReservations().first()
      val history = repository.observeReservationHistory().first()
      val summaries = repository.observeRoomSummaries(baseDate).first()

      assertEquals(
        listOf("Sala 01", "Sala 02", "Sala 03", "Sala 04", "Sala 05"),
        rooms.map { it.name },
      )
      assertTrue(reservations.isEmpty())
      assertTrue(history.isEmpty())
      assertEquals(10, TimeSlotCatalog.dailySlots.size)
      assertTrue(TimeSlotCatalog.dailySlots.any { it.startHour == 12 && it.endHour == 13 })

      val sala1Slots = repository.getSlotsForRoomSnapshot(1, baseDate)
      assertEquals(10, sala1Slots.size)
      assertEquals(SlotStatus.FREE, sala1Slots.first { it.slot.startHour == 12 }.status)
      assertEquals(SlotStatus.RESERVED, sala1Slots.first { it.slot.startHour == 10 }.status)
      assertEquals(SlotStatus.OCCUPIED, sala1Slots.first { it.slot.startHour == 14 }.status)

      // Sala 05 possui todos os horários ocupados/reservados e não tem vaga livre
      assertTrue(summaries.first { it.roomId == 1 }.hasFreeSlot)
      assertFalse(summaries.first { it.roomId == 5 }.hasFreeSlot)
      assertEquals(SlotStatus.OCCUPIED, summaries.first { it.roomId == 5 }.status)
      assertNull(summaries.first { it.roomId == 5 }.nextFreeSlotLabel)
    }

  @Test
  fun `reserva no intervalo 12h-13h, bloqueio de conflito e atualizacao automatica do filtro de salas`() =
    runBlocking {
      // Sala 04 inicialmente tem 13h..17h livres. Vamos reservar os 5 horários livres da Sala 04
      val r13 = repository.reserveSlot(4, baseDate, 13)
      val r14 = repository.reserveSlot(4, baseDate, 14)
      val r15 = repository.reserveSlot(4, baseDate, 15)
      val r16 = repository.reserveSlot(4, baseDate, 16)
      val r17 = repository.reserveSlot(4, baseDate, 17)
      assertTrue(r13 is OperationResult.Success)
      assertTrue(r14 is OperationResult.Success)
      assertTrue(r15 is OperationResult.Success)
      assertTrue(r16 is OperationResult.Success)
      assertTrue(r17 is OperationResult.Success)

      // Agora Sala 04 não possui mais nenhum horário livre -> filtro real deve excluí-la
      val summariesFull = repository.observeRoomSummaries(baseDate).first()
      assertFalse(summariesFull.first { it.roomId == 4 }.hasFreeSlot)

      // Ao cancelar uma reserva da Sala 04, ela volta a ter disponibilidade real
      val cancelled = repository.cancelReservation((r17 as OperationResult.Success).data.id)
      assertTrue(cancelled is OperationResult.Success)
      val summariesAfterCancel = repository.observeRoomSummaries(baseDate).first()
      assertTrue(summariesAfterCancel.first { it.roomId == 4 }.hasFreeSlot)

      // Reserva válida em 12h - 13h na Sala 01 e bloqueio de duplicidade
      val noonResult = repository.reserveSlot(roomId = 1, date = baseDate, startHour = 12)
      assertTrue(noonResult is OperationResult.Success)
      val duplicateResult = repository.reserveSlot(roomId = 1, date = baseDate, startHour = 12)
      assertTrue(duplicateResult is OperationResult.Error)
    }

  @Test
  fun `nao inventa limite maximo de reservas por estudante`() = runBlocking {
    val r1 = repository.reserveSlot(1, baseDate, 8)
    val r2 = repository.reserveSlot(1, baseDate, 9)
    val r3 = repository.reserveSlot(2, baseDate, 8)
    val r4 = repository.reserveSlot(2, baseDate, 10)
    val r5 = repository.reserveSlot(3, baseDate, 9)

    assertTrue(r1 is OperationResult.Success)
    assertTrue(r2 is OperationResult.Success)
    assertTrue(r3 is OperationResult.Success)
    assertTrue(r4 is OperationResult.Success)
    assertTrue(r5 is OperationResult.Success)
    assertEquals(5, repository.getAllReservationsSnapshot().size)
  }

  @Test
  fun `historico registra reserva, reagendamento com horario anterior e novo, e cancelamento, ignorando falhas`() =
    runBlocking {
      // Tentativa inválida em horário ocupado (Sala 01, 14h) não entra no histórico
      val failedReserve = repository.reserveSlot(1, baseDate, 14)
      assertTrue(failedReserve is OperationResult.Error)
      assertTrue(repository.getReservationHistorySnapshot().isEmpty())

      // 1. Reserva válida
      val created =
        (repository.reserveSlot(1, baseDate, 12) as OperationResult.Success).data
      var history = repository.getReservationHistorySnapshot()
      assertEquals(1, history.size)
      assertEquals(HistoryOperationType.RESERVED, history[0].operationType)
      assertEquals("Sala 01", history[0].roomName)
      assertEquals("12h - 13h", history[0].timeRangeLabel)
      assertNull(history[0].previousTimeRangeLabel)
      assertTrue(history[0].occurredAtDisplay.isNotBlank())

      // Tentativa inválida de reagendamento para horário ocupado (14h) não gera histórico
      val failedReschedule = repository.rescheduleReservation(created.id, 14)
      assertTrue(failedReschedule is OperationResult.Error)
      assertEquals(1, repository.getReservationHistorySnapshot().size)

      // 2. Reagendamento válido (12h-13h -> 16h-17h)
      timeProvider.setNow(baseDate, 9, 15)
      val rescheduled =
        (repository.rescheduleReservation(created.id, 16) as OperationResult.Success)
          .data
      history = repository.getReservationHistorySnapshot()
      assertEquals(2, history.size)
      assertEquals(HistoryOperationType.RESCHEDULED, history[0].operationType)
      assertEquals("12h - 13h", history[0].previousTimeRangeLabel)
      assertEquals("16h - 17h", history[0].timeRangeLabel)
      assertTrue(history[0].occurredAtDisplay.contains("09:15"))

      // 3. Cancelamento válido
      timeProvider.setNow(baseDate, 10, 30)
      repository.cancelReservation(rescheduled.id)
      history = repository.getReservationHistorySnapshot()
      assertEquals(3, history.size)
      assertEquals(HistoryOperationType.CANCELLED, history[0].operationType)
      assertEquals("16h - 17h", history[0].timeRangeLabel)
      assertTrue(history[0].occurredAtDisplay.contains("10:30"))
      // Minhas Reservas permanece apenas com reservas ativas (vazia agora)
      assertTrue(repository.getAllReservationsSnapshot().isEmpty())
    }

  @Test
  fun `cancelamento remove reserva, libera slot futuro e cancela lembrete`() =
    runBlocking {
      val created =
        (repository.reserveSlot(1, baseDate, 15) as OperationResult.Success).data

      val cancelResult = repository.cancelReservation(created.id)
      assertTrue(cancelResult is OperationResult.Success)
      assertTrue(repository.getAllReservationsSnapshot().isEmpty())
      assertTrue(scheduler.cancelledIds.contains(created.notificationId))

      val slot15 =
        repository.getSlotsForRoomSnapshot(1, baseDate).first {
          it.slot.startHour == 15
        }
      assertEquals(SlotStatus.FREE, slot15.status)
    }

  @Test
  fun `reagendamento valido atualiza mesma reserva e destino ocupado ou reservado preserva original`() =
    runBlocking {
      val original =
        (repository.reserveSlot(2, baseDate, 10) as OperationResult.Success).data
      // Na Sala 02: 11h já está Reservada e 15h está Ocupada pelos dados iniciais

      val failReserved = repository.rescheduleReservation(original.id, 11)
      assertTrue(failReserved is OperationResult.Error)

      val failOccupied = repository.rescheduleReservation(original.id, 15)
      assertTrue(failOccupied is OperationResult.Error)

      val afterFailures = repository.getReservationById(original.id)!!
      assertEquals(10, afterFailures.startHour)
      assertEquals(11, afterFailures.endHour)

      // Reagendamento válido para 16h atualiza o mesmo registro sem duplicar
      val okResult = repository.rescheduleReservation(original.id, 16)
      assertTrue(okResult is OperationResult.Success)
      val updated = (okResult as OperationResult.Success).data
      assertEquals(original.id, updated.id)
      assertEquals(16, updated.startHour)
      assertEquals(17, updated.endHour)
      assertEquals(1, repository.getAllReservationsSnapshot().size)

      val slots = repository.getSlotsForRoomSnapshot(2, baseDate)
      assertEquals(SlotStatus.FREE, slots.first { it.slot.startHour == 10 }.status)
      assertEquals(
        SlotStatus.RESERVED,
        slots.first { it.slot.startHour == 16 }.status,
      )
    }

  @Test
  fun `horario anterior so volta a ficar livre se data e hora completas estiverem no futuro`() =
    runBlocking {
      // Reserva para 09h hoje na Sala 01 e 08h amanhã na Sala 02
      val todayRes =
        (repository.reserveSlot(1, baseDate, 9) as OperationResult.Success).data
      val tomorrow = baseDate.plusDays(1, tz)
      val tomorrowRes =
        (repository.reserveSlot(2, tomorrow, 8) as OperationResult.Success).data

      // Avança para 10h15 de hoje (09h de hoje já passou; 08h de amanhã está no futuro)
      timeProvider.setNow(baseDate, 10, 15)

      val resToday = repository.rescheduleReservation(todayRes.id, 15)
      assertTrue(resToday is OperationResult.Success)
      val todaySlot9 =
        repository.getSlotsForRoomSnapshot(1, baseDate).first {
          it.slot.startHour == 9
        }
      assertFalse(todaySlot9.isReservable)
      assertEquals(SlotStatus.OCCUPIED, todaySlot9.status)

      val resTomorrow = repository.rescheduleReservation(tomorrowRes.id, 16)
      assertTrue(resTomorrow is OperationResult.Success)
      val tomorrowSlot8 =
        repository.getSlotsForRoomSnapshot(2, tomorrow).first {
          it.slot.startHour == 8
        }
      assertTrue(tomorrowSlot8.isReservable)
      assertEquals(SlotStatus.FREE, tomorrowSlot8.status)
    }

  @Test
  fun `regras de agendamento, reagendamento, cancelamento e limite de 29 minutos`() =
    runBlocking {
      val res =
        (repository.reserveSlot(2, baseDate, 14) as OperationResult.Success).data
      assertEquals(1, scheduler.scheduled.size)
      assertEquals(
        baseDate.toEpochMillis(13, 30, tz),
        scheduler.scheduled.first().triggerAtMillis,
      )
      assertTrue(scheduler.immediateSent.isEmpty())

      // Faltando exatamente 30 minutos para 16h (15h30 -> 16h00)
      timeProvider.setNow(baseDate, 15, 30)
      val exact30 =
        (repository.rescheduleReservation(res.id, 16) as OperationResult.Success)
          .data
      assertTrue(scheduler.cancelledIds.contains(res.notificationId))
      assertEquals(2, scheduler.scheduled.size)
      assertEquals(
        baseDate.toEpochMillis(15, 30, tz),
        scheduler.scheduled.last().triggerAtMillis,
      )
      assertTrue(scheduler.immediateSent.isEmpty())
      assertFalse(exact30.reminderSent)

      // Faltando 29 minutos (16h31 para 17h00) -> envia imediatamente uma única vez
      timeProvider.setNow(baseDate, 16, 31)
      val under30 =
        (repository.rescheduleReservation(res.id, 17) as OperationResult.Success)
          .data
      assertEquals(1, scheduler.immediateSent.size)
      assertEquals(17, scheduler.immediateSent.first().startHour)
      assertTrue(under30.reminderSent)

      repository.cancelReservation(res.id)
      assertTrue(scheduler.cancelledIds.size >= 2)
    }

  @Test
  fun `notificacao real no AlarmManager e NotificationManager do Android e protecao do Receiver`() =
    runBlocking {
      val app = ApplicationProvider.getApplicationContext<Application>()
      Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

      val realScheduler = AndroidReminderScheduler(context)
      val realRepo = LibraryRepository(database, timeProvider, realScheduler)

      val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
      val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val shadowAlarm = Shadows.shadowOf(alarmManager)
      val shadowNotif = Shadows.shadowOf(notificationManager)

      val created =
        (realRepo.reserveSlot(2, baseDate, 14) as OperationResult.Success).data
      assertEquals(1, shadowAlarm.scheduledAlarms.size)

      val rescheduled =
        (realRepo.rescheduleReservation(created.id, 16) as OperationResult.Success)
          .data
      assertEquals(1, shadowAlarm.scheduledAlarms.size)

      // Broadcast antigo referente às 14h deve ser ignorado
      val receiver = ReservationReminderReceiver()
      val staleIntent =
        Intent(context, ReservationReminderReceiver::class.java).apply {
          action = AndroidReminderScheduler.ACTION_RESERVATION_REMINDER
          putExtra(AndroidReminderScheduler.EXTRA_RESERVATION_ID, created.id)
          putExtra(
            AndroidReminderScheduler.EXTRA_DATE_ISO,
            baseDate.toIsoString(),
          )
          putExtra(AndroidReminderScheduler.EXTRA_START_HOUR, 14)
        }
      receiver.onReceive(context, staleIntent)
      Thread.sleep(200)
      assertEquals(0, shadowNotif.allNotifications.size)

      // Faltando 29 min (16h31 para 17h00) -> notificação imediata aparece uma única vez com sala, data e horário
      timeProvider.setNow(baseDate, 16, 31)
      val urgent =
        (realRepo.reserveSlot(1, baseDate, 17) as OperationResult.Success).data
      assertNotNull(urgent)
      assertEquals(1, shadowNotif.allNotifications.size)
      val text =
        shadowNotif.allNotifications.first().extras
          .getCharSequence("android.text")
          ?.toString()
          .orEmpty()
      assertTrue(text.contains("30min para pegar sua sala: Sala 01"))
      assertTrue(text.contains("27/11/2026"))
      assertTrue(text.contains("17h - 18h"))

      // Disparo repetido para uma reserva que já enviou lembrete deve ser ignorado (sem duplicidade)
      val duplicateIntent =
        Intent(context, ReservationReminderReceiver::class.java).apply {
          action = AndroidReminderScheduler.ACTION_RESERVATION_REMINDER
          putExtra(AndroidReminderScheduler.EXTRA_RESERVATION_ID, urgent.id)
          putExtra(AndroidReminderScheduler.EXTRA_DATE_ISO, baseDate.toIsoString())
          putExtra(AndroidReminderScheduler.EXTRA_START_HOUR, 17)
        }
      receiver.onReceive(context, duplicateIntent)
      Thread.sleep(200)
      assertEquals(1, shadowNotif.allNotifications.size)

      // Cancela reserva 16h antes do envio -> alarme removido e disparo posterior não gera notificação
      realRepo.cancelReservation(rescheduled.id)
      assertEquals(0, shadowAlarm.scheduledAlarms.size)
      assertNull(repository.getReservationById(rescheduled.id))
      val cancelledIntent =
        Intent(context, ReservationReminderReceiver::class.java).apply {
          action = AndroidReminderScheduler.ACTION_RESERVATION_REMINDER
          putExtra(AndroidReminderScheduler.EXTRA_RESERVATION_ID, rescheduled.id)
          putExtra(AndroidReminderScheduler.EXTRA_DATE_ISO, baseDate.toIsoString())
          putExtra(AndroidReminderScheduler.EXTRA_START_HOUR, 16)
        }
      receiver.onReceive(context, cancelledIntent)
      Thread.sleep(200)
      assertEquals(1, shadowNotif.allNotifications.size)
    }

  @Test
  fun `persistencia de reservas, historico e preferencia de tema apos reiniciar`() {
    runBlocking {
      val dbName = "biblioteca_persistencia_v2_teste.db"
      context.deleteDatabase(dbName)

      val db1 =
        Room.databaseBuilder(context, LibraryDatabase::class.java, dbName)
          .allowMainThreadQueries()
          .build()
      val repo1 = LibraryRepository(db1, timeProvider, scheduler)
      repo1.ensureInitialized()
      val saved =
        (repo1.reserveSlot(1, baseDate, 12) as OperationResult.Success).data
      repo1.rescheduleReservation(saved.id, 15)
      db1.close()

      // Reabre banco simulando reinício do aplicativo
      val db2 =
        Room.databaseBuilder(context, LibraryDatabase::class.java, dbName)
          .allowMainThreadQueries()
          .build()
      val repo2 = LibraryRepository(db2, timeProvider, scheduler)
      repo2.ensureInitialized()
      val loaded = repo2.getAllReservationsSnapshot()
      val loadedHistory = repo2.getReservationHistorySnapshot()

      assertEquals(1, loaded.size)
      assertEquals(saved.id, loaded.first().id)
      assertEquals(15, loaded.first().startHour)
      assertEquals(2, loadedHistory.size)
      assertEquals(HistoryOperationType.RESCHEDULED, loadedHistory[0].operationType)
      assertEquals("12h - 13h", loadedHistory[0].previousTimeRangeLabel)
      assertEquals("15h - 16h", loadedHistory[0].timeRangeLabel)
      assertEquals(HistoryOperationType.RESERVED, loadedHistory[1].operationType)

      db2.close()
      context.deleteDatabase(dbName)

      // Preferência de tema persiste em SharedPreferences entre instâncias
      val prefs1 = SharedPrefsThemePreferences(context)
      prefs1.setThemeMode(AppThemeMode.DARK)
      val prefs2 = SharedPrefsThemePreferences(context)
      assertEquals(AppThemeMode.DARK, prefs2.themeMode.value)
      prefs2.setThemeMode(AppThemeMode.LIGHT)
      val prefs3 = SharedPrefsThemePreferences(context)
      assertEquals(AppThemeMode.LIGHT, prefs3.themeMode.value)
    }
  }
}
