
package com.vvtool.vitremote

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.CookieManager
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView

class AppPilotActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var error: TextView

    @Suppress("DEPRECATION")
    private fun immersive() {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun showLoading() {
        progress.animate().cancel()
        progress.animate().alpha(1f)
    }

    private fun hideLoading() {
        progress.animate().cancel()
        progress.animate().alpha(0f)
    }

    private fun hideError() {
        error.animate().cancel()
        error.animate().alpha(0f)
        error.setClickable(false)
        error.setOnClickListener(null)
    }

    private fun showError(message: String) {
        error.text = message
        error.animate().cancel()
        error.animate().alpha(1f)
        error.setClickable(true)

        error.setOnClickListener {
            hideError()
            web.reload()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        immersive()

        val packageName = AppPilotPrefs.detectionTarget(this)
        val websiteUrl = AppPilotWebsiteConfig.websiteFor(this, packageName)

        val root = FrameLayout(this)

        progress = ProgressBar(this).apply {
            setAlpha(0f)
        }

        error = TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 18f
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundColor(0xff182331.toInt())
            setAlpha(0f)
            setClickable(false)
        }

        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.setSupportZoom(true)
            settings.builtInZoomControls = true
            settings.displayZoomControls = false

            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webChromeClient = WebChromeClient()

            webViewClient = object : WebViewClient() {

                override fun onPageStarted(
                    view: WebView?,
                    url: String?,
                    favicon: android.graphics.Bitmap?
                ) {
                    showLoading()
                    hideError()
                }

                override fun onPageFinished(
                    view: WebView?,
                    url: String?
                ) {
                    hideLoading()
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    return false
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    e: android.webkit.WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        hideLoading()

                        showError(
                            "Unable to load website: " +
                            "${e?.description ?: "connection error"}\n\nTap to retry"
                        )
                    }
                }
            }
        }

        root.addView(
            web,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        root.addView(
            progress,
            FrameLayout.LayoutParams(
                64,
                64,
                Gravity.CENTER
            )
        )

        root.addView(
            error,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)

        if (savedInstanceState == null) {
            web.loadUrl(websiteUrl)
        } else {
            web.restoreState(savedInstanceState)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        if (hasFocus) {
            immersive()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) {
            web.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (::web.isInitialized) {
            web.saveState(outState)
        }

        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.loadUrl("about:blank")
            web.destroy()
        }

        super.onDestroy()
    }
}
