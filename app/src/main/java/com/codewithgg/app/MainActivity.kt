
package com.codewithgg.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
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

    private val bg = Color.rgb(9, 12, 29)
    private val card = Color.rgb(21, 27, 51)
    private val purple = Color.rgb(143, 92, 255)
    private val blue = Color.rgb(65, 135, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 178, 205)

    private lateinit var content: LinearLayout
    private lateinit var toolbarTitle: TextView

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

    // ALL 21 ORIGINAL PLAYLISTS
    private val playlists = listOf(
        Playlist("Python Programming",
            "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN"),
        Playlist("SQL and Database",
            "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF"),
        Playlist("DevOps",
            "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED"),
        Playlist("SAP ABAP",
            "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP"),
        Playlist("Logical Pattern Programs",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL"),
        Playlist("CRUD Operations",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCR5Wp-M8VIK"),
        Playlist("Software Tester",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf"),
        Playlist("Software Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV"),
        Playlist("Java Tester",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf"),
        Playlist("Java J2SE Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78"),
        Playlist("Java J2EE Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5"),
        Playlist("Data Analyst",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx"),
        Playlist("Data Science",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx"),
        Playlist("Web Development",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX"),
        Playlist("HTML",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-"),
        Playlist("CSS",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV"),
        Playlist("JavaScript",
            "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj"),
        Playlist("React JS",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2"),
        Playlist("Express JS",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF"),
        Playlist("MongoDB",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy"),
        Playlist("Live Projects",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT")
    )

    // ALL 28 ORIGINAL TUTORIAL CATEGORIES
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

        createApplicationLayout()
        showPage("Home")
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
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

    private fun rounded(
        color: Int,
        radius: Int = 16
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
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
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun createApplicationLayout() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(10))
            setBackgroundColor(Color.rgb(17, 21, 43))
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
            LinearLayout.LayoutParams(dp(42), dp(42))
        )

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        brand.addView(makeText("CodeWithGG", 19f, white, true))
        brand.addView(makeText("LEARN • CODE • BUILD", 9f, purple, true))

        toolbar.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val menu = makeText("☰", 25f, white, true)
        menu.gravity = Gravity.CENTER
        menu.setOnClickListener { showMenu() }

        toolbar.addView(
            menu,
            LinearLayout.LayoutParams(dp(42), dp(42))
        )

        root.addView(
            toolbar,
            LinearLayout.LayoutParams(-1, dp(65))
        )

        val scroll = ScrollView(this).apply {
            isFillViewport = true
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

        // BOTTOM NAVIGATION - NOW INCLUDING MY PROGRESS
        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(8), dp(3), dp(8))
            setBackgroundColor(Color.rgb(17, 21, 43))
        }

        val navItems = listOf(
            "⌂\nHome",
            "▣\nCourses",
            "▤\nTutorials",
            "▶\nVideos",
            "◴\nProgress",
            "●\nAbout"
        )

        navItems.forEach { item ->

            val label = item.substringAfter("\n")

            val navButton = makeText(
                item,
                10f,
                if (label == currentPage) purple else muted,
                true
            )

            navButton.gravity = Gravity.CENTER
            navButton.setPadding(dp(2), dp(5), dp(2), dp(5))

            navigation.addView(
                navButton,
                LinearLayout.LayoutParams(0, dp(55), 1f)
            )

            navButton.setOnClickListener {
                when (label) {
                    "Home" -> showPage("Home")
                    "Courses" -> showPage("Courses")
                    "Tutorials" -> showPage("Tutorials")
                    "Videos" -> showPage("Videos")
                    "Progress" -> openProgressDashboard()
                    "About" -> showPage("About")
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
            "Home" -> buildHomePage()
            "Courses" -> buildCoursesPage()
            "Tutorials" -> buildTutorialsPage()
            "Videos" -> buildYouTubePage()
            "Projects" -> buildProjectsPage()
            "About" -> buildAboutPage()
            "Lesson" -> buildLessonPage()
            else -> buildHomePage()
        }
    }

    private fun addGap(height: Int) {
        content.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun addHeading(value: String) {
        content.addView(makeText(value, 20f, white, true))
        addGap(12)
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
            setPadding(dp(15), dp(16), dp(15), dp(16))
            background = rounded(card, 17)
            isClickable = true
            isFocusable = true
        }

        val icon = makeText(emoji, 27f, purple, true)
        icon.gravity = Gravity.CENTER

        box.addView(
            icon,
            LinearLayout.LayoutParams(dp(48), dp(48))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        details.addView(makeText(title, 15f, white, true))
        details.addView(makeText(subtitle, 12f, muted))

        box.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        box.addView(makeText("›", 28f, purple, true))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.setMargins(0, 0, 0, dp(11))

        content.addView(box, params)

        box.setOnClickListener { onClick() }
    }

    private fun buildHomePage() {

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            background = gradient(
                Color.rgb(70, 40, 145),
                Color.rgb(25, 75, 145),
                22
            )
        }

        hero.addView(makeText("WELCOME TO", 12f, white, true))
        addGapInside(hero, 8)
        hero.addView(makeText("CodeWithGG 🚀", 28f, white, true))
        addGapInside(hero, 10)

        hero.addView(
            makeText(
                "Learn Programming. Build Projects. Grow Your Career.",
                14f,
                white
            )
        )

        addGapInside(hero, 18)

        val explore = makeText("EXPLORE COURSES  →", 13f, white, true)
        explore.setPadding(dp(13), dp(11), dp(13), dp(11))
        explore.background = rounded(Color.rgb(105, 75, 190), 12)

        hero.addView(explore)
        explore.setOnClickListener { showPage("Courses") }

        content.addView(hero)

        addGap(25)
        addHeading("✨ Explore Learning")

        addCard(
            "Programming Courses",
            "Explore all programming playlists",
            "💻"
        ) {
            showPage("Courses")
        }

        addCard(
            "Interactive Tutorials",
            "Learn concepts with examples and quizzes",
            "📚"
        ) {
            showPage("Tutorials")
        }

        addCard(
            "YouTube Learning",
            "Watch all CodeWithGG playlists",
            "▶"
        ) {
            showPage("Videos")
        }

        addCard(
            "Live Projects",
            "Explore practical development projects",
            "🚀"
        ) {
            showPage("Projects")
        }

        // NEW MY PROGRESS HOME CARD
        addCard(
            "My Learning Progress",
            "Track completed lessons and saved lessons",
            "📊"
        ) {
            openProgressDashboard()
        }

        addGap(15)

        content.addView(
            makeText(
                "21 Learning Playlists • 28 Tutorial Categories",
                13f,
                purple,
                true
            )
        )
    }

    private fun addGapInside(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun buildCoursesPage() {

        addHeading("🎓 All Courses")

        content.addView(
            makeText(
                "Explore programming, database, testing, analytics and development courses.",
                13f,
                muted
            )
        )

        addGap(18)

        playlists.forEachIndexed { index, playlist ->

            addCard(
                playlist.title,
                "Watch course playlist • ${index + 1}",
                "▶"
            ) {
                openPlaylistInApp(playlist.title, playlist.url)
            }
        }
    }

    private fun buildYouTubePage() {

        addHeading("▶ YouTube Playlists")

        content.addView(
            makeText(
                "Select a playlist to start learning.",
                13f,
                muted
            )
        )

        addGap(15)

        playlists.forEach { playlist ->

            addCard(
                playlist.title,
                "Open video playlist",
                "🎬"
            ) {
                openPlaylistInApp(playlist.title, playlist.url)
            }
        }
    }

    private fun buildTutorialsPage() {

        addHeading("📚 Interactive Tutorials")

        content.addView(
            makeText(
                "Choose a subject and start learning step by step.",
                13f,
                muted
            )
        )

        addGap(16)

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

    private fun buildLessonPage() {

        val tutorial = selectedTutorial ?: return

        addHeading("📖 ${tutorial.title}")

        content.addView(
            makeText(
                "Select a lesson to open the interactive learning screen.",
                13f,
                muted
            )
        )

        addGap(15)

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
            addGap(15)

            addCard(
                "Watch Full Course",
                "Open the YouTube playlist",
                "▶"
            ) {
                openPlaylistInApp(
                    tutorial.title,
                    tutorial.youtubeUrl
                )
            }
        }
    }

    private fun buildProjectsPage() {

        addHeading("🚀 Live Projects")

        addCard(
            "Live Project Tutorials",
            "Watch practical project demonstrations",
            "💻"
        ) {
            val project = playlists.first {
                it.title == "Live Projects"
            }

            openPlaylistInApp(project.title, project.url)
        }

        addCard(
            "Interactive Tutorials",
            "Practice programming concepts",
            "📚"
        ) {
            showPage("Tutorials")
        }
    }

    private fun buildAboutPage() {

        addHeading("ℹ About CodeWithGG")

        val about = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = gradient(
                Color.rgb(48, 37, 100),
                Color.rgb(25, 48, 88),
                20
            )
        }

        about.addView(makeText("CodeWithGG 🚀", 25f, white, true))
        addGapInside(about, 12)

        about.addView(
            makeText(
                "Learn programming through tutorials, practical examples, projects and video lessons.",
                14f,
                white
            )
        )

        content.addView(about)

        addGap(20)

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
            "My Learning Progress",
            "View your learning dashboard",
            "📊"
        ) {
            openProgressDashboard()
        }

        addCard(
            "Share CodeWithGG",
            "Share this learning application",
            "📤"
        ) {
            shareApp()
        }
    }

    // OPEN PROGRESS DASHBOARD
    private fun openProgressDashboard() {
        try {
            val intent = Intent(
                this,
                ProgressActivity::class.java
            )
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open Progress Dashboard",
                Toast.LENGTH_SHORT
            ).show()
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

        val intent = Intent(
            this,
            VideoPlayerActivity::class.java
        )

        intent.putExtra("playlist_title", title)
        intent.putExtra("playlist_url", url)

        startActivity(intent)
    }

    private fun openLink(url: String) {

        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
            )

            startActivity(intent)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open link",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun shareApp() {

        val shareIntent = Intent(
            Intent.ACTION_SEND
        )

        shareIntent.type = "text/plain"

        shareIntent.putExtra(
            Intent.EXTRA_TEXT,
            "Learn Programming with CodeWithGG!"
        )

        startActivity(
            Intent.createChooser(
                shareIntent,
                "Share CodeWithGG"
            )
        )
    }

    // HAMBURGER MENU - INCLUDING MY PROGRESS
    private fun showMenu() {

        val menuItems = arrayOf(
            "Home",
            "Courses",
            "Tutorials",
            "Videos",
            "My Progress",
            "Projects",
            "About"
        )

        android.app.AlertDialog.Builder(this)
            .setTitle("CodeWithGG Menu")
            .setItems(menuItems) { _, position ->

                when (menuItems[position]) {
                    "My Progress" -> openProgressDashboard()
                    else -> showPage(menuItems[position])
                }
            }
            .show()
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
