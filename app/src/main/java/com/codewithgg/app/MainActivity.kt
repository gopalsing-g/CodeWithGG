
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
import android.view.animation.AlphaAnimation
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

data class GGPlaylist(val title: String, val url: String)
data class GGTutorial(val title: String, val url: String)

class MainActivity : Activity() {

    private val bg = Color.rgb(9, 11, 27)
    private val card = Color.rgb(25, 29, 55)
    private val purple = Color.rgb(153, 102, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 179, 205)

    private lateinit var content: LinearLayout
    private var currentPage = "Home"
    private var selectedTutorial: GGTutorial? = null

    private val playlists = listOf(
        GGPlaylist("Python Programming", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN"),
        GGPlaylist("SQL and Database", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF"),
        GGPlaylist("DevOps", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED"),
        GGPlaylist("SAP ABAP", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP"),
        GGPlaylist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL"),
        GGPlaylist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCR5Wp-M8VIK"),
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

    private val tutorials = listOf(
        "Python Programming", "SQL and Database", "DevOps",
        "SAP ABAP", "Logical Pattern Programs", "CRUD Operations",
        "Software Tester", "Software Developer", "Java Tester",
        "Java J2SE Developer", "Java J2EE Developer", "Data Analyst",
        "Data Science", "Web Development", "HTML", "CSS",
        "JavaScript", "React JS", "Express JS", "MongoDB",
        "Live Projects", "Excel", "Power BI", "Machine Learning",
        "Deep Learning", "C Programming", "C++ Programming",
        "Kotlin Android"
    ).map { name ->
        GGTutorial(name, playlists.find { it.title == name }?.url ?: "")
    }

    private val topics = listOf(
        "Introduction", "Basic Concepts", "Syntax and Variables",
        "Data Types", "Operators", "Conditional Statements",
        "Loops", "Functions", "Practical Examples", "Mini Project"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        createLayout()
        showPage("Home")
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun gradient(
        first: Int,
        second: Int,
        radius: Int = 20
    ) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(first, second)
    ).apply {
        cornerRadius = dp(radius).toFloat()
    }

    private fun makeCardBackground(
        color: Int,
        radius: Int = 18
    ) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), Color.rgb(48, 55, 91))
    }

    private fun label(
        value: String,
        size: Float = 14f,
        color: Int = white,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)

        if (bold) {
            setTypeface(null, Typeface.BOLD)
        }
    }

    private fun gap(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun animate(view: View) {
        view.startAnimation(
            AlphaAnimation(0.2f, 1f).apply {
                duration = 350
            }
        )
    }

    private fun createLayout() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        // TOP TOOLBAR

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(17), dp(10), dp(17), dp(10))

            background = gradient(
                Color.rgb(23, 26, 54),
                Color.rgb(14, 18, 39),
                0
            )
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(
            label("🚀 CodeWithGG", 21f, white, true)
        )

        brand.addView(
            label("LEARN • CODE • BUILD", 9f, purple, true)
        )

        toolbar.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val menu = label("☰", 27f, white, true).apply {
            gravity = Gravity.CENTER
            setOnClickListener { showMenu() }
        }

        toolbar.addView(
            menu,
            LinearLayout.LayoutParams(dp(45), dp(45))
        )

        root.addView(
            toolbar,
            LinearLayout.LayoutParams(-1, dp(65))
        )

        // MAIN SCROLL AREA

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(18), dp(17), dp(25))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        // BOTTOM NAVIGATION

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(6), dp(3), dp(6))

            background = gradient(
                Color.rgb(20, 24, 48),
                Color.rgb(14, 18, 38),
                0
            )
        }

        val navItems = listOf(
            "⌂" to "Home",
            "▣" to "Courses",
            "▤" to "Tutorials",
            "▶" to "Videos",
            "◉" to "Progress",
            "●" to "About"
        )

        navItems.forEach { item ->

            val nav = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                setPadding(dp(2), dp(5), dp(2), dp(5))
            }

            val color =
                if (item.second == currentPage) purple else muted

            nav.addView(
                label(item.first, 20f, color, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            nav.addView(
                label(item.second, 9f, color, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            navigation.addView(
                nav,
                LinearLayout.LayoutParams(0, dp(53), 1f)
            )

            nav.setOnClickListener {
                if (item.second == "Progress") {
                    openProgress()
                } else {
                    showPage(item.second)
                }
            }
        }

        root.addView(
            navigation,
            LinearLayout.LayoutParams(-1, dp(65))
        )

        setContentView(root)
    }

    private fun showPage(page: String) {
        currentPage = page
        content.removeAllViews()

        when (page) {
            "Home" -> buildHome()
            "Courses" -> buildCourses()
            "Tutorials" -> buildTutorials()
            "Videos" -> buildVideos()
            "Projects" -> buildProjects()
            "About" -> buildAbout()
            "Lesson" -> buildLesson()
            else -> buildHome()
        }
    }

    private fun heading(
        title: String,
        subtitle: String = ""
    ) {
        content.addView(label(title, 22f, white, true))

        if (subtitle.isNotBlank()) {
            gap(content, 5)
            content.addView(label(subtitle, 12f, muted))
        }

        gap(content, 17)
    }

    private fun addCard(
        title: String,
        subtitle: String,
        emoji: String,
        action: () -> Unit
    ) {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(14), dp(13), dp(14))

            background = makeCardBackground(card)

            isClickable = true
            isFocusable = true
            elevation = dp(3).toFloat()
        }

        val icon = label(emoji, 25f, white).apply {
            gravity = Gravity.CENTER

            background = gradient(
                Color.rgb(76, 52, 143),
                Color.rgb(34, 69, 133),
                15
            )
        }

        box.addView(
            icon,
            LinearLayout.LayoutParams(dp(51), dp(51))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(5), 0)
        }

        details.addView(label(title, 14f, white, true))

        gap(details, 4)

        details.addView(label(subtitle, 11f, muted))

        box.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        box.addView(label("›", 29f, purple, true))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(11)

        content.addView(box, params)

        animate(box)

        box.setOnClickListener {
            action()
        }
    }

    private fun buildHome() {

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(21), dp(24), dp(21), dp(24))

            background = gradient(
                Color.rgb(91, 49, 174),
                Color.rgb(31, 81, 160),
                24
            )

            elevation = dp(5).toFloat()
        }

        hero.addView(
            label(
                "YOUR PROGRAMMING JOURNEY STARTS HERE",
                10f,
                white,
                true
            )
        )

        gap(hero, 12)

        hero.addView(
            label("CodeWithGG 🚀", 30f, white, true)
        )

        gap(hero, 10)

        hero.addView(
            label(
                "Learn Programming. Build Projects. Grow Your Career.",
                13f,
                white
            )
        )

        gap(hero, 19)

        val explore = label(
            "EXPLORE COURSES   →",
            13f,
            white,
            true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = makeCardBackground(
                Color.rgb(111, 78, 193),
                13
            )
            isClickable = true
        }

        hero.addView(explore)

        explore.setOnClickListener {
            showPage("Courses")
        }

        content.addView(hero)
        animate(hero)

        gap(content, 23)

        heading(
            "✨ Explore Learning",
            "Choose your learning path"
        )

        addCard(
            "Programming Courses",
            "Explore 21 video playlists",
            "💻"
        ) {
            showPage("Courses")
        }

        addCard(
            "Interactive Tutorials",
            "Learn concepts and practice",
            "📚"
        ) {
            showPage("Tutorials")
        }

        addCard(
            "YouTube Learning",
            "Watch CodeWithGG lessons",
            "▶"
        ) {
            showPage("Videos")
        }

        addCard(
            "Live Projects",
            "Learn practical development projects",
            "🚀"
        ) {
            showPage("Projects")
        }

        addCard(
            "My Learning Progress",
            "Track lessons and bookmarks",
            "📊"
        ) {
            openProgress()
        }

        gap(content, 10)

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        stats.addView(
            statCard("21", "PLAYLISTS"),
            LinearLayout.LayoutParams(0, dp(85), 1f)
        )

        stats.addView(
            View(this),
            LinearLayout.LayoutParams(dp(9), 1)
        )

        stats.addView(
            statCard("28", "TUTORIALS"),
            LinearLayout.LayoutParams(0, dp(85), 1f)
        )

        stats.addView(
            View(this),
            LinearLayout.LayoutParams(dp(9), 1)
        )

        stats.addView(
            statCard("∞", "LEARNING"),
            LinearLayout.LayoutParams(0, dp(85), 1f)
        )

        content.addView(stats)
    }

    private fun statCard(
        number: String,
        title: String
    ): View =
        LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            background = makeCardBackground(card, 15)

            addView(
                label(number, 22f, purple, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            addView(
                label(title, 9f, muted, true).apply {
                    gravity = Gravity.CENTER
                }
            )
        }

    private fun buildCourses() {

        heading(
            "🎓 All Courses",
            "Explore programming and technology playlists"
        )

        val search = EditText(this).apply {
            hint = "Search courses..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            singleLine = true
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = makeCardBackground(card)
        }

        content.addView(search)

        gap(content, 15)

        val results = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(results)

        fun populate(query: String) {

            results.removeAllViews()

            val filtered = playlists.filter {
                it.title.contains(query, ignoreCase = true)
            }

            filtered.forEachIndexed { index, playlist ->

                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(12), dp(12), dp(12), dp(12))

                    background = makeCardBackground(card)

                    isClickable = true
                    isFocusable = true
                }

                row.addView(
                    label(
                        "%02d".format(index + 1),
                        17f,
                        purple,
                        true
                    ).apply {
                        gravity = Gravity.CENTER
                    },
                    LinearLayout.LayoutParams(dp(43), dp(43))
                )

                val info = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(9), 0, 0, 0)
                }

                info.addView(
                    label(playlist.title, 13f, white, true)
                )

                info.addView(
                    label("Watch course playlist", 10f, muted)
                )

                row.addView(
                    info,
                    LinearLayout.LayoutParams(0, -2, 1f)
                )

                row.addView(
                    label("▶", 19f, purple, true)
                )

                val params =
                    LinearLayout.LayoutParams(-1, -2)

                params.bottomMargin = dp(9)

                results.addView(row, params)

                row.setOnClickListener {
                    openPlaylist(
                        playlist.title,
                        playlist.url
                    )
                }
            }

            if (filtered.isEmpty()) {
                results.addView(
                    label("No courses found.", 13f, muted)
                )
            }
        }

        search.addTextChangedListener(
            object : android.text.TextWatcher {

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
                    populate(s?.toString() ?: "")
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )

        populate("")
    }

    private fun buildVideos() {

        heading(
            "▶ YouTube Playlists",
            "Select a playlist and start watching"
        )

        playlists.forEach { playlist ->

            addCard(
                playlist.title,
                "Open video playlist",
                "🎬"
            ) {
                openPlaylist(
                    playlist.title,
                    playlist.url
                )
            }
        }
    }

    private fun buildTutorials() {

        heading(
            "📚 Interactive Tutorials",
            "Choose a subject to start learning"
        )

        tutorials.forEach { tutorial ->

            addCard(
                tutorial.title,
                "10 learning lessons",
                "💡"
            ) {
                selectedTutorial = tutorial
                showPage("Lesson")
            }
        }
    }

    private fun buildLesson() {

        val tutorial = selectedTutorial ?: return

        heading(
            "📖 ${tutorial.title}",
            "Select a lesson to continue"
        )

        topics.forEachIndexed { index, topic ->

            addCard(
                "Lesson ${index + 1}: $topic",
                "Read, practice and test your knowledge",
                "📝"
            ) {
                openTopic(tutorial, index)
            }
        }

        if (tutorial.url.isNotBlank()) {

            gap(content, 10)

            addCard(
                "Watch Full Course",
                "Open the complete video playlist",
                "▶"
            ) {
                openPlaylist(
                    tutorial.title,
                    tutorial.url
                )
            }
        }
    }

    private fun buildProjects() {

        heading(
            "🚀 Live Projects",
            "Practice with real-world examples"
        )

        addCard(
            "Live Project Tutorials",
            "Watch practical demonstrations",
            "💻"
        ) {
            val project = playlists.first {
                it.title == "Live Projects"
            }

            openPlaylist(
                project.title,
                project.url
            )
        }

        addCard(
            "Interactive Tutorials",
            "Practice programming concepts",
            "📚"
        ) {
            showPage("Tutorials")
        }
    }

    private fun buildAbout() {

        heading(
            "ℹ About CodeWithGG",
            "Learn • Code • Build"
        )

        val about = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(20),
                dp(23),
                dp(20),
                dp(23)
            )

            background = gradient(
                Color.rgb(63, 43, 126),
                Color.rgb(25, 57, 108),
                22
            )
        }

        about.addView(
            label("CodeWithGG 🚀", 26f, white, true)
        )

        gap(about, 12)

        about.addView(
            label(
                "Learn programming through tutorials, practical examples, projects and video lessons.",
                14f,
                white
            )
        )

        content.addView(about)

        gap(content, 20)

        addCard(
            "Explore Courses",
            "21 video learning playlists",
            "🎓"
        ) {
            showPage("Courses")
        }

        addCard(
            "Interactive Learning",
            "28 tutorial categories",
            "📚"
        ) {
            showPage("Tutorials")
        }

        addCard(
            "My Progress",
            "View your learning dashboard",
            "📊"
        ) {
            openProgress()
        }

        addCard(
            "Share CodeWithGG",
            "Share this learning application",
            "📤"
        ) {
            shareApp()
        }
    }

    private fun openTopic(
        tutorial: GGTutorial,
        index: Int
    ) {

        val intent = Intent(
            this,
            LearningActivity::class.java
        )

        intent.putExtra("course_title", tutorial.title)
        intent.putExtra("lesson_topic", topics[index])
        intent.putExtra("lesson_index", index)
        intent.putExtra("lesson_count", topics.size)
        intent.putExtra("youtube_url", tutorial.url)

        startActivity(intent)
    }

    private fun openPlaylist(
        title: String,
        url: String
    ) {

        if (url.isBlank()) {

            Toast.makeText(
                this,
                "Playlist not available yet",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val intent = Intent(
            this,
            VideoPlayerActivity::class.java
        )

        intent.putExtra("playlist_title", title)
        intent.putExtra("playlist_url", url)

        startActivity(intent)
    }

    private fun openProgress() {

        startActivity(
            Intent(
                this,
                ProgressActivity::class.java
            )
        )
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
            Intent.createChooser(
                intent,
                "Share CodeWithGG"
            )
        )
    }

    private fun showMenu() {

        val items = arrayOf(
            "Home",
            "Courses",
            "Tutorials",
            "Videos",
            "Projects",
            "Progress",
            "About"
        )

        AlertDialog.Builder(this)
            .setTitle("CodeWithGG Menu")
            .setItems(items) { _, position ->

                if (items[position] == "Progress") {
                    openProgress()
                } else {
                    showPage(items[position])
                }
            }
            .show()
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {

        if (currentPage == "Lesson") {

            showPage("Tutorials")

        } else if (currentPage != "Home") {

            showPage("Home")

        } else {

            super.onBackPressed()
        }
    }
}
