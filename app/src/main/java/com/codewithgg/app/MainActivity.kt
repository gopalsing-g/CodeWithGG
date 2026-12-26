package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

data class GGPlaylist(
    val title: String,
    val url: String,
    val category: String,
    val icon: String,
    val description: String
)

class MainActivity : Activity() {

    private val bg = Color.rgb(8, 10, 25)
    private val cardBg = Color.rgb(19, 23, 48)
    private val neonBlue = Color.rgb(0, 220, 255)
    private val neonPurple = Color.rgb(160, 90, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 180, 205)

    private lateinit var root: LinearLayout
    private lateinit var pageContent: LinearLayout

    private var currentPage = "Home"
    private var selectedCategory = "All"
    private var searchText = ""

    private val preferences by lazy {
        getSharedPreferences("codewithgg_preferences", MODE_PRIVATE)
    }

    private val savedItems = mutableSetOf<String>()

    private val playlists = listOf(
        GGPlaylist(
            "Python Programming",
            "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN",
            "Programming", "🐍", "Learn Python programming from the basics."
        ),
        GGPlaylist(
            "SQL and Database",
            "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF",
            "Database", "🗄️", "Learn SQL queries and database concepts."
        ),
        GGPlaylist(
            "DevOps",
            "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED",
            "DevOps", "⚙️", "Explore DevOps tools and workflows."
        ),
        GGPlaylist(
            "SAP ABAP",
            "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP",
            "Enterprise", "💼", "Learn SAP ABAP development."
        ),
        GGPlaylist(
            "Logical Pattern Programs",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL",
            "Programming", "🧩", "Improve programming logic and problem solving."
        ),
        GGPlaylist(
            "CRUD Operations",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK",
            "Programming", "🔄", "Understand Create, Read, Update and Delete."
        ),
        GGPlaylist(
            "Software Tester",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf",
            "Testing", "🧪", "Explore software testing concepts."
        ),
        GGPlaylist(
            "Software Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV",
            "Programming", "💻", "Build your software development skills."
        ),
        GGPlaylist(
            "Java Tester",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf",
            "Testing", "☕", "Explore Java testing concepts."
        ),
        GGPlaylist(
            "Java J2SE Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78",
            "Programming", "☕", "Learn Java Standard Edition."
        ),
        GGPlaylist(
            "Java J2EE Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5",
            "Programming", "🚀", "Learn enterprise Java development."
        ),
        GGPlaylist(
            "Data Analyst",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx",
            "Data", "📊", "Learn data analysis concepts and tools."
        ),
        GGPlaylist(
            "Data Science",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx",
            "Data", "🤖", "Explore data science and machine learning."
        ),
        GGPlaylist(
            "Web Development",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX",
            "Web", "🌐", "Build modern websites and web applications."
        ),
        GGPlaylist(
            "HTML",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-",
            "Web", "🧱", "Learn HTML structure and elements."
        ),
        GGPlaylist(
            "CSS",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV",
            "Web", "🎨", "Create beautiful web designs with CSS."
        ),
        GGPlaylist(
            "JavaScript",
            "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj",
            "Web", "✨", "Learn interactive JavaScript programming."
        ),
        GGPlaylist(
            "React JS",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2",
            "Web", "⚛️", "Build user interfaces using React."
        ),
        GGPlaylist(
            "Express JS",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF",
            "Web", "🚂", "Build backend applications with Express."
        ),
        GGPlaylist(
            "MongoDB",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy",
            "Database", "🍃", "Learn MongoDB and NoSQL databases."
        ),
        GGPlaylist(
            "Live Projects",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT",
            "Projects", "🔥", "Explore practical development projects."
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        savedItems.addAll(
            preferences.getStringSet("saved_courses", emptySet()) ?: emptySet()
        )

        showPage("Home")
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun gradient(
        color1: Int,
        color2: Int,
        radius: Float = 20f
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(color1, color2)
        ).apply {
            cornerRadius = dp(radius.toInt()).toFloat()
        }
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    private fun makeButton(
        value: String,
        color1: Int = neonBlue,
        color2: Int = neonPurple
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(12), dp(18), dp(12))
            background = gradient(color1, color2, 14f)
            isClickable = true
            isFocusable = true
        }
    }

    private fun makeCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = gradient(cardBg, Color.rgb(27, 31, 65), 20f)
            elevation = dp(5).toFloat()
        }
    }

    private fun addSpace(
        parent: LinearLayout,
        height: Int
    ) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(height)
            )
        )
    }

    private fun addSectionTitle(
        parent: LinearLayout,
        title: String,
        subtitle: String = ""
    ) {
        parent.addView(
            makeText(title, 21f, white, true)
        )

        if (subtitle.isNotEmpty()) {
            parent.addView(
                makeText(subtitle, 12f, muted)
            )
        }

        addSpace(parent, 12)
    }

    private fun showPage(page: String) {
        currentPage = page

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(8))
            background = gradient(
                Color.rgb(7, 9, 24),
                Color.rgb(16, 12, 42),
                0f
            )
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(8), dp(4), dp(12))
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        brand.addView(makeText("CODE WITH GG", 19f, neonBlue, true))
        brand.addView(makeText("LEARN  •  BUILD  •  GROW", 9f, muted))

        header.addView(brand)

        val searchButton = makeButton("⌕")
        searchButton.textSize = 23f
        searchButton.setPadding(dp(15), dp(7), dp(15), dp(7))
        searchButton.setOnClickListener {
            showPage("Search")
        }

        header.addView(searchButton)
        root.addView(header)

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        pageContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(4), 0, dp(20))
        }

        scrollView.addView(pageContent)

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        createPageContent(page)

        root.addView(createBottomNavigation())

        setContentView(root)
    }

    private fun createPageContent(page: String) {
        when (page) {
            "Home" -> showHome()
            "Courses" -> showCourses()
            "Learning" -> showLearning()
            "Profile" -> showProfile()
            "Search" -> showSearch()
        }
    }

    private fun createBottomNavigation(): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(8), dp(4), dp(4))
            background = gradient(
                Color.rgb(22, 25, 53),
                Color.rgb(31, 23, 67),
                18f
            )
        }

        val items = listOf(
            "Home" to "⌂",
            "Courses" to "▣",
            "Learning" to "★",
            "Profile" to "●"
        )

        for ((name, symbol) in items) {
            val active = currentPage == name

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
                background = if (active) {
                    gradient(
                        Color.rgb(35, 85, 125),
                        Color.rgb(83, 45, 140),
                        12f
                    )
                } else {
                    null
                }
            }

            item.addView(
                makeText(
                    symbol,
                    21f,
                    if (active) neonBlue else muted,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            item.addView(
                makeText(
                    name,
                    10f,
                    if (active) white else muted,
                    active
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            item.setOnClickListener {
                showPage(name)
            }

            nav.addView(
                item,
                LinearLayout.LayoutParams(0, dp(52), 1f)
            )
        }

        return nav
    }

    private fun showHome() {
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = gradient(
                Color.rgb(19, 105, 155),
                Color.rgb(92, 43, 160),
                24f
            )
        }

        hero.addView(makeText("WELCOME TO", 11f, Color.WHITE, true))
        addSpace(hero, 5)
        hero.addView(makeText("CODE WITH GG", 28f, Color.WHITE, true))
        addSpace(hero, 8)
        hero.addView(
            makeText(
                "Your journey from beginner to professional developer starts here.",
                13f,
                Color.WHITE
            )
        )
        addSpace(hero, 18)

        val explore = makeButton(
            "EXPLORE COURSES  →",
            Color.rgb(0, 180, 220),
            Color.rgb(90, 70, 210)
        )

        explore.setOnClickListener {
            showPage("Courses")
        }

        hero.addView(
            explore,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        pageContent.addView(hero)
        addSpace(pageContent, 20)

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addStat(stats, "21", "PLAYLISTS")
        addStat(stats, savedItems.size.toString(), "SAVED")
        addStat(stats, "24/7", "LEARNING")

        pageContent.addView(stats)
        addSpace(pageContent, 24)

        addSectionTitle(
            pageContent,
            "🔥 Featured Learning",
            "Start learning with popular topics"
        )

        val featured = listOf(
            playlists[0],
            playlists[2],
            playlists[12]
        )

        featured.forEach {
            addCourseCard(pageContent, it)
            addSpace(pageContent, 12)
        }

        addSectionTitle(
            pageContent,
            "🚀 Explore Categories",
            "Choose your learning path"
        )

        val categories = listOf(
            "Programming",
            "Web",
            "Data",
            "Database",
            "DevOps",
            "Testing"
        )

        val categoryScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val categoryRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->
            val chip = makeButton(
                category,
                Color.rgb(40, 55, 105),
                Color.rgb(85, 48, 145)
            )

            chip.setPadding(dp(14), dp(10), dp(14), dp(10))
            chip.setOnClickListener {
                selectedCategory = category
                showPage("Courses")
            }

            categoryRow.addView(
                chip,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = dp(8)
                }
            )
        }

        categoryScroll.addView(categoryRow)
        pageContent.addView(categoryScroll)

        addSpace(pageContent, 24)

        addSectionTitle(
            pageContent,
            "⭐ Latest Tutorials",
            "Continue exploring all available playlists"
        )

        playlists.take(6).forEach {
            addCourseCard(pageContent, it)
            addSpace(pageContent, 12)
        }

        val allButton = makeButton("VIEW ALL 21 PLAYLISTS")
        allButton.setOnClickListener {
            selectedCategory = "All"
            showPage("Courses")
        }

        pageContent.addView(allButton)
    }

    private fun addStat(
        parent: LinearLayout,
        number: String,
        label: String
    ) {
        val stat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(12), dp(5), dp(12))
            background = gradient(
                Color.rgb(25, 32, 68),
                Color.rgb(39, 29, 75),
                14f
            )
        }

        stat.addView(
            makeText(number, 21f, neonBlue, true).apply {
                gravity = Gravity.CENTER
            }
        )

        stat.addView(
            makeText(label, 9f, muted, true).apply {
                gravity = Gravity.CENTER
            }
        )

        parent.addView(
            stat,
            LinearLayout.LayoutParams(0, dp(70), 1f).apply {
                marginEnd = dp(6)
            }
        )
    }

    private fun showCourses() {
        addSectionTitle(
            pageContent,
            "📚 All Courses",
            "${playlists.size} learning playlists available"
        )

        val categories = listOf(
            "All",
            "Programming",
            "Web",
            "Data",
            "Database",
            "DevOps",
            "Enterprise",
            "Testing",
            "Projects"
        )

        val categoryScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val categoryRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->
            val selected = selectedCategory == category

            val chip = makeButton(
                category,
                if (selected) neonBlue else Color.rgb(43, 48, 85),
                if (selected) neonPurple else Color.rgb(65, 45, 110)
            )

            chip.setPadding(dp(13), dp(10), dp(13), dp(10))
            chip.setOnClickListener {
                selectedCategory = category
                showPage("Courses")
            }

            categoryRow.addView(
                chip,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = dp(7)
                }
            )
        }

        categoryScroll.addView(categoryRow)
        pageContent.addView(categoryScroll)
        addSpace(pageContent, 16)

        val filtered = if (selectedCategory == "All") {
            playlists
        } else {
            playlists.filter {
                it.category == selectedCategory
            }
        }

        if (filtered.isEmpty()) {
            pageContent.addView(
                makeText("No courses found.", 15f, muted)
            )
        } else {
            filtered.forEach {
                addCourseCard(pageContent, it)
                addSpace(pageContent, 12)
            }
        }
    }

    private fun showLearning() {
        addSectionTitle(
            pageContent,
            "⭐ My Learning",
            "Your saved playlists are collected here"
        )

        val savedCourses = playlists.filter {
            savedItems.contains(it.title)
        }

        if (savedCourses.isEmpty()) {
            val empty = makeCard()

            empty.addView(
                makeText("📚", 38f, neonBlue, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            addSpace(empty, 10)

            empty.addView(
                makeText(
                    "No saved courses yet",
                    18f,
                    white,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            empty.addView(
                makeText(
                    "Tap the star on any course to save it here.",
                    12f,
                    muted
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            pageContent.addView(empty)
            addSpace(pageContent, 16)

            val browse = makeButton("BROWSE COURSES")
            browse.setOnClickListener {
                showPage("Courses")
            }

            pageContent.addView(browse)
        } else {
            savedCourses.forEach {
                addCourseCard(pageContent, it)
                addSpace(pageContent, 12)
            }
        }
    }

    private fun showProfile() {
        val profileCard = makeCard()

        profileCard.gravity = Gravity.CENTER

        profileCard.addView(
            makeText("👨‍💻", 54f, neonBlue, true).apply {
                gravity = Gravity.CENTER
            }
        )

        addSpace(profileCard, 10)

        profileCard.addView(
            makeText("CODE WITH GG", 23f, neonBlue, true).apply {
                gravity = Gravity.CENTER
            }
        )

        profileCard.addView(
            makeText("Learn • Practice • Build", 13f, muted).apply {
                gravity = Gravity.CENTER
            }
        )

        pageContent.addView(profileCard)
        addSpace(pageContent, 20)

        addSectionTitle(pageContent, "Your Learning Dashboard")

        addInfoCard(
            "📚 Total Playlists",
            playlists.size.toString()
        )

        addInfoCard(
            "⭐ Saved Courses",
            savedItems.size.toString()
        )

        addInfoCard(
            "🎯 Learning Platform",
            "CodeWithGG"
        )

        addSpace(pageContent, 12)

        val shareButton = makeButton("↗  SHARE CODE WITH GG")

        shareButton.setOnClickListener {
            shareApp()
        }

        pageContent.addView(shareButton)

        addSpace(pageContent, 12)

        val aboutButton = makeButton(
            "ABOUT THIS APP",
            Color.rgb(55, 55, 100),
            Color.rgb(90, 50, 130)
        )

        aboutButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("CodeWithGG")
                .setMessage(
                    "CodeWithGG is a learning app for programming, " +
                        "web development, data science, databases, " +
                        "DevOps and practical projects.\n\n" +
                        "Learn. Practice. Build."
                )
                .setPositiveButton("OK", null)
                .show()
        }

        pageContent.addView(aboutButton)
    }

    private fun addInfoCard(
        title: String,
        value: String
    ) {
        val card = makeCard()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        row.addView(
            makeText(title, 14f, white, true),
            LinearLayout.LayoutParams(0, dp(35), 1f)
        )

        row.addView(
            makeText(value, 16f, neonBlue, true)
        )

        card.addView(row)
        pageContent.addView(card)
        addSpace(pageContent, 10)
    }

    private fun showSearch() {
        addSectionTitle(
            pageContent,
            "🔍 Search Courses",
            "Find your next learning topic"
        )

        val searchBox = EditText(this).apply {
            setSingleLine(true)
            textSize = 15f
            setTextColor(white)
            setHintTextColor(muted)
            hint = "Search Python, Java, SQL..."
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = gradient(
                Color.rgb(29, 34, 70),
                Color.rgb(39, 32, 75),
                14f
            )
            setText(searchText)
        }

        pageContent.addView(searchBox)
        addSpace(pageContent, 16)

        val resultsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        pageContent.addView(resultsContainer)

        fun updateResults(query: String) {
            searchText = query
            resultsContainer.removeAllViews()

            val results = if (query.isBlank()) {
                playlists
            } else {
                playlists.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
                }
            }

            if (results.isEmpty()) {
                resultsContainer.addView(
                    makeText(
                        "No matching courses found.",
                        14f,
                        muted
                    )
                )
            } else {
                results.forEach {
                    addCourseCard(resultsContainer, it)
                    addSpace(resultsContainer, 12)
                }
            }
        }

        updateResults(searchText)

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                updateResults(s?.toString() ?: "")
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
    }

    private fun addCourseCard(
        parent: LinearLayout,
        playlist: GGPlaylist
    ) {
        val card = makeCard()

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val iconBox = TextView(this).apply {
            text = playlist.icon
            textSize = 27f
            gravity = Gravity.CENTER
            background = gradient(
                Color.rgb(35, 60, 110),
                Color.rgb(95, 45, 140),
                14f
            )
            setPadding(dp(12), dp(9), dp(12), dp(9))
        }

        topRow.addView(iconBox)

        val titleArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(4), 0)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }

        titleArea.addView(
            makeText(playlist.title, 16f, white, true)
        )

        titleArea.addView(
            makeText(playlist.category.uppercase(), 10f, neonBlue, true)
        )

        topRow.addView(titleArea)

        val isSaved = savedItems.contains(playlist.title)

        val bookmark = makeText(
            if (isSaved) "★" else "☆",
            27f,
            if (isSaved) Color.YELLOW else muted,
            true
        )

        bookmark.gravity = Gravity.CENTER
        bookmark.setPadding(dp(8), dp(4), dp(4), dp(4))

        bookmark.setOnClickListener {
            toggleSaved(playlist)
        }

        topRow.addView(bookmark)
        card.addView(topRow)

        addSpace(card, 10)

        card.addView(
            makeText(
                playlist.description,
                12f,
                muted
            )
        )

        addSpace(card, 13)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val watchButton = makeButton(
            "▶  WATCH NOW",
            Color.rgb(0, 160, 205),
            Color.rgb(90, 65, 205)
        )

        watchButton.textSize = 12f

        watchButton.setOnClickListener {
            animateClick(watchButton)
            openPlaylist(playlist)
        }

        actionRow.addView(
            watchButton,
            LinearLayout.LayoutParams(
                0,
                dp(42),
                1f
            )
        )

        val saveButton = makeText(
            if (isSaved) "SAVED ★" else "SAVE ☆",
            11f,
            neonBlue,
            true
        )

        saveButton.gravity = Gravity.CENTER
        saveButton.setPadding(dp(12), dp(8), dp(8), dp(8))

        saveButton.setOnClickListener {
            toggleSaved(playlist)
        }

        actionRow.addView(saveButton)
        card.addView(actionRow)

        card.setOnClickListener {
            animateClick(card)
        }

        parent.addView(card)
    }

    private fun toggleSaved(playlist: GGPlaylist) {
        if (savedItems.contains(playlist.title)) {
            savedItems.remove(playlist.title)
            Toast.makeText(
                this,
                "Removed from My Learning",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            savedItems.add(playlist.title)
            Toast.makeText(
                this,
                "Added to My Learning",
                Toast.LENGTH_SHORT
            ).show()
        }

        preferences.edit()
            .putStringSet("saved_courses", HashSet(savedItems))
            .apply()

        showPage(currentPage)
    }

    private fun animateClick(view: View) {
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(90)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(120)
                    .start()
            }
            .start()
    }

    private fun openPlaylist(playlist: GGPlaylist) {
        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(playlist.url)
            )

            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open playlist",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun shareApp() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Explore programming tutorials with CodeWithGG!"
            )
        }

        startActivity(
            Intent.createChooser(
                shareIntent,
                "Share CodeWithGG"
            )
        )
    }
}
