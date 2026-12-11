package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class BibliotecaExtendedColors(
  val headerBackground: Color,
  val headerContent: Color,
  val statusFree: Color,
  val statusReserved: Color,
  val statusOccupied: Color,
  val actionReschedule: Color,
  val dateBannerBackground: Color,
  val dateBannerContent: Color,
  val disabledContainer: Color,
  val disabledContent: Color,
)

private val LightExtendedColors =
  BibliotecaExtendedColors(
    headerBackground = HeaderGreen,
    headerContent = Color.White,
    statusFree = StatusFreeGreen,
    statusReserved = StatusReservedMustard,
    statusOccupied = StatusOccupiedRed,
    actionReschedule = ActionRescheduleOrange,
    dateBannerBackground = DateBannerMustard,
    dateBannerContent = DateBannerText,
    disabledContainer = DisabledGrayLight,
    disabledContent = DisabledTextLight,
  )

private val DarkExtendedColors =
  BibliotecaExtendedColors(
    headerBackground = HeaderGreenDark,
    headerContent = Color.White,
    statusFree = StatusFreeGreenDarkTheme,
    statusReserved = StatusReservedMustard,
    statusOccupied = StatusOccupiedRedDarkTheme,
    actionReschedule = ActionRescheduleOrangeDarkTheme,
    dateBannerBackground = DateBannerMustard,
    dateBannerContent = DateBannerText,
    disabledContainer = DisabledGrayDark,
    disabledContent = DisabledTextDark,
  )

val LocalBibliotecaColors =
  staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme =
  lightColorScheme(
    primary = HeaderGreen,
    onPrimary = Color.White,
    secondary = StatusReservedMustard,
    onSecondary = DateBannerText,
    tertiary = ActionRescheduleOrange,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = LightOnBackground,
    surface = CreamSurface,
    onSurface = LightOnBackground,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = StatusOccupiedRed,
    onError = Color.White,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = StatusFreeGreenDarkTheme,
    onPrimary = Color.White,
    secondary = StatusReservedMustard,
    onSecondary = DateBannerText,
    tertiary = ActionRescheduleOrangeDarkTheme,
    onTertiary = Color.White,
    background = GraphiteBackground,
    onBackground = DarkOnBackground,
    surface = GraphiteSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = GraphiteSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = StatusOccupiedRedDarkTheme,
    onError = Color.White,
  )

object BibliotecaThemeExtras {
  val colors: BibliotecaExtendedColors
    @Composable get() = LocalBibliotecaColors.current
}

@Composable
fun BibliotecaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

  CompositionLocalProvider(LocalBibliotecaColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
