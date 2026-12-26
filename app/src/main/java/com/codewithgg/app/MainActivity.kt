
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
import android.widget.*
import android.content.res.ColorStateList

data class GGPlaylist(
    val title: String,
    val url: String,
    val category: String,
    val icon: String,
    val description: String
)

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 15, 30)
    private val panel = Color.rgb(22, 30, 52)
    private val panel2 = Color.rgb(30, 40, 68)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 178, 205)
    private val blue = Color.rgb(65, 130, 255)
    private val purple = Color.rgb(135, 85, 255)
    private val green = Color.rgb(45, 205, 145)
    private val orange = Color.rgb(255, 165, 65)

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var prefs: android.content.SharedPreferences

    private var selectedCategory = "All"
    private var searchText = ""
    private var currentPage = "Home"

    private val categories = listOf(
        "All", "Python", "Java", "SQL", "Web",
        "Data Science", "DevOps", "Projects", "Other"
    )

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("codewithgg_data", MODE_PRIVATE)
        showPage("Home")
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int = 18): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun gradient(
        first: Int = blue,
        second: Int = purple,
        radius: Int = 20
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(first, second)
        ).apply {
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float = 15f,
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

    private fun addSpace(parent: LinearLayout, height: Int = 12) {
        parent.addView(View(this), LinearLayout.LayoutParams(
            1, dp(height)
        ))
    }

    private fun addHeading(parent: LinearLayout, value: String) {
        val heading = text(value, 20f, white, true)
        heading.setPadding(dp(2), dp(12), dp(2), dp(10))
        parent.addView(heading)
    }

    private fun makeButton(
        label: String,
        color: Int = blue,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(white)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            background = rounded(color, 14)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setOnClickListener { action() }
        }
    }

    private fun showPage(page: String) {
        currentPage = page

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(12))
        }

        val logo = ImageView(this).apply {
            val id = resources.getIdentifier(
                "codewithgg_logo", "drawable", packageName
            )
            if (id != 0) setImageResource(id)
            else {
                setBackground(gradient())
                contentDescription = "CodeWithGG logo"
            }
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        header.addView(logo, LinearLayout.LayoutParams(dp(48), dp(48)))

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }
        brand.addView(text("CodeWithGG", 22f, white, true))
        brand.addView(text("Learn • Practice • Build", 11f, muted))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val searchButton = makeButton("⌕", panel2) {
            showSearchDialog()
        }
        header.addView(searchButton)

        val profileButton = makeButton("●", panel2) {
            showPage("You")
        }
        val profileParams = LinearLayout.LayoutParams(dp(44), dp(44))
        profileParams.leftMargin = dp(8)
        header.addView(profileButton, profileParams)

        root.addView(header)

        scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(6), dp(18), dp(24))
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        root.addView(createBottomNavigation())

        setContentView(root)

        when (page) {
            "Home" -> buildHome()
            "Shorts" -> buildShorts()
            "Learning" -> buildLearning()
            "You" -> buildProfile()
            "Saved" -> buildSaved()
            "Progress" -> buildProgress()
            "Certificates" -> buildCertificates()
            "Leaderboard" -> buildLeaderboard()
            "Notifications" -> buildNotifications()
            else -> buildHome()
        }
    }

    private fun createBottomNavigation(): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(6), dp(8), dp(6), dp(8))
            setBackgroundColor(Color.rgb(16, 23, 42))
        }

        val items = listOf(
            "⌂\nHome", "▶\nShorts", "▣\nLearning", "●\nYou"
        )

        items.forEach { item ->
            val label = item.substringAfter("\n")
            val selected = currentPage == label ||
                (currentPage == "Saved" && label == "Learning") ||
                (currentPage == "Progress" && label == "Learning")

            val view = TextView(this).apply {
                text = item
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(if (selected) blue else muted)
                setPadding(dp(8), dp(4), dp(8), dp(4))
                setOnClickListener {
                    showPage(label)
                }
            }

            nav.addView(view, LinearLayout.LayoutParams(
                0, dp(48), 1f
            ))
        }

        return nav
    }

    private fun buildHome() {
        addWelcomeBanner()
        addQuickActions()
        addHeading(content, "Explore Courses")
        addCategoryChips()
        addCourseList()
    }

    private fun addWelcomeBanner() {
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient(
                Color.rgb(36, 94, 205),
                Color.rgb(112, 63, 202),
                24
            )
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        banner.addView(text("WELCOME TO CODEWITHGG", 11f, white, true))
        addSpace(banner, 10)
        banner.addView(text("Upgrade Your Skills.\nBuild Your Future.", 25f, white, true))
        addSpace(banner, 8)
        banner.addView(text(
            "Learn programming with practical tutorials and projects.",
            13f, white
        ))
        addSpace(banner, 16)

        banner.addView(makeButton("Explore Courses  →", Color.WHITE) {
            showPage("Learning")
        }.apply {
            setTextColor(Color.rgb(40, 70, 160))
        })

        content.addView(banner)
        addSpace(content, 18)
    }

    private fun addQuickActions() {
        addHeading(content, "Your Learning Hub")

        val actions = listOf(
            Triple("🎯", "Daily Challenge", "Challenge"),
            Triple("🧠", "Quiz & Practice", "Quiz"),
            Triple("🏆", "Leaderboard", "Leaderboard"),
            Triple("🎓", "Certificates", "Certificates"),
            Triple("🔔", "Notifications", "Notifications"),
            Triple("📈", "My Progress", "Progress")
        )

        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        actions.chunked(2).forEach { rowItems ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            rowItems.forEach { item ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = rounded(panel, 16)
                    setPadding(dp(14), dp(14), dp(10), dp(14))
                    setOnClickListener {
                        when (item.third) {
                            "Challenge" -> showDailyChallenge()
                            "Quiz" -> showQuiz()
                            else -> showPage(item.third)
                        }
                    }
                }

                card.addView(text(item.first, 25f))
                addSpace(card, 5)
                card.addView(text(item.second, 14f, white, true))

                val params = LinearLayout.LayoutParams(
                    0, dp(94), 1f
                )
                params.setMargins(dp(4), dp(4), dp(4), dp(4))
                row.addView(card, params)
            }

            grid.addView(row)
        }

        content.addView(grid)
        addSpace(content, 12)
    }

    private fun addCategoryChips() {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->
            val chip = TextView(this).apply {
                text = category
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(if (selectedCategory == category) white else muted)
                background = rounded(
                    if (selectedCategory == category) blue else panel,
                    30
                )
                setPadding(dp(16), dp(10), dp(16), dp(10))
                setOnClickListener {
                    selectedCategory = category
                    showPage("Home")
                }
            }

            val params = LinearLayout.LayoutParams(-2, -2)
            params.setMargins(0, 0, dp(8), 0)
            row.addView(chip, params)
        }

        horizontal.addView(row)
        content.addView(horizontal)
        addSpace(content, 10)
    }

    private fun addCourseList(list: List<GGPlaylist> = playlists) {
        val filtered = list.filter {
            val categoryMatch =
                selectedCategory == "All" ||
                    it.category == selectedCategory

            val searchMatch =
                searchText.isBlank() ||
                    it.title.contains(searchText, true) ||
                    it.description.contains(searchText, true)

            categoryMatch && searchMatch
        }

        if (filtered.isEmpty()) {
            content.addView(text(
                "No courses found. Try another search.",
                14f, muted
            ))
            return
        }

        filtered.forEach { course ->
            addCourseCard(course)
        }
    }

    private fun thumbnailRes(course: GGPlaylist): Int {
        val name = when (course.title) {
            "Python Programming" -> "thumb_python_programming"
            "SQL and Database" -> "thumb_sql_and_database"
            "DevOps" -> "thumb_devops"
            "SAP ABAP" -> "thumb_sap_abap"
            "Logical Pattern Programs" -> "thumb_logical_pattern_programs"
            "CRUD Operations" -> "thumb_crud_operations"
            "Software Tester" -> "thumb_software_tester"
            "Software Developer" -> "thumb_software_developer"
            "Java Tester" -> "thumb_java_tester"
            "Java J2SE Developer" -> "thumb_java_j2se_developer"
            "Java J2EE Developer" -> "thumb_java_j2ee_developer"
            "Data Analyst" -> "thumb_data_analyst"
            "Data Science" -> "thumb_data_science"
            "Web Development" -> "thumb_web_development"
            "HTML" -> "thumb_html"
            "CSS" -> "thumb_css"
            "JavaScript" -> "thumb_javascript"
            "React JS" -> "thumb_react_js"
            "Express JS" -> "thumb_express_js"
            "MongoDB" -> "thumb_mongodb"
            "Live Projects" -> "thumb_live_projects"
            else -> ""
        }

        if (name.isBlank()) return 0
        return resources.getIdentifier(name, "drawable", packageName)
    }

    private fun addCourseCard(course: GGPlaylist) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 18)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }

        val imageFrame = FrameLayout(this).apply {
            background = gradient(
                Color.rgb(27, 65, 130),
                Color.rgb(100, 57, 160),
                16
            )
        }

        val image = ImageView(this).apply {
            val imageId = thumbnailRes(course)
            if (imageId != 0) {
                setImageResource(imageId)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            contentDescription = course.title
        }

        imageFrame.addView(image, FrameLayout.LayoutParams(
            -1, -1
        ))

        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM
            setPadding(dp(14), dp(10), dp(14), dp(12))
            background = GradientDrawable(
                GradientDrawable.Orientation.BOTTOM_TOP,
                intArrayOf(
                    Color.argb(210, 5, 10, 25),
                    Color.TRANSPARENT
                )
            )
        }

        overlay.addView(text(course.icon + "  " + course.title, 19f, white, true))
        overlay.addView(text(course.category + " Course", 12f, white))

        imageFrame.addView(overlay, FrameLayout.LayoutParams(
            -1, -1
        ))

        val play = TextView(this).apply {
            text = "▶"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(white)
            background = rounded(blue, 40)
            elevation = dp(5).toFloat()
            setOnClickListener { openPlaylist(course) }
        }

        val playParams = FrameLayout.LayoutParams(dp(48), dp(48))
        playParams.gravity = Gravity.CENTER
        imageFrame.addView(play, playParams)

        card.addView(imageFrame, LinearLayout.LayoutParams(
            -1, dp(175)
        ))

        addSpace(card, 10)
        card.addView(text(course.title, 17f, white, true))
        addSpace(card, 4)
        card.addView(text(course.description, 12f, muted))
        addSpace(card, 10)

        val completed = isCompleted(course)
        val progressLabel = text(
            if (completed) "Course completed" else "Your learning progress",
            11f, if (completed) green else muted
        )
        card.addView(progressLabel)

        val bar = ProgressBar(
            this, null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            this.progress = if (completed) 100 else 0
            progressTintList = ColorStateList.valueOf(green)
            progressBackgroundTintList = ColorStateList.valueOf(panel2)
        }

        val barParams = LinearLayout.LayoutParams(-1, dp(6))
        barParams.topMargin = dp(6)
        card.addView(bar, barParams)

        addSpace(card, 10)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val start = makeButton(
            if (completed) "Watch Again" else "Start Learning",
            blue
        ) {
            openPlaylist(course)
        }

        actions.addView(start, LinearLayout.LayoutParams(
            0, dp(42), 1f
        ))

        val saved = isSaved(course)
        val bookmark = makeButton(
            if (saved) "★" else "☆",
            panel2
        ) {
            toggleSaved(course)
            showPage(currentPage)
        }

        val bookmarkParams = LinearLayout.LayoutParams(dp(52), dp(42))
        bookmarkParams.leftMargin = dp(8)
        actions.addView(bookmark, bookmarkParams)

        val done = makeButton(
            if (completed) "✓" else "Mark Done",
            if (completed) green else panel2
        ) {
            setCompleted(course, !completed)
            showPage(currentPage)
        }

        val doneParams = LinearLayout.LayoutParams(-2, dp(42))
        doneParams.leftMargin = dp(8)
        actions.addView(done, doneParams)

        card.addView(actions)

        val cardParams = LinearLayout.LayoutParams(-1, -2)
        cardParams.bottomMargin = dp(14)
        content.addView(card, cardParams)
    }

    private fun openPlaylist(course: GGPlaylist) {
        prefs.edit().putString("last_course", course.title).apply()

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(course.url))
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to open YouTube link", Toast.LENGTH_LONG).show()
        }
    }

    private fun isSaved(course: GGPlaylist): Boolean {
        return prefs.getStringSet("saved_courses", emptySet())
            ?.contains(course.title) == true
    }

    private fun toggleSaved(course: GGPlaylist) {
        val saved = prefs.getStringSet(
            "saved_courses", emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        if (saved.contains(course.title)) {
            saved.remove(course.title)
            Toast.makeText(this, "Removed from saved courses", Toast.LENGTH_SHORT).show()
        } else {
            saved.add(course.title)
            Toast.makeText(this, "Course saved", Toast.LENGTH_SHORT).show()
        }

        prefs.edit().putStringSet("saved_courses", saved).apply()
    }

    private fun isCompleted(course: GGPlaylist): Boolean {
        return prefs.getStringSet("completed_courses", emptySet())
            ?.contains(course.title) == true
    }

    private fun setCompleted(course: GGPlaylist, completed: Boolean) {
        val set = prefs.getStringSet(
            "completed_courses", emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        if (completed) {
            set.add(course.title)
            Toast.makeText(this, "Course marked completed!", Toast.LENGTH_SHORT).show()
        } else {
            set.remove(course.title)
        }

        prefs.edit().putStringSet("completed_courses", set).apply()
    }

    private fun showSearchDialog() {
        val input = EditText(this).apply {
            hint = "Search Python, Java, SQL..."
            setTextColor(white)
            setHintTextColor(muted)
            setSingleLine(true)
        }

        val container = LinearLayout(this).apply {
            setPadding(dp(20), dp(8), dp(20), dp(4))
            addView(input)
        }

        AlertDialog.Builder(this)
            .setTitle("Search Courses")
            .setView(container)
            .setPositiveButton("Search") { _, _ ->
                searchText = input.text.toString().trim()
                selectedCategory = "All"
                showPage("Home")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun buildShorts() {
        addHeading(content, "CodeWithGG Shorts")
        content.addView(text(
            "Quick programming concepts, coding tips and short tutorials.",
            14f, muted
        ))
        addSpace(content, 18)

        val topics = listOf(
            "Python Tips", "SQL Quick Queries", "Java Concepts",
            "HTML & CSS Tricks", "JavaScript Shorts",
            "Interview Questions", "Logical Programs"
        )

        topics.forEach { topic ->
            val card = makeButton("▶   $topic", panel) {
                openYoutubeSearch(topic)
            }
            val params = LinearLayout.LayoutParams(-1, dp(58))
            params.bottomMargin = dp(10)
            content.addView(card, params)
        }
    }

    private fun openYoutubeSearch(query: String) {
        val url = "https://www.youtube.com/results?search_query=" +
            Uri.encode("CodeWithGG $query")
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    private fun buildLearning() {
        addHeading(content, "My Learning")

        val saved = playlists.filter { isSaved(it) }
        val completed = playlists.filter { isCompleted(it) }

        addStat("Saved Courses", saved.size.toString(), "★")
        addSpace(content, 10)
        addStat("Completed Courses", completed.size.toString(), "✓")
        addSpace(content, 18)

        addHeading(content, "Saved Courses")
        if (saved.isEmpty()) {
            content.addView(text(
                "No saved courses yet. Tap ☆ on a course to save it.",
                13f, muted
            ))
        } else {
            saved.forEach { addCourseCard(it) }
        }

        addHeading(content, "Recently Opened")
        val last = prefs.getString("last_course", null)
        if (last != null) {
            val course = playlists.find { it.title == last }
            if (course != null) addCourseCard(course)
        } else {
            content.addView(text("Your recently opened courses will appear here.", 13f, muted))
        }

        addSpace(content, 12)
        content.addView(makeButton("View All Courses", blue) {
            showPage("Home")
        })
    }

    private fun addStat(label: String, value: String, icon: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel)
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        card.addView(text(icon, 27f))
        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
        }
        info.addView(text(label, 13f, muted))
        info.addView(text(value, 23f, white, true))
        card.addView(info)

        content.addView(card, LinearLayout.LayoutParams(-1, -2))
    }

    private fun buildProfile() {
        val profile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(panel, 22)
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }

        val logo = ImageView(this).apply {
            val id = resources.getIdentifier(
                "codewithgg_logo", "drawable", packageName
            )
            if (id != 0) setImageResource(id)
            else setBackground(gradient())
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        profile.addView(logo, LinearLayout.LayoutParams(dp(90), dp(90)))
        addSpace(profile, 12)
        profile.addView(text("CodeWithGG Learner", 22f, white, true))
        profile.addView(text("Learn • Practice • Build", 13f, muted))

        content.addView(profile)
        addSpace(content, 20)

        addHeading(content, "Account & App")

        addMenuItem("📈  My Progress") { showPage("Progress") }
        addMenuItem("★  Saved Courses") { showPage("Saved") }
        addMenuItem("🎓  Certificates") { showPage("Certificates") }
        addMenuItem("🏆  Leaderboard") { showPage("Leaderboard") }
        addMenuItem("🔔  Notifications") { showPage("Notifications") }

        addSpace(content, 14)
        addHeading(content, "About CodeWithGG")
        content.addView(text(
            "CodeWithGG is a programming learning platform with tutorials, " +
                "practical examples and project-based learning.",
            14f, muted
        ))

        addSpace(content, 18)
        addMenuItem("Share CodeWithGG App") { shareApp() }
    }

    private fun addMenuItem(label: String, action: () -> Unit) {
        val item = TextView(this).apply {
            text = label
            textSize = 15f
            setTextColor(white)
            background = rounded(panel)
            setPadding(dp(16), dp(17), dp(16), dp(17))
            setOnClickListener { action() }
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(9)
        content.addView(item, params)
    }

    private fun shareApp() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Learn programming with CodeWithGG! Explore our YouTube tutorials."
            )
        }
        startActivity(Intent.createChooser(send, "Share CodeWithGG"))
    }

    private fun buildProgress() {
        addHeading(content, "My Learning Progress")

        val completed = playlists.count { isCompleted(it) }
        val total = playlists.size
        val percentage = if (total == 0) 0 else completed * 100 / total

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel)
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        card.addView(text("Your Overall Progress", 16f, white, true))
        addSpace(card, 10)
        card.addView(text("$percentage%", 34f, green, true))
        card.addView(text("$completed of $total courses completed", 13f, muted))

        val bar = ProgressBar(
            this, null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            this.progress = percentage
            progressTintList = ColorStateList.valueOf(green)
            progressBackgroundTintList = ColorStateList.valueOf(panel2)
        }

        val params = LinearLayout.LayoutParams(-1, dp(9))
        params.topMargin = dp(14)
        card.addView(bar, params)

        content.addView(card)
        addSpace(content, 18)

        addHeading(content, "Course Completion")
        playlists.forEach { course ->
            val done = isCompleted(course)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(panel)
                setPadding(dp(14), dp(14), dp(14), dp(14))
            }

            val name = text(course.title, 14f, white, true)
            row.addView(name, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(text(if (done) "✓ Completed" else "In Progress", 12f, if (done) green else muted))

            val rowParams = LinearLayout.LayoutParams(-1, -2)
            rowParams.bottomMargin = dp(8)
            content.addView(row, rowParams)
        }
    }

    private fun buildCertificates() {
        addHeading(content, "My Certificates")
        content.addView(text(
            "Complete a course and mark it as done to see it listed here.",
            13f, muted
        ))
        addSpace(content, 16)

        val completed = playlists.filter { isCompleted(it) }

        if (completed.isEmpty()) {
            content.addView(text(
                "No completed courses yet. Start learning today!",
                14f, muted
            ))
        }

        completed.forEach { course ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = rounded(panel)
                setPadding(dp(20), dp(22), dp(20), dp(22))
            }

            card.addView(text("🎓", 36f))
            card.addView(text("CERTIFICATE OF COMPLETION", 13f, green, true))
            addSpace(card, 10)
            card.addView(text(course.title, 20f, white, true))
            addSpace(card, 6)
            card.addView(text("CodeWithGG Learning", 12f, muted))
            addSpace(card, 12)
            card.addView(makeButton("Share Achievement", blue) {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "I completed ${course.title} on CodeWithGG!"
                    )
                }
                startActivity(Intent.createChooser(share, "Share achievement"))
            })

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(14)
            content.addView(card, params)
        }
    }

    private fun buildLeaderboard() {
        addHeading(content, "Leaderboard")

        content.addView(text(
            "Your local learning points. This is not a live shared ranking.",
            12f, muted
        ))
        addSpace(content, 16)

        val points = prefs.getInt("points", 0)
        val attempts = prefs.getInt("quiz_attempts", 0)

        val entries = listOf(
            Triple("1", "CodeWithGG Learner", points),
            Triple("2", "Practice Champion", 120),
            Triple("3", "Learning Explorer", 90),
            Triple("4", "Coding Star", 70)
        ).sortedByDescending { it.third }

        entries.forEach { entry ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(panel)
                setPadding(dp(16), dp(16), dp(16), dp(16))
            }

            row.addView(text("#${entry.first}", 17f, orange, true))
            row.addView(text(
                entry.second, 14f, white, true
            ), LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(text("${entry.third} pts", 13f, green, true))

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(9)
            content.addView(row, params)
        }

        addSpace(content, 10)
        content.addView(text("Quiz attempts: $attempts", 13f, muted))
    }

    private fun buildNotifications() {
        addHeading(content, "Notifications")

        val notices = listOf(
            "Welcome to CodeWithGG! Start exploring your courses.",
            "Try the Daily Challenge to earn learning points.",
            "Practice regularly and track your course progress.",
            "Explore Live Projects to improve your practical skills."
        )

        notices.forEach { notice ->
            val card = TextView(this).apply {
                text = "🔔  $notice"
                textSize = 14f
                setTextColor(white)
                background = rounded(panel)
                setPadding(dp(16), dp(17), dp(16), dp(17))
            }

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(10)
            content.addView(card, params)
        }
    }

    private fun showDailyChallenge() {
        val question = "Which Python keyword is used to define a function?"
        val options = arrayOf("class", "def", "function", "method")

        AlertDialog.Builder(this)
            .setTitle("🎯 Daily Coding Challenge")
            .setMessage(question)
            .setSingleChoiceItems(options, -1) { dialog, selected ->
                if (selected == 1) {
                    addPoints(10)
                    Toast.makeText(
                        this,
                        "Correct! You earned 10 points.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        this,
                        "Not quite. Correct answer: def",
                        Toast.LENGTH_LONG
                    ).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showQuiz() {
        val questions = listOf(
            Triple("Which language is used for Android development?", listOf("Kotlin", "HTML", "CSS", "SQL"), 0),
            Triple("Which SQL command retrieves records?", listOf("UPDATE", "SELECT", "DELETE", "INSERT"), 1),
            Triple("Which keyword defines a Python function?", listOf("def", "var", "func", "new"), 0),
            Triple("Which technology styles web pages?", listOf("HTML", "CSS", "SQL", "Python"), 1),
            Triple("Which tool is commonly used for containers?", listOf("Docker", "Excel", "PowerPoint", "Word"), 0)
        )

        var index = 0
        var score = 0

        fun showQuestion() {
            if (index >= questions.size) {
                prefs.edit().putInt(
                    "quiz_attempts",
                    prefs.getInt("quiz_attempts", 0) + 1
                ).apply()

                addPoints(score * 10)

                AlertDialog.Builder(this)
                    .setTitle("Quiz Completed!")
                    .setMessage(
                        "Your score: $score / ${questions.size}\n" +
                            "Points earned: ${score * 10}"
                    )
                    .setPositiveButton("Done", null)
                    .show()
                return
            }

            val q = questions[index]
            val choices = q.second.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Quiz ${index + 1}/${questions.size}")
                .setMessage(q.first)
                .setSingleChoiceItems(choices, -1) { dialog, selected ->
                    if (selected == q.third) score++
                    dialog.dismiss()
                    index++
                    showQuestion()
                }
                .setNegativeButton("Exit") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        showQuestion()
    }

    private fun addPoints(value: Int) {
        val current = prefs.getInt("points", 0)
        prefs.edit().putInt("points", current + value).apply()
    }

    private fun buildSaved() {
        addHeading(content, "Saved Courses")

        val saved = playlists.filter { isSaved(it) }

        if (saved.isEmpty()) {
            content.addView(text(
                "You haven't saved any courses yet.",
                14f, muted
            ))
        } else {
            saved.forEach { addCourseCard(it) }
        }
    }
}
