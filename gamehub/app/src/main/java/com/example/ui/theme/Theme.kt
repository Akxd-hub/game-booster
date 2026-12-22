package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GameHubDarkColorScheme = darkColorScheme(
  primary = TelemetryCyan,
  onPrimary = OnAccentDark,
  primaryContainer = TelemetryCyanDim,
  onPrimaryContainer = TelemetryCyanSoft,
  secondary = TacticalEmerald,
  onSecondary = OnAccentDark,
  secondaryContainer = TacticalEmeraldDim,
  onSecondaryContainer = TacticalEmerald,
  tertiary = ThermalAmber,
  onTertiary = OnAccentDark,
  tertiaryContainer = ThermalAmberDim,
  onTertiaryContainer = ThermalAmber,
  error = ThermalCrimson,
  onError = TextPrimary,
  errorContainer = ThermalCrimsonDim,
  onErrorContainer = ThermalCrimson,
  background = ObsidianBg,
  onBackground = TextPrimary,
  surface = SlateSurface,
  onSurface = TextPrimary,
  surfaceVariant = SlateCard,
  onSurfaceVariant = TextSecondary,
  surfaceContainerLowest = ObsidianBg,
  surfaceContainerLow = SlateSurface,
  surfaceContainer = SlateCard,
  surfaceContainerHigh = SlateElevated,
  surfaceContainerHighest = SlateHighest,
  outline = HairlineBright,
  outlineVariant = HairlineBorder,
)

private val GameHubShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GameHubTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = GameHubDarkColorScheme,
    typography = GameHubTypography,
    shapes = GameHubShapes,
    content = content,
  )
}
