package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.SlotFilterMode
import com.example.ui.LibraryDialogState
import com.example.ui.theme.BibliotecaThemeExtras
import java.util.Locale

@Composable
fun LibraryDialogHost(
  dialogState: LibraryDialogState,
  currentFilterMode: SlotFilterMode,
  onDismiss: () -> Unit,
  onSelectFilter: (SlotFilterMode) -> Unit,
  onConfirmCancel: () -> Unit,
  onConfirmReschedule: () -> Unit,
) {
  when (dialogState) {
    LibraryDialogState.None -> Unit
    LibraryDialogState.FilterPicker ->
      FilterPickerDialog(
        currentFilterMode = currentFilterMode,
        onSelectFilter = onSelectFilter,
        onDismiss = onDismiss,
      )
    is LibraryDialogState.ReservationConfirmed ->
      CenteredOkDialog(
        title =
          stringResource(
            R.string.reserve_success_title,
            dialogState.reservation.roomName,
          ),
        body =
          "${dialogState.reservation.dateDisplay} • ${dialogState.reservation.timeRangeLabel}",
        onOk = onDismiss,
        dialogTag = "reservation_confirmed_dialog",
      )
    is LibraryDialogState.CancelConfirmation ->
      YesNoConfirmationDialog(
        title = stringResource(R.string.cancel_dialog_title),
        body =
          "${dialogState.reservation.roomName}\n${dialogState.reservation.dateDisplay} • ${dialogState.reservation.timeRangeLabel}",
        onNo = onDismiss,
        onYes = onConfirmCancel,
        noTag = "cancel_no_button",
        yesTag = "cancel_yes_button",
        dialogTag = "cancel_confirm_dialog",
      )
    LibraryDialogState.CancelSuccess ->
      CenteredOkDialog(
        title = stringResource(R.string.cancel_success_message),
        body = null,
        onOk = onDismiss,
        dialogTag = "cancel_success_dialog",
      )
    is LibraryDialogState.RescheduleConfirmation -> {
      val newRange =
        String.format(
          Locale.US,
          "%02dh - %02dh",
          dialogState.newStartHour,
          dialogState.newEndHour,
        )
      YesNoConfirmationDialog(
        title = stringResource(R.string.reschedule_confirm_title),
        body =
          "${dialogState.original.roomName} • ${dialogState.original.dateDisplay}\n${dialogState.original.timeRangeLabel} → $newRange",
        onNo = onDismiss,
        onYes = onConfirmReschedule,
        noTag = "reschedule_confirm_no",
        yesTag = "reschedule_confirm_yes",
        dialogTag = "reschedule_confirm_dialog",
      )
    }
    is LibraryDialogState.RescheduleSuccess ->
      CenteredOkDialog(
        title = stringResource(R.string.reschedule_success_title),
        body =
          "${dialogState.updated.roomName}\n${dialogState.updated.dateDisplay} • ${dialogState.updated.timeRangeLabel}",
        onOk = onDismiss,
        dialogTag = "reschedule_success_dialog",
      )
    is LibraryDialogState.ErrorMessage ->
      CenteredOkDialog(
        title = dialogState.message,
        body = null,
        onOk = onDismiss,
        dialogTag = "error_message_dialog",
      )
  }
}

@Composable
private fun FilterPickerDialog(
  currentFilterMode: SlotFilterMode,
  onSelectFilter: (SlotFilterMode) -> Unit,
  onDismiss: () -> Unit,
) {
  val extras = BibliotecaThemeExtras.colors
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      tonalElevation = 4.dp,
      modifier = Modifier.fillMaxWidth().testTag("filter_picker_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.action_filter),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        FilterOptionPill(
          label = stringResource(R.string.filter_all),
          selected = currentFilterMode == SlotFilterMode.ALL,
          onClick = { onSelectFilter(SlotFilterMode.ALL) },
          activeColor = extras.statusFree,
          modifier = Modifier.fillMaxWidth().testTag("filter_option_all"),
        )

        FilterOptionPill(
          label = stringResource(R.string.filter_only_free),
          selected = currentFilterMode == SlotFilterMode.ONLY_FREE,
          onClick = { onSelectFilter(SlotFilterMode.ONLY_FREE) },
          activeColor = extras.statusFree,
          modifier = Modifier.fillMaxWidth().testTag("filter_option_free"),
        )
      }
    }
  }
}

@Composable
private fun FilterOptionPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  activeColor: Color,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    colors =
      if (selected) {
        ButtonDefaults.buttonColors(
          containerColor = activeColor,
          contentColor = Color.White,
        )
      } else {
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant,
          contentColor = MaterialTheme.colorScheme.onSurface,
        )
      },
    modifier = modifier.heightIn(min = 48.dp),
  ) {
    Text(text = label, style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
private fun CenteredOkDialog(
  title: String,
  body: String?,
  onOk: () -> Unit,
  dialogTag: String,
) {
  val extras = BibliotecaThemeExtras.colors
  Dialog(onDismissRequest = onOk) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      tonalElevation = 4.dp,
      modifier = Modifier.fillMaxWidth().testTag(dialogTag),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (body != null) {
          Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Button(
          onClick = onOk,
          shape = RoundedCornerShape(50),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = extras.statusFree,
              contentColor = Color.White,
            ),
          modifier =
            Modifier.fillMaxWidth(0.6f)
              .heightIn(min = 48.dp)
              .testTag("dialog_ok_button"),
        ) {
          Text(
            text = stringResource(R.string.action_ok),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun YesNoConfirmationDialog(
  title: String,
  body: String,
  onNo: () -> Unit,
  onYes: () -> Unit,
  noTag: String,
  yesTag: String,
  dialogTag: String,
) {
  val extras = BibliotecaThemeExtras.colors
  Dialog(onDismissRequest = onNo) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      tonalElevation = 4.dp,
      modifier = Modifier.fillMaxWidth().testTag(dialogTag),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = body,
          style = MaterialTheme.typography.bodyLarge,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Button(
            onClick = onNo,
            shape = RoundedCornerShape(50),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = extras.statusOccupied,
                contentColor = Color.White,
              ),
            modifier =
              Modifier.weight(1f).heightIn(min = 48.dp).testTag(noTag),
          ) {
            Text(
              text = stringResource(R.string.action_no),
              style = MaterialTheme.typography.labelLarge,
            )
          }
          Button(
            onClick = onYes,
            shape = RoundedCornerShape(50),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = extras.statusFree,
                contentColor = Color.White,
              ),
            modifier =
              Modifier.weight(1f).heightIn(min = 48.dp).testTag(yesTag),
          ) {
            Text(
              text = stringResource(R.string.action_yes),
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}
