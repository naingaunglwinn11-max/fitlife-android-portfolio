package com.fitlife.fitlife

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminActivity : AppCompatActivity() {
    private companion object {
        const val ADMIN_USERNAME = "admin"
        const val ADMIN_PASSWORD = "FitLife@123"
    }

    private val db by lazy { FitLifeDatabase.instance }
    private var adminQuery: String = ""
    private var adminSection: AdminSection = AdminSection.ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showLogin()
    }

    private fun showLogin(errorText: String? = null) {
        val scroll = ScrollView(this).apply {
            background = getDrawable(R.drawable.bg_signin_canvas)
            isFillViewport = true
            fitsSystemWindows = true
        }
        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
        }
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = getDrawable(R.drawable.bg_signin_hero)
            setPadding(dp(28), dp(28), dp(28), dp(28))
        }

        val brand = brandRow(dark = true, title = "Admin")
        val welcome = TextView(this).apply {
            text = "Admin access"
            textSize = 32f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, dp(44), 0, 0)
            includeFontPadding = false
        }
        val welcomeSubtitle = TextView(this).apply {
            text = "Review local FitLife data stored on this device."
            textSize = 16f
            setTextColor(0xFFEDE8FF.toInt())
            setPadding(0, dp(10), 0, 0)
        }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = getDrawable(R.drawable.bg_signin_panel)
            setPadding(dp(28), dp(30), dp(28), dp(30))
            elevation = dp(8).toFloat()
        }
        val title = TextView(this).apply {
            text = "Admin login"
            textSize = 32f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFF151927.toInt())
            includeFontPadding = false
        }
        val subtitle = TextView(this).apply {
            text = "Enter the admin credentials to open the local dashboard."
            textSize = 14f
            setTextColor(0xFF626A7A.toInt())
            setPadding(0, dp(8), 0, dp(22))
        }
        val username = adminInput("Admin username", InputType.TYPE_CLASS_TEXT)
        val password = adminInput(
            "Admin password",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        )
        val error = TextView(this).apply {
            text = errorText.orEmpty()
            visibility = if (errorText == null) View.GONE else View.VISIBLE
            setTextColor(0xFFB42318.toInt())
            textSize = 13f
            setPadding(0, dp(10), 0, 0)
        }
        val login = primaryButton("Open dashboard") {
            if (username.text.toString() == ADMIN_USERNAME && password.text.toString() == ADMIN_PASSWORD) {
                showDashboard()
            } else {
                showLogin("Invalid admin username or password.")
            }
        }
        val hint = TextView(this).apply {
            text = "Hidden entry: long-press the FitLife brand on the landing screen."
            textSize = 12f
            setTextColor(0xFF6B7280.toInt())
            setPadding(0, dp(16), 0, 0)
            gravity = Gravity.CENTER
        }

        hero.addView(brand)
        hero.addView(welcome)
        hero.addView(welcomeSubtitle)

        panel.addView(title)
        panel.addView(subtitle)
        panel.addView(username, matchWrap(height = dp(58)))
        panel.addView(password, matchWrap(top = 14, height = dp(58)))
        panel.addView(error)
        panel.addView(login, matchWrap(top = 18, height = dp(58)))
        panel.addView(hint)

        shell.addView(hero, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(218)))
        shell.addView(panel, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        scroll.addView(shell)
        setContentView(scroll)
    }

    private fun showDashboard() {
        val snapshot = AdminSnapshot(
            users = db.userDao().fetchAll(),
            customWorkouts = db.customWorkoutDao().fetchAll(),
            plannedWorkouts = db.plannedWorkoutDao().fetchAll(),
            expenses = db.expenseDao().fetchAll(),
            checklistItems = db.checklistStateDao().fetchAll()
        )

        val scroll = ScrollView(this).apply {
            setBackgroundColor(0xFFF5F6FA.toInt())
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(32))
        }

        root.addView(dashboardHeader(snapshot))
        root.addView(summaryGrid(snapshot), matchWrap(top = 16))
        root.addView(databaseHealthPanel(snapshot), matchWrap(top = 16))
        root.addView(adminTools(snapshot), matchWrap(top = 16))

        addSectionIfVisible(root, AdminSection.USERS, "Users", snapshot.users.size, userRows(snapshot.users))
        addSectionIfVisible(
            root,
            AdminSection.CUSTOM_WORKOUTS,
            "Custom Workouts",
            snapshot.customWorkouts.size,
            customWorkoutRows(snapshot.customWorkouts)
        )
        addSectionIfVisible(
            root,
            AdminSection.PLANNED_WORKOUTS,
            "Planned Workouts",
            snapshot.plannedWorkouts.size,
            plannedWorkoutRows(snapshot.plannedWorkouts)
        )
        addSectionIfVisible(root, AdminSection.EXPENSES, "Expenses", snapshot.expenses.size, expenseRows(snapshot.expenses))
        addSectionIfVisible(
            root,
            AdminSection.CHECKLIST,
            "Checklist State",
            snapshot.checklistItems.size,
            checklistRows(snapshot.checklistItems)
        )

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun dashboardHeader(snapshot: AdminSnapshot): LinearLayout {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(0xFFFFFFFF.toInt(), 0xFFE5EAF0.toInt(), 24)
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        header.addView(brandRow(dark = false, title = "Admin"))
        header.addView(TextView(this).apply {
            text = "Admin Dashboard"
            textSize = 28f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFF151927.toInt())
            setPadding(0, dp(14), 0, 0)
        })
        header.addView(TextView(this).apply {
            text = "Local database overview • ${snapshot.totalRecords()} records"
            textSize = 14f
            setTextColor(0xFF4B5563.toInt())
            setPadding(0, dp(6), 0, dp(14))
        })
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            isBaselineAligned = false
        }
        actions.addView(secondaryButton("Refresh") { showDashboard() }, weightWrap())
        actions.addView(space(10))
        actions.addView(secondaryButton("Copy JSON") { copySnapshotJson(snapshot) }, weightWrap())
        header.addView(actions)

        val sessionActions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            isBaselineAligned = false
            setPadding(0, dp(10), 0, 0)
        }
        sessionActions.addView(secondaryButton("Clear search") {
            adminQuery = ""
            adminSection = AdminSection.ALL
            showDashboard()
        }, weightWrap())
        sessionActions.addView(space(10))
        sessionActions.addView(secondaryButton("Log out") { showLogin() }, weightWrap())
        header.addView(sessionActions)
        return header
    }

    private fun adminTools(snapshot: AdminSnapshot): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(0xFFFFFFFF.toInt(), 0xFFE5EAF0.toInt(), 20)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        panel.addView(TextView(this).apply {
            text = "Data tools"
            textSize = 17f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFF151927.toInt())
        })
        panel.addView(TextView(this).apply {
            text = "Search by name, email, ID, day, amount, workout, or user."
            textSize = 12f
            setTextColor(0xFF4B5563.toInt())
            setPadding(0, dp(4), 0, dp(12))
        })

        val search = adminInput("Search records", InputType.TYPE_CLASS_TEXT).apply {
            setText(adminQuery)
            setSelectAllOnFocus(false)
        }
        panel.addView(search, matchWrap(height = dp(56)))

        val searchActions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            isBaselineAligned = false
            setPadding(0, dp(10), 0, 0)
        }
        searchActions.addView(primaryButton("Search") {
            adminQuery = search.text.toString().trim()
            showDashboard()
        }, weightWrap())
        searchActions.addView(space(10))
        searchActions.addView(secondaryButton("Copy JSON") { copySnapshotJson(snapshot) }, weightWrap())
        panel.addView(searchActions)

        panel.addView(sectionFilters(), matchWrap(top = 12))
        return panel
    }

    private fun sectionFilters(): LinearLayout {
        val filters = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        listOf(
            listOf(AdminSection.ALL, AdminSection.USERS, AdminSection.CUSTOM_WORKOUTS),
            listOf(AdminSection.PLANNED_WORKOUTS, AdminSection.EXPENSES, AdminSection.CHECKLIST)
        ).forEachIndexed { index, rowSections ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                isBaselineAligned = false
            }
            rowSections.forEachIndexed { itemIndex, section ->
                if (itemIndex > 0) {
                    row.addView(space(8))
                }
                row.addView(filterButton(section), weightWrap())
            }
            filters.addView(row, matchWrap(top = if (index == 0) 0 else 8))
        }
        return filters
    }

    private fun filterButton(section: AdminSection): MaterialButton {
        val selected = adminSection == section
        return MaterialButton(this).apply {
            text = section.label
            isAllCaps = false
            textSize = 12f
            minHeight = dp(42)
            setPadding(dp(6), 0, dp(6), 0)
            setTextColor(if (selected) 0xFFFFFFFF.toInt() else 0xFF151927.toInt())
            setBackgroundColor(if (selected) 0xFF6F49F6.toInt() else 0xFFF2F4F8.toInt())
            setOnClickListener {
                adminSection = section
                showDashboard()
            }
        }
    }

    private fun summaryGrid(snapshot: AdminSnapshot): GridLayout {
        val grid = GridLayout(this).apply {
            columnCount = 2
            useDefaultMargins = false
        }
        listOf(
            "Users" to snapshot.users.size,
            "Custom" to snapshot.customWorkouts.size,
            "Plans" to snapshot.plannedWorkouts.size,
            "Expenses" to snapshot.expenses.size
        ).forEachIndexed { index, item ->
            grid.addView(statCard(item.first, item.second), GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(
                    if (index % 2 == 0) 0 else dp(6),
                    if (index < 2) 0 else dp(12),
                    if (index % 2 == 0) dp(6) else 0,
                    0
                )
            })
        }
        return grid
    }

    private fun databaseHealthPanel(snapshot: AdminSnapshot): LinearLayout {
        val totalExpenses = snapshot.expenses.sumOf { it.amount }
        val completedPlans = snapshot.plannedWorkouts.count {
            JSONObject(it.plannedWorkoutJson).optLong("completedAt", 0L) > 0L
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(0xFFFFFFFF.toInt(), 0xFFE5EAF0.toInt(), 20)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            addView(TextView(context).apply {
                text = "Database health"
                textSize = 17f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(0xFF151927.toInt())
            })
            addView(TextView(context).apply {
                text = "Local-only mode: Room stores user data, JSON stores built-in workouts, SharedPreferences keeps session state."
                textSize = 12f
                setTextColor(0xFF4B5563.toInt())
                setPadding(0, dp(5), 0, dp(12))
            })
            addView(recordCard(AdminRecord(
                title = "Storage summary",
                detail = "Records: ${snapshot.totalRecords()}\nCompleted plans: $completedPlans\nExpense total: ${NumberFormat.getCurrencyInstance().format(totalExpenses)}\nMode: Local device storage"
            )))
        }
    }

    private fun statCard(label: String, value: Int): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(0xFFFFFFFF.toInt(), 0xFFE5EAF0.toInt(), 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            addView(TextView(context).apply {
                text = value.toString()
                textSize = 24f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(0xFF6F49F6.toInt())
            })
            addView(TextView(context).apply {
                text = label
                textSize = 12f
                setTextColor(0xFF5B6373.toInt())
            })
        }
    }

    private fun brandRow(dark: Boolean, title: String): LinearLayout {
        val textColor = if (dark) 0xFFFFFFFF.toInt() else 0xFF151927.toInt()
        val subtitleColor = if (dark) 0xFFD9DCE5.toInt() else 0xFF6B7280.toInt()
        val iconColor = if (dark) 0xFFFFFFFF.toInt() else 0xFF6F49F6.toInt()
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_brand_mark)
                setColorFilter(iconColor)
                contentDescription = getString(R.string.cd_brand_icon)
            }, LinearLayout.LayoutParams(dp(32), dp(32)))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(9), 0, 0, 0)
                addView(TextView(context).apply {
                    text = getString(R.string.brand_name)
                    textSize = 23f
                    setTextColor(textColor)
                    setTypeface(typeface, Typeface.BOLD)
                })
                addView(TextView(context).apply {
                    text = title
                    textSize = 12f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(subtitleColor)
                })
            })
        }
    }

    private fun addSectionIfVisible(
        root: LinearLayout,
        section: AdminSection,
        title: String,
        totalCount: Int,
        rows: List<AdminRecord>
    ) {
        if (adminSection == AdminSection.ALL || adminSection == section) {
            val filteredRows = filterRecords(rows)
            root.addView(dataSection(title, totalCount, filteredRows))
        }
    }

    private fun dataSection(title: String, count: Int, rows: List<AdminRecord>): LinearLayout {
        val section = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(22), 0, 0)
        }
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleRow.addView(TextView(this).apply {
            text = title
            textSize = 19f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFF151927.toInt())
        }, weightWrap())
        titleRow.addView(TextView(this).apply {
            text = "$count"
            textSize = 12f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFF6F49F6.toInt())
            gravity = Gravity.CENTER
            background = rounded(0xFFEFEAFC.toInt(), 0xFFEFEAFC.toInt(), 999)
            setPadding(dp(10), dp(4), dp(10), dp(4))
        })
        section.addView(titleRow)
        if (rows.isEmpty()) {
            section.addView(emptyCard(), matchWrap(top = 8))
        } else {
            rows.forEach { record ->
                section.addView(recordCard(record), matchWrap(top = 8))
            }
        }
        return section
    }

    private fun userRows(users: List<UserEntity>): List<AdminRecord> {
        return users.map {
            val title = it.name.ifBlank { "Unnamed user" }
            AdminRecord(
                title,
                "Email: ${it.email}\nHeight: ${it.height.ifBlank { "Not set" }}\nWeight: ${it.weight.ifBlank { "Not set" }}\nGender: ${it.gender.ifBlank { "Not set" }}\nBirthday: ${it.birthday.ifBlank { "Not set" }}\nCreated: ${formatDate(it.createdAt)}\nUID: ${it.uid}"
            )
        }
    }

    private fun customWorkoutRows(workouts: List<CustomWorkoutEntity>): List<AdminRecord> {
        return workouts.map {
            val workout = JSONObject(it.workoutJson)
            AdminRecord(
                workout.optString("title", "Untitled workout"),
                "Category: ${workout.optString("category")}\nLevel: ${workout.optString("level")}\nDuration: ${workout.optString("duration")}\nExercises: ${workout.optInt("exerciseCount")}\nUser: ${it.userId}\nWorkout ID: ${it.workoutId}",
                deleteLabel = "Delete workout"
            ) {
                confirmDelete("Delete this custom workout?") {
                    db.customWorkoutDao().delete(it.userId, it.workoutId)
                    showDashboard()
                }
            }
        }
    }

    private fun plannedWorkoutRows(plans: List<PlannedWorkoutEntity>): List<AdminRecord> {
        return plans.map {
            val planned = JSONObject(it.plannedWorkoutJson)
            val workout = planned.optJSONObject("workout")
            val completed = planned.optLong("completedAt")
            AdminRecord(
                workout?.optString("title").orEmpty().ifBlank { "Planned workout" },
                "Day: ${it.scheduledDay}\nReminder: ${it.reminderTime.ifBlank { "None" }}\nCompleted: ${if (completed > 0) formatDate(completed) else "No"}\nUser: ${it.userId}\nPlan ID: ${it.planId}",
                deleteLabel = "Delete plan"
            ) {
                confirmDelete("Delete this planned workout?") {
                    db.plannedWorkoutDao().delete(it.userId, it.planId)
                    showDashboard()
                }
            }
        }
    }

    private fun expenseRows(expenses: List<ExpenseEntity>): List<AdminRecord> {
        return expenses.map {
            AdminRecord(
                it.title,
                "Amount: ${NumberFormat.getCurrencyInstance().format(it.amount)}\nUser: ${it.userId}\nID: ${it.id}",
                deleteLabel = "Delete expense"
            ) {
                confirmDelete("Delete this expense?") {
                    db.expenseDao().delete(it.userId, it.id)
                    showDashboard()
                }
            }
        }
    }

    private fun checklistRows(items: List<ChecklistStateEntity>): List<AdminRecord> {
        return items.map {
            AdminRecord(
                it.label,
                "Checked: ${if (it.isChecked) "Yes" else "No"}\nUser: ${it.userId}",
                deleteLabel = "Delete state"
            ) {
                confirmDelete("Delete this checklist state?") {
                    db.checklistStateDao().delete(it.userId, it.label)
                    showDashboard()
                }
            }
        }
    }

    private fun filterRecords(rows: List<AdminRecord>): List<AdminRecord> {
        val query = adminQuery.trim()
        if (query.isBlank()) return rows
        return rows.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.detail.contains(query, ignoreCase = true)
        }
    }

    private fun recordCard(record: AdminRecord): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(0xFFFFFFFF.toInt(), 0xFFE5EAF0.toInt(), 18)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            addView(TextView(context).apply {
                text = record.title
                textSize = 15f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(0xFF151927.toInt())
            })
            addView(TextView(context).apply {
                text = record.detail
                textSize = 12f
                setTextColor(0xFF4B5563.toInt())
                setPadding(0, dp(5), 0, 0)
            })
            record.onDelete?.let { deleteAction ->
                addView(secondaryButton(record.deleteLabel) { deleteAction() }, matchWrap(top = 10, height = dp(42)))
            }
        }
    }

    private fun emptyCard(): TextView {
        return TextView(this).apply {
            text = "No records yet."
            textSize = 13f
            setTextColor(0xFF6B7280.toInt())
            background = rounded(0xFFFFFFFF.toInt(), 0xFFE5EAF0.toInt(), 18)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
    }

    private fun adminInput(hintText: String, input: Int): EditText {
        return EditText(this).apply {
            hint = hintText
            inputType = input
            setSingleLine(true)
            textSize = 14f
            setTextColor(0xFF151927.toInt())
            setHintTextColor(0xFF5F6675.toInt())
            background = inputBackground()
            backgroundTintList = null
            includeFontPadding = false
            minHeight = dp(58)
            setPadding(dp(18), 0, dp(18), 0)
        }
    }

    private fun primaryButton(text: String, onClick: () -> Unit): MaterialButton {
        return MaterialButton(this).apply {
            this.text = text
            isAllCaps = false
            setTextColor(0xFFFFFFFF.toInt())
            background = getDrawable(R.drawable.bg_signin_button)
            backgroundTintList = null
            cornerRadius = dp(22)
            elevation = dp(4).toFloat()
            setOnClickListener { onClick() }
        }
    }

    private fun secondaryButton(text: String, onClick: () -> Unit): MaterialButton {
        return MaterialButton(this).apply {
            this.text = text
            isAllCaps = false
            setTextColor(0xFF161A22.toInt())
            setBackgroundColor(0xFFFFFFFF.toInt())
            setOnClickListener { onClick() }
        }
    }

    private fun confirmDelete(message: String, onConfirm: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle("Confirm delete")
            .setMessage(message)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ -> onConfirm() }
            .show()
    }

    private fun copySnapshotJson(snapshot: AdminSnapshot) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("FitLife local data", snapshot.toJson().toString(2)))
        Toast.makeText(this, "Local data JSON copied.", Toast.LENGTH_SHORT).show()
    }

    private fun rounded(color: Int, strokeColor: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radius).toFloat()
            setColor(color)
            setStroke(dp(1), strokeColor)
        }
    }

    private fun inputBackground(): android.graphics.drawable.StateListDrawable {
        val focused = rounded(0xFFFBFBFE.toInt(), 0xFF6F49F6.toInt(), 22).apply {
            setStroke(dp(2), 0xFF6F49F6.toInt())
        }
        val normal = rounded(0xFFFBFBFE.toInt(), 0xFFD8D4E4.toInt(), 22)
        return android.graphics.drawable.StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_focused), focused)
            addState(intArrayOf(), normal)
        }
    }

    private fun matchWrap(
        top: Int = 0,
        height: Int = LinearLayout.LayoutParams.WRAP_CONTENT
    ): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height).apply {
            topMargin = top
        }
    }

    private fun weightWrap(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    }

    private fun space(width: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(width), 1)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun formatDate(value: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(value))
    }

    private enum class AdminSection(val label: String) {
        ALL("All"),
        USERS("Users"),
        CUSTOM_WORKOUTS("Custom"),
        PLANNED_WORKOUTS("Plans"),
        EXPENSES("Expenses"),
        CHECKLIST("Checklist")
    }

    private data class AdminRecord(
        val title: String,
        val detail: String,
        val deleteLabel: String = "Delete",
        val onDelete: (() -> Unit)? = null
    )

    private data class AdminSnapshot(
        val users: List<UserEntity>,
        val customWorkouts: List<CustomWorkoutEntity>,
        val plannedWorkouts: List<PlannedWorkoutEntity>,
        val expenses: List<ExpenseEntity>,
        val checklistItems: List<ChecklistStateEntity>
    ) {
        fun totalRecords(): Int {
            return users.size + customWorkouts.size + plannedWorkouts.size + expenses.size + checklistItems.size
        }

        fun toJson(): JSONObject {
            return JSONObject()
                .put("users", JSONArray(users.map {
                    JSONObject()
                        .put("uid", it.uid)
                        .put("email", it.email)
                        .put("name", it.name)
                        .put("height", it.height)
                        .put("weight", it.weight)
                        .put("gender", it.gender)
                        .put("birthday", it.birthday)
                        .put("createdAt", it.createdAt)
                }))
                .put("customWorkouts", JSONArray(customWorkouts.map {
                    JSONObject()
                        .put("userId", it.userId)
                        .put("workoutId", it.workoutId)
                        .put("workout", JSONObject(it.workoutJson))
                }))
                .put("plannedWorkouts", JSONArray(plannedWorkouts.map {
                    JSONObject()
                        .put("userId", it.userId)
                        .put("planId", it.planId)
                        .put("scheduledDay", it.scheduledDay)
                        .put("reminderTime", it.reminderTime)
                        .put("plannedWorkout", JSONObject(it.plannedWorkoutJson))
                }))
                .put("expenses", JSONArray(expenses.map {
                    JSONObject()
                        .put("userId", it.userId)
                        .put("id", it.id)
                        .put("title", it.title)
                        .put("amount", it.amount)
                }))
                .put("checklistItems", JSONArray(checklistItems.map {
                    JSONObject()
                        .put("userId", it.userId)
                        .put("label", it.label)
                        .put("isChecked", it.isChecked)
                }))
        }
    }
}
