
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
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

data class Playlist(
    val title: String,
    val url: String
)

data class Tutorial(
    val title: String,
    val topics: List<String>,
    val youtubeUrl: String
)

class MainActivity : Activity() {

    private val bg = Color.rgb(9, 11, 27)
    private val card = Color.rgb(25, 29, 55)
    private val purple = Color.rgb(153, 102, 255)
    private val blue = Color.rgb(66, 139, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 179, 205)

    private lateinit var content: LinearLayout

    private var currentPage = "Home"
    private var selectedTutorial: Tutorial? = null

    private val commonTopics = listOf(
        "Introduction",
        "Basic Concepts",
        "Syntax and Variables",
        "Data Types",
        "Operators",
        "Conditional Statements",
        "Loops",
        "Functions",
        "Practical Examples",
        "Mini Project"
    )

    private val playlists = listOf(
        Playlist("Python Programming", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN"),
        Playlist("SQL and Database", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF"),
        Playlist("DevOps", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED"),
        Playlist("SAP ABAP", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP"),
        Playlist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL"),
        Playlist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCR5Wp-M8VIK"),
        Playlist("Software Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf"),
        Playlist("Software Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV"),
        Playlist("Java Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf"),
        Playlist("Java J2SE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78"),
        Playlist("Java J2EE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5"),
        Playlist("Data Analyst", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx"),
        Playlist("Data Science", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx"),
        Playlist("Web Development", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX"),
        Playlist("HTML", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-"),
        Playlist("CSS", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV"),
        Playlist("JavaScript", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj"),
        Playlist("React JS", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2"),
        Playlist("Express JS", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF"),
        Playlist("MongoDB", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy"),
        Playlist("Live Projects", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT")
    )

    private val tutorials = listOf(
        Tutorial("Python Programming", commonTopics, playlists[0].url),
        Tutorial("SQL and Database", commonTopics, playlists[1].url),
        Tutorial("DevOps", commonTopics, playlists[2].url),
        Tutorial("SAP ABAP", commonTopics, playlists[3].url),
        Tutorial("Logical Pattern Programs", commonTopics, playlists[4].url),
        Tutorial("CRUD Operations", commonTopics, playlists[5].url),
        Tutorial("Software Tester", commonTopics, playlists[6].url),
        Tutorial("Software Developer", commonTopics, playlists[7].url),
        Tutorial("Java Tester", commonTopics, playlists[8].url),
        Tutorial("Java J2SE Developer", commonTopics, playlists[9].url),
        Tutorial("Java J2EE Developer", commonTopics, playlists[10].url),
        Tutorial("Data Analyst", commonTopics, playlists[11].url),
        Tutorial("Data Science", commonTopics, playlists[12].url),
        Tutorial("Web Development", commonTopics, playlists[13].url),
        Tutorial("HTML", commonTopics, playlists[14].url),
        Tutorial("CSS", commonTopics, playlists[15].url),
        Tutorial("JavaScript", commonTopics, playlists[16].url),
        Tutorial("React JS", commonTopics, playlists[17].url),
        Tutorial("Express JS", commonTopics, playlists[18].url),
        Tutorial("MongoDB", commonTopics, playlists[19].url),
        Tutorial("Live Projects", commonTopics, playlists[20].url),
        Tutorial("Excel", commonTopics, ""),
        Tutorial("Power BI", commonTopics, ""),
        Tutorial("Machine Learning", commonTopics, ""),
        Tutorial("Deep Learning", commonTopics, ""),
        Tutorial("C Programming", commonTopics, ""),
        Tutorial("C++ Programming", commonTopics, ""),
        Tutorial("Kotlin Android", commonTopics, "")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        createLayout()
        showPage("Home")
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun gradient(
        first: Int,
        second: Int,
        radius: Int = 20
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(first, second)
        ).apply {
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun rounded(
        color: Int,
        radius: Int = 18
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.rgb(48, 55, 91))
        }
    }

    private fun makeText(
        value: String,
        size: Float = 14f,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
        }
    }

    private fun addGap(
        parent: LinearLayout,
        height: Int
    ) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun animateView(view: View) {
        val animation = AlphaAnimation(0.2f, 1.0f)
        animation.duration = 350
        view.startAnimation(animation)
    }

    private fun createLayout() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(9), dp(16), dp(9))
            background = gradient(
                Color.rgb(20, 23, 49),
                Color.rgb(15, 19, 39),
                0
            )
        }

        val logo = ImageView(this).apply {
            val logoId = resources.getIdentifier(
                "codewithgg_logo",
                "drawable",
                packageName
            )

            if (logoId != 0) {
                setImageResource(logoId)
            } else {
                visibility = View.GONE
            }

            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        toolbar.addView(
            logo,
            LinearLayout.LayoutParams(dp(43), dp(43))
        )

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        brand.addView(
            makeText("CodeWithGG", 20f, white, true)
        )

        brand.addView(
            makeText("LEARN • CODE • BUILD", 9f, purple, true)
        )

        toolbar.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val menu = makeText("☰", 26f, white, true).apply {
            gravity = Gravity.CENTER
            setOnClickListener { showMenu() }
        }

        toolbar.addView(
            menu,
            LinearLayout.LayoutParams(dp(44), dp(44))
        )

        root.addView(
            toolbar,
            LinearLayout.LayoutParams(-1, dp(66))
        )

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

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(7), dp(3), dp(7))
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

            val symbol = item.first
            val label = item.second

            val navItem = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                setPadding(dp(2), dp(4), dp(2), dp(4))
            }

            val iconColor =
                if (label == currentPage) purple else muted

            navItem.addView(
                makeText(symbol, 20f, iconColor, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            navItem.addView(
                makeText(label, 9f, iconColor, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            navigation.addView(
                navItem,
                LinearLayout.LayoutParams(0, dp(53), 1f)
            )

            navItem.setOnClickListener {
                if (label == "Progress") {
                    openProgress()
                } else {
                    showPage(label)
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

    private fun addHeading(
        title: String,
        subtitle: String = ""
    ) {
        content.addView(
            makeText(title, 21f, white, true)
        )

        if (subtitle.isNotBlank()) {
            addGap(content, 5)
            content.addView(
                makeText(subtitle, 12f, muted)
            )
        }

        addGap(content, 15)
    }

    private fun addCard(
        title: String,
        subtitle: String,
        emoji: String,
        onClick: () -> Unit
    ) {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(14), dp(13), dp(14))
            background = rounded(card)
            isClickable = true
            isFocusable = true
            elevation = dp(3).toFloat()
        }

        val iconBox = TextView(this).apply {
            text = emoji
            textSize = 25f
            gravity = Gravity.CENTER
            background = gradient(
                Color.rgb(76, 52, 143),
                Color.rgb(34, 69, 133),
                15
            )
        }

        box.addView(
            iconBox,
            LinearLayout.LayoutParams(dp(51), dp(51))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(5), 0)
        }

        details.addView(
            makeText(title, 14f, white, true)
        )

        addGap(details, 4)

        details.addView(
            makeText(subtitle, 11f, muted)
        )

        box.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        box.addView(
            makeText("›", 29f, purple, true)
        )

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(11)

        content.addView(box, params)

        animateView(box)

        box.setOnClickListener {
            onClick()
        }
    }

    private fun buildHome() {

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(21), dp(23), dp(21), dp(23))
            background = gradient(
                Color.rgb(91, 49, 174),
                Color.rgb(31, 81, 160),
                24
            )
            elevation = dp(5).toFloat()
        }

        hero.addView(
            makeText(
                "YOUR PROGRAMMING JOURNEY STARTS HERE",
                10f,
                white,
                true
            )
        )

        addGap(hero, 10)

        hero.addView(
            makeText("CodeWithGG 🚀", 29f, white, true)
        )

        addGap(hero, 9)

        hero.addView(
            makeText(
                "Learn Programming. Build Projects. Grow Your Career.",
                13f,
                white
            )
        )

        addGap(hero, 18)

        val explore = makeText(
            "EXPLORE COURSES   →",
            12f,
            white,
            true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = rounded(Color.rgb(111, 78, 193), 13)
            isClickable = true
        }

        hero.addView(explore)

        explore.setOnClickListener {
            showPage("Courses")
        }

        content.addView(hero)
        animateView(hero)

        addGap(content, 22)

        addHeading(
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
            "Learn concepts with quizzes",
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

        addGap(content, 10)

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        stats.addView(
            createStatCard("21", "PLAYLISTS"),
            LinearLayout.LayoutParams(0, dp(85), 1f)
        )

        stats.addView(
            View(this),
            LinearLayout.LayoutParams(dp(9), 1)
        )

        stats.addView(
            createStatCard("28", "TUTORIALS"),
            LinearLayout.LayoutParams(0, dp(85), 1f)
        )

        stats.addView(
            View(this),
            LinearLayout.LayoutParams(dp(9), 1)
        )

        stats.addView(
            createStatCard("∞", "LEARNING"),
            LinearLayout.LayoutParams(0, dp(85), 1f)
        )

        content.addView(stats)
    }

    private fun createStatCard(
        number: String,
        label: String
    ): View {

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(card, 15)

            addView(
                makeText(number, 22f, purple, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            addView(
                makeText(label, 9f, muted, true).apply {
                    gravity = Gravity.CENTER
                }
            )
        }
    }

    private fun buildCourses() {

        addHeading(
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
            background = rounded(card)
        }

        content.addView(search)
        addGap(content, 15)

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
                    background = rounded(card)
                    isClickable = true
                }

                row.addView(
                    makeText(
                        String.format("%02d", index + 1),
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
                    makeText(playlist.title, 13f, white, true)
                )

                info.addView(
                    makeText("Watch course playlist", 10f, muted)
                )

                row.addView(
                    info,
                    LinearLayout.LayoutParams(0, -2, 1f)
                )

                row.addView(
                    makeText("▶", 19f, purple, true)
                )

                val params = LinearLayout.LayoutParams(-1, -2)
                params.bottomMargin = dp(9)

                results.addView(row, params)

                row.setOnClickListener {
                    openPlaylistInApp(
                        playlist.title,
                        playlist.url
                    )
                }
            }

            if (filtered.isEmpty()) {
                results.addView(
                    makeText("No courses found.", 13f, muted)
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

        addHeading(
            "▶ YouTube Playlists",
            "Select a playlist and start watching"
        )

        playlists.forEach { playlist ->
            addCard(
                playlist.title,
                "Open video playlist",
                "🎬"
            ) {
                openPlaylistInApp(
                    playlist.title,
                    playlist.url
                )
            }
        }
    }

    private fun buildTutorials() {

        addHeading(
            "📚 Interactive Tutorials",
            "Choose a subject to start learning"
        )

        tutorials.forEach { tutorial ->

            addCard(
                tutorial.title,
                "${tutorial.topics.size} learning lessons",
                "💡"
            ) {
                selectedTutorial = tutorial
                showPage("Lesson")
            }
        }
    }

    private fun buildLesson() {

        val tutorial = selectedTutorial ?: return

        addHeading(
            "📖 ${tutorial.title}",
            "Select a lesson to continue"
        )

        tutorial.topics.forEachIndexed { index, topic ->

            addCard(
                "Lesson ${index + 1}: $topic",
                "Read, practice and test your knowledge",
                "📝"
            ) {
                openTopic(tutorial, index)
            }
        }

        if (tutorial.youtubeUrl.isNotBlank()) {

            addGap(content, 10)

            addCard(
                "Watch Full Course",
                "Open the complete video playlist",
                "▶"
            ) {
                openPlaylistInApp(
                    tutorial.title,
                    tutorial.youtubeUrl
                )
            }
        }
    }

    private fun buildProjects() {

        addHeading(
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

            openPlaylistInApp(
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

        addHeading(
            "ℹ About CodeWithGG",
            "Learn • Code • Build"
        )

        val about = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(23), dp(20), dp(23))
            background = gradient(
                Color.rgb(63, 43, 126),
                Color.rgb(25, 57, 108),
                22
            )
        }

        about.addView(
            makeText("CodeWithGG 🚀", 26f, white, true)
        )

        addGap(about, 12)

        about.addView(
            makeText(
                "Learn programming through tutorials, practical examples, projects and video lessons.",
                14f,
                white
            )
        )

        content.addView(about)

        addGap(content, 20)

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
        tutorial: Tutorial,
        index: Int
    ) {

        val intent = Intent(
            this,
            LearningActivity::class.java
        )

        intent.putExtra("course_title", tutorial.title)
        intent.putExtra("lesson_topic", tutorial.topics[index])
        intent.putExtra("lesson_index", index)
        intent.putExtra("lesson_count", tutorial.topics.size)
        intent.putExtra("youtube_url", tutorial.youtubeUrl)

        startActivity(intent)
    }

    private fun openPlaylistInApp(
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
