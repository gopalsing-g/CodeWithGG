
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.*
import kotlin.math.sin
import kotlin.random.Random

data class GGPlaylist(
    val title: String,
    val url: String,
    val category: String,
    val icon: String,
    val description: String
)

/* Animated cyberpunk background */
class CyberBackgroundView(context: android.content.Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f

    private data class Particle(
        var x: Float,
        var y: Float,
        var radius: Float,
        var speed: Float,
        var alpha: Int
    )

    private val particles = ArrayList<Particle>()

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 5000
        repeatCount = ValueAnimator.INFINITE
        addUpdateListener {
            phase += 0.012f

            particles.forEach { particle ->
                particle.y -= particle.speed
                particle.x += sin(phase + particle.y * 0.01f) * 0.35f

                if (particle.y < -10f) {
                    particle.y = height.toFloat() + 10f
                    particle.x = Random.nextFloat() * width
                }
            }

            invalidate()
        }
    }

    init {
        repeat(42) {
            particles.add(
                Particle(
                    Random.nextFloat() * 1000f,
                    Random.nextFloat() * 1800f,
                    Random.nextFloat() * 2.8f + 1f,
                    Random.nextFloat() * 0.9f + 0.3f,
                    Random.nextInt(55, 170)
                )
            )
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!animator.isStarted) animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(Color.rgb(5, 7, 19))

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        glowPaint.shader = RadialGradient(
            width * 0.8f,
            height * 0.15f,
            width * 0.85f,
            intArrayOf(
                Color.argb(45, 105, 35, 255),
                Color.argb(12, 0, 210, 255),
                Color.TRANSPARENT
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawRect(
            0f, 0f, width.toFloat(), height.toFloat(), glowPaint
        )

        paint.shader = null

        particles.forEachIndexed { index, particle ->
            val color = if (index % 2 == 0) {
                Color.rgb(0, 220, 255)
            } else {
                Color.rgb(177, 80, 255)
            }

            paint.color = Color.argb(particle.alpha, color.red(), color.green(), color.blue())
            paint.setShadowLayer(9f, 0f, 0f, color)

            canvas.drawCircle(
                particle.x,
                particle.y,
                particle.radius,
                paint
            )
        }

        paint.clearShadowLayer()
    }

    private fun Int.red() = Color.red(this)
    private fun Int.green() = Color.green(this)
    private fun Int.blue() = Color.blue(this)
}

/* Main application */
class MainActivity : Activity() {

    private val bg = Color.rgb(5, 7, 19)
    private val panel = Color.rgb(17, 22, 42)
    private val white = Color.WHITE
    private val muted = Color.rgb(145, 158, 188)
    private val cyan = Color.rgb(0, 225, 255)
    private val purple = Color.rgb(164, 80, 255)
    private val pink = Color.rgb(255, 50, 160)

    private lateinit var root: FrameLayout
    private lateinit var content: LinearLayout
    private lateinit var nav: LinearLayout
    private lateinit var scroll: ScrollView

    private var currentPage = "Home"
    private var selectedCategory = "All"
    private var searchQuery = ""

    private val prefs by lazy {
        getSharedPreferences("codewithgg_cyberpunk", MODE_PRIVATE)
    }

    private val playlists = listOf(
        GGPlaylist("Python Programming", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN", "Python", "🐍", "Learn Python from basics to practical programming."),
        GGPlaylist("SQL and Database", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF", "SQL", "🗄️", "Learn SQL queries and database concepts."),
        GGPlaylist("DevOps", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED", "DevOps", "⚙️", "Explore DevOps tools and workflows."),
        GGPlaylist("SAP ABAP", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP", "SAP", "💼", "Learn SAP ABAP programming."),
        GGPlaylist("Logical Pattern Programs", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL", "Programming", "🧩", "Improve your programming logic."),
        GGPlaylist("CRUD Operations", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK", "Projects", "🔄", "Practice create, read, update and delete."),
        GGPlaylist("Software Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Testing", "🧪", "Explore software testing concepts."),
        GGPlaylist("Software Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV", "Programming", "👨‍💻", "Build your software development skills."),
        GGPlaylist("Java Tester", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf", "Java", "☕", "Explore Java testing."),
        GGPlaylist("Java J2SE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78", "Java", "☕", "Learn Java Standard Edition."),
        GGPlaylist("Java J2EE Developer", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5", "Java", "☕", "Explore enterprise Java development."),
        GGPlaylist("Data Analyst", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "📊", "Learn data analysis techniques."),
        GGPlaylist("Data Science", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx", "Data Science", "🤖", "Explore data science concepts."),
        GGPlaylist("Web Development", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX", "Web", "🌐", "Build websites and applications."),
        GGPlaylist("HTML", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-", "Web", "🧱", "Learn HTML structure."),
        GGPlaylist("CSS", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV", "Web", "🎨", "Design websites with CSS."),
        GGPlaylist("JavaScript", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj", "Web", "⚡", "Make websites interactive."),
        GGPlaylist("React JS", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2", "Web", "⚛️", "Build interfaces with React."),
        GGPlaylist("Express JS", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF", "Web", "🚀", "Explore backend development."),
        GGPlaylist("MongoDB", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy", "Web", "🍃", "Learn NoSQL database concepts."),
        GGPlaylist("Live Projects", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT", "Projects", "🚀", "Learn through practical projects.")
    )

    private val categories = listOf(
        "All", "Python", "SQL", "Java", "Web",
        "DevOps", "Data Science", "SAP", "Projects"
    )

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(
        color: Int,
        radius: Int = 18,
        border: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (border != Color.TRANSPARENT) {
                setStroke(dp(1), border)
            }
        }
    }

    private fun neonGradient(
        first: Int,
        second: Int,
        radius: Int = 18
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(first, second)
        ).apply {
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), Color.argb(110, 0, 225, 255))
        }
    }

    private fun text(
        value: String,
        size: Float = 14f,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        }
    }

    private fun gap(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun animateIn(view: View, delay: Long = 0L) {
        view.alpha = 0f
        view.translationY = dp(25).toFloat()
        view.scaleX = 0.92f
        view.scaleY = 0.92f

        view.animate()
            .alpha(1f)
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(delay)
            .setDuration(450)
            .setInterpolator(OvershootInterpolator(0.8f))
            .start()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        buildApp()
        showSplash()
    }

    private fun buildApp() {
        root = FrameLayout(this)

        val background = CyberBackgroundView(this)

        root.addView(
            background,
            FrameLayout.LayoutParams(-1, -1)
        )

        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        // HEADER
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(19), dp(13), dp(19), dp(10))
        }

        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        brand.addView(text("CODEWITHGG", 22f, white, true))
        brand.addView(text("◈ FUTURE DEVELOPER ACADEMY", 8f, cyan, true))

        header.addView(
            brand,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val search = text("⌕", 29f, cyan, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(10), 0)
            setOnClickListener { showSearchDialog() }
        }

        val profile = text("◉", 25f, purple, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(9), 0, 0, 0)
            setOnClickListener { showPage("Profile") }
        }

        header.addView(search)
        header.addView(profile)

        shell.addView(header)

        // CONTENT SCROLLER
        scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(10), dp(17), dp(25))
        }

        scroll.addView(content)

        shell.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        // BOTTOM NAV
        nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = neonGradient(
                Color.rgb(18, 23, 44),
                Color.rgb(24, 19, 48),
                25
            )
            elevation = dp(15).toFloat()
            setPadding(dp(5), dp(7), dp(5), dp(7))
        }

        val navHolder = FrameLayout(this).apply {
            setPadding(dp(15), dp(5), dp(15), dp(12))
        }

        navHolder.addView(
            nav,
            FrameLayout.LayoutParams(-1, -2)
        )

        shell.addView(navHolder)

        root.addView(
            shell,
            FrameLayout.LayoutParams(-1, -1)
        )

        setContentView(root)
        updateNavigation()
    }

    private fun showSplash() {
        val splash = FrameLayout(this).apply {
            background = neonGradient(
                Color.rgb(9, 5, 28),
                Color.rgb(15, 9, 45),
                0
            )
        }

        val center = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }

        val logo = text("GG", 58f, cyan, true).apply {
            gravity = Gravity.CENTER
            background = neonGradient(
                Color.rgb(43, 22, 91),
                Color.rgb(14, 72, 103),
                28
            )
            setPadding(dp(27), dp(18), dp(27), dp(18))
            elevation = dp(15).toFloat()
        }

        center.addView(logo)
        gap(center, 20)

        center.addView(text("CODEWITHGG", 26f, white, true))
        gap(center, 7)
        center.addView(text("ENTER THE FUTURE OF CODING", 10f, cyan, true))
        gap(center, 30)

        val loading = text("INITIALIZING EXPERIENCE...", 9f, muted, true)
        center.addView(loading)

        val params = FrameLayout.LayoutParams(-1, -2, Gravity.CENTER)
        splash.addView(center, params)

        root.addView(
            splash,
            FrameLayout.LayoutParams(-1, -1)
        )

        logo.scaleX = 0.2f
        logo.scaleY = 0.2f
        logo.alpha = 0f

        logo.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(900)
            .setInterpolator(OvershootInterpolator(1.5f))
            .start()

        center.animate()
            .alpha(1f)
            .setDuration(700)
            .start()

        splash.postDelayed({
            splash.animate()
                .alpha(0f)
                .setDuration(450)
                .withEndAction {
                    root.removeView(splash)
                    showPage("Home")
                }
                .start()
        }, 1700)
    }

    private fun updateNavigation() {
        nav.removeAllViews()

        val items = listOf(
            Triple("⌂", "Home", "Home"),
            Triple("▤", "Courses", "Courses"),
            Triple("✦", "Learning", "Learning"),
            Triple("◉", "Profile", "Profile")
        )

        items.forEach { item ->
            val selected = currentPage == item.second

            val holder = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = if (selected) {
                    rounded(Color.rgb(51, 37, 100), 17, cyan)
                } else {
                    rounded(Color.TRANSPARENT, 17)
                }
                setPadding(dp(7), dp(6), dp(7), dp(6))
            }

            holder.addView(
                text(
                    item.first,
                    22f,
                    if (selected) cyan else muted,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            holder.addView(
                text(
                    item.third,
                    9f,
                    if (selected) white else muted,
                    true
                ).apply {
                    gravity = Gravity.CENTER
                }
            )

            nav.addView(
                holder,
                LinearLayout.LayoutParams(0, dp(53), 1f)
            )

            holder.setOnClickListener {
                if (currentPage != item.second) {
                    showPage(item.second)
                    holder.animate()
                        .scaleX(0.9f)
                        .scaleY(0.9f)
                        .setDuration(90)
                        .withEndAction {
                            holder.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(180)
                                .start()
                        }
                        .start()
                }
            }
        }
    }

    private fun showPage(page: String) {
        currentPage = page
        content.removeAllViews()

        updateNavigation()

        scroll.smoothScrollTo(0, 0)

        when (page) {
            "Home" -> buildHome()
            "Courses" -> buildCourses()
            "Learning" -> buildLearning()
            "Profile" -> buildProfile()
            "Search" -> buildSearchResults()
        }

        content.alpha = 0f
        content.translationX = dp(20).toFloat()

        content.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(350)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    // HOME
    private fun buildHome() {
        content.addView(text("SYSTEM ONLINE  ●", 10f, cyan, true))
        gap(content, 7)

        content.addView(
            text("WELCOME BACK,\nFUTURE DEVELOPER.", 27f, white, true)
        )

        gap(content, 7)

        content.addView(
            text("Your next big idea starts with learning.", 12f, muted)
        )

        gap(content, 18)

        // HERO
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = neonGradient(
                Color.rgb(80, 27, 170),
                Color.rgb(10, 105, 150),
                23
            )
            setPadding(dp(19), dp(19), dp(19), dp(19))
            elevation = dp(12).toFloat()
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        top.addView(
            text("✦  FEATURED LEARNING PATH", 9f, cyan, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        top.addView(text("01 / 21", 9f, white, true))

        hero.addView(top)
        gap(hero, 16)

        hero.addView(
            text("MASTER THE ART\nOF PROGRAMMING.", 23f, white, true)
        )

        gap(hero, 7)

        hero.addView(
            text(
                "Learn. Build. Innovate.\nTurn your ideas into real projects.",
                12f,
                Color.rgb(222, 231, 255)
            )
        )

        gap(hero, 16)

        val button = text("START EXPLORING  →", 11f, bg, true).apply {
            gravity = Gravity.CENTER
            background = rounded(cyan, 25)
            setPadding(dp(17), dp(12), dp(17), dp(12))
        }

        hero.addView(button)

        hero.setOnClickListener {
            showPage("Courses")
        }

        button.setOnClickListener {
            showPage("Courses")
        }

        content.addView(hero)
        animateIn(hero)

        gap(content, 20)

        // STATS
        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addStat(stats, "21", "PLAYLISTS", cyan)
        addStat(stats, "09", "CATEGORIES", purple)
        addStat(stats, "∞", "POSSIBILITIES", pink)

        content.addView(stats)

        gap(content, 22)

        section("CHOOSE YOUR UNIVERSE", "ALL CATEGORIES") {
            showPage("Courses")
        }

        addCategoryChips()

        gap(content, 22)

        section("TRENDING COURSES", "VIEW ALL") {
            showPage("Courses")
        }

        addHorizontalCards(
            listOf(
                playlists[0],
                playlists[1],
                playlists[2],
                playlists[12],
                playlists[20]
            )
        )

        gap(content, 22)

        section("YOUR LEARNING SPACE", "MY LEARNING") {
            showPage("Learning")
        }

        val saved = getSaved()

        if (saved.isEmpty()) {
            content.addView(
                text("☆  Your saved courses will appear here.", 12f, muted)
            )
        } else {
            addHorizontalCards(saved)
        }

        gap(content, 22)

        section("EXPLORE ALL COURSES", "EXPLORE") {
            showPage("Courses")
        }

        addCourseGrid(playlists)
    }

    private fun addStat(
        parent: LinearLayout,
        value: String,
        title: String,
        color: Int
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(panel, 16, Color.argb(90, color))
            setPadding(dp(5), dp(13), dp(5), dp(13))
        }

        card.addView(text(value, 23f, color, true))
        card.addView(text(title, 8f, muted, true))

        val params = LinearLayout.LayoutParams(0, -2, 1f)
        params.marginEnd = dp(7)

        parent.addView(card, params)
        animateIn(card)
    }

    private fun section(
        title: String,
        actionText: String,
        action: () -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        row.addView(
            text(title, 15f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        row.addView(
            text("$actionText  ›", 9f, cyan, true).apply {
                setOnClickListener { action() }
            }
        )

        content.addView(row)
        gap(content, 12)
    }

    // CATEGORY FILTERS
    private fun addCategoryChips() {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        categories.forEach { category ->
            val selected = category == selectedCategory

            val chip = text(
                category,
                10f,
                if (selected) white else muted,
                true
            ).apply {
                gravity = Gravity.CENTER
                background = if (selected) {
                    neonGradient(
                        Color.rgb(83, 42, 171),
                        Color.rgb(22, 106, 151),
                        22
                    )
                } else {
                    rounded(panel, 22, Color.rgb(48, 58, 88))
                }
                setPadding(dp(15), dp(10), dp(15), dp(10))

                setOnClickListener {
                    selectedCategory = category
                    showPage("Courses")
                }
            }

            val params = LinearLayout.LayoutParams(-2, -2)
            params.marginEnd = dp(7)
            row.addView(chip, params)
        }

        horizontal.addView(row)
        content.addView(horizontal)
    }

    // COURSES
    private fun buildCourses() {
        content.addView(text("KNOWLEDGE DATABASE  /  01", 9f, cyan, true))
        gap(content, 5)
        content.addView(text("Explore Courses", 26f, white, true))
        gap(content, 7)
        content.addView(
            text("Choose your skill. Build your future.", 12f, muted)
        )

        gap(content, 18)
        addCategoryChips()
        gap(content, 18)

        val filtered = if (selectedCategory == "All") {
            playlists
        } else {
            playlists.filter {
                it.category.equals(selectedCategory, true)
            }
        }

        content.addView(
            text("${filtered.size} LEARNING PATHS AVAILABLE", 10f, cyan, true)
        )

        gap(content, 12)

        if (filtered.isEmpty()) {
            content.addView(text("No courses in this category.", 13f, muted))
        } else {
            addCourseGrid(filtered)
        }
    }

    private fun addCourseGrid(items: List<GGPlaylist>) {
        var index = 0
        var delay = 0L

        while (index < items.size) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.TOP
            }

            val first = createCourseCard(items[index])
            row.addView(
                first,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
            animateIn(first, delay)

            if (index + 1 < items.size) {
                row.addView(
                    View(this),
                    LinearLayout.LayoutParams(dp(10), 1)
                )

                val second = createCourseCard(items[index + 1])
                row.addView(
                    second,
                    LinearLayout.LayoutParams(0, -2, 1f)
                )
                animateIn(second, delay + 90)
            } else {
                row.addView(
                    View(this),
                    LinearLayout.LayoutParams(0, 1, 1f)
                )
            }

            content.addView(row)
            gap(content, 12)

            index += 2
            delay += 100
        }
    }

    private fun createCourseCard(course: GGPlaylist): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 17, Color.rgb(57, 67, 105))
            clipToOutline = true
            elevation = dp(5).toFloat()
        }

        // ARTWORK
        val artwork = FrameLayout(this).apply {
            background = courseGradient(course.category)
        }

        val icon = text(course.icon, 43f, white, true).apply {
            gravity = Gravity.CENTER
        }

        artwork.addView(
            icon,
            FrameLayout.LayoutParams(-1, -1)
        )

        val play = text("▶", 12f, white, true).apply {
            gravity = Gravity.CENTER
            background = rounded(Color.argb(175, 5, 8, 25), 25, cyan)
            elevation = dp(8).toFloat()
        }

        artwork.addView(
            play,
            FrameLayout.LayoutParams(dp(35), dp(35), Gravity.BOTTOM or Gravity.END)
                .apply {
                    setMargins(0, 0, dp(8), dp(8))
                }
        )

        // Glowing scan line
        val scan = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.argb(170, 0, 225, 255),
                    Color.TRANSPARENT
                )
            )
        }

        artwork.addView(
            scan,
            FrameLayout.LayoutParams(-1, dp(2), Gravity.TOP)
        )

        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2200L
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                val fraction = it.animatedValue as Float
                scan.translationY = fraction * dp(105)
            }
            start()
        }

        card.addView(
            artwork,
            LinearLayout.LayoutParams(-1, dp(112))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(10), dp(10), dp(11))
        }

        details.addView(
            text(course.title, 12f, white, true).apply {
                minLines = 2
                maxLines = 2
            }
        )

        gap(details, 5)

        details.addView(
            text(course.category.uppercase(), 9f, cyan, true)
        )

        gap(details, 6)

        details.addView(
            text(course.description, 10f, muted).apply {
                maxLines = 2
                minLines = 2
            }
        )

        gap(details, 9)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        bottom.addView(
            text("▶ WATCH", 10f, cyan, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val saved = getSaved().any { it.url == course.url }

        val star = text(
            if (saved) "★" else "☆",
            21f,
            if (saved) pink else muted,
            true
        )

        bottom.addView(star)

        star.setOnClickListener {
            toggleSaved(course)
            star.text = if (getSaved().any { it.url == course.url }) "★" else "☆"
            star.setTextColor(
                if (star.text == "★") pink else muted
            )
            star.animate()
                .scaleX(1.5f)
                .scaleY(1.5f)
                .setDuration(120)
                .withEndAction {
                    star.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(180)
                        .start()
                }
                .start()
        }

        details.addView(bottom)
        card.addView(details)

        card.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    view.animate()
                        .scaleX(0.96f)
                        .scaleY(0.96f)
                        .setDuration(100)
                        .start()

                    view.rotationX = 3f
                    view.rotationY = -2f
                }

                MotionEvent.ACTION_UP -> {
                    view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .rotationX(0f)
                        .rotationY(0f)
                        .setDuration(250)
                        .setInterpolator(OvershootInterpolator())
                        .start()

                    openPlaylist(course)
                }

                MotionEvent.ACTION_CANCEL -> {
                    view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .rotationX(0f)
                        .rotationY(0f)
                        .setDuration(200)
                        .start()
                }
            }

            true
        }

        return card
    }

    private fun courseGradient(category: String): GradientDrawable {
        return when (category) {
            "Python" -> neonGradient(
                Color.rgb(13, 119, 180),
                Color.rgb(54, 56, 150),
                0
            )

            "SQL" -> neonGradient(
                Color.rgb(5, 135, 130),
                Color.rgb(25, 65, 135),
                0
            )

            "Java" -> neonGradient(
                Color.rgb(190, 78, 47),
                Color.rgb(95, 42, 120),
                0
            )

            "Web" -> neonGradient(
                Color.rgb(10, 140, 165),
                Color.rgb(90, 50, 165),
                0
            )

            "DevOps" -> neonGradient(
                Color.rgb(55, 65, 170),
                Color.rgb(132, 45, 165),
                0
            )

            "Data Science" -> neonGradient(
                Color.rgb(12, 133, 112),
                Color.rgb(45, 75, 155),
                0
            )

            else -> neonGradient(
                Color.rgb(91, 49, 164),
                Color.rgb(22, 105, 158),
                0
            )
        }
    }

    private fun addHorizontalCards(items: List<GGPlaylist>) {
        val horizontal = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        items.forEachIndexed { index, course ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(panel, 17, Color.rgb(58, 72, 110))
                setPadding(dp(13), dp(13), dp(13), dp(13))
            }

            card.addView(
                text(course.icon, 34f)
            )

            gap(card, 8)

            card.addView(
                text(course.title, 12f, white, true).apply {
                    maxLines = 2
                    minLines = 2
                }
            )

            gap(card, 6)

            card.addView(
                text(course.category.uppercase(), 9f, cyan, true)
            )

            val params = LinearLayout.LayoutParams(dp(150), -2)
            params.marginEnd = dp(10)

            row.addView(card, params)
            animateIn(card, index * 90L)

            card.setOnClickListener {
                openPlaylist(course)
            }
        }

        horizontal.addView(row)
        content.addView(horizontal)
    }

    // MY LEARNING
    private fun buildLearning() {
        content.addView(text("PERSONAL LEARNING DATABASE", 9f, cyan, true))
        gap(content, 5)
        content.addView(text("My Learning ✦", 26f, white, true))
        gap(content, 16)

        val saved = getSaved()

        val banner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = neonGradient(
                Color.rgb(94, 38, 174),
                Color.rgb(15, 110, 145),
                21
            )
            setPadding(dp(17), dp(18), dp(17), dp(18))
        }

        banner.addView(text("YOUR COLLECTION", 10f, cyan, true))
        gap(banner, 9)
        banner.addView(text("${saved.size} SAVED COURSES", 24f, white, true))
        banner.addView(text("Your favourite learning paths.", 11f, Color.LTGRAY))

        content.addView(banner)
        animateIn(banner)

        gap(content, 22)

        section("BOOKMARKED COURSES", "SAVED") {}

        if (saved.isEmpty()) {
            content.addView(
                text("☆ No saved courses yet.", 13f, muted)
            )
            gap(content, 5)
            content.addView(
                text("Tap the star on a course to add it here.", 11f, muted)
            )
        } else {
            addCourseGrid(saved)
        }

        gap(content, 22)

        section("RECENTLY OPENED", "HISTORY") {}

        val history = getHistory()

        if (history.isEmpty()) {
            content.addView(
                text("Your recently opened courses will appear here.", 12f, muted)
            )
        } else {
            addCourseGrid(history)
        }

        gap(content, 20)

        content.addView(
            text("PROGRESS NOTE", 10f, cyan, true)
        )

        gap(content, 7)

        content.addView(
            text(
                "Your app tracks saved and recently opened playlists. " +
                "Actual video completion and YouTube watch time are not available to this app.",
                11f,
                muted
            )
        )
    }

    // PROFILE
    private fun buildProfile() {
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = neonGradient(
                Color.rgb(88, 35, 174),
                Color.rgb(10, 105, 153),
                24
            )
            setPadding(dp(20), dp(27), dp(20), dp(27))
        }

        hero.addView(text("◈", 48f, cyan, true))
        gap(hero, 9)
        hero.addView(text("CODEWITHGG", 26f, white, true))
        hero.addView(text("FUTURE DEVELOPER ACADEMY", 9f, cyan, true))
        gap(hero, 11)

        hero.addView(
            text(
                "LEARN  •  CREATE  •  INNOVATE",
                11f,
                white,
                true
            )
        )

        content.addView(hero)
        animateIn(hero)

        gap(content, 22)

        section("YOUR ACCOUNT", "PROFILE") {}

        addProfileItem("🎓", "All Courses", "Explore all 21 playlists") {
            showPage("Courses")
        }

        addProfileItem("✦", "My Learning", "Saved and recent courses") {
            showPage("Learning")
        }

        addProfileItem("⌕", "Search", "Find programming topics") {
            showSearchDialog()
        }

        addProfileItem("↗", "Share App", "Share CodeWithGG") {
            shareApp()
        }

        addProfileItem("ⓘ", "About CodeWithGG", "Application information") {
            AlertDialog.Builder(this)
                .setTitle("CodeWithGG")
                .setMessage(
                    "A programming learning application with 21 YouTube playlists, " +
                    "course discovery, bookmarks and learning history."
                )
                .setPositiveButton("OK", null)
                .show()
        }

        gap(content, 18)

        content.addView(
            text("DESIGNED FOR THE NEXT GENERATION.", 9f, cyan, true).apply {
                gravity = Gravity.CENTER
            }
        )
    }

    private fun addProfileItem(
        icon: String,
        title: String,
        subtitle: String,
        action: () -> Unit
    ) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel, 16, Color.rgb(56, 69, 105))
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        item.addView(text(icon, 24f, cyan, true))

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), 0, 0, 0)
        }

        details.addView(text(title, 13f, white, true))
        details.addView(text(subtitle, 10f, muted))

        item.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        item.addView(text("›", 24f, cyan, true))

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(10)

        content.addView(item, params)

        item.setOnClickListener {
            item.animate()
                .scaleX(0.97f)
                .scaleY(0.97f)
                .setDuration(90)
                .withEndAction {
                    item.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(150)
                        .start()
                    action()
                }
                .start()
        }
    }

    // SEARCH
    private fun showSearchDialog() {
        val input = EditText(this).apply {
            hint = "Python, Java, SQL, React..."
            setSingleLine(true)
            setTextColor(white)
            setHintTextColor(muted)
            background = rounded(panel, 14, cyan)
            setPadding(dp(13), dp(12), dp(13), dp(12))
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("SEARCH CODEWITHGG")
            .setView(input)
            .setPositiveButton("SEARCH", null)
            .setNegativeButton("CANCEL", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                searchQuery = input.text.toString().trim()

                if (searchQuery.isBlank()) {
                    input.error = "Enter a topic"
                } else {
                    dialog.dismiss()
                    showPage("Search")
                }
            }
        }

        dialog.show()
    }

    private fun buildSearchResults() {
        content.addView(text("SEARCH DATABASE", 9f, cyan, true))
        gap(content, 6)
        content.addView(text("Search Results", 25f, white, true))
        gap(content, 7)
        content.addView(text("QUERY: $searchQuery", 11f, muted))
        gap(content, 15)

        val results = playlists.filter {
            it.title.contains(searchQuery, true) ||
            it.category.contains(searchQuery, true) ||
            it.description.contains(searchQuery, true)
        }

        if (results.isEmpty()) {
            content.addView(
                text(
                    "NO MATCH FOUND\nTry Python, Java, SQL, Web or DevOps.",
                    13f,
                    muted
                )
            )
        } else {
            content.addView(
                text("${results.size} MATCHING COURSES FOUND", 10f, cyan, true)
            )
            gap(content, 12)
            addCourseGrid(results)
        }
    }

    // BOOKMARKS AND HISTORY
    private fun getSaved(): List<GGPlaylist> {
        val saved = prefs.getStringSet("saved_urls", emptySet()) ?: emptySet()
        return playlists.filter { saved.contains(it.url) }
    }

    private fun toggleSaved(course: GGPlaylist) {
        val saved = (
            prefs.getStringSet("saved_urls", emptySet()) ?: emptySet()
        ).toMutableSet()

        if (saved.contains(course.url)) {
            saved.remove(course.url)
            Toast.makeText(this, "Removed from My Learning", Toast.LENGTH_SHORT).show()
        } else {
            saved.add(course.url)
            Toast.makeText(this, "Course saved ✦", Toast.LENGTH_SHORT).show()
        }

        prefs.edit().putStringSet("saved_urls", saved).apply()
    }

    private fun getHistory(): List<GGPlaylist> {
        val history = prefs.getStringSet("history_urls", emptySet()) ?: emptySet()
        return playlists.filter { history.contains(it.url) }.reversed()
    }

    private fun addHistory(course: GGPlaylist) {
        val history = (
            prefs.getStringSet("history_urls", emptySet()) ?: emptySet()
        ).toMutableSet()

        history.remove(course.url)
        history.add(course.url)

        val ordered = playlists.filter { history.contains(it.url) }
        val limited = ordered.takeLast(10).map { it.url }.toSet()

        prefs.edit().putStringSet("history_urls", limited).apply()
    }

    // YOUTUBE
    private fun openPlaylist(course: GGPlaylist) {
        addHistory(course)

        try {
            val youtubeIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(course.url)
            ).setPackage("com.google.android.youtube")

            startActivity(youtubeIntent)
        } catch (e: Exception) {
            try {
                startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(course.url))
                )
            } catch (error: Exception) {
                Toast.makeText(
                    this,
                    "Unable to open playlist",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun shareApp() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Learn programming with CodeWithGG! 🚀"
            )
        }

        startActivity(
            Intent.createChooser(intent, "Share CodeWithGG")
        )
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
