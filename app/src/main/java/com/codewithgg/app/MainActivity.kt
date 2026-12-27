
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AlphaAnimation
import android.widget.*

data class GGPlaylist(
    val title: String,
    val url: String,
    val category: String,
    val icon: String,
    val description: String
)

class MainActivity : Activity() {

    // ==================================================
    // CODEWITHGG PREMIUM THEME
    // ==================================================

    private val bg = Color.rgb(12, 14, 17)
    private val panel = Color.rgb(23, 26, 31)
    private val panel2 = Color.rgb(34, 38, 44)
    private val white = Color.rgb(245, 247, 245)
    private val muted = Color.rgb(151, 160, 155)
    private val lime = Color.rgb(190, 255, 65)
    private val orange = Color.rgb(255, 177, 75)

    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var prefs: android.content.SharedPreferences

    private var currentPage = "Home"
    private var selectedCategory = "All"
    private var searchText = ""

    private val categories = listOf(
        "All", "Python", "Java", "SQL", "Web",
        "Data Science", "DevOps", "Projects", "Other"
    )

    // ==================================================
    // 21 ORIGINAL CODEWITHGG PLAYLISTS
    // ==================================================

    private val playlists = listOf(

        GGPlaylist(
            "Python Programming",
            "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN",
            "Python", "🐍", "Learn Python programming from the basics."
        ),

        GGPlaylist(
            "SQL and Database",
            "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF",
            "SQL", "🗄️", "Learn SQL queries and database concepts."
        ),

        GGPlaylist(
            "DevOps",
            "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED",
            "DevOps", "⚙️", "Explore DevOps tools and workflows."
        ),

        GGPlaylist(
            "SAP ABAP",
            "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP",
            "Other", "💼", "Learn SAP ABAP development."
        ),

        GGPlaylist(
            "Logical Pattern Programs",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL",
            "Python", "🧩", "Improve programming logic."
        ),

        GGPlaylist(
            "CRUD Operations",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK",
            "SQL", "🔄", "Understand CRUD operations."
        ),

        GGPlaylist(
            "Software Tester",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf",
            "Other", "🧪", "Explore software testing."
        ),

        GGPlaylist(
            "Software Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV",
            "Other", "💻", "Build software development skills."
        ),

        GGPlaylist(
            "Java Tester",
            "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf",
            "Java", "☕", "Explore Java testing concepts."
        ),

        GGPlaylist(
            "Java J2SE Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78",
            "Java", "☕", "Learn Java Standard Edition."
        ),

        GGPlaylist(
            "Java J2EE Developer",
            "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5",
            "Java", "🚀", "Learn enterprise Java development."
        ),

        GGPlaylist(
            "Data Analyst",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx",
            "Data Science", "📊", "Learn data analysis."
        ),

        GGPlaylist(
            "Data Science",
            "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx",
            "Data Science", "🤖", "Explore machine learning."
        ),

        GGPlaylist(
            "Web Development",
            "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX",
            "Web", "🌐", "Build modern websites."
        ),

        GGPlaylist(
            "HTML",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-",
            "Web", "🧱", "Learn HTML structure."
        ),

        GGPlaylist(
            "CSS",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV",
            "Web", "🎨", "Create beautiful web designs."
        ),

        GGPlaylist(
            "JavaScript",
            "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj",
            "Web", "✨", "Learn JavaScript."
        ),

        GGPlaylist(
            "React JS",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2",
            "Web", "⚛️", "Build React interfaces."
        ),

        GGPlaylist(
            "Express JS",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF",
            "Web", "🚂", "Build backend applications."
        ),

        GGPlaylist(
            "MongoDB",
            "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy",
            "SQL", "🍃", "Learn MongoDB and NoSQL."
        ),

        GGPlaylist(
            "Live Projects",
            "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT",
            "Projects", "🔥", "Explore practical projects."
        )
    )

    // ==================================================
    // ACTIVITY
    // ==================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("codewithgg_data", MODE_PRIVATE)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        showPage("Home")
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(
        color: Int,
        radius: Int = 18,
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

    private fun txt(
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

    private fun space(parent: LinearLayout, height: Int = 12) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun heading(
        parent: LinearLayout,
        title: String,
        subtitle: String? = null
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(15), 0, dp(12))
        }

        box.addView(txt(title, 20f, white, true))

        if (subtitle != null) {
            box.addView(txt(subtitle, 12f, muted))
        }

        parent.addView(box)
    }

    private fun button(
        label: String,
        color: Int = lime,
        textColor: Int = bg,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(textColor)
            setTypeface(null, Typeface.BOLD)
            background = rounded(color, 13)
            setPadding(dp(15), dp(12), dp(15), dp(12))
            setOnClickListener { action() }
        }
    }

    private fun animateIn(view: View) {
        view.startAnimation(
            AlphaAnimation(0f, 1f).apply { duration = 300 }
        )
    }

    // ==================================================
    // MAIN PAGE BUILDER
    // ==================================================

    private fun showPage(page: String) {
        currentPage = page

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        createHeader()

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(25))
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val navHolder = FrameLayout(this).apply {
            setBackgroundColor(bg)
            setPadding(dp(12), dp(5), dp(12), dp(10))
        }

        navHolder.addView(
            createBottomNavigation(),
            FrameLayout.LayoutParams(-1, dp(66))
        )

        root.addView(navHolder)

        setContentView(root)

        when (page) {
            "Home" -> buildHome()
            "Explore" -> buildExplore()
            "Shorts" -> buildShorts()
            "Learning" -> buildLearning()
            "You" -> buildProfile()
            "Saved" -> buildSaved()
            "Progress" -> buildProgress()
            "Certificates" -> buildCertificates()
            "Leaderboard" -> buildLeaderboard()
            "Notifications" -> buildNotifications()
            "Career Hub" -> buildCareerHub()
            else -> buildHome()
        }

        animateIn(content)
    }

    // ==================================================
    // HEADER
    // ==================================================

    private fun createHeader() {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(13), dp(18), dp(12))
        }

        val logoFrame = FrameLayout(this).apply {
            background = rounded(lime, 15)
            elevation = dp(4).toFloat()
        }

        val logoId = resources.getIdentifier(
            "codewithgg_logo", "drawable", packageName
        )

        if (logoId != 0) {
            val logo = ImageView(this).apply {
                setImageResource(logoId)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(5), dp(5), dp(5), dp(5))
            }
            logoFrame.addView(logo, FrameLayout.LayoutParams(-1, -1))
        } else {
            logoFrame.addView(
                txt("GG", 22f, bg, true).apply {
                    gravity = Gravity.CENTER
                },
                FrameLayout.LayoutParams(-1, -1)
            )
        }

        header.addView(
            logoFrame,
            LinearLayout.LayoutParams(dp(48), dp(48))
        )

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), 0, 0, 0)
        }

        brand.addView(txt("CodeWithGG", 20f, white, true))
        brand.addView(
            txt("LEARNING IT DEVELOPERS & TESTERS", 9f, lime, true)
        )

        header.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        header.addView(
            button("⌕", panel2, white) {
                showSearchDialog()
            },
            LinearLayout.LayoutParams(dp(43), dp(43))
        )

        val profile = TextView(this).apply {
            text = "●"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(lime)
            background = rounded(panel2, 14)
            setOnClickListener { showPage("You") }
        }

        val profileParams = LinearLayout.LayoutParams(dp(43), dp(43))
        profileParams.leftMargin = dp(8)
        header.addView(profile, profileParams)

        root.addView(header)

        root.addView(
            View(this).apply { background = rounded(lime, 2) },
            LinearLayout.LayoutParams(-1, dp(2))
        )
    }

    // ==================================================
    // BOTTOM NAVIGATION
    // ==================================================

    private fun createBottomNavigation(): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = rounded(panel, 22)
            elevation = dp(8).toFloat()
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }

        val items = listOf(
            Triple("⌂", "Home", "Home"),
            Triple("⌕", "Explore", "Explore"),
            Triple("▣", "Learning", "Learning"),
            Triple("●", "Profile", "You")
        )

        items.forEach { item ->

            val selected = currentPage == item.third ||
                (currentPage == "Saved" && item.third == "Learning") ||
                (currentPage == "Progress" && item.third == "Learning")

            val tab = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = if (selected) rounded(lime, 15)
                else rounded(Color.TRANSPARENT, 15)

                setOnClickListener { showPage(item.third) }
            }

            tab.addView(
                txt(
                    item.first, 21f,
                    if (selected) bg else muted, true
                ).apply { gravity = Gravity.CENTER }
            )

            tab.addView(
                txt(
                    item.second, 10f,
                    if (selected) bg else muted, selected
                ).apply { gravity = Gravity.CENTER }
            )

            nav.addView(
                tab,
                LinearLayout.LayoutParams(0, -1, 1f)
            )
        }

        return nav
    }

    // ==================================================
    // HOME
    // ==================================================

    private fun buildHome() {
        addWelcomeBanner()
        addContinueLearning()
        addQuickActions()

        heading(
            content,
            "Explore Courses",
            "Choose a skill and start building your future."
        )

        addCategoryChips()
        addCourseList()
    }

    private fun addWelcomeBanner() {
        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient(
                Color.rgb(44, 61, 31),
                Color.rgb(24, 37, 25),
                24
            )
            setPadding(dp(21), dp(22), dp(21), dp(22))
            elevation = dp(4).toFloat()
        }

        banner.addView(
            txt("CODEWITHGG / DEVELOPERS & TESTERS", 10f, lime, true)
        )

        space(banner, 13)

        banner.addView(
            txt("Good morning,\nDeveloper.", 30f, white, true)
        )

        space(banner, 9)

        banner.addView(
            txt(
                "Learn new skills. Build real projects. Become job-ready.",
                13f,
                Color.rgb(208, 219, 204)
            )
        )

        space(banner, 19)

        banner.addView(
            button("EXPLORE LEARNING  →") {
                selectedCategory = "All"
                searchText = ""
                showPage("Explore")
            }
        )

        content.addView(banner)
        space(content, 12)

        val strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel, 13)
            setPadding(dp(13), dp(12), dp(13), dp(12))
        }

        strip.addView(txt("✦", 19f, lime, true))
        strip.addView(
            txt(
                "LEARN  •  PRACTICE  •  BUILD",
                11f,
                white,
                true
            ).apply { setPadding(dp(9), 0, 0, 0) }
        )

        content.addView(strip)
    }

    private fun addContinueLearning() {
        val last = prefs.getString("last_course", null)
        val course = playlists.find { it.title == last } ?: return

        heading(content, "Continue Learning", "Pick up where you left off.")

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel, 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        card.addView(txt(course.icon, 35f))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(8), 0)
        }

        details.addView(txt(course.title, 15f, white, true))
        details.addView(txt(course.category + " COURSE", 10f, lime, true))

        card.addView(details, LinearLayout.LayoutParams(0, -2, 1f))

        card.addView(
            button("RESUME") { openPlaylist(course) }
        )

        content.addView(card)
    }

    // ==================================================
    // QUICK ACTIONS
    // ==================================================

    private fun addQuickActions() {
        heading(content, "Your Learning Hub")

        val actions = listOf(
            Triple("🎯", "Daily Challenge", "Challenge"),
            Triple("🧠", "Quiz Practice", "Quiz"),
            Triple("🏆", "Leaderboard", "Leaderboard"),
            Triple("🎓", "Certificates", "Certificates"),
            Triple("🔔", "Notifications", "Notifications"),
            Triple("📈", "My Progress", "Progress"),
            Triple("🚀", "GG Career Hub", "Career Hub")
        )

        actions.chunked(2).forEach { rowItems ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            rowItems.forEach { item ->

                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = rounded(panel, 16)
                    setPadding(dp(13), dp(12), dp(8), dp(12))

                    setOnClickListener {
                        when (item.third) {
                            "Challenge" -> showDailyChallenge()
                            "Quiz" -> showQuiz()
                            else -> showPage(item.third)
                        }
                    }
                }

                card.addView(txt(item.first, 24f))
                space(card, 5)
                card.addView(txt(item.second, 12f, white, true))

                val params = LinearLayout.LayoutParams(0, dp(88), 1f)
                params.setMargins(dp(4), dp(4), dp(4), dp(4))
                row.addView(card, params)
            }

            if (rowItems.size == 1) {
                row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
            }

            content.addView(row)
        }
    }

    // ==================================================
    // CATEGORY CHIPS
    // ==================================================

    private fun addCategoryChips() {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->

            val selected = selectedCategory == category

            val chip = TextView(this).apply {
                text = category
                textSize = 12f
                gravity = Gravity.CENTER
                setTypeface(null, Typeface.BOLD)
                setTextColor(if (selected) bg else muted)
                background = if (selected) rounded(lime, 25)
                else rounded(panel, 25)
                setPadding(dp(15), dp(10), dp(15), dp(10))

                setOnClickListener {
                    selectedCategory = category
                    showPage("Explore")
                }
            }

            val params = LinearLayout.LayoutParams(-2, -2)
            params.rightMargin = dp(8)
            row.addView(chip, params)
        }

        horizontal.addView(row)
        content.addView(horizontal)
        space(content, 12)
    }

    // ==================================================
    // EXPLORE
    // ==================================================

    private fun buildExplore() {
        heading(
            content,
            "Explore All Courses",
            "${playlists.size} learning playlists available"
        )

        addCategoryChips()
        addCourseList()
    }

    private fun addCourseList(list: List<GGPlaylist> = playlists) {
        val filtered = list.filter { course ->

            val categoryMatch =
                selectedCategory == "All" ||
                    course.category == selectedCategory

            val searchMatch =
                searchText.isBlank() ||
                    course.title.contains(searchText, true) ||
                    course.description.contains(searchText, true)

            categoryMatch && searchMatch
        }

        if (filtered.isEmpty()) {
            content.addView(
                txt("No courses found. Try another search.", 14f, muted)
            )
            return
        }

        filtered.forEach { addCourseCard(it) }
    }

    // ==================================================
    // COURSE THUMBNAILS
    // ==================================================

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

    // ==================================================
    // COURSE CARD
    // ==================================================

    private fun addCourseCard(course: GGPlaylist) {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 19)
            setPadding(dp(11), dp(11), dp(11), dp(12))
            elevation = dp(3).toFloat()
        }

        val frame = FrameLayout(this).apply {
            background = gradient(
                Color.rgb(49, 70, 41),
                Color.rgb(23, 36, 28),
                16
            )
        }

        val imageId = thumbnailRes(course)

        if (imageId != 0) {

            val image = ImageView(this).apply {
                setImageResource(imageId)
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = course.title
            }

            frame.addView(image, FrameLayout.LayoutParams(-1, -1))

        } else {

            val fallback = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
            }

            fallback.addView(txt(course.icon, 43f))
            fallback.addView(
                txt(course.title.uppercase(), 16f, white, true)
            )
            fallback.addView(
                txt(
                    "CODEWITHGG / ${course.category.uppercase()}",
                    9f,
                    lime,
                    true
                )
            )

            frame.addView(fallback, FrameLayout.LayoutParams(-1, -1))
        }

        val overlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = GradientDrawable(
                GradientDrawable.Orientation.BOTTOM_TOP,
                intArrayOf(
                    Color.argb(220, 5, 8, 7),
                    Color.TRANSPARENT
                )
            )
        }

        overlay.addView(txt(course.title, 19f, white, true))
        overlay.addView(
            txt(
                "CODEWITHGG • ${course.category.uppercase()}",
                9f,
                lime,
                true
            )
        )

        frame.addView(overlay, FrameLayout.LayoutParams(-1, -1))

        val play = TextView(this).apply {
            text = "▶"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(bg)
            background = rounded(lime, 40)
            elevation = dp(5).toFloat()
            setOnClickListener { openPlaylist(course) }
        }

        val playParams = FrameLayout.LayoutParams(dp(49), dp(49))
        playParams.gravity = Gravity.CENTER
        frame.addView(play, playParams)

        card.addView(frame, LinearLayout.LayoutParams(-1, dp(180)))

        space(card, 12)
        card.addView(txt(course.title, 17f, white, true))
        space(card, 4)
        card.addView(txt(course.description, 12f, muted))
        space(card, 12)

        val completed = isCompleted(course)

        card.addView(
            txt(
                if (completed) "✓ COURSE COMPLETED"
                else "YOUR LEARNING PROGRESS",
                9f,
                if (completed) lime else muted,
                true
            )
        )

        val progress = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            this.progress = if (completed) 100 else 0
            progressTintList = ColorStateList.valueOf(lime)
            progressBackgroundTintList = ColorStateList.valueOf(panel2)
        }

        val progressParams = LinearLayout.LayoutParams(-1, dp(5))
        progressParams.topMargin = dp(7)
        card.addView(progress, progressParams)

        space(card, 12)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        actions.addView(
            button(
                if (completed) "WATCH AGAIN" else "START LEARNING"
            ) {
                openPlaylist(course)
            },
            LinearLayout.LayoutParams(0, dp(43), 1f)
        )

        val bookmark = button(
            if (isSaved(course)) "★" else "☆",
            panel2,
            lime
        ) {
            toggleSaved(course)
            showPage(currentPage)
        }

        val bookmarkParams = LinearLayout.LayoutParams(dp(47), dp(43))
        bookmarkParams.leftMargin = dp(7)
        actions.addView(bookmark, bookmarkParams)

        val done = button(
            if (completed) "✓" else "DONE",
            panel2,
            if (completed) lime else white
        ) {
            setCompleted(course, !completed)
            showPage(currentPage)
        }

        val doneParams = LinearLayout.LayoutParams(-2, dp(43))
        doneParams.leftMargin = dp(7)
        actions.addView(done, doneParams)

        card.addView(actions)

        val cardParams = LinearLayout.LayoutParams(-1, -2)
        cardParams.bottomMargin = dp(15)
        content.addView(card, cardParams)
    }

    // ==================================================
    // YOUTUBE
    // ==================================================

    private fun openPlaylist(course: GGPlaylist) {

        prefs.edit()
            .putString("last_course", course.title)
            .apply()

        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(course.url))
            )
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Unable to open YouTube",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openYoutubeSearch(query: String) {
        val url =
            "https://www.youtube.com/results?search_query=" +
                Uri.encode("CodeWithGG $query")

        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Unable to open YouTube",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ==================================================
    // SAVED COURSES AND COMPLETION
    // ==================================================

    private fun isSaved(course: GGPlaylist): Boolean {
        return prefs.getStringSet(
            "saved_courses",
            emptySet()
        )?.contains(course.title) == true
    }

    private fun toggleSaved(course: GGPlaylist) {
        val saved = prefs.getStringSet(
            "saved_courses",
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        if (saved.contains(course.title)) {
            saved.remove(course.title)
            Toast.makeText(
                this,
                "Removed from saved courses",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            saved.add(course.title)
            Toast.makeText(
                this,
                "Course saved successfully",
                Toast.LENGTH_SHORT
            ).show()
        }

        prefs.edit()
            .putStringSet("saved_courses", saved)
            .apply()
    }

    private fun isCompleted(course: GGPlaylist): Boolean {
        return prefs.getStringSet(
            "completed_courses",
            emptySet()
        )?.contains(course.title) == true
    }

    private fun setCompleted(
        course: GGPlaylist,
        completed: Boolean
    ) {
        val set = prefs.getStringSet(
            "completed_courses",
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        if (completed) {
            set.add(course.title)
            Toast.makeText(
                this,
                "Course marked completed!",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            set.remove(course.title)
        }

        prefs.edit()
            .putStringSet("completed_courses", set)
            .apply()
    }

    // ==================================================
    // SEARCH
    // ==================================================

    private fun showSearchDialog() {

        val input = EditText(this).apply {
            hint = "Search Python, Java, SQL..."
            setTextColor(white)
            setHintTextColor(muted)
            setSingleLine(true)
        }

        val wrapper = LinearLayout(this).apply {
            setPadding(dp(20), dp(8), dp(20), dp(4))
            addView(input)
        }

        AlertDialog.Builder(this)
            .setTitle("Search CodeWithGG")
            .setView(wrapper)
            .setPositiveButton("Search") { _, _ ->
                searchText = input.text.toString().trim()
                selectedCategory = "All"
                showPage("Explore")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ==================================================
    // SHORTS
    // ==================================================

    private fun buildShorts() {
        heading(
            content,
            "CodeWithGG Shorts",
            "Quick concepts. Practical coding. Fast learning."
        )

        val topics = listOf(
            "Python Tips",
            "SQL Quick Queries",
            "Java Concepts",
            "HTML & CSS Tricks",
            "JavaScript Shorts",
            "Interview Questions",
            "Logical Programs"
        )

        topics.forEach { topic ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(panel, 16)
                setPadding(dp(16), dp(16), dp(16), dp(16))
                setOnClickListener { openYoutubeSearch(topic) }
            }

            row.addView(txt("▶", 22f, lime, true))

            row.addView(
                txt(topic, 14f, white, true).apply {
                    setPadding(dp(13), 0, 0, 0)
                },
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            row.addView(txt("→", 19f, muted))

            val params = LinearLayout.LayoutParams(-1, dp(62))
            params.bottomMargin = dp(10)
            content.addView(row, params)
        }
    }

    // ==================================================
    // MY LEARNING
    // ==================================================

    private fun buildLearning() {
        heading(
            content,
            "My Learning",
            "Your personal learning dashboard."
        )

        val saved = playlists.filter { isSaved(it) }
        val completed = playlists.filter { isCompleted(it) }

        addStat("Saved Courses", saved.size.toString(), "★")
        space(content, 10)
        addStat("Completed Courses", completed.size.toString(), "✓")

        heading(content, "Saved Courses")

        if (saved.isEmpty()) {
            content.addView(
                txt(
                    "No saved courses yet. Tap ☆ on a course to save it.",
                    13f,
                    muted
                )
            )
        } else {
            saved.forEach { addCourseCard(it) }
        }

        heading(content, "Recently Opened")

        val last = prefs.getString("last_course", null)
        val course = playlists.find { it.title == last }

        if (course != null) {
            addCourseCard(course)
        } else {
            content.addView(
                txt(
                    "Your recently opened courses will appear here.",
                    13f,
                    muted
                )
            )
        }

        space(content, 12)

        content.addView(
            button("VIEW ALL COURSES  →") {
                selectedCategory = "All"
                searchText = ""
                showPage("Explore")
            }
        )
    }

    private fun addStat(label: String, value: String, icon: String) {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel, 17)
            setPadding(dp(16), dp(15), dp(16), dp(15))
        }

        card.addView(txt(icon, 27f, lime, true))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), 0, 0, 0)
        }

        details.addView(txt(label, 12f, muted))
        details.addView(txt(value, 23f, white, true))

        card.addView(details)
        content.addView(card)
    }

    // ==================================================
    // PROFILE
    // ==================================================

    private fun buildProfile() {

        val profile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(panel, 23)
            setPadding(dp(20), dp(24), dp(20), dp(24))
        }

        val creatorId = resources.getIdentifier(
            "creator_yellow_shirt",
            "drawable",
            packageName
        )

        if (creatorId != 0) {

            val photo = ImageView(this).apply {
                setImageResource(creatorId)
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = rounded(panel2, 60)
                clipToOutline = true
            }

            profile.addView(
                photo,
                LinearLayout.LayoutParams(dp(105), dp(105))
            )

        } else {

            val logoFrame = FrameLayout(this).apply {
                background = rounded(lime, 30)
            }

            val logoId = resources.getIdentifier(
                "codewithgg_logo",
                "drawable",
                packageName
            )

            if (logoId != 0) {

                val image = ImageView(this).apply {
                    setImageResource(logoId)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                }

                logoFrame.addView(
                    image,
                    FrameLayout.LayoutParams(-1, -1)
                )

            } else {

                logoFrame.addView(
                    txt("GG", 35f, bg, true).apply {
                        gravity = Gravity.CENTER
                    },
                    FrameLayout.LayoutParams(-1, -1)
                )
            }

            profile.addView(
                logoFrame,
                LinearLayout.LayoutParams(dp(100), dp(100))
            )
        }

        space(profile, 15)
        profile.addView(txt("CodeWithGG - Dr. Gopalsing Girase", 23f, white, true))
        profile.addView(
            txt("LEARN • PRACTICE • BUILD", 11f, lime, true)
        )

        space(profile, 10)

        profile.addView(
            txt(
                "Welcome to your developer & tester journey!",
                12f,
                muted
            )
        )

        content.addView(profile)

        space(content, 18)
        heading(content, "Account & App")

        addMenuItem("🚀   GG Career Hub") {
            showPage("Career Hub")
        }

        addMenuItem("📈   My Progress") {
            showPage("Progress")
        }

        addMenuItem("★   Saved Courses") {
            showPage("Saved")
        }

        addMenuItem("🎓   Certificates") {
            showPage("Certificates")
        }

        addMenuItem("🏆   Leaderboard") {
            showPage("Leaderboard")
        }

        addMenuItem("🔔   Notifications") {
            showPage("Notifications")
        }

        heading(content, "About CodeWithGG")

        content.addView(
            txt(
                "Learn programming with CodeWithGG, Ready to level up your coding skills? CodeWithGG brings you easy-to-follow tutorials, practical examples, and real-world hands-on Corporate & Industrial projects. For details, get in touch with 📞 Dr. Gopalsing Girase: +91-7709373709.",
                13f,
                muted
            )
        )

        space(content, 15)

        addMenuItem("Share CodeWithGG App") {
            shareApp()
        }
    }

    private fun addMenuItem(
        label: String,
        action: () -> Unit
    ) {
        val item = TextView(this).apply {
            text = label
            textSize = 14f
            setTextColor(white)
            background = rounded(panel, 15)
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
                "Learn programming with CodeWithGG! Explore our tutorials and practical projects."
            )
        }

        startActivity(
            Intent.createChooser(send, "Share CodeWithGG")
        )
    }

    // ==================================================
    // PROGRESS
    // ==================================================

    private fun buildProgress() {

        heading(
            content,
            "My Learning Progress",
            "Track your course completion."
        )

        val completed = playlists.count { isCompleted(it) }
        val total = playlists.size
        val percentage = completed * 100 / total

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 20)
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        card.addView(txt("OVERALL COMPLETION", 11f, lime, true))
        space(card, 8)
        card.addView(txt("$percentage%", 40f, white, true))
        card.addView(
            txt("$completed of $total courses completed", 13f, muted)
        )

        val bar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progress = percentage
            progressTintList = ColorStateList.valueOf(lime)
            progressBackgroundTintList = ColorStateList.valueOf(panel2)
        }

        val params = LinearLayout.LayoutParams(-1, dp(8))
        params.topMargin = dp(14)
        card.addView(bar, params)

        content.addView(card)

        heading(content, "Course Completion")

        playlists.forEach { course ->

            val done = isCompleted(course)

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(panel, 14)
                setPadding(dp(13), dp(14), dp(13), dp(14))
            }

            row.addView(
                txt(course.title, 12f, white, true),
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            row.addView(
                txt(
                    if (done) "✓ DONE" else "PENDING",
                    10f,
                    if (done) lime else muted,
                    true
                )
            )

            val rowParams = LinearLayout.LayoutParams(-1, -2)
            rowParams.bottomMargin = dp(8)
            content.addView(row, rowParams)
        }
    }

    // ==================================================
    // CERTIFICATES
    // ==================================================

    private fun buildCertificates() {

        heading(
            content,
            "My Certificates",
            "Your completed learning achievements."
        )

        content.addView(
            txt(
                "Complete a course and mark it as done to see it listed here.",
                13f,
                muted
            )
        )

        space(content, 15)

        val completed = playlists.filter { isCompleted(it) }

        if (completed.isEmpty()) {
            content.addView(
                txt(
                    "No completed courses yet. Start learning today!",
                    14f,
                    muted
                )
            )
        }

        completed.forEach { course ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = rounded(panel, 20)
                setPadding(dp(20), dp(22), dp(20), dp(22))
            }

            card.addView(txt("🎓", 38f))
            card.addView(
                txt("CERTIFICATE OF COMPLETION", 12f, lime, true)
            )

            space(card, 10)

            card.addView(txt(course.title, 20f, white, true))
            card.addView(txt("CodeWithGG Learning", 12f, muted))

            space(card, 15)

            card.addView(
                button("SHARE ACHIEVEMENT") {

                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "I completed ${course.title} on CodeWithGG!"
                        )
                    }

                    startActivity(
                        Intent.createChooser(share, "Share achievement")
                    )
                }
            )

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(13)
            content.addView(card, params)
        }
    }

    // ==================================================
    // LEADERBOARD
    // ==================================================

    private fun buildLeaderboard() {

        heading(
            content,
            "Leaderboard",
            "Your local learning points."
        )

        content.addView(
            txt(
                "This is a local demonstration leaderboard, not a live shared ranking.",
                12f,
                muted
            )
        )

        space(content, 14)

        val points = prefs.getInt("points", 0)
        val attempts = prefs.getInt("quiz_attempts", 0)

        val entries = listOf(
            "CodeWithGG Learner" to points,
            "Practice Champion" to 120,
            "Learning Explorer" to 90,
            "Coding Star" to 70
        ).sortedByDescending { it.second }

        entries.forEachIndexed { index, entry ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(panel, 15)
                setPadding(dp(15), dp(16), dp(15), dp(16))
            }

            row.addView(txt("#${index + 1}", 17f, lime, true))

            row.addView(
                txt(entry.first, 13f, white, true).apply {
                    setPadding(dp(12), 0, 0, 0)
                },
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            row.addView(txt("${entry.second} pts", 12f, lime, true))

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(9)
            content.addView(row, params)
        }

        space(content, 10)
        content.addView(txt("Quiz attempts: $attempts", 13f, muted))
    }

    // ==================================================
    // NOTIFICATIONS
    // ==================================================

    private fun buildNotifications() {

        heading(
            content,
            "Notifications",
            "Updates from your learning."
        )

        val notices = listOf(
            "Welcome to CodeWithGG! Start exploring your courses.",
            "Try the Daily Challenge to earn learning points.",
            "Practice regularly and track your course progress.",
            "Explore Live Projects to improve your practical skills."
        )

        notices.forEach { notice ->

            val card = TextView(this).apply {
                text = "✦   $notice"
                textSize = 13f
                setTextColor(white)
                background = rounded(panel, 16)
                setPadding(dp(16), dp(18), dp(16), dp(18))
            }

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(10)
            content.addView(card, params)
        }
    }

    // ==================================================
    // DAILY CHALLENGE
    // ==================================================

    private fun showDailyChallenge() {

        val options = arrayOf(
            "class",
            "def",
            "function",
            "method"
        )

        AlertDialog.Builder(this)
            .setTitle("🎯 Daily Coding Challenge")
            .setMessage(
                "Which Python keyword is used to define a function?"
            )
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
                        "Correct answer: def",
                        Toast.LENGTH_LONG
                    ).show()
                }

                dialog.dismiss()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    // ==================================================
    // QUIZ
    // ==================================================

    private fun showQuiz() {

        val questions = listOf(
            Triple(
                "Which language is used for Android development?",
                listOf("Kotlin", "HTML", "CSS", "SQL"),
                0
            ),
            Triple(
                "Which SQL command retrieves records?",
                listOf("UPDATE", "SELECT", "DELETE", "INSERT"),
                1
            ),
            Triple(
                "Which keyword defines a Python function?",
                listOf("def", "var", "func", "new"),
                0
            ),
            Triple(
                "Which technology styles web pages?",
                listOf("HTML", "CSS", "SQL", "Python"),
                1
            ),
            Triple(
                "Which tool is commonly used for containers?",
                listOf("Docker", "Excel", "PowerPoint", "Word"),
                0
            )
        )

        var index = 0
        var score = 0

        fun showQuestion() {

            if (index >= questions.size) {

                prefs.edit()
                    .putInt(
                        "quiz_attempts",
                        prefs.getInt("quiz_attempts", 0) + 1
                    )
                    .apply()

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

            val question = questions[index]

            AlertDialog.Builder(this)
                .setTitle("Quiz ${index + 1}/${questions.size}")
                .setMessage(question.first)
                .setSingleChoiceItems(
                    question.second.toTypedArray(),
                    -1
                ) { dialog, selected ->

                    if (selected == question.third) score++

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

    // ==================================================
    // POINTS
    // ==================================================

    private fun addPoints(value: Int) {
        val current = prefs.getInt("points", 0)

        prefs.edit()
            .putInt("points", current + value)
            .apply()
    }

    // ==================================================
    // SAVED COURSES
    // ==================================================

    private fun buildSaved() {

        heading(
            content,
            "Saved Courses",
            "Your bookmarked learning playlists."
        )

        val saved = playlists.filter { isSaved(it) }

        if (saved.isEmpty()) {
            content.addView(
                txt("You haven't saved any courses yet.", 14f, muted)
            )
        } else {
            saved.forEach { addCourseCard(it) }
        }
    }

    // ==================================================
    // GG CAREER HUB
    // ==================================================

    private fun buildCareerHub() {

        heading(
            content,
            "GG Career Hub 🚀",
            "Your roadmap from learner to professional developer."
        )

        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradient(
                Color.rgb(53, 75, 31),
                Color.rgb(22, 35, 25),
                22
            )
            setPadding(dp(19), dp(20), dp(19), dp(20))
        }

        banner.addView(
            txt("YOUR FUTURE STARTS HERE", 11f, lime, true)
        )

        space(banner, 8)

        banner.addView(
            txt(
                "Learn Skills.\nBuild Projects.\nGet Career Ready.",
                25f,
                white,
                true
            )
        )

        space(banner, 10)

        banner.addView(
            txt(
                "Choose your career path and follow your learning roadmap.",
                13f,
                white
            )
        )

        content.addView(banner)
        space(content, 12)

        heading(content, "Explore Career Paths")

        val careers = listOf(
            Triple(
                "🐍",
                "Python Developer",
                "Python, OOP, SQL, Flask, Projects"
            ),
            Triple(
                "☕",
                "Java Developer",
                "Core Java, OOP, JDBC, Spring, Projects"
            ),
            Triple(
                "📊",
                "Data Analyst",
                "Excel, SQL, Python, Power BI"
            ),
            Triple(
                "⚙️",
                "DevOps Engineer",
                "Linux, Git, Docker, Jenkins, AWS"
            ),
            Triple(
                "🌐",
                "Web Developer",
                "HTML, CSS, JavaScript, React, Node.js"
            )
        )

        careers.forEach { career ->

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(panel, 17)
                setPadding(dp(14), dp(15), dp(14), dp(15))
            }

            card.addView(txt(career.first, 31f))

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, dp(8), 0)
            }

            details.addView(txt(career.second, 15f, white, true))
            details.addView(txt(career.third, 10f, muted))

            card.addView(
                details,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            card.addView(txt("→", 22f, lime, true))

            card.setOnClickListener {
                showCareerRoadmap(career.second, career.third)
            }

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(10)
            content.addView(card, params)
        }

        heading(content, "GG Developer Tools")

        addCareerTool(
            "💻",
            "GG Code Playground",
            "Explore and copy coding examples."
        ) {
            showCodePlayground()
        }

        addCareerTool(
            "🧠",
            "GG Interview Master",
            "Practice technical interview questions."
        ) {
            showInterviewMaster()
        }

        addCareerTool(
            "🏆",
            "GG Achievements",
            "See your learning milestones."
        ) {
            showGGAchievements()
        }

        addCareerTool(
            "🔥",
            "GG Project Showcase",
            "Explore practical development projects."
        ) {
            openPlaylist(
                playlists.first { it.title == "Live Projects" }
            )
        }
    }

    private fun addCareerTool(
        icon: String,
        title: String,
        description: String,
        action: () -> Unit
    ) {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel, 16)
            setPadding(dp(15), dp(15), dp(15), dp(15))
            setOnClickListener { action() }
        }

        card.addView(txt(icon, 27f))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }

        details.addView(txt(title, 14f, white, true))
        details.addView(txt(description, 11f, muted))

        card.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        card.addView(txt("→", 20f, lime, true))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(9)
        content.addView(card, params)
    }

    // ==================================================
    // GG CAREER ROADMAP
    // ==================================================

    private fun showCareerRoadmap(
        title: String,
        description: String
    ) {

        val roadmap = when (title) {

            "Python Developer" -> listOf(
                "Python Fundamentals",
                "Variables and Data Types",
                "Conditions and Loops",
                "Functions and OOP",
                "File Handling",
                "MySQL and Database",
                "Flask or Django",
                "Build a Python Project"
            )

            "Java Developer" -> listOf(
                "Java Fundamentals",
                "OOP Concepts",
                "Arrays and Collections",
                "Exception Handling",
                "JDBC and MySQL",
                "Multithreading",
                "Spring Framework",
                "Build a Java Project"
            )

            "Data Analyst" -> listOf(
                "Excel Fundamentals",
                "Advanced Excel",
                "SQL Queries",
                "Python and Pandas",
                "Data Cleaning",
                "Data Visualization",
                "Power BI Dashboard",
                "Build an Analytics Project"
            )

            "DevOps Engineer" -> listOf(
                "Linux Fundamentals",
                "Git and GitHub",
                "Networking Basics",
                "Docker",
                "Jenkins and CI/CD",
                "AWS Fundamentals",
                "Ansible",
                "Terraform"
            )

            else -> listOf(
                "HTML Fundamentals",
                "CSS and Responsive Design",
                "JavaScript",
                "DOM Manipulation",
                "React JS",
                "Node.js",
                "Database Integration",
                "Build a Full Stack Project"
            )
        }

        val savedKey = "roadmap_$title"

        val completed = prefs.getStringSet(
            savedKey,
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 20)
            setPadding(dp(17), dp(17), dp(17), dp(17))
        }

        layout.addView(txt("🚀 $title", 21f, lime, true))
        space(layout, 5)
        layout.addView(txt(description, 12f, muted))
        space(layout, 12)

        val progressText = txt(
            "${completed.size}/${roadmap.size} milestones completed",
            12f,
            white,
            true
        )

        layout.addView(progressText)

        val progress = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = roadmap.size
            this.progress = completed.size
            progressTintList = ColorStateList.valueOf(lime)
            progressBackgroundTintList = ColorStateList.valueOf(panel2)
        }

        val progressParams = LinearLayout.LayoutParams(-1, dp(7))
        progressParams.topMargin = dp(10)
        layout.addView(progress, progressParams)

        space(layout, 15)

        roadmap.forEachIndexed { index, step ->

            val check = CheckBox(this).apply {
                text = "${index + 1}. $step"
                textSize = 13f
                setTextColor(white)
                buttonTintList = ColorStateList.valueOf(lime)
                isChecked = completed.contains(step)

                setOnCheckedChangeListener { _, checked ->

                    if (checked) {
                        completed.add(step)
                    } else {
                        completed.remove(step)
                    }

                    prefs.edit()
                        .putStringSet(savedKey, completed.toSet())
                        .apply()

                    progress.progress = completed.size

                    progressText.text =
                        "${completed.size}/${roadmap.size} milestones completed"
                }
            }

            layout.addView(check)
        }

        AlertDialog.Builder(this)
            .setTitle("GG Career Roadmap")
            .setView(layout)
            .setPositiveButton("Done", null)
            .show()
    }

    // ==================================================
    // GG CODE PLAYGROUND
    // ==================================================

    private fun showCodePlayground() {

        val examples = arrayOf(
            "Python Hello World",
            "Python Even or Odd",
            "Python Factorial",
            "SQL SELECT Query",
            "HTML Basic Page"
        )

        val codes = arrayOf(
            """print("Hello, CodeWithGG!")""",

            """num = 10
if num % 2 == 0:
    print("Even")
else:
    print("Odd")""",

            """num = 5
fact = 1
for i in range(1, num + 1):
    fact *= i
print(fact)""",

            """SELECT *
FROM students
WHERE marks > 70;""",

            """<!DOCTYPE html>
<html>
<head>
    <title>CodeWithGG</title>
</head>
<body>
    <h1>Hello Developer!</h1>
</body>
</html>"""
        )

        var selected = 0

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(5))
        }

        layout.addView(
            txt("Select a coding example", 13f, muted)
        )

        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                examples
            )
        }

        layout.addView(spinner)

        val editor = EditText(this).apply {
            setText(codes[0])
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(lime)
            setHintTextColor(muted)
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(13), dp(13), dp(13), dp(13))
            background = rounded(Color.rgb(8, 12, 10), 14)
            minLines = 8
        }

        val editorParams = LinearLayout.LayoutParams(-1, dp(220))
        editorParams.topMargin = dp(12)
        layout.addView(editor, editorParams)

        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selected = position
                    editor.setText(codes[position])
                }
            }

        AlertDialog.Builder(this)
            .setTitle("💻 GG Code Playground")
            .setView(layout)
            .setPositiveButton("Copy Code") { _, _ ->

                val clipboard = getSystemService(
                    CLIPBOARD_SERVICE
                ) as ClipboardManager

                clipboard.setPrimaryClip(
                    ClipData.newPlainText(
                        "CodeWithGG Code",
                        editor.text.toString()
                    )
                )

                Toast.makeText(
                    this,
                    "Code copied!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNeutralButton("YouTube Tutorial") { _, _ ->
                openYoutubeSearch(examples[selected])
            }
            .setNegativeButton("Close", null)
            .show()
    }

    // ==================================================
    // GG INTERVIEW MASTER
    // ==================================================

    private fun showInterviewMaster() {

        val questions = listOf(
            Triple(
                "What is Python?",
                "A high-level, interpreted programming language.",
                "Python"
            ),
            Triple(
                "What is OOP?",
                "Object-Oriented Programming. Its main concepts include encapsulation, inheritance, polymorphism and abstraction.",
                "Java / Python"
            ),
            Triple(
                "What is a primary key?",
                "A column or set of columns that uniquely identifies a record in a database table.",
                "SQL"
            ),
            Triple(
                "What is Git?",
                "A distributed version control system used to track source-code changes.",
                "DevOps"
            ),
            Triple(
                "What is an API?",
                "An interface that allows software applications to communicate with each other.",
                "Development"
            ),
            Triple(
                "What is software testing?",
                "The process of evaluating software to identify defects and verify expected behavior.",
                "Testing"
            )
        )

        var index = 0

        fun nextQuestion() {

            val q = questions[index]

            AlertDialog.Builder(this)
                .setTitle(
                    "GG Interview Master ${index + 1}/${questions.size}"
                )
                .setMessage(
                    "QUESTION\n\n${q.first}\n\n" +
                        "ANSWER\n\n${q.second}\n\n" +
                        "CATEGORY: ${q.third}"
                )
                .setPositiveButton("Next") { _, _ ->
                    index = (index + 1) % questions.size
                    nextQuestion()
                }
                .setNegativeButton("Close", null)
                .show()
        }

        nextQuestion()
    }

    // ==================================================
    // GG ACHIEVEMENTS
    // ==================================================

    private fun showGGAchievements() {

        val completed = playlists.count { isCompleted(it) }
        val points = prefs.getInt("points", 0)
        val attempts = prefs.getInt("quiz_attempts", 0)

        val achievements = listOf(
            Triple("🌱", "First Steps", completed >= 1),
            Triple("📚", "Learning Explorer", completed >= 5),
            Triple("🎓", "Course Champion", completed >= 10),
            Triple("🏆", "Master Learner", completed >= 20),
            Triple("🧠", "Quiz Starter", attempts >= 1),
            Triple("⭐", "100 Points Club", points >= 100)
        )

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(12))
        }

        layout.addView(
            txt("YOUR CODEWITHGG ACHIEVEMENTS", 12f, lime, true)
        )

        space(layout, 12)

        achievements.forEach { achievement ->

            val earned = achievement.third

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = rounded(panel, 15)
                setPadding(dp(13), dp(13), dp(13), dp(13))
            }

            row.addView(txt(achievement.first, 27f))

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, 0, 0)
            }

            details.addView(
                txt(achievement.second, 14f, white, true)
            )

            details.addView(
                txt(
                    if (earned) "ACHIEVEMENT UNLOCKED"
                    else "KEEP LEARNING TO UNLOCK",
                    9f,
                    if (earned) lime else muted,
                    true
                )
            )

            row.addView(
                details,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            row.addView(
                txt(
                    if (earned) "✓" else "🔒",
                    18f,
                    if (earned) lime else muted,
                    true
                )
            )

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(9)
            layout.addView(row, params)
        }

        AlertDialog.Builder(this)
            .setTitle("🏆 GG Achievements")
            .setView(layout)
            .setPositiveButton("Awesome!", null)
            .show()
    }

    // ==================================================
    // BACK BUTTON
    // ==================================================

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {

        when (currentPage) {
            "Home" -> super.onBackPressed()
            else -> showPage("Home")
        }
    }
}
