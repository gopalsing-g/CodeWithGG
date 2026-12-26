
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

data class GGPlaylist(val title: String, val url: String)

class MainActivity : Activity() {

    private val bg = Color.rgb(12, 14, 24)
    private val surface = Color.rgb(27, 30, 43)
    private val white = Color.WHITE
    private val muted = Color.rgb(155, 162, 181)
    private val red = Color.rgb(255, 45, 85)
    private val purple = Color.rgb(135, 92, 255)

    private lateinit var content: LinearLayout
    private var currentPage = "Home"
    private var selectedCategory = "All Videos"
    private var searchQuery = ""

    private val preferences by lazy {
        getSharedPreferences("codewithgg", MODE_PRIVATE)
    }

    private val playlists = listOf(
        GGPlaylist("Python Programming", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN"),
        GGPlaylist("SQL and Database", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF"),
        GGPlaylist("DevOps", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED"),
        GGPlaylist("SAP ABAP", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP"),
        GGPlaylist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL"),
        GGPlaylist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK"),
        GGPlaylist("Software Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf"),
        GGPlaylist("Software Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV"),
        GGPlaylist("Java Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf"),
        GGPlaylist("Java J2SE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78"),
        GGPlaylist("Java J2EE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5"),
        GGPlaylist("Data Analyst", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx"),
        GGPlaylist("Data Science", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx"),
        GGPlaylist("Web Development", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX"),
        GGPlaylist("HTML", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-"),
        GGPlaylist("CSS", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV"),
        GGPlaylist("JavaScript", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj"),
        GGPlaylist("React JS", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2"),
        GGPlaylist("Express JS", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF"),
        GGPlaylist("MongoDB", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy"),
        GGPlaylist("Live Projects", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT")
    )

    private val categories = listOf(
        "All Videos",
        "Python & AI",
        "SQL",
        "Web Development",
        "DevOps",
        "Java",
        "SAP ABAP",
        "Data Science",
        "Projects"
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(
        color: Int,
        radius: Int = 16,
        stroke: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != Color.TRANSPARENT) {
                setStroke(dp(1), stroke)
            }
        }
    }

    private fun gradient(
        first: Int,
        second: Int,
        radius: Int = 16
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(first, second)
        ).apply {
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun space(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        createApp()
        showPage("Home")
    }

    private fun createApp() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        // TOP HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(12))
            setBackgroundColor(bg)
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(text("CodeWithGG", 21f, white, true))
        brand.addView(text("LEARN • CODE • BUILD", 9f, muted, true))

        header.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val notification = text("♧", 25f, white).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "You're all caught up!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val search = text("⌕", 32f, white).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(4), 0)
            setOnClickListener { showSearchDialog() }
        }

        header.addView(notification)
        header.addView(search)

        root.addView(
            header,
            LinearLayout.LayoutParams(-1, dp(65))
        )

        // MAIN SCROLL CONTENT
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(22))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams( -1, 0, 1f)
        )

        // BOTTOM NAVIGATION
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(7), dp(4), dp(7))
            background = rounded(Color.rgb(20, 22, 34), 0)
        }

        val navItems = listOf(
            "⌂" to "Home",
            "☷" to "Playlists",
            "♧" to "Saved",
            "⌕" to "Search",
            "●" to "Profile"
        )

        navItems.forEach { item ->
            val nav = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(4), dp(3), dp(4))
            }

            val active = currentPage == item.second

            nav.addView(
                text(
                    item.first,
                    22f,
                    if (active) red else muted,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            nav.addView(
                text(
                    item.second,
                    9f,
                    if (active) red else muted,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            bottom.addView(
                nav,
                LinearLayout.LayoutParams(0, dp(48), 1f)
            )

            nav.setOnClickListener {
                when (item.second) {
                    "Search" -> showSearchDialog()
                    else -> showPage(item.second)
                }
            }
        }

        root.addView(
            bottom,
            LinearLayout.LayoutParams(-1, dp(61))
        )

        setContentView(root)
    }

    private fun showPage(page: String) {
        currentPage = page
        content.removeAllViews()

        when (page) {
            "Home" -> buildHome()
            "Playlists" -> buildPlaylistPage()
            "Saved" -> buildSavedPage()
            "Profile" -> buildProfile()
            "Search Results" -> buildSearchResults()
            else -> buildHome()
        }
    }

    private fun buildHome() {
        // FEATURED VIDEO
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient(
                Color.rgb(30, 65, 103),
                Color.rgb(72, 34, 105),
                18
            )
            setPadding(dp(16), dp(14), dp(16), dp(15))
        }

        hero.addView(
            text("✦  LATEST UPLOAD", 10f, Color.LTGRAY, true)
        )

        space(hero, 12)

        val heroImage = FrameLayout(this).apply {
            background = gradient(
                Color.rgb(14, 91, 117),
                Color.rgb(105, 47, 130),
                13
            )
        }

        val heroArt = text("💻   👨‍💻   🚀", 34f, white, true).apply {
            gravity = Gravity.CENTER
        }

        heroImage.addView(
            heroArt,
            FrameLayout.LayoutParams(-1, -1)
        )

        val play = text("▶", 22f, white, true).apply {
            gravity = Gravity.CENTER
            background = rounded(
                Color.argb(180, 30, 30, 30),
                50
            )
        }

        heroImage.addView(
            play,
            FrameLayout.LayoutParams(dp(52), dp(52), Gravity.CENTER)
        )

        hero.addView(
            heroImage,
            LinearLayout.LayoutParams(-1, dp(142))
        )

        space(hero, 10)

        hero.addView(
            text("MASTER FULL-STACK IN 2027", 16f, white, true)
        )

        hero.addView(
            text("Complete Programming Guide", 13f, white, true)
        )

        space(hero, 5)

        hero.addView(
            text("CodeWithGG  •  Programming Tutorials", 10f, Color.LTGRAY)
        )

        hero.setOnClickListener {
            openPlaylist(playlists[13].title, playlists[13].url)
        }

        content.addView(hero)

        space(content, 18)

        // CATEGORY FILTERS
        val categoryScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val categoryRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->
            val selected = selectedCategory == category

            val chip = text(
                category,
                11f,
                if (selected) white else Color.LTGRAY,
                true
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(14), dp(10), dp(14), dp(10))
                background = rounded(
                    if (selected) red else surface,
                    30
                )
                setOnClickListener {
                    selectedCategory = category
                    showPage("Home")
                }
            }

            val params = LinearLayout.LayoutParams(-2, dp(36))
            params.marginEnd = dp(7)
            categoryRow.addView(chip, params)
        }

        categoryScroll.addView(categoryRow)
        content.addView(categoryScroll)

        space(content, 20)

        addSectionTitle(
            if (selectedCategory == "All Videos") "Recommended Videos"
            else selectedCategory
        )

        val filtered = filterPlaylists(playlists, selectedCategory)
        addVideoGrid(filtered)

        space(content, 18)

        addSectionTitle("Explore All Courses")

        addVideoGrid(playlists)
    }

    private fun addSectionTitle(title: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        row.addView(
            text(title, 17f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        row.addView(
            text("VIEW ALL  ›", 10f, red, true).apply {
                setOnClickListener {
                    showPage("Playlists")
                }
            }
        )

        content.addView(row)
        space(content, 12)
    }

    private fun filterPlaylists(
        source: List<GGPlaylist>,
        category: String
    ): List<GGPlaylist> {
        if (category == "All Videos") return source

        return source.filter { playlist ->
            val name = playlist.title.lowercase()

            when (category) {
                "Python & AI" ->
                    name.contains("python")

                "SQL" ->
                    name.contains("sql") ||
                    name.contains("database")

                "Web Development" ->
                    name.contains("web") ||
                    name.contains("html") ||
                    name.contains("css") ||
                    name.contains("javascript") ||
                    name.contains("react") ||
                    name.contains("express") ||
                    name.contains("mongodb")

                "DevOps" ->
                    name.contains("devops")

                "Java" ->
                    name.contains("java")

                "SAP ABAP" ->
                    name.contains("sap")

                "Data Science" ->
                    name.contains("data")

                "Projects" ->
                    name.contains("project") ||
                    name.contains("crud") ||
                    name.contains("logical")

                else -> true
            }
        }
    }

    private fun buildPlaylistPage() {
        addSectionTitle("All Video Playlists")
        content.addView(
            text("Explore all 21 CodeWithGG learning playlists.", 12f, muted)
        )
        space(content, 15)
        addVideoGrid(playlists)
    }

    private fun addVideoGrid(items: List<GGPlaylist>) {
        if (items.isEmpty()) {
            content.addView(
                text("No videos found in this category.", 13f, muted)
            )
            return
        }

        var index = 0

        while (index < items.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
            }

            row.addView(
                createVideoCard(items[index]),
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            if (index + 1 < items.size) {
                val gap = View(this)
                row.addView(
                    gap,
                    LinearLayout.LayoutParams(dp(11), 1)
                )

                row.addView(
                    createVideoCard(items[index + 1]),
                    LinearLayout.LayoutParams(0, -2, 1f)
                )
            } else {
                row.addView(
                    View(this),
                    LinearLayout.LayoutParams(0, 1, 1f)
                )
            }

            content.addView(row)
            space(content, 13)

            index += 2
        }
    }

    private fun createVideoCard(playlist: GGPlaylist): View {
        val cardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(surface, 13)
            clipToOutline = true
        }

        val thumbnail = FrameLayout(this).apply {
            background = thumbnailBackground(playlist.title)
        }

        val artwork = text(
            thumbnailEmoji(playlist.title),
            34f,
            white,
            true
        ).apply {
            gravity = Gravity.CENTER
        }

        thumbnail.addView(
            artwork,
            FrameLayout.LayoutParams(-1, -1)
        )

        val play = text("▶", 17f, white, true).apply {
            gravity = Gravity.CENTER
            background = rounded(
                Color.argb(175, 20, 20, 20),
                40
            )
        }

        thumbnail.addView(
            play,
            FrameLayout.LayoutParams(dp(42), dp(42), Gravity.CENTER)
        )

        val duration = text("PLAY", 9f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(4), dp(6), dp(4))
            background = rounded(Color.argb(190, 0, 0, 0), 5)
        }

        thumbnail.addView(
            duration,
            FrameLayout.LayoutParams(
                -2,
                -2,
                Gravity.BOTTOM or Gravity.END
            ).apply {
                setMargins(0, 0, dp(7), dp(7))
            }
        )

        cardLayout.addView(
            thumbnail,
            LinearLayout.LayoutParams(-1, dp(100))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(9))
        }

        details.addView(
            text(
                playlist.title,
                12f,
                white,
                true
            ).apply {
                maxLines = 2
            }
        )

        space(details, 5)

        val infoRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        infoRow.addView(
            text("CodeWithGG", 9f, muted),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val saved = getSavedUrls().contains(playlist.url)

        val bookmark = text(
            if (saved) "★" else "☆",
            18f,
            if (saved) red else muted
        ).apply {
            setOnClickListener {
                toggleBookmark(playlist)
                showPage(currentPage)
            }
        }

        infoRow.addView(bookmark)
        details.addView(infoRow)

        cardLayout.addView(details)

        cardLayout.setOnClickListener {
            openPlaylist(playlist.title, playlist.url)
        }

        return cardLayout
    }

    private fun thumbnailBackground(title: String): GradientDrawable {
        val name = title.lowercase()

        return when {
            name.contains("python") ->
                gradient(Color.rgb(18, 91, 133), Color.rgb(30, 43, 94), 0)

            name.contains("sql") || name.contains("database") ->
                gradient(Color.rgb(12, 91, 99), Color.rgb(53, 45, 111), 0)

            name.contains("java") ->
                gradient(Color.rgb(139, 55, 38), Color.rgb(59, 37, 91), 0)

            name.contains("web") || name.contains("html") ||
                name.contains("css") || name.contains("javascript") ->
                gradient(Color.rgb(28, 100, 120), Color.rgb(72, 44, 120), 0)

            name.contains("devops") ->
                gradient(Color.rgb(47, 62, 117), Color.rgb(104, 46, 120), 0)

            else ->
                gradient(Color.rgb(39, 54, 102), Color.rgb(96, 43, 113), 0)
        }
    }

    private fun thumbnailEmoji(title: String): String {
        val name = title.lowercase()

        return when {
            name.contains("python") -> "🐍"
            name.contains("sql") || name.contains("database") -> "🗄️"
            name.contains("java") -> "☕"
            name.contains("web") || name.contains("html") -> "🌐"
            name.contains("css") -> "🎨"
            name.contains("javascript") -> "⚡"
            name.contains("react") -> "⚛️"
            name.contains("mongodb") -> "🍃"
            name.contains("devops") -> "⚙️"
            name.contains("sap") -> "💼"
            name.contains("data") -> "📊"
            name.contains("project") -> "🚀"
            else -> "💻"
        }
    }

    private fun buildSavedPage() {
        addSectionTitle("My Bookmarks")

        val savedUrls = getSavedUrls()
        val saved = playlists.filter {
            savedUrls.contains(it.url)
        }

        if (saved.isEmpty()) {
            content.addView(
                text("No saved playlists yet.", 14f, muted)
            )
            space(content, 8)
            content.addView(
                text("Tap the ☆ icon on a video to save it.", 12f, muted)
            )
        } else {
            addVideoGrid(saved)
        }
    }

    private fun buildProfile() {
        val profile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(25), dp(20), dp(25))
            background = gradient(
                Color.rgb(54, 40, 112),
                Color.rgb(27, 53, 94),
                20
            )
        }

        profile.addView(text("🚀", 48f))
        profile.addView(text("CodeWithGG", 25f, white, true))
        profile.addView(text("LEARN • CODE • BUILD", 11f, Color.LTGRAY, true))

        space(profile, 12)

        profile.addView(
            text(
                "Your programming learning destination.",
                13f,
                white
            )
        )

        content.addView(profile)
        space(content, 20)

        addSectionTitle("Your Learning App")

        addMenuItem("🎓  All Courses", "Explore 21 playlists") {
            showPage("Playlists")
        }

        addMenuItem("⭐  Saved Videos", "Your bookmarked playlists") {
            showPage("Saved")
        }

        addMenuItem("📤  Share App", "Share CodeWithGG") {
            shareApp()
        }

        addMenuItem("ℹ  About", "About this application") {
            AlertDialog.Builder(this)
                .setTitle("About CodeWithGG")
                .setMessage(
                    "CodeWithGG helps you learn programming, databases, web development and practical projects."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun addMenuItem(
        title: String,
        subtitle: String,
        action: () -> Unit
    ) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(14), dp(15), dp(14))
            background = rounded(surface, 13)
            isClickable = true
            isFocusable = true
        }

        item.addView(text(title, 14f, white, true))
        space(item, 4)
        item.addView(text(subtitle, 11f, muted))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(10)

        content.addView(item, params)
        item.setOnClickListener { action() }
    }

    private fun showSearchDialog() {
        val input = EditText(this).apply {
            hint = "Search Python, SQL, Java..."
            setTextColor(white)
            setHintTextColor(muted)
            singleLine = true
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(surface, 12)
        }

        AlertDialog.Builder(this)
            .setTitle("Search CodeWithGG")
            .setView(input)
            .setPositiveButton("Search") { _, _ ->
                searchQuery = input.text.toString().trim()
                showPage("Search Results")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun buildSearchResults() {
        addSectionTitle("Search Results")

        content.addView(
            text("Results for: $searchQuery", 12f, muted)
        )

        space(content, 12)

        val results = playlists.filter {
            it.title.contains(searchQuery, ignoreCase = true)
        }

        addVideoGrid(results)
    }

    private fun getSavedUrls(): MutableSet<String> {
        return preferences.getStringSet("saved_urls", emptySet())
            ?.toMutableSet() ?: mutableSetOf()
    }

    private fun toggleBookmark(playlist: GGPlaylist) {
        val saved = getSavedUrls()

        if (saved.contains(playlist.url)) {
            saved.remove(playlist.url)
            Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show()
        } else {
            saved.add(playlist.url)
            Toast.makeText(this, "Playlist saved ⭐", Toast.LENGTH_SHORT).show()
        }

        preferences.edit()
            .putStringSet("saved_urls", saved)
            .apply()
    }

    private fun openPlaylist(title: String, url: String) {
        try {
            val intent = Intent(this, VideoPlayerActivity::class.java)
            intent.putExtra("playlist_title", title)
            intent.putExtra("playlist_url", url)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open playlist",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Learn Programming with CodeWithGG! 🚀"
            )
        }

        startActivity(
            Intent.createChooser(intent, "Share CodeWithGG")
        )
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        when (currentPage) {
            "Home" -> super.onBackPressed()
            "Search Results" -> showPage("Home")
            "Saved" -> showPage("Home")
            "Profile" -> showPage("Home")
            else -> showPage("Home")
        }
    }
}
