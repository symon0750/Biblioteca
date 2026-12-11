package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.RoomSlotItem
import com.example.ui.LibraryUiState
import com.example.ui.components.DateBannerCard
import com.example.ui.components.SlotGrid
import com.example.ui.components.StatusLegendRow
import com.example.ui.theme.BibliotecaThemeExtras

@Composable
fun RescheduleScreen(
  uiState: LibraryUiState,
  onBack: () -> Unit,
  onSlotClick: (RoomSlotItem) -> Unit,
  onConfirmRescheduleClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val extras = BibliotecaThemeExtras.colors
  val reservation = uiState.activeRescheduleReservation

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
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag("reschedule_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "${uiState.activeRoomName} • ${stringResource(R.string.action_reschedule)}",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      if (reservation != null) {
        DateBannerCard(
          date = reservation.date,
          subtitle = "Reserva atual: ${reservation.timeRangeLabel}",
          testTag = "reschedule_date_banner",
        )
      }

      Text(
        text = stringResource(R.string.reschedule_header_free_slots),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
      )

      SlotGrid(
        slots = uiState.roomSlots,
        selectedStartHour = uiState.selectedRescheduleStartHour,
        onSlotClick = onSlotClick,
        tagPrefix = "reschedule_slot",
      )

      val canConfirm = uiState.selectedRescheduleStartHour != null
      Button(
        onClick = onConfirmRescheduleClick,
        enabled = canConfirm,
        shape = RoundedCornerShape(50),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = extras.actionReschedule,
            contentColor = Color.White,
            disabledContainerColor = extras.disabledContainer,
            disabledContentColor = extras.disabledContent,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("confirm_reschedule_button"),
      ) {
        Text(
          text = stringResource(R.string.action_reschedule),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      Spacer(modifier = Modifier.height(4.dp))
      StatusLegendRow()
    }
  }
}
