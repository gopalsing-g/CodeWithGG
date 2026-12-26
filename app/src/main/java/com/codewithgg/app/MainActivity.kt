package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.*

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

    private val bg = Color.rgb(10, 12, 18)
    private val cardColor = Color.rgb(27, 31, 42)
    private val chipColor = Color.rgb(39, 45, 59)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 174, 190)
    private val accent = Color.rgb(0, 205, 230)
    private val red = Color.rgb(239, 38, 45)
    private val green = Color.rgb(38, 190, 130)

    private lateinit var content: LinearLayout
    private lateinit var bottom: LinearLayout
    private lateinit var courseListContainer: LinearLayout

    private var currentPage = "Home"
    private var selectedCategory = "All"
    private var searchQuery = ""

    private val prefs by lazy {
        getSharedPreferences("codewithgg_data", MODE_PRIVATE)
    }

    private val playlists = listOf(
        GGPlaylist("Python Programming", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN", "Python", "🐍", "Learn Python programming from the basics."),
        GGPlaylist("SQL and Database", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF", "SQL", "🗄️", "Learn SQL queries and database concepts."),
        GGPlaylist("DevOps", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED", "DevOps", "⚙️", "Explore DevOps tools and workflows."),
        GGPlaylist("SAP ABAP", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP", "Other", "💼", "Learn SAP ABAP development."),
        GGPlaylist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL", "Python", "🧩", "Improve programming logic."),
        GGPlaylist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK", "SQL", "🔄", "Understand CRUD operations."),
        GGPlaylist("Software Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Other", "🧪", "Explore software testing."),
        GGPlaylist("Software Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV", "Other", "💻", "Build software development skills."),
        GGPlaylist("Java Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Java", "☕", "Explore Java testing concepts."),
        GGPlaylist("Java J2SE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78", "Java", "☕", "Learn Java Standard Edition."),
        GGPlaylist("Java J2EE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5", "Java", "🚀", "Learn enterprise Java development."),
        GGPlaylist("Data Analyst", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "📊", "Learn data analysis."),
        GGPlaylist("Data Science", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "🤖", "Explore machine learning."),
        GGPlaylist("Web Development", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX", "Web", "🌐", "Build modern websites."),
        GGPlaylist("HTML", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-", "Web", "🧱", "Learn HTML structure."),
        GGPlaylist("CSS", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV", "Web", "🎨", "Create beautiful web designs."),
        GGPlaylist("JavaScript", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj", "Web", "✨", "Learn JavaScript."),
        GGPlaylist("React JS", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2", "Web", "⚛️", "Build React interfaces."),
        GGPlaylist("Express JS", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF", "Web", "🚂", "Build backend applications."),
        GGPlaylist("MongoDB", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy", "SQL", "🍃", "Learn MongoDB and NoSQL."),
        GGPlaylist("Live Projects", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT", "Projects", "🔥", "Explore practical projects.")
    )

    private data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val answer: Int
    )

    private val quizQuestions = listOf(
        QuizQuestion(
            "Which keyword is used to define a function in Python?",
            listOf("function", "def", "fun", "define"),
            1
        ),
        QuizQuestion(
            "Which SQL command retrieves data?",
            listOf("INSERT", "UPDATE", "SELECT", "DELETE"),
            2
        ),
        QuizQuestion(
            "Which language is used to style web pages?",
            listOf("HTML", "CSS", "SQL", "Python"),
            1
        ),
        QuizQuestion(
            "Which symbol starts a comment in Python?",
            listOf("//", "/*", "#", "<!--"),
            2
        ),
        QuizQuestion(
            "What does HTML stand for?",
            listOf(
                "HyperText Markup Language",
                "HighText Machine Language",
                "Hyper Transfer Main Link",
                "Home Tool Markup Language"
            ),
            0
        )
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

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

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(content)
        }

        bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(7), dp(8), dp(7))
            setBackgroundColor(Color.rgb(13, 17, 28))
        }

        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottom, LinearLayout.LayoutParams(-1, dp(82)))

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
            "Courses" -> coursesPage()
            "Leaderboard" -> leaderboardPage()
            "Certificates" -> certificatesPage()
            "Practice" -> practicePage()
            "Notifications" -> notificationsPage()
        }

        updateBottom()
    }

    // ----------------------------------------------------
    // PREMIUM HEADER
    // ----------------------------------------------------

    private fun addTopBar() {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(17), dp(17), dp(17), dp(17))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(5, 24, 48), Color.rgb(24, 8, 52))
            )
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "CodeWithGG logo"
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(58), dp(58)))

        val brandColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        brandColumn.addView(makeText("CodeWithGG", 25f, white, true))
        brandColumn.addView(makeText("LEARN  •  PRACTICE  •  BUILD", 10f, muted, true))

        header.addView(brandColumn, LinearLayout.LayoutParams(0, -2, 1f))

        val search = makeText("⌕", 32f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(9), dp(4), dp(9), dp(4))
            setOnClickListener { showPage("Courses") }
        }
        header.addView(search)

        val profile = makeText("●", 24f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(4), dp(3), dp(4))
            setOnClickListener { showPage("You") }
        }
        header.addView(profile)

        content.addView(header)
    }

    // ----------------------------------------------------
    // HOME DASHBOARD
    // ----------------------------------------------------

    private fun homePage() {
        addTopBar()
        addWelcomeBanner()
        addSearchBox()
        addCategoryChips()

        addSectionAction(
            "Daily Coding Challenge",
            "Test your programming knowledge",
            "🧠"
        ) { showDailyChallenge() }

        addSectionAction(
            "Quiz & Practice",
            "Take a quiz and earn points",
            "🎯"
        ) { showPage("Practice") }

        addSectionAction(
            "Leaderboard",
            "See the learning points board",
            "🏆"
        ) { showPage("Leaderboard") }

        addSectionAction(
            "My Certificates",
            "View your completed courses",
            "🎓"
        ) { showPage("Certificates") }

        addSectionAction(
            "Notifications",
            "Learning updates and reminders",
            "🔔"
        ) { showPage("Notifications") }

        courseListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(courseListContainer)
        refreshCourseList()

        addBottomSpace()
    }

    private fun addWelcomeBanner() {
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(19), dp(20), dp(19), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(10, 74, 125),
                    Color.rgb(40, 36, 112),
                    Color.rgb(65, 24, 95)
                )
            ).apply {
                cornerRadius = dp(20).toFloat()
            }
        }

        banner.addView(makeText("WELCOME TO CODEWITHGG 👋", 11f, Color.rgb(190, 225, 255), true))

        banner.addView(
            makeText("Level up your skills.", 25f, white, true),
            margins(-1, -2, 0, 7, 0, 4)
        )

        banner.addView(
            makeText(
                "Learn programming, practice daily and build real projects.",
                13f,
                Color.rgb(220, 230, 250),
                false
            )
        )

        val explore = actionButton("Explore Courses  →", accent) {
            showPage("Courses")
        }
        banner.addView(explore, margins(-1, dp(46), 0, 16, 0, 0))

        content.addView(banner, margins(-1, -2, 14, 14, 14, 12))
    }

    private fun addSectionAction(
        title: String,
        subtitle: String,
        emoji: String,
        action: () -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = rounded(cardColor, 15)
            setOnClickListener { action() }
        }

        row.addView(
            makeText(emoji, 27f, white, true),
            LinearLayout.LayoutParams(dp(48), dp(48))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }
        details.addView(makeText(title, 14f, white, true))
        details.addView(makeText(subtitle, 11f, muted, false))

        row.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(makeText("›", 27f, accent, true))

        content.addView(row, margins(-1, -2, 14, 4, 14, 5))
    }

    private fun addSearchBox() {
        val input = EditText(this).apply {
            hint = "Search courses and tutorials"
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(16), dp(11), dp(16), dp(11))
            background = rounded(chipColor, 25)
            setText(searchQuery)
        }

        content.addView(input, margins(-1, dp(48), 14, 4, 14, 10))

        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString().orEmpty()
                if (currentPage == "Home" && ::courseListContainer.isInitialized) {
                    refreshCourseList()
                }
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun addCategoryChips() {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(4), dp(12), dp(12))
        }

        val categories = listOf(
            "All", "Python", "Java", "SQL", "Web",
            "Data Science", "DevOps", "Projects", "Other"
        )

        categories.forEach { category ->
            val chip = TextView(this).apply {
                text = category
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(9), dp(16), dp(9))
                setTextColor(if (selectedCategory == category) Color.BLACK else white)
                background = rounded(
                    if (selectedCategory == category) white else chipColor,
                    24
                )
                setOnClickListener {
                    selectedCategory = category
                    showPage("Home")
                }
            }

            row.addView(
                chip,
                LinearLayout.LayoutParams(-2, dp(40)).apply {
                    marginEnd = dp(8)
                }
            )
        }

        horizontal.addView(row)
        content.addView(horizontal)
    }

    private fun filteredCourses(): List<GGPlaylist> {
        return playlists.filter { item ->
            val categoryMatches =
                selectedCategory == "All" || item.category == selectedCategory

            val searchMatches =
                item.title.contains(searchQuery, true) ||
                item.description.contains(searchQuery, true) ||
                item.category.contains(searchQuery, true)

            categoryMatches && searchMatches
        }
    }

    private fun refreshCourseList() {
        courseListContainer.removeAllViews()
        val results = filteredCourses()

        if (results.isEmpty()) {
            courseListContainer.addView(
                makeText("No courses found. Try another search.", 14f, muted, false),
                margins(-1, -2, 16, 20, 16, 20)
            )
            return
        }

        if (searchQuery.isBlank()) {
            sectionTitleInto(courseListContainer, "Recommended for you")
            results.take(5).forEach { addCourseCard(it, courseListContainer) }

            sectionTitleInto(courseListContainer, "Latest Tutorials")
            results.drop(5).forEach { addCourseCard(it, courseListContainer) }
        } else {
            sectionTitleInto(courseListContainer, "Search results")
            results.forEach { addCourseCard(it, courseListContainer) }
        }
    }

    // ----------------------------------------------------
    // COURSE THUMBNAILS
    // ----------------------------------------------------

    private fun thumbnailRes(item: GGPlaylist): Int {
        return when (item.title) {
            "Python Programming" -> R.drawable.thumb_python_programming
            "SQL and Database" -> R.drawable.thumb_sql_and_database
            "DevOps" -> R.drawable.thumb_devops
            "SAP ABAP" -> R.drawable.thumb_sap_abap
            "Logical Pattern Programs" -> R.drawable.thumb_logical_pattern_programs
            "CRUD Operations" -> R.drawable.thumb_crud_operations
            "Software Tester" -> R.drawable.thumb_software_tester
            "Software Developer" -> R.drawable.thumb_software_developer
            "Java Tester" -> R.drawable.thumb_java_tester
            "Java J2SE Developer" -> R.drawable.thumb_java_j2se_developer
            "Java J2EE Developer" -> R.drawable.thumb_java_j2ee_developer
            "Data Analyst" -> R.drawable.thumb_data_analyst
            "Data Science" -> R.drawable.thumb_data_science
            "Web Development" -> R.drawable.thumb_web_development
            "HTML" -> R.drawable.thumb_html
            "CSS" -> R.drawable.thumb_css
            "JavaScript" -> R.drawable.thumb_javascript
            "React JS" -> R.drawable.thumb_react_js
            "Express JS" -> R.drawable.thumb_express_js
            "MongoDB" -> R.drawable.thumb_mongodb
            "Live Projects" -> R.drawable.thumb_live_projects
            else -> R.drawable.thumb_python_programming
        }
    }

    private fun addCourseCard(item: GGPlaylist, target: LinearLayout = content) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(13))
        }

        val screenWidthDp =
            (resources.displayMetrics.widthPixels / resources.displayMetrics.density).toInt()

        val thumbnailHeight = ((screenWidthDp - 24) * 9f / 16f).toInt()

        val thumbnail = FrameLayout(this).apply {
            background = rounded(cardColor, 13)
            clipToOutline = true
            isClickable = true
            setOnClickListener { openCourse(item) }
        }

        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(thumbnailRes(item))
            contentDescription = "${item.title} course thumbnail"
        }
        thumbnail.addView(image, FrameLayout.LayoutParams(-1, -1))

        val shade = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.BOTTOM_TOP,
                intArrayOf(Color.argb(170, 0, 0, 0), Color.TRANSPARENT)
            )
        }
        thumbnail.addView(shade, FrameLayout.LayoutParams(-1, -1))

        val courseLabel = TextView(this).apply {
            text = item.title
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(dp(12), dp(7), dp(12), dp(7))
            background = rounded(Color.argb(175, 0, 0, 0), 8)
        }

        val labelParams = FrameLayout.LayoutParams(
            -2, -2, Gravity.BOTTOM or Gravity.START
        ).apply {
            setMargins(dp(10), 0, dp(10), dp(10))
        }
        thumbnail.addView(courseLabel, labelParams)

        val play = TextView(this).apply {
            text = "▶"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.BLACK)
            background = rounded(Color.WHITE, 30)
            elevation = dp(5).toFloat()
        }
        thumbnail.addView(
            play,
            FrameLayout.LayoutParams(dp(46), dp(46), Gravity.CENTER)
        )

        card.addView(
            thumbnail,
            LinearLayout.LayoutParams(-1, dp(thumbnailHeight)).apply {
                setMargins(dp(12), dp(5), dp(12), 0)
            }
        )

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(9), dp(14), dp(2))
        }

        val logo = TextView(this).apply {
            text = "GG"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(Color.rgb(36, 91, 160), 30)
        }
        info.addView(logo, LinearLayout.LayoutParams(dp(38), dp(38)))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(5), 0)
        }

        details.addView(makeText(item.title, 14f, white, true))
        details.addView(makeText("CodeWithGG  •  ${item.category}", 11f, muted, false))

        info.addView(details, LinearLayout.LayoutParams(0, -2, 1f))

        val bookmark = TextView(this).apply {
            text = if (isSaved(item)) "★" else "☆"
            textSize = 24f
            setTextColor(if (isSaved(item)) Color.YELLOW else muted)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(5), dp(4), dp(5))
            setOnClickListener {
                toggleSave(item)
                showPage(currentPage)
            }
        }
        info.addView(bookmark)
        card.addView(info)

        val progress = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(7), dp(14), 0)
        }

        val completed = isCompleted(item)
        val progressLabel = if (completed) "Course marked complete" else {
            if (startedIds().contains(item.playlistId)) "Started • Mark lessons complete below" else "Not started"
        }

        progress.addView(
            makeText(progressLabel, 10f, if (completed) green else muted, true)
        )

        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = if (completed) 100 else 0
            progressTintList = android.content.res.ColorStateList.valueOf(green)
            progressBackgroundTintList =
                android.content.res.ColorStateList.valueOf(chipColor)
        }

        progress.addView(
            bar,
            LinearLayout.LayoutParams(-1, dp(5)).apply {
                topMargin = dp(5)
            }
        )

        val completeButton = TextView(this).apply {
            text = if (completed) "✓ Completed" else "Mark course complete"
            textSize = 11f
            setTextColor(if (completed) green else accent)
            setPadding(0, dp(7), 0, dp(2))
            setOnClickListener {
                if (completed) {
                    Toast.makeText(this@MainActivity, "Already completed", Toast.LENGTH_SHORT).show()
                } else {
                    markCompleted(item)
                    Toast.makeText(this@MainActivity, "Course completed! 🎉", Toast.LENGTH_SHORT).show()
                    showPage(currentPage)
                }
            }
        }
        progress.addView(completeButton)
        card.addView(progress)

        target.addView(card)
    }

    // ----------------------------------------------------
    // COURSES PAGE
    // ----------------------------------------------------

    private fun coursesPage() {
        addTopBar()
        sectionTitle("Explore all courses")
        playlists.forEach { addCourseCard(it) }
        addBottomSpace()
    }

    // ----------------------------------------------------
    // SHORTS PAGE
    // ----------------------------------------------------

    private fun shortsPage() {
        addTopBar()
        sectionTitle("Quick Learning")

        playlists.forEach { item ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = rounded(cardColor, 14)
                setOnClickListener { openCourse(item) }
            }

            val icon = TextView(this).apply {
                text = item.emoji
                textSize = 29f
                gravity = Gravity.CENTER
                background = rounded(chipColor, 12)
            }
            card.addView(icon, LinearLayout.LayoutParams(dp(60), dp(60)))

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, dp(5), 0)
            }

            details.addView(makeText(item.title, 15f, white, true))
            details.addView(makeText(item.description, 11f, muted, false))
            details.addView(makeText("Open tutorial  →", 12f, accent, true))

            card.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
            content.addView(card, margins(-1, -2, 12, 5, 12, 10))
        }

        addBottomSpace()
    }

    // ----------------------------------------------------
    // MY LEARNING PAGE
    // ----------------------------------------------------

    private fun learningPage() {
        addTopBar()
        sectionTitle("My Learning")

        sectionTitle("Continue Learning")
        val started = playlists.filter {
            startedIds().contains(it.playlistId) && !isCompleted(it)
        }

        if (started.isEmpty()) {
            emptyMessage("Open a course to see it here.")
        } else {
            started.forEach { addCourseCard(it) }
        }

        sectionTitle("Saved Courses")
        val saved = playlists.filter { isSaved(it) }

        if (saved.isEmpty()) {
            emptyMessage("No saved courses yet.")
        } else {
            saved.forEach { addCourseCard(it) }
        }

        sectionTitle("Completed Courses")
        val completed = playlists.filter { isCompleted(it) }

        if (completed.isEmpty()) {
            emptyMessage("Your completed courses will appear here.")
        } else {
            completed.forEach { addCourseCard(it) }
        }

        addBottomSpace()
    }

    // ----------------------------------------------------
    // PROFILE PAGE
    // ----------------------------------------------------

    private fun profilePage() {
        addTopBar()

        val profile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(22), dp(18), dp(22))
            background = rounded(cardColor, 18)
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "Official CodeWithGG logo"
        }

        profile.addView(logo, LinearLayout.LayoutParams(dp(120), dp(100)))
        profile.addView(makeText("CodeWithGG", 23f, white, true))
        profile.addView(makeText("LEARN  •  PRACTICE  •  BUILD", 12f, accent, true))

        content.addView(profile, margins(-1, -2, 14, 10, 14, 18))

        sectionTitle("Your Learning Profile")
        addInfo("Platform", "CodeWithGG Learning")
        addInfo("Available playlists", "21 tutorials")
        addInfo("Saved courses", savedIds().size.toString())
        addInfo("Started courses", startedIds().size.toString())
        addInfo("Completed courses", completedIds().size.toString())
        addInfo("Quiz points", getPoints().toString())

        sectionTitle("Achievements")

        addSectionAction("My Certificates", "View completed course certificates", "🎓") {
            showPage("Certificates")
        }

        addSectionAction("Leaderboard", "View your points", "🏆") {
            showPage("Leaderboard")
        }

        sectionTitle("Contact CodeWithGG")

        val phone = actionButton("☎   +91 7709 3737 09", Color.rgb(35, 100, 75)) {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+917709373709")))
        }
        content.addView(phone, margins(-1, dp(50), 14, 4, 14, 10))

        val share = actionButton("Share CodeWithGG", chipColor) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "Learn programming with CodeWithGG!")
            }
            startActivity(Intent.createChooser(intent, "Share app"))
        }
        content.addView(share, margins(-1, dp(50), 14, 2, 14, 15))

        addBottomSpace()
    }

    // ----------------------------------------------------
    // DAILY CODING CHALLENGE
    // ----------------------------------------------------

    private fun showDailyChallenge() {
        val question = "What is the output of this Python code?\n\nx = [10, 20, 30]\nprint(x[1])"

        val options = arrayOf("10", "20", "30", "Error")

        AlertDialog.Builder(this)
            .setTitle("🧠 Daily Coding Challenge")
            .setMessage(question)
            .setSingleChoiceItems(options, -1) { dialog, selected ->
                if (selected == 1) {
                    addPoints(10)
                    prefs.edit().putBoolean("daily_challenge_done", true).apply()
                    Toast.makeText(this, "Correct! +10 points 🎉", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Not quite. Correct answer: 20", Toast.LENGTH_LONG).show()
                }
                dialog.dismiss()
                showPage("Home")
            }
            .setNegativeButton("Close", null)
            .show()
    }

    // ----------------------------------------------------
    // QUIZ AND PRACTICE
    // ----------------------------------------------------

    private fun practicePage() {
        addTopBar()
        sectionTitle("Quiz & Practice")

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(cardColor, 18)
        }

        box.addView(makeText("🎯", 38f, white, true))
        box.addView(makeText("Programming Fundamentals Quiz", 19f, white, true))
        box.addView(
            makeText(
                "5 questions • Python • SQL • Web Development",
                12f,
                muted,
                false
            ),
            margins(-1, -2, 0, 5, 0, 12)
        )

        box.addView(
            actionButton("Start Quiz  →", accent) {
                startQuiz()
            },
            LinearLayout.LayoutParams(-1, dp(48))
        )

        content.addView(box, margins(-1, -2, 14, 8, 14, 15))

        sectionTitle("Your Quiz Stats")
        addInfo("Total points", getPoints().toString())
        addInfo("Quiz attempts", prefs.getInt("quiz_attempts", 0).toString())

        addBottomSpace()
    }

    private fun startQuiz() {
        var index = 0
        var score = 0

        fun showQuestion() {
            if (index >= quizQuestions.size) {
                val points = score * 10
                addPoints(points)
                prefs.edit()
                    .putInt("quiz_attempts", prefs.getInt("quiz_attempts", 0) + 1)
                    .apply()

                AlertDialog.Builder(this)
                    .setTitle("Quiz Completed! 🎉")
                    .setMessage(
                        "Your score: $score / ${quizQuestions.size}\n\nYou earned $points points!"
                    )
                    .setPositiveButton("Done") { _, _ -> showPage("Practice") }
                    .setCancelable(false)
                    .show()
                return
            }

            val question = quizQuestions[index]
            var selected = -1

            AlertDialog.Builder(this)
                .setTitle("Question ${index + 1} of ${quizQuestions.size}")
                .setMessage(question.question)
                .setSingleChoiceItems(question.options.toTypedArray(), -1) { _, which ->
                    selected = which
                }
                .setPositiveButton(if (index == quizQuestions.lastIndex) "Finish" else "Next") { _, _ ->
                    if (selected == question.answer) score++
                    index++
                    showQuestion()
                }
                .setNegativeButton("Exit") { _, _ ->
                    showPage("Practice")
                }
                .setCancelable(false)
                .show()
        }

        showQuestion()
    }

    // ----------------------------------------------------
    // LEADERBOARD
    // ----------------------------------------------------

    private fun leaderboardPage() {
        addTopBar()
        sectionTitle("🏆 Student Leaderboard")

        val intro = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(17), dp(16), dp(17))
            background = rounded(cardColor, 16)
        }

        intro.addView(makeText("Your Learning Points", 13f, muted, false))
        intro.addView(makeText("${getPoints()} XP", 29f, accent, true))
        intro.addView(makeText("Earn points by completing quizzes and challenges.", 11f, muted, false))

        content.addView(intro, margins(-1, -2, 14, 5, 14, 15))

        sectionTitle("Top Learners")

        val learners = listOf(
            "1.  CodeWithGG Champion" to "1200 XP",
            "2.  Python Master" to "950 XP",
            "3.  SQL Explorer" to "800 XP",
            "4.  Web Developer" to "650 XP"
        )

        learners.forEach { learner ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(15), dp(14), dp(15), dp(14))
                background = rounded(cardColor, 12)
            }

            row.addView(
                makeText(learner.first, 14f, white, true),
                LinearLayout.LayoutParams(0, -2, 1f)
            )
            row.addView(makeText(learner.second, 13f, accent, true))

            content.addView(row, margins(-1, -2, 14, 3, 14, 5))
        }

        sectionTitle("Your Position")
        addInfo("Your points", "${getPoints()} XP")
        addInfo("Your completed courses", completedIds().size.toString())

        content.addView(
            makeText(
                "Note: Other learner entries are sample rankings. Real student rankings require a shared online database.",
                11f,
                muted,
                false
            ),
            margins(-1, -2, 16, 12, 16, 10)
        )

        addBottomSpace()
    }

    // ----------------------------------------------------
    // CERTIFICATES
    // ----------------------------------------------------

    private fun certificatesPage() {
        addTopBar()
        sectionTitle("🎓 My Certificates")

        val completed = playlists.filter { isCompleted(it) }

        if (completed.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(20), dp(30), dp(20), dp(30))
                background = rounded(cardColor, 16)
            }

            empty.addView(makeText("🏅", 45f, white, true))
            empty.addView(makeText("No certificates yet", 18f, white, true))
            empty.addView(
                makeText(
                    "Complete a course to unlock its certificate card.",
                    12f,
                    muted,
                    false
                )
            )

            content.addView(empty, margins(-1, -2, 14, 10, 14, 10))
        } else {
            completed.forEach { item ->
                val certificate = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(17), dp(18), dp(17), dp(18))
                    background = GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        intArrayOf(
                            Color.rgb(26, 64, 100),
                            Color.rgb(37, 34, 87)
                        )
                    ).apply {
                        cornerRadius = dp(16).toFloat()
                        setStroke(dp(1), accent)
                    }
                }

                certificate.addView(makeText("🏆", 38f, white, true))
                certificate.addView(makeText("CERTIFICATE OF COMPLETION", 12f, accent, true))
                certificate.addView(makeText("CodeWithGG", 22f, white, true))
                certificate.addView(makeText(item.title, 16f, white, true))
                certificate.addView(makeText("Course marked complete", 11f, muted, false))

                certificate.addView(
                    actionButton("View Certificate Details", chipColor) {
                        AlertDialog.Builder(this)
                            .setTitle("Certificate Details")
                            .setMessage(
                                "CodeWithGG\n\nCourse: ${item.title}\nStatus: Completed\n\nThis is an in-app completion record, not an externally verified certificate."
                            )
                            .setPositiveButton("OK", null)
                            .show()
                    },
                    margins(-1, dp(45), 0, 12, 0, 0)
                )

                content.addView(certificate, margins(-1, -2, 14, 6, 14, 10))
            }
        }

        addBottomSpace()
    }

    // ----------------------------------------------------
    // NOTIFICATIONS
    // ----------------------------------------------------

    private fun notificationsPage() {
        addTopBar()
        sectionTitle("🔔 Notifications")

        addNotification(
            "Welcome to CodeWithGG!",
            "Start learning Python, Java, SQL and Web Development.",
            "👋"
        )

        addNotification(
            "Daily Coding Challenge",
            "Practice one programming question every day.",
            "🧠"
        )

        addNotification(
            "Complete Your Courses",
            "Mark your completed courses to unlock certificate cards.",
            "🎓"
        )

        addNotification(
            "Practice Makes Progress",
            "Take quizzes and collect learning points.",
            "🎯"
        )

        content.addView(
            makeText(
                "These are in-app learning reminders. Push notifications require a notification service and Android notification setup.",
                11f,
                muted,
                false
            ),
            margins(-1, -2, 16, 12, 16, 10)
        )

        addBottomSpace()
    }

    private fun addNotification(title: String, message: String, emoji: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(13), dp(13), dp(13))
            background = rounded(cardColor, 13)
        }

        row.addView(makeText(emoji, 27f, white, true))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        details.addView(makeText(title, 14f, white, true))
        details.addView(makeText(message, 11f, muted, false))

        row.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
        content.addView(row, margins(-1, -2, 14, 4, 14, 6))
    }

    // ----------------------------------------------------
    // COURSE DATA / LOCAL STORAGE
    // ----------------------------------------------------

    private fun openCourse(item: GGPlaylist) {
        if (item.playlistId.isBlank()) {
            Toast.makeText(this, "Invalid playlist link", Toast.LENGTH_SHORT).show()
            return
        }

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

    private fun completedIds(): Set<String> =
        prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet()

    private fun getPoints(): Int =
        prefs.getInt("points", 0)

    private fun addPoints(amount: Int) {
        prefs.edit().putInt("points", getPoints() + amount).apply()
    }

    private fun isSaved(item: GGPlaylist): Boolean =
        savedIds().contains(item.playlistId)

    private fun isCompleted(item: GGPlaylist): Boolean =
        completedIds().contains(item.playlistId)

    private fun markCompleted(item: GGPlaylist) {
        val ids = completedIds().toMutableSet()
        ids.add(item.playlistId)
        prefs.edit().putStringSet("completed", ids).apply()
    }

    private fun toggleSave(item: GGPlaylist) {
        val ids = savedIds().toMutableSet()

        if (!ids.add(item.playlistId)) {
            ids.remove(item.playlistId)
        }

        prefs.edit().putStringSet("saved", ids).apply()
    }

    // ----------------------------------------------------
    // BOTTOM NAVIGATION
    // ----------------------------------------------------

    private fun updateBottom() {
        bottom.removeAllViews()

        val tabs = listOf(
            "Home" to "⌂",
            "Shorts" to "▣",
            "Learning" to "▤",
            "You" to "●"
        )

        tabs.forEach { (name, symbol) ->
            val tab = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setOnClickListener { showPage(name) }
            }

            tab.addView(
                makeText(
                    symbol,
                    28f,
                    if (currentPage == name) red else muted,
                    true
                )
            )

            tab.addView(
                makeText(
                    name,
                    12f,
                    if (currentPage == name) white else muted,
                    true
                )
            )

            bottom.addView(tab, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    // ----------------------------------------------------
    // UI HELPERS
    // ----------------------------------------------------

    private fun addInfo(title: String, value: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(cardColor, 12)
        }

        box.addView(makeText(title, 11f, muted, false))
        box.addView(makeText(value, 14f, white, true))

        content.addView(box, margins(-1, -2, 14, 3, 14, 7))
    }

    private fun sectionTitle(title: String) {
        sectionTitleInto(content, title)
    }

    private fun sectionTitleInto(target: LinearLayout, title: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val marker = View(this).apply {
            background = rounded(red, 4)
        }

        row.addView(marker, LinearLayout.LayoutParams(dp(5), dp(27)))

        row.addView(
            makeText(title, 19f, white, true),
            LinearLayout.LayoutParams(-2, -2).apply {
                marginStart = dp(10)
            }
        )

        target.addView(row, margins(-1, -2, 16, 12, 12, 9))
    }

    private fun emptyMessage(message: String) {
        content.addView(
            makeText(message, 13f, muted, false),
            margins(-1, -2, 16, 6, 16, 12)
        )
    }

    private fun addBottomSpace() {
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(24)))
    }

    private fun actionButton(
        label: String,
        color: Int,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(if (color == accent) Color.BLACK else white)
            background = rounded(color, 12)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            isClickable = true
            setOnClickListener { action() }
        }
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean
    ): TextView {
        return TextView(this).apply {
            text = value
            setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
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
            setMargins(dp(left), dp(top), dp(right), dp(bottom))
        }
    }
}
