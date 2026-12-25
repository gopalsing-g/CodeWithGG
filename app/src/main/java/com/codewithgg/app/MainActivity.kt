
package com.codewithgg.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
 
class MainActivity : Activity() {

    private val channel =
        "https://www.youtube.com/@CodeWithGG"

    private val bg = Color.rgb(15, 15, 28)
    private val card = Color.rgb(31, 31, 50)
    private val purple = Color.rgb(139, 92, 246)
    private val white = Color.WHITE
    private val gray = Color.LTGRAY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 30, 20, 30)
        }

        scroll.addView(layout)
        setContentView(scroll)

                // CodeWithGG Official Logo
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.codewithgg_logo)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = "CodeWithGG Official Logo"
        }
        
        val logoParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (220 * resources.displayMetrics.density).toInt()
        )
        
        logoParams.bottomMargin =
            (16 * resources.displayMetrics.density).toInt()
        
        layout.addView(logo, 0, logoParams)
        
        // App Header
        layout.addView(label(
            "CODEWITHGG",
            28,
            purple,
            true
        ))

        layout.addView(label(
            "Learn. Build. Grow.",
            24,
            white,
            true
        ))

        layout.addView(label(
            "Welcome to your programming learning hub!",
            15,
            gray
        ))

        // YouTube Channel Card
        addSection(
            layout,
            "YouTube Channel",
            "Watch programming tutorials, practical projects and technology lessons."
        )

        addButton(layout, "▶ Visit YouTube Channel") {
            openLink(channel)
        }

        addButton(layout, "Subscribe to CodeWithGG") {
            openLink(channel)
        }

        // Learning Categories
        layout.addView(label(
            "Explore Courses",
            23,
            white,
            true
        ))

        val courses = listOf(
            "Python Programming",
            "SQL & Database",
            "Data Analytics",
            "Data Science",
            "Artificial Intelligence",
            "Machine Learning",
            "Web Development",
            "DevOps",
            "SAP ABAP"
        )

        courses.forEach { course ->

            addButton(layout, "📚 $course") {
                val url = channel +
                    "/search?query=" +
                    Uri.encode(course)

                openLink(url)
            }
        }

        // Share Section
        addSection(
            layout,
            "Share CodeWithGG",
            "Share our YouTube channel with your friends and students."
        )

        addButton(layout, "Share Channel") {
            shareChannel()
        }

        // Footer
        layout.addView(label(
            "CodeWithGG © 2026",
            14,
            gray,
            false
        ).apply {
            gravity = Gravity.CENTER
        })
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

            setPadding(0, 12, 0, 12)
        }
    }

    private fun addSection(
        parent: LinearLayout,
        title: String,
        description: String
    ) {

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            background = rounded(card, 18)
        }

        container.addView(label(
            title, 20, white, true
        ))

        container.addView(label(
            description, 14, gray
        ))

        parent.addView(container, margin(20))
    }

    private fun addButton(
        parent: LinearLayout,
        title: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = title
            textSize = 14f
            isAllCaps = false
            setTextColor(white)
            background = rounded(purple, 14)

            setOnClickListener {
                action()
            }
        }

        parent.addView(button, margin(8))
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
                "Unable to open YouTube",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun shareChannel() {

        val intent = Intent(Intent.ACTION_SEND).apply {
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
            cornerRadius = radius.toFloat()
        }
    }

    private fun margin(
        bottom: Int
    ): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = bottom
        }
    }
}
