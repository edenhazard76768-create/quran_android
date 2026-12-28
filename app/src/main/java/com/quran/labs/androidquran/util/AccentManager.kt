package com.quran.labs.androidquran.util

import android.app.Activity
import android.app.Application
import android.content.SharedPreferences
import android.os.Bundle
import androidx.preference.PreferenceManager
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.QuranAccent

object AccentManager : Application.ActivityLifecycleCallbacks,
  SharedPreferences.OnSharedPreferenceChangeListener {

  private const val KEY = "appAccent"
  private val activities = mutableSetOf<Activity>()

  fun init(app: Application) {
    val prefs = PreferenceManager.getDefaultSharedPreferences(app)
    prefs.registerOnSharedPreferenceChangeListener(this)
    app.registerActivityLifecycleCallbacks(this)
    update(prefs)
  }

  private var style = R.style.Accent_Emerald

  private fun update(prefs: SharedPreferences) {
    val (newStyle, accent) = when (prefs.getString(KEY, "emerald")) {
      "navy" -> R.style.Accent_Navy to QuranAccent.NavyGold
      "maroon" -> R.style.Accent_Maroon to QuranAccent.Maroon
      "olive" -> R.style.Accent_Olive to QuranAccent.Olive
      "copper" -> R.style.Accent_Copper to QuranAccent.Copper
      else -> R.style.Accent_Emerald to QuranAccent.Emerald
    }
    style = newStyle
    QuranAccent.current = accent
  }

  override fun onSharedPreferenceChanged(prefs: SharedPreferences, key: String?) {
    if (key == KEY) {
      update(prefs)
      activities.toList().forEach { it.recreate() }
    }
  }

  override fun onActivityCreated(activity: Activity, state: Bundle?) {
    activities.add(activity)
    activity.theme.applyStyle(style, true)
  }

  override fun onActivityDestroyed(activity: Activity) {
    activities.remove(activity)
  }

  override fun onActivityStarted(activity: Activity) {}
  override fun onActivityResumed(activity: Activity) {}
  override fun onActivityPaused(activity: Activity) {}
  override fun onActivityStopped(activity: Activity) {}
  override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
}
