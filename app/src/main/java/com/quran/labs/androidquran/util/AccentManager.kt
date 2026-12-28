package com.quran.labs.androidquran.util

import android.app.Activity
import android.app.Application
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.widget.Toolbar
import androidx.preference.PreferenceManager
import com.quran.labs.androidquran.R
import com.quran.labs.androidquran.common.ui.core.QuranAccent
import com.quran.labs.androidquran.ui.HomeScreen
import com.quran.labs.androidquran.ui.QuranActivity

object AccentManager : Application.ActivityLifecycleCallbacks,
  SharedPreferences.OnSharedPreferenceChangeListener {

  private const val KEY = "appAccent"
  private val activities = mutableSetOf<Activity>()
  private var showHome = false
  private var style = R.style.Accent_Emerald

  fun init(app: Application) {
    val prefs = PreferenceManager.getDefaultSharedPreferences(app)
    prefs.registerOnSharedPreferenceChangeListener(this)
    app.registerActivityLifecycleCallbacks(this)
    update(prefs)
  }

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
    if (activity is QuranActivity && state == null && activity.intent?.action == null) {
      showHome = true
    }
  }

  override fun onActivityResumed(activity: Activity) {
    if (showHome && activity is QuranActivity) {
      showHome = false
      HomeScreen.show(activity) {
        activity.findViewById<Toolbar>(R.id.toolbar)
          .menu.performIdentifierAction(R.id.last_page, 0)
      }
    }
  }

  override fun onActivityDestroyed(activity: Activity) {
    activities.remove(activity)
  }

  override fun onActivityStarted(activity: Activity) {}
  override fun onActivityPaused(activity: Activity) {}
  override fun onActivityStopped(activity: Activity) {}
  override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
}
