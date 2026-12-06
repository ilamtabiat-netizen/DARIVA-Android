
package com.dariva.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Button

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar
    private lateinit var offlinePanel: View

    private val homeUrl = "https://dariva.ir/"
    private val allowedHosts = setOf("dariva.ir", "www.dariva.ir")

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(16, 13, 37)
        window.navigationBarColor = Color.rgb(16, 13, 37)
        window.decorView.systemUiVisibility = 0

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(16, 13, 37))
        }

        progress = ProgressBar(
            this, null, android.R.attr.progressBarStyleHorizontal
        ).apply {
            isIndeterminate = false
            max = 100
            progressTintList =
                android.content.res.ColorStateList.valueOf(Color.rgb(244, 200, 107))
            progressBackgroundTintList =
                android.content.res.ColorStateList.valueOf(Color.TRANSPARENT)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(3),
                Gravity.TOP
            )
        }

        val offlineText = TextView(this).apply {
            text = "اتصال به DARIVA برقرار نشد\nاتصال اینترنت را بررسی و دوباره تلاش کنید."
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.CENTER
        }

        val retry = Button(this).apply {
            text = "تلاش دوباره"
            setOnClickListener {
                offlinePanel.visibility = View.GONE
                webView.loadUrl(homeUrl)
            }
        }

        offlinePanel = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(16, 13, 37))
            visibility = View.GONE

            val box = android.widget.LinearLayout(context).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(28), dp(28), dp(28), dp(28))

                addView(
                    offlineText,
                    android.widget.LinearLayout.LayoutParams(-1, -2)
                )

                addView(
                    retry,
                    android.widget.LinearLayout.LayoutParams(-2, -2).apply {
                        topMargin = dp(18)
                    }
                )
            }

            addView(box, FrameLayout.LayoutParams(-1, -1))
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.rgb(16, 13, 37))

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.cacheMode = WebSettings.LOAD_DEFAULT

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                settings.safeBrowsingEnabled = true
            }

            settings.userAgentString =
                settings.userAgentString + " DARIVA-Android/1.0"

            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(
                    view: WebView?,
                    newProgress: Int
                ) {
                    this@MainActivity.progress.progress = newProgress
                    this@MainActivity.progress.visibility =
                        if (newProgress in 1..99) View.VISIBLE else View.GONE

                    if (newProgress == 100) {
                        this@MainActivity.offlinePanel.visibility = View.GONE
                    }
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    return routeUrl(request.url)
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError
                ) {
                    if (request.isForMainFrame) {
                        this@MainActivity.offlinePanel.visibility = View.VISIBLE
                    }
                }
            }
        }

        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        root.addView(progress)
        root.addView(offlinePanel, FrameLayout.LayoutParams(-1, -1))

        setContentView(root)

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl(homeUrl)
        }
    }

    private fun routeUrl(uri: Uri): Boolean {
        val host = uri.host?.lowercase() ?: return true

        if (host in allowedHosts) {
            val path = uri.path.orEmpty().lowercase()

            if (
                path == "/admin" ||
                path.startsWith("/admin/") ||
                path.startsWith("/api/v1/admin")
            ) {
                return true
            }

            return false
        }

        return try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
            true
        } catch (_: Exception) {
            true
        }
    }

    override fun onPause() {
        CookieManager.getInstance().flush()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API; retained for broad device compatibility")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            webView.destroy()
        }

        super.onDestroy()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
