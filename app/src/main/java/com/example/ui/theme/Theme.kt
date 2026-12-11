package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val AwaazShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

enum class ThemeAppearanceMode(val label: String) {
  LIGHT("Light"),
  DARK("Dark"),
}

@Composable
fun AwaazTheme(
  themePreset: AwaazThemePreset = AwaazThemePreset.MAROON_CLASSIC,
  fontPreset: AwaazFontPreset = AwaazFontPreset.POPPINS_PRO,
  appearanceMode: ThemeAppearanceMode = ThemeAppearanceMode.LIGHT,
  content: @Composable () -> Unit,
) {
  val isDark = appearanceMode == ThemeAppearanceMode.DARK
  val palette = paletteFor(themePreset, isDark = isDark)
  val colorScheme = if (isDark) {
    darkColorScheme(
      primary = palette.primary,
      onPrimary = Color(0xFF190A07),
      primaryContainer = palette.softTint,
      onPrimaryContainer = palette.textPrimary,
      secondary = palette.primarySoft,
      onSecondary = Color(0xFF190A07),
      secondaryContainer = palette.pill,
      onSecondaryContainer = palette.textPrimary,
      tertiary = palette.activeAccent,
      onTertiary = Color.White,
      background = palette.background,
      onBackground = palette.textPrimary,
      surface = palette.card,
      onSurface = palette.textPrimary,
      surfaceVariant = palette.pill,
      onSurfaceVariant = palette.textSecondary,
      outline = palette.border,
      error = palette.liveRed,
      onError = Color.White,
    )
  } else {
    lightColorScheme(
      primary = palette.primary,
      onPrimary = Color.White,
      primaryContainer = palette.softTint,
      onPrimaryContainer = palette.primaryDark,
      secondary = palette.primarySoft,
      onSecondary = Color.White,
      secondaryContainer = palette.pill,
      onSecondaryContainer = palette.textPrimary,
      tertiary = palette.activeAccent,
      onTertiary = Color.White,
      background = palette.background,
      onBackground = palette.textPrimary,
      surface = palette.card,
      onSurface = palette.textPrimary,
      surfaceVariant = palette.pill,
      onSurfaceVariant = palette.textSecondary,
      outline = palette.border,
      error = palette.liveRed,
      onError = Color.White,
    )
  }

  CompositionLocalProvider(LocalAwaazPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typographyFor(fontPreset),
      shapes = AwaazShapes,
      content = content,
    )
  }
}
