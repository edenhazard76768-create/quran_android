package com.quran.labs.androidquran.util

import android.app.Activity
import android.app.Application
import android.content.SharedPreferences
import android.graphics.Rect
import android.os.Bundle
import android.view.Choreographer
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.core.widget.NestedScrollView
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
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
  private var reader: AutoReader? = null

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

  private fun findPager(view: View): ViewPager? {
    if (view is ViewPager) return view
    if (view is ViewGroup) {
      for (i in 0 until view.childCount) {
        findPager(view.getChildAt(i))?.let { return it }
      }
    }
    return null
  }

  private val paperTurn = ViewPager.PageTransformer { page, position ->
    val turning = position > 0f && position < 1f
    page.alpha = if (position <= -1f || position >= 1f) 0f else 1f
    page.translationX = if (position > -1f && position < 1f) -position * page.width else 0f
    page.translationZ = if (turning) 1f else 0f
    page.cameraDistance = 12000f * page.resources.displayMetrics.density
    page.pivotX = page.width.toFloat()
    page.pivotY = page.height / 2f
    page.rotationY = if (turning) 90f * position else 0f
  }

  private class AutoReader(
    private val activity: Activity,
    private val pager: ViewPager,
    private val button: TextView
  ) : Choreographer.FrameCallback {
    private val prefs = PreferenceManager.getDefaultSharedPreferences(activity)
    private var running = false
    private var last = 0L
    private var pixels = 0f
    private var waited = 0f
    private var scrolled = false

    fun toggle() {
      if (running) stop() else start()
    }

    private fun start() {
      running = true
      last = 0L
      pixels = 0f
      waited = 0f
      scrolled = false
      button.text = "⏸ إيقاف"
      button.keepScreenOn = true
      Choreographer.getInstance().postFrameCallback(this)
    }

    fun stop() {
      running = false
      button.text = "▶ تلقائي"
      button.keepScreenOn = false
      Choreographer.getInstance().removeFrameCallback(this)
    }

    fun chooseSpeed() {
      AlertDialog.Builder(activity)
        .setTitle("سرعة القراءة")
        .setSingleChoiceItems(
          arrayOf("بطيئة جدًا", "بطيئة", "متوسطة", "سريعة"),
          prefs.getInt("readSpeed", 1)
        ) { dialog, index ->
          prefs.edit().putInt("readSpeed", index).apply()
          dialog.dismiss()
        }
        .show()
    }

    private fun findScroller(view: View): View? {
      if (view.visibility != View.VISIBLE || view.alpha == 0f) return null
      val scrolls = view is ScrollView || view is NestedScrollView || view is RecyclerView
      if (scrolls && view.canScrollVertically(1) && view.getGlobalVisibleRect(Rect())) return view
      if (view is ViewGroup) {
        for (i in 0 until view.childCount) {
          findScroller(view.getChildAt(i))?.let { return it }
        }
      }
      return null
    }

    override fun doFrame(now: Long) {
      if (!running) return
      val seconds = if (last == 0L) 0f else minOf((now - last) / 1_000_000_000f, 0.1f)
      last = now
      val speed = prefs.getInt("readSpeed", 1)
      val scroller = findScroller(pager)
      if (scroller != null) {
        scrolled = true
        waited = 0f
        val density = activity.resources.displayMetrics.density
        pixels += floatArrayOf(7f, 12f, 20f, 32f)[speed] * density * seconds
        val whole = pixels.toInt()
        if (whole > 0) {
          scroller.scrollBy(0, whole)
          pixels -= whole
        }
      } else {
        waited += seconds
        val limit = if (scrolled) 4f else floatArrayOf(120f, 90f, 60f, 40f)[speed]
        if (waited >= limit) {
          waited = 0f
          scrolled = false
          if (pager.currentItem > 0) {
            pager.setCurrentItem(pager.currentItem - 1, true)
          } else {
            stop()
            return
          }
        }
      }
      Choreographer.getInstance().postFrameCallback(this)
    }
  }

  private fun addReader(activity: Activity, pager: ViewPager) {
    val density = activity.resources.displayMetrics.density
    fun dp(value: Int) = (value * density).toInt()
    var button = activity.window.decorView.findViewWithTag<TextView>("autoRead")
    if (button == null) {
      button = TextView(activity).apply {
        tag = "autoRead"
        text = "▶ تلقائي"
        textSize = 14f
        setTextColor(0xFFFFFFFF.toInt())
        setBackgroundColor(0x99000000.toInt())
        setPadding(dp(12), dp(8), dp(12), dp(8))
      }
      val params = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
        Gravity.BOTTOM or Gravity.LEFT
      )
      params.setMargins(dp(8), 0, 0, dp(56))
      activity.addContentView(button, params)
    }
    reader?.stop()
    val newReader = AutoReader(activity, pager, button)
    reader = newReader
    button.setOnClickListener { newReader.toggle() }
    button.setOnLongClickListener {
      newReader.chooseSpeed()
      true
    }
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
    if (activity.javaClass.simpleName == "PagerActivity") {
      val enabled = PreferenceManager.getDefaultSharedPreferences(activity)
        .getBoolean("paperTurn", true)
      val root = activity.window.decorView
      root.post {
        val pager = findPager(root) ?: return@post
        pager.setPageTransformer(false, if (enabled) paperTurn else null)
        addReader(activity, pager)
      }
    }
  }

  override fun onActivityPaused(activity: Activity) {
    if (activity.javaClass.simpleName == "PagerActivity") reader?.stop()
  }

  override fun onActivityDestroyed(activity: Activity) {
    activities.remove(activity)
  }

  override fun onActivityStarted(activity: Activity) {}
  override fun onActivityStopped(activity: Activity) {}
  override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
}
