package com.quran.mobile.feature.pagetheme

import android.content.Context
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.StringRes

enum class PageTheme(
  val storageKey: String,
  @StringRes private val nameRes: Int,
  @ColorRes private val backgroundColorRes: Int
) {
  Light(PageThemeConstants.PAGE_THEME_LIGHT, R.string.theme_light, R.color.page_theme_light_bg),
  Sepia(PageThemeConstants.PAGE_THEME_SEPIA, R.string.page_theme_sepia, R.color.page_theme_sepia_bg);

  fun getDisplayName(context: Context): String = context.getString(nameRes)

  @ColorInt
  fun backgroundColor(context: Context): Int {
    val prefs = context.getSharedPreferences(
      context.packageName + "_preferences", Context.MODE_PRIVATE
    )
    return when (prefs.getString("appAccent", "emerald")) {
      "emerald" -> 0xFFEEF6EF.toInt()
      "navy" -> 0xFFEDF3FA.toInt()
      "maroon" -> 0xFFFAEFF0.toInt()
      "olive" -> 0xFFF3F1E1.toInt()
      "copper" -> 0xFFFAF0E2.toInt()
      else -> context.getColor(backgroundColorRes)
    }
  }

  companion object {
    @JvmStatic
    fun fromKey(key: String): PageTheme = entries.firstOrNull { it.storageKey == key } ?: Light
  }
}
