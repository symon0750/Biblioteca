package com.example.ui

import com.example.domain.LibraryDate
import com.example.domain.ReservationHistoryItem
import com.example.domain.ReservationItem
import com.example.domain.RoomSlotItem
import com.example.domain.SlotFilterMode
import com.example.domain.StudyRoomSummary

sealed interface LibraryDestination {
  data object Home : LibraryDestination

  data class RoomConsult(val roomId: Int) : LibraryDestination

  data class Reschedule(val reservationId: Long) : LibraryDestination
}

sealed interface LibraryDialogState {
  data object None : LibraryDialogState

  data object FilterPicker : LibraryDialogState

  data class ReservationConfirmed(val reservation: ReservationItem) :
    LibraryDialogState

  data class CancelConfirmation(val reservation: ReservationItem) :
    LibraryDialogState

  data object CancelSuccess : LibraryDialogState

  data class RescheduleConfirmation(
    val original: ReservationItem,
    val newStartHour: Int,
    val newEndHour: Int,
  ) : LibraryDialogState

  data class RescheduleSuccess(val updated: ReservationItem) :
    LibraryDialogState

  data class ErrorMessage(val message: String) : LibraryDialogState
}

data class LibraryUiState(
  val destination: LibraryDestination = LibraryDestination.Home,
  val selectedDate: LibraryDate = LibraryDate(2026, 1, 1),
  val filterMode: SlotFilterMode = SlotFilterMode.ALL,
  val roomSummaries: List<StudyRoomSummary> = emptyList(),
  val reservations: List<ReservationItem> = emptyList(),
  val historyEntries: List<ReservationHistoryItem> = emptyList(),
  val activeRoomName: String = "",
  val roomSlots: List<RoomSlotItem> = emptyList(),
  val selectedSlotStartHour: Int? = null,
  val isSlotMarked: Boolean = false,
  val activeRescheduleReservation: ReservationItem? = null,
  val selectedRescheduleStartHour: Int? = null,
  val dialogState: LibraryDialogState = LibraryDialogState.None,
  val notificationPermissionDenied: Boolean = false,
) {
  val visibleRoomSummaries: List<StudyRoomSummary>
    get() =
      when (filterMode) {
        SlotFilterMode.ALL -> roomSummaries
        SlotFilterMode.ONLY_FREE -> roomSummaries.filter { it.hasFreeSlot }
      }

  val visibleRoomSlots: List<RoomSlotItem>
    get() =
      when (filterMode) {
        SlotFilterMode.ALL -> roomSlots
        SlotFilterMode.ONLY_FREE -> roomSlots.filter { it.isReservable }
      }
}
