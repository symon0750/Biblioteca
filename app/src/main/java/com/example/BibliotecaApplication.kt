package com.example

import android.app.Application
import com.example.data.LibraryRepository
import com.example.data.SharedPrefsThemePreferences
import com.example.data.ThemePreferences
import com.example.data.local.LibraryDatabase
import com.example.domain.SystemTimeProvider
import com.example.domain.TimeProvider
import com.example.notifications.AndroidReminderScheduler
import com.example.notifications.ReminderScheduler

class BibliotecaApplication : Application() {
  val timeProvider: TimeProvider by lazy { SystemTimeProvider() }

  val database: LibraryDatabase by lazy { LibraryDatabase.create(this) }

  val reminderScheduler: ReminderScheduler by lazy {
    AndroidReminderScheduler(this)
  }

  val themePreferences: ThemePreferences by lazy {
    SharedPrefsThemePreferences(this)
  }

  val repository: LibraryRepository by lazy {
    LibraryRepository(
      database = database,
      timeProvider = timeProvider,
      reminderScheduler = reminderScheduler,
    )
  }
}
