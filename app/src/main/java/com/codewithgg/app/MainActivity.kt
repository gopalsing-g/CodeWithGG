
package com.codewithgg.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.text.InputType
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.integration.android.IntentIntegrator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val BG = 0xFF101512.toInt()
private const val PANEL = 0xFF202A22.toInt()
private const val GREEN = 0xFFB6F34A.toInt()
private const val WHITE = 0xFFFFFFFF.toInt()
private const val MUTED = 0xFFABB7AC.toInt()

data class Student(
    val id: Int,
    val name: String,
    val phone: String,
    val course: String,
    val batch: String,
    val totalFee: Int,
    val paidFee: Int,
    val pin: String
)

class InstituteDB(context: android.content.Context) :
    SQLiteOpenHelper(context, "codewithgg_institute.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE students(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT,
                course TEXT,
                batch TEXT,
                total_fee INTEGER DEFAULT 0,
                paid_fee INTEGER DEFAULT 0,
                pin TEXT DEFAULT '1234'
            )
        """)

        db.execSQL("""
            CREATE TABLE attendance(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_id INTEGER NOT NULL,
                attendance_date TEXT NOT NULL,
                status TEXT NOT NULL,
                UNIQUE(student_id, attendance_date)
            )
        """)

        db.execSQL("""
            CREATE TABLE batches(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                batch_name TEXT NOT NULL,
                course TEXT,
                trainer TEXT,
                schedule TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE fee_payments(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_id INTEGER NOT NULL,
                amount INTEGER NOT NULL,
                payment_date TEXT NOT NULL,
                note TEXT
            )
        """)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {}

    fun addStudent(
        name: String,
        phone: String,
        course: String,
        batch: String,
        totalFee: Int,
        paidFee: Int,
        pin: String
    ): Long {

        val values = ContentValues().apply {
            put("name", name)
            put("phone", phone)
            put("course", course)
            put("batch", batch)
            put("total_fee", totalFee)
            put("paid_fee", 0)
            put("pin", pin)
        }

        val id = writableDatabase.insert(
            "students", null, values
        )

        if (id > 0 && paidFee > 0) {
            addPayment(
                id.toInt(),
                paidFee,
                "Initial admission payment"
            )
        }

        return id
    }

    fun getStudents(): List<Student> {

        val result = mutableListOf<Student>()

        val c = readableDatabase.rawQuery(
            "SELECT * FROM students ORDER BY name",
            null
        )

        c.use {
            while (it.moveToNext()) {
                result.add(
                    Student(
                        it.getInt(it.getColumnIndexOrThrow("id")),
                        it.getString(it.getColumnIndexOrThrow("name")) ?: "",
                        it.getString(it.getColumnIndexOrThrow("phone")) ?: "",
                        it.getString(it.getColumnIndexOrThrow("course")) ?: "",
                        it.getString(it.getColumnIndexOrThrow("batch")) ?: "",
                        it.getInt(it.getColumnIndexOrThrow("total_fee")),
                        it.getInt(it.getColumnIndexOrThrow("paid_fee")),
                        it.getString(it.getColumnIndexOrThrow("pin")) ?: "1234"
                    )
                )
            }
        }

        return result
    }

    fun getStudent(id: Int): Student? =
        getStudents().firstOrNull { it.id == id }

    fun loginStudent(id: Int, pin: String): Student? =
        getStudent(id)?.takeIf { it.pin == pin }

    fun markAttendance(
        studentId: Int,
        date: String,
        status: String
    ) {
        val values = ContentValues().apply {
            put("student_id", studentId)
            put("attendance_date", date)
            put("status", status)
        }

        writableDatabase.insertWithOnConflict(
            "attendance",
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun attendanceCount(studentId: Int): Pair<Int, Int> {

        val c = readableDatabase.rawQuery(
            """
            SELECT COUNT(*),
            SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END)
            FROM attendance
            WHERE student_id=?
            """,
            arrayOf(studentId.toString())
        )

        c.use {
            if (it.moveToFirst()) {
                return Pair(
                    it.getInt(0),
                    if (it.isNull(1)) 0 else it.getInt(1)
                )
            }
        }

        return Pair(0, 0)
    }

    fun getAttendanceForDate(
        date: String
    ): List<Pair<Student, String>> {

        val result = mutableListOf<Pair<Student, String>>()

        val c = readableDatabase.rawQuery(
            """
            SELECT s.id, s.name, s.phone, s.course, s.batch,
            s.total_fee, s.paid_fee, s.pin,
            COALESCE(a.status, 'Not Marked')
            FROM students s
            LEFT JOIN attendance a
            ON s.id=a.student_id AND a.attendance_date=?
            ORDER BY s.name
            """,
            arrayOf(date)
        )

        c.use {
            while (it.moveToNext()) {

                val student = Student(
                    it.getInt(0),
                    it.getString(1) ?: "",
                    it.getString(2) ?: "",
                    it.getString(3) ?: "",
                    it.getString(4) ?: "",
                    it.getInt(5),
                    it.getInt(6),
                    it.getString(7) ?: "1234"
                )

                result.add(
                    Pair(student, it.getString(8) ?: "Not Marked")
                )
            }
        }

        return result
    }

    fun addPayment(
        studentId: Int,
        amount: Int,
        note: String
    ): Boolean {

        if (amount <= 0) return false

        val student = getStudent(studentId) ?: return false

        if (student.paidFee + amount > student.totalFee) {
            return false
        }

        val payment = ContentValues().apply {
            put("student_id", studentId)
            put("amount", amount)
            put("payment_date", today())
            put("note", note)
        }

        writableDatabase.beginTransaction()

        return try {

            writableDatabase.insert(
                "fee_payments",
                null,
                payment
            )

            val update = ContentValues().apply {
                put("paid_fee", student.paidFee + amount)
            }

            writableDatabase.update(
                "students",
                update,
                "id=?",
                arrayOf(studentId.toString())
            )

            writableDatabase.setTransactionSuccessful()

            true

        } finally {
            writableDatabase.endTransaction()
        }
    }

    fun addBatch(
        name: String,
        course: String,
        trainer: String,
        schedule: String
    ) {

        val values = ContentValues().apply {
            put("batch_name", name)
            put("course", course)
            put("trainer", trainer)
            put("schedule", schedule)
        }

        writableDatabase.insert(
            "batches",
            null,
            values
        )
    }

    fun getBatches(): List<String> {

        val result = mutableListOf<String>()

        val c = readableDatabase.rawQuery(
            """
            SELECT batch_name, course, trainer, schedule
            FROM batches ORDER BY batch_name
            """,
            null
        )

        c.use {
            while (it.moveToNext()) {
                result.add(
                    "${it.getString(0)} | ${it.getString(1)} | " +
                    "${it.getString(2)} | ${it.getString(3)}"
                )
            }
        }

        return result
    }

    fun getPaymentHistory(studentId: Int): List<String> {

        val result = mutableListOf<String>()

        val c = readableDatabase.rawQuery(
            """
            SELECT amount, payment_date, note
            FROM fee_payments
            WHERE student_id=?
            ORDER BY id DESC
            """,
            arrayOf(studentId.toString())
        )

        c.use {
            while (it.moveToNext()) {
                result.add(
                    "₹${it.getInt(0)} • ${it.getString(1)} • ${it.getString(2)}"
                )
            }
        }

        return result
    }

    fun dashboardStats(): IntArray {

        val students = getStudents()
        val total = students.size

        val c = readableDatabase.rawQuery(
            """
            SELECT COUNT(*),
            SUM(CASE WHEN status='Present' THEN 1 ELSE 0 END)
            FROM attendance
            WHERE attendance_date=?
            """,
            arrayOf(today())
        )

        var present = 0
        var absent = 0

        c.use {
            if (it.moveToFirst()) {
                present = if (it.isNull(1)) 0 else it.getInt(1)
                absent = (it.getInt(0) - present).coerceAtLeast(0)
            }
        }

        val fees = students.sumOf {
            (it.totalFee - it.paidFee).coerceAtLeast(0)
        }

        return intArrayOf(total, present, absent, fees)
    }

    companion object {

        fun today(): String =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(Date())
    }
}

class MainActivity : Activity() {

    private lateinit var db: InstituteDB
    private lateinit var root: LinearLayout

    private var currentRole = ""
    private var currentStudent: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        db = InstituteDB(this)

        showWelcome()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun text(
        value: String,
        size: Float = 15f,
        color: Int = WHITE,
        bold: Boolean = false
    ): TextView {

        return TextView(this).apply {

            text = value
            textSize = size
            setTextColor(color)

            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }

            setPadding(
                dp(2),
                dp(5),
                dp(2),
                dp(5)
            )
        }
    }

    private fun page(
        title: String,
        subtitle: String = ""
    ) {

        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BG)
            setPadding(
                dp(18),
                dp(14),
                dp(18),
                dp(18)
            )
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(20))
        }

        scroll.addView(content)

        screen.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(screen)

        content.addView(
            text("CodeWithGG", 25f, GREEN, true)
        )

        content.addView(
            text(title, 23f, WHITE, true)
        )

        if (subtitle.isNotBlank()) {
            content.addView(
                text(subtitle, 13f, MUTED)
            )
        }

        content.addView(space(12))

        root = content
    }

    private fun space(height: Int): View =
        View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                1,
                dp(height)
            )
        }

    private fun button(
        label: String,
        action: () -> Unit,
        primary: Boolean = false
    ) {

        val b = Button(this).apply {

            text = label
            textSize = 14f
            isAllCaps = false

            setTextColor(
                if (primary) BG else WHITE
            )

            setBackgroundColor(
                if (primary) GREEN else PANEL
            )

            setPadding(
                dp(12),
                dp(8),
                dp(12),
                dp(8)
            )

            setOnClickListener {
                action()
            }
        }

        root.addView(
            b,
            LinearLayout.LayoutParams(
                -1,
                dp(52)
            ).apply {
                bottomMargin = dp(9)
            }
        )
    }

    private fun card(
        title: String,
        detail: String
    ) {

        val box = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(14),
                dp(10),
                dp(14),
                dp(10)
            )

            setBackgroundColor(PANEL)
        }

        box.addView(
            text(title, 16f, WHITE, true)
        )

        box.addView(
            text(detail, 13f, MUTED)
        )

        root.addView(
            box,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(9)
            }
        )
    }

    private fun field(
        hint: String,
        number: Boolean = false
    ): EditText {

        return EditText(this).apply {

            this.hint = hint

            textSize = 15f
            setSingleLine(true)

            setTextColor(WHITE)
            setHintTextColor(MUTED)

            if (number) {
                inputType = InputType.TYPE_CLASS_NUMBER
            }

            setPadding(
                dp(12),
                dp(8),
                dp(12),
                dp(8)
            )

            setBackgroundColor(PANEL)
        }
    }

    private fun toast(message: String) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()
    }

    // ---------------- WELCOME ----------------

    private fun showWelcome() {

        page(
            "Institute Management",
            "Learning • Attendance • Admissions • Careers"
        )

        card(
            "Welcome to CodeWithGG",
            "Manage students, batches, attendance and fees from one application."
        )

        button(
            "Explore 21 YouTube Playlists",
            { showPlaylists() },
            true
        )

        button(
            "Admin Login",
            { loginDialog("Admin") },
            true
        )

        button(
            "Trainer Login",
            { loginDialog("Trainer") }
        )

        button(
            "Student Login",
            { studentLoginDialog() }
        )

        button(
            "New Student Admission",
            { admissionDialog() }
        )

        card(
            "Demo Access",
            "Admin PIN: 1234\nTrainer PIN: 1234"
        )
    }

    // ---------------- LOGIN ----------------

    private fun loginDialog(role: String) {

        val pin = field(
            "Enter $role PIN",
            true
        )

        AlertDialog.Builder(this)
            .setTitle("$role Login")
            .setView(pin)
            .setPositiveButton("Login") { _, _ ->

                if (pin.text.toString() == "1234") {

                    currentRole = role

                    if (role == "Admin") {
                        showAdmin()
                    } else {
                        showTrainer()
                    }

                } else {
                    toast("Incorrect PIN")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun studentLoginDialog() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(20),
                dp(8),
                dp(20),
                0
            )
        }

        val id = field("Student ID", true)
        val pin = field("Student PIN", true)

        layout.addView(id)
        layout.addView(space(8))
        layout.addView(pin)

        AlertDialog.Builder(this)
            .setTitle("Student Login")
            .setView(layout)
            .setPositiveButton("Login") { _, _ ->

                val student = db.loginStudent(
                    id.text.toString().toIntOrNull() ?: -1,
                    pin.text.toString()
                )

                if (student != null) {

                    currentStudent = student
                    currentRole = "Student"

                    showStudent()

                } else {
                    toast("Invalid Student ID or PIN")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun logout() {

        currentRole = ""
        currentStudent = null

        showWelcome()
    }

    // ---------------- ADMIN ----------------

    private fun showAdmin() {

        val stats = db.dashboardStats()

        page(
            "Admin Dashboard",
            "Institute overview • ${InstituteDB.today()}"
        )

        card("Total Students", stats[0].toString())
        card("Present Today", stats[1].toString())
        card("Absent Today", stats[2].toString())
        card("Pending Fees", "₹${stats[3]}")

        button(
            "New Student Admission",
            { admissionDialog() },
            true
        )

        button(
            "CodeWithGG Learning Playlists",
            { showPlaylists() }
        )

        button(
            "Student Directory",
            { showStudents() }
        )

        button(
            "Attendance Management",
            { showAttendance() }
        )

        button(
            "QR Attendance Scanner",
            { startQrAttendanceScanner() },
            true
        )

        button(
            "Fees Management",
            { showFees() }
        )

        button(
            "Batch Management",
            { showBatches() }
        )

        button(
            "Institute Reports",
            { showReports() }
        )

        button(
            "Logout",
            { logout() }
        )
    }

    // ---------------- TRAINER ----------------

    private fun showTrainer() {

        page(
            "Trainer Dashboard",
            "Manage classroom attendance and students"
        )

        button(
            "CodeWithGG Learning Playlists",
            { showPlaylists() },
            true
        )

        button(
            "Scan Student QR",
            { startQrAttendanceScanner() }
        )

        button(
            "Manual Attendance",
            { showAttendance() }
        )

        button(
            "Student Directory",
            { showStudents() }
        )

        button(
            "View Batches",
            { showBatches() }
        )

        button(
            "Logout",
            { logout() }
        )
    }

    // ---------------- ADMISSION ----------------

    private fun admissionDialog() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(18),
                dp(8),
                dp(18),
                0
            )
        }

        val name = field("Student full name")
        val phone = field("Phone number", true)
        val course = field("Course name")
        val batch = field("Batch name")
        val total = field("Total course fees (₹)", true)
        val paid = field("Initial payment (₹)", true)
        val pin = field("Student login PIN (4 digits)", true)

        listOf(
            name,
            phone,
            course,
            batch,
            total,
            paid,
            pin
        ).forEach {
            layout.addView(it)
            layout.addView(space(7))
        }

        AlertDialog.Builder(this)
            .setTitle("New Student Admission")
            .setView(layout)
            .setPositiveButton("Save Admission") { _, _ ->

                val n = name.text.toString().trim()

                val t =
                    total.text.toString().toIntOrNull() ?: 0

                val p =
                    paid.text.toString().toIntOrNull() ?: 0

                val studentPin =
                    pin.text.toString().ifBlank { "1234" }

                if (n.isBlank()) {

                    toast("Enter student name")

                } else if (t < 0 || p < 0 || p > t) {

                    toast("Check course fees and initial payment")

                } else if (studentPin.length < 4) {

                    toast("PIN must contain at least 4 characters")

                } else {

                    val id = db.addStudent(
                        n,
                        phone.text.toString(),
                        course.text.toString(),
                        batch.text.toString(),
                        t,
                        p,
                        studentPin
                    )

                    if (id > 0) {

                        AlertDialog.Builder(this)
                            .setTitle("Admission Successful")
                            .setMessage(
                                "Student: $n\n" +
                                "Student ID: $id\n" +
                                "Login PIN: $studentPin\n\n" +
                                "Save these login details securely."
                            )
                            .setPositiveButton("Show QR Code") { _, _ ->

                                db.getStudent(id.toInt())?.let {
                                    showStudentQr(it)
                                }
                            }
                            .setNegativeButton("Close", null)
                            .show()

                    } else {
                        toast("Could not save admission")
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------------- STUDENT DIRECTORY ----------------

    private fun showStudents() {

        page(
            "Student Directory",
            "Registered student records"
        )

        val students = db.getStudents()

        if (students.isEmpty()) {
            card(
                "No students yet",
                "Register your first student."
            )
        }

        students.forEach { s ->

            card(
                "${s.name} • ID ${s.id}",
                "Course: ${s.course}\n" +
                "Batch: ${s.batch}\n" +
                "Phone: ${s.phone}\n" +
                "Fees: ₹${s.paidFee} / ₹${s.totalFee}"
            )

            button(
                "Show QR – ${s.name}",
                { showStudentQr(s) }
            )
        }

        button(
            "Add New Student",
            { admissionDialog() },
            true
        )

        button(
            "Back to Dashboard",
            { backToDashboard() }
        )
    }


    // ---------------- CODEWITHGG YOUTUBE PLAYLISTS ----------------

    private data class GGPlaylist(
        val title: String,
        val category: String,
        val emoji: String,
        val url: String
    )

    private val ggPlaylists = listOf(
        GGPlaylist("Python Programming", "Python", "🐍", "https://youtube.com/playlist?list=PLSurjEvTb-5o&si=K43gNaOjx02vU9fN"),
        GGPlaylist("SQL and Database", "SQL", "🗄️", "https://youtube.com/playlist?list=PLetcuWj62VEk&si=x7SvzRTLtEJ92NHF"),
        GGPlaylist("DevOps", "DevOps", "⚙️", "https://youtube.com/playlist?list=PLMCxKiEQHe14&si=Z7n5BAhLync77sED"),
        GGPlaylist("SAP ABAP", "Other", "💼", "https://youtube.com/playlist?list=PLbIO8Ufyl81A&si=W3IUVYQ5L_IqPmRP"),
        GGPlaylist("Logical Pattern Programs", "Python", "🧩", "https://youtube.com/playlist?list=PLFdRPn51z3CZ0nLC0Ie-ibPJ1Gek2uvyq&si=80GtMwCCVr1OO4KL"),
        GGPlaylist("CRUD Operations", "SQL", "🔄", "https://youtube.com/playlist?list=PLFdRPn51z3CZ3BiMNrT_nPbQ011iTa-WJ&si=cYk5LCRp5Wp-M8VIK"),
        GGPlaylist("Software Tester", "Other", "🧪", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf"),
        GGPlaylist("Software Developer", "Other", "💻", "https://youtube.com/playlist?list=PLFdRPn51z3CYwcJQC6nonMLaSPDi9X6Zb&si=UpU4wy7oVS86b2xV"),
        GGPlaylist("Java Tester", "Java", "☕", "https://youtube.com/playlist?list=PLFdRPn51z3CawTnTNL33FAv37_qZqmpJ5&si=UcWB0jXpcHJ6BMhf"),
        GGPlaylist("Java J2SE Developer", "Java", "☕", "https://youtube.com/playlist?list=PLFdRPn51z3CbPYo_LOkGoaMjSoOmeYZP1&si=WmBaMRJNbevwgz78"),
        GGPlaylist("Java J2EE Developer", "Java", "🚀", "https://youtube.com/playlist?list=PLFdRPn51z3CarBaANQ7Wtwa_9jIaVBMeX&si=2p103GghJleUd0i5"),
        GGPlaylist("Data Analyst", "Data Science", "📊", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx"),
        GGPlaylist("Data Science", "Data Science", "🤖", "https://youtube.com/playlist?list=PLIly_r6Jg8zk&si=ciiScA9sQAUC7oEx"),
        GGPlaylist("Web Development", "Web", "🌐", "https://youtube.com/playlist?list=PLFdRPn51z3CZsXrwsT2e8pocTOsnm7OGC&si=hnAr6duDNldd_lUX"),
        GGPlaylist("HTML", "Web", "🧱", "https://youtube.com/playlist?list=PLFdRPn51z3CbRqTuLi_YgGP_u_iCJXQl-&si=KtvchdaVyZFK0Ub-"),
        GGPlaylist("CSS", "Web", "🎨", "https://youtube.com/playlist?list=PLFdRPn51z3CbPng0QA2HYXyR69Ugtg5D-&si=tuVbrYN--K6v49fV"),
        GGPlaylist("JavaScript", "Web", "✨", "https://youtube.com/playlist?list=PLFdRPn51z3CapAgItE8qj49JB9q-pnq0n&si=CuC5eEwoY252ZGTj"),
        GGPlaylist("React JS", "Web", "⚛️", "https://youtube.com/playlist?list=PLFdRPn51z3CbruMRbYVQGUClLr3YDxGNG&si=pNnSt1J-FkPK68B2"),
        GGPlaylist("Express JS", "Web", "🚂", "https://youtube.com/playlist?list=PLFdRPn51z3Ca7b6Lwdfp9-gKZIupYSQu5&si=hHe19MEFocP4UbPF"),
        GGPlaylist("MongoDB", "SQL", "🍃", "https://youtube.com/playlist?list=PLFdRPn51z3Ca2t1OF1sRwxzmaXtTQV8xS&si=Idja3WBNxuF5Bnuy"),
        GGPlaylist("Live Projects", "Projects", "🔥", "https://youtube.com/playlist?list=PLFdRPn51z3CbRiEG8IApFhf2wnU-ta5pm&si=XmZycNBM-REnKmjT")
    )

    private fun showPlaylists() {
        page(
            "CodeWithGG Learning",
            "21 curated YouTube playlists • Select a course to start learning"
        )

        card(
            "Learn. Build. Grow.",
            "Explore programming, databases, web development, data science and live projects."
        )

        val categories = listOf("All", "Python", "Java", "SQL", "Web", "Data Science", "DevOps", "Projects", "Other")
        categories.forEach { category ->
            button(category) {
                showPlaylistCategory(category)
            }
        }

        button("View All 21 Playlists", { showPlaylistCategory("All") }, true)
        button("Back", { backToDashboard() })
    }

    private fun showPlaylistCategory(category: String) {
        page(
            if (category == "All") "All 21 Playlists" else "$category Playlists",
            "Tap any course to open its YouTube playlist"
        )

        val filtered = if (category == "All") ggPlaylists
                       else ggPlaylists.filter { it.category == category }

        card(
            "${filtered.size} Learning Playlists",
            "Courses open in the YouTube app when available, otherwise in your browser."
        )

        filtered.forEachIndexed { index, playlist ->
            button(
                "${playlist.emoji}  ${index + 1}. ${playlist.title}  ›",
                { openPlaylist(playlist) }
            )
        }

        button("All Categories", { showPlaylists() })
        button("Back to Dashboard", { backToDashboard() })
    }

    private fun openPlaylist(playlist: GGPlaylist) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(playlist.url))
            startActivity(intent)
        } catch (e: Exception) {
            toast("Unable to open YouTube playlist")
        }
    }

    // ---------------- QR GENERATION ----------------

    private fun generateStudentQr(
        student: Student
    ): Bitmap {

        val qrContent =
            "CODEWITHGG|STUDENT|${student.id}"

        val size = 720

        val matrix = MultiFormatWriter().encode(
            qrContent,
            BarcodeFormat.QR_CODE,
            size,
            size
        )

        val bitmap = Bitmap.createBitmap(
            size,
            size,
            Bitmap.Config.RGB_565
        )

        for (x in 0 until size) {
            for (y in 0 until size) {

                bitmap.setPixel(
                    x,
                    y,
                    if (matrix[x, y]) {
                        Color.BLACK
                    } else {
                        Color.WHITE
                    }
                )
            }
        }

        return bitmap
    }

    private fun showStudentQr(student: Student) {

        val layout = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            setPadding(
                dp(20),
                dp(16),
                dp(20),
                dp(16)
            )

            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {

            text = "CODEWITHGG"
            textSize = 22f

            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)

            gravity = Gravity.CENTER
        }

        val details = TextView(this).apply {

            text =
                "${student.name}\n" +
                "Student ID: ${student.id}\n" +
                "${student.course}"

            textSize = 15f
            setTextColor(Color.BLACK)

            gravity = Gravity.CENTER
        }

        val qr = ImageView(this).apply {

            setImageBitmap(
                generateStudentQr(student)
            )

            adjustViewBounds = true

            scaleType =
                ImageView.ScaleType.FIT_CENTER
        }

        layout.addView(title)
        layout.addView(details)

        layout.addView(
            qr,
            LinearLayout.LayoutParams(
                dp(260),
                dp(260)
            )
        )

        AlertDialog.Builder(this)
            .setTitle("Student QR Code")
            .setView(layout)
            .setPositiveButton("Close", null)
            .show()
    }

    // ---------------- QR SCANNER ----------------

    private fun startQrAttendanceScanner() {

        if (
            currentRole != "Admin" &&
            currentRole != "Trainer"
        ) {
            toast("Only Admin and Trainer can scan attendance")
            return
        }

        IntentIntegrator(this)
            .setDesiredBarcodeFormats(
                IntentIntegrator.QR_CODE
            )
            .setPrompt(
                "Scan CodeWithGG Student QR Code"
            )
            .setBeepEnabled(true)
            .setOrientationLocked(false)
            .initiateScan()
    }

    private fun processStudentQr(
        qrContent: String
    ) {

        val parts = qrContent.split("|")

        if (
            parts.size != 3 ||
            parts[0] != "CODEWITHGG" ||
            parts[1] != "STUDENT"
        ) {
            toast("Invalid CodeWithGG student QR code")
            return
        }

        val studentId = parts[2].toIntOrNull()

        if (studentId == null) {
            toast("Invalid student ID")
            return
        }

        val student = db.getStudent(studentId)

        if (student == null) {
            toast(
                "Student not found in this device database"
            )
            return
        }

        db.markAttendance(
            student.id,
            InstituteDB.today(),
            "Present"
        )

        AlertDialog.Builder(this)
            .setTitle("Attendance Successful")
            .setMessage(
                "Student: ${student.name}\n" +
                "Student ID: ${student.id}\n" +
                "Course: ${student.course}\n" +
                "Date: ${InstituteDB.today()}\n" +
                "Status: PRESENT"
            )
            .setPositiveButton("Scan Next") { _, _ ->
                startQrAttendanceScanner()
            }
            .setNegativeButton("Close") { _, _ ->
                backToDashboard()
            }
            .show()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        val result =
            IntentIntegrator.parseActivityResult(
                requestCode,
                resultCode,
                data
            )

        if (result != null) {

            val contents = result.contents

            if (contents != null) {
                processStudentQr(contents)
            } else {
                toast("QR scanning cancelled")
            }
        }
    }

    // ---------------- MANUAL ATTENDANCE ----------------

    private fun showAttendance() {

        val date = InstituteDB.today()

        page(
            "Attendance Management",
            "Date: $date"
        )

        val records =
            db.getAttendanceForDate(date)

        if (records.isEmpty()) {
            card(
                "No students found",
                "Register students before taking attendance."
            )
        }

        records.forEach { (student, status) ->

            val box = LinearLayout(this).apply {

                orientation = LinearLayout.VERTICAL

                setPadding(
                    dp(12),
                    dp(8),
                    dp(12),
                    dp(8)
                )

                setBackgroundColor(PANEL)
            }

            box.addView(
                text(
                    "${student.name} • ID ${student.id}",
                    15f,
                    WHITE,
                    true
                )
            )

            box.addView(
                text(
                    "${student.course} | ${student.batch}",
                    12f,
                    MUTED
                )
            )

            box.addView(
                text(
                    "Status: $status",
                    13f,
                    GREEN
                )
            )

            val actions = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            val present = Button(this).apply {

                text = "Present"
                isAllCaps = false

                setOnClickListener {

                    db.markAttendance(
                        student.id,
                        date,
                        "Present"
                    )

                    toast("${student.name}: Present")
                    showAttendance()
                }
            }

            val absent = Button(this).apply {

                text = "Absent"
                isAllCaps = false

                setOnClickListener {

                    db.markAttendance(
                        student.id,
                        date,
                        "Absent"
                    )

                    toast("${student.name}: Absent")
                    showAttendance()
                }
            }

            actions.addView(
                present,
                LinearLayout.LayoutParams(0, dp(48), 1f)
            )

            actions.addView(
                absent,
                LinearLayout.LayoutParams(0, dp(48), 1f)
            )

            box.addView(actions)

            root.addView(
                box,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(10)
                }
            )
        }

        button(
            "Scan QR Attendance",
            { startQrAttendanceScanner() },
            true
        )

        button(
            "Back to Dashboard",
            { backToDashboard() }
        )
    }

    // ---------------- FEES ----------------

    private fun showFees() {

        page(
            "Fees Management",
            "Fee collection and pending balances"
        )

        db.getStudents().forEach { s ->

            val due =
                (s.totalFee - s.paidFee).coerceAtLeast(0)

            card(
                "${s.name} • ID ${s.id}",
                "Course: ${s.course}\n" +
                "Total: ₹${s.totalFee}\n" +
                "Paid: ₹${s.paidFee}\n" +
                "Pending: ₹$due"
            )

            if (due > 0) {

                button(
                    "Collect Payment – ${s.name}",
                    { collectPaymentDialog(s) }
                )
            }

            button(
                "Payment History – ${s.name}",
                {

                    val history =
                        db.getPaymentHistory(s.id)

                    AlertDialog.Builder(this)
                        .setTitle("Payment History")
                        .setMessage(
                            history.joinToString("\n")
                                .ifBlank {
                                    "No payments recorded."
                                }
                        )
                        .setPositiveButton("OK", null)
                        .show()
                }
            )
        }

        button(
            "Back to Dashboard",
            { backToDashboard() }
        )
    }

    private fun collectPaymentDialog(
        student: Student
    ) {

        val amount =
            field("Payment amount in ₹", true)

        val note =
            field("Payment note (optional)")

        val layout = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(18),
                dp(8),
                dp(18),
                0
            )

            addView(amount)
            addView(space(8))
            addView(note)
        }

        AlertDialog.Builder(this)
            .setTitle("Collect fee: ${student.name}")
            .setView(layout)
            .setPositiveButton("Save Payment") { _, _ ->

                val value =
                    amount.text.toString().toIntOrNull() ?: 0

                if (
                    db.addPayment(
                        student.id,
                        value,
                        note.text.toString()
                    )
                ) {

                    toast("Payment saved")
                    showFees()

                } else {

                    toast(
                        "Invalid amount or amount exceeds pending fees"
                    )
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------------- BATCHES ----------------

    private fun showBatches() {

        page(
            "Batch Management",
            "Create and view training batches"
        )

        val batches = db.getBatches()

        if (batches.isEmpty()) {
            card(
                "No batches",
                "Create your first batch below."
            )
        }

        batches.forEachIndexed { index, item ->

            card(
                "Batch ${index + 1}",
                item
            )
        }

        button(
            "Create Batch",
            { batchDialog() },
            true
        )

        button(
            "Back to Dashboard",
            { backToDashboard() }
        )
    }

    private fun batchDialog() {

        val name = field("Batch name")
        val course = field("Course")
        val trainer = field("Trainer name")
        val schedule = field("Schedule (days and time)")

        val layout = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(18),
                dp(8),
                dp(18),
                0
            )

            listOf(
                name,
                course,
                trainer,
                schedule
            ).forEach {
                addView(it)
                addView(space(8))
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Create Batch")
            .setView(layout)
            .setPositiveButton("Save") { _, _ ->

                if (name.text.isNotBlank()) {

                    db.addBatch(
                        name.text.toString(),
                        course.text.toString(),
                        trainer.text.toString(),
                        schedule.text.toString()
                    )

                    toast("Batch created")
                    showBatches()

                } else {
                    toast("Enter batch name")
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------------- REPORTS ----------------

    private fun showReports() {

        val students = db.getStudents()
        val stats = db.dashboardStats()

        val totalFees =
            students.sumOf { it.totalFee }

        val paidFees =
            students.sumOf { it.paidFee }

        page(
            "Institute Reports",
            "Summary of locally stored records"
        )

        card(
            "Student Summary",
            "Total admissions: ${stats[0]}"
        )

        card(
            "Today's Attendance",
            "Present: ${stats[1]}\nAbsent: ${stats[2]}"
        )

        card(
            "Fees Summary",
            "Total course fees: ₹$totalFees\n" +
            "Collected fees: ₹$paidFees\n" +
            "Pending fees: ₹${(totalFees - paidFees).coerceAtLeast(0)}"
        )

        card(
            "Batch Summary",
            "Total batches: ${db.getBatches().size}"
        )

        button(
            "Back to Dashboard",
            { backToDashboard() }
        )
    }

    // ---------------- STUDENT PORTAL ----------------

    private fun showStudent() {

        val s = currentStudent ?: return showWelcome()

        val counts = db.attendanceCount(s.id)

        val percent =
            if (counts.first == 0) {
                0
            } else {
                counts.second * 100 / counts.first
            }

        page(
            "Student Portal",
            "Welcome, ${s.name}"
        )

        card(
            "My Profile",
            "Student ID: ${s.id}\n" +
            "Phone: ${s.phone}\n" +
            "Course: ${s.course}\n" +
            "Batch: ${s.batch}"
        )

        card(
            "My Attendance",
            "Classes marked: ${counts.first}\n" +
            "Present: ${counts.second}\n" +
            "Attendance: $percent%"
        )

        card(
            "My Fees",
            "Total fees: ₹${s.totalFee}\n" +
            "Paid: ₹${s.paidFee}\n" +
            "Pending: ₹${(s.totalFee - s.paidFee).coerceAtLeast(0)}"
        )

        button(
            "Browse Learning Playlists",
            { showPlaylists() },
            true
        )

        button(
            "My Student QR Code",
            { showStudentQr(s) }
        )

        button(
            "View My Payment History",
            {

                val history =
                    db.getPaymentHistory(s.id)

                AlertDialog.Builder(this)
                    .setTitle("My Payments")
                    .setMessage(
                        history.joinToString("\n")
                            .ifBlank {
                                "No payments recorded."
                            }
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }
        )

        button(
            "Logout",
            { logout() }
        )
    }

    // ---------------- NAVIGATION ----------------

    private fun backToDashboard() {

        when (currentRole) {

            "Admin" -> showAdmin()

            "Trainer" -> showTrainer()

            "Student" -> showStudent()

            else -> showWelcome()
        }
    }

    override fun onDestroy() {

        db.close()

        super.onDestroy()
    }
}
