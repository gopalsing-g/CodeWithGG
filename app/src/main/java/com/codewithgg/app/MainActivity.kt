
package com.codewithgg.app

import android.app.Activity
import android.content.ActivityNotFoundException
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
import android.view.animation.AlphaAnimation
import android.view.animation.ScaleAnimation
import android.view.animation.TranslateAnimation
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val bgColor = Color.rgb(9, 12, 29)
    private val cardColor = Color.rgb(21, 27, 51)
    private val panelColor = Color.rgb(28, 32, 62)
    private val purple = Color.rgb(143, 92, 255)
    private val blue = Color.rgb(65, 135, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 178, 205)

    private lateinit var root: FrameLayout
    private lateinit var pageContent: FrameLayout
    private lateinit var drawer: LinearLayout
    private lateinit var scrim: View
    private lateinit var bottomNav: LinearLayout

    private var currentPage = "Home"

    data class Playlist(
        val title: String,
        val category: String,
        val description: String,
        val url: String,
        val icon: String
    )

    private val playlists = listOf(
        Playlist("Python Programming", "Programming",
            "Learn Python from basics to advanced.",
            "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN", "🐍"),

        Playlist("SQL and Database", "Database",
            "Learn SQL queries and database concepts.",
            "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF", "🗄️"),

        Playlist("DevOps", "Technology",
            "Learn Git, Docker, Jenkins and DevOps.",
            "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED", "⚙️"),

        Playlist("SAP ABAP", "Enterprise",
            "Learn SAP ABAP programming.",
            "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP", "💼"),

        Playlist("Logical Pattern Programs", "Programming",
            "Practice logical and pattern programs.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL", "🧩"),

        Playlist("CRUD Operations", "Programming",
            "Learn Create, Read, Update and Delete.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCR5Wp-M8VIK", "🔄"),

        Playlist("Software Tester", "Career",
            "Software testing concepts and practicals.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "🧪"),

        Playlist("Software Developer", "Career",
            "Learn software development skills.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV", "💻"),

        Playlist("Java Tester", "Programming",
            "Java testing concepts and practicals.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "☕"),

        Playlist("Java J2SE Developer", "Programming",
            "Core Java and J2SE development.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78", "☕"),

        Playlist("Java J2EE Developer", "Programming",
            "Advanced Java and enterprise development.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5", "☕"),

        Playlist("Data Analyst", "Data",
            "Learn data analysis and visualization.",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "📊"),

        Playlist("Data Science", "Data",
            "Explore data science concepts.",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "🤖"),

        Playlist("Web Development", "Web",
            "Learn modern web development.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX", "🌐"),

        Playlist("HTML", "Web",
            "Build web pages using HTML.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-", "🌐"),

        Playlist("CSS", "Web",
            "Style websites using CSS.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV", "🎨"),

        Playlist("JavaScript", "Web",
            "Learn JavaScript programming.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj", "🟨"),

        Playlist("React JS", "Web",
            "Build user interfaces using React.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2", "⚛️"),

        Playlist("Express JS", "Web",
            "Learn backend development using Express.",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF", "🚀"),

        Playlist("MongoDB", "Database",
            "Learn NoSQL database concepts.",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy", "🍃"),

        Playlist("Live Projects", "Projects",
            "Explore practical real-time projects.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT", "🚀")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bgColor
        window.navigationBarColor = bgColor
        createApplicationLayout()
        showPage("Home")
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun gradient(
        first: Int,
        second: Int,
        radius: Int,
        stroke: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(first, second)
        ).apply {
            cornerRadius = dp(radius).toFloat()
            if (stroke != Color.TRANSPARENT) {
                setStroke(dp(1), stroke)
            }
        }
    }

    private fun rounded(
        color: Int,
        radius: Int,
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
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun makeButton(
        value: String,
        first: Int = purple,
        second: Int = blue
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = 13f
            setTextColor(white)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = gradient(first, second, 14)
            isClickable = true
            isFocusable = true
            elevation = dp(3).toFloat()
        }
    }

    private fun animateView(view: View) {
        view.startAnimation(
            AlphaAnimation(0f, 1f).apply { duration = 350 }
        )
    }

    private fun animateCard(view: View) {
        view.startAnimation(
            ScaleAnimation(
                0.96f, 1f, 0.96f, 1f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
            ).apply { duration = 350 }
        )
    }

    private fun createApplicationLayout() {
        root = FrameLayout(this)

        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgColor)
        }

        // TOP TOOLBAR
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(16), dp(8))
            setBackgroundColor(Color.rgb(17, 21, 43))
            elevation = dp(5).toFloat()
        }

        val menuButton = makeText("☰", 26f, purple, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(7), dp(5), dp(17), dp(5))
            setOnClickListener { openDrawer() }
        }

        val toolbarTitle = makeText("CODEWITHGG", 18f, white, true)
        val toolbarSubtitle = makeText("LEARN. BUILD. GROW.", 9f, muted)

        val titleContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(toolbarTitle)
            addView(toolbarSubtitle)
        }

        toolbar.addView(menuButton)
        toolbar.addView(titleContainer)

        val spacer = View(this)
        toolbar.addView(
            spacer,
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        val courseCount = makeText("21 COURSES", 10f, purple, true)
        toolbar.addView(courseCount)

        pageContent = FrameLayout(this)

        // BOTTOM NAVIGATION
        bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(5), dp(4), dp(5))
            setBackgroundColor(Color.rgb(17, 21, 43))
            elevation = dp(8).toFloat()
        }

        val navItems = listOf(
            "Home" to "⌂",
            "Courses" to "▤",
            "Projects" to "🚀",
            "About" to "ⓘ"
        )

        navItems.forEach { item ->
            val navItem = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
                isClickable = true
                isFocusable = true
                tag = item.first
            }

            val icon = makeText(item.second, 22f, muted, true)
            val label = makeText(item.first, 10f, muted, true)
            icon.tag = "nav_icon"
            label.tag = "nav_label"

            navItem.addView(icon)
            navItem.addView(label)

            navItem.layoutParams = LinearLayout.LayoutParams(
                0, dp(52), 1f
            )

            navItem.setOnClickListener {
                showPage(item.first)
            }

            bottomNav.addView(navItem)
        }

        shell.addView(toolbar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(62)
        ))

        shell.addView(pageContent, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        shell.addView(bottomNav, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(64)
        ))

        root.addView(shell, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // DRAWER SCRIM
        scrim = View(this).apply {
            setBackgroundColor(Color.parseColor("#B8000000"))
            visibility = View.GONE
            setOnClickListener { closeDrawer() }
        }

        root.addView(scrim, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // SIDE DRAWER
        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(25), dp(18), dp(20))
            background = gradient(
                Color.rgb(28, 25, 62),
                Color.rgb(12, 17, 38),
                0
            )
            visibility = View.GONE
            elevation = dp(15).toFloat()
        }

        root.addView(drawer, FrameLayout.LayoutParams(
            dp(290),
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.START
        ))

        createDrawerItems()
        setContentView(root)
    }

    private fun updateBottomNavigation() {
        if (!::bottomNav.isInitialized) return

        for (i in 0 until bottomNav.childCount) {
            val item = bottomNav.getChildAt(i)
            val selected = item.tag == currentPage
            val color = if (selected) purple else muted

            item.findViewWithTag<TextView>("nav_icon")
                ?.setTextColor(color)

            item.findViewWithTag<TextView>("nav_label")
                ?.setTextColor(color)

            item.background = if (selected) {
                rounded(Color.rgb(40, 35, 78), 14)
            } else {
                rounded(Color.TRANSPARENT, 14)
            }
        }
    }

    private fun createDrawerItems() {
        drawer.removeAllViews()

        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "CodeWithGG Logo"
        }

        brandRow.addView(logo, LinearLayout.LayoutParams(
            dp(65), dp(65)
        ))

        val brandText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(makeText("CODEWITHGG", 17f, white, true))
            addView(makeText("Learn. Build. Grow.", 11f, purple))
        }

        brandRow.addView(brandText)
        drawer.addView(brandRow)

        val divider = View(this).apply {
            setBackgroundColor(Color.rgb(75, 65, 125))
        }

        val dividerParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        )
        dividerParams.setMargins(0, dp(20), 0, dp(16))
        drawer.addView(divider, dividerParams)

        val items = listOf(
            "⌂" to "Home",
            "▤" to "All Courses",
            "💻" to "Programming Languages",
            "🚀" to "Live Projects",
            "▶" to "YouTube Channel",
            "ⓘ" to "About CodeWithGG",
            "↗" to "Share App"
        )

        items.forEach { item ->
            val selected = when (item.second) {
                "Home" -> currentPage == "Home"
                "All Courses" -> currentPage == "Courses"
                "Programming Languages" ->
                    currentPage == "Programming Languages"
                "Live Projects" -> currentPage == "Projects"
                "YouTube Channel" -> currentPage == "YouTube"
                "About CodeWithGG" -> currentPage == "About"
                else -> false
            }

            val menuItem = makeText(
                "${item.first}     ${item.second}",
                14f,
                if (selected) purple else white,
                true
            )

            menuItem.setPadding(dp(13), dp(15), dp(8), dp(15))
            menuItem.background = if (selected) {
                rounded(Color.rgb(47, 40, 88), 12, purple)
            } else {
                rounded(Color.TRANSPARENT, 12)
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, dp(4), 0, dp(4))
            drawer.addView(menuItem, params)

            menuItem.setOnClickListener {
                closeDrawer()
                when (item.second) {
                    "Home" -> showPage("Home")
                    "All Courses" -> showPage("Courses")
                    "Programming Languages" ->
                        showPage("Programming Languages")
                    "Live Projects" -> showPage("Projects")
                    "YouTube Channel" -> showPage("YouTube")
                    "About CodeWithGG" -> showPage("About")
                    "Share App" -> shareApp()
                }
            }
        }

        drawer.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        drawer.addView(
            makeText("Made with ❤️ by CodeWithGG", 12f, muted)
        )
    }

    private fun openDrawer() {
        createDrawerItems()
        scrim.visibility = View.VISIBLE
        drawer.visibility = View.VISIBLE

        drawer.startAnimation(TranslateAnimation(
            -dp(290).toFloat(), 0f, 0f, 0f
        ).apply { duration = 280 })
    }

    private fun closeDrawer() {
        drawer.visibility = View.GONE
        scrim.visibility = View.GONE
    }

    // PAGE NAVIGATION
    private fun showPage(page: String) {
        currentPage = page
        pageContent.removeAllViews()

        val content = when (page) {
            "Home" -> buildHomePage()
            "Courses" -> buildCoursesPage(false)
            "Programming Languages" -> buildCoursesPage(true)
            "Projects" -> buildProjectsPage()
            "YouTube" -> buildYouTubePage()
            else -> buildAboutPage()
        }

        pageContent.addView(content, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        updateBottomNavigation()
        animateView(content)
    }

    private fun createScrollPage(): Pair<ScrollView, LinearLayout> {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(bgColor)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(17), dp(16), dp(28))
        }

        scroll.addView(layout)
        return Pair(scroll, layout)
    }

    // HOME PAGE
    private fun buildHomePage(): View {
        val (scroll, layout) = createScrollPage()

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(20), dp(18), dp(22))
            background = gradient(
                Color.rgb(49, 37, 104),
                Color.rgb(20, 48, 91),
                24,
                Color.rgb(105, 85, 190)
            )
            elevation = dp(5).toFloat()
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "CodeWithGG Logo"
        }

        hero.addView(logo, LinearLayout.LayoutParams(
            dp(145), dp(125)
        ))

        logo.startAnimation(ScaleAnimation(
            0.85f, 1f, 0.85f, 1f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        ).apply { duration = 800 })

        val title = makeText("LEARN. BUILD. GROW.", 23f, white, true)
        title.gravity = Gravity.CENTER
        title.setPadding(0, dp(12), 0, dp(8))
        hero.addView(title)

        val subtitle = makeText(
            "Your journey to becoming a skilled developer starts here.",
            13f, Color.rgb(225, 225, 255)
        )
        subtitle.gravity = Gravity.CENTER
        hero.addView(subtitle)

        val explore = makeButton("✦  EXPLORE 21 PLAYLISTS")
        val exploreParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(49)
        )
        exploreParams.setMargins(0, dp(20), 0, 0)
        hero.addView(explore, exploreParams)

        explore.setOnClickListener { showPage("Courses") }

        layout.addView(hero)

        // STAT CARDS
        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addStatCard(stats, "21", "PLAYLISTS")
        addStatCard(stats, "∞", "LEARNING")
        addStatCard(stats, "▶", "VIDEOS")

        val statsParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(88)
        )
        statsParams.setMargins(0, dp(16), 0, dp(22))
        layout.addView(stats, statsParams)

        addSectionTitle(layout, "Explore Categories", "Choose your learning path")

        val categories = listOf(
            "🐍" to "Python",
            "🗄️" to "Database",
            "⚙️" to "DevOps",
            "☕" to "Java",
            "📊" to "Data",
            "🌐" to "Web",
            "🚀" to "Projects"
        )

        categories.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            pair.forEach { category ->
                val tile = makeText(
                    "${category.first}\n${category.second}",
                    15f, white, true
                )
                tile.gravity = Gravity.CENTER
                tile.background = gradient(
                    Color.rgb(31, 38, 75),
                    Color.rgb(23, 28, 55),
                    17,
                    Color.rgb(65, 75, 135)
                )
                tile.setPadding(dp(8), dp(15), dp(8), dp(15))
                tile.isClickable = true

                val params = LinearLayout.LayoutParams(
                    0, dp(92), 1f
                )
                params.setMargins(dp(4), dp(4), dp(4), dp(4))
                row.addView(tile, params)

                tile.setOnClickListener {
                    showPage("Courses")
                }
                animateCard(tile)
            }

            if (pair.size == 1) {
                row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
            }

            layout.addView(row)
        }

        addSectionTitle(layout, "Featured Learning", "Start with popular playlists")

        playlists.take(4).forEach {
            addPlaylistCard(layout, it)
        }

        val more = makeButton("VIEW ALL 21 PLAYLISTS")
        val moreParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(50)
        )
        moreParams.setMargins(0, dp(5), 0, dp(15))
        layout.addView(more, moreParams)
        more.setOnClickListener { showPage("Courses") }

        return scroll
    }

    private fun addStatCard(
        parent: LinearLayout,
        number: String,
        label: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(cardColor, 15, Color.rgb(65, 70, 125))
        }

        card.addView(makeText(number, 23f, purple, true))
        card.addView(makeText(label, 9f, muted, true))

        val params = LinearLayout.LayoutParams(0, dp(78), 1f)
        params.setMargins(dp(4), 0, dp(4), 0)
        parent.addView(card, params)
    }

    private fun addSectionTitle(
        parent: LinearLayout,
        title: String,
        subtitle: String
    ) {
        parent.addView(makeText(title, 20f, white, true))
        val sub = makeText(subtitle, 12f, muted)
        sub.setPadding(0, dp(4), 0, dp(12))
        parent.addView(sub)
    }

    // COURSES PAGE
    private fun buildCoursesPage(programmingOnly: Boolean): View {
        val (scroll, layout) = createScrollPage()

        layout.addView(makeText(
            if (programmingOnly) "Programming Languages"
            else "Explore All Courses",
            24f, white, true
        ))

        val subtitle = makeText(
            "Discover a course. Watch. Practice. Grow.",
            13f, muted
        )
        subtitle.setPadding(0, dp(6), 0, dp(16))
        layout.addView(subtitle)

        val search = EditText(this).apply {
            hint = "⌕  Search your favourite course..."
            setHintTextColor(Color.GRAY)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = rounded(cardColor, 15, Color.rgb(70, 75, 130))
        }

        layout.addView(search, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(52)
        ))

        val count = makeText("", 12f, purple, true)
        count.setPadding(0, dp(13), 0, dp(8))
        layout.addView(count)

        val results = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        layout.addView(results)

        fun updateResults(query: String) {
            results.removeAllViews()

            val filtered = playlists.filter { playlist ->
                val matchesSearch =
                    playlist.title.contains(query, true) ||
                    playlist.category.contains(query, true)

                val matchesCategory = !programmingOnly ||
                    playlist.category == "Programming" ||
                    playlist.category == "Web" ||
                    playlist.category == "Database"

                matchesSearch && matchesCategory
            }

            count.text = "${filtered.size} PLAYLISTS AVAILABLE"

            if (filtered.isEmpty()) {
                results.addView(makeText(
                    "No courses found. Try another search.",
                    14f, muted
                ))
            } else {
                filtered.forEach { addPlaylistCard(results, it) }
            }
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                updateResults(s?.toString() ?: "")
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        updateResults("")
        return scroll
    }

    // ANIMATED PLAYLIST CARD
    private fun addPlaylistCard(
        parent: LinearLayout,
        playlist: Playlist
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = gradient(
                Color.rgb(29, 34, 67),
                Color.rgb(19, 25, 48),
                19,
                Color.rgb(72, 79, 145)
            )
            elevation = dp(3).toFloat()
        }

        val headingRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val iconBox = TextView(this).apply {
            text = playlist.icon
            textSize = 27f
            gravity = Gravity.CENTER
            background = gradient(
                Color.rgb(83, 56, 160),
                Color.rgb(38, 88, 158),
                15
            )
        }

        headingRow.addView(iconBox, LinearLayout.LayoutParams(
            dp(58), dp(58)
        ))

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        titleBox.addView(makeText(
            playlist.title, 16f, white, true
        ))

        titleBox.addView(makeText(
            playlist.category.uppercase(), 10f, purple, true
        ))

        headingRow.addView(titleBox, LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ))

        card.addView(headingRow)

        val description = makeText(
            playlist.description, 12f, muted
        )
        description.setPadding(0, dp(13), 0, dp(14))
        card.addView(description)

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val watchButton = makeButton("▶  WATCH IN APP")
        val youtubeButton = makeButton(
            "YOUTUBE ↗",
            Color.rgb(190, 35, 55),
            Color.rgb(130, 25, 45)
        )

        val watchParams = LinearLayout.LayoutParams(
            0, dp(44), 1f
        )
        watchParams.setMargins(0, 0, dp(7), 0)

        val youtubeParams = LinearLayout.LayoutParams(
            0, dp(44), 1f
        )

        buttonRow.addView(watchButton, watchParams)
        buttonRow.addView(youtubeButton, youtubeParams)
        card.addView(buttonRow)

        watchButton.setOnClickListener {
            openPlaylistInApp(playlist.title, playlist.url)
        }

        youtubeButton.setOnClickListener {
            openLink(playlist.url)
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, dp(14))
        parent.addView(card, params)

        animateCard(card)
    }

    // PROJECTS PAGE
    private fun buildProjectsPage(): View {
        val (scroll, layout) = createScrollPage()

        layout.addView(makeText(
            "Live Projects 🚀", 24f, white, true
        ))

        val description = makeText(
            "Explore practical programming projects and real-world applications.",
            14f, muted
        )
        description.setPadding(0, dp(8), 0, dp(18))
        layout.addView(description)

        addPlaylistCard(
            layout,
            playlists.first { it.title == "Live Projects" }
        )

        return scroll
    }

    // YOUTUBE PAGE
    private fun buildYouTubePage(): View {
        val (scroll, layout) = createScrollPage()

        layout.addView(makeText(
            "CodeWithGG on YouTube", 24f, white, true
        ))

        val description = makeText(
            "Watch programming tutorials, practical lessons, technology videos and real-world projects.",
            14f, muted
        )
        description.setPadding(0, dp(12), 0, dp(20))
        layout.addView(description)

        val button = makeButton("▶  OPEN YOUTUBE CHANNEL")
        layout.addView(button, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(52)
        ))

        button.setOnClickListener {
            openLink("https://www.youtube.com/@CodeWithGG")
        }

        return scroll
    }

    // ABOUT PAGE
    private fun buildAboutPage(): View {
        val (scroll, layout) = createScrollPage()

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        layout.addView(logo, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(160)
        ))

        layout.addView(makeText(
            "About CodeWithGG", 24f, white, true
        ))

        val details = makeText(
            "\nLEARN. BUILD. GROW.\n\n" +
                "CodeWithGG provides programming tutorials, " +
                "technology learning resources, practical training " +
                "and real-world project guidance.\n\n" +
                "Explore our 21 learning playlists and improve " +
                "your technical skills.\n\n" +
                "YouTube: www.youtube.com/@CodeWithGG",
            14f, muted
        )

        details.setPadding(0, dp(12), 0, dp(20))
        layout.addView(details)

        val button = makeButton("▶  VISIT YOUTUBE")
        layout.addView(button, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(50)
        ))

        button.setOnClickListener {
            openLink("https://www.youtube.com/@CodeWithGG")
        }

        return scroll
    }

    // OPEN PLAYLIST IN EXISTING VIDEO PLAYER
    private fun openPlaylistInApp(title: String, url: String) {
        try {
            val intent = Intent(
                this,
                VideoPlayerActivity::class.java
            )

            intent.putExtra("playlist_title", title)
            intent.putExtra("playlist_url", url)

            startActivity(intent)

        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "Video player is not available.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // OPEN YOUTUBE EXTERNALLY
    private fun openLink(url: String) {
        try {
            startActivity(Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
            ))
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open this link.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // SHARE APP
    private fun shareApp() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out CodeWithGG!\n" +
                    "Learn Programming and Technology.\n" +
                    "YouTube: https://www.youtube.com/@CodeWithGG"
            )
        }

        startActivity(Intent.createChooser(
            shareIntent,
            "Share CodeWithGG"
        ))
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::drawer.isInitialized &&
            drawer.visibility == View.VISIBLE
        ) {
            closeDrawer()
            return
        }

        if (currentPage != "Home") {
            showPage("Home")
            return
        }

        super.onBackPressed()
    }
}
