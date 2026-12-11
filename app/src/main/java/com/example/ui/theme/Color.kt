package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AwaazThemePreset(
  val title: String,
  val subtitle: String,
  val swatchPrimary: Color,
  val swatchAccent: Color,
) {
  MAROON_CLASSIC("Maroon Classic", "Warm cream & deep maroon", Color(0xFF3B1A12), Color(0xFFF3E4DC)),
  ROSEWOOD_MAROON("Rosewood Maroon", "Soft blush & berry maroon", Color(0xFF6B213A), Color(0xFFF6DFE5)),
}

enum class AwaazFontPreset(
  val title: String,
  val subtitle: String,
) {
  POPPINS_PRO("Poppins Pro", "Clean editorial rounded"),
  OUTFIT_MODERN("Outfit Brand", "Crisp geometric clarity"),
  JAKARTA_SOFT("Jakarta Soft", "Warm & approachable"),
}

@Immutable
data class AwaazPalette(
  val isDark: Boolean,
  val background: Color,
  val card: Color,
  val cardElevated: Color,
  val pill: Color,
  val primary: Color,
  val primaryDark: Color,
  val primarySoft: Color,
  val softTint: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val border: Color,
  val chipOutline: Color,
  val glowColor: Color,
  val verifiedBlue: Color = Color(0xFF2B7CE9),
  val liveRed: Color = Color(0xFFD63636),
  val activeAccent: Color = Color(0xFF8C3653),
  val gold: Color = Color(0xFFD99B26),
)

fun paletteFor(preset: AwaazThemePreset, isDark: Boolean): AwaazPalette {
  return if (!isDark) {
    when (preset) {
      AwaazThemePreset.MAROON_CLASSIC -> AwaazPalette(
        isDark = false,
        background = Color(0xFFFAF6F0),
        card = Color(0xFFFFFFFF),
        cardElevated = Color(0xFFFFFCF9),
        pill = Color(0xFFF4EDE4),
        primary = Color(0xFF3B1A12),
        primaryDark = Color(0xFF260F09),
        primarySoft = Color(0xFF6B213A),
        softTint = Color(0xFFF3E4DC),
        textPrimary = Color(0xFF1D100C),
        textSecondary = Color(0xFF6C574F),
        border = Color(0xFFEAE0D4),
        chipOutline = Color(0xFFCDBDAE),
        glowColor = Color(0xFF8C3653),
        activeAccent = Color(0xFF6B213A),
      )
      AwaazThemePreset.ROSEWOOD_MAROON -> AwaazPalette(
        isDark = false,
        background = Color(0xFFFDF7F6),
        card = Color(0xFFFFFFFF),
        cardElevated = Color(0xFFFFFCFC),
        pill = Color(0xFFF8ECEE),
        primary = Color(0xFF6B213A),
        primaryDark = Color(0xFF4B1427),
        primarySoft = Color(0xFF8C3653),
        softTint = Color(0xFFF6DFE5),
        textPrimary = Color(0xFF231017),
        textSecondary = Color(0xFF70565E),
        border = Color(0xFFEFDFE2),
        chipOutline = Color(0xFFD9BCC3),
        glowColor = Color(0xFF8C3653),
        activeAccent = Color(0xFF8C3653),
      )
    }
  } else {
    when (preset) {
      AwaazThemePreset.MAROON_CLASSIC -> AwaazPalette(
        isDark = true,
        background = Color(0xFF15110F),
        card = Color(0xFF221C19),
        cardElevated = Color(0xFF2B2420),
        pill = Color(0xFF2F2723),
        primary = Color(0xFFA85742),
        primaryDark = Color(0xFF3B1A12),
        primarySoft = Color(0xFFD9A27C),
        softTint = Color(0xFF342721),
        textPrimary = Color(0xFFF5EDE8),
        textSecondary = Color(0xFFB5A49B),
        border = Color(0xFF382F2A),
        chipOutline = Color(0xFF473C36),
        glowColor = Color(0xFFD9A27C),
        verifiedBlue = Color(0xFF62A8F5),
        liveRed = Color(0xFFEA8686),
        activeAccent = Color(0xFFD9A27C),
        gold = Color(0xFFE4B95A),
      )
      AwaazThemePreset.ROSEWOOD_MAROON -> AwaazPalette(
        isDark = true,
        background = Color(0xFF160B10),
        card = Color(0xFF221218),
        cardElevated = Color(0xFF2D1820),
        pill = Color(0xFF341C25),
        primary = Color(0xFFD6789B),
        primaryDark = Color(0xFF4B1427),
        primarySoft = Color(0xFFE699B5),
        softTint = Color(0xFF3B1E29),
        textPrimary = Color(0xFFF9EEF2),
        textSecondary = Color(0xFFC8AAB5),
        border = Color(0xFF452833),
        chipOutline = Color(0xFF613A49),
        glowColor = Color(0xFFEB8CB0),
        verifiedBlue = Color(0xFF62A8F5),
        liveRed = Color(0xFFF06A6A),
        activeAccent = Color(0xFFE699B5),
        gold = Color(0xFFF0B949),
      )
    }
  }
}

val LocalAwaazPalette = staticCompositionLocalOf { paletteFor(AwaazThemePreset.MAROON_CLASSIC, isDark = false) }
