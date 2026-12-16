package com.roz.habits

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private lateinit var web: WebView
    private var chooser: ValueCallback<Array<Uri>>? = null

    inner class Bridge {
        @JavascriptInterface
        fun isApp(): Boolean = true

        @JavascriptInterface
        fun isDark(): Boolean {
            val mode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            return mode == Configuration.UI_MODE_NIGHT_YES
        }

        @JavascriptInterface
        fun syncWater(date: String, total: Int, goal: Int) {
            WaterStore.sync(this@MainActivity, date, total, goal)
        }

        @JavascriptInterface
        fun takePendingWater(): String = WaterStore.takePending(this@MainActivity)

        @JavascriptInterface
        fun getReminder(): String {
            val p = Reminder.prefs(this@MainActivity)
            return p.getBoolean("on", false).toString() + "," +
                p.getInt("h", 20) + "," + p.getInt("m", 0)
        }

        @JavascriptInterface
        fun setReminder(on: Boolean, h: Int, m: Int) {
            Reminder.prefs(this@MainActivity).edit()
                .putBoolean("on", on).putInt("h", h).putInt("m", m).apply()
            if (on && Build.VERSION.SDK_INT >= 33) {
                runOnUiThread {
                    val perm = android.Manifest.permission.POST_NOTIFICATIONS
                    if (checkSelfPermission(perm) != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(arrayOf(perm), 2)
                    }
                }
            }
            Reminder.schedule(this@MainActivity)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)

        val s = web.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.allowFileAccess = true
        s.builtInZoomControls = false
        s.setSupportZoom(false)

        web.addJavascriptInterface(Bridge(), "RozNative")
        web.webViewClient = WebViewClient()
        web.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView,
                callback: ValueCallback<Array<Uri>>,
                params: FileChooserParams
            ): Boolean {
                chooser?.onReceiveValue(null)
                chooser = callback
                return try {
                    startActivityForResult(params.createIntent(), 1)
                    true
                } catch (e: Exception) {
                    chooser = null
                    false
                }
            }
        }
        web.loadUrl("file:///android_asset/index.html")
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == 1) {
            val result = WebChromeClient.FileChooserParams.parseResult(resultCode, data)
            chooser?.onReceiveValue(result)
            chooser = null
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onResume() {
        super.onResume()
        if (::web.isInitialized) {
            web.evaluateJavascript("window.rozResume&&window.rozResume()", null)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        web.evaluateJavascript(
            "(function(){return window.rozBack?window.rozBack():false})()"
        ) { r ->
            if (r != "true") {
                finish()
            }
        }
    }
}
