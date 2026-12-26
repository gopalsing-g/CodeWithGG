
package com.codewithgg.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

data class GGPlaylist(
    val title: String,
    val url: String,
    val category: String,
    val emoji: String,
    val description: String
) {
    val playlistId: String
        get() = Uri.parse(url).getQueryParameter("list") ?: ""
}

class MainActivity : Activity() {

    private val bg = Color.rgb(15, 15, 15)
    private val panel = Color.rgb(35, 35, 35)
    private val white = Color.WHITE
    private val muted = Color.LTGRAY
    private val red = Color.rgb(255, 35, 35)
    private val blue = Color.rgb(30, 130, 255)

    private lateinit var content: LinearLayout
    private lateinit var bottom: LinearLayout

    private var currentPage = "Home"
    private var selectedCategory = "All"

    private val prefs by lazy {
        getSharedPreferences("codewithgg_data", MODE_PRIVATE)
    }

    private val playlists = listOf(
        GGPlaylist("Python Programming", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN", "Python", "🐍", "Python programming tutorials"),
        GGPlaylist("SQL and Database", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF", "SQL", "🗄️", "SQL and database concepts"),
        GGPlaylist("DevOps", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED", "DevOps", "⚙️", "DevOps tools and workflows"),
        GGPlaylist("SAP ABAP", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP", "Other", "💼", "SAP ABAP development"),
        GGPlaylist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL", "Python", "🧩", "Programming logic and patterns"),
        GGPlaylist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK", "SQL", "🔄", "CRUD operations"),
        GGPlaylist("Software Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Other", "🧪", "Software testing concepts"),
        GGPlaylist("Software Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV", "Other", "💻", "Software development skills"),
        GGPlaylist("Java Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Java", "☕", "Java testing concepts"),
        GGPlaylist("Java J2SE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78", "Java", "☕", "Java Standard Edition"),
        GGPlaylist("Java J2EE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5", "Java", "🚀", "Enterprise Java development"),
        GGPlaylist("Data Analyst", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "📊", "Data analysis tutorials"),
        GGPlaylist("Data Science", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "🤖", "Data science and machine learning"),
        GGPlaylist("Web Development", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX", "Web", "🌐", "Web development tutorials"),
        GGPlaylist("HTML", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-", "Web", "🧱", "HTML elements and structure"),
        GGPlaylist("CSS", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV", "Web", "🎨", "CSS web design"),
        GGPlaylist("JavaScript", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj", "Web", "✨", "JavaScript programming"),
        GGPlaylist("React JS", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2", "Web", "⚛️", "React user interfaces"),
        GGPlaylist("Express JS", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF", "Web", "🚂", "Express backend development"),
        GGPlaylist("MongoDB", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy", "SQL", "🍃", "MongoDB and NoSQL"),
        GGPlaylist("Live Projects", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT", "Projects", "🔥", "Practical development projects")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this)
        scroll.addView(content)

        bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(20, 20, 20))
        }

        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottom, LinearLayout.LayoutParams(-1, 60))

        setContentView(root)
        showPage("Home")
    }

    private fun showPage(page: String) {
        currentPage = page
        content.removeAllViews()

        when (page) {
            "Home" -> homePage()
            "Shorts" -> shortsPage()
            "Learning" -> learningPage()
            "You" -> profilePage()
        }

        updateBottom()
    }

    private fun topBar() {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(15, 12, 15, 12)
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        row.addView(logo, LinearLayout.LayoutParams(42, 42))

        val brand = TextView(this).apply {
            text = "CodeWithGG"
            textSize = 21f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(9, 0, 0, 0)
        }

        row.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val search = TextView(this).apply {
            text = "⌕"
            textSize = 30f
            setTextColor(white)
            setPadding(10, 0, 10, 0)
            setOnClickListener {
                showPage("Courses")
            }
        }

        row.addView(search)

        val profile = TextView(this).apply {
            text = "●"
            textSize = 24f
            setTextColor(white)
            setOnClickListener {
                showPage("You")
            }
        }

        row.addView(profile)
        content.addView(row)
    }

    private fun homePage() {
        topBar()
        addSearch()

        addCategories()

        heading("Recommended for you")

        val featured = playlists.take(5)
        featured.forEach { courseCard(it) }

        heading("Latest tutorials")
        playlists.drop(5).forEach { courseCard(it) }
    }

    private fun addSearch() {
        val search = EditText(this).apply {
            hint = "Search courses and tutorials"
            setHintTextColor(Color.LTGRAY)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(18, 12, 18, 12)
            background = rounded(panel, 28)
        }

        content.addView(search, margins( -1, -2, 14, 4, 14, 12))

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (currentPage != "Home") return
                val query = s.toString()
                val matches = playlists.filter {
                    it.title.contains(query, true) ||
                    it.category.contains(query, true)
                }
                // Keep the home feed responsive while searching.
                content.removeViews(
                    3,
                    (content.childCount - 3).coerceAtLeast(0)
                )
                matches.forEach { courseCard(it) }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun addCategories() {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(12, 5, 12, 12)
        }

        val categories = listOf(
            "All", "Python", "Java", "SQL", "Web",
            "Data Science", "DevOps", "Projects", "Other"
        )

        categories.forEach { category ->
            val chip = TextView(this).apply {
                text = category
                textSize = 13f
                setTextColor(
                    if (selectedCategory == category) Color.BLACK else white
                )
                setPadding(16, 10, 16, 10)
                background = rounded(
                    if (selectedCategory == category) white else panel,
                    24
                )
                setOnClickListener {
                    selectedCategory = category
                    showPage("Home")
                }
            }

            row.addView(chip, margins(-2, -2, 0, 0, 8, 0))
        }

        horizontal.addView(row)
        content.addView(horizontal)
    }

    private fun courseCard(item: GGPlaylist) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 12)
        }

        val thumbnail = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(40, 45, 80),
                    Color.rgb(90, 40, 120)
                )
            ).apply {
                cornerRadius = 15f
            }
        }

        val emoji = TextView(this).apply {
            text = item.emoji
            textSize = 54f
            gravity = Gravity.CENTER
        }

        thumbnail.addView(
            emoji,
            FrameLayout.LayoutParams(-1, -1)
        )

        val play = TextView(this).apply {
            text = "▶"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(white)
            background = rounded(red, 30)
        }

        val playParams = FrameLayout.LayoutParams(45, 35).apply {
            gravity = Gravity.CENTER
        }

        thumbnail.addView(play, playParams)

        card.addView(
            thumbnail,
            LinearLayout.LayoutParams(-1, 190).apply {
                setMargins(12, 5, 12, 0)
            }
        )

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(14, 10, 14, 5)
        }

        val courseLogo = TextView(this).apply {
            text = "GG"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(white)
            background = rounded(blue, 30)
        }

        info.addView(courseLogo, LinearLayout.LayoutParams(38, 38))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 0, 0, 0)
        }

        details.addView(text(item.title, 15, white, true))
        details.addView(text("CodeWithGG • ${item.category}", 12, muted, false))
        details.addView(text(item.description, 11, muted, false))

        info.addView(details, LinearLayout.LayoutParams(0, -2, 1f))

        val save = TextView(this).apply {
            text = if (isSaved(item)) "★" else "☆"
            textSize = 25f
            setTextColor(if (isSaved(item)) Color.YELLOW else white)
            setOnClickListener {
                toggleSave(item)
                showPage(currentPage)
            }
        }

        info.addView(save)
        card.addView(info)

        card.setOnClickListener {
            openCourse(item)
        }

        if (selectedCategory == "All" ||
            item.category == selectedCategory ||
            (selectedCategory == "Web" && item.category == "Web")) {
            content.addView(card)
        }
    }

    private fun shortsPage() {
        topBar()
        heading("Quick Learning")

        playlists.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(15, 20, 15, 20)
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(
                        Color.rgb(25, 55, 95),
                        Color.rgb(85, 35, 110)
                    )
                ).apply {
                    cornerRadius = 20f
                }
                setOnClickListener { openCourse(item) }
            }

            card.addView(text(item.emoji, 48, white, true))
            card.addView(text(item.title, 20, white, true))
            card.addView(text(item.description, 13, muted, false))
            card.addView(text("▶  Watch tutorial", 14, white, true))

            content.addView(card, margins(-1, 220, 12, 6, 12, 14))
        }
    }

    private fun learningPage() {
        topBar()
        heading("My Learning")

        heading("Saved courses")
        val saved = playlists.filter { isSaved(it) }

        if (saved.isEmpty()) {
            content.addView(text("No saved courses yet.", 14, muted, false))
        } else {
            saved.forEach { courseCard(it) }
        }

        heading("Recently started")
        val started = playlists.filter {
            startedIds().contains(it.playlistId)
        }

        if (started.isEmpty()) {
            content.addView(text("Start a course to see it here.", 14, muted, false))
        } else {
            started.forEach { courseCard(it) }
        }
    }

    private fun profilePage() {
        topBar()

        val profile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 25, 20, 25)
            background = rounded(panel, 20)
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        profile.addView(logo, LinearLayout.LayoutParams(150, 120))

        profile.addView(text("CodeWithGG", 27, white, true))
        profile.addView(text("LEARN • PRACTICE • BUILD", 12, muted, true))

        content.addView(profile, margins(-1, -2, 14, 12, 14, 20))

        heading("Your account")
        content.addView(info("Platform", "CodeWithGG Learning"))
        content.addView(info("Playlists", "21 learning playlists"))
        content.addView(info("Saved courses", "${savedIds().size}"))
        content.addView(info("Started courses", "${startedIds().size}"))

        heading("Contact CodeWithGG")

        val phone = Button(this).apply {
            text = "☎  +91 7709 3737 09"
            isAllCaps = false
            setTextColor(white)
            background = rounded(Color.rgb(30, 110, 80), 14)

            setOnClickListener {
                startActivity(
                    Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:+917709373709")
                    )
                )
            }
        }

        content.addView(phone, margins(-1, -2, 14, 5, 14, 12))

        val share = Button(this).apply {
            text = "Share CodeWithGG"
            isAllCaps = false
            setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Learn programming with CodeWithGG!"
                    )
                }
                startActivity(Intent.createChooser(intent, "Share app"))
            }
        }

        content.addView(share, margins(-1, -2, 14, 5, 14, 20))
    }

    private fun openCourse(item: GGPlaylist) {
        val ids = startedIds().toMutableSet()
        ids.add(item.playlistId)

        prefs.edit().putStringSet("started", ids).apply()

        startActivity(
            Intent(this, GGVideoActivity::class.java).apply {
                putExtra("title", item.title)
                putExtra("url", item.url)
            }
        )
    }

    private fun savedIds(): Set<String> =
        prefs.getStringSet("saved", emptySet())?.toSet() ?: emptySet()

    private fun startedIds(): Set<String> =
        prefs.getStringSet("started", emptySet())?.toSet() ?: emptySet()

    private fun isSaved(item: GGPlaylist) =
        savedIds().contains(item.playlistId)

    private fun toggleSave(item: GGPlaylist) {
        val ids = savedIds().toMutableSet()
        if (!ids.add(item.playlistId)) ids.remove(item.playlistId)
        prefs.edit().putStringSet("saved", ids).apply()
    }

    private fun updateBottom() {
        bottom.removeAllViews()

        val items = listOf(
            "Home" to "⌂",
            "Shorts" to "▶",
            "Learning" to "▣",
            "You" to "●"
        )

        items.forEach { (name, symbol) ->
            val tab = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setOnClickListener { showPage(name) }
            }

            tab.addView(
                text(
                    symbol,
                    21,
                    if (currentPage == name) red else white,
                    true
                )
            )

            tab.addView(
                text(
                    name,
                    10,
                    if (currentPage == name) red else muted,
                    false
                )
            )

            bottom.addView(tab, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    private fun heading(value: String) {
        content.addView(
            text(value, 20, white, true),
            margins(-1, -2, 15, 14, 12, 9)
        )
    }

    private fun info(title: String, value: String): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(15, 12, 15, 12)
            background = rounded(panel, 13)
        }

        box.addView(text(title, 11, muted, false))
        box.addView(text(value, 15, white, true))

        content.addView(box, margins(-1, -2, 14, 4, 14, 8))
        return box
    }

    private fun text(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    private fun margins(
        width: Int,
        height: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(width, height).apply {
            setMargins(left, top, right, bottom)
        }
    }
}
