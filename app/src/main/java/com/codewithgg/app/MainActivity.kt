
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
import android.view.animation.AlphaAnimation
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

    private val backgroundColor = Color.rgb(15, 15, 15)
    private val cardColor = Color.rgb(30, 30, 30)
    private val chipColor = Color.rgb(42, 42, 42)
    private val white = Color.WHITE
    private val grey = Color.rgb(170, 170, 170)
    private val red = Color.rgb(255, 35, 35)

    private lateinit var content: LinearLayout
    private lateinit var bottomNavigation: LinearLayout
    private lateinit var searchBox: EditText

    private var currentTab = "Home"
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
        GGPlaylist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL", "Python", "🧩", "Improve programming logic and problem solving."),
        GGPlaylist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK", "Python", "🔄", "Understand Create, Read, Update and Delete."),
        GGPlaylist("Software Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Other", "🧪", "Explore software testing concepts."),
        GGPlaylist("Software Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV", "Other", "💻", "Build software development skills."),
        GGPlaylist("Java Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Java", "☕", "Explore Java testing concepts."),
        GGPlaylist("Java J2SE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78", "Java", "☕", "Learn Java Standard Edition."),
        GGPlaylist("Java J2EE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5", "Java", "🚀", "Learn enterprise Java development."),
        GGPlaylist("Data Analyst", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "📊", "Learn data analysis concepts and tools."),
        GGPlaylist("Data Science", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "🤖", "Explore data science and machine learning."),
        GGPlaylist("Web Development", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX", "Web", "🌐", "Build modern websites and web applications."),
        GGPlaylist("HTML", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-", "Web", "🧱", "Learn HTML structure and elements."),
        GGPlaylist("CSS", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV", "Web", "🎨", "Create beautiful web designs with CSS."),
        GGPlaylist("JavaScript", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj", "Web", "✨", "Learn interactive JavaScript programming."),
        GGPlaylist("React JS", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2", "Web", "⚛️", "Build user interfaces using React."),
        GGPlaylist("Express JS", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF", "Web", "🚂", "Build backend applications with Express."),
        GGPlaylist("MongoDB", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy", "SQL", "🍃", "Learn MongoDB and NoSQL databases."),
        GGPlaylist("Live Projects", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT", "Projects", "🔥", "Explore practical development projects.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(12))
        }

        scrollView.addView(content)

        bottomNavigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(20, 20, 20))
        }

        root.addView(
            scrollView,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        root.addView(
            bottomNavigation,
            LinearLayout.LayoutParams(-1, dp(62))
        )

        setContentView(root)
        showTab("Home")
    }

    private fun showTab(tab: String) {
        currentTab = tab
        content.removeAllViews()

        when (tab) {
            "Home" -> buildHome()
            "Shorts" -> buildShorts()
            "Learning" -> buildLearning()
            "You" -> buildProfile()
        }

        updateNavigation()
    }

    // TOP BAR

    private fun addTopBar() {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }

        val logo = TextView(this).apply {
            text = "GG"
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(0, 180, 255),
                    Color.rgb(145, 45, 255)
                )
            ).apply {
                cornerRadius = dp(12).toFloat()
            }
        }

        bar.addView(
            logo,
            LinearLayout.LayoutParams(dp(43), dp(43))
        )

        addSpaceWidth(bar, 9)

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(text("CodeWithGG", 19, white, true))
        brand.addView(text("LEARN • PRACTICE • BUILD", 9, grey, true))

        bar.addView(brand)

        bar.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))

        val searchIcon = text("⌕", 29, white, false)
        searchIcon.gravity = Gravity.CENTER
        searchIcon.setPadding(dp(9), 0, dp(9), 0)
        searchIcon.setOnClickListener {
            searchBox.requestFocus()
        }

        bar.addView(searchIcon)

        val profileIcon = text("●", 24, white, true)
        profileIcon.gravity = Gravity.CENTER
        profileIcon.setPadding(dp(9), 0, dp(5), 0)
        profileIcon.setOnClickListener {
            showTab("You")
        }

        bar.addView(profileIcon)
        content.addView(bar)

        searchBox = EditText(this).apply {
            hint = "Search courses and tutorials"
            setHintTextColor(grey)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(15), dp(10), dp(15), dp(10))
            background = rounded(chipColor, 25)
            setText(searchQuery)

            addTextChangedListener(object : android.text.TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?, start: Int, before: Int, count: Int
                ) {
                    searchQuery = s?.toString() ?: ""
                    if (currentTab == "Home") {
                        refreshHomeFeed()
                    }
                }

                override fun afterTextChanged(s: android.text.Editable?) {}
            })
        }

        content.addView(
            searchBox,
            margins(-1, -2, 14, 0, 14, 12)
        )
    }

    // HOME PAGE

    private fun buildHome() {
        addTopBar()
        addCategoryChips()
        addHomeFeed()
    }

    private fun addCategoryChips() {
        val categories = listOf(
            "All",
            "Python",
            "Java",
            "SQL",
            "Web",
            "Data Science",
            "DevOps",
            "Projects"
        )

        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(2), dp(12), dp(12))
        }

        categories.forEach { category ->
            val chip = TextView(this).apply {
                text = category
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(9), dp(16), dp(9))
                setTextColor(
                    if (selectedCategory == category) Color.BLACK else white
                )
                background = rounded(
                    if (selectedCategory == category) white else chipColor,
                    22
                )

                setOnClickListener {
                    selectedCategory = category
                    showTab("Home")
                }
            }

            row.addView(
                chip,
                LinearLayout.LayoutParams(-2, -2).apply {
                    marginEnd = dp(8)
                }
            )
        }

        horizontal.addView(row)
        content.addView(horizontal)
    }

    private fun addHomeFeed() {
        playlists.forEach { course ->
            if (matchesFilter(course)) {
                addVideoCard(course)
            }
        }

        if (content.childCount <= 3) {
            content.addView(
                text(
                    "No courses found. Try another search.",
                    14,
                    grey,
                    false
                ).apply {
                    setPadding(dp(20), dp(25), dp(20), dp(25))
                }
            )
        }
    }

    private fun refreshHomeFeed() {
        if (currentTab != "Home") return

        // Rebuild the feed while preserving the search text.
        val query = searchQuery
        content.removeAllViews()
        addTopBar()
        addCategoryChips()
        searchBox.setText(query)
        addHomeFeed()
    }

    private fun matchesFilter(course: GGPlaylist): Boolean {
        val categoryMatch =
            selectedCategory == "All" ||
                course.category == selectedCategory

        val queryMatch =
            searchQuery.isBlank() ||
                course.title.contains(searchQuery, true) ||
                course.description.contains(searchQuery, true) ||
                course.category.contains(searchQuery, true)

        return categoryMatch && queryMatch
    }

    // YOUTUBE STYLE VIDEO CARD

    private fun addVideoCard(course: GGPlaylist) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(15))
            setBackgroundColor(backgroundColor)
        }

        val thumbnail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                thumbnailColors(course.category)
            )
            minimumHeight = dp(190)
        }

        val playIcon = TextView(this).apply {
            text = course.emoji
            textSize = 58f
            gravity = Gravity.CENTER
            setTextColor(white)
        }

        thumbnail.addView(
            playIcon,
            LinearLayout.LayoutParams(-1, dp(145))
        )

        val thumbnailFooter = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), 0, dp(14), dp(10))
        }

        thumbnailFooter.addView(
            text("CODEWITHGG • ${course.category.uppercase()}", 10, white, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val playLabel = text("▶ PLAY", 11, white, true)
        playLabel.background = rounded(Color.rgb(0, 0, 0), 8)
        playLabel.setPadding(dp(9), dp(5), dp(9), dp(5))
        thumbnailFooter.addView(playLabel)

        thumbnail.addView(thumbnailFooter)

        thumbnail.setOnClickListener {
            openCourse(course)
        }

        card.addView(
            thumbnail,
            LinearLayout.LayoutParams(-1, dp(195))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            setPadding(dp(13), dp(11), dp(13), 0)
        }

        val channelLogo = TextView(this).apply {
            text = "GG"
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(
                Color.rgb(100, 45, 190),
                30
            )
        }

        details.addView(
            channelLogo,
            LinearLayout.LayoutParams(dp(39), dp(39))
        )

        addSpaceWidth(details, 11)

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        info.addView(text(course.title, 15, white, true))
        addSpace(info, 5)
        info.addView(
            text("CodeWithGG • ${course.category}", 12, grey, false)
        )
        addSpace(info, 4)
        info.addView(
            text(course.description, 11, grey, false)
        )

        details.addView(
            info,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val more = TextView(this).apply {
            text = "⋮"
            textSize = 24f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(dp(9), 0, dp(4), 0)
            setOnClickListener {
                showCourseOptions(course)
            }
        }

        details.addView(more)
        card.addView(details)

        card.setOnClickListener {
            openCourse(course)
        }

        content.addView(card)

        card.startAnimation(
            AlphaAnimation(0.8f, 1f).apply {
                duration = 180
            }
        )
    }

    private fun thumbnailColors(category: String): IntArray {
        return when (category) {
            "Python" -> intArrayOf(
                Color.rgb(20, 75, 130),
                Color.rgb(15, 25, 55)
            )
            "Java" -> intArrayOf(
                Color.rgb(145, 45, 25),
                Color.rgb(45, 15, 25)
            )
            "SQL" -> intArrayOf(
                Color.rgb(15, 100, 145),
                Color.rgb(15, 30, 65)
            )
            "Web" -> intArrayOf(
                Color.rgb(95, 35, 145),
                Color.rgb(25, 15, 55)
            )
            "DevOps" -> intArrayOf(
                Color.rgb(25, 115, 90),
                Color.rgb(10, 35, 40)
            )
            "Data Science" -> intArrayOf(
                Color.rgb(25, 80, 145),
                Color.rgb(35, 20, 80)
            )
            else -> intArrayOf(
                Color.rgb(95, 35, 125),
                Color.rgb(25, 20, 50)
            )
        }
    }

    private fun showCourseOptions(course: GGPlaylist) {
        val saved = savedIds().contains(course.playlistId)

        val options = if (saved) {
            arrayOf("Remove from My Learning", "Play course")
        } else {
            arrayOf("Save to My Learning", "Play course")
        }

        android.app.AlertDialog.Builder(this)
            .setTitle(course.title)
            .setItems(options) { _, which ->
                if (which == 0) {
                    toggleSaved(course)
                } else {
                    openCourse(course)
                }
            }
            .show()
    }

    // SHORTS STYLE LEARNING PAGE

    private fun buildShorts() {
        addTopBar()

        content.addView(
            text("Shorts-style Learning", 23, white, true).apply {
                setPadding(dp(15), dp(8), dp(15), dp(5))
            }
        )

        content.addView(
            text(
                "Quick access to programming topics",
                13,
                grey,
                false
            ).apply {
                setPadding(dp(15), 0, dp(15), dp(15))
            }
        )

        playlists.forEach { course ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    thumbnailColors(course.category)
                ).apply {
                    cornerRadius = dp(16).toFloat()
                }
                setPadding(dp(15), dp(17), dp(15), dp(17))
                setOnClickListener {
                    openCourse(course)
                }
            }

            tile.addView(
                text(course.emoji, 43, white, false).apply {
                    gravity = Gravity.CENTER
                }
            )

            addSpace(tile, 9)

            tile.addView(
                text(course.title, 16, white, true).apply {
                    gravity = Gravity.CENTER
                }
            )

            addSpace(tile, 5)

            tile.addView(
                text("▶ Watch playlist", 12, white, false).apply {
                    gravity = Gravity.CENTER
                }
            )

            content.addView(
                tile,
                margins(-1, dp(165), 14, 4, 14, 12)
            )
        }
    }

    // MY LEARNING PAGE

    private fun buildLearning() {
        addTopBar()

        content.addView(
            text("My Learning", 25, white, true).apply {
                setPadding(dp(15), dp(12), dp(15), dp(5))
            }
        )

        content.addView(
            text(
                "Your saved courses and learning activity",
                13,
                grey,
                false
            ).apply {
                setPadding(dp(15), 0, dp(15), dp(15))
            }
        )

        content.addView(
            infoPanel(
                "SAVED COURSES",
                "${savedIds().size} courses"
            )
        )

        content.addView(
            infoPanel(
                "STARTED COURSES",
                "${startedIds().size} courses"
            )
        )

        addSectionTitle("Saved courses")

        val saved = playlists.filter {
            savedIds().contains(it.playlistId)
        }

        if (saved.isEmpty()) {
            addEmptyMessage("No saved courses yet. Save a course from Home.")
        } else {
            saved.forEach { addVideoCard(it) }
        }

        addSectionTitle("Recently started")

        val started = playlists.filter {
            startedIds().contains(it.playlistId)
        }

        if (started.isEmpty()) {
            addEmptyMessage("Open a course to see it here.")
        } else {
            started.forEach { addVideoCard(it) }
        }
    }

    // PROFILE PAGE

    private fun buildProfile() {
        addTopBar()

        val profile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(25), dp(18), dp(25))
        }

        val logo = TextView(this).apply {
            text = "GG"
            textSize = 39f
            gravity = Gravity.CENTER
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(0, 175, 255),
                    Color.rgb(150, 35, 255)
                )
            ).apply {
                shape = GradientDrawable.OVAL
            }
        }

        profile.addView(
            logo,
            LinearLayout.LayoutParams(dp(105), dp(105))
        )

        addSpace(profile, 13)

        profile.addView(text("CodeWithGG", 26, white, true))
        addSpace(profile, 5)
        profile.addView(
            text("LEARN • PRACTICE • BUILD", 12, grey, true)
        )

        content.addView(profile)

        addSectionTitle("Your account")

        content.addView(
            infoPanel("YOUR LEARNING PLATFORM", "CodeWithGG")
        )

        content.addView(
            infoPanel("AVAILABLE PLAYLISTS", "${playlists.size} playlists")
        )

        content.addView(
            infoPanel("SAVED COURSES", "${savedIds().size} courses")
        )

        content.addView(
            infoPanel("STARTED COURSES", "${startedIds().size} courses")
        )

        addSectionTitle("About CodeWithGG")

        content.addView(
            infoPanel(
                "LEARN TECHNOLOGY",
                "Programming • Projects • Practical Skills"
            )
        )

        val share = actionText("Share CodeWithGG App")

        share.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Learn programming with CodeWithGG! Explore 21+ technology playlists."
                )
            }

            startActivity(
                Intent.createChooser(intent, "Share CodeWithGG")
            )
        }

        content.addView(
            share,
            margins(-1, dp(50), 15, 15, 15, 20)
        )
    }

    // VIDEO PLAYER

    private fun openCourse(course: GGPlaylist) {
        if (course.playlistId.isBlank()) {
            Toast.makeText(
                this,
                "Invalid playlist link",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val ids = startedIds().toMutableSet()
        ids.add(course.playlistId)

        prefs.edit()
            .putStringSet("started", ids)
            .apply()

        try {
            startActivity(
                Intent(this, GGVideoActivity::class.java).apply {
                    putExtra("title", course.title)
                    putExtra("url", course.url)
                }
            )
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open video player. Check GGVideoActivity registration.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // SAVED COURSES

    private fun toggleSaved(course: GGPlaylist) {
        val ids = savedIds().toMutableSet()

        if (ids.contains(course.playlistId)) {
            ids.remove(course.playlistId)
            Toast.makeText(
                this,
                "Removed from My Learning",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            ids.add(course.playlistId)
            Toast.makeText(
                this,
                "Saved to My Learning",
                Toast.LENGTH_SHORT
            ).show()
        }

        prefs.edit()
            .putStringSet("saved", ids)
            .apply()

        if (currentTab == "Learning") {
            showTab("Learning")
        }
    }

    private fun savedIds(): Set<String> {
        return prefs.getStringSet("saved", emptySet())?.toSet()
            ?: emptySet()
    }

    private fun startedIds(): Set<String> {
        return prefs.getStringSet("started", emptySet())?.toSet()
            ?: emptySet()
    }

    // BOTTOM NAVIGATION

    private fun updateNavigation() {
        bottomNavigation.removeAllViews()

        val tabs = listOf(
            Pair("Home", "⌂"),
            Pair("Shorts", "▷"),
            Pair("Learning", "▣"),
            Pair("You", "●")
        )

        tabs.forEach { tab ->
            val selected = currentTab == tab.first

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setOnClickListener {
                    showTab(tab.first)
                }
            }

            item.addView(
                text(
                    tab.second,
                    22,
                    if (selected) white else grey,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            item.addView(
                text(
                    tab.first,
                    10,
                    if (selected) white else grey,
                    selected
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            bottomNavigation.addView(
                item,
                LinearLayout.LayoutParams(0, -1, 1f)
            )
        }
    }

    // UI HELPERS

    private fun addSectionTitle(title: String) {
        content.addView(
            text(title, 19, white, true).apply {
                setPadding(dp(15), dp(17), dp(15), dp(10))
            }
        )
    }

    private fun addEmptyMessage(message: String) {
        content.addView(
            text(message, 13, grey, false).apply {
                setPadding(dp(16), dp(18), dp(16), dp(18))
            }
        )
    }

    private fun infoPanel(title: String, value: String): View {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(14), dp(15), dp(14))
            background = rounded(cardColor, 13)
        }

        panel.addView(text(title, 10, grey, true))
        addSpace(panel, 6)
        panel.addView(text(value, 16, white, true))

        return panel.apply {
            layoutParams = margins(-1, -2, 14, 4, 14, 8)
        }
    }

    private fun actionText(value: String): TextView {
        return text(value, 14, white, true).apply {
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(190, 25, 25), 12)
        }
    }

    private fun text(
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

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun addSpaceWidth(parent: LinearLayout, width: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(dp(width), 1)
        )
    }

    private fun margins(
        width: Int,
        height: Int,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            width,
            height
        ).apply {
            setMargins(
                dp(left),
                dp(top),
                dp(right),
                dp(bottom)
            )
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
