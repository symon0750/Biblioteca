package com.example.data

import androidx.room.withTransaction
import com.example.data.local.BlockedSlotEntity
import com.example.data.local.LibraryDatabase
import com.example.data.local.ReservationEntity
import com.example.data.local.ReservationHistoryEntity
import com.example.data.local.StudyRoomEntity
import com.example.domain.HistoryOperationType
import com.example.domain.LibraryDate
import com.example.domain.OperationResult
import com.example.domain.ReservationHistoryItem
import com.example.domain.ReservationItem
import com.example.domain.ReservationRulesConfig
import com.example.domain.RoomSlotItem
import com.example.domain.SlotStatus
import com.example.domain.StudyRoomSummary
import com.example.domain.TimeProvider
import com.example.domain.TimeSlotCatalog
import com.example.notifications.ReminderScheduler
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class LibraryRepository(
  private val database: LibraryDatabase,
  private val timeProvider: TimeProvider,
  private val reminderScheduler: ReminderScheduler,
) {
  private val roomDao = database.studyRoomDao()
  private val reservationDao = database.reservationDao()
  private val blockedSlotDao = database.blockedSlotDao()
  private val historyDao = database.reservationHistoryDao()

  fun defaultConsultDate(): LibraryDate {
    val today = timeProvider.today()
    val lastSlotStartMillis =
      today.toEpochMillis(17, 0, timeProvider.timeZone)
    return if (timeProvider.nowMillis() < lastSlotStartMillis) {
      today
    } else {
      today.plusDays(1, timeProvider.timeZone)
    }
  }

  suspend fun ensureInitialized(seedExamples: Boolean = true) {
    roomDao.insertAll(LibraryDatabase.defaultRooms)
    reminderScheduler.ensureNotificationChannel()

    if (seedExamples && blockedSlotDao.getCount() == 0) {
      val initialDate = defaultConsultDate()
      val nextDate = initialDate.plusDays(1, timeProvider.timeZone)
      val seedList =
        buildExampleSeedSlots(initialDate) + buildExampleSeedSlots(nextDate)
      blockedSlotDao.insertAllIgnore(seedList)
    }
  }

  fun observeRooms(): Flow<List<StudyRoomEntity>> = roomDao.observeRooms()

  fun observeReservations(): Flow<List<ReservationItem>> =
    reservationDao.observeAllReservations().map { entities ->
      entities.map { it.toDomain() }
    }

  fun observeReservationHistory(): Flow<List<ReservationHistoryItem>> =
    historyDao.observeHistory().map { entities ->
      entities.map { it.toDomain() }
    }

  suspend fun getReservationHistorySnapshot(): List<ReservationHistoryItem> =
    historyDao.getAllHistory().map { it.toDomain() }

  fun observeRoomSummaries(date: LibraryDate): Flow<List<StudyRoomSummary>> =
    combine(
      roomDao.observeRooms(),
      reservationDao.observeAllReservations(),
      blockedSlotDao.observeAllBlockedSlots(),
    ) { rooms, reservations, blockedSlots ->
      val now = timeProvider.nowMillis()
      val today = timeProvider.today()
      val currentHour = currentHourOfDay(now)
      val dateIso = date.toIsoString()

      rooms.map { room ->
        val slots =
          computeRoomSlots(
            roomId = room.id,
            date = date,
            reservations = reservations,
            blockedSlots = blockedSlots,
            nowMillis = now,
          )
        val nextFree = slots.firstOrNull { it.isReservable }?.slot?.label
        val hasFreeSlot = nextFree != null
        val currentSlot =
          if (date == today) {
            slots.firstOrNull { it.slot.startHour == currentHour }
          } else {
            null
          }
        val currentExternalBlock =
          blockedSlots.firstOrNull {
            it.roomId == room.id &&
              it.dateIso == dateIso &&
              it.startHour == currentHour
          }
        val summaryStatus =
          when {
            currentSlot?.status == SlotStatus.RESERVED -> SlotStatus.RESERVED
            currentExternalBlock != null ->
              if (currentExternalBlock.status == SlotStatus.RESERVED.name) {
                SlotStatus.RESERVED
              } else {
                SlotStatus.OCCUPIED
              }
            hasFreeSlot -> SlotStatus.FREE
            else -> SlotStatus.OCCUPIED
          }
        StudyRoomSummary(
          roomId = room.id,
          roomName = room.name,
          status = summaryStatus,
          nextFreeSlotLabel = nextFree,
          hasFreeSlot = hasFreeSlot,
        )
      }
    }

  fun observeSlotsForRoom(
    roomId: Int,
    date: LibraryDate,
    rescheduleOwnerId: Long? = null,
  ): Flow<List<RoomSlotItem>> =
    combine(
      reservationDao.observeAllReservations(),
      blockedSlotDao.observeAllBlockedSlots(),
    ) { reservations, blockedSlots ->
      computeRoomSlots(
        roomId = roomId,
        date = date,
        reservations = reservations,
        blockedSlots = blockedSlots,
        nowMillis = timeProvider.nowMillis(),
        rescheduleOwnerId = rescheduleOwnerId,
      )
    }

  suspend fun getSlotsForRoomSnapshot(
    roomId: Int,
    date: LibraryDate,
    rescheduleOwnerId: Long? = null,
  ): List<RoomSlotItem> {
    val reservations = reservationDao.getForRoomAndDate(roomId, date.toIsoString())
    val blockedSlots = blockedSlotDao.getForRoomAndDate(roomId, date.toIsoString())
    return computeRoomSlots(
      roomId = roomId,
      date = date,
      reservations = reservations,
      blockedSlots = blockedSlots,
      nowMillis = timeProvider.nowMillis(),
      rescheduleOwnerId = rescheduleOwnerId,
    )
  }

  suspend fun getReservationById(id: Long): ReservationItem? =
    reservationDao.getById(id)?.toDomain()

  suspend fun getAllReservationsSnapshot(): List<ReservationItem> =
    reservationDao.getAllReservations().map { it.toDomain() }

  suspend fun setBlockedSlot(
    roomId: Int,
    date: LibraryDate,
    startHour: Int,
    status: SlotStatus = SlotStatus.OCCUPIED,
  ) {
    blockedSlotDao.upsert(
      BlockedSlotEntity(
        roomId = roomId,
        dateIso = date.toIsoString(),
        startHour = startHour,
        reason = status.labelPtBr,
        status = status.name,
      )
    )
  }

  suspend fun clearBlockedSlot(
    roomId: Int,
    date: LibraryDate,
    startHour: Int,
  ) {
    blockedSlotDao.deleteBlockedSlot(roomId, date.toIsoString(), startHour)
  }

  suspend fun reserveSlot(
    roomId: Int,
    date: LibraryDate,
    startHour: Int,
  ): OperationResult<ReservationItem> {
    val slotDef =
      TimeSlotCatalog.findByStartHour(startHour)
        ?: return OperationResult.Error("Horário inválido.")

    val nowMillis = timeProvider.nowMillis()
    val startMillis =
      date.toEpochMillis(slotDef.startHour, 0, timeProvider.timeZone)
    if (startMillis <= nowMillis) {
      return OperationResult.Error(
        "Não é possível reservar um horário que já passou."
      )
    }

    val dateIso = date.toIsoString()

    // Se no futuro existir um limite máximo definido, ele será avaliado aqui.
    val maxLimit = ReservationRulesConfig.maxActiveReservationsPerStudent
    if (maxLimit != null) {
      val activeCount = reservationDao.getAllReservations().size
      if (activeCount >= maxLimit) {
        return OperationResult.Error("Limite de reservas atingido.")
      }
    }

    val insertedEntity =
      database.withTransaction {
        val room =
          roomDao.getRoomById(roomId)
            ?: return@withTransaction OperationResult.Error(
              "Sala não encontrada."
            )

        val blocked = blockedSlotDao.findBlockedSlot(roomId, dateIso, startHour)
        if (blocked != null) {
          val msg =
            if (blocked.status == SlotStatus.RESERVED.name) {
              "Este horário já está reservado."
            } else {
              "Este horário está ocupado e não pode ser reservado."
            }
          return@withTransaction OperationResult.Error(msg)
        }

        if (reservationDao.findBySlot(roomId, dateIso, startHour) != null) {
          return@withTransaction OperationResult.Error(
            "Este horário já está reservado."
          )
        }

        val initialEntity =
          ReservationEntity(
            roomId = room.id,
            roomName = room.name,
            dateIso = dateIso,
            startHour = slotDef.startHour,
            endHour = slotDef.endHour,
            reminderSent = false,
            notificationId = 0,
            createdAtMillis = nowMillis,
            updatedAtMillis = nowMillis,
          )

        val newId = reservationDao.insert(initialEntity)
        val notifId = newId.toInt()
        val withNotif = initialEntity.copy(id = newId, notificationId = notifId)
        reservationDao.update(withNotif)

        historyDao.insert(
          ReservationHistoryEntity(
            roomName = room.name,
            reservationDateIso = dateIso,
            startHour = slotDef.startHour,
            endHour = slotDef.endHour,
            previousStartHour = null,
            previousEndHour = null,
            operationType = HistoryOperationType.RESERVED.name,
            occurredAtMillis = nowMillis,
          )
        )

        OperationResult.Success(withNotif)
      }

    return when (insertedEntity) {
      is OperationResult.Error -> insertedEntity
      is OperationResult.Success -> {
        val savedItem = applyReminderPolicy(insertedEntity.data, startMillis, nowMillis)
        OperationResult.Success(savedItem)
      }
    }
  }

  suspend fun cancelReservation(reservationId: Long): OperationResult<Unit> {
    val nowMillis = timeProvider.nowMillis()
    val cancelled =
      database.withTransaction {
        val existing =
          reservationDao.getById(reservationId)
            ?: return@withTransaction OperationResult.Error(
              "Reserva não encontrada."
            )

        reservationDao.deleteById(existing.id)
        historyDao.insert(
          ReservationHistoryEntity(
            roomName = existing.roomName,
            reservationDateIso = existing.dateIso,
            startHour = existing.startHour,
            endHour = existing.endHour,
            previousStartHour = null,
            previousEndHour = null,
            operationType = HistoryOperationType.CANCELLED.name,
            occurredAtMillis = nowMillis,
          )
        )
        OperationResult.Success(existing)
      }

    return when (cancelled) {
      is OperationResult.Error -> cancelled
      is OperationResult.Success -> {
        val existing = cancelled.data
        val notifId =
          if (existing.notificationId > 0) existing.notificationId
          else existing.id.toInt()
        reminderScheduler.cancelReminder(notifId)
        OperationResult.Success(Unit)
      }
    }
  }

  suspend fun rescheduleReservation(
    reservationId: Long,
    newStartHour: Int,
  ): OperationResult<ReservationItem> {
    val slotDef =
      TimeSlotCatalog.findByStartHour(newStartHour)
        ?: return OperationResult.Error("Horário inválido.")

    val nowMillis = timeProvider.nowMillis()

    val txResult =
      database.withTransaction {
        val existing =
          reservationDao.getById(reservationId)
            ?: return@withTransaction OperationResult.Error(
              "Reserva original não encontrada."
            )

        if (existing.startHour == newStartHour) {
          return@withTransaction OperationResult.Error(
            "Selecione um horário diferente do atual para remarcar."
          )
        }

        val date = LibraryDate.fromIsoString(existing.dateIso)
        val newStartMillis =
          date.toEpochMillis(slotDef.startHour, 0, timeProvider.timeZone)
        if (newStartMillis <= nowMillis) {
          return@withTransaction OperationResult.Error(
            "Não é possível remarcar para um horário que já passou."
          )
        }

        val blocked =
          blockedSlotDao.findBlockedSlot(
            existing.roomId,
            existing.dateIso,
            newStartHour,
          )
        if (blocked != null) {
          val msg =
            if (blocked.status == SlotStatus.RESERVED.name) {
              "O horário selecionado já está reservado. Sua reserva original foi mantida."
            } else {
              "O horário selecionado está ocupado. Sua reserva original foi mantida."
            }
          return@withTransaction OperationResult.Error(msg)
        }

        val conflict =
          reservationDao.findBySlot(existing.roomId, existing.dateIso, newStartHour)
        if (conflict != null) {
          return@withTransaction OperationResult.Error(
            "O horário selecionado já está reservado. Sua reserva original foi mantida."
          )
        }

        val notifId =
          if (existing.notificationId > 0) existing.notificationId
          else existing.id.toInt()

        val updatedEntity =
          existing.copy(
            startHour = slotDef.startHour,
            endHour = slotDef.endHour,
            reminderSent = false,
            notificationId = notifId,
            updatedAtMillis = nowMillis,
          )
        reservationDao.update(updatedEntity)

        historyDao.insert(
          ReservationHistoryEntity(
            roomName = existing.roomName,
            reservationDateIso = existing.dateIso,
            startHour = slotDef.startHour,
            endHour = slotDef.endHour,
            previousStartHour = existing.startHour,
            previousEndHour = existing.endHour,
            operationType = HistoryOperationType.RESCHEDULED.name,
            occurredAtMillis = nowMillis,
          )
        )

        OperationResult.Success(updatedEntity to newStartMillis)
      }

    return when (txResult) {
      is OperationResult.Error -> txResult
      is OperationResult.Success -> {
        val (updatedEntity, newStartMillis) = txResult.data
        // Cancela o lembrete antigo antes de programar ou enviar o novo.
        reminderScheduler.cancelReminder(updatedEntity.notificationId)
        val finalItem = applyReminderPolicy(updatedEntity, newStartMillis, nowMillis)
        OperationResult.Success(finalItem)
      }
    }
  }

  private suspend fun applyReminderPolicy(
    entity: ReservationEntity,
    startMillis: Long,
    nowMillis: Long,
  ): ReservationItem {
    val leadMillis = ReservationRulesConfig.REMINDER_LEAD_MINUTES * 60_000L
    val remainingMillis = startMillis - nowMillis
    val triggerAtMillis = startMillis - leadMillis
    val domainItem = entity.toDomain()

    return if (remainingMillis in 1 until leadMillis) {
      if (!entity.reminderSent) {
        reservationDao.updateReminderSent(entity.id, true)
        val sentItem = domainItem.copy(reminderSent = true)
        reminderScheduler.showImmediateReminder(sentItem)
        sentItem
      } else {
        domainItem
      }
    } else if (remainingMillis >= leadMillis) {
      reminderScheduler.scheduleReminder(domainItem, triggerAtMillis)
      domainItem
    } else {
      domainItem
    }
  }

  private fun computeRoomSlots(
    roomId: Int,
    date: LibraryDate,
    reservations: List<ReservationEntity>,
    blockedSlots: List<BlockedSlotEntity>,
    nowMillis: Long,
    rescheduleOwnerId: Long? = null,
  ): List<RoomSlotItem> {
    val dateIso = date.toIsoString()
    return TimeSlotCatalog.dailySlots.map { slot ->
      val startMillis =
        date.toEpochMillis(slot.startHour, 0, timeProvider.timeZone)
      val isPast = startMillis <= nowMillis
      val reservation =
        reservations.firstOrNull {
          it.roomId == roomId &&
            it.dateIso == dateIso &&
            it.startHour == slot.startHour
        }
      val blocked =
        blockedSlots.firstOrNull {
          it.roomId == roomId &&
            it.dateIso == dateIso &&
            it.startHour == slot.startHour
        }
      val status =
        when {
          reservation != null -> SlotStatus.RESERVED
          blocked != null ->
            if (blocked.status == SlotStatus.RESERVED.name) {
              SlotStatus.RESERVED
            } else {
              SlotStatus.OCCUPIED
            }
          isPast -> SlotStatus.OCCUPIED
          else -> SlotStatus.FREE
        }
      RoomSlotItem(
        slot = slot,
        status = status,
        isPast = isPast,
        isOwnedByCurrentReschedule =
          rescheduleOwnerId != null && reservation?.id == rescheduleOwnerId,
        reservationId = reservation?.id,
      )
    }
  }

  private fun buildExampleSeedSlots(date: LibraryDate): List<BlockedSlotEntity> {
    val dateIso = date.toIsoString()
    fun item(roomId: Int, hour: Int, status: SlotStatus) =
      BlockedSlotEntity(
        roomId = roomId,
        dateIso = dateIso,
        startHour = hour,
        reason = status.labelPtBr,
        status = status.name,
      )

    return listOf(
      // Sala 01: maioria livre, exemplos de Reservada e Ocupada
      item(1, 10, SlotStatus.RESERVED),
      item(1, 14, SlotStatus.OCCUPIED),
      // Sala 02: distribuídos entre livre, reservada e ocupada
      item(2, 9, SlotStatus.OCCUPIED),
      item(2, 11, SlotStatus.RESERVED),
      item(2, 15, SlotStatus.OCCUPIED),
      // Sala 03: incluindo o intervalo 12h - 13h em uso
      item(3, 8, SlotStatus.RESERVED),
      item(3, 12, SlotStatus.OCCUPIED),
      item(3, 13, SlotStatus.RESERVED),
      item(3, 16, SlotStatus.OCCUPIED),
      // Sala 04: manhã ocupada/reservada, tarde livre (13h - 18h)
      item(4, 8, SlotStatus.OCCUPIED),
      item(4, 9, SlotStatus.OCCUPIED),
      item(4, 10, SlotStatus.RESERVED),
      item(4, 11, SlotStatus.RESERVED),
      item(4, 12, SlotStatus.OCCUPIED),
      // Sala 05: sem horários livres nesta data (todos ocupados/reservados)
      item(5, 8, SlotStatus.OCCUPIED),
      item(5, 9, SlotStatus.RESERVED),
      item(5, 10, SlotStatus.OCCUPIED),
      item(5, 11, SlotStatus.RESERVED),
      item(5, 12, SlotStatus.OCCUPIED),
      item(5, 13, SlotStatus.RESERVED),
      item(5, 14, SlotStatus.OCCUPIED),
      item(5, 15, SlotStatus.RESERVED),
      item(5, 16, SlotStatus.OCCUPIED),
      item(5, 17, SlotStatus.RESERVED),
    )
  }

  private fun currentHourOfDay(nowMillis: Long): Int {
    val calendar =
      Calendar.getInstance(timeProvider.timeZone).apply {
        timeInMillis = nowMillis
      }
    return calendar.get(Calendar.HOUR_OF_DAY)
  }

  private fun ReservationEntity.toDomain(): ReservationItem =
    ReservationItem(
      id = id,
      roomId = roomId,
      roomName = roomName,
      date = LibraryDate.fromIsoString(dateIso),
      startHour = startHour,
      endHour = endHour,
      reminderSent = reminderSent,
      notificationId = if (notificationId > 0) notificationId else id.toInt(),
    )

  private fun ReservationHistoryEntity.toDomain(): ReservationHistoryItem {
    val op =
      HistoryOperationType.entries.firstOrNull { it.name == operationType }
        ?: HistoryOperationType.RESERVED
    val currentRange = String.format(Locale.US, "%02dh - %02dh", startHour, endHour)
    val prevRange =
      if (previousStartHour != null && previousEndHour != null) {
        String.format(Locale.US, "%02dh - %02dh", previousStartHour, previousEndHour)
      } else {
        null
      }
    val cal =
      Calendar.getInstance(timeProvider.timeZone).apply {
        timeInMillis = occurredAtMillis
      }
    val occurredDisplay =
      String.format(
        Locale.US,
        "%02d/%02d/%04d às %02d:%02d",
        cal.get(Calendar.DAY_OF_MONTH),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.YEAR),
        cal.get(Calendar.HOUR_OF_DAY),
        cal.get(Calendar.MINUTE),
      )

    return ReservationHistoryItem(
      id = id,
      roomName = roomName,
      reservationDate = LibraryDate.fromIsoString(reservationDateIso),
      timeRangeLabel = currentRange,
      previousTimeRangeLabel = prevRange,
      operationType = op,
      occurredAtDisplay = occurredDisplay,
      occurredAtMillis = occurredAtMillis,
    )
  }
}
