
package com.codewithgg.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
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
    private lateinit var playerContainer: FrameLayout
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var originalOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

    private val backgroundColor = Color.rgb(9, 12, 27)
    private val accentColor = Color.rgb(0, 220, 255)

    private var playlistUrl = ""
    private var pageTitle = "CodeWithGG Video"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pageTitle = intent.getStringExtra("title") ?: "CodeWithGG Video"
        playlistUrl = intent.getStringExtra("url") ?: ""

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 12, 16, 12)
        }

        val title = TextView(this).apply {
            text = pageTitle
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        header.addView(
            title,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val close = TextView(this).apply {
            text = "✕"
            textSize = 23f
            setTextColor(Color.WHITE)
            setPadding(12, 5, 5, 5)
            setOnClickListener { finish() }
        }
        header.addView(close)
        root.addView(header)

        playerContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }
        root.addView(
            playerContainer,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 12, 16, 16)
            setBackgroundColor(backgroundColor)
        }

        val note = TextView(this).apply {
            text = "Watching: $pageTitle"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, 0, 0, 10)
        }
        footer.addView(note)

        val youtubeButton = Button(this).apply {
            text = "Open playlist in YouTube"
            isAllCaps = false
            textSize = 14f
            setTextColor(backgroundColor)
            setBackgroundColor(accentColor)
            setOnClickListener { openExternalYouTube() }
        }

        footer.addView(
            youtubeButton,
            LinearLayout.LayoutParams(-1, -2)
        )
        root.addView(footer)

        setContentView(root)
        setupWebView()
    }

    private fun setupWebView() {
        webView = WebView(this)

        webView.setBackgroundColor(Color.BLACK)

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = true
        settings.loadsImagesAutomatically = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.javaScriptCanOpenWindowsAutomatically = true
        settings.setSupportMultipleWindows(false)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false

                if (url.startsWith("intent://")) {
                    return true
                }

                return false
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(
                view: View?,
                callback: CustomViewCallback?
            ) {
                if (view == null) return

                if (customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }

                customView = view
                customViewCallback = callback
                originalOrientation = requestedOrientation

                playerContainer.visibility = View.GONE
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

                (window.decorView as ViewGroup).addView(
                    view,
                    ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )

                hideSystemBars()
            }

            override fun onHideCustomView() {
                exitFullscreen()
            }
        }

        playerContainer.addView(
            webView,
            FrameLayout.LayoutParams(-1, -1)
        )

        loadPlaylist()
    }

    private fun loadPlaylist() {
        val listId = Uri.parse(playlistUrl).getQueryParameter("list")

        if (listId.isNullOrBlank()) {
            Toast.makeText(this, "Invalid YouTube playlist link", Toast.LENGTH_LONG).show()
            return
        }

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <meta name="referrer" content="strict-origin-when-cross-origin">
                <style>
                    html, body {
                        margin: 0;
                        padding: 0;
                        width: 100%;
                        height: 100%;
                        background: #000000;
                        overflow: hidden;
                    }
                    .player {
                        position: absolute;
                        width: 100%;
                        height: 100%;
                        left: 0;
                        top: 0;
                    }
                    iframe {
                        width: 100%;
                        height: 100%;
                        border: 0;
                    }
                </style>
            </head>
            <body>
                <div class="player">
                    <iframe
                        src="https://www.youtube-nocookie.com/embed/videoseries?list=$listId&playsinline=1&rel=0&modestbranding=1"
                        title="CodeWithGG YouTube Playlist"
                        allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                        referrerpolicy="strict-origin-when-cross-origin"
                        allowfullscreen>
                    </iframe>
                </div>
            </body>
            </html>
        """.trimIndent()

        // A real HTTPS base URL is important for the embedded YouTube player.
        webView.loadDataWithBaseURL(
            "https://www.youtube.com/",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun openExternalYouTube() {
        if (playlistUrl.isBlank()) {
            Toast.makeText(this, "Playlist link not available", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playlistUrl))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open YouTube", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.systemBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
        }
    }

    private fun showSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.show(WindowInsets.Type.systemBars())
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }

    private fun exitFullscreen() {
        val view = customView ?: return

        (view.parent as? ViewGroup)?.removeView(view)
        customView = null

        playerContainer.visibility = View.VISIBLE
        requestedOrientation = originalOrientation

        showSystemBars()

        val callback = customViewCallback
        customViewCallback = null
        callback?.onCustomViewHidden()
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (customView != null) {
            exitFullscreen()
        } else if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.removeAllViews()
            webView.destroy()
        }
        super.onDestroy()
    }
}
