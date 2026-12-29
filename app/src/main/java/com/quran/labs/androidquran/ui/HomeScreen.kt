package com.quran.labs.androidquran.ui

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.quran.labs.androidquran.QuranPreferenceActivity

object HomeScreen {
  private const val PAGES = 604
  private const val GOLD = 0xFFC9A24B.toInt()

  fun show(activity: QuranActivity, onContinue: () -> Unit) {
    MemorizeTest.install(activity.application)
    val prefs = activity.getSharedPreferences(
      activity.packageName + "_preferences", Context.MODE_PRIVATE
    )
    val (accent, background) = when (prefs.getString("appAccent", "emerald")) {
      "navy" -> 0xFF1F4E79.toInt() to 0xFFEDF3FA.toInt()
      "maroon" -> 0xFF6D1F33.toInt() to 0xFFFAEFF0.toInt()
      "olive" -> 0xFF55602A.toInt() to 0xFFF3F1E1.toInt()
      "copper" -> 0xFF8A4B25.toInt() to 0xFFFAF0E2.toInt()
      else -> 0xFF0F3D33.toInt() to 0xFFEEF6EF.toInt()
    }
    fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()

    val dialog = Dialog(activity, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
    val column = LinearLayout(activity).apply {
      orientation = LinearLayout.VERTICAL
      layoutDirection = View.LAYOUT_DIRECTION_RTL
      setPadding(dp(20), dp(48), dp(20), dp(32))
    }
    column.addView(TextView(activity).apply {
      text = "القرآن الكريم"
      textSize = 30f
      gravity = Gravity.CENTER
      setTextColor(accent)
      setPadding(0, 0, 0, dp(20))
    })

    fun card(title: String, action: () -> Unit): TextView {
      val view = TextView(activity).apply {
        text = title
        textSize = 20f
        gravity = Gravity.CENTER
        setTextColor(0xFFFFFFFF.toInt())
        setPadding(dp(16), dp(20), dp(16), dp(20))
        this.background = GradientDrawable().apply {
          setColor(accent)
          cornerRadius = dp(22).toFloat()
          setStroke(dp(2), GOLD)
        }
        setOnClickListener { action() }
      }
      val params = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
      )
      params.bottomMargin = dp(12)
      column.addView(view, params)
      return view
    }

    fun khatma() {
      val perDay = prefs.getInt("khatmaPerDay", 0)
      if (perDay == 0) {
        val days = intArrayOf(15, 30, 60)
        AlertDialog.Builder(activity)
          .setTitle("في كم يوم تختم؟")
          .setItems(arrayOf("١٥ يوم", "٣٠ يوم", "٦٠ يوم")) { _, index ->
            prefs.edit()
              .putInt("khatmaPerDay", (PAGES + days[index] - 1) / days[index])
              .putInt("khatmaPage", 1)
              .apply()
            khatma()
          }
          .show()
      } else {
        val start = prefs.getInt("khatmaPage", 1)
        val end = minOf(start + perDay - 1, PAGES)
        AlertDialog.Builder(activity)
          .setTitle("وردك: من صفحة $start إلى $end")
          .setPositiveButton("افتح الورد") { _, _ -> activity.jumpTo(start) }
          .setNegativeButton("أتممته") { _, _ ->
            val next = if (end >= PAGES) 1 else end + 1
            prefs.edit().putInt("khatmaPage", next).apply()
          }
          .setNeutralButton("خطة جديدة") { _, _ ->
            prefs.edit().remove("khatmaPerDay").apply()
            khatma()
          }
          .show()
      }
    }

    card("أكمل من حيث وقفت") { onContinue() }
    card("المصحف") { activity.jumpTo(1) }
    card("الفهرس") { dialog.dismiss() }
    card("خطة الختمة") { khatma() }
    card("اختبار الحفظ") {
      dialog.dismiss()
      Toast.makeText(activity, "اختر السورة ثم اضغط: اختبر حفظك", Toast.LENGTH_LONG).show()
    }
    card("اختبار التجويد") { TajweedPage.show(activity) }

    fun turnLabel() =
      if (prefs.getBoolean("paperTurn", true)) "تقليب الورقة: يعمل" else "تقليب الورقة: متوقف"
    val turn = card(turnLabel()) {}
    turn.setOnClickListener {
      prefs.edit().putBoolean("paperTurn", !prefs.getBoolean("paperTurn", true)).apply()
      turn.text = turnLabel()
    }

    card("الإعدادات") {
      dialog.dismiss()
      activity.startActivity(Intent(activity, QuranPreferenceActivity::class.java))
    }

    dialog.setContentView(ScrollView(activity).apply {
      setBackgroundColor(background)
      isFillViewport = true
      addView(column)
    })
    dialog.show()
  }
}
