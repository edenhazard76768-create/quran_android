package com.quran.labs.androidquran.ui

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.viewpager.widget.ViewPager

object MemorizeTest : Application.ActivityLifecycleCallbacks {
  private var installed = false

  fun install(app: Application) {
    if (installed) return
    installed = true
    app.registerActivityLifecycleCallbacks(this)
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

  private fun attach(activity: Activity) {
    val root = activity.window.decorView
    if (root.findViewWithTag<View>("testButton") != null) return
    val pager = findPager(root) ?: return
    val density = activity.resources.displayMetrics.density
    fun dp(value: Int) = (value * density).toInt()

    var step = 0
    val cover = TextView(activity).apply {
      text = "سمّع ثم اضغط لكشف السطر"
      textSize = 18f
      gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
      setPadding(dp(16), dp(24), dp(16), 0)
      setTextColor(0xFFFFFFFF.toInt())
      setBackgroundColor(0xFF0F3D33.toInt())
      visibility = View.GONE
    }
    val coverParams = FrameLayout.LayoutParams(
      ViewGroup.LayoutParams.MATCH_PARENT,
      ViewGroup.LayoutParams.MATCH_PARENT
    )
    activity.addContentView(cover, coverParams)

    val button = TextView(activity).apply {
      tag = "testButton"
      text = "🙈 اختبر حفظك"
      textSize = 14f
      setTextColor(0xFFFFFFFF.toInt())
      setBackgroundColor(0x99000000.toInt())
      setPadding(dp(12), dp(8), dp(12), dp(8))
    }
    val buttonParams = FrameLayout.LayoutParams(
      ViewGroup.LayoutParams.WRAP_CONTENT,
      ViewGroup.LayoutParams.WRAP_CONTENT,
      Gravity.BOTTOM or Gravity.RIGHT
    )
    buttonParams.setMargins(0, 0, dp(8), dp(56))
    activity.addContentView(button, buttonParams)

    fun place() {
      coverParams.topMargin = step * root.height / 15
      cover.layoutParams = coverParams
    }

    fun hide() {
      cover.visibility = View.GONE
      button.text = "🙈 اختبر حفظك"
    }

    button.setOnClickListener {
      if (cover.visibility == View.VISIBLE) {
        hide()
      } else {
        step = 0
        place()
        cover.visibility = View.VISIBLE
        button.text = "👁 إظهار الكل"
        root.findViewWithTag<View>("autoRead")?.bringToFront()
        button.bringToFront()
      }
    }
    cover.setOnClickListener {
      step++
      if (step >= 15) hide() else place()
    }
    pager.addOnPageChangeListener(object : ViewPager.SimpleOnPageChangeListener() {
      override fun onPageSelected(position: Int) {
        step = 0
        place()
      }
    })
  }

  override fun onActivityResumed(activity: Activity) {
    if (activity.javaClass.simpleName == "PagerActivity") {
      activity.window.decorView.post { attach(activity) }
    }
  }

  override fun onActivityCreated(activity: Activity, state: Bundle?) {}
  override fun onActivityStarted(activity: Activity) {}
  override fun onActivityPaused(activity: Activity) {}
  override fun onActivityStopped(activity: Activity) {}
  override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
  override fun onActivityDestroyed(activity: Activity) {}
}
