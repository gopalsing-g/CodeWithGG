
package com.codewithgg.app

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.LruCache
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.*
import java.net.URL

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

    private val bg = Color.rgb(15, 17, 23)
    private val cardColor = Color.rgb(29, 33, 43)
    private val chipColor = Color.rgb(43, 48, 61)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 173, 188)
    private val accent = Color.rgb(79, 140, 255)
    private val cyan = Color.rgb(0, 205, 220)

    private lateinit var content: LinearLayout
    private lateinit var bottom: LinearLayout
    private lateinit var courseListContainer: LinearLayout

    private var currentPage = "Home"
    private var selectedCategory = "All"
    private var searchQuery = ""

    private val prefs by lazy {
        getSharedPreferences("codewithgg_data", MODE_PRIVATE)
    }

    private val imageCache = object : LruCache<String, Bitmap>(20) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.byteCount / 1024
        }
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
            setPadding(dp(6), dp(5), dp(6), dp(5))
            setBackgroundColor(bg)
        }

        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bottom, LinearLayout.LayoutParams(-1, dp(62)))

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
        }

        updateBottom()
    }

    private fun addTopBar() {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "CodeWithGG logo"
        }

        row.addView(logo, LinearLayout.LayoutParams(dp(38), dp(38)))

        val brand = makeText("CodeWithGG", 19f, white, true).apply {
            setPadding(dp(9), 0, 0, 0)
        }

        row.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))

        val search = makeText("⌕", 27f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(10), 0)
            setOnClickListener { showPage("Courses") }
        }

        row.addView(search)

        val profile = makeText("☺", 23f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, 0, 0)
            setOnClickListener { showPage("You") }
        }

        row.addView(profile)
        content.addView(row)
    }

    private fun homePage() {
        addTopBar()
        addSearchBox()
        addCategoryChips()

        courseListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(courseListContainer)
        refreshCourseList()
        addBottomSpace()
    }

    private fun addSearchBox() {
        val input = EditText(this).apply {
            hint = "Search courses and tutorials"
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 14f
            setSingleLine(true)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            background = rounded(chipColor, 25)
            setText(searchQuery)
        }

        content.addView(input, margins(-1, dp(46), 14, 3, 14, 10))

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString().orEmpty()
                if (currentPage == "Home" && ::courseListContainer.isInitialized) {
                    refreshCourseList()
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })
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
            results.take(5).forEach {
                addCourseCard(it, courseListContainer)
            }

            sectionTitleInto(courseListContainer, "All tutorials")
        } else {
            sectionTitleInto(courseListContainer, "Search results")
        }

        results.forEach {
            addCourseCard(it, courseListContainer)
        }
    }

    private fun addCategoryChips() {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(3), dp(12), dp(10))
        }

        val categories = listOf(
            "All", "Python", "Java", "SQL",
            "Web", "Data Science", "DevOps", "Projects", "Other"
        )

        categories.forEach { category ->
            val chip = TextView(this).apply {
                text = category
                textSize = 12f
                gravity = Gravity.CENTER
                setPadding(dp(14), dp(8), dp(14), dp(8))
                setTextColor(if (selectedCategory == category) Color.BLACK else white)
                background = rounded(
                    if (selectedCategory == category) white else chipColor,
                    22
                )

                setOnClickListener {
                    selectedCategory = category
                    showPage("Home")
                }
            }

            row.addView(
                chip,
                LinearLayout.LayoutParams(-2, dp(34)).apply {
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

    private fun thumbnailUrl(item: GGPlaylist): String {
        val photo = when {
            item.title.contains("Python", true) ||
            item.title.contains("Logical", true) ->
                "photo-1526379095098-d400fd0bf935"

            item.title.contains("SQL", true) ||
            item.title.contains("MongoDB", true) ||
            item.title.contains("CRUD", true) ->
                "photo-1544383835-bda2bc66a55d"

            item.title.contains("Java", true) ->
                "photo-1517694712202-14dd9538aa97"

            item.title.contains("DevOps", true) ->
                "photo-1667372393119-3d4c48d07fc9"

            item.title.contains("Data", true) ->
                "photo-1551288049-bebda4e38f71"

            item.title.contains("SAP", true) ->
                "photo-1451187580459-43490279c0fa"

            item.title.contains("HTML", true) ||
            item.title.contains("CSS", true) ||
            item.title.contains("Web", true) ||
            item.title.contains("React", true) ||
            item.title.contains("Express", true) ||
            item.title.contains("JavaScript", true) ->
                "photo-1498050108023-c5249f4df085"

            item.title.contains("Project", true) ->
                "photo-1519389950473-47ba0277781c"

            else ->
                "photo-1515879218367-8466d910aaa4"
        }

        return "https://images.unsplash.com/$photo?w=900&auto=format&fit=crop&q=85"
    }

    private fun loadThumbnail(imageView: ImageView, imageUrl: String) {
        imageView.tag = imageUrl

        val cached = imageCache.get(imageUrl)
        if (cached != null) {
            imageView.setImageBitmap(cached)
            return
        }

        Thread {
            try {
                val connection = URL(imageUrl).openConnection()
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.setRequestProperty("User-Agent", "CodeWithGG-Android")

                val bitmap = connection.getInputStream().use {
                    BitmapFactory.decodeStream(it)
                }

                if (bitmap != null) {
                    imageCache.put(imageUrl, bitmap)

                    runOnUiThread {
                        if (imageView.tag == imageUrl) {
                            imageView.setImageBitmap(bitmap)
                        }
                    }
                }
            } catch (_: Exception) {
                // Keep the designed placeholder if the image cannot load.
            }
        }.start()
    }

    private fun addCourseCard(
        item: GGPlaylist,
        target: LinearLayout = content
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(12))
        }

        val screenWidthDp =
            (resources.displayMetrics.widthPixels /
                resources.displayMetrics.density).toInt()

        val thumbWidthDp = screenWidthDp - 24
        val thumbHeightDp = (thumbWidthDp * 9f / 16f).toInt()

        val thumbnail = FrameLayout(this).apply {
            background = rounded(cardColor, 13)
            clipToOutline = true
            isClickable = true
            setOnClickListener { openCourse(item) }
        }

        val image = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.rgb(36, 48, 70))
            contentDescription = "${item.title} course thumbnail"
        }

        thumbnail.addView(
            image,
            FrameLayout.LayoutParams(-1, -1)
        )

        loadThumbnail(image, thumbnailUrl(item))

        val shade = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.argb(155, 0, 0, 0)
                )
            )
        }

        thumbnail.addView(
            shade,
            FrameLayout.LayoutParams(-1, -1)
        )

        val courseLabel = TextView(this).apply {
            text = item.title
            textSize = 18f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setShadowLayer(5f, 1f, 2f, Color.BLACK)
            setPadding(dp(15), 0, dp(65), dp(13))
            gravity = Gravity.BOTTOM or Gravity.START
        }

        thumbnail.addView(
            courseLabel,
            FrameLayout.LayoutParams(-1, -1)
        )

        val play = TextView(this).apply {
            text = "▶"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.BLACK)
            background = rounded(Color.WHITE, 30)
            elevation = dp(4).toFloat()
        }

        thumbnail.addView(
            play,
            FrameLayout.LayoutParams(dp(43), dp(43), Gravity.CENTER)
        )

        card.addView(
            thumbnail,
            LinearLayout.LayoutParams(-1, dp(thumbHeightDp)).apply {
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
            background = rounded(Color.rgb(48, 89, 150), 30)
        }

        info.addView(logo, LinearLayout.LayoutParams(dp(36), dp(36)))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, dp(5), 0)
        }

        details.addView(makeText(item.title, 14f, white, true))
        details.addView(
            makeText("CodeWithGG  •  ${item.category}", 11f, muted, false)
        )

        info.addView(details, LinearLayout.LayoutParams(0, -2, 1f))

        val bookmark = TextView(this).apply {
            text = if (isSaved(item)) "★" else "☆"
            textSize = 23f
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
        target.addView(card)
    }

    private fun coursesPage() {
        addTopBar()
        sectionTitle("Explore all courses")

        courseListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(courseListContainer)

        playlists.forEach {
            addCourseCard(it, courseListContainer)
        }

        addBottomSpace()
    }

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

            card.addView(icon, LinearLayout.LayoutParams(dp(58), dp(58)))

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), 0, dp(5), 0)
            }

            details.addView(makeText(item.title, 15f, white, true))
            details.addView(makeText(item.description, 11f, muted, false))
            details.addView(makeText("Open tutorial  →", 12f, cyan, true))

            card.addView(details, LinearLayout.LayoutParams(0, -2, 1f))

            content.addView(card, margins(-1, -2, 12, 5, 12, 10))
        }

        addBottomSpace()
    }

    private fun learningPage() {
        addTopBar()
        sectionTitle("My Learning")

        sectionTitle("Saved courses")

        val saved = playlists.filter { isSaved(it) }

        if (saved.isEmpty()) {
            emptyMessage("No saved courses yet.")
        } else {
            saved.forEach { addCourseCard(it) }
        }

        sectionTitle("Recently started")

        val started = playlists.filter {
            startedIds().contains(it.playlistId)
        }

        if (started.isEmpty()) {
            emptyMessage("Open a course to see it here.")
        } else {
            started.forEach { addCourseCard(it) }
        }

        addBottomSpace()
    }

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

        profile.addView(logo, LinearLayout.LayoutParams(dp(110), dp(90)))
        profile.addView(makeText("CodeWithGG", 22f, white, true))
        profile.addView(makeText("LEARN • PRACTICE • BUILD", 11f, cyan, true))

        content.addView(profile, margins(-1, -2, 14, 8, 14, 18))

        sectionTitle("Your learning profile")
        addInfo("Platform", "CodeWithGG Learning")
        addInfo("Playlists", "21 tutorials")
        addInfo("Saved courses", savedIds().size.toString())
        addInfo("Started courses", startedIds().size.toString())

        sectionTitle("Contact CodeWithGG")

        val phone = Button(this).apply {
            text = "☎   +91 7709 3737 09"
            textSize = 14f
            isAllCaps = false
            setTextColor(white)
            background = rounded(Color.rgb(35, 100, 75), 12)
            setOnClickListener {
                startActivity(
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:+917709373709"))
                )
            }
        }

        content.addView(phone, margins(-1, dp(48), 14, 4, 14, 10))

        val share = Button(this).apply {
            text = "Share CodeWithGG"
            textSize = 14f
            isAllCaps = false
            setTextColor(white)
            background = rounded(chipColor, 12)
            setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Learn programming with CodeWithGG!")
                }
                startActivity(Intent.createChooser(intent, "Share app"))
            }
        }

        content.addView(share, margins(-1, dp(48), 14, 2, 14, 15))
        addBottomSpace()
    }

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

    private fun isSaved(item: GGPlaylist): Boolean =
        savedIds().contains(item.playlistId)

    private fun toggleSave(item: GGPlaylist) {
        val ids = savedIds().toMutableSet()
        if (!ids.add(item.playlistId)) ids.remove(item.playlistId)
        prefs.edit().putStringSet("saved", ids).apply()
    }

    private fun updateBottom() {
        bottom.removeAllViews()

        val tabs = listOf(
            "Home" to "⌂",
            "Shorts" to "▣",
            "Learning" to "▤",
            "You" to "☺"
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
                    20f,
                    if (currentPage == name) accent else muted,
                    true
                )
            )

            tab.addView(
                makeText(
                    name,
                    10f,
                    if (currentPage == name) white else muted,
                    false
                )
            )

            bottom.addView(tab, LinearLayout.LayoutParams(0, -1, 1f))
        }
    }

    private fun sectionTitle(title: String) {
        sectionTitleInto(content, title)
    }

    private fun sectionTitleInto(target: LinearLayout, title: String) {
        target.addView(
            makeText(title, 18f, white, true),
            margins(-1, -2, 15, 10, 12, 8)
        )
    }

    private fun emptyMessage(message: String) {
        content.addView(
            makeText(message, 13f, muted, false),
            margins(-1, -2, 16, 6, 16, 12)
        )
    }

    private fun addBottomSpace() {
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(18)))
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
