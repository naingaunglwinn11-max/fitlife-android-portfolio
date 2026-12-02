package com.fitlife.fitlife

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class WorkoutHistoryActivity : AppCompatActivity() {

    private sealed class HistoryRow {
        data class WeekHeader(
            val title: String,
            val summary: String
        ) : HistoryRow()

        data class WorkoutEntry(
            val plannedWorkout: PlannedWorkout,
            val completedLabel: String,
            val exerciseSummary: String
        ) : HistoryRow()
    }

    private lateinit var btnBack: ImageView
    private lateinit var txtBrand: TextView
    private lateinit var recyclerHistory: RecyclerView
    private lateinit var layoutEmptyState: View
    private lateinit var txtEmptyTitle: TextView
    private lateinit var txtEmptyBody: TextView
    private lateinit var historyAdapter: WorkoutHistoryAdapter

    private val historyRows = mutableListOf<HistoryRow>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_history)

        initViews()
        setupRecycler()
        setupActions()
    }

    override fun onStart() {
        super.onStart()
        loadHistory()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        txtBrand = findViewById(R.id.txtBrand)
        recyclerHistory = findViewById(R.id.recyclerHistory)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        txtEmptyTitle = findViewById(R.id.txtEmptyTitle)
        txtEmptyBody = findViewById(R.id.txtEmptyBody)

        txtBrand.setBrandedSectionTitle(getString(R.string.history_title))
        txtEmptyTitle.text = getString(R.string.history_empty_title)
        txtEmptyBody.text = getString(R.string.history_empty_body)
    }

    private fun setupRecycler() {
        historyAdapter = WorkoutHistoryAdapter(historyRows)
        recyclerHistory.layoutManager = LinearLayoutManager(this)
        recyclerHistory.adapter = historyAdapter
    }

    private fun setupActions() {
        btnBack.setOnClickListener {
            closeScreen()
        }
    }

    private fun loadHistory() {
        val userId = LocalAccountRepository.currentUserId() ?: run {
            renderHistory(emptyList())
            return
        }

        PlannedWorkoutRepository.fetchPlannedWorkouts(
            userId = userId,
            onSuccess = { plannedWorkouts ->
                renderHistory(plannedWorkouts)
            },
            onFailure = {
                showTopBanner(getString(R.string.my_workouts_load_failed))
                renderHistory(emptyList())
            }
        )
    }

    private fun renderHistory(plannedWorkouts: List<PlannedWorkout>) {
        val completedWorkouts = plannedWorkouts
            .mapNotNull { plannedWorkout ->
                val referenceMillis = resolveHistoryReferenceMillis(plannedWorkout) ?: return@mapNotNull null
                completedWorkoutWithReference(plannedWorkout, referenceMillis)
            }
            .sortedByDescending { it.referenceMillis }

        historyRows.clear()

        completedWorkouts
            .groupBy { it.weekKey }
            .toList()
            .sortedWith(
                compareByDescending<Pair<String, List<CompletedWorkoutReference>>> {
                    it.first != "legacy"
                }.thenByDescending {
                    it.second.maxOfOrNull { item -> item.referenceMillis } ?: Long.MIN_VALUE
                }
            )
            .forEach { (_, items) ->
                val firstItem = items.first()
                historyRows += HistoryRow.WeekHeader(
                    title = firstItem.weekTitle,
                    summary = getString(R.string.history_week_summary, items.size)
                )
                historyRows += items.map { item ->
                    HistoryRow.WorkoutEntry(
                        plannedWorkout = item.plannedWorkout,
                        completedLabel = item.completedLabel,
                        exerciseSummary = item.exerciseSummary
                    )
                }
            }

        historyAdapter.notifyDataSetChanged()
        val hasItems = historyRows.isNotEmpty()
        recyclerHistory.visibility = if (hasItems) View.VISIBLE else View.GONE
        layoutEmptyState.visibility = if (hasItems) View.GONE else View.VISIBLE
    }

    private fun resolveHistoryReferenceMillis(plannedWorkout: PlannedWorkout): Long? {
        plannedWorkout.completedAt?.let { return it }

        val allExercisesDone = plannedWorkout.workout.exercises.isNotEmpty() &&
            plannedWorkout.workout.exercises.all { it.isDone }
        if (!allExercisesDone) return null

        if (plannedWorkout.scheduledDate.isNotBlank()) {
            return runCatching {
                SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(plannedWorkout.scheduledDate)?.time
            }.getOrNull()
        }

        return 0L
    }

    private fun completedWorkoutWithReference(
        plannedWorkout: PlannedWorkout,
        referenceMillis: Long
    ): CompletedWorkoutReference {
        val referenceCalendar = Calendar.getInstance().apply {
            timeInMillis = referenceMillis
        }
        val isLegacyItem = referenceMillis == 0L
        val weekStart = referenceCalendar.clone() as Calendar
        weekStart.firstDayOfWeek = Calendar.MONDAY
        while (weekStart.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            weekStart.add(Calendar.DAY_OF_YEAR, -1)
        }
        val weekEnd = weekStart.clone() as Calendar
        weekEnd.add(Calendar.DAY_OF_YEAR, 6)

        val weekFormat = SimpleDateFormat("d MMM", Locale.getDefault())
        val completedFormat = SimpleDateFormat("EEE, d MMM", Locale.getDefault())

        val completedLabel = if (plannedWorkout.completedAt != null) {
            getString(R.string.history_entry_completed_on, completedFormat.format(referenceCalendar.time))
        } else {
            getString(R.string.history_entry_scheduled_only, plannedWorkout.scheduledDay)
        }

        val exerciseNames = plannedWorkout.workout.exercises
            .map { it.name.trim() }
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString(", ")
            .ifBlank { getString(R.string.workout_fallback_exercise_main) }

        return CompletedWorkoutReference(
            plannedWorkout = plannedWorkout,
            referenceMillis = referenceMillis,
            weekKey = if (isLegacyItem) "legacy" else SimpleDateFormat("yyyy-'W'ww", Locale.ENGLISH).format(weekStart.time),
            weekTitle = if (isLegacyItem) {
                getString(R.string.history_legacy_week)
            } else {
                getString(
                    R.string.history_week_range,
                    weekFormat.format(weekStart.time),
                    weekFormat.format(weekEnd.time)
                )
            },
            completedLabel = completedLabel,
            exerciseSummary = getString(
                R.string.history_entry_exercises,
                plannedWorkout.workout.exercises.size,
                exerciseNames
            )
        )
    }

    private data class CompletedWorkoutReference(
        val plannedWorkout: PlannedWorkout,
        val referenceMillis: Long,
        val weekKey: String,
        val weekTitle: String,
        val completedLabel: String,
        val exerciseSummary: String
    )

    private class WorkoutHistoryAdapter(
        private val items: List<HistoryRow>
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        companion object {
            private const val TYPE_HEADER = 0
            private const val TYPE_ENTRY = 1
        }

        override fun getItemViewType(position: Int): Int {
            return when (items[position]) {
                is HistoryRow.WeekHeader -> TYPE_HEADER
                is HistoryRow.WorkoutEntry -> TYPE_ENTRY
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            return if (viewType == TYPE_HEADER) {
                val view = inflater.inflate(R.layout.item_workout_history_section, parent, false)
                HeaderViewHolder(view)
            } else {
                val view = inflater.inflate(R.layout.item_workout_history_entry, parent, false)
                EntryViewHolder(view)
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            when (val item = items[position]) {
                is HistoryRow.WeekHeader -> (holder as HeaderViewHolder).bind(item)
                is HistoryRow.WorkoutEntry -> (holder as EntryViewHolder).bind(item)
            }
        }

        override fun getItemCount(): Int = items.size

        private class HeaderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val txtWeekTitle: TextView = itemView.findViewById(R.id.txtWeekTitle)
            private val txtWeekSummary: TextView = itemView.findViewById(R.id.txtWeekSummary)

            fun bind(item: HistoryRow.WeekHeader) {
                txtWeekTitle.text = item.title
                txtWeekSummary.text = item.summary
            }
        }

        private class EntryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val imgWorkout: ImageView = itemView.findViewById(R.id.imgWorkout)
            private val txtWorkoutTitle: TextView = itemView.findViewById(R.id.txtWorkoutTitle)
            private val txtWorkoutMeta: TextView = itemView.findViewById(R.id.txtWorkoutMeta)
            private val txtCompletedLabel: TextView = itemView.findViewById(R.id.txtCompletedLabel)
            private val txtExerciseSummary: TextView = itemView.findViewById(R.id.txtExerciseSummary)

            fun bind(item: HistoryRow.WorkoutEntry) {
                val workout = item.plannedWorkout.workout
                if (!workout.imageUri.isNullOrBlank()) {
                    imgWorkout.setImageURI(Uri.parse(workout.imageUri))
                } else {
                    imgWorkout.setImageResource(
                        when (workout.category) {
                            "Abs" -> R.drawable.abs_workout_new
                            "Chest" -> R.drawable.chest_workout_new
                            "Shoulders" -> R.drawable.shoulder_workout_new
                            "Back" -> R.drawable.back_workout_new
                            "Arms" -> R.drawable.arms_workout_new
                            "Legs" -> R.drawable.legs_workout_new
                            else -> R.drawable.hero_img
                        }
                    )
                }
                txtWorkoutTitle.text = workout.title
                txtWorkoutMeta.text = "${workout.category} • ${workout.duration} • ${workout.level}"
                txtCompletedLabel.text = item.completedLabel
                txtExerciseSummary.text = item.exerciseSummary
            }
        }
    }
}
