package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.LibraryRepository
import com.example.domain.LibraryDate
import com.example.domain.OperationResult
import com.example.domain.ReservationItem
import com.example.domain.RoomSlotItem
import com.example.domain.SlotFilterMode
import com.example.domain.SlotStatus
import com.example.domain.TimeProvider
import com.example.domain.TimeSlotCatalog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModel(
  private val repository: LibraryRepository,
  timeProvider: TimeProvider,
  private val seedExamplesOnInit: Boolean = true,
) : ViewModel() {

  private data class NavSessionState(
    val destination: LibraryDestination = LibraryDestination.Home,
    val selectedDate: LibraryDate,
    val filterMode: SlotFilterMode = SlotFilterMode.ALL,
    val selectedSlotStartHour: Int? = null,
    val isSlotMarked: Boolean = false,
    val activeRescheduleReservation: ReservationItem? = null,
    val selectedRescheduleStartHour: Int? = null,
    val dialogState: LibraryDialogState = LibraryDialogState.None,
    val notificationPermissionDenied: Boolean = false,
  )

  private val initialDate = repository.defaultConsultDate()

  private val sessionState =
    MutableStateFlow(NavSessionState(selectedDate = initialDate))

  private val roomSummariesFlow =
    sessionState.flatMapLatest { state ->
      repository.observeRoomSummaries(state.selectedDate)
    }

  private val activeSlotsFlow =
    sessionState.flatMapLatest { state ->
      when (val dest = state.destination) {
        is LibraryDestination.Home -> flowOf(emptyList())
        is LibraryDestination.RoomConsult ->
          repository.observeSlotsForRoom(dest.roomId, state.selectedDate)
        is LibraryDestination.Reschedule -> {
          val res = state.activeRescheduleReservation
          if (res != null) {
            repository.observeSlotsForRoom(
              roomId = res.roomId,
              date = res.date,
              rescheduleOwnerId = res.id,
            )
          } else {
            flowOf(emptyList())
          }
        }
      }
    }

  val uiState: StateFlow<LibraryUiState> =
    combine(
        sessionState,
        roomSummariesFlow,
        repository.observeReservations(),
        repository.observeReservationHistory(),
        activeSlotsFlow,
      ) { nav, summaries, reservations, history, slots ->
        val activeRoomName =
          when (val dest = nav.destination) {
            is LibraryDestination.RoomConsult ->
              summaries.firstOrNull { it.roomId == dest.roomId }?.roomName
                ?: "Sala 0${dest.roomId}"
            is LibraryDestination.Reschedule ->
              nav.activeRescheduleReservation?.roomName ?: ""
            LibraryDestination.Home -> ""
          }
        LibraryUiState(
          destination = nav.destination,
          selectedDate = nav.selectedDate,
          filterMode = nav.filterMode,
          roomSummaries = summaries,
          reservations = reservations,
          historyEntries = history,
          activeRoomName = activeRoomName,
          roomSlots = slots,
          selectedSlotStartHour = nav.selectedSlotStartHour,
          isSlotMarked = nav.isSlotMarked,
          activeRescheduleReservation = nav.activeRescheduleReservation,
          selectedRescheduleStartHour = nav.selectedRescheduleStartHour,
          dialogState = nav.dialogState,
          notificationPermissionDenied = nav.notificationPermissionDenied,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(selectedDate = initialDate),
      )

  init {
    viewModelScope.launch {
      repository.ensureInitialized(seedExamples = seedExamplesOnInit)
    }
  }

  fun setNotificationPermissionDenied(denied: Boolean) {
    sessionState.update { it.copy(notificationPermissionDenied = denied) }
  }

  fun openRoomConsultation(roomId: Int) {
    sessionState.update {
      it.copy(
        destination = LibraryDestination.RoomConsult(roomId),
        selectedSlotStartHour = null,
        isSlotMarked = false,
        dialogState = LibraryDialogState.None,
      )
    }
  }

  fun openReschedule(reservation: ReservationItem) {
    sessionState.update {
      it.copy(
        destination = LibraryDestination.Reschedule(reservation.id),
        activeRescheduleReservation = reservation,
        selectedRescheduleStartHour = null,
        dialogState = LibraryDialogState.None,
      )
    }
  }

  fun navigateBack() {
    sessionState.update {
      it.copy(
        destination = LibraryDestination.Home,
        selectedSlotStartHour = null,
        isSlotMarked = false,
        activeRescheduleReservation = null,
        selectedRescheduleStartHour = null,
        dialogState = LibraryDialogState.None,
      )
    }
  }

  fun selectDate(date: LibraryDate) {
    sessionState.update {
      it.copy(
        selectedDate = date,
        selectedSlotStartHour = null,
        isSlotMarked = false,
      )
    }
  }

  fun openFilterDialog() {
    sessionState.update {
      it.copy(dialogState = LibraryDialogState.FilterPicker)
    }
  }

  fun setFilterMode(mode: SlotFilterMode) {
    sessionState.update {
      it.copy(
        filterMode = mode,
        selectedSlotStartHour = null,
        isSlotMarked = false,
        dialogState = LibraryDialogState.None,
      )
    }
  }

  fun onConsultSlotClicked(slotItem: RoomSlotItem) {
    if (!slotItem.isReservable) {
      val reason =
        when {
          slotItem.status == SlotStatus.RESERVED ->
            "Este horário já está reservado."
          slotItem.isPast ->
            "Não é possível reservar um horário que já passou."
          else -> "Este horário está ocupado e não pode ser reservado."
        }
      sessionState.update {
        it.copy(dialogState = LibraryDialogState.ErrorMessage(reason))
      }
      return
    }
    sessionState.update { current ->
      val same = current.selectedSlotStartHour == slotItem.slot.startHour
      current.copy(
        selectedSlotStartHour = if (same) null else slotItem.slot.startHour,
        isSlotMarked = false,
      )
    }
  }

  fun onMarkClicked() {
    val current = sessionState.value
    val selected = current.selectedSlotStartHour ?: return
    sessionState.update { state ->
      if (state.isSlotMarked) {
        state.copy(selectedSlotStartHour = null, isSlotMarked = false)
      } else {
        state.copy(selectedSlotStartHour = selected, isSlotMarked = true)
      }
    }
  }

  fun onTakeRoomClicked() {
    val current = sessionState.value
    val dest = current.destination as? LibraryDestination.RoomConsult ?: return
    val startHour = current.selectedSlotStartHour ?: return
    val date = current.selectedDate

    viewModelScope.launch {
      when (val result = repository.reserveSlot(dest.roomId, date, startHour)) {
        is OperationResult.Success -> {
          sessionState.update {
            it.copy(
              selectedSlotStartHour = null,
              isSlotMarked = false,
              dialogState = LibraryDialogState.ReservationConfirmed(result.data),
            )
          }
        }
        is OperationResult.Error -> {
          sessionState.update {
            it.copy(
              selectedSlotStartHour = null,
              isSlotMarked = false,
              dialogState = LibraryDialogState.ErrorMessage(result.message),
            )
          }
        }
      }
    }
  }

  fun requestCancelReservation(reservation: ReservationItem) {
    sessionState.update {
      it.copy(dialogState = LibraryDialogState.CancelConfirmation(reservation))
    }
  }

  fun confirmCancelReservation() {
    val confirmation =
      sessionState.value.dialogState as? LibraryDialogState.CancelConfirmation
        ?: return
    viewModelScope.launch {
      when (val result = repository.cancelReservation(confirmation.reservation.id)) {
        is OperationResult.Success -> {
          sessionState.update {
            it.copy(dialogState = LibraryDialogState.CancelSuccess)
          }
        }
        is OperationResult.Error -> {
          sessionState.update {
            it.copy(dialogState = LibraryDialogState.ErrorMessage(result.message))
          }
        }
      }
    }
  }

  fun onRescheduleSlotClicked(slotItem: RoomSlotItem) {
    if (!slotItem.isReservable) {
      val message =
        when {
          slotItem.isOwnedByCurrentReschedule ->
            "Este já é o horário atual da sua reserva."
          slotItem.status == SlotStatus.RESERVED ||
            slotItem.status == SlotStatus.OCCUPIED ->
            "O horário selecionado está indisponível. Sua reserva original foi mantida."
          else ->
            "Não é possível remarcar para este horário. Sua reserva original foi mantida."
        }
      sessionState.update {
        it.copy(dialogState = LibraryDialogState.ErrorMessage(message))
      }
      return
    }
    sessionState.update { current ->
      val same = current.selectedRescheduleStartHour == slotItem.slot.startHour
      current.copy(
        selectedRescheduleStartHour =
          if (same) null else slotItem.slot.startHour
      )
    }
  }

  fun requestConfirmReschedule() {
    val current = sessionState.value
    val original = current.activeRescheduleReservation ?: return
    val newStartHour = current.selectedRescheduleStartHour ?: return
    val slotDef = TimeSlotCatalog.findByStartHour(newStartHour) ?: return
    sessionState.update {
      it.copy(
        dialogState =
          LibraryDialogState.RescheduleConfirmation(
            original = original,
            newStartHour = slotDef.startHour,
            newEndHour = slotDef.endHour,
          )
      )
    }
  }

  fun confirmReschedule() {
    val confirm =
      sessionState.value.dialogState as? LibraryDialogState.RescheduleConfirmation
        ?: return

    viewModelScope.launch {
      when (
        val result =
          repository.rescheduleReservation(
            reservationId = confirm.original.id,
            newStartHour = confirm.newStartHour,
          )
      ) {
        is OperationResult.Success -> {
          sessionState.update {
            it.copy(
              destination = LibraryDestination.Home,
              activeRescheduleReservation = null,
              selectedRescheduleStartHour = null,
              dialogState = LibraryDialogState.RescheduleSuccess(result.data),
            )
          }
        }
        is OperationResult.Error -> {
          sessionState.update {
            it.copy(
              selectedRescheduleStartHour = null,
              dialogState = LibraryDialogState.ErrorMessage(result.message),
            )
          }
        }
      }
    }
  }

  fun dismissDialog() {
    sessionState.update { it.copy(dialogState = LibraryDialogState.None) }
  }
}

class LibraryViewModelFactory(
  private val repository: LibraryRepository,
  private val timeProvider: TimeProvider,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return LibraryViewModel(repository, timeProvider) as T
  }
}
