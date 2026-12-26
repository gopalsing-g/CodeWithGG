
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.View
import android.widget.Button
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

    private lateinit var content: LinearLayout
    private lateinit var quizContainer: LinearLayout

    private var course = "Python"
    private var topic = "Introduction to Python"
    private var lessonIndex = 1
    private var answered = false

    private val preferences by lazy {
        getSharedPreferences("codewithgg_learning", MODE_PRIVATE)
    }

    private data class LessonExample(
        val explanation: String,
        val code: String,
        val output: String,
        val question: String,
        val options: List<String>,
        val answer: Int,
        val explanationAnswer: String
    )

    private fun exampleForCourse(): LessonExample {
        return when (course) {

            "Python" -> LessonExample(
                "Python uses print() to display information. " +
                    "Variables store values that can be reused.",
                "name = \"CodeWithGG\"\n" +
                    "age = 25\n\n" +
                    "print(\"Welcome\", name)\n" +
                    "print(\"Age:\", age)",
                "Welcome CodeWithGG\nAge: 25",
                "Which function displays output in Python?",
                listOf("input()", "print()", "display()", "write()"),
                1,
                "print() displays information in the Python console."
            )

            "Java" -> LessonExample(
                "Java uses System.out.println() to print a line. " +
                    "The main() method is the starting point of a basic Java application.",
                "public class Main {\n" +
                    "    public static void main(String[] args) {\n" +
                    "        System.out.println(\"Hello CodeWithGG\");\n" +
                    "    }\n}",
                "Hello CodeWithGG",
                "Which statement prints a line in Java?",
                listOf(
                    "System.out.println()",
                    "print()",
                    "echo()",
                    "Console.write()"
                ),
                0,
                "System.out.println() prints text and moves to a new line."
            )

            "SQL", "MySQL" -> LessonExample(
                "SQL SELECT retrieves data from a database table. " +
                    "You can specify the columns you want to retrieve.",
                "SELECT name, city\n" +
                    "FROM students\n" +
                    "WHERE city = 'Sangamner';",
                "name       | city\n" +
                    "-----------|----------\n" +
                    "Amit       | Sangamner\n" +
                    "Priya      | Sangamner",
                "Which command retrieves records from a table?",
                listOf("INSERT", "UPDATE", "SELECT", "DELETE"),
                2,
                "SELECT retrieves data from one or more database tables."
            )

            "HTML" -> LessonExample(
                "HTML creates the structure of web pages. " +
                    "The anchor tag creates a clickable hyperlink.",
                "<!DOCTYPE html>\n" +
                    "<html>\n" +
                    "<body>\n" +
                    "  <h1>CodeWithGG</h1>\n" +
                    "  <a href=\"https://example.com\">Visit</a>\n" +
                    "</body>\n" +
                    "</html>",
                "CodeWithGG\n" +
                    "Visit  (clickable hyperlink)",
                "Which HTML tag creates a hyperlink?",
                listOf("<p>", "<img>", "<a>", "<h1>"),
                2,
                "The <a> tag creates a hyperlink using its href attribute."
            )

            "CSS" -> LessonExample(
                "CSS controls the appearance of HTML elements. " +
                    "The color property changes text colour.",
                "h1 {\n" +
                    "    color: purple;\n" +
                    "    font-size: 28px;\n" +
                    "}",
                "Heading text appears purple\n" +
                    "Font size: 28px",
                "Which CSS property changes text colour?",
                listOf("background", "color", "font-size", "margin"),
                1,
                "The color property sets the foreground colour of text."
            )

            "JavaScript" -> LessonExample(
                "JavaScript uses let to declare a block-scoped variable. " +
                    "console.log() displays information in the console.",
                "let name = \"CodeWithGG\";\n" +
                    "let score = 100;\n\n" +
                    "console.log(name);\n" +
                    "console.log(score);",
                "CodeWithGG\n100",
                "Which keyword declares a block-scoped variable?",
                listOf("var", "let", "print", "echo"),
                1,
                "let declares a variable whose scope is limited to its block."
            )

            else -> LessonExample(
                "This lesson introduces an important concept in $course. " +
                    "Study the example and understand how each statement works.",
                "// $course example\n" +
                    "Start learning\n" +
                    "Understand the concept\n" +
                    "Practice with an example",
                "Example completed successfully",
                "What is the best way to learn $course?",
                listOf(
                    "Only read the title",
                    "Skip practical work",
                    "Study and practise examples",
                    "Avoid revision"
                ),
                2,
                "Learning concepts and practising examples helps build practical skills."
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        course = intent.getStringExtra("course_name") ?: "Python"
        topic = intent.getStringExtra("topic_name") ?: "Introduction to Python"
        lessonIndex = intent.getIntExtra("lesson_index", 1)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        buildScreen()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun panel(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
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

    private fun button(
        value: String,
        first: Int = purple,
        second: Int = blue
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(white)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(12), dp(13), dp(12), dp(13))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(first, second)
            ).apply {
                cornerRadius = dp(13).toFloat()
            }
            isClickable = true
            isFocusable = true
        }
    }

    private fun addGap(parent: LinearLayout, height: Int = 12) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun addPanel(
        parent: LinearLayout,
        padding: Int = 16
    ): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(padding), dp(padding), dp(padding), dp(padding))
            background = panel(card, 17)
            parent.addView(
                this,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(13)
                }
            )
        }
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)
        scroll.isFillViewport = true

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(30))
        }

        scroll.addView(content)
        setContentView(scroll)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val back = button("← BACK")
        header.addView(back, LinearLayout.LayoutParams(dp(100), dp(44)))
        back.setOnClickListener { finish() }

        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        heading.addView(text("INTERACTIVE LEARNING", 15f, white, true))
        heading.addView(text("CODEWITHGG ACADEMY", 10f, purple, true))
        header.addView(heading)

        content.addView(header)
        addGap(content, 20)

        content.addView(text(course, 25f, white, true))
        content.addView(text(topic, 14f, muted))
        addGap(content, 15)

        buildProgressCard()
        buildLessonCard()
        buildCodeCard()
        buildOutputCard()
        buildQuizCard()
        buildBookmarkCard()
    }

    private fun buildProgressCard() {
        val completed = preferences.getStringSet(
            "completed_lessons", emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        val total = 10
        val progress = (completed.size.coerceAtMost(total) * 100) / total

        val panel = addPanel(content)
        panel.addView(text("YOUR LEARNING PROGRESS", 12f, purple, true))
        addGap(panel, 7)
        panel.addView(text("$progress% completed", 23f, white, true))

        val bar = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(purple, blue)
            ).apply { cornerRadius = dp(8).toFloat() }
        }

        val track = FrameLayout(this).apply {
            background = panel(Color.rgb(45, 49, 75), 8)
            addView(
                bar,
                FrameLayout.LayoutParams(
                    (resources.displayMetrics.widthPixels * 0.82f *
                        progress / 100f).toInt().coerceAtLeast(0),
                    dp(9)
                )
            )
        }

        panel.addView(
            track,
            LinearLayout.LayoutParams(-1, dp(9))
        )
        addGap(panel, 5)
        panel.addView(
            text("${completed.size} completed lesson records saved on this device", 11f, muted)
        )
    }

    private fun buildLessonCard() {
        val example = exampleForCourse()
        val panel = addPanel(content)

        panel.addView(text("📖  LESSON NOTES", 15f, purple, true))
        addGap(panel, 10)
        panel.addView(text(topic, 19f, white, true))
        addGap(panel, 8)
        panel.addView(text(example.explanation, 14f, muted))
    }

    private fun highlightCode(code: String): SpannableString {
        val result = SpannableString(code)

        val keywords = listOf(
            "def", "class", "if", "else", "for", "while",
            "return", "import", "from", "let", "const", "var",
            "public", "static", "void", "new", "SELECT", "FROM",
            "WHERE", "INSERT", "UPDATE", "DELETE"
        )

        keywords.forEach { word ->
            val regex = Regex("\\b${Regex.escape(word)}\\b")
            regex.findAll(code).forEach { match ->
                result.setSpan(
                    ForegroundColorSpan(Color.rgb(190, 145, 255)),
                    match.range.first,
                    match.range.last + 1,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        Regex("\"[^\"]*\"|'[^']*'").findAll(code).forEach { match ->
            result.setSpan(
                ForegroundColorSpan(Color.rgb(125, 220, 160)),
                match.range.first,
                match.range.last + 1,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        Regex("//[^\\n]*|#[^\\n]*").findAll(code).forEach { match ->
            result.setSpan(
                ForegroundColorSpan(Color.rgb(125, 145, 170)),
                match.range.first,
                match.range.last + 1,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        return result
    }

    private fun buildCodeCard() {
        val example = exampleForCourse()
        val panel = addPanel(content)

        panel.addView(text("💻  CODE EXAMPLE", 15f, purple, true))
        addGap(panel, 10)

        val code = TextView(this).apply {
            text = highlightCode(example.code)
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(220, 225, 245))
            setPadding(dp(13), dp(14), dp(13), dp(14))
            background = panel(Color.rgb(8, 13, 28), 12)
            setTextIsSelectable(true)
        }

        panel.addView(
            code,
            LinearLayout.LayoutParams(-1, -2)
        )
    }

    private fun buildOutputCard() {
        val example = exampleForCourse()
        val panel = addPanel(content)

        panel.addView(text("▶  EXPECTED OUTPUT", 15f, green, true))
        addGap(panel, 10)

        val output = TextView(this).apply {
            text = example.output
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(140, 235, 175))
            setPadding(dp(13), dp(14), dp(13), dp(14))
            background = panel(Color.rgb(7, 25, 24), 12)
        }

        panel.addView(output)
        addGap(panel, 7)
        panel.addView(
            text("This is the expected output for the example above.", 10f, muted)
        )
    }

    private fun buildQuizCard() {
        val example = exampleForCourse()
        val panel = addPanel(content)

        panel.addView(text("🧠  KNOWLEDGE CHECK", 15f, purple, true))
        addGap(panel, 10)
        panel.addView(text(example.question, 16f, white, true))
        addGap(panel, 12)

        quizContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        panel.addView(quizContainer)

        example.options.forEachIndexed { index, option ->
            val choice = button(
                "${'A' + index}.  $option",
                Color.rgb(43, 48, 82),
                Color.rgb(31, 39, 69)
            )

            val params = LinearLayout.LayoutParams(-1, dp(48))
            params.bottomMargin = dp(8)
            quizContainer.addView(choice, params)

            choice.setOnClickListener {
                checkAnswer(index)
            }
        }

        addGap(panel, 5)

        val retry = button("TRY AGAIN")
        panel.addView(retry)
        retry.setOnClickListener {
            answered = false
            buildScreen()
        }
    }

    private fun checkAnswer(selected: Int) {
        if (answered) {
            Toast.makeText(this, "You have already answered this question.", Toast.LENGTH_SHORT).show()
            return
        }

        answered = true
        val example = exampleForCourse()
        val correct = selected == example.answer

        val choices = quizContainer.children()
        choices.forEachIndexed { index, view ->
            if (view is TextView) {
                view.isEnabled = false
                view.alpha = 0.65f
                if (index == example.answer) {
                    view.background = panel(Color.rgb(18, 105, 70), 13)
                } else if (index == selected) {
                    view.background = panel(Color.rgb(125, 42, 55), 13)
                }
            }
        }

        if (correct) {
            val scores = preferences.getInt("quiz_score", 0) + 1
            preferences.edit().putInt("quiz_score", scores).apply()
        }

        val key = "$course|$topic"
        val completed = preferences.getStringSet(
            "completed_lessons", emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        completed.add(key)
        preferences.edit()
            .putStringSet("completed_lessons", completed)
            .apply()

        val message = if (correct) {
            "Correct answer! Well done."
        } else {
            "Not quite. The correct answer is ${example.options[example.answer]}."
        }

        AlertDialog.Builder(this)
            .setTitle(if (correct) "🎉 Excellent!" else "Keep Learning!")
            .setMessage("$message\n\n${example.explanationAnswer}")
            .setPositiveButton("Continue") { _, _ ->
                buildScreen()
            }
            .show()
    }

    private fun buildBookmarkCard() {
        val panel = addPanel(content)
        val saved = isBookmarked()

        panel.addView(text("🔖  SAVE THIS LESSON", 14f, purple, true))
        addGap(panel, 8)

        val save = button(
            if (saved) "★  REMOVE BOOKMARK" else "☆  BOOKMARK LESSON"
        )
        panel.addView(save)
        save.setOnClickListener {
            toggleBookmark()
            buildScreen()
        }

        addGap(panel, 10)

        val viewSaved = button(
            "VIEW SAVED LESSONS",
            Color.rgb(45, 55, 90),
            Color.rgb(35, 45, 75)
        )
        panel.addView(viewSaved)
        viewSaved.setOnClickListener { showSavedLessons() }

        addGap(panel, 8)
        val score = preferences.getInt("quiz_score", 0)
        panel.addView(text("Total correct quiz answers: $score", 12f, muted))
    }

    private fun isBookmarked(): Boolean {
        val saved = preferences.getStringSet(
            "bookmarks", emptySet()
        ) ?: emptySet()
        return saved.contains("$course|$topic")
    }

    private fun toggleBookmark() {
        val saved = preferences.getStringSet(
            "bookmarks", emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        val key = "$course|$topic"

        if (saved.contains(key)) {
            saved.remove(key)
            Toast.makeText(this, "Bookmark removed.", Toast.LENGTH_SHORT).show()
        } else {
            saved.add(key)
            Toast.makeText(this, "Lesson bookmarked!", Toast.LENGTH_SHORT).show()
        }

        preferences.edit().putStringSet("bookmarks", saved).apply()
    }

    private fun showSavedLessons() {
        val saved = preferences.getStringSet(
            "bookmarks", emptySet()
        )?.toList() ?: emptyList()

        if (saved.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Saved Lessons")
                .setMessage("You have not bookmarked any lessons yet.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("🔖 Your Saved Lessons")
            .setItems(saved.toTypedArray()) { _, which ->
                val parts = saved[which].split("|", limit = 2)
                if (parts.size == 2) {
                    course = parts[0]
                    topic = parts[1]
                    buildScreen()
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }
}
