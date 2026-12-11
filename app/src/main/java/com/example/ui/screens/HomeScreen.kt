package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.HistoryOperationType
import com.example.domain.LibraryDate
import com.example.domain.ReservationHistoryItem
import com.example.domain.ReservationItem
import com.example.domain.SlotFilterMode
import com.example.domain.SlotStatus
import com.example.domain.StudyRoomSummary
import com.example.domain.toUtcDatePickerMillis
import com.example.ui.LibraryUiState
import com.example.ui.components.DateBannerCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusDotAndText
import com.example.ui.theme.BibliotecaThemeExtras

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  uiState: LibraryUiState,
  onRoomClick: (Int) -> Unit,
  onDateSelected: (LibraryDate) -> Unit,
  onFilterClick: () -> Unit,
  onResetFilterToAll: () -> Unit,
  onUnbookClick: (ReservationItem) -> Unit,
  onRescheduleClick: (ReservationItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extras = BibliotecaThemeExtras.colors
  var showDatePicker by remember { mutableStateOf(false) }

  if (showDatePicker) {
    val pickerState =
      rememberDatePickerState(
        initialSelectedDateMillis = uiState.selectedDate.toUtcDatePickerMillis()
      )
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            val selectedMillis = pickerState.selectedDateMillis
            if (selectedMillis != null) {
              onDateSelected(LibraryDate.fromUtcDatePickerMillis(selectedMillis))
            }
            showDatePicker = false
          },
          modifier = Modifier.testTag("home_date_picker_confirm"),
        ) {
          Text(stringResource(R.string.action_ok))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDatePicker = false },
          modifier = Modifier.testTag("home_date_picker_cancel"),
        ) {
          Text(stringResource(R.string.action_close))
        }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      if (uiState.notificationPermissionDenied) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = extras.statusReserved.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, extras.statusReserved),
          modifier = Modifier.fillMaxWidth().testTag("notification_denied_notice"),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.NotificationsOff,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.notification_permission_denied_notice),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      SectionHeader(
        title = stringResource(R.string.section_study_rooms),
        trailingContent = {
          val filterText =
            if (uiState.filterMode == SlotFilterMode.ONLY_FREE) {
              "${stringResource(R.string.action_filter)}: ${uiState.filterMode.labelPtBr}"
            } else {
              stringResource(R.string.action_filter)
            }
          Button(
            onClick = onFilterClick,
            shape = RoundedCornerShape(50),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = extras.statusFree,
                contentColor = Color.White,
              ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.heightIn(min = 48.dp).testTag("home_filter_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.FilterList,
              contentDescription = stringResource(R.string.action_filter),
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = filterText,
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        },
      )

      DateBannerCard(
        date = uiState.selectedDate,
        onClick = { showDatePicker = true },
        testTag = "home_date_banner",
      )

      val visibleRooms = uiState.visibleRoomSummaries
      if (visibleRooms.isEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("no_rooms_available_card"),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = stringResource(R.string.no_rooms_available_for_date),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (uiState.filterMode == SlotFilterMode.ONLY_FREE) {
              Button(
                onClick = onResetFilterToAll,
                shape = RoundedCornerShape(50),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = extras.statusFree,
                    contentColor = Color.White,
                  ),
                modifier =
                  Modifier.heightIn(min = 48.dp)
                    .testTag("home_reset_filter_button"),
              ) {
                Text(
                  text = stringResource(R.string.filter_all_rooms),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      } else {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val sideBySide = maxWidth >= 320.dp
          if (sideBySide) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              visibleRooms.chunked(2).forEach { rowRooms ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  rowRooms.forEach { room ->
                    StudyRoomCard(
                      room = room,
                      onClick = { onRoomClick(room.roomId) },
                      modifier = Modifier.weight(1f),
                    )
                  }
                  if (rowRooms.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          } else {
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              visibleRooms.forEach { room ->
                StudyRoomCard(
                  room = room,
                  onClick = { onRoomClick(room.roomId) },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      SectionHeader(title = stringResource(R.string.section_my_reservations))

      if (uiState.reservations.isEmpty()) {
        Surface(
          modifier =
            Modifier.fillMaxWidth().testTag("empty_reservations_card"),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Text(
            text = stringResource(R.string.empty_reservations_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier =
              Modifier.padding(20.dp).testTag("empty_reservations_text"),
          )
        }
      } else {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          uiState.reservations.forEach { reservation ->
            ReservationCard(
              reservation = reservation,
              onUnbookClick = { onUnbookClick(reservation) },
              onRescheduleClick = { onRescheduleClick(reservation) },
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      SectionHeader(title = stringResource(R.string.section_reservation_history))

      if (uiState.historyEntries.isEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("empty_history_card"),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Text(
            text = stringResource(R.string.empty_history_message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp).testTag("empty_history_text"),
          )
        }
      } else {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          uiState.historyEntries.forEach { entry ->
            HistoryEntryCard(entry = entry)
          }
        }
      }
    }
  }
}

@Composable
private fun StudyRoomCard(
  room: StudyRoomSummary,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier
        .heightIn(min = 112.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag("room_card_${room.roomId}"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = room.roomName,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        StatusDotAndText(status = room.status)
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.label_next_free_slot),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text =
            room.nextFreeSlotLabel ?: stringResource(R.string.no_free_slot_dash),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun ReservationCard(
  reservation: ReservationItem,
  onUnbookClick: () -> Unit,
  onRescheduleClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extras = BibliotecaThemeExtras.colors
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("reservation_card_${reservation.id}"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.MeetingRoom,
            contentDescription = null,
            tint = extras.headerBackground,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = reservation.roomName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        StatusDotAndText(status = SlotStatus.RESERVED)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.CalendarToday,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = reservation.dateDisplay,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = reservation.timeRangeLabel,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onUnbookClick,
          shape = RoundedCornerShape(50),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = extras.statusOccupied,
              contentColor = Color.White,
            ),
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 48.dp)
              .testTag("unbook_button_${reservation.id}"),
        ) {
          Text(
            text = stringResource(R.string.action_unbook),
            style = MaterialTheme.typography.labelLarge,
          )
        }
        Button(
          onClick = onRescheduleClick,
          shape = RoundedCornerShape(50),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = extras.actionReschedule,
              contentColor = Color.White,
            ),
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 48.dp)
              .testTag("reschedule_button_${reservation.id}"),
        ) {
          Text(
            text = stringResource(R.string.action_reschedule),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun HistoryEntryCard(
  entry: ReservationHistoryItem,
  modifier: Modifier = Modifier,
) {
  val extras = BibliotecaThemeExtras.colors
  val opColor =
    when (entry.operationType) {
      HistoryOperationType.RESERVED -> extras.statusFree
      HistoryOperationType.CANCELLED -> extras.statusOccupied
      HistoryOperationType.RESCHEDULED -> extras.actionReschedule
    }

  val slotDisplay =
    if (
      entry.operationType == HistoryOperationType.RESCHEDULED &&
        entry.previousTimeRangeLabel != null
    ) {
      "${entry.previousTimeRangeLabel} → ${entry.timeRangeLabel}"
    } else {
      entry.timeRangeLabel
    }

  Surface(
    modifier = modifier.fillMaxWidth().testTag("history_card_${entry.id}"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.History,
            contentDescription = null,
            tint = opColor,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = entry.roomName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier.size(9.dp).clip(CircleShape).background(opColor)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = entry.operationType.labelPtBr,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = opColor,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.CalendarToday,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = entry.reservationDate.toDisplayString(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = slotDisplay,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Text(
        text = "Operação em ${entry.occurredAtDisplay}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
