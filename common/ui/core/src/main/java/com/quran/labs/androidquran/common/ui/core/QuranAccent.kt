package com.quran.labs.androidquran.common.ui.core

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * The accent color the app icon lends the interface.
 *
 * @param onLight text and glyphs drawn on a filled [light] background
 * @param onDark text and glyphs drawn on a filled [dark] background
 */
@Immutable
data class QuranAccent(
  val light: Color,
  val dark: Color,
  val onLight: Color = Color.White,
  val onDark: Color
) {

  companion object {
    // keep in sync with accent_navy_gold, which xml views take through ?attr/quranAccent
    val NavyGold = QuranAccent(
      light = Color(0xFF1F6FB2),
      dark = Color(0xFFE2AF56),
      onDark = Color(0xFF000A3D)
    )

    val Emerald = QuranAccent(
      light = Color(0xFF0F3D33),
      dark = Color(0xFF8FD1BC),
      onDark = Color(0xFF00201A)
    )

    val Maroon = QuranAccent(
      light = Color(0xFF6D1F33),
      dark = Color(0xFFF0B3BF),
      onDark = Color(0xFF3B0716)
    )

    val Olive = QuranAccent(
      light = Color(0xFF55602A),
      dark = Color(0xFFD3DC9B),
      onDark = Color(0xFF232A00)
    )

    val Copper = QuranAccent(
      light = Color(0xFF8A4B25),
      dark = Color(0xFFF2B68C),
      onDark = Color(0xFF3D1A00)
    )

    /** The accent [QuranTheme] uses. */
    var current: QuranAccent by mutableStateOf(Emerald)
  }
}
