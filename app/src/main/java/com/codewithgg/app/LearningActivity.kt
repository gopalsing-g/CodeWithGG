
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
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
    private val green = Color.rgb(65, 210, 145)
    private val red = Color.rgb(255, 90, 105)

    private var course = "Python"
    private var topic = "Introduction"
    private var lessonIndex = 0
    private var lessonCount = 1
    private var youtubeUrl = ""

    private lateinit var content: LinearLayout
    private lateinit var progressText: TextView
    private lateinit var progressBar: View
    private lateinit var bookmarkButton: TextView
    private lateinit var feedback: TextView

    private val preferences by lazy {
        getSharedPreferences("codewithgg_learning", MODE_PRIVATE)
    }

    private val lessonKey: String
        get() = "$course::$topic"

    private val completedKey: String
        get() = "completed_$course"

    private val bookmarkKey = "bookmarks"

    private data class Quiz(
        val question: String,
        val options: List<String>,
        val answer: Int,
        val explanation: String
    )

    private data class Example(
        val description: String,
        val code: String,
        val output: String,
        val quiz: Quiz
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        course = intent.getStringExtra("course_title") ?: "Python"
        topic = intent.getStringExtra("lesson_topic") ?: "Introduction"
        lessonIndex = intent.getIntExtra("lesson_index", 0)
        lessonCount = intent.getIntExtra("lesson_count", 1)
        youtubeUrl = intent.getStringExtra("youtube_url") ?: ""

        window.statusBarColor = bg
        window.navigationBarColor = bg

        createScreen()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun rounded(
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

    private fun gradient(first: Int, second: Int, radius: Int): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(first, second)
        ).apply {
            cornerRadius = dp(radius).toFloat()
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
            if (bold) setTypeface(null, Typeface.BOLD)
        }
    }

    private fun button(
        value: String,
        color1: Int = purple,
        color2: Int = blue
    ): TextView {
        return text(value, 14f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(13), dp(12), dp(13))
            background = gradient(color1, color2, 14)
            isClickable = true
            isFocusable = true
        }
    }

    private fun addGap(parent: LinearLayout, height: Int) {
        parent.addView(
            View(this),
            LinearLayout.LayoutParams(1, dp(height))
        )
    }

    private fun addHeading(value: String) {
        content.addView(text(value, 19f, white, true))
        addGap(content, 10)
    }

    private fun createScreen() {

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

        val back = text("‹", 34f, purple, true)
        back.gravity = Gravity.CENTER
        back.setOnClickListener { finish() }

        toolbar.addView(back, LinearLayout.LayoutParams(dp(40), dp(45)))

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        titleBox.addView(text("CODEWITHGG ACADEMY", 15f, white, true))
        titleBox.addView(text("INTERACTIVE LEARNING", 10f, purple, true))

        toolbar.addView(
            titleBox,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        val saved = text("★", 25f, purple, true)
        saved.gravity = Gravity.CENTER
        saved.setOnClickListener { showSavedLessons() }

        toolbar.addView(saved, LinearLayout.LayoutParams(dp(42), dp(45)))

        root.addView(toolbar, LinearLayout.LayoutParams(-1, dp(65)))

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

        buildLesson()
    }

    private fun buildLesson() {

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            background = gradient(
                Color.rgb(55, 36, 115),
                Color.rgb(20, 55, 105),
                20
            )
        }

        hero.addView(text("📚  $course", 22f, white, true))
        addGap(hero, 7)
        hero.addView(text(topic, 17f, Color.rgb(225, 225, 255), true))
        addGap(hero, 12)

        hero.addView(
            text(
                "LESSON ${lessonIndex + 1} OF $lessonCount",
                11f,
                Color.rgb(220, 210, 255),
                true
            )
        )

        content.addView(hero)

        addGap(content, 17)
        addHeading("📊 Your Learning Progress")

        val completed = preferences.getStringSet(
            completedKey,
            emptySet()
        ) ?: emptySet()

        val percent = if (lessonCount > 0) {
            (completed.size * 100 / lessonCount).coerceAtMost(100)
        } else 0

        progressText = text("$percent% completed", 13f, green, true)
        content.addView(progressText)

        addGap(content, 8)

        val track = LinearLayout(this).apply {
            background = rounded(Color.rgb(42, 47, 75), 10)
        }

        progressBar = View(this).apply {
            background = gradient(green, blue, 10)
        }

        track.addView(
            progressBar,
            LinearLayout.LayoutParams(
                0,
                dp(9),
                (percent.coerceAtLeast(0).coerceAtMost(100) / 100f)
            )
        )

        if (percent < 100) {
            track.addView(
                View(this),
                LinearLayout.LayoutParams(
                    0,
                    dp(9),
                    ((100 - percent) / 100f).coerceAtLeast(0.01f)
                )
            )
        }

        content.addView(
            track,
            LinearLayout.LayoutParams(-1, dp(9))
        )

        addGap(content, 17)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        bookmarkButton = button("☆  Bookmark")
        val saved = isBookmarked()

        bookmarkButton.text = if (saved) "★  Saved" else "☆  Bookmark"

        bookmarkButton.setOnClickListener {
            toggleBookmark()
        }

        actionRow.addView(
            bookmarkButton,
            LinearLayout.LayoutParams(0, dp(47), 1f)
        )

        val savedButton = button(
            "★  My Saved Lessons",
            Color.rgb(75, 50, 135),
            Color.rgb(45, 65, 135)
        )

        val savedParams = LinearLayout.LayoutParams(0, dp(47), 1f)
        savedParams.setMargins(dp(8), 0, 0, 0)

        actionRow.addView(savedButton, savedParams)
        savedButton.setOnClickListener { showSavedLessons() }

        content.addView(actionRow)

        addGap(content, 22)

        val example = getExample()

        addHeading("📖 Lesson Explanation")

        val explanation = text(
            example.description,
            14f,
            muted
        )
        explanation.setLineSpacing(dp(5).toFloat(), 1f)
        content.addView(explanation)

        addGap(content, 20)
        addHeading("💻 Code Example")

        val codeCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(15), dp(14), dp(15))
            background = rounded(Color.rgb(13, 18, 37), 15)
        }

        codeCard.addView(text("● ● ●     CODE EDITOR", 11f, purple, true))
        addGap(codeCard, 12)

        val codeView = TextView(this).apply {
            text = highlightCode(example.code)
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(220, 225, 245))
            setTextIsSelectable(true)
            setLineSpacing(dp(5).toFloat(), 1f)
        }

        codeCard.addView(codeView)
        content.addView(codeCard)

        addGap(content, 18)
        addHeading("▶ Expected Output")

        val outputCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = rounded(Color.rgb(13, 35, 33), 14)
        }

        outputCard.addView(text("OUTPUT", 11f, green, true))
        addGap(outputCard, 9)

        val outputText = text(example.output, 14f, green)
        outputText.typeface = Typeface.MONOSPACE
        outputCard.addView(outputText)

        content.addView(outputCard)

        addGap(content, 23)
        addHeading("🧠 Test Your Knowledge")

        val quizCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(16), dp(15), dp(16))
            background = rounded(card, 17, Color.rgb(75, 80, 140))
        }

        quizCard.addView(text(example.quiz.question, 16f, white, true))
        addGap(quizCard, 14)

        feedback = text("", 13f, muted)
        feedback.setPadding(0, dp(8), 0, dp(8))

        var answered = false

        example.quiz.options.forEachIndexed { index, option ->

            val optionButton = text(
                "${'A' + index}.   $option",
                14f,
                white,
                true
            )

            optionButton.setPadding(dp(13), dp(15), dp(13), dp(15))
            optionButton.background = rounded(
                Color.rgb(31, 38, 70),
                12,
                Color.rgb(65, 75, 130)
            )

            val params = LinearLayout.LayoutParams(-1, -2)
            params.setMargins(0, 0, 0, dp(9))
            quizCard.addView(optionButton, params)

            optionButton.setOnClickListener {

                if (answered) return@setOnClickListener

                answered = true

                if (index == example.quiz.answer) {

                    optionButton.background = rounded(
                        Color.rgb(20, 90, 65),
                        12,
                        green
                    )

                    feedback.text =
                        "✓ Correct answer! ${example.quiz.explanation}"

                    feedback.setTextColor(green)

                    markCompleted()

                } else {

                    optionButton.background = rounded(
                        Color.rgb(100, 30, 45),
                        12,
                        red
                    )

                    feedback.text =
                        "✗ Incorrect. ${example.quiz.explanation}"

                    feedback.setTextColor(red)

                    val correctOption = quizCard.getChildAt(
                        example.quiz.answer + 1
                    ) as? TextView

                    correctOption?.background = rounded(
                        Color.rgb(20, 90, 65),
                        12,
                        green
                    )
                }

                optionButton.isEnabled = false
            }
        }

        quizCard.addView(feedback)
        content.addView(quizCard)

        addGap(content, 20)

        if (youtubeUrl.isNotBlank()) {
            val videoButton = button("▶  WATCH COURSE VIDEOS")

            content.addView(
                videoButton,
                LinearLayout.LayoutParams(-1, dp(50))
            )

            videoButton.setOnClickListener {
                val videoIntent = Intent(
                    this,
                    VideoPlayerActivity::class.java
                )

                videoIntent.putExtra("playlist_title", course)
                videoIntent.putExtra("playlist_url", youtubeUrl)
                startActivity(videoIntent)
            }

            addGap(content, 12)
        }

        val backButton = button(
            "←  BACK TO COURSE",
            Color.rgb(55, 60, 95),
            Color.rgb(38, 45, 75)
        )

        content.addView(
            backButton,
            LinearLayout.LayoutParams(-1, dp(48))
        )

        backButton.setOnClickListener { finish() }
    }

    private fun getExample(): Example {

        val quiz = when (course.lowercase()) {

            "python" -> Quiz(
                "Which keyword is used to define a function in Python?",
                listOf("function", "def", "fun", "define"),
                1,
                "Python uses the def keyword to define functions."
            )

            "java" -> Quiz(
                "Which keyword creates a new object in Java?",
                listOf("class", "static", "new", "void"),
                2,
                "The new keyword creates an object."
            )

            "sql", "mysql" -> Quiz(
                "Which command retrieves records from a database table?",
                listOf("INSERT", "UPDATE", "SELECT", "DELETE"),
                2,
                "SELECT retrieves records from database tables."
            )

            "html" -> Quiz(
                "Which HTML tag creates a hyperlink?",
                listOf("<p>", "<a>", "<h1>", "<img>"),
                1,
                "The anchor tag creates hyperlinks."
            )

            "css" -> Quiz(
                "Which CSS property changes text color?",
                listOf("background", "font-size", "color", "margin"),
                2,
                "The color property controls text color."
            )

            "javascript" -> Quiz(
                "Which keyword declares a block-scoped variable?",
                listOf("var", "let", "define", "int"),
                1,
                "let declares a block-scoped variable."
            )

            else -> Quiz(
                "Which option best describes $topic?",
                listOf(
                    "A programming concept",
                    "A computer monitor",
                    "A keyboard key",
                    "A printer"
                ),
                0,
                "$topic is part of the ${course} learning curriculum."
            )
        }

        val code = when (course.lowercase()) {

            "python" -> """
# Python example
name = "CodeWithGG"
print("Welcome", name)
            """.trimIndent()

            "java" -> """
// Java example
public class Main {
    public static void main(String[] args) {
        System.out.println("Hello CodeWithGG");
    }
}
            """.trimIndent()

            "sql", "mysql" -> """
-- SQL example
SELECT *
FROM students;
            """.trimIndent()

            "html" -> """
<!DOCTYPE html>
<html>
<body>
    <h1>CodeWithGG</h1>
    <p>Learn. Build. Grow.</p>
</body>
</html>
            """.trimIndent()

            "css" -> """
/* CSS example */
h1 {
    color: purple;
    font-size: 28px;
}
            """.trimIndent()

            "javascript" -> """
// JavaScript example
let name = "CodeWithGG";
console.log("Welcome " + name);
            """.trimIndent()

            "kotlin" -> """
// Kotlin example
fun main() {
    val name = "CodeWithGG"
    println(name)
}
            """.trimIndent()

            else -> """
// $course example
// Topic: $topic

print("Welcome to CodeWithGG")
            """.trimIndent()
        }

        val output = when (course.lowercase()) {

            "python" -> """
Welcome CodeWithGG
            """.trimIndent()

            "java" -> """
Hello CodeWithGG
            """.trimIndent()

            "sql", "mysql" -> """
Displays all records
from the students table.
            """.trimIndent()

            "html" -> """
CodeWithGG
Learn. Build. Grow.
            """.trimIndent()

            "css" -> """
Heading displayed
in purple color.
            """.trimIndent()

            "javascript" -> """
Welcome CodeWithGG
            """.trimIndent()

            "kotlin" -> """
CodeWithGG
            """.trimIndent()

            else -> """
Welcome to CodeWithGG
            """.trimIndent()
        }

        val description =
            "In this lesson, you will learn about $topic in $course. " +
            "Understand the concept, study the example, observe the expected output, " +
            "and answer the quiz to test your knowledge."

        return Example(description, code, output, quiz)
    }

    private fun highlightCode(source: String): SpannableString {

        val result = SpannableString(source)

        val keywordColor = Color.rgb(195, 140, 255)
        val stringColor = Color.rgb(120, 220, 160)
        val commentColor = Color.rgb(120, 140, 165)
        val numberColor = Color.rgb(255, 190, 110)

        val keywords = listOf(
            "def", "class", "return", "if", "else",
            "for", "while", "import", "from", "print",
            "public", "static", "void", "new",
            "let", "const", "var", "fun", "val",
            "SELECT", "FROM", "WHERE"
        )

        for (keyword in keywords) {

            val regex = Regex("\\b${Regex.escape(keyword)}\\b")

            regex.findAll(source).forEach { match ->

                result.setSpan(
                    ForegroundColorSpan(keywordColor),
                    match.range.first,
                    match.range.last + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        Regex("\"[^\"]*\"|'[^']*'").findAll(source).forEach {

            result.setSpan(
                ForegroundColorSpan(stringColor),
                it.range.first,
                it.range.last + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        Regex("#[^\\n]*|//[^\\n]*|--[^\\n]*").findAll(source).forEach {

            result.setSpan(
                ForegroundColorSpan(commentColor),
                it.range.first,
                it.range.last + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        Regex("\\b\\d+\\b").findAll(source).forEach {

            result.setSpan(
                ForegroundColorSpan(numberColor),
                it.range.first,
                it.range.last + 1,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        return result
    }

    private fun isBookmarked(): Boolean {
        val saved = preferences.getStringSet(
            bookmarkKey,
            emptySet()
        ) ?: emptySet()

        return saved.contains(lessonKey)
    }

    private fun toggleBookmark() {

        val saved = preferences.getStringSet(
            bookmarkKey,
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        if (saved.contains(lessonKey)) {
            saved.remove(lessonKey)
            Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show()
        } else {
            saved.add(lessonKey)
            Toast.makeText(this, "Lesson bookmarked!", Toast.LENGTH_SHORT).show()
        }

        preferences.edit().putStringSet(bookmarkKey, saved).apply()

        bookmarkButton.text =
            if (saved.contains(lessonKey)) "★  Saved" else "☆  Bookmark"
    }

    private fun showSavedLessons() {

        val saved = preferences.getStringSet(
            bookmarkKey,
            emptySet()
        )?.toList() ?: emptyList()

        if (saved.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("My Saved Lessons")
                .setMessage("You have not bookmarked any lessons yet.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val labels = saved.map { key ->
            key.substringAfter("::", key)
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("★ My Saved Lessons")
            .setItems(labels) { _, which ->

                val selected = saved[which]
                val parts = selected.split("::", limit = 2)

                if (parts.size == 2) {

                    val courseName = parts[0]
                    val lessonName = parts[1]

                    Toast.makeText(
                        this,
                        "$courseName - $lessonName is saved",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun markCompleted() {

        val completed = preferences.getStringSet(
            completedKey,
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        completed.add(lessonKey)

        preferences.edit()
            .putStringSet(completedKey, completed)
            .apply()

        val percent = if (lessonCount > 0) {
            (completed.size * 100 / lessonCount).coerceAtMost(100)
        } else 0

        progressText.text = "$percent% completed"

        Toast.makeText(
            this,
            "Lesson completed! Progress saved.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
