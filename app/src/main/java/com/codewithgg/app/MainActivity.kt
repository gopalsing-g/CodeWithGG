
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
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
import android.view.animation.AccelerateDecelerateInterpolator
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
    val icon: String,
    val description: String
)

class MainActivity : Activity() {

    private val blue = Color.rgb(0, 220, 255)
    private val purple = Color.rgb(160, 90, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 180, 205)
    private val cardColor = Color.rgb(19, 23, 48)

    private lateinit var root: LinearLayout
    private lateinit var pageContent: LinearLayout

    private var currentPage = "Home"
    private var selectedCategory = "All"
    private var searchText = ""

    private val preferences by lazy {
        getSharedPreferences("codewithgg_data", MODE_PRIVATE)
    }

    private val savedItems = mutableSetOf<String>()
    private val startedItems = mutableSetOf<String>()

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

        savedItems.addAll(
            preferences.getStringSet("saved_courses", emptySet()) ?: emptySet()
        )

        startedItems.addAll(
            preferences.getStringSet("started_courses", emptySet()) ?: emptySet()
        )

        showPage("Home")
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun makeGradient(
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
            gravity = Gravity.CENTER_VERTICAL
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun makeButton(
        value: String,
        first: Int = Color.rgb(0, 160, 210),
        second: Int = Color.rgb(100, 55, 190)
    ): TextView {
        return makeText(value, 13f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(11), dp(15), dp(11))
            background = makeGradient(first, second, 14)
            isClickable = true
            isFocusable = true
        }
    }

    private fun makeCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = makeGradient(
                cardColor,
                Color.rgb(29, 32, 67),
                20
            )
            elevation = dp(4).toFloat()
        }
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(-1, dp(height))
        )
    }

    private fun addSection(
        parent: LinearLayout,
        heading: String,
        subtitle: String = ""
    ) {
        parent.addView(makeText(heading, 21f, white, true))
        if (subtitle.isNotEmpty()) {
            parent.addView(makeText(subtitle, 12f, muted))
        }
        addSpace(parent, 12)
    }

    private fun showPage(page: String) {
        currentPage = page

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(8))
            background = makeGradient(
                Color.rgb(7, 9, 24),
                Color.rgb(16, 12, 42),
                0
            )
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(8), dp(4), dp(12))
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }

        brand.addView(makeText("CODE WITH GG", 19f, blue, true))
        brand.addView(makeText("LEARN  •  BUILD  •  GROW", 9f, muted))
        header.addView(brand)

        val searchButton = makeButton("⌕")
        searchButton.textSize = 22f
        searchButton.setOnClickListener { showPage("Search") }
        header.addView(searchButton)

        root.addView(header)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        pageContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(4), 0, dp(20))
        }

        scroll.addView(pageContent)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        when (page) {
            "Home" -> showHome()
            "Courses" -> showCourses()
            "Learning" -> showLearning()
            "Profile" -> showProfile()
            "Search" -> showSearch()
        }

        root.addView(createBottomNavigation())
        setContentView(root)
    }

    private fun createBottomNavigation(): LinearLayout {
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(8), dp(4), dp(4))
            background = makeGradient(
                Color.rgb(22, 25, 53),
                Color.rgb(31, 23, 67),
                18
            )
        }

        val items = listOf(
            "Home" to "⌂",
            "Courses" to "▣",
            "Learning" to "★",
            "Profile" to "●"
        )

        items.forEach { (name, symbol) ->
            val active = currentPage == name

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(5), dp(4), dp(5))
                if (active) {
                    background = makeGradient(
                        Color.rgb(35, 85, 125),
                        Color.rgb(83, 45, 140),
                        12
                    )
                }
                setOnClickListener { showPage(name) }
            }

            item.addView(
                makeText(symbol, 21f, if (active) blue else muted, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            item.addView(
                makeText(name, 10f, if (active) white else muted, active).apply {
                    gravity = Gravity.CENTER
                }
            )

            nav.addView(item, LinearLayout.LayoutParams(0, dp(52), 1f))
        }

        return nav
    }

    private fun showHome() {
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(22))
            background = makeGradient(
                Color.rgb(19, 105, 155),
                Color.rgb(92, 43, 160),
                24
            )
        }

        hero.addView(makeText("WELCOME TO", 11f, white, true))
        addSpace(hero, 5)
        hero.addView(makeText("CODE WITH GG", 28f, white, true))
        addSpace(hero, 8)
        hero.addView(
            makeText(
                "Your journey from beginner to professional developer starts here.",
                13f,
                white
            )
        )
        addSpace(hero, 18)

        val explore = makeButton("EXPLORE COURSES  →")
        explore.setOnClickListener { showPage("Courses") }
        hero.addView(explore)

        pageContent.addView(hero)
        addSpace(pageContent, 20)

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addStat(stats, "21", "PLAYLISTS")
        addStat(stats, savedItems.size.toString(), "SAVED")
        addStat(stats, startedItems.size.toString(), "STARTED")

        pageContent.addView(stats)
        addSpace(pageContent, 24)

        addSection(pageContent, "🔥 Featured Learning", "Start learning popular topics")

        listOf(playlists[0], playlists[2], playlists[12]).forEach {
            addCourseCard(pageContent, it)
            addSpace(pageContent, 12)
        }

        addSection(pageContent, "🚀 Explore Categories")

        val categories = listOf(
            "Programming", "Web", "Data", "Database",
            "DevOps", "Testing", "Enterprise", "Projects"
        )

        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->
            val chip = makeButton(
                category,
                Color.rgb(40, 55, 105),
                Color.rgb(85, 48, 145)
            )

            chip.setOnClickListener {
                selectedCategory = category
                showPage("Courses")
            }

            row.addView(
                chip,
                LinearLayout.LayoutParams(-2, -2).apply {
                    marginEnd = dp(8)
                }
            )
        }

        horizontal.addView(row)
        pageContent.addView(horizontal)

        addSpace(pageContent, 24)
        addSection(pageContent, "⭐ Trending Tutorials")

        playlists.take(6).forEach {
            addCourseCard(pageContent, it)
            addSpace(pageContent, 12)
        }

        val all = makeButton("VIEW ALL 21 PLAYLISTS")
        all.setOnClickListener {
            selectedCategory = "All"
            showPage("Courses")
        }
        pageContent.addView(all)
    }

    private fun addStat(
        parent: LinearLayout,
        number: String,
        label: String
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(12), dp(5), dp(12))
            background = makeGradient(
                Color.rgb(25, 32, 68),
                Color.rgb(39, 29, 75),
                14
            )
        }

        box.addView(
            makeText(number, 21f, blue, true).apply {
                gravity = Gravity.CENTER
            }
        )

        box.addView(
            makeText(label, 9f, muted, true).apply {
                gravity = Gravity.CENTER
            }
        )

        parent.addView(
            box,
            LinearLayout.LayoutParams(0, dp(70), 1f).apply {
                marginEnd = dp(6)
            }
        )
    }

    private fun showCourses() {
        addSection(pageContent, "📚 All Courses", "21 learning playlists available")

        val categories = listOf(
            "All", "Programming", "Web", "Data",
            "Database", "DevOps", "Enterprise", "Testing", "Projects"
        )

        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->
            val selected = selectedCategory == category

            val chip = makeButton(
                category,
                if (selected) Color.rgb(0, 160, 210) else Color.rgb(43, 48, 85),
                if (selected) Color.rgb(100, 55, 190) else Color.rgb(65, 45, 110)
            )

            chip.setOnClickListener {
                selectedCategory = category
                showPage("Courses")
            }

            row.addView(
                chip,
                LinearLayout.LayoutParams(-2, -2).apply {
                    marginEnd = dp(7)
                }
            )
        }

        horizontal.addView(row)
        pageContent.addView(horizontal)
        addSpace(pageContent, 16)

        val filtered = if (selectedCategory == "All") {
            playlists
        } else {
            playlists.filter { it.category == selectedCategory }
        }

        filtered.forEach {
            addCourseCard(pageContent, it)
            addSpace(pageContent, 12)
        }

        if (filtered.isEmpty()) {
            pageContent.addView(makeText("No courses found.", 14f, muted))
        }
    }

    private fun showLearning() {
        addSection(
            pageContent,
            "⭐ My Learning",
            "Your saved and recently started courses"
        )

        val saved = playlists.filter { savedItems.contains(it.title) }
        val started = playlists.filter { startedItems.contains(it.title) }

        addSection(pageContent, "Saved Courses")

        if (saved.isEmpty()) {
            pageContent.addView(
                makeText("No saved courses yet. Tap ☆ on a course to save it.", 13f, muted)
            )
        } else {
            saved.forEach {
                addCourseCard(pageContent, it)
                addSpace(pageContent, 12)
            }
        }

        addSpace(pageContent, 12)
        addSection(pageContent, "Recently Started")

        if (started.isEmpty()) {
            pageContent.addView(
                makeText("You haven't started a course yet.", 13f, muted)
            )
        } else {
            started.forEach {
                addCourseCard(pageContent, it)
                addSpace(pageContent, 12)
            }
        }
    }

    private fun showProfile() {
        val logoCard = makeCard().apply {
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(25), dp(20), dp(25))
        }

        val logo = TextView(this).apply {
            text = "GG"
            textSize = 38f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(0, 210, 255),
                    Color.rgb(115, 55, 220)
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(3), Color.WHITE)
            }
            elevation = dp(12).toFloat()
        }

        logoCard.addView(logo, LinearLayout.LayoutParams(dp(110), dp(110)))
        addSpace(logoCard, 14)

        logoCard.addView(
            makeText("CODE WITH GG", 25f, blue, true).apply {
                gravity = Gravity.CENTER
            }
        )

        logoCard.addView(
            makeText("LEARN  •  PRACTICE  •  BUILD", 11f, muted, true).apply {
                gravity = Gravity.CENTER
            }
        )

        addSpace(logoCard, 10)

        logoCard.addView(
            makeText("Your programming learning destination", 12f, white).apply {
                gravity = Gravity.CENTER
            }
        )

        pageContent.addView(logoCard)
        addSpace(pageContent, 20)

        addSection(pageContent, "Your Learning Dashboard")

        addInfoCard("📚 Total Playlists", playlists.size.toString())
        addInfoCard("⭐ Saved Courses", savedItems.size.toString())
        addInfoCard("▶ Started Courses", startedItems.size.toString())

        addSpace(pageContent, 12)

        val share = makeButton("↗  SHARE CODE WITH GG")
        share.setOnClickListener { shareApp() }
        pageContent.addView(share)

        addSpace(pageContent, 12)

        val about = makeButton(
            "ABOUT THIS APP",
            Color.rgb(55, 55, 100),
            Color.rgb(90, 50, 130)
        )

        about.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("CodeWithGG")
                .setMessage(
                    "CodeWithGG is a learning app for programming, " +
                        "web development, data science, databases, DevOps " +
                        "and practical projects.\n\nLearn. Practice. Build."
                )
                .setPositiveButton("OK", null)
                .show()
        }

        pageContent.addView(about)
    }

    private fun addInfoCard(title: String, value: String) {
        val box = makeCard()

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        row.addView(
            makeText(title, 14f, white, true),
            LinearLayout.LayoutParams(0, dp(35), 1f)
        )

        row.addView(makeText(value, 16f, blue, true))
        box.addView(row)

        pageContent.addView(box)
        addSpace(pageContent, 10)
    }

    private fun showSearch() {
        addSection(pageContent, "🔍 Search Courses", "Find your next learning topic")

        val input = EditText(this).apply {
            setSingleLine(true)
            textSize = 15f
            setTextColor(white)
            setHintTextColor(muted)
            hint = "Search Python, Java, SQL..."
            setPadding(dp(15), dp(12), dp(15), dp(12))
            background = makeGradient(
                Color.rgb(29, 34, 70),
                Color.rgb(39, 32, 75),
                14
            )
            setText(searchText)
        }

        pageContent.addView(input)
        addSpace(pageContent, 16)

        val results = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        pageContent.addView(results)

        fun updateResults(query: String) {
            searchText = query
            results.removeAllViews()

            val found = if (query.isBlank()) {
                playlists
            } else {
                playlists.filter {
                    it.title.contains(query, true) ||
                        it.category.contains(query, true) ||
                        it.description.contains(query, true)
                }
            }

            if (found.isEmpty()) {
                results.addView(makeText("No matching courses found.", 14f, muted))
            } else {
                found.forEach {
                    addCourseCard(results, it)
                    addSpace(results, 12)
                }
            }
        }

        updateResults(searchText)

        input.addTextChangedListener(object : TextWatcher {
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
    }

    private fun addCourseCard(parent: LinearLayout, item: GGPlaylist) {
        val box = makeCard()

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val icon = TextView(this).apply {
            text = item.icon
            textSize = 27f
            gravity = Gravity.CENTER
            background = makeGradient(
                Color.rgb(35, 60, 110),
                Color.rgb(95, 45, 140),
                14
            )
            setPadding(dp(12), dp(9), dp(12), dp(9))
        }

        top.addView(icon)

        val titleArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(4), 0)
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }

        titleArea.addView(makeText(item.title, 16f, white, true))
        titleArea.addView(makeText(item.category.uppercase(), 10f, blue, true))
        top.addView(titleArea)

        val saved = savedItems.contains(item.title)

        val star = makeText(
            if (saved) "★" else "☆",
            27f,
            Color.YELLOW,
            true
        )

        star.gravity = Gravity.CENTER
        star.setPadding(dp(8), dp(4), dp(4), dp(4))
        star.setOnClickListener { toggleSaved(item) }

        top.addView(star)
        box.addView(top)

        addSpace(box, 10)
        box.addView(makeText(item.description, 12f, muted))
        addSpace(box, 13)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val watch = makeButton("▶  PLAY VIDEOS")
        watch.textSize = 12f
        watch.setOnClickListener {
            animateClick(watch)
            openVideoPlayer(item)
        }

        actions.addView(
            watch,
            LinearLayout.LayoutParams(0, dp(43), 1f)
        )

        val save = makeText(
            if (saved) "SAVED ★" else "SAVE ☆",
            11f,
            blue,
            true
        )

        save.gravity = Gravity.CENTER
        save.setPadding(dp(12), dp(8), dp(8), dp(8))
        save.setOnClickListener { toggleSaved(item) }

        actions.addView(save)
        box.addView(actions)

        val youtube = makeText("▶ Open in YouTube", 11f, muted, true)
        youtube.setPadding(0, dp(12), 0, 0)
        youtube.setOnClickListener { openExternalYoutube(item) }
        box.addView(youtube)

        parent.addView(box)
    }

    private fun toggleSaved(item: GGPlaylist) {
        if (savedItems.contains(item.title)) {
            savedItems.remove(item.title)
            Toast.makeText(this, "Removed from My Learning", Toast.LENGTH_SHORT).show()
        } else {
            savedItems.add(item.title)
            Toast.makeText(this, "Added to My Learning", Toast.LENGTH_SHORT).show()
        }

        preferences.edit()
            .putStringSet("saved_courses", HashSet(savedItems))
            .apply()

        showPage(currentPage)
    }

    private fun animateClick(view: View) {
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(90)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(120)
                    .start()
            }
            .start()
    }

    private fun openVideoPlayer(item: GGPlaylist) {
        startedItems.add(item.title)

        preferences.edit()
            .putStringSet("started_courses", HashSet(startedItems))
            .apply()

        val intent = Intent(this, GGVideoActivity::class.java)
        intent.putExtra("title", item.title)
        intent.putExtra("url", item.url)
        startActivity(intent)
    }

    private fun openExternalYoutube(item: GGPlaylist) {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(item.url))
            )
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open YouTube", Toast.LENGTH_LONG).show()
        }
    }

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Explore programming tutorials with CodeWithGG!"
            )
        }

        startActivity(Intent.createChooser(intent, "Share CodeWithGG"))
    }
}
