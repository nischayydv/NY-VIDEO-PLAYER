package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = PrimaryRed,
    secondary = AccentOrange,
    tertiary = SoftBlue,
    background = BackgroundObsidian,
    surface = SurfaceObsidian,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderColor
  )

private val LightColorScheme = DarkColorScheme // Always premium dark mode for streaming experience

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark mode for premium cinematic stream overlay
  dynamicColor: Boolean = false, // Enforce our custom branding colors for Netflix/Disney+ consistency
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
