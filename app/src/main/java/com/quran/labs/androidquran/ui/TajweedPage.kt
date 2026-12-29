package com.quran.labs.androidquran.ui

import android.Manifest
import android.app.Dialog
import android.content.pm.PackageManager
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

object TajweedPage {
  private const val HOST = "obadx.github.io"
  private const val URL = "https://obadx.github.io/quran-muaalem/"

  fun show(activity: QuranActivity) {
    val mic = Manifest.permission.RECORD_AUDIO
    if (activity.checkSelfPermission(mic) != PackageManager.PERMISSION_GRANTED) {
      activity.requestPermissions(arrayOf(mic), 77)
      Toast.makeText(activity, "بعد السماح اضغط البطاقة مرة ثانية", Toast.LENGTH_LONG).show()
      return
    }
    AlertDialog.Builder(activity)
      .setTitle("تنبيه")
      .setMessage(
        "المعلم القرآني (مشروع obadx) نموذج ذكاء اصطناعي قد يخطئ، وهو للإعانة فقط " +
          "ولا يعتمد عليه، وليس بديلاً عن معلم متقن مجاز. يحتاج إلى الإنترنت."
      )
      .setPositiveButton("فهمت") { _, _ -> open(activity) }
      .show()
  }

  private fun open(activity: QuranActivity) {
    val web = WebView(activity)
    web.settings.javaScriptEnabled = true
    web.settings.domStorageEnabled = true
    web.settings.mediaPlaybackRequiresUserGesture = false
    web.webViewClient = object : WebViewClient() {
      override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
        request.url.host != HOST
    }
    web.webChromeClient = object : WebChromeClient() {
      override fun onPermissionRequest(request: PermissionRequest) {
        val audio = PermissionRequest.RESOURCE_AUDIO_CAPTURE
        if (request.origin.host == HOST && request.resources.contains(audio)) {
          request.grant(arrayOf(audio))
        } else {
          request.deny()
        }
      }
    }
    val frame = FrameLayout(activity)
    frame.fitsSystemWindows = true
    frame.addView(web)
    val dialog = Dialog(activity, android.R.style.Theme_DeviceDefault_Light_NoActionBar)
    dialog.setContentView(frame)
    dialog.setOnDismissListener {
      frame.removeView(web)
      web.destroy()
    }
    dialog.show()
    web.loadUrl(URL)
  }
}
