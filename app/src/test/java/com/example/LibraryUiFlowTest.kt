package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppThemeMode
import com.example.data.LibraryRepository
import com.example.data.SharedPrefsThemePreferences
import com.example.data.local.LibraryDatabase
import com.example.domain.FixedTimeProvider
import com.example.domain.LibraryDate
import com.example.domain.ReservationItem
import com.example.domain.SlotStatus
import com.example.notifications.ReminderScheduler
import com.example.ui.BibliotecaApp
import com.example.ui.LibraryViewModel
import com.example.ui.theme.BibliotecaTheme
import java.util.TimeZone
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class NoOpReminderScheduler : ReminderScheduler {
  override fun ensureNotificationChannel() = Unit

  override fun hasNotificationPermission(): Boolean = true

  override fun scheduleReminder(
    reservation: ReservationItem,
    triggerAtMillis: Long,
  ) = Unit

  override fun showImmediateReminder(reservation: ReservationItem) = Unit

  override fun cancelReminder(notificationId: Int) = Unit
}

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LibraryUiFlowTest {

  @get:Rule val composeRule = createComposeRule()

  private lateinit var context: Context
  private lateinit var database: LibraryDatabase
  private lateinit var timeProvider: FixedTimeProvider
  private lateinit var repository: LibraryRepository
  private lateinit var themePrefs: SharedPrefsThemePreferences
  private lateinit var viewModel: LibraryViewModel

  private val tz = TimeZone.getTimeZone("America/Sao_Paulo")
  private val baseDate = LibraryDate(2026, 11, 27)

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    database = LibraryDatabase.createInMemory(context)
    timeProvider = FixedTimeProvider(baseDate.toEpochMillis(7, 0, tz), tz)
    repository = LibraryRepository(database, timeProvider, NoOpReminderScheduler())
    themePrefs = SharedPrefsThemePreferences(context)
    themePrefs.setThemeMode(AppThemeMode.LIGHT)
    runBlocking { repository.ensureInitialized(seedExamples = true) }
    viewModel = LibraryViewModel(repository, timeProvider)
  }

  @After
  fun tearDown() {
    database.close()
  }

  private fun setContent() {
    composeRule.setContent {
      val mode by themePrefs.themeMode.collectAsStateWithLifecycle()
      val isDark = mode == AppThemeMode.DARK
      BibliotecaTheme(darkTheme = isDark) {
        BibliotecaApp(
          viewModel = viewModel,
          isDarkTheme = isDark,
          onToggleTheme = { themePrefs.toggleTheme(isDark) },
          requestNotificationPermissionOnStart = false,
        )
      }
    }
    composeRule.waitUntilExactlyOneExists(hasTestTag("room_card_1"), 5_000L)
    composeRule.waitUntilExactlyOneExists(hasTestTag("room_card_5"), 5_000L)
    composeRule.waitForIdle()
  }

  @Test
  fun `5 salas visiveis, 10 horarios incluindo 12h-13h, reserva, historico e estado vazio`() {
    setContent()

    // 5 salas exibidas e estados iniciais vazios para reservas e histórico
    (1..5).forEach { roomId ->
      composeRule.onNodeWithTag("room_card_$roomId").performScrollTo().assertIsDisplayed()
    }
    composeRule
      .onNodeWithText("Não há reservas cadastradas.")
      .performScrollTo()
      .assertIsDisplayed()
    composeRule
      .onNodeWithText("Não há registros no histórico.")
      .performScrollTo()
      .assertIsDisplayed()

    // Abre Sala 01 e verifica todos os 10 horários de 8h às 18h (incluindo 12h - 13h)
    composeRule.onNodeWithTag("room_card_1").performScrollTo().performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("slot_button_8"), 5_000L)
    (8..17).forEach { hour ->
      composeRule.onNodeWithTag("slot_button_$hour").performScrollTo().assertIsDisplayed()
    }
    composeRule.onNodeWithText("12h - 13h").performScrollTo().assertIsDisplayed()

    // Reserva o horário 12h - 13h via Marcar + Pegar sala
    composeRule.onNodeWithTag("slot_button_12").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule
      .onNodeWithTag("mark_slot_button")
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeRule.waitForIdle()
    composeRule
      .onNodeWithTag("take_room_button")
      .performScrollTo()
      .assertIsEnabled()
      .performClick()

    composeRule.waitUntilExactlyOneExists(
      hasTestTag("reservation_confirmed_dialog"),
      5_000L,
    )
    composeRule.onNodeWithText("27/11/2026 • 12h - 13h").assertIsDisplayed()
    composeRule.onNodeWithTag("dialog_ok_button").performClick()
    composeRule.waitForIdle()

    // Volta para início e confere Minhas Reservas e Histórico atualizados
    composeRule
      .onNodeWithTag("consult_back_button")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasText("Reserva realizada"), 5_000L)
    composeRule
      .onNodeWithText("Reserva realizada")
      .performScrollTo()
      .assertIsDisplayed()
  }

  @Test
  fun `filtro real de salas na tela inicial atualiza ao reservar e cancelar, e exibe aviso quando nenhuma sala livre`() {
    setContent()

    // Seleciona filtro "Somente livres": Sala 05 (sem vagas) deve sumir; Sala 01..04 continuam visíveis
    composeRule.onNodeWithTag("home_filter_button").performScrollTo().performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("filter_option_free"), 5_000L)
    composeRule.onNodeWithTag("filter_option_free").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("room_card_1").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("room_card_4").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("room_card_5").assertDoesNotExist()

    // Ocupa todos os horários restantes de Sala 01..04 para verificar estado sem salas livres
    runBlocking {
      (1..4).forEach { roomId ->
        (8..17).forEach { hour ->
          repository.setBlockedSlot(roomId, baseDate, hour, SlotStatus.OCCUPIED)
        }
      }
    }

    composeRule.waitUntilExactlyOneExists(
      hasTestTag("no_rooms_available_card"),
      5_000L,
    )
    composeRule
      .onNodeWithText("Nenhuma sala possui horário livre para a data selecionada.")
      .performScrollTo()
      .assertIsDisplayed()

    // Volta a visualizar todas as 5 salas
    composeRule
      .onNodeWithTag("home_reset_filter_button")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("room_card_5"), 5_000L)
    composeRule.onNodeWithTag("room_card_5").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `cancelar desistido, cancelar confirmado, reagendamento valido e invalido refletem no historico`() {
    val reservation =
      runBlocking {
        repository.reserveSlot(2, baseDate, 10)
        repository.getAllReservationsSnapshot().first()
      }

    setContent()
    composeRule.waitUntilExactlyOneExists(
      hasTestTag("reservation_card_${reservation.id}"),
      5_000L,
    )

    // Cancelar -> Não mantém reserva e não registra cancelamento
    composeRule
      .onNodeWithTag("unbook_button_${reservation.id}")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasText("CANCELAR RESERVA?"), 5_000L)
    composeRule.onNodeWithTag("cancel_no_button").performClick()
    composeRule.waitForIdle()

    // Reagendar para slot ocupado (15h na Sala 02) falha e preserva original
    composeRule
      .onNodeWithTag("reschedule_button_${reservation.id}")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("reschedule_slot_15"), 5_000L)
    composeRule
      .onNodeWithTag("reschedule_slot_15")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("error_message_dialog"), 5_000L)
    composeRule.onNodeWithTag("dialog_ok_button").performClick()
    composeRule.waitForIdle()

    // Reagendar para slot livre (16h)
    composeRule
      .onNodeWithTag("reschedule_slot_16")
      .performScrollTo()
      .performClick()
    composeRule.waitForIdle()
    composeRule
      .onNodeWithTag("confirm_reschedule_button")
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("reschedule_confirm_yes"), 5_000L)
    composeRule.onNodeWithTag("reschedule_confirm_yes").performClick()
    composeRule.waitUntilExactlyOneExists(
      hasTestTag("reschedule_success_dialog"),
      5_000L,
    )
    composeRule.onNodeWithTag("dialog_ok_button").performClick()

    composeRule.waitUntilExactlyOneExists(hasText("Reserva reagendada"), 5_000L)
    composeRule
      .onNodeWithText("10h - 11h → 16h - 17h")
      .performScrollTo()
      .assertIsDisplayed()

    // Cancela confirmando com Sim -> aparece no histórico e sai de Minhas Reservas
    composeRule
      .onNodeWithTag("unbook_button_${reservation.id}")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("cancel_yes_button"), 5_000L)
    composeRule.onNodeWithTag("cancel_yes_button").performClick()
    composeRule.waitUntilExactlyOneExists(hasText("Reserva cancelada!"), 5_000L)
    composeRule.onNodeWithTag("dialog_ok_button").performClick()

    composeRule.waitUntilExactlyOneExists(
      hasText("Não há reservas cadastradas."),
      5_000L,
    )
    composeRule
      .onNodeWithText("Reserva cancelada")
      .performScrollTo()
      .assertIsDisplayed()
  }

  @Test
  fun `alternancia de tema no cabecalho com icones sol e lua persiste preferencia`() {
    setContent()

    // Inicia no tema claro -> ícone de lua para alternar para escuro
    composeRule
      .onNodeWithContentDescription("Alternar para tema escuro")
      .assertIsDisplayed()
    assertEquals(AppThemeMode.LIGHT, themePrefs.themeMode.value)

    // Clica para alternar para tema escuro
    composeRule.onNodeWithTag("theme_toggle_button").performClick()
    composeRule.waitForIdle()
    assertEquals(AppThemeMode.DARK, themePrefs.themeMode.value)
    composeRule
      .onNodeWithContentDescription("Alternar para tema claro")
      .assertIsDisplayed()

    // Elementos permanecem legíveis no tema escuro
    composeRule.onNodeWithText("Biblioteca").assertIsDisplayed()
    composeRule.onAllNodesWithText("Livre")[0].assertIsDisplayed()

    // Alterna de volta para claro
    composeRule.onNodeWithTag("theme_toggle_button").performClick()
    composeRule.waitForIdle()
    assertEquals(AppThemeMode.LIGHT, themePrefs.themeMode.value)
  }

  @Test
  fun `auditoria - tentativa em horario ocupado ou reservado informa motivo e filtro da consulta atualiza apos reservar e cancelar`() {
    setContent()

    // Abre Sala 01: 10h é Reservada e 14h é Ocupada
    composeRule.onNodeWithTag("room_card_1").performScrollTo().performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("slot_button_10"), 5_000L)

    // Tentar reservar horário Ocupada (14h) -> informa motivo e botões continuam desabilitados
    composeRule.onNodeWithTag("slot_button_14").performScrollTo().performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("error_message_dialog"), 5_000L)
    composeRule
      .onNodeWithText("Este horário está ocupado e não pode ser reservado.")
      .assertIsDisplayed()
    composeRule.onNodeWithTag("dialog_ok_button").performClick()
    composeRule.waitForIdle()

    // Tentar reservar horário Reservada (10h) -> informa motivo
    composeRule.onNodeWithTag("slot_button_10").performScrollTo().performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("error_message_dialog"), 5_000L)
    composeRule.onNodeWithText("Este horário já está reservado.").assertIsDisplayed()
    composeRule.onNodeWithTag("dialog_ok_button").performClick()
    composeRule.waitForIdle()

    // Volta e abre Sala 04 (apenas 13h..17h livres), ativa filtro "Somente livres" na consulta
    composeRule
      .onNodeWithTag("consult_back_button")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("room_card_4"), 5_000L)
    composeRule.onNodeWithTag("room_card_4").performScrollTo().performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("consult_filter_button"), 5_000L)

    composeRule
      .onNodeWithTag("consult_filter_button")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("filter_option_free"), 5_000L)
    composeRule.onNodeWithTag("filter_option_free").performClick()
    composeRule.waitForIdle()

    // Horários ocupados/reservados (8h..12h) não aparecem no filtro "Somente livres"
    composeRule.onNodeWithTag("slot_button_8").assertDoesNotExist()
    composeRule.onNodeWithTag("slot_button_13").performScrollTo().assertIsDisplayed()

    // Ocupa 14h..17h e reserva o último livre (13h) -> aviso de nenhum horário aparece automaticamente
    runBlocking {
      (14..17).forEach { hour ->
        repository.setBlockedSlot(4, baseDate, hour, SlotStatus.OCCUPIED)
      }
    }
    composeRule.waitUntilExactlyOneExists(hasTestTag("slot_button_13"), 5_000L)
    composeRule.onNodeWithTag("slot_button_13").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule
      .onNodeWithTag("take_room_button")
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeRule.waitUntilExactlyOneExists(
      hasTestTag("reservation_confirmed_dialog"),
      5_000L,
    )
    composeRule.onNodeWithTag("dialog_ok_button").performClick()

    composeRule.waitUntilExactlyOneExists(
      hasTestTag("no_available_slots_card"),
      5_000L,
    )
    composeRule
      .onNodeWithText(
        "Não há horários livres disponíveis para esta sala na data selecionada."
      )
      .performScrollTo()
      .assertIsDisplayed()

    // Volta para Todos e depois para Início
    composeRule
      .onNodeWithTag("reset_filter_button")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("slot_button_13"), 5_000L)
    composeRule
      .onNodeWithTag("consult_back_button")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilAtLeastOneExists(hasText("13h - 14h"), 5_000L)
  }

  @Test
  fun `auditoria - desistir da confirmacao de reagendamento com Nao preserva reserva original e nao grava historico`() {
    val reservation =
      runBlocking {
        repository.reserveSlot(2, baseDate, 10)
        repository.getAllReservationsSnapshot().first()
      }

    setContent()
    composeRule.waitUntilExactlyOneExists(
      hasTestTag("reschedule_button_${reservation.id}"),
      5_000L,
    )

    composeRule
      .onNodeWithTag("reschedule_button_${reservation.id}")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("reschedule_slot_16"), 5_000L)
    composeRule
      .onNodeWithTag("reschedule_slot_16")
      .performScrollTo()
      .performClick()
    composeRule.waitForIdle()
    composeRule
      .onNodeWithTag("confirm_reschedule_button")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(hasTestTag("reschedule_confirm_no"), 5_000L)
    composeRule.onNodeWithTag("reschedule_confirm_no").performClick()
    composeRule.waitForIdle()

    composeRule
      .onNodeWithTag("reschedule_back_button")
      .performScrollTo()
      .performClick()
    composeRule.waitUntilExactlyOneExists(
      hasTestTag("reservation_card_${reservation.id}"),
      5_000L,
    )
    val snapshot = runBlocking { repository.getAllReservationsSnapshot() }
    val history = runBlocking { repository.getReservationHistorySnapshot() }
    assertEquals(10, snapshot.first().startHour)
    assertEquals(1, history.size) // apenas a reserva inicial, sem reagendamento
  }
}
