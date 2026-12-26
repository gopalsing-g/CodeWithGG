
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.FrameLayout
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

    private val bg = Color.rgb(9, 12, 25)
    private val panel = Color.rgb(20, 25, 43)
    private val panelLight = Color.rgb(29, 36, 58)
    private val white = Color.WHITE
    private val muted = Color.rgb(155, 167, 190)
    private val purple = Color.rgb(139, 92, 246)
    private val cyan = Color.rgb(34, 211, 238)
    private val pink = Color.rgb(244, 114, 182)

    private lateinit var content: LinearLayout

    private var currentPage = "Home"
    private var selectedCategory = "All"
    private var searchQuery = ""

    private val prefs by lazy {
        getSharedPreferences("codewithgg_premium", MODE_PRIVATE)
    }

    private val playlists = listOf(
        GGPlaylist("Python Programming", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN", "Python", "🐍", "Learn Python from basics to practical programming."),
        GGPlaylist("SQL and Database", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF", "SQL", "🗄️", "Learn SQL queries and database concepts."),
        GGPlaylist("DevOps", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED", "DevOps", "⚙️", "Explore modern DevOps tools and workflows."),
        GGPlaylist("SAP ABAP", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP", "SAP", "💼", "Learn SAP ABAP programming."),
        GGPlaylist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL", "Programming", "🧩", "Improve your programming logic."),
        GGPlaylist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK", "Projects", "🔄", "Practice create, read, update and delete."),
        GGPlaylist("Software Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Testing", "🧪", "Explore software testing concepts."),
        GGPlaylist("Software Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV", "Programming", "👨‍💻", "Build your software development skills."),
        GGPlaylist("Java Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Java", "☕", "Explore Java testing."),
        GGPlaylist("Java J2SE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78", "Java", "☕", "Learn Java Standard Edition."),
        GGPlaylist("Java J2EE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5", "Java", "☕", "Explore enterprise Java development."),
        GGPlaylist("Data Analyst", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "📊", "Learn data analysis techniques."),
        GGPlaylist("Data Science", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "🤖", "Explore data science concepts."),
        GGPlaylist("Web Development", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX", "Web", "🌐", "Build websites and web applications."),
        GGPlaylist("HTML", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-", "Web", "🧱", "Learn HTML structure."),
        GGPlaylist("CSS", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV", "Web", "🎨", "Design beautiful websites with CSS."),
        GGPlaylist("JavaScript", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj", "Web", "⚡", "Make websites interactive."),
        GGPlaylist("React JS", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2", "Web", "⚛️", "Build modern interfaces with React."),
        GGPlaylist("Express JS", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF", "Web", "🚀", "Explore backend development."),
        GGPlaylist("MongoDB", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy", "Web", "🍃", "Learn NoSQL database concepts."),
        GGPlaylist("Live Projects", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT", "Projects", "🚀", "Learn through practical projects.")
    )

    private val categories = listOf(
        "All", "Python", "SQL", "Java", "Web",
        "DevOps", "Data Science", "SAP", "Projects"
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun shape(
        color: Int,
        radius: Int = 18,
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
        radius: Int = 18
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(first, second)
        ).apply {
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun label(
        value: String,
        size: Float = 14f,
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

    private fun gap(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun animate(view: View) {
        view.alpha = 0f
        view.scaleX = 0.96f
        view.scaleY = 0.96f
        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(280)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        createLayout()
        showPage("Home")
    }

    private fun createLayout() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        // TOP BAR
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(10))
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(
            label("CodeWithGG", 23f, white, true)
        )

        brand.addView(
            label("YOUR DIGITAL LEARNING SPACE", 8f, cyan, true)
        )

        header.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val searchButton = label("⌕", 31f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { showSearch() }
        }

        val profileButton = label("●", 22f, cyan, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(4), 0)
            setOnClickListener { showPage("Profile") }
        }

        header.addView(searchButton)
        header.addView(profileButton)

        root.addView(header)

        // CONTENT AREA
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(12), dp(17), dp(25))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        // FLOATING STYLE BOTTOM NAVIGATION
        val navHolder = FrameLayout(this).apply {
            setPadding(dp(15), dp(5), dp(15), dp(10))
            setBackgroundColor(bg)
        }

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = shape(Color.rgb(26, 31, 50), 25)
            elevation = dp(10).toFloat()
            setPadding(dp(5), dp(7), dp(5), dp(7))
        }

        val navItems = listOf(
            "⌂" to "Home",
            "▤" to "Courses",
            "☆" to "Learning",
            "●" to "Profile"
        )

        navItems.forEach { item ->
            val itemView = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
            }

            itemView.addView(
                label(
                    item.first,
                    21f,
                    if (currentPage == item.second) cyan else muted,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            itemView.addView(
                label(
                    item.second,
                    9f,
                    if (currentPage == item.second) cyan else muted,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            nav.addView(
                itemView,
                LinearLayout.LayoutParams(0, dp(47), 1f)
            )

            itemView.setOnClickListener {
                showPage(item.second)
            }
        }

        navHolder.addView(
            nav,
            FrameLayout.LayoutParams(-1, -2)
        )

        root.addView(
            navHolder,
            LinearLayout.LayoutParams(-1, -2)
        )

        setContentView(root)
    }

    private fun showPage(page: String) {
        currentPage = page
        content.removeAllViews()

        when (page) {
            "Home" -> buildHome()
            "Courses" -> buildCourses()
            "Learning" -> buildLearning()
            "Profile" -> buildProfile()
            "Search" -> buildSearchResults()
            else -> buildHome()
        }
    }

    // HOME DASHBOARD
    private fun buildHome() {

        content.addView(
            label("HELLO, DEVELOPER 👋", 11f, cyan, true)
        )

        gap(content, 5)

        content.addView(
            label("Ready to learn\nsomething new?", 27f, white, true)
        )

        gap(content, 16)

        // HERO CARD
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient(
                Color.rgb(89, 55, 190),
                Color.rgb(29, 119, 168),
                23
            )
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }

        hero.addView(
            label("✦  FEATURED LEARNING", 10f, Color.WHITE, true)
        )

        gap(hero, 12)

        hero.addView(
            label("BECOME A FULL-STACK\nDEVELOPER", 22f, white, true)
        )

        gap(hero, 7)

        hero.addView(
            label(
                "Learn programming. Build projects.\nCreate your future.",
                12f,
                Color.rgb(230, 235, 255)
            )
        )

        gap(hero, 15)

        val heroButton = label(
            "EXPLORE COURSES   →",
            11f,
            Color.rgb(50, 40, 100),
            true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(11), dp(15), dp(11))
            background = shape(Color.WHITE, 25)
        }

        hero.addView(
            heroButton,
            LinearLayout.LayoutParams(-2, -2)
        )

        hero.setOnClickListener {
            showPage("Courses")
        }

        content.addView(hero)
        animate(hero)

        gap(content, 19)

        // STATS
        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addStat(stats, "21", "PLAYLISTS", cyan)
        addStat(stats, "9+", "CATEGORIES", pink)
        addStat(stats, "∞", "LEARN", purple)

        content.addView(stats)

        gap(content, 22)

        section("Explore Categories", "VIEW ALL") {
            showPage("Courses")
        }

        addCategoryChips()

        gap(content, 21)

        section("Continue Your Journey", "MY LEARNING") {
            showPage("Learning")
        }

        val saved = getSaved()

        if (saved.isEmpty()) {
            val empty = label(
                "☆  Save your favourite courses to see them here.",
                12f,
                muted
            )
            content.addView(empty)
        } else {
            addHorizontalCards(saved)
        }

        gap(content, 21)

        section("Trending Courses", "SEE ALL") {
            showPage("Courses")
        }

        addHorizontalCards(
            listOf(
                playlists[0],
                playlists[1],
                playlists[2],
                playlists[12],
                playlists[20]
            )
        )

        gap(content, 20)

        section("All Learning Paths", "EXPLORE") {
            showPage("Courses")
        }

        addCourseGrid(playlists.take(6))
    }

    private fun addStat(
        parent: LinearLayout,
        number: String,
        title: String,
        color: Int
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = shape(panel, 15)
            setPadding(dp(5), dp(13), dp(5), dp(13))
        }

        card.addView(label(number, 23f, color, true))
        card.addView(label(title, 8f, muted, true))

        val params = LinearLayout.LayoutParams(0, -2, 1f)
        params.marginEnd = dp(7)

        parent.addView(card, params)
    }

    private fun section(
        title: String,
        actionText: String,
        action: () -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        row.addView(
            label(title, 17f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        row.addView(
            label(actionText + "  ›", 9f, cyan, true).apply {
                setOnClickListener { action() }
            }
        )

        content.addView(row)
        gap(content, 12)
    }

    private fun addCategoryChips() {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->
            val chip = label(
                category,
                11f,
                if (selectedCategory == category) white else muted,
                true
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(15), dp(10), dp(15), dp(10))
                background = shape(
                    if (selectedCategory == category) {
                        Color.rgb(105, 75, 215)
                    } else panel,
                    25
                )

                setOnClickListener {
                    selectedCategory = category
                    showPage("Courses")
                }
            }

            val params = LinearLayout.LayoutParams(-2, -2)
            params.marginEnd = dp(7)
            row.addView(chip, params)
        }

        horizontal.addView(row)
        content.addView(horizontal)
    }

    // COURSE PAGE
    private fun buildCourses() {
        content.addView(
            label("DISCOVER", 10f, cyan, true)
        )

        gap(content, 4)

        content.addView(
            label("Explore Courses", 27f, white, true)
        )

        gap(content, 7)

        content.addView(
            label("Choose a learning path and start building.", 12f, muted)
        )

        gap(content, 17)

        addCategoryChips()

        gap(content, 18)

        val filtered = if (selectedCategory == "All") {
            playlists
        } else {
            playlists.filter {
                it.category.equals(selectedCategory, true)
            }
        }

        if (filtered.isEmpty()) {
            content.addView(
                label("No courses found in this category.", 13f, muted)
            )
        } else {
            addCourseGrid(filtered)
        }
    }

    private fun addCourseGrid(items: List<GGPlaylist>) {
        var index = 0

        while (index < items.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
            }

            row.addView(
                createCourseCard(items[index]),
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            if (index + 1 < items.size) {
                row.addView(
                    View(this),
                    LinearLayout.LayoutParams(dp(10), 1)
                )

                row.addView(
                    createCourseCard(items[index + 1]),
                    LinearLayout.LayoutParams(0, -2, 1f)
                )
            } else {
                row.addView(
                    View(this),
                    LinearLayout.LayoutParams(0, 1, 1f)
                )
            }

            content.addView(row)
            gap(content, 12)
            index += 2
        }
    }

    private fun createCourseCard(course: GGPlaylist): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(panel, 17)
            clipToOutline = true
            elevation = dp(3).toFloat()
        }

        val artwork = FrameLayout(this).apply {
            background = courseGradient(course.category)
        }

        artwork.addView(
            label(course.icon, 40f, white, true).apply {
                gravity = Gravity.CENTER
            },
            FrameLayout.LayoutParams(-1, -1)
        )

        val play = label("▶", 12f, white, true).apply {
            gravity = Gravity.CENTER
            background = shape(Color.argb(180, 0, 0, 0), 30)
        }

        artwork.addView(
            play,
            FrameLayout.LayoutParams(dp(32), dp(32), Gravity.BOTTOM or Gravity.END)
                .apply {
                    setMargins(0, 0, dp(8), dp(8))
                }
        )

        card.addView(
            artwork,
            LinearLayout.LayoutParams(-1, dp(105))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(11))
        }

        details.addView(
            label(course.title, 12f, white, true).apply {
                maxLines = 2
                minLines = 2
            }
        )

        gap(details, 5)

        details.addView(
            label(course.category.uppercase(), 9f, cyan, true)
        )

        gap(details, 5)

        details.addView(
            label(course.description, 10f, muted).apply {
                maxLines = 2
            }
        )

        gap(details, 9)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val saved = getSaved().any { it.url == course.url }

        bottom.addView(
            label("▶  WATCH", 10f, cyan, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        bottom.addView(
            label(
                if (saved) "★" else "☆",
                20f,
                if (saved) pink else muted
            ).apply {
                setOnClickListener {
                    toggleSaved(course)
                    showPage(currentPage)
                }
            }
        )

        details.addView(bottom)
        card.addView(details)

        card.setOnClickListener {
            animate(card)
            openPlaylist(course)
        }

        return card
    }

    private fun courseGradient(category: String): GradientDrawable {
        return when (category) {
            "Python" -> gradient(
                Color.rgb(16, 116, 155),
                Color.rgb(41, 65, 139),
                0
            )
            "SQL" -> gradient(
                Color.rgb(16, 129, 130),
                Color.rgb(33, 70, 128),
                0
            )
            "Java" -> gradient(
                Color.rgb(176, 78, 48),
                Color.rgb(91, 44, 115),
                0
            )
            "Web" -> gradient(
                Color.rgb(21, 135, 148),
                Color.rgb(83, 63, 160),
                0
            )
            "DevOps" -> gradient(
                Color.rgb(67, 83, 166),
                Color.rgb(116, 56, 160),
                0
            )
            "Data Science" -> gradient(
                Color.rgb(20, 127, 117),
                Color.rgb(50, 79, 151),
                0
            )
            else -> gradient(
                Color.rgb(91, 68, 161),
                Color.rgb(35, 105, 151),
                0
            )
        }
    }

    private fun addHorizontalCards(items: List<GGPlaylist>) {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        items.forEach { course ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = shape(panel, 16)
                setPadding(dp(13), dp(13), dp(13), dp(13))
            }

            card.addView(
                label(course.icon, 30f)
            )

            gap(card, 7)

            card.addView(
                label(course.title, 12f, white, true).apply {
                    maxLines = 2
                    minLines = 2
                }
            )

            card.addView(
                label(course.category, 9f, cyan, true)
            )

            val params = LinearLayout.LayoutParams(dp(145), -2)
            params.marginEnd = dp(10)

            row.addView(card, params)

            card.setOnClickListener {
                openPlaylist(course)
            }
        }

        horizontal.addView(row)
        content.addView(horizontal)
    }

    // MY LEARNING
    private fun buildLearning() {
        content.addView(
            label("YOUR PERSONAL SPACE", 10f, cyan, true)
        )

        gap(content, 5)

        content.addView(
            label("My Learning ⭐", 27f, white, true)
        )

        gap(content, 8)

        val saved = getSaved()

        val progressCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient(
                Color.rgb(81, 57, 164),
                Color.rgb(26, 105, 147),
                20
            )
            setPadding(dp(17), dp(17), dp(17), dp(17))
        }

        progressCard.addView(
            label("YOUR LEARNING COLLECTION", 10f, Color.WHITE, true)
        )

        gap(progressCard, 10)

        progressCard.addView(
            label("${saved.size} Saved Courses", 23f, white, true)
        )

        progressCard.addView(
            label("Your bookmarked learning paths.", 11f, Color.LTGRAY)
        )

        content.addView(progressCard)
        gap(content, 20)

        section("Saved Courses", "BOOKMARKS") {}

        if (saved.isEmpty()) {
            content.addView(
                label("☆  You haven't saved any courses yet.", 13f, muted)
            )
            gap(content, 6)
            content.addView(
                label("Tap the star on any course to save it.", 11f, muted)
            )
        } else {
            addCourseGrid(saved)
        }

        gap(content, 18)

        section("Recently Watched", "HISTORY") {}

        val history = getHistory()

        if (history.isEmpty()) {
            content.addView(
                label("Your recently opened courses will appear here.", 12f, muted)
            )
        } else {
            addCourseGrid(history)
        }
    }

    // PROFILE
    private fun buildProfile() {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = gradient(
                Color.rgb(91, 61, 183),
                Color.rgb(26, 104, 154),
                23
            )
            setPadding(dp(20), dp(25), dp(20), dp(25))
        }

        card.addView(label("🚀", 49f))
        card.addView(label("CodeWithGG", 27f, white, true))
        card.addView(label("LEARN • CODE • BUILD", 10f, Color.LTGRAY, true))

        gap(card, 9)

        card.addView(
            label(
                "Your destination for programming and technology learning.",
                12f,
                white
            )
        )

        content.addView(card)
        gap(content, 22)

        section("Your Account", "SETTINGS") {}

        addProfileItem("🎓", "All Courses", "Explore 21 learning playlists") {
            showPage("Courses")
        }

        addProfileItem("⭐", "My Learning", "Your saved and recent courses") {
            showPage("Learning")
        }

        addProfileItem("🔍", "Search", "Find a programming course") {
            showSearch()
        }

        addProfileItem("📤", "Share CodeWithGG", "Share the learning app") {
            shareApp()
        }

        addProfileItem("ℹ️", "About", "About this application") {
            AlertDialog.Builder(this)
                .setTitle("About CodeWithGG")
                .setMessage(
                    "CodeWithGG is a programming learning application featuring 21 learning playlists, course discovery, bookmarks and learning history."
                )
                .setPositiveButton("OK", null)
                .show()
        }

        gap(content, 15)

        content.addView(
            label("VERSION 1.0  •  MADE FOR LEARNERS", 9f, muted).apply {
                gravity = Gravity.CENTER
            }
        )
    }

    private fun addProfileItem(
        icon: String,
        title: String,
        subtitle: String,
        action: () -> Unit
    ) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = shape(panel, 15)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        item.addView(label(icon, 24f))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        details.addView(label(title, 13f, white, true))
        details.addView(label(subtitle, 10f, muted))

        item.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        item.addView(label("›", 23f, cyan, true))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(9)

        content.addView(item, params)
        item.setOnClickListener { action() }
    }

    // SEARCH
    private fun showSearch() {
        val input = EditText(this).apply {
            hint = "Search Python, SQL, Java, React..."
            setSingleLine(true)
            setTextColor(white)
            setHintTextColor(muted)
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = shape(panelLight, 13)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Search CodeWithGG")
            .setView(input)
            .setPositiveButton("Search", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    searchQuery = input.text.toString().trim()

                    if (searchQuery.isBlank()) {
                        input.error = "Enter a course or topic"
                    } else {
                        dialog.dismiss()
                        showPage("Search")
                    }
                }
        }

        dialog.show()
    }

    private fun buildSearchResults() {
        content.addView(
            label("SEARCH RESULTS", 10f, cyan, true)
        )

        gap(content, 5)

        content.addView(
            label("Find Your Course", 25f, white, true)
        )

        content.addView(
            label("Searching for: $searchQuery", 12f, muted)
        )

        gap(content, 16)

        val results = playlists.filter {
            it.title.contains(searchQuery, true) ||
            it.category.contains(searchQuery, true) ||
            it.description.contains(searchQuery, true)
        }

        if (results.isEmpty()) {
            content.addView(
                label(
                    "No matching course found.\nTry Python, SQL, Java, Web or DevOps.",
                    13f,
                    muted
                )
            )
        } else {
            content.addView(
                label("${results.size} courses found", 12f, cyan, true)
            )

            gap(content, 10)
            addCourseGrid(results)
        }
    }

    // BOOKMARKS AND HISTORY
    private fun getSaved(): List<GGPlaylist> {
        val saved = prefs.getStringSet("saved_urls", emptySet()) ?: emptySet()

        return playlists.filter { saved.contains(it.url) }
    }

    private fun toggleSaved(course: GGPlaylist) {
        val saved = (prefs.getStringSet("saved_urls", emptySet())
            ?: emptySet()).toMutableSet()

        if (saved.contains(course.url)) {
            saved.remove(course.url)
            Toast.makeText(this, "Removed from My Learning", Toast.LENGTH_SHORT).show()
        } else {
            saved.add(course.url)
            Toast.makeText(this, "Course saved ⭐", Toast.LENGTH_SHORT).show()
        }

        prefs.edit().putStringSet("saved_urls", saved).apply()
    }

    private fun getHistory(): List<GGPlaylist> {
        val history = prefs.getStringSet("history_urls", emptySet()) ?: emptySet()

        return playlists.filter { history.contains(it.url) }.reversed()
    }

    private fun addHistory(course: GGPlaylist) {
        val history = (prefs.getStringSet("history_urls", emptySet())
            ?: emptySet()).toMutableSet()

        history.remove(course.url)
        history.add(course.url)

        // Keep the recent history limited to the latest 10 playlists.
        val ordered = playlists.filter { history.contains(it.url) }
        val limited = ordered.takeLast(10).map { it.url }.toSet()

        prefs.edit().putStringSet("history_urls", limited).apply()
    }

    // OPEN YOUTUBE
    private fun openPlaylist(course: GGPlaylist) {
        addHistory(course)

        try {
            val youtubeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(course.url))
                .setPackage("com.google.android.youtube")

            startActivity(youtubeIntent)
        } catch (e: Exception) {
            try {
                startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(course.url))
                )
            } catch (error: Exception) {
                Toast.makeText(
                    this,
                    "Unable to open ${course.title}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun shareApp() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Learn Programming with CodeWithGG! 🚀"
            )
        }

        startActivity(
            Intent.createChooser(sendIntent, "Share CodeWithGG")
        )
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (currentPage != "Home") {
            showPage("Home")
        } else {
            super.onBackPressed()
        }
    }
}
