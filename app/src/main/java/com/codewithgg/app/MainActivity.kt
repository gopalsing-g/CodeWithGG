
package com.codewithgg.app

import android.app.Activity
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
import android.widget.Button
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
    val emoji: String,
    val description: String
) {
    val playlistId: String
        get() = Uri.parse(url).getQueryParameter("list") ?: ""
}

class MainActivity : Activity() {

    private val bg = Color.rgb(9, 12, 27)
    private val panel = Color.rgb(20, 26, 48)
    private val panel2 = Color.rgb(27, 35, 62)
    private val cyan = Color.rgb(0, 220, 255)
    private val purple = Color.rgb(145, 95, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 177, 204)

    private lateinit var pageContent: LinearLayout
    private lateinit var bottomBar: LinearLayout

    private var currentPage = "Home"
    private var selectedCategory = "All"

    private val prefs by lazy {
        getSharedPreferences("codewithgg_data", MODE_PRIVATE)
    }

    private val playlists = listOf(
        GGPlaylist("Python Programming", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN", "Programming", "🐍", "Learn Python programming from the basics."),
        GGPlaylist("SQL and Database", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF", "Database", "🗄️", "Learn SQL queries and database concepts."),
        GGPlaylist("DevOps", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED", "DevOps", "⚙️", "Explore DevOps tools and workflows."),
        GGPlaylist("SAP ABAP", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP", "Enterprise", "💼", "Learn SAP ABAP development."),
        GGPlaylist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL", "Programming", "🧩", "Improve programming logic and problem solving."),
        GGPlaylist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK", "Programming", "🔄", "Understand Create, Read, Update and Delete."),
        GGPlaylist("Software Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Testing", "🧪", "Explore software testing concepts."),
        GGPlaylist("Software Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV", "Programming", "💻", "Build software development skills."),
        GGPlaylist("Java Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Testing", "☕", "Explore Java testing concepts."),
        GGPlaylist("Java J2SE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78", "Programming", "☕", "Learn Java Standard Edition."),
        GGPlaylist("Java J2EE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5", "Programming", "🚀", "Learn enterprise Java development."),
        GGPlaylist("Data Analyst", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data", "📊", "Learn data analysis concepts and tools."),
        GGPlaylist("Data Science", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data", "🤖", "Explore data science and machine learning."),
        GGPlaylist("Web Development", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX", "Web", "🌐", "Build modern websites and web applications."),
        GGPlaylist("HTML", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-", "Web", "🧱", "Learn HTML structure and elements."),
        GGPlaylist("CSS", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV", "Web", "🎨", "Create beautiful web designs with CSS."),
        GGPlaylist("JavaScript", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj", "Web", "✨", "Learn interactive JavaScript programming."),
        GGPlaylist("React JS", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2", "Web", "⚛️", "Build user interfaces using React."),
        GGPlaylist("Express JS", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF", "Web", "🚂", "Build backend applications with Express."),
        GGPlaylist("MongoDB", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy", "Database", "🍃", "Learn MongoDB and NoSQL databases."),
        GGPlaylist("Live Projects", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT", "Projects", "🔥", "Explore practical development projects.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        pageContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(pageContent)
        }

        bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(5, 10, 5, 10)
            background = rounded(panel, 22)
        }

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                -1, 0, 1f
            )
        )

        root.addView(
            bottomBar,
            LinearLayout.LayoutParams(-1, 66).apply {
                setMargins(12, 4, 12, 12)
            }
        )

        setContentView(root)
        showPage("Home")
    }

    private fun showPage(page: String) {
        currentPage = page
        pageContent.removeAllViews()

        when (page) {
            "Home" -> buildHome()
            "Courses" -> buildCourses()
            "Learning" -> buildLearning()
            "Profile" -> buildProfile()
        }

        updateBottomBar()
    }

    private fun buildHome() {
        addHeader(pageContent)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 22)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(38, 48, 110),
                    Color.rgb(83, 45, 150),
                    Color.rgb(13, 126, 164)
                )
            ).apply {
                cornerRadius = 26f
            }
        }

        hero.addView(label("YOUR LEARNING JOURNEY STARTS HERE", 11, cyan, true))
        hero.addView(space(12))
        hero.addView(label("Learn. Build.\nGrow with GG.", 29, white, true))
        hero.addView(space(9))
        hero.addView(label("Practical programming tutorials and real-world skills.", 14, white, false))
        hero.addView(space(17))
        hero.addView(actionButton("Explore Courses  →") {
            showPage("Courses")
        })

        pageContent.addView(
            hero,
            marginParams(-1, -2, 16, 8, 16, 18)
        )

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        stats.addView(statCard("21", "PLAYLISTS"))
        stats.addView(spaceWidth(9))
        stats.addView(statCard("08+", "TOPICS"))
        stats.addView(spaceWidth(9))
        stats.addView(statCard("∞", "LEARNING"))

        pageContent.addView(
            stats,
            marginParams(-1, -2, 16, 0, 16, 20)
        )

        sectionTitle(pageContent, "Featured learning", "Handpicked courses for you")

        listOf(
            playlists[0],
            playlists[2],
            playlists[11],
            playlists[13]
        ).forEach {
            addCourseCard(pageContent, it)
        }

        sectionTitle(pageContent, "Explore all courses", "Choose your next skill")
        addCategoryStrip(pageContent)

        playlists.forEach {
            addCourseCard(pageContent, it)
        }

        pageContent.addView(space(24))
    }

    private fun buildCourses() {
        addHeader(pageContent)
        sectionTitle(pageContent, "Explore courses", "Find your next skill")

        val searchBox = EditText(this).apply {
            hint = "Search Python, SQL, Java, DevOps..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(18, 13, 18, 13)
            background = rounded(panel2, 16)
        }

        pageContent.addView(
            searchBox,
            marginParams(-1, -2, 16, 8, 16, 14)
        )

        addCategoryStrip(pageContent)

        val results = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        pageContent.addView(results)

        fun refreshResults(query: String) {
            results.removeAllViews()

            val filtered = playlists.filter {
                (selectedCategory == "All" || it.category == selectedCategory) &&
                    (
                        it.title.contains(query, true) ||
                        it.description.contains(query, true) ||
                        it.category.contains(query, true)
                    )
            }

            if (filtered.isEmpty()) {
                results.addView(
                    emptyCard("No courses found", "Try another search.")
                )
            }

            filtered.forEach {
                addCourseCard(results, it)
            }
        }

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                refreshResults(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        refreshResults("")
        pageContent.addView(space(24))
    }

    private fun buildLearning() {
        addHeader(pageContent)
        sectionTitle(pageContent, "My Learning", "Your saved and started courses")

        pageContent.addView(
            infoCard("BOOKMARKED COURSES", "${savedIds().size} courses saved")
        )

        pageContent.addView(
            infoCard("STARTED COURSES", "${startedIds().size} courses opened")
        )

        sectionTitle(pageContent, "Saved courses", "Your bookmarked tutorials")

        val savedCourses = playlists.filter {
            savedIds().contains(it.playlistId)
        }

        if (savedCourses.isEmpty()) {
            pageContent.addView(
                emptyCard(
                    "No saved courses yet",
                    "Tap the bookmark icon on any course to save it."
                )
            )
        } else {
            savedCourses.forEach {
                addCourseCard(pageContent, it)
            }
        }

        sectionTitle(pageContent, "Recently started", "Continue learning")

        val startedCourses = playlists.filter {
            startedIds().contains(it.playlistId)
        }

        if (startedCourses.isEmpty()) {
            pageContent.addView(
                emptyCard(
                    "Nothing started yet",
                    "Open a course to see it here."
                )
            )
        } else {
            startedCourses.forEach {
                addCourseCard(pageContent, it)
            }
        }

        pageContent.addView(space(24))
    }

    private fun buildProfile() {
        addHeader(pageContent)

        val profileCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 26, 20, 24)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(42, 42, 103),
                    Color.rgb(17, 110, 135)
                )
            ).apply {
                cornerRadius = 26f
            }
        }

        val logo = TextView(this).apply {
            text = "GG"
            textSize = 37f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.create(
                "sans-serif-black",
                Typeface.BOLD
            )
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(cyan, purple)
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(4, white)
            }
        }

        profileCard.addView(
            logo,
            LinearLayout.LayoutParams(105, 105)
        )

        profileCard.addView(space(14))
        profileCard.addView(label("CodeWithGG", 27, white, true))
        profileCard.addView(space(5))
        profileCard.addView(label("LEARN • PRACTICE • BUILD", 11, cyan, true))
        profileCard.addView(space(12))
        profileCard.addView(
            label(
                "Your personal programming learning space",
                13,
                white,
                false
            )
        )

        pageContent.addView(
            profileCard,
            marginParams(-1, -2, 16, 8, 16, 20)
        )

        sectionTitle(pageContent, "Your profile", "Learner information")

        pageContent.addView(
            infoCard("PROFILE NAME", "CodeWithGG Learner")
        )

        pageContent.addView(
            infoCard("LEARNING PLATFORM", "CodeWithGG")
        )

        pageContent.addView(
            infoCard("AVAILABLE PLAYLISTS", "${playlists.size} tutorials")
        )

        sectionTitle(pageContent, "Your activity", "Keep learning every day")

        pageContent.addView(
            infoCard("SAVED COURSES", "${savedIds().size}")
        )

        pageContent.addView(
            infoCard("STARTED COURSES", "${startedIds().size}")
        )

        sectionTitle(pageContent, "About CodeWithGG", "Learn practical technology skills")

        pageContent.addView(
            infoCard(
                "OUR PURPOSE",
                "Programming, projects and career-focused learning."
            )
        )

        pageContent.addView(
            actionButton("Share CodeWithGG App") {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Learn programming with CodeWithGG! Explore tutorials and practical courses."
                    )
                }

                startActivity(
                    Intent.createChooser(sendIntent, "Share CodeWithGG")
                )
            },
            marginParams(-1, -2, 16, 18, 16, 20)
        )

        pageContent.addView(space(24))
    }

    private fun addHeader(parent: LinearLayout) {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 20, 18, 14)
        }

        val logo = TextView(this).apply {
            text = "GG"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(cyan, purple)
            ).apply {
                cornerRadius = 15f
            }
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(48, 48)
        )

        header.addView(spaceWidth(11))

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(label("CodeWithGG", 19, white, true))
        brand.addView(label("YOUR TECH LEARNING HUB", 9, muted, true))

        header.addView(brand)

        val spacer = View(this)

        header.addView(
            spacer,
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        header.addView(label("●", 15, cyan, true))

        parent.addView(header)
    }

    private fun addCategoryStrip(parent: LinearLayout) {
        val categories = listOf(
            "All",
            "Programming",
            "Web",
            "Database",
            "Data",
            "DevOps",
            "Testing",
            "Enterprise",
            "Projects"
        )

        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(16, 4, 16, 12)
        }

        categories.forEach { category ->
            val chip = TextView(this).apply {
                text = category
                textSize = 12f
                gravity = Gravity.CENTER
                setPadding(16, 10, 16, 10)

                setTextColor(
                    if (selectedCategory == category) bg else white
                )

                background = rounded(
                    if (selectedCategory == category) cyan else panel2,
                    30
                )

                setOnClickListener {
                    selectedCategory = category
                    showPage(currentPage)
                }
            }

            row.addView(
                chip,
                LinearLayout.LayoutParams(-2, -2).apply {
                    setMargins(0, 0, 8, 0)
                }
            )
        }

        horizontal.addView(row)
        parent.addView(horizontal)
    }

    private fun addCourseCard(
        parent: LinearLayout,
        item: GGPlaylist
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(13, 14, 13, 14)
            background = rounded(panel, 19)
            isClickable = true
            isFocusable = true

            setOnClickListener {
                openCourse(item)
            }
        }

        val icon = TextView(this).apply {
            text = item.emoji
            textSize = 28f
            gravity = Gravity.CENTER
            background = rounded(panel2, 16)
        }

        card.addView(
            icon,
            LinearLayout.LayoutParams(60, 60)
        )

        card.addView(spaceWidth(12))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        details.addView(
            label(item.title, 15, white, true)
        )

        details.addView(space(5))

        details.addView(
            label(item.description, 11, muted, false)
        )

        details.addView(space(7))

        details.addView(
            label(item.category.uppercase(), 9, cyan, true)
        )

        card.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val bookmark = TextView(this).apply {
            text = if (savedIds().contains(item.playlistId)) "★" else "☆"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(
                if (savedIds().contains(item.playlistId)) cyan else muted
            )
            setPadding(8, 8, 8, 8)

            setOnClickListener {
                toggleSaved(item)
                showPage(currentPage)
            }
        }

        card.addView(bookmark)

        parent.addView(
            card,
            marginParams(-1, -2, 16, 5, 16, 9)
        )

        card.startAnimation(
            AlphaAnimation(0.75f, 1f).apply {
                duration = 250
            }
        )
    }

    private fun openCourse(item: GGPlaylist) {
        if (item.playlistId.isBlank()) {
            Toast.makeText(
                this,
                "Playlist link is not valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val ids = startedIds().toMutableSet()
        ids.add(item.playlistId)

        prefs.edit()
            .putStringSet("started", ids)
            .apply()

        startActivity(
            Intent(this, GGVideoActivity::class.java).apply {
                putExtra("title", item.title)
                putExtra("url", item.url)
            }
        )
    }

    private fun toggleSaved(item: GGPlaylist) {
        val ids = savedIds().toMutableSet()

        if (ids.contains(item.playlistId)) {
            ids.remove(item.playlistId)
            Toast.makeText(
                this,
                "Removed from saved courses",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            ids.add(item.playlistId)
            Toast.makeText(
                this,
                "Course saved",
                Toast.LENGTH_SHORT
            ).show()
        }

        prefs.edit()
            .putStringSet("saved", ids)
            .apply()
    }

    private fun savedIds(): Set<String> {
        return prefs.getStringSet("saved", emptySet())?.toSet()
            ?: emptySet()
    }

    private fun startedIds(): Set<String> {
        return prefs.getStringSet("started", emptySet())?.toSet()
            ?: emptySet()
    }

    private fun updateBottomBar() {
        bottomBar.removeAllViews()

        listOf("Home", "Courses", "Learning", "Profile").forEach { page ->

            val selected = currentPage == page

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(5, 3, 5, 3)

                setOnClickListener {
                    showPage(page)
                }
            }

            val symbol = when (page) {
                "Home" -> "⌂"
                "Courses" -> "▤"
                "Learning" -> "♡"
                else -> "●"
            }

            item.addView(
                label(
                    symbol,
                    20,
                    if (selected) cyan else muted,
                    true
                )
            )

            item.addView(
                label(
                    page,
                    10,
                    if (selected) cyan else muted,
                    selected
                )
            )

            bottomBar.addView(
                item,
                LinearLayout.LayoutParams(0, -1, 1f)
            )
        }
    }

    private fun sectionTitle(
        parent: LinearLayout,
        title: String,
        subtitle: String
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 10, 17, 11)
        }

        box.addView(label(title, 20, white, true))
        box.addView(space(4))
        box.addView(label(subtitle, 12, muted, false))

        parent.addView(box)
    }

    private fun statCard(
        number: String,
        caption: String
    ): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(9, 14, 9, 14)
            background = rounded(panel, 17)
        }

        box.addView(label(number, 22, cyan, true))
        box.addView(space(4))
        box.addView(label(caption, 9, muted, true))

        return box.apply {
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
    }

    private fun infoCard(
        title: String,
        value: String
    ): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            background = rounded(panel, 16)
        }

        box.addView(label(title, 10, cyan, true))
        box.addView(space(6))
        box.addView(label(value, 14, white, true))

        return box.apply {
            layoutParams = marginParams(-1, -2, 16, 4, 16, 7)
        }
    }

    private fun emptyCard(
        title: String,
        message: String
    ): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 25, 20, 25)
            background = rounded(panel, 18)
        }

        box.addView(label(title, 16, white, true))
        box.addView(space(7))
        box.addView(label(message, 12, muted, false))

        return box.apply {
            layoutParams = marginParams(-1, -2, 16, 4, 16, 12)
        }
    }

    private fun actionButton(
        text: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            this.text = text
            textSize = 13f
            isAllCaps = false
            setTextColor(bg)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(cyan, 16)
            setPadding(18, 8, 18, 8)

            setOnClickListener {
                action()
            }
        }
    }

    private fun label(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)

            typeface = if (bold) {
                Typeface.DEFAULT_BOLD
            } else {
                Typeface.DEFAULT
            }
        }
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, height)
        }
    }

    private fun spaceWidth(width: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(width, 1)
        }
    }

    private fun marginParams(
        width: Int,
        height: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(width, height).apply {
            setMargins(left, top, right, bottom)
        }
    }
}
