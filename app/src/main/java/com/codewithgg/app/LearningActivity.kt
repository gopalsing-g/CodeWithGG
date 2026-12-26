
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class LearningActivity : Activity() {

    private val bg = Color.rgb(9, 12, 29)
    private val card = Color.rgb(21, 27, 51)
    private val purple = Color.rgb(143, 92, 255)
    private val blue = Color.rgb(65, 135, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(170, 178, 205)
    private val green = Color.rgb(60, 210, 145)
    private val red = Color.rgb(255, 100, 115)

    private lateinit var course: String
    private lateinit var topic: String
    private var lessonIndex = 0
    private var lessonCount = 1
    private var youtubeUrl = ""

    private lateinit var content: LinearLayout
    private lateinit var bookmarkButton: TextView
    private lateinit var progressText: TextView
    private lateinit var progressBar: View
    private lateinit var quizFeedback: TextView

    private val prefs by lazy {
        getSharedPreferences("codewithgg_learning", MODE_PRIVATE)
    }

    private data class Quiz(
        val question: String,
        val options: List<String>,
        val answer: Int,
        val explanation: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        course = intent.getStringExtra("course_title") ?: "Programming"
        topic = intent.getStringExtra("lesson_topic") ?: "Introduction"
        lessonIndex = intent.getIntExtra("lesson_index", 0)
        lessonCount = intent.getIntExtra("lesson_count", 1)
        youtubeUrl = intent.getStringExtra("youtube_url") ?: ""

        window.statusBarColor = bg
        window.navigationBarColor = bg

        buildScreen()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun background(
        color: Int,
        radius: Int,
        stroke: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != Color.TRANSPARENT) {
                setStroke(dp(1), stroke)
            }
        }
    }

    private fun text(
        value: String,
        size: Float,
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

    private fun button(value: String): TextView {
        return text(value, 14f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(13), dp(12), dp(13))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(purple, blue)
            ).apply {
                cornerRadius = dp(13).toFloat()
            }
            isClickable = true
            isFocusable = true
        }
    }

    private fun addSpace(parent: LinearLayout, height: Int = 12) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun addHeading(title: String, subtitle: String = "") {
        content.addView(text(title, 19f, white, true))
        if (subtitle.isNotBlank()) {
            val sub = text(subtitle, 12f, muted)
            sub.setPadding(0, dp(4), 0, 0)
            content.addView(sub)
        }
        addSpace(content, 10)
    }

    private fun addPanel(
        title: String,
        body: String,
        bodyColor: Int = white
    ) {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(14), dp(15), dp(14))
            background = background(card, 16, Color.rgb(65, 70, 125))
        }

        panel.addView(text(title, 12f, purple, true))
        addSpace(panel, 8)
        panel.addView(text(body, 14f, bodyColor))

        content.addView(panel)
        addSpace(content, 13)
    }

    private fun lessonKey(): String =
        "$course::$lessonIndex::$topic"

    private fun completedLessons(): MutableSet<String> {
        return (prefs.getStringSet("completed", emptySet())
            ?: emptySet()).toMutableSet()
    }

    private fun bookmarkedLessons(): MutableSet<String> {
        return (prefs.getStringSet("bookmarks", emptySet())
            ?: emptySet()).toMutableSet()
    }

    private fun saveSet(name: String, values: Set<String>) {
        prefs.edit().putStringSet(name, values.toSet()).apply()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(12), dp(15), dp(12))
            setBackgroundColor(Color.rgb(17, 21, 43))
        }

        val back = text("‹", 32f, purple, true).apply {
            setPadding(0, 0, dp(16), 0)
            setOnClickListener { finish() }
        }

        toolbar.addView(back)
        toolbar.addView(
            text("CODEWITHGG LEARNING", 16f, white, true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        bookmarkButton = text("☆", 27f, purple, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), 0, dp(5), 0)
            setOnClickListener { toggleBookmark() }
        }
        toolbar.addView(bookmarkButton)

        root.addView(toolbar, LinearLayout.LayoutParams(-1, dp(58)))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(18), dp(17), dp(30))
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        setContentView(root)

        content.addView(
            text("$course  •  LESSON ${lessonIndex + 1}", 12f, purple, true)
        )
        addSpace(content, 7)

        content.addView(text(topic, 25f, white, true))
        addSpace(content, 6)

        content.addView(
            text("Understand the concept, study the example and test yourself.",
                13f, muted)
        )
        addSpace(content, 18)

        addProgressSection()
        addSpace(content, 20)

        addHeading("📘  LESSON OVERVIEW")
        addPanel(
            "WHAT YOU WILL LEARN",
            "In this lesson, you will understand $topic in $course, " +
                "study a practical example and answer a short quiz."
        )

        addHeading("💻  CODE EXAMPLE", "Syntax-coloured sample code")
        val sample = getCodeSample()
        addCodePanel(sample.first)

        addHeading("▶  EXPECTED OUTPUT")
        addPanel("OUTPUT", sample.second, green)

        addHeading("🧠  TEST YOUR KNOWLEDGE", "Choose the correct answer")
        addQuiz()

        if (youtubeUrl.isNotBlank()) {
            addSpace(content, 5)
            val videoButton = button("▶  WATCH COURSE VIDEOS")
            content.addView(videoButton, LinearLayout.LayoutParams(-1, dp(48)))
            videoButton.setOnClickListener {
                val videoIntent = Intent(this, VideoPlayerActivity::class.java)
                videoIntent.putExtra("playlist_title", course)
                videoIntent.putExtra("playlist_url", youtubeUrl)
                startActivity(videoIntent)
            }
        }

        addSpace(content, 18)
        val savedButton = button("☆  VIEW SAVED LESSONS")
        content.addView(savedButton, LinearLayout.LayoutParams(-1, dp(48)))
        savedButton.setOnClickListener { showSavedLessons() }

        updateBookmarkIcon()
    }

    private fun addProgressSection() {
        val completed = completedLessons()
            .count { it.startsWith("$course::") }

        val percent = if (lessonCount > 0) {
            (completed * 100 / lessonCount).coerceIn(0, 100)
        } else 0

        progressText = text(
            "COURSE PROGRESS     $percent%  ($completed/$lessonCount)",
            12f, green, true
        )
        content.addView(progressText)
        addSpace(content, 8)

        val track = LinearLayout(this).apply {
            background = background(Color.rgb(40, 45, 70), 10)
            clipToOutline = true
        }

        progressBar = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(purple, blue)
            ).apply {
                cornerRadius = dp(10).toFloat()
            }
        }

        track.addView(
            progressBar,
            LinearLayout.LayoutParams(0, dp(9))
        )
        content.addView(track, LinearLayout.LayoutParams(-1, dp(9)))

        track.post {
            val width = track.width * percent / 100
            val params = progressBar.layoutParams
            params.width = width
            progressBar.layoutParams = params
        }
    }

    private fun addCodePanel(code: String) {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = background(Color.rgb(12, 17, 35), 15,
                Color.rgb(65, 70, 125))
        }

        panel.addView(text("●  ●  ●     CODEWITHGG EDITOR", 10f, muted, true))
        addSpace(panel, 12)

        val codeView = TextView(this).apply {
            text = highlight(code)
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(220, 225, 245))
            setTextIsSelectable(true)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }

        panel.addView(codeView)
        content.addView(panel)
        addSpace(content, 14)
    }

    private fun highlight(code: String): SpannableString {
        val result = SpannableString(code)

        val rules = listOf(
            Pair(
                Regex("\\b(def|return|if|else|elif|for|while|in|import|from|class|print|let|const|var|function|fun|val|SELECT|FROM|WHERE|new|public|static|void|int|string)\\b"),
                Color.rgb(190, 145, 255)
            ),
            Pair(
                Regex("\"[^\"]*\"|'[^']*'"),
                Color.rgb(120, 220, 160)
            ),
            Pair(
                Regex("\\b[0-9]+\\b"),
                Color.rgb(255, 190, 110)
            ),
            Pair(
                Regex("#.*|//.*"),
                Color.rgb(125, 145, 170)
            )
        )

        rules.forEach { rule ->
            rule.first.findAll(code).forEach { match ->
                result.setSpan(
                    ForegroundColorSpan(rule.second),
                    match.range.first,
                    match.range.last + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        return result
    }

    private fun getCodeSample(): Pair<String, String> {
        return when (course.lowercase()) {
            "python" -> Pair(
                "name = \"CodeWithGG\"\n" +
                    "print(\"Welcome to\", name)\n" +
                    "a = 10\nb = 20\nprint(a + b)",
                "Welcome to CodeWithGG\n30"
            )

            "java" -> Pair(
                "public class Main {\n" +
                    "  public static void main(String[] args) {\n" +
                    "    System.out.println(\"Hello CodeWithGG\");\n" +
                    "  }\n}",
                "Hello CodeWithGG"
            )

            "sql", "mysql" -> Pair(
                "SELECT name, marks\nFROM students\nWHERE marks > 80;",
                "name       marks\nAmit       90\nNeha       85"
            )

            "html" -> Pair(
                "<h1>Hello CodeWithGG</h1>\n" +
                    "<p>Learn. Build. Grow.</p>",
                "A heading: Hello CodeWithGG\nA paragraph: Learn. Build. Grow."
            )

            "css" -> Pair(
                "h1 {\n  color: purple;\n  font-size: 28px;\n}",
                "The h1 heading appears purple at 28px."
            )

            "javascript" -> Pair(
                "let name = \"CodeWithGG\";\n" +
                    "console.log(\"Welcome \" + name);",
                "Welcome CodeWithGG"
            )

            "kotlin" -> Pair(
                "fun main() {\n" +
                    "    val name = \"CodeWithGG\"\n" +
                    "    println(\"Welcome $name\")\n}",
                "Welcome CodeWithGG"
            )

            else -> Pair(
                "// $course - $topic\n" +
                    "START\n" +
                    "    DISPLAY \"Hello CodeWithGG\"\n" +
                    "END",
                "Hello CodeWithGG"
            )
        }
    }

    private fun getQuiz(): Quiz {
        return when (course.lowercase()) {
            "python" -> Quiz(
                "Which keyword defines a function in Python?",
                listOf("function", "def", "fun", "method"),
                1,
                "Python uses the def keyword to define a function."
            )

            "java" -> Quiz(
                "Which keyword creates an object in Java?",
                listOf("class", "static", "new", "this"),
                2,
                "The new keyword creates an object."
            )

            "sql", "mysql" -> Quiz(
                "Which SQL command retrieves records?",
                listOf("INSERT", "UPDATE", "SELECT", "DELETE"),
                2,
                "SELECT retrieves data from a database table."
            )

            "html" -> Quiz(
                "Which HTML tag creates a hyperlink?",
                listOf("<link>", "<a>", "<p>", "<img>"),
                1,
                "The a tag creates a hyperlink using the href attribute."
            )

            "css" -> Quiz(
                "Which CSS property changes text colour?",
                listOf("font-size", "background", "color", "margin"),
                2,
                "The color property changes text colour."
            )

            "javascript" -> Quiz(
                "Which keyword declares a block-scoped variable?",
                listOf("var", "let", "define", "int"),
                1,
                "let declares a block-scoped variable in JavaScript."
            )

            "kotlin" -> Quiz(
                "Which keyword declares an immutable variable?",
                listOf("var", "let", "val", "const"),
                2,
                "val declares a read-only reference in Kotlin."
            )

            else -> Quiz(
                "What is the main purpose of $topic in $course?",
                listOf(
                    "To understand the concept",
                    "To shut down a computer",
                    "To delete the application",
                    "None of these"
                ),
                0,
                "$topic is an important concept in $course."
            )
        }
    }

    private fun addQuiz() {
        val quiz = getQuiz()

        content.addView(text(quiz.question, 16f, white, true))
        addSpace(content, 12)

        quizFeedback = text("", 13f, green, true)
        quizFeedback.setPadding(dp(10), dp(10), dp(10), dp(10))

        quiz.options.forEachIndexed { index, option ->
            val optionButton = text(
                "${'A' + index}.   $option",
                14f, white, true
            ).apply {
                setPadding(dp(14), dp(15), dp(14), dp(15))
                background = background(card, 13, Color.rgb(65, 70, 125))
                isClickable = true
                isFocusable = true
            }

            val params = LinearLayout.LayoutParams(-1, -2)
            params.setMargins(0, 0, 0, dp(9))
            content.addView(optionButton, params)

            optionButton.setOnClickListener {
                if (prefs.getBoolean("quiz_${lessonKey()}", false)) {
                    Toast.makeText(
                        this,
                        "You have already completed this quiz.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val correct = index == quiz.answer

                if (correct) {
                    optionButton.background = background(green, 13)
                    optionButton.setTextColor(Color.BLACK)

                    prefs.edit()
                        .putBoolean("quiz_${lessonKey()}", true)
                        .apply()

                    val completed = completedLessons()
                    completed.add(lessonKey())
                    saveSet("completed", completed)

                    quizFeedback.text =
                        "✓ Correct answer!\n${quiz.explanation}"
                    quizFeedback.setTextColor(green)
                    refreshProgress()
                } else {
                    optionButton.background = background(red, 13)
                    quizFeedback.text =
                        "✕ Not quite. Try again!\n${quiz.explanation}"
                    quizFeedback.setTextColor(red)
                }

                quizFeedback.visibility = View.VISIBLE
            }
        }

        quizFeedback.visibility = View.GONE
        content.addView(quizFeedback)
    }

    private fun refreshProgress() {
        val completed = completedLessons()
            .count { it.startsWith("$course::") }

        val percent = if (lessonCount > 0) {
            (completed * 100 / lessonCount).coerceIn(0, 100)
        } else 0

        progressText.text =
            "COURSE PROGRESS     $percent%  ($completed/$lessonCount)"

        val track = progressBar.parent as? View
        track?.post {
            val width = track.width * percent / 100
            val params = progressBar.layoutParams
            params.width = width
            progressBar.layoutParams = params
        }
    }

    private fun toggleBookmark() {
        val saved = bookmarkedLessons()
        val key = lessonKey()

        if (saved.contains(key)) {
            saved.remove(key)
            Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show()
        } else {
            saved.add(key)
            Toast.makeText(this, "Lesson bookmarked", Toast.LENGTH_SHORT).show()
        }

        saveSet("bookmarks", saved)
        updateBookmarkIcon()
    }

    private fun updateBookmarkIcon() {
        bookmarkButton.text =
            if (bookmarkedLessons().contains(lessonKey())) "★" else "☆"
    }

    private fun showSavedLessons() {
        val saved = bookmarkedLessons()

        if (saved.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Saved Lessons")
                .setMessage("You have not bookmarked any lessons yet.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val entries = saved.toList()
        val labels = entries.map { key ->
            val parts = key.split("::", limit = 3)
            if (parts.size == 3) {
                "${parts[0]} - ${parts[2]}"
            } else key
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("☆  Your Saved Lessons")
            .setItems(labels) { _, which ->
                val parts = entries[which].split("::", limit = 3)
                if (parts.size == 3) {
                    val open = Intent(this, LearningActivity::class.java)
                    open.putExtra("course_title", parts[0])
                    open.putExtra("lesson_index", parts[1].toIntOrNull() ?: 0)
                    open.putExtra("lesson_topic", parts[2])
                    open.putExtra("lesson_count", lessonCount)
                    startActivity(open)
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }
}
