package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.LibraryDate
import com.example.domain.RoomSlotItem
import com.example.domain.SlotFilterMode
import com.example.domain.toUtcDatePickerMillis
import com.example.ui.LibraryUiState
import com.example.ui.components.DateBannerCard
import com.example.ui.components.SlotGrid
import com.example.ui.components.StatusLegendRow
import com.example.ui.theme.BibliotecaThemeExtras

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomConsultScreen(
  uiState: LibraryUiState,
  onBack: () -> Unit,
  onDateSelected: (LibraryDate) -> Unit,
  onFilterClick: () -> Unit,
  onResetFilterToAll: () -> Unit,
  onSlotClick: (RoomSlotItem) -> Unit,
  onMarkClick: () -> Unit,
  onTakeRoomClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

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
          modifier = Modifier.testTag("date_picker_confirm"),
        ) {
          Text(stringResource(R.string.action_ok))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDatePicker = false },
          modifier = Modifier.testTag("date_picker_cancel"),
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
        .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp).testTag("consult_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.action_back),
              tint = MaterialTheme.colorScheme.onBackground,
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = uiState.activeRoomName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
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
          modifier =
            Modifier.heightIn(min = 48.dp).testTag("consult_filter_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.FilterList,
            contentDescription = stringResource(R.string.action_filter),
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              if (uiState.filterMode == SlotFilterMode.ONLY_FREE) {
                uiState.filterMode.labelPtBr
              } else {
                stringResource(R.string.action_filter)
              },
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      DateBannerCard(
        date = uiState.selectedDate,
        onClick = { showDatePicker = true },
        testTag = "date_selector_banner",
      )

      val visibleSlots = uiState.visibleRoomSlots
      if (visibleSlots.isEmpty()) {
        Surface(
          modifier =
            Modifier.fillMaxWidth().testTag("no_available_slots_card"),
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
              text = stringResource(R.string.no_available_slots_for_date),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Button(
              onClick = onResetFilterToAll,
              shape = RoundedCornerShape(50),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = extras.statusFree,
                  contentColor = Color.White,
                ),
              modifier =
                Modifier.heightIn(min = 48.dp).testTag("reset_filter_button"),
            ) {
              Text(
                text = stringResource(R.string.filter_all),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      } else {
        SlotGrid(
          slots = visibleSlots,
          selectedStartHour = uiState.selectedSlotStartHour,
          onSlotClick = onSlotClick,
          tagPrefix = "slot_button",
        )
      }

      val hasSelection = uiState.selectedSlotStartHour != null

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onTakeRoomClick,
          enabled = hasSelection,
          shape = RoundedCornerShape(50),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = extras.statusFree,
              contentColor = Color.White,
              disabledContainerColor = extras.disabledContainer,
              disabledContentColor = extras.disabledContent,
            ),
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 48.dp)
              .testTag("take_room_button"),
        ) {
          Text(
            text = stringResource(R.string.action_take_room),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Button(
          onClick = onMarkClick,
          enabled = hasSelection,
          shape = RoundedCornerShape(50),
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (uiState.isSlotMarked) extras.actionReschedule
                else extras.statusReserved,
              contentColor =
                if (uiState.isSlotMarked) Color.White
                else extras.dateBannerContent,
              disabledContainerColor = extras.disabledContainer,
              disabledContentColor = extras.disabledContent,
            ),
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 48.dp)
              .testTag("mark_slot_button"),
        ) {
          Text(
            text = stringResource(R.string.action_mark),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      StatusLegendRow()
    }
  }
}
