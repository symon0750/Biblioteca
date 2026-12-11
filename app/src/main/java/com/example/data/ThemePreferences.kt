package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val storageValue: String) {
  SYSTEM("system"),
  LIGHT("light"),
  DARK("dark");

  companion object {
    fun fromStorageValue(value: String?): AppThemeMode =
      entries.firstOrNull { it.storageValue == value } ?: SYSTEM
  }
}

interface ThemePreferences {
  val themeMode: StateFlow<AppThemeMode>

  fun setThemeMode(mode: AppThemeMode)

  fun toggleTheme(currentlyDark: Boolean) {
    setThemeMode(if (currentlyDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
  }
}

class SharedPrefsThemePreferences(context: Context) : ThemePreferences {
  private val prefs =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _themeMode =
    MutableStateFlow(AppThemeMode.fromStorageValue(prefs.getString(KEY_THEME_MODE, null)))

  override val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

  override fun setThemeMode(mode: AppThemeMode) {
    prefs.edit().putString(KEY_THEME_MODE, mode.storageValue).apply()
    _themeMode.value = mode
  }

  companion object {
    private const val PREFS_NAME = "biblioteca_theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
  }
}
