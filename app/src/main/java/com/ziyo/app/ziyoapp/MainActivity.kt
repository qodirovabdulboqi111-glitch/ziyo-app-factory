package com.ziyo.app.ziyoapp

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.webkit.*

class MainActivity : Activity() {
    private lateinit var wv: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wv = object : WebView(this) {
            override fun onWindowVisibilityChanged(v: Int) {
                if (v != View.GONE) super.onWindowVisibilityChanged(v)
            }
            override fun onPause() {}
        }.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.mediaPlaybackRequiresUserGesture = false
            CookieManager.getInstance().setAcceptCookie(true)
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
            loadUrl("file:///android_asset/index.html")
        }
        setContentView(wv)
    }
    override fun onBackPressed() {
        if (wv.canGoBack()) wv.goBack() else super.onBackPressed()
    }
}