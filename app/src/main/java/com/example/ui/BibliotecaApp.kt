package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.SlotFilterMode
import com.example.ui.components.BibliotecaTopHeader
import com.example.ui.dialogs.LibraryDialogHost
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RescheduleScreen
import com.example.ui.screens.RoomConsultScreen

@Composable
fun BibliotecaApp(
  viewModel: LibraryViewModel,
  isDarkTheme: Boolean = false,
  onToggleTheme: () -> Unit = {},
  requestNotificationPermissionOnStart: Boolean = true,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
      viewModel.setNotificationPermissionDenied(!granted)
    }

  LaunchedEffect(requestNotificationPermissionOnStart) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted =
        ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
      if (!granted && requestNotificationPermissionOnStart) {
        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      } else {
        viewModel.setNotificationPermissionDenied(!granted)
      }
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      BibliotecaTopHeader(
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
      )
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      when (uiState.destination) {
        LibraryDestination.Home ->
          HomeScreen(
            uiState = uiState,
            onRoomClick = viewModel::openRoomConsultation,
            onDateSelected = viewModel::selectDate,
            onFilterClick = viewModel::openFilterDialog,
            onResetFilterToAll = { viewModel.setFilterMode(SlotFilterMode.ALL) },
            onUnbookClick = viewModel::requestCancelReservation,
            onRescheduleClick = viewModel::openReschedule,
          )
        is LibraryDestination.RoomConsult ->
          RoomConsultScreen(
            uiState = uiState,
            onBack = viewModel::navigateBack,
            onDateSelected = viewModel::selectDate,
            onFilterClick = viewModel::openFilterDialog,
            onResetFilterToAll = { viewModel.setFilterMode(SlotFilterMode.ALL) },
            onSlotClick = viewModel::onConsultSlotClicked,
            onMarkClick = viewModel::onMarkClicked,
            onTakeRoomClick = viewModel::onTakeRoomClicked,
          )
        is LibraryDestination.Reschedule ->
          RescheduleScreen(
            uiState = uiState,
            onBack = viewModel::navigateBack,
            onSlotClick = viewModel::onRescheduleSlotClicked,
            onConfirmRescheduleClick = viewModel::requestConfirmReschedule,
          )
      }

      LibraryDialogHost(
        dialogState = uiState.dialogState,
        currentFilterMode = uiState.filterMode,
        onDismiss = viewModel::dismissDialog,
        onSelectFilter = viewModel::setFilterMode,
        onConfirmCancel = viewModel::confirmCancelReservation,
        onConfirmReschedule = viewModel::confirmReschedule,
      )
    }
  }
}
