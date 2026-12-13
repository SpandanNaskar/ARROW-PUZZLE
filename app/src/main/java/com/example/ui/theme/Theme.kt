package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
  primary = ArrowActiveBlue,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE8F1FF),
  onPrimaryContainer = ArrowNavy,
  secondary = ArrowNavy,
  onSecondary = Color.White,
  secondaryContainer = PuzzleSurfaceVariant,
  onSecondaryContainer = TextPrimary,
  tertiary = ArrowHintGreen,
  onTertiary = Color.White,
  error = ArrowBlockedRed,
  onError = Color.White,
  background = PuzzleBackground,
  onBackground = TextPrimary,
  surface = PuzzleSurface,
  onSurface = TextPrimary,
  surfaceVariant = PuzzleSurfaceVariant,
  onSurfaceVariant = TextSecondary,
  outline = BorderSubtle,
)

@Composable
fun ArrowPuzzleTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = LightColorScheme,
    typography = ArrowPuzzleTypography,
    content = content,
  )
}
