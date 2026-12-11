package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppThemeMode
import com.example.ui.BibliotecaApp
import com.example.ui.LibraryViewModel
import com.example.ui.LibraryViewModelFactory
import com.example.ui.theme.BibliotecaTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val app = application as BibliotecaApplication
    val factory = LibraryViewModelFactory(app.repository, app.timeProvider)
    val viewModel = ViewModelProvider(this, factory)[LibraryViewModel::class.java]

    setContent {
      val themeMode by app.themePreferences.themeMode.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val isDarkTheme =
        when (themeMode) {
          AppThemeMode.SYSTEM -> systemDark
          AppThemeMode.LIGHT -> false
          AppThemeMode.DARK -> true
        }

      BibliotecaTheme(darkTheme = isDarkTheme) {
        BibliotecaApp(
          viewModel = viewModel,
          isDarkTheme = isDarkTheme,
          onToggleTheme = { app.themePreferences.toggleTheme(isDarkTheme) },
        )
      }
    }
  }
}
