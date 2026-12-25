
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

    private val bgColor = Color.rgb(12, 12, 30)
    private val cardColor = Color.rgb(27, 27, 55)
    private val purple = Color.rgb(139, 92, 246)
    private val white = Color.WHITE
    private val muted = Color.LTGRAY

    private lateinit var root: FrameLayout
    private lateinit var pageContent: FrameLayout
    private lateinit var drawer: LinearLayout
    private lateinit var scrim: View

    private var currentPage = "Home"

    data class Playlist(
        val title: String,
        val category: String,
        val description: String,
        val url: String,
        val icon: String
    )

    private val playlists = listOf(

        Playlist(
            "Python Programming", "Programming",
            "Learn Python from basics to advanced.",
            "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN",
            "🐍"
        ),

        Playlist(
            "SQL and Database", "Database",
            "Learn SQL queries and database concepts.",
            "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF",
            "🗄️"
        ),

        Playlist(
            "DevOps", "Technology",
            "Learn Git, Docker, Jenkins and DevOps.",
            "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED",
            "⚙️"
        ),

        Playlist(
            "SAP ABAP", "Enterprise",
            "Learn SAP ABAP programming.",
            "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP",
            "💼"
        ),

        Playlist(
            "Logical Pattern Programs", "Programming",
            "Practice logical and pattern programs.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL",
            "🧩"
        ),

        Playlist(
            "CRUD Operations", "Programming",
            "Learn Create, Read, Update and Delete.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCR5Wp-M8VIK",
            "🔄"
        ),

        Playlist(
            "Software Tester", "Career",
            "Software testing concepts and practicals.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf",
            "🧪"
        ),

        Playlist(
            "Software Developer", "Career",
            "Learn software development skills.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV",
            "💻"
        ),

        Playlist(
            "Java Tester", "Programming",
            "Java testing concepts and practicals.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf",
            "☕"
        ),

        Playlist(
            "Java J2SE Developer", "Programming",
            "Core Java and J2SE development.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78",
            "☕"
        ),

        Playlist(
            "Java J2EE Developer", "Programming",
            "Advanced Java and enterprise development.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5",
            "☕"
        ),

        Playlist(
            "Data Analyst", "Data",
            "Learn data analysis and visualization.",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx",
            "📊"
        ),

        Playlist(
            "Data Science", "Data",
            "Explore data science concepts.",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx",
            "🤖"
        ),

        Playlist(
            "Web Development", "Web",
            "Learn modern web development.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX",
            "🌐"
        ),

        Playlist(
            "HTML", "Web",
            "Build web pages using HTML.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-",
            "🌐"
        ),

        Playlist(
            "CSS", "Web",
            "Style websites using CSS.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV",
            "🎨"
        ),

        Playlist(
            "JavaScript", "Web",
            "Learn JavaScript programming.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj",
            "🟨"
        ),

        Playlist(
            "React JS", "Web",
            "Build user interfaces using React.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2",
            "⚛️"
        ),

        Playlist(
            "Express JS", "Web",
            "Learn backend development using Express.",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF",
            "🚀"
        ),

        Playlist(
            "MongoDB", "Database",
            "Learn NoSQL database concepts.",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy",
            "🍃"
        ),

        Playlist(
            "Live Projects", "Projects",
            "Explore practical real-time projects.",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT",
            "🚀"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createApplicationLayout()
        showPage("Home")
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun rounded(
        color: Int,
        radius: Int,
        strokeColor: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()

            if (strokeColor != Color.TRANSPARENT) {
                setStroke(dp(1), strokeColor)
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
        color: Int = purple
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = 13f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rounded(color, 12)
            isClickable = true
            isFocusable = true
        }
    }

    private fun animateView(view: View) {
        val animation = AlphaAnimation(0f, 1f).apply {
            duration = 450
        }
        view.startAnimation(animation)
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
            setPadding(dp(12), dp(10), dp(16), dp(10))
            setBackgroundColor(Color.rgb(20, 20, 43))
        }

        val menuButton = makeText("☰", 27f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(5), dp(16), dp(5))
            setOnClickListener {
                openDrawer()
            }
        }

        val toolbarTitle = makeText("CODEWITHGG", 19f, white, true)

        val toolbarSubtitle = makeText(
            "Learn. Build. Grow.",
            10f,
            muted
        )

        val titleContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(toolbarTitle)
            addView(toolbarSubtitle)
        }

        toolbar.addView(menuButton)
        toolbar.addView(titleContainer)

        // PAGE CONTENT

        pageContent = FrameLayout(this)

        // BOTTOM NAVIGATION

        val bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(8), dp(4), dp(8))
            setBackgroundColor(Color.rgb(20, 20, 43))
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
            }

            val navIcon = makeText(
                item.second,
                21f,
                if (item.first == currentPage) purple else muted
            )

            val navLabel = makeText(
                item.first,
                11f,
                if (item.first == currentPage) purple else muted,
                true
            )

            navItem.addView(navIcon)
            navItem.addView(navLabel)

            navItem.layoutParams = LinearLayout.LayoutParams(
                0,
                dp(52),
                1f
            )

            navItem.setOnClickListener {
                showPage(item.first)
            }

            bottomNav.addView(navItem)
        }

        shell.addView(
            toolbar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(62)
            )
        )

        shell.addView(
            pageContent,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        shell.addView(
            bottomNav,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(66)
            )
        )

        root.addView(
            shell,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // DRAWER BACKGROUND / SCRIM

        scrim = View(this).apply {
            setBackgroundColor(Color.parseColor("#99000000"))
            visibility = View.GONE
            setOnClickListener {
                closeDrawer()
            }
        }

        root.addView(
            scrim,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // SIDE DRAWER

        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(28), dp(18), dp(20))
            background = rounded(Color.rgb(25, 23, 53), 0)
            visibility = View.GONE
            elevation = dp(12).toFloat()
        }

        root.addView(
            drawer,
            FrameLayout.LayoutParams(
                dp(290),
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.START
            )
        )

        createDrawerItems()

        setContentView(root)
    }

    private fun createDrawerItems() {

        drawer.removeAllViews()

        val brand = makeText("CODEWITHGG", 23f, white, true)
        drawer.addView(brand)

        val tagline = makeText(
            "Learn. Build. Grow.",
            13f,
            muted
        )

        tagline.setPadding(0, dp(5), 0, dp(20))
        drawer.addView(tagline)

        val divider = View(this).apply {
            setBackgroundColor(Color.DKGRAY)
        }

        drawer.addView(
            divider,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(1)
            )
        )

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

            val menuItem = makeText(
                "${item.first}     ${item.second}",
                15f,
                white,
                true
            )

            menuItem.setPadding(
                dp(10),
                dp(16),
                dp(8),
                dp(16)
            )

            menuItem.background = rounded(
                Color.TRANSPARENT,
                10
            )

            menuItem.isClickable = true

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

            drawer.addView(menuItem)
        }

        val spacer = View(this)

        drawer.addView(
            spacer,
            LinearLayout.LayoutParams(1, 0, 1f)
        )

        drawer.addView(
            makeText("Made with ❤️ by CodeWithGG", 12f, muted)
        )
    }

    private fun openDrawer() {
        scrim.visibility = View.VISIBLE
        drawer.visibility = View.VISIBLE

        val animation = TranslateAnimation(
            -dp(290).toFloat(),
            0f,
            0f,
            0f
        ).apply {
            duration = 250
        }

        drawer.startAnimation(animation)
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

        pageContent.addView(
            content,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        animateView(content)
    }

    private fun createScrollPage(): Pair<ScrollView, LinearLayout> {

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(bgColor)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        scroll.addView(layout)

        return Pair(scroll, layout)
    }

    // HOME PAGE

    private fun buildHomePage(): View {

        val (scroll, layout) = createScrollPage()

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "CodeWithGG Logo"
        }

        layout.addView(
            logo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(170)
            )
        )

        logo.startAnimation(
            ScaleAnimation(
                0.85f, 1f,
                0.85f, 1f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                ScaleAnimation.RELATIVE_TO_SELF, 0.5f
            ).apply {
                duration = 800
            }
        )

        val heading = makeText(
            "CODEWITHGG",
            29f,
            white,
            true
        )

        heading.gravity = Gravity.CENTER
        heading.setPadding(0, dp(12), 0, dp(5))
        layout.addView(heading)

        val subtitle = makeText(
            "Learn. Build. Grow.",
            16f,
            purple,
            true
        )

        subtitle.gravity = Gravity.CENTER
        layout.addView(subtitle)

        val welcome = makeText(
            "Welcome to CodeWithGG!\n\n" +
                "Learn programming, explore technology, " +
                "build real-world projects and grow your IT career.",
            15f,
            white
        )

        welcome.setPadding(dp(18), dp(20), dp(18), dp(20))
        welcome.background = rounded(cardColor, 18)

        val welcomeParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        welcomeParams.setMargins(0, dp(22), 0, dp(18))
        layout.addView(welcome, welcomeParams)

        val channelButton = makeButton("▶  Visit YouTube Channel")

        channelButton.setOnClickListener {
            openLink("https://www.youtube.com/@CodeWithGG")
        }

        layout.addView(
            channelButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            )
        )

        val courseButton = makeButton(
            "📚  Explore All 21 Playlists",
            Color.rgb(70, 60, 150)
        )

        courseButton.setOnClickListener {
            showPage("Courses")
        }

        val courseParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(50)
        )

        courseParams.setMargins(0, dp(12), 0, dp(12))
        layout.addView(courseButton, courseParams)

        layout.addView(
            makeText("Popular Learning Categories", 19f, white, true)
        )

        val categories = listOf(
            "🐍 Python Programming",
            "🗄️ SQL and Database",
            "⚙️ DevOps",
            "☕ Java Development",
            "📊 Data Science",
            "🌐 Web Development",
            "🚀 Live Projects"
        )

        categories.forEach { category ->
            val item = makeText(category, 15f, white, true)
            item.setPadding(dp(14), dp(14), dp(14), dp(14))
            item.background = rounded(cardColor, 12)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, dp(5), 0, dp(5))
            layout.addView(item, params)
        }

        return scroll
    }

    // COURSES PAGE

    private fun buildCoursesPage(programmingOnly: Boolean): View {

        val (scroll, layout) = createScrollPage()

        val title = makeText(
            if (programmingOnly) "Programming Languages"
            else "All Learning Playlists",
            23f,
            white,
            true
        )

        layout.addView(title)

        val subtitle = makeText(
            "Choose a playlist and start learning.",
            13f,
            muted
        )

        subtitle.setPadding(0, dp(6), 0, dp(16))
        layout.addView(subtitle)

        val search = EditText(this).apply {
            hint = "Search courses..."
            setHintTextColor(Color.GRAY)
            setTextColor(white)
            textSize = 15f
            setSingleLine(true)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(cardColor, 12)
        }

        layout.addView(
            search,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            )
        )

        val results = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val resultParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        resultParams.setMargins(0, dp(12), 0, 0)
        layout.addView(results, resultParams)

        fun updateResults(query: String) {

            results.removeAllViews()

            val filtered = playlists.filter { playlist ->

                val matchesSearch =
                    playlist.title.contains(query, true) ||
                    playlist.category.contains(query, true)

                val matchesCategory =
                    !programmingOnly ||
                    playlist.category == "Programming" ||
                    playlist.category == "Web" ||
                    playlist.category == "Database"

                matchesSearch && matchesCategory
            }

            if (filtered.isEmpty()) {
                results.addView(
                    makeText("No courses found.", 15f, muted)
                )
            } else {
                filtered.forEach { playlist ->
                    addPlaylistCard(results, playlist)
                }
            }
        }

        search.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                updateResults(s?.toString() ?: "")
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        updateResults("")

        return scroll
    }

    // PLAYLIST CARD

    private fun addPlaylistCard(
        parent: LinearLayout,
        playlist: Playlist
    ) {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = rounded(cardColor, 17, Color.rgb(65, 55, 110))
        }

        val headingRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val icon = makeText(playlist.icon, 30f)

        headingRow.addView(
            icon,
            LinearLayout.LayoutParams(
                dp(48),
                dp(48)
            )
        )

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        titleBox.addView(
            makeText(playlist.title, 17f, white, true)
        )

        titleBox.addView(
            makeText(playlist.category, 11f, purple, true)
        )

        headingRow.addView(
            titleBox,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        card.addView(headingRow)

        val description = makeText(
            playlist.description,
            13f,
            muted
        )

        description.setPadding(0, dp(12), 0, dp(14))
        card.addView(description)

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val watchButton = makeButton("▶ Watch in App")

        watchButton.setOnClickListener {
            openPlaylistInApp(playlist.title, playlist.url)
        }

        val youtubeButton = makeButton(
            "YouTube ↗",
            Color.rgb(190, 35, 55)
        )

        youtubeButton.setOnClickListener {
            openLink(playlist.url)
        }

        val buttonParams = LinearLayout.LayoutParams(
            0,
            dp(44),
            1f
        )

        buttonParams.setMargins(0, 0, dp(7), 0)

        buttonRow.addView(watchButton, buttonParams)

        val youtubeParams = LinearLayout.LayoutParams(
            0,
            dp(44),
            1f
        )

        buttonRow.addView(youtubeButton, youtubeParams)

        card.addView(buttonRow)

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        cardParams.setMargins(0, 0, 0, dp(14))

        parent.addView(card, cardParams)

        card.startAnimation(
            AlphaAnimation(0f, 1f).apply {
                duration = 350
            }
        )
    }

    // PROJECTS PAGE

    private fun buildProjectsPage(): View {

        val (scroll, layout) = createScrollPage()

        layout.addView(
            makeText("Live Projects", 24f, white, true)
        )

        val description = makeText(
            "Explore practical and real-world programming projects.",
            14f,
            muted
        )

        description.setPadding(0, dp(8), 0, dp(20))
        layout.addView(description)

        val projectPlaylist = playlists.first {
            it.title == "Live Projects"
        }

        addPlaylistCard(layout, projectPlaylist)

        return scroll
    }

    // YOUTUBE PAGE

    private fun buildYouTubePage(): View {

        val (scroll, layout) = createScrollPage()

        layout.addView(
            makeText("CodeWithGG on YouTube", 23f, white, true)
        )

        val description = makeText(
            "Watch tutorials, programming lessons, practicals " +
                "and real-world projects on our YouTube channel.",
            15f,
            muted
        )

        description.setPadding(0, dp(15), 0, dp(20))
        layout.addView(description)

        val button = makeButton("▶  Open YouTube Channel")

        button.setOnClickListener {
            openLink("https://www.youtube.com/@CodeWithGG")
        }

        layout.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            )
        )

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

        layout.addView(
            logo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(150)
            )
        )

        layout.addView(
            makeText("About CodeWithGG", 24f, white, true)
        )

        val details = makeText(
            "\nLearn. Build. Grow.\n\n" +
                "CodeWithGG provides programming tutorials, " +
                "technology learning resources, practical training " +
                "and real-world project guidance.\n\n" +
                "Explore our playlists and improve your technical skills.\n\n" +
                "YouTube: www.youtube.com/@CodeWithGG",
            15f,
            muted
        )

        details.setPadding(0, dp(12), 0, dp(20))
        layout.addView(details)

        val button = makeButton("▶ Visit YouTube")

        button.setOnClickListener {
            openLink("https://www.youtube.com/@CodeWithGG")
        }

        layout.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(50)
            )
        )

        return scroll
    }

    // OPEN PLAYLIST INSIDE THE APP

    private fun openPlaylistInApp(
        title: String,
        url: String
    ) {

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

    // OPEN EXTERNAL YOUTUBE

    private fun openLink(url: String) {

        try {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
                )
            )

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

        startActivity(
            Intent.createChooser(
                shareIntent,
                "Share CodeWithGG"
            )
        )
    }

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
