
package com.codewithgg.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.net.Uri

class GGVideoActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var root: FrameLayout
    private var fullscreenView: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null
    private var originalOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

    private val appOrigin = "https://com.codewithgg.app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)

        val title = intent.getStringExtra("title") ?: "CodeWithGG Learning"
        val playlistUrl = intent.getStringExtra("url") ?: ""

        val playlistId = Uri.parse(playlistUrl).getQueryParameter("list")

        root = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }

        val header = TextView(this).apply {
            text = "‹    $title"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(18, 18, 18))
            setOnClickListener { finish() }
        }

        layout.addView(
            header,
            LinearLayout.LayoutParams(-1, -2)
        )

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.allowContentAccess = true
            settings.userAgentString = settings.userAgentString

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val url = request?.url?.toString() ?: return false

                    if (url.contains("youtube.com/watch") ||
                        url.contains("youtu.be/")) {
                        try {
                            startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            )
                        } catch (_: Exception) {
                            Toast.makeText(
                                this@GGVideoActivity,
                                "Unable to open YouTube",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        return true
                    }

                    return false
                }
            }

            webChromeClient = object : WebChromeClient() {

                override fun onShowCustomView(
                    view: View?,
                    callback: CustomViewCallback?
                ) {
                    if (view == null) return

                    if (fullscreenView != null) {
                        callback?.onCustomViewHidden()
                        return
                    }

                    originalOrientation = requestedOrientation
                    fullscreenView = view
                    fullscreenCallback = callback

                    layout.visibility = View.GONE
                    root.addView(
                        view,
                        FrameLayout.LayoutParams(-1, -1)
                    )

                    requestedOrientation =
                        ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

                    @Suppress("DEPRECATION")
                    window.decorView.systemUiVisibility =
                        (View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
                }

                override fun onHideCustomView() {
                    exitFullscreen()
                }
            }
        }

        layout.addView(
            webView,
            LinearLayout.LayoutParams(
                -1,
                0,
                1f
            )
        )

        val openYoutube = Button(this).apply {
            text = "Watch on YouTube"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(190, 0, 0))

            setOnClickListener {
                if (playlistUrl.isNotBlank()) {
                    try {
                        startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(playlistUrl)
                            )
                        )
                    } catch (_: Exception) {
                        Toast.makeText(
                            this@GGVideoActivity,
                            "Unable to open YouTube",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        layout.addView(
            openYoutube,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(16, 8, 16, 14)
            }
        )

        root.addView(layout)
        setContentView(root)

        if (playlistId.isNullOrBlank()) {
            Toast.makeText(
                this,
                "Invalid YouTube playlist link",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val safePlaylistId = playlistId.replace(
            Regex("[^A-Za-z0-9_-]"),
            ""
        )

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport"
                    content="width=device-width, initial-scale=1.0">
                <meta name="referrer"
                    content="strict-origin-when-cross-origin">
                <style>
                    html, body {
                        margin: 0;
                        padding: 0;
                        width: 100%;
                        height: 100%;
                        background: #000;
                        overflow: hidden;
                    }
                    iframe {
                        width: 100%;
                        height: 100%;
                        border: 0;
                    }
                </style>
            </head>
            <body>
                <iframe
                    src="https://www.youtube.com/embed/videoseries?list=$safePlaylistId&playsinline=1&enablejsapi=1&origin=$appOrigin&rel=0"
                    title="CodeWithGG YouTube Player"
                    referrerpolicy="strict-origin-when-cross-origin"
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                    allowfullscreen>
                </iframe>
            </body>
            </html>
        """.trimIndent()

        // A real HTTPS base URL gives the WebView document a non-null origin.
        webView.loadDataWithBaseURL(
            appOrigin + "/",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun exitFullscreen() {
        val view = fullscreenView ?: return

        root.removeView(view)
        fullscreenView = null

        val callback = fullscreenCallback
        fullscreenCallback = null

        requestedOrientation = originalOrientation

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE

        root.getChildAt(0)?.visibility = View.VISIBLE

        callback?.onCustomViewHidden()
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (fullscreenView != null) {
            exitFullscreen()
        } else if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            webView.removeAllViews()
            webView.destroy()
        }
        super.onDestroy()
    }
}
