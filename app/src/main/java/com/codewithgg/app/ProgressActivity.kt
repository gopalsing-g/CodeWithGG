
package com.codewithgg.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ProgressActivity : Activity() {

    private val bg = Color.rgb(9, 12, 29)
    private val card = Color.rgb(23, 29, 55)
    private val purple = Color.rgb(143, 92, 255)
    private val blue = Color.rgb(65, 135, 255)
    private val green = Color.rgb(65, 210, 145)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 178, 205)

    private val preferences by lazy {
        getSharedPreferences("codewithgg_learning", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        createDashboard()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun gradient(): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.rgb(87, 48, 175),
                Color.rgb(34, 82, 155)
            )
        ).apply {
            cornerRadius = dp(20).toFloat()
        }
    }

    private fun label(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun gap(parent: LinearLayout, height: Int) {
        parent.addView(
            android.view.View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun createDashboard() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setBackgroundColor(Color.rgb(17, 21, 43))
        }

        val back = label("‹", 34f, purple, true)
        back.gravity = Gravity.CENTER
        back.setOnClickListener { finish() }

        toolbar.addView(back, LinearLayout.LayoutParams(dp(42), dp(45)))

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        heading.addView(label("CODEWITHGG", 16f, white, true))
        heading.addView(label("STUDENT DASHBOARD", 10f, purple, true))

        toolbar.addView(
            heading,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        root.addView(toolbar)

        val scroll = ScrollView(this)

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(30))
        }

        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val completedCount = getCompletedCount()
        val bookmarkCount = getBookmarkCount()

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(23), dp(20), dp(23))
            background = gradient()
        }

        hero.addView(label("🚀 Welcome to Your Learning Space", 20f, white, true))
        gap(hero, 9)

        hero.addView(
            label(
                "Track your coding journey and keep learning every day.",
                13f,
                Color.rgb(230, 225, 255)
            )
        )

        body.addView(hero)

        gap(body, 23)

        body.addView(label("📊 YOUR LEARNING OVERVIEW", 15f, white, true))
        gap(body, 13)

        val statistics = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addStatCard(
            statistics,
            "✅",
            completedCount.toString(),
            "Completed Lessons"
        )

        addStatCard(
            statistics,
            "⭐",
            bookmarkCount.toString(),
            "Saved Lessons"
        )

        body.addView(statistics)

        gap(body, 25)

        body.addView(label("📚 COURSE PROGRESS", 17f, white, true))
        gap(body, 12)

        val courses = listOf(
            "Python",
            "SQL",
            "Java",
            "HTML",
            "CSS",
            "JavaScript",
            "Kotlin"
        )

        courses.forEach { course ->

            val completed = getCourseCompleted(course)

            val courseCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(16), dp(15), dp(16), dp(15))
                background = rounded(card, 15)
            }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            row.addView(
                label(course, 16f, white, true),
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            row.addView(
                label("$completed lessons completed", 11f, green, true)
            )

            courseCard.addView(row)

            gap(courseCard, 12)

            courseCard.addView(
                label(
                    "Continue learning in $course",
                    12f,
                    muted
                )
            )

            body.addView(courseCard)
            gap(body, 10)
        }

        gap(body, 18)

        body.addView(label("🎯 YOUR NEXT GOAL", 17f, white, true))
        gap(body, 12)

        val goalCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(18), dp(17), dp(18))
            background = rounded(
                Color.rgb(35, 43, 75),
                16
            )
        }

        goalCard.addView(
            label("Keep learning. Keep building.", 17f, green, true)
        )

        gap(goalCard, 8)

        goalCard.addView(
            label(
                "Complete lessons, practice coding, and improve your quiz scores.",
                13f,
                muted
            )
        )

        body.addView(goalCard)
    }

    private fun addStatCard(
        parent: LinearLayout,
        emoji: String,
        value: String,
        description: String
    ) {

        val stat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(17), dp(10), dp(17))
            background = rounded(card, 16)
        }

        stat.addView(label(emoji, 24f, white))
        gap(stat, 8)

        stat.addView(label(value, 25f, green, true))
        gap(stat, 5)

        stat.addView(
            label(description, 11f, muted, true)
        )

        val params = LinearLayout.LayoutParams(0, dp(125), 1f)
        params.setMargins(dp(4), 0, dp(4), 0)

        parent.addView(stat, params)
    }

    private fun getCompletedCount(): Int {

        var total = 0

        val all = preferences.all

        all.forEach { (key, value) ->

            if (key.startsWith("completed_") && value is Set<*>) {
                total += value.size
            }
        }

        return total
    }

    private fun getCourseCompleted(course: String): Int {

        val completed = preferences.getStringSet(
            "completed_$course",
            emptySet()
        ) ?: emptySet()

        return completed.size
    }

    private fun getBookmarkCount(): Int {

        val bookmarks = preferences.getStringSet(
            "bookmarks",
            emptySet()
        ) ?: emptySet()

        return bookmarks.size
    }
}
