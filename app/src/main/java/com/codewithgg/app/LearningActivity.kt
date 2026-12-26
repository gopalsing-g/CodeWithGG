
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
    private lateinit var quizContainer: LinearLayout

    private var questionIndex = 0
    private var score = 0
    private var answered = false

    private lateinit var questions: List<Quiz>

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
        val output: String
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

        questions = getQuestions()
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

        updateProgress()

        progressText = text("0% completed", 13f, green, true)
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
                1f
            )
        )

        content.addView(
            track,
            LinearLayout.LayoutParams(-1, dp(9))
        )

        addGap(content, 17)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        bookmarkButton = button("☆  Bookmark")
        bookmarkButton.text =
            if (isBookmarked()) "★  Saved" else "☆  Bookmark"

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

        val explanation = text(example.description, 14f, muted)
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
        content.addView(
            text("10 questions • 4 options each • 70% to pass", 12f, muted)
        )
        addGap(content, 12)

        quizContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(16), dp(15), dp(16))
            background = rounded(card, 17, Color.rgb(75, 80, 140))
        }

        content.addView(quizContainer)

        renderQuestion()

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

    private fun updateProgress() {

        val completed = preferences.getStringSet(
            completedKey,
            emptySet()
        ) ?: emptySet()

        val percent = if (lessonCount > 0) {
            (completed.size * 100 / lessonCount).coerceAtMost(100)
        } else {
            0
        }

        if (::progressText.isInitialized) {
            progressText.text = "$percent% completed"
        }

        if (::progressBar.isInitialized) {
            val params = progressBar.layoutParams
            if (params != null) {
                params.width = -1
                progressBar.layoutParams = params
            }
        }
    }

    private fun renderQuestion() {

        quizContainer.removeAllViews()
        answered = false

        if (questionIndex >= questions.size) {
            showQuizResult()
            return
        }

        val current = questions[questionIndex]

        quizContainer.addView(
            text(
                "QUESTION ${questionIndex + 1} OF ${questions.size}",
                12f,
                purple,
                true
            )
        )

        addGap(quizContainer, 8)

        quizContainer.addView(
            text("Current Score: $score", 13f, green, true)
        )

        addGap(quizContainer, 15)

        val questionText = text(current.question, 17f, white, true)
        questionText.setLineSpacing(dp(4).toFloat(), 1f)
        quizContainer.addView(questionText)

        addGap(quizContainer, 15)

        current.options.forEachIndexed { index, option ->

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

            quizContainer.addView(optionButton, params)

            optionButton.setOnClickListener {

                if (answered) return@setOnClickListener

                answered = true

                if (index == current.answer) {
                    score++

                    optionButton.background = rounded(
                        Color.rgb(20, 90, 65),
                        12,
                        green
                    )
                } else {
                    optionButton.background = rounded(
                        Color.rgb(100, 30, 45),
                        12,
                        red
                    )
                }

                for (i in current.options.indices) {
                    if (i == current.answer) {
                        val correctButton =
                            quizContainer.getChildAt(i + 4) as? TextView

                        correctButton?.background = rounded(
                            Color.rgb(20, 90, 65),
                            12,
                            green
                        )
                    }
                }

                val result = if (index == current.answer) {
                    "✓ Correct answer!"
                } else {
                    "✗ Incorrect answer. Correct answer: ${current.options[current.answer]}"
                }

                val feedback = text(
                    "$result\n${current.explanation}",
                    13f,
                    if (index == current.answer) green else red
                )

                feedback.setLineSpacing(dp(4).toFloat(), 1f)
                feedback.setPadding(0, dp(12), 0, dp(12))
                quizContainer.addView(feedback)

                quizContainer.addView(
                    text("Score: $score / ${questions.size}", 13f, green, true)
                )

                val nextButton = button(
                    if (questionIndex == questions.lastIndex) {
                        "VIEW FINAL RESULT →"
                    } else {
                        "NEXT QUESTION →"
                    }
                )

                val nextParams = LinearLayout.LayoutParams(-1, dp(48))
                nextParams.setMargins(0, dp(15), 0, 0)
                quizContainer.addView(nextButton, nextParams)

                nextButton.setOnClickListener {
                    questionIndex++
                    renderQuestion()
                }

                for (i in 0 until current.options.size) {
                    quizContainer.getChildAt(i + 3)?.isEnabled = false
                }
            }
        }
    }

    private fun showQuizResult() {

        quizContainer.removeAllViews()

        val percentage = score * 100 / questions.size
        val passed = percentage >= 70

        quizContainer.gravity = Gravity.CENTER_HORIZONTAL

        quizContainer.addView(
            text(
                if (passed) "🏆 QUIZ PASSED!" else "📘 KEEP PRACTICING!",
                22f,
                if (passed) green else red,
                true
            )
        )

        addGap(quizContainer, 15)

        quizContainer.addView(
            text("$score / ${questions.size}", 34f, white, true)
        )

        quizContainer.addView(
            text("$percentage% Score", 17f, purple, true)
        )

        addGap(quizContainer, 12)

        quizContainer.addView(
            text(
                if (passed) {
                    "Excellent work! You passed this lesson. Your progress has been saved."
                } else {
                    "You need at least 70% to pass. Review the lesson and try again."
                },
                14f,
                muted
            )
        )

        addGap(quizContainer, 18)

        if (passed) {
            markCompleted()

            val success = text(
                "✓ LESSON COMPLETED",
                13f,
                green,
                true
            )
            success.gravity = Gravity.CENTER
            quizContainer.addView(success)
            addGap(quizContainer, 12)
        }

        val retryButton = button(
            "↻  RETRY QUIZ",
            Color.rgb(75, 50, 135),
            Color.rgb(45, 65, 135)
        )

        quizContainer.addView(
            retryButton,
            LinearLayout.LayoutParams(-1, dp(48))
        )

        retryButton.setOnClickListener {
            questionIndex = 0
            score = 0
            renderQuestion()
        }
    }

    private fun getQuestions(): List<Quiz> {

        return when (course.lowercase()) {

            "python" -> listOf(
                Quiz("Which keyword defines a function in Python?",
                    listOf("function", "def", "fun", "define"), 1,
                    "Python uses def to define a function."),

                Quiz("Which function displays output?",
                    listOf("input()", "show()", "print()", "display()"), 2,
                    "print() displays output in Python."),

                Quiz("Which symbol creates a list?",
                    listOf("{}", "()", "[]", "<>"), 2,
                    "Square brackets create a Python list."),

                Quiz("What is the first index of a Python list?",
                    listOf("0", "1", "-1", "2"), 0,
                    "Python indexing starts from zero."),

                Quiz("Which operator checks equality?",
                    listOf("=", "==", "!=", "<>"), 1,
                    "Double equals compares two values."),

                Quiz("Which keyword starts a loop over a sequence?",
                    listOf("repeat", "loop", "for", "iterate"), 2,
                    "The for keyword iterates over a sequence."),

                Quiz("Which function returns the length of a list?",
                    listOf("size()", "count()", "length()", "len()"), 3,
                    "len() returns the number of items."),

                Quiz("Which data type stores key-value pairs?",
                    listOf("List", "Tuple", "Dictionary", "Set"), 2,
                    "A dictionary stores key-value pairs."),

                Quiz("Which keyword sends a value back from a function?",
                    listOf("break", "return", "continue", "pass"), 1,
                    "return sends a result back to the caller."),

                Quiz("What is int('5')?",
                    listOf("5 as an integer", "A string", "5.0", "An error"), 0,
                    "int() converts the string into an integer.")
            )

            "sql", "mysql", "sql and database" -> listOf(
                Quiz("Which SQL command retrieves records?",
                    listOf("INSERT", "UPDATE", "SELECT", "DELETE"), 2,
                    "SELECT retrieves data from a table."),

                Quiz("Which clause filters records?",
                    listOf("ORDER BY", "WHERE", "GROUP BY", "JOIN"), 1,
                    "WHERE applies a condition to records."),

                Quiz("Which command adds new records?",
                    listOf("INSERT", "ALTER", "DROP", "SELECT"), 0,
                    "INSERT adds new records to a table."),

                Quiz("Which command modifies existing records?",
                    listOf("CREATE", "UPDATE", "SELECT", "SHOW"), 1,
                    "UPDATE changes existing records."),

                Quiz("Which command removes records?",
                    listOf("DELETE", "CREATE", "ALTER", "SELECT"), 0,
                    "DELETE removes records from a table."),

                Quiz("What uniquely identifies a row?",
                    listOf("Foreign key", "Primary key", "Column", "View"), 1,
                    "A primary key uniquely identifies each row."),

                Quiz("Which clause sorts query results?",
                    listOf("WHERE", "HAVING", "ORDER BY", "LIMIT"), 2,
                    "ORDER BY sorts the result set."),

                Quiz("Which function counts rows?",
                    listOf("SUM()", "AVG()", "COUNT()", "MAX()"), 2,
                    "COUNT() returns the number of rows."),

                Quiz("Which operation combines related tables?",
                    listOf("JOIN", "DELETE", "DROP", "INSERT"), 0,
                    "JOIN combines related rows from tables."),

                Quiz("Which command creates a table?",
                    listOf("MAKE TABLE", "NEW TABLE", "CREATE TABLE", "ADD TABLE"), 2,
                    "CREATE TABLE creates a new table.")
            )

            "java" -> listOf(
                Quiz("Which keyword creates an object?",
                    listOf("class", "static", "new", "void"), 2,
                    "new creates an object in Java."),

                Quiz("Which method is the usual Java entry point?",
                    listOf("start()", "main()", "run()", "init()"), 1,
                    "The main method is the standard entry point."),

                Quiz("Which type stores whole numbers?",
                    listOf("int", "String", "boolean", "char[]"), 0,
                    "int stores integer values."),

                Quiz("Which symbol starts a single-line comment?",
                    listOf("##", "//", "<!--", "**"), 1,
                    "// starts a single-line comment."),

                Quiz("Which type stores text?",
                    listOf("int", "double", "String", "boolean"), 2,
                    "String represents text."),

                Quiz("Which keyword inherits a class?",
                    listOf("implements", "extends", "inherits", "superclass"), 1,
                    "extends is used for class inheritance."),

                Quiz("Which keyword belongs to a class rather than an object?",
                    listOf("static", "private", "new", "this"), 0,
                    "static members belong to the class."),

                Quiz("Which method compares String contents?",
                    listOf("==", "equals()", "compare", "same()"), 1,
                    "equals() compares String contents."),

                Quiz("Which statement prints text?",
                    listOf("System.out.println()", "Console.write()", "printline()", "echo()"), 0,
                    "System.out.println() prints a line."),

                Quiz("Which keyword declares a class?",
                    listOf("object", "struct", "class", "define"), 2,
                    "class declares a Java class.")
            )

            "html" -> listOf(
                Quiz("Which tag creates a hyperlink?",
                    listOf("<p>", "<a>", "<h1>", "<img>"), 1,
                    "The anchor tag creates hyperlinks."),

                Quiz("Which tag creates a paragraph?",
                    listOf("<p>", "<div>", "<br>", "<hr>"), 0,
                    "The p tag defines a paragraph."),

                Quiz("Which tag displays an image?",
                    listOf("<picture-src>", "<image>", "<img>", "<src>"), 2,
                    "The img tag embeds an image."),

                Quiz("Which attribute specifies a link destination?",
                    listOf("src", "href", "alt", "title"), 1,
                    "href specifies the hyperlink destination."),

                Quiz("Which tag creates the largest standard heading?",
                    listOf("<h6>", "<head>", "<h1>", "<heading>"), 2,
                    "h1 is the highest-level heading."),

                Quiz("Which tag inserts a line break?",
                    listOf("<break>", "<lb>", "<br>", "<newline>"), 2,
                    "br inserts a line break."),

                Quiz("Which tag creates an unordered list?",
                    listOf("<ol>", "<ul>", "<li>", "<list>"), 1,
                    "ul creates an unordered list."),

                Quiz("Which tag creates a form?",
                    listOf("<input>", "<form>", "<button>", "<fieldset-only>"), 1,
                    "form groups form controls."),

                Quiz("Which declaration identifies an HTML5 document?",
                    listOf("<html5>", "<!DOCTYPE html>", "<document>", "<doctype5>"), 1,
                    "DOCTYPE html declares an HTML5 document."),

                Quiz("Which attribute provides alternative image text?",
                    listOf("href", "src", "alt", "name"), 2,
                    "alt provides alternative text for an image.")
            )

            "css" -> listOf(
                Quiz("Which property changes text color?",
                    listOf("background", "font-size", "color", "margin"), 2,
                    "color changes text color."),

                Quiz("Which property changes background color?",
                    listOf("background-color", "text-color", "font", "border"), 0,
                    "background-color sets the background color."),

                Quiz("Which property controls outer spacing?",
                    listOf("padding", "margin", "border", "width"), 1,
                    "margin controls space outside an element."),

                Quiz("Which property controls inner spacing?",
                    listOf("padding", "margin", "outline", "position"), 0,
                    "padding controls space inside an element."),

                Quiz("Which selector targets an ID?",
                    listOf(".name", "#name", "*name", "@name"), 1,
                    "# selects an element by ID."),

                Quiz("Which selector targets a class?",
                    listOf("#box", ".box", "@box", "$box"), 1,
                    "A dot selects a class."),

                Quiz("Which value enables a flex container?",
                    listOf("display: block", "display: flex", "position: flex", "flex: display"), 1,
                    "display: flex enables Flexbox layout."),

                Quiz("Which property adds a border?",
                    listOf("outline-color", "border", "edge", "frame"), 1,
                    "border adds an element border."),

                Quiz("Which property controls text size?",
                    listOf("font-size", "text-weight", "size", "font-style"), 0,
                    "font-size controls the size of text."),

                Quiz("Which pseudo-class applies on pointer hover?",
                    listOf(":active", ":focus", ":hover", ":visited"), 2,
                    ":hover applies while an element is hovered.")
            )

            "javascript" -> listOf(
                Quiz("Which keyword declares a block-scoped variable?",
                    listOf("var", "let", "define", "int"), 1,
                    "let declares a block-scoped variable."),

                Quiz("Which keyword declares a constant?",
                    listOf("var", "let", "const", "static"), 2,
                    "const declares a variable that cannot be reassigned."),

                Quiz("Which function prints to the browser console?",
                    listOf("print()", "console.log()", "echo()", "writeConsole()"), 1,
                    "console.log() writes to the console."),

                Quiz("Which operator checks strict equality?",
                    listOf("=", "==", "===", "!="), 2,
                    "=== checks equality without type conversion."),

                Quiz("Which structure stores multiple values?",
                    listOf("Array", "Boolean", "Number", "Symbol"), 0,
                    "An array stores multiple values."),

                Quiz("Which keyword declares a function?",
                    listOf("method", "function", "define", "func"), 1,
                    "function declares a function."),

                Quiz("Which method selects an element by ID?",
                    listOf("getElementById()", "queryID()", "selectByName()", "findID()"), 0,
                    "document.getElementById() selects by ID."),

                Quiz("Which method registers an event handler?",
                    listOf("addEventListener()", "addEvent()", "listenTo()", "onEvent()"), 0,
                    "addEventListener() registers an event listener."),

                Quiz("What does JSON stand for?",
                    listOf("Java Source Object Network", "JavaScript Object Notation", "Java System Output Name", "Joined Script Object Number"), 1,
                    "JSON means JavaScript Object Notation."),

                Quiz("Which array method transforms each item?",
                    listOf("filter()", "map()", "push()", "pop()"), 1,
                    "map() creates a transformed array.")
            )

            "kotlin" -> listOf(
                Quiz("Which keyword declares a function?",
                    listOf("function", "def", "fun", "method"), 2,
                    "Kotlin uses fun to declare functions."),

                Quiz("Which keyword declares a read-only variable?",
                    listOf("var", "val", "let", "const"), 1,
                    "val declares a read-only reference."),

                Quiz("Which keyword declares a mutable variable?",
                    listOf("val", "var", "fun", "class"), 1,
                    "var declares a variable that can be reassigned."),

                Quiz("Which function prints output?",
                    listOf("echo()", "printLine()", "println()", "display()"), 2,
                    "println() prints output with a new line."),

                Quiz("Which keyword declares a class?",
                    listOf("objectType", "class", "struct", "define"), 1,
                    "class declares a Kotlin class."),

                Quiz("Which expression supports multiple branches?",
                    listOf("switch", "when", "choose", "case"), 1,
                    "when is Kotlin's multi-branch conditional expression."),

                Quiz("Which type represents text?",
                    listOf("Int", "Boolean", "String", "Double"), 2,
                    "String represents text."),

                Quiz("Which value represents no value?",
                    listOf("empty", "zero", "null", "false"), 2,
                    "null represents the absence of a value."),

                Quiz("Which keyword declares a data class?",
                    listOf("data", "record", "model", "value"), 0,
                    "data class generates useful data methods."),

                Quiz("What does ?. do?",
                    listOf("Adds two values", "Safe call", "Declares a class", "Creates a loop"), 1,
                    "The safe-call operator avoids calling on a null receiver.")
            )

            else -> listOf(
                Quiz("What is the main purpose of learning $course?",
                    listOf("Develop technical skills", "Clean a monitor", "Print documents only", "Change screen brightness"), 0,
                    "Learning this subject develops technical skills."),

                Quiz("What is an algorithm?",
                    listOf("A step-by-step procedure", "A monitor", "A keyboard", "A cable"), 0,
                    "An algorithm is a sequence of steps to solve a problem."),

                Quiz("What is debugging?",
                    listOf("Finding and fixing errors", "Deleting all files", "Installing a monitor", "Changing wallpaper"), 0,
                    "Debugging identifies and fixes errors."),

                Quiz("What is a variable?",
                    listOf("A named storage location", "A printer", "A screen", "A network cable"), 0,
                    "A variable stores a value."),

                Quiz("What is testing?",
                    listOf("Checking expected behavior", "Turning off a computer", "Formatting text", "Changing a password only"), 0,
                    "Testing checks whether software behaves as expected."),

                Quiz("What is documentation?",
                    listOf("Written information about a system", "A keyboard shortcut", "A monitor setting", "A computer virus"), 0,
                    "Documentation explains how a system works."),

                Quiz("What is a database?",
                    listOf("An organized collection of data", "A display device", "A mouse", "A power cable"), 0,
                    "A database stores organized information."),

                Quiz("What is the purpose of a function?",
                    listOf("Reuse a block of code", "Increase screen size", "Delete an operating system", "Connect a printer"), 0,
                    "Functions help organize and reuse code."),

                Quiz("What is an input?",
                    listOf("Data provided to a system", "Only the final result", "A screen color", "A power supply"), 0,
                    "Input is data supplied to a system."),

                Quiz("What is an output?",
                    listOf("A result produced by a system", "A keyboard", "A programming language only", "A computer case"), 0,
                    "Output is the result produced by a system.")
            )
        }
    }

    private fun getExample(): Example {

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

            "sql", "mysql", "sql and database" -> """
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

            "python", "javascript" -> "Welcome CodeWithGG"
            "java" -> "Hello CodeWithGG"
            "sql", "mysql", "sql and database" ->
                "Displays all records\nfrom the students table."
            "html" -> "CodeWithGG\nLearn. Build. Grow."
            "css" -> "Heading displayed\nin purple color."
            "kotlin" -> "CodeWithGG"
            else -> "Welcome to CodeWithGG"
        }

        val description =
            "In this lesson, you will learn about $topic in $course. " +
            "Understand the concept, study the example, observe the expected output, " +
            "and answer the 10-question quiz to test your knowledge."

        return Example(description, code, output)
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
                    Toast.makeText(
                        this,
                        "${parts[0]} - ${parts[1]} is saved",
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

        val wasAlreadyCompleted = completed.contains(lessonKey)

        completed.add(lessonKey)

        preferences.edit()
            .putStringSet(completedKey, completed)
            .apply()

        val percent = if (lessonCount > 0) {
            (completed.size * 100 / lessonCount).coerceAtMost(100)
        } else {
            0
        }

        progressText.text = "$percent% completed"

        if (!wasAlreadyCompleted) {
            Toast.makeText(
                this,
                "Lesson completed! Progress saved.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
