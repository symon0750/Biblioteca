package com.example.domain

import java.util.Locale

enum class SlotStatus(val labelPtBr: String) {
  FREE("Livre"),
  RESERVED("Reservada"),
  OCCUPIED("Ocupada"),
}

enum class SlotFilterMode(val labelPtBr: String) {
  ALL("Todos"),
  ONLY_FREE("Somente livres"),
}

enum class HistoryOperationType(val labelPtBr: String) {
  RESERVED("Reserva realizada"),
  CANCELLED("Reserva cancelada"),
  RESCHEDULED("Reserva reagendada"),
}

data class TimeSlotDefinition(val startHour: Int, val endHour: Int) {
  val label: String
    get() = String.format(Locale.US, "%02dh - %02dh", startHour, endHour)
}

object TimeSlotCatalog {
  // Dez intervalos consecutivos de 1 hora das 8h às 18h (incluindo 12h - 13h).
  val dailySlots: List<TimeSlotDefinition> =
    listOf(
      TimeSlotDefinition(8, 9),
      TimeSlotDefinition(9, 10),
      TimeSlotDefinition(10, 11),
      TimeSlotDefinition(11, 12),
      TimeSlotDefinition(12, 13),
      TimeSlotDefinition(13, 14),
      TimeSlotDefinition(14, 15),
      TimeSlotDefinition(15, 16),
      TimeSlotDefinition(16, 17),
      TimeSlotDefinition(17, 18),
    )

  fun findByStartHour(startHour: Int): TimeSlotDefinition? =
    dailySlots.firstOrNull { it.startHour == startHour }
}

data class StudyRoomSummary(
  val roomId: Int,
  val roomName: String,
  val status: SlotStatus,
  val nextFreeSlotLabel: String?,
  val hasFreeSlot: Boolean,
)

data class RoomSlotItem(
  val slot: TimeSlotDefinition,
  val status: SlotStatus,
  val isPast: Boolean,
  val isOwnedByCurrentReschedule: Boolean = false,
  val reservationId: Long? = null,
) {
  val isReservable: Boolean
    get() = status == SlotStatus.FREE && !isPast
}

data class ReservationItem(
  val id: Long,
  val roomId: Int,
  val roomName: String,
  val date: LibraryDate,
  val startHour: Int,
  val endHour: Int,
  val reminderSent: Boolean,
  val notificationId: Int,
) {
  val timeRangeLabel: String
    get() = String.format(Locale.US, "%02dh - %02dh", startHour, endHour)

  val dateDisplay: String
    get() = date.toDisplayString()
}

data class ReservationHistoryItem(
  val id: Long,
  val roomName: String,
  val reservationDate: LibraryDate,
  val timeRangeLabel: String,
  val previousTimeRangeLabel: String?,
  val operationType: HistoryOperationType,
  val occurredAtDisplay: String,
  val occurredAtMillis: Long,
)

sealed interface OperationResult<out T> {
  data class Success<T>(val data: T) : OperationResult<T>

  data class Error(val message: String) : OperationResult<Nothing>
}

object ReservationRulesConfig {
  // Regra de limite máximo de reservas pendente de definição.
  // Mantida desativada (null) para não inventar nem impor bloqueio arbitrário.
  val maxActiveReservationsPerStudent: Int? = null

  const val REMINDER_LEAD_MINUTES: Long = 30L
}
