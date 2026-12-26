package com.codewithgg.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class VideoPlayerActivity : Activity() {

    private lateinit var webView: WebView
    private var playlistUrl: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        playlistUrl = intent.getStringExtra("playlist_url") ?: ""

        val playlistId = Uri.parse(playlistUrl).getQueryParameter("list")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 15, 30))
            setPadding(16, 16, 16, 16)
        }

        val title = TextView(this).apply {
            text = intent.getStringExtra("playlist_title") ?: "CodeWithGG Videos"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 16)
        }

        val description = TextView(this).apply {
            text = "Watch tutorials inside CodeWithGG"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(8, 4, 8, 16)
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.BLACK)

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
        }

        val openYoutubeButton = Button(this).apply {
            text = "Open Playlist in YouTube"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(210, 0, 0))
            setOnClickListener {
                openInYoutube()
            }
        }

        val backButton = Button(this).apply {
            text = "Back to CodeWithGG"
            setOnClickListener {
                finish()
            }
        }

        root.addView(title)
        root.addView(description)

        root.addView(
            webView,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            openYoutubeButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        root.addView(
            backButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        setContentView(root)

        if (playlistId.isNullOrBlank()) {
            Toast.makeText(
                this,
                "This playlist link is invalid. Open it in YouTube instead.",
                Toast.LENGTH_LONG
            ).show()
        } else {
            loadPlaylist(playlistId)
        }
    }

    
private fun loadPlaylist(playlistId: String) {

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
                    background: #000000;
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
                src="https://www.youtube.com/embed/videoseries?list=$playlistId"
                title="CodeWithGG YouTube Playlist"
                referrerpolicy="strict-origin"
                allow="accelerometer; autoplay; clipboard-write;
                       encrypted-media; gyroscope; picture-in-picture;
                       web-share"
                allowfullscreen>
            </iframe>
        </body>
        </html>
    """.trimIndent()

    webView.settings.javaScriptEnabled = true
    webView.settings.domStorageEnabled = true

    webView.loadDataWithBaseURL(
        "https://com.codewithgg.app/",
        html,
        "text/html",
        "UTF-8",
        null
    )
}


    private fun openInYoutube() {
        if (playlistUrl.isBlank()) {
            Toast.makeText(this, "Playlist link is missing", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playlistUrl))
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "No app found to open this YouTube link",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
