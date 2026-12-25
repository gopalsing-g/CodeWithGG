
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

    private val channel = "https://www.youtube.com/@CodeWithGG"

    private val bg = Color.rgb(15, 15, 28)
    private val card = Color.rgb(31, 31, 50)
    private val purple = Color.rgb(139, 92, 246)
    private val white = Color.WHITE
    private val gray = Color.LTGRAY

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

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 30)
        }

        scroll.addView(layout)
        setContentView(scroll)

        // Original CodeWithGG Logo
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

        layout.addView(logo, logoParams)

        layout.addView(label("CODEWITHGG", 28, purple, true))
        layout.addView(label("Learn. Build. Grow.", 24, white, true))
        layout.addView(
            label("Welcome to your programming learning hub!", 15, gray)
        )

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

        // Playlist Section
        layout.addView(label("Explore YouTube Playlists", 23, white, true))

        layout.addView(
            label("${playlists.size} Learning Playlists Available", 14, gray)
        )

        playlists.forEachIndexed { index, playlist ->

            addButton(
                layout,
                "▶ ${index + 1}. ${playlist.first}"
            ) {
                openLink(playlist.second)
            }
        }

        addSection(
            layout,
            "Share CodeWithGG",
            "Share our YouTube channel with your friends and students."
        )

        addButton(layout, "Share Channel") {
            shareChannel()
        }

        layout.addView(
            label("CodeWithGG © 2026", 14, gray).apply {
                gravity = Gravity.CENTER
            }
        )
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

        container.addView(label(title, 20, white, true))
        container.addView(label(description, 14, gray))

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
            maxLines = 2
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
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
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
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Learn programming with CodeWithGG!\n$channel"
            )
        }

        startActivity(
            Intent.createChooser(intent, "Share CodeWithGG")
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

    private fun margin(bottom: Int): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = bottom
        }
    }
}
