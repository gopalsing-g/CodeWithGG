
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
import android.view.animation.*
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {

    private val channel = "https://www.youtube.com/@CodeWithGG"

    private val bg = Color.rgb(13, 15, 30)
    private val card = Color.rgb(29, 32, 55)
    private val purple = Color.rgb(139, 92, 246)
    private val white = Color.WHITE
    private val gray = Color.LTGRAY

    private lateinit var courseLayout: LinearLayout
    private lateinit var searchBox: EditText

    private val playlists = listOf(
        "Python Programming" to "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN",
        "SQL and Database" to "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF",
        "DevOps" to "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED",
        "SAP ABAP" to "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP",
        "Logical Pattern Programs" to "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL",
        "CRUD Operations" to "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCR5Wp-M8VIK",
        "Software Tester" to "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf",
        "Software Developer" to "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV",
        "Java Tester" to "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf",
        "Java J2SE Developer" to "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78",
        "Java J2EE Developer" to "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5",
        "Data Analyst" to "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx",
        "Data Science" to "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx",
        "Web Development" to "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX",
        "HTML" to "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-",
        "CSS" to "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV",
        "JavaScript" to "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj",
        "React JS" to "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2",
        "Express JS" to "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF",
        "MongoDB" to "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy",
        "Live Projects" to "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(30))
        }

        scroll.addView(main)
        setContentView(scroll)

        // Original CodeWithGG Logo
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "CodeWithGG Logo"
        }

        main.addView(
            logo,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(220)
            )
        )

        // Logo animation
        logo.alpha = 0f
        logo.scaleX = 0.8f
        logo.scaleY = 0.8f

        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(900)
            .setInterpolator(DecelerateInterpolator())
            .start()

        main.addView(
            label("CODEWITHGG", 29, purple, true)
        )

        main.addView(
            label("Learn. Build. Grow.", 23, white, true)
        )

        main.addView(
            label(
                "Your Programming Learning Hub",
                15,
                gray
            )
        )

        addSection(
            main,
            "Welcome to CodeWithGG",
            "Learn programming, software development and real-world technologies with practical tutorials."
        )

        addButton(
            main,
            "▶  Visit YouTube Channel",
            purple
        ) {
            openLink(channel)
        }

        addButton(
            main,
            "Subscribe to CodeWithGG",
            Color.rgb(210, 45, 65)
        ) {
            openLink(channel)
        }

        main.addView(
            label("🚀 Explore Learning Courses", 23, white, true)
        )

        main.addView(
            label(
                "21 Programming and Technology Playlists",
                14,
                gray
            )
        )

        // Search bar

         searchBox = EditText(this).apply {
            hint = "🔍 Search Python, Java, SQL..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(white)
            textSize = 15f
            setSingleLine(true)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = rounded(card, 16)
        }
        
        main.addView(searchBox, margin(15))

        // Course cards container
        courseLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        main.addView(courseLayout)

        displayCourses("")

        // Search functionality
        searchBox.addTextChangedListener(object : TextWatcher {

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
                displayCourses(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        addSection(
            main,
            "Live Projects",
            "Explore practical projects and hands-on development tutorials."
        )

        addButton(
            main,
            "▶ Explore Live Projects",
            Color.rgb(0, 150, 130)
        ) {
            openLink(
                playlists.last().second
            )
        }

        addSection(
            main,
            "Share CodeWithGG",
            "Share our programming learning platform with your friends and students."
        )

        addButton(
            main,
            "Share Channel",
            purple
        ) {
            shareChannel()
        }

        main.addView(
            label(
                "Made with ❤️ by CodeWithGG",
                14,
                gray
            ).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(25), 0, dp(10))
            }
        )

        main.addView(
            label(
                "CodeWithGG © 2026",
                12,
                gray
            ).apply {
                gravity = Gravity.CENTER
            }
        )
    }

    // Display and filter courses
    private fun displayCourses(query: String) {

        courseLayout.removeAllViews()

        val filtered = playlists.filter {
            it.first.contains(query, ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            courseLayout.addView(
                label("No courses found.", 16, gray)
            )
        }

        filtered.forEachIndexed { index, playlist ->

            addCourseCard(
                playlist.first,
                playlist.second,
                index
            )
        }
    }

    // Attractive course card
    private fun addCourseCard(
        title: String,
        url: String,
        index: Int
    ) {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), dp(12), dp(13), dp(12))
            background = rounded(card, 18)
            isClickable = true
            isFocusable = true
            elevation = dp(4).toFloat()
        }

        // Technology badge
        val badge = TextView(this).apply {
            text = technologyBadge(title)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(white)
            background = rounded(
                technologyColor(title),
                14
            )
        }

        row.addView(
            badge,
            LinearLayout.LayoutParams(
                dp(58),
                dp(48)
            )
        )

        // Course title
        val name = TextView(this).apply {
            text = title
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), 0, dp(5), 0)
        }

        row.addView(
            name,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        // Arrow
        val arrow = TextView(this).apply {
            text = "›"
            textSize = 30f
            setTextColor(purple)
            gravity = Gravity.CENTER
        }

        row.addView(arrow)

        row.setOnClickListener {

            row.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(100)
                .withEndAction {

                    row.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()

                    openLink(url)
                }
                .start()
        }

        courseLayout.addView(
            row,
            margin(12)
        )

        // Staggered entrance animation
        val animation = AnimationSet(true).apply {

            duration = 450
            interpolator = DecelerateInterpolator()

            addAnimation(
                AlphaAnimation(0f, 1f)
            )

            addAnimation(
                TranslateAnimation(
                    0f,
                    0f,
                    dp(20).toFloat(),
                    0f
                )
            )

            startOffset = (index * 45L)
                .coerceAtMost(600L)
        }

        row.startAnimation(animation)
    }

    // Technology badge labels
    private fun technologyBadge(title: String): String {

        val value = title.uppercase()

        return when {
            "PYTHON" in value -> "PY"
            "SQL" in value -> "SQL"
            "DATABASE" in value -> "DB"
            "DEVOPS" in value -> "OPS"
            "SAP" in value -> "SAP"
            "JAVA" in value -> "JAVA"
            "HTML" in value -> "HTML"
            "CSS" in value -> "CSS"
            "JAVASCRIPT" in value -> "JS"
            "REACT" in value -> "⚛"
            "EXPRESS" in value -> "EX"
            "MONGO" in value -> "DB"
            "ANALYST" in value -> "DA"
            "SCIENCE" in value -> "DS"
            "PROJECT" in value -> "LIVE"
            "CRUD" in value -> "CRUD"
            "LOGICAL" in value -> "LOGIC"
            "TESTER" in value -> "QA"
            "DEVELOPER" in value -> "DEV"
            else -> "GG"
        }
    }

    // Technology colors
    private fun technologyColor(title: String): Int {

        val value = title.uppercase()

        return when {
            "PYTHON" in value ->
                Color.rgb(55, 118, 171)

            "SQL" in value || "DATABASE" in value ->
                Color.rgb(0, 120, 180)

            "JAVA" in value ->
                Color.rgb(230, 100, 40)

            "HTML" in value ->
                Color.rgb(227, 79, 38)

            "CSS" in value ->
                Color.rgb(38, 77, 228)

            "JAVASCRIPT" in value ->
                Color.rgb(190, 160, 30)

            "REACT" in value ->
                Color.rgb(35, 160, 200)

            "MONGO" in value ->
                Color.rgb(0, 140, 80)

            "DEVOPS" in value ->
                Color.rgb(110, 80, 200)

            "SAP" in value ->
                Color.rgb(40, 120, 190)

            "ANALYST" in value || "SCIENCE" in value ->
                Color.rgb(20, 145, 130)

            else -> purple
        }
    }

    private fun addSection(
        parent: LinearLayout,
        title: String,
        description: String
    ) {

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(card, 18)
            elevation = dp(3).toFloat()
        }

        box.addView(
            label(title, 19, white, true)
        )

        box.addView(
            label(description, 14, gray)
        )

        parent.addView(box, margin(18))
    }

    private fun addButton(
        parent: LinearLayout,
        title: String,
        color: Int,
        action: () -> Unit
    ) {

        val button = Button(this).apply {

            text = title
            textSize = 14f
            isAllCaps = false
            setTextColor(white)
            background = rounded(color, 15)
            elevation = dp(3).toFloat()

            setOnClickListener {
                animate()
                    .scaleX(0.96f)
                    .scaleY(0.96f)
                    .setDuration(100)
                    .withEndAction {
                        animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start()

                        action()
                    }
                    .start()
            }
        }

        parent.addView(button, margin(10))
    }

    private fun label(
        value: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ): TextView {

        return TextView(this).apply {

            text = value
            textSize = size.toFloat()
            setTextColor(color)

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }

            setPadding(0, dp(9), 0, dp(9))
        }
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
                "Unable to open YouTube link",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun shareChannel() {

        val intent = Intent(
            Intent.ACTION_SEND
        ).apply {

            type = "text/plain"

            putExtra(
                Intent.EXTRA_TEXT,
                "Learn programming with CodeWithGG!\n$channel"
            )
        }

        startActivity(
            Intent.createChooser(
                intent,
                "Share CodeWithGG"
            )
        )
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {

        return GradientDrawable().apply {

            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun margin(
        bottom: Int
    ): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {

            bottomMargin = dp(bottom)
        }
    }

    private fun dp(value: Int): Int {

        return (
            value * resources.displayMetrics.density
        ).toInt()
    }
}
