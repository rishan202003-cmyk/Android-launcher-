package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
  primary = CoralDawnGlow,
  onPrimary = MidnightInk,
  primaryContainer = CoralDawnDeep,
  onPrimaryContainer = DawnCream,
  secondary = PeriwinkleLight,
  onSecondary = MidnightInk,
  secondaryContainer = MidnightMuted,
  onSecondaryContainer = PeriwinkleSoft,
  tertiary = SageMint,
  onTertiary = MidnightInk,
  background = MidnightInk,
  onBackground = DawnCream,
  surface = MidnightSlate,
  onSurface = DawnCream,
  surfaceVariant = MidnightMuted,
  onSurfaceVariant = InkBodyDark,
  outline = OutlineDark,
  outlineVariant = Color(0xFF26344D),
)

private val LightColorScheme = lightColorScheme(
  primary = CoralDawn,
  onPrimary = Color.White,
  primaryContainer = CoralDawnSoft,
  onPrimaryContainer = CoralDawnDeep,
  secondary = PeriwinkleSky,
  onSecondary = Color.White,
  secondaryContainer = PeriwinkleSoft,
  onSecondaryContainer = MidnightInk,
  tertiary = SageMint,
  onTertiary = Color.White,
  background = DawnCream,
  onBackground = MidnightInk,
  surface = Color.White,
  onSurface = MidnightInk,
  surfaceVariant = DawnSand,
  onSurfaceVariant = InkBodyLight,
  outline = OutlineLight,
  outlineVariant = DawnApricot,
)

val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(20.dp),
  large = RoundedCornerShape(28.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun HelloWorldTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
