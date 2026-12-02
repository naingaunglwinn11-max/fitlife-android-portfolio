package com.fitlife.fitlife

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

class WorkoutSessionActivity : AppCompatActivity() {

    private lateinit var workout: Workout
    private var currentIndex = 0
    private var isFinished = false

    private lateinit var txtWorkoutTitle: TextView
    private lateinit var txtWorkoutMeta: TextView
    private lateinit var txtStepCounter: TextView
    private lateinit var txtProgressPercent: TextView
    private lateinit var progressSession: ProgressBar
    private lateinit var txtExerciseName: TextView
    private lateinit var txtExerciseMeta: TextView
    private lateinit var txtExerciseInstruction: TextView
    private lateinit var txtRestHint: TextView
    private lateinit var btnPreviousExercise: MaterialButton
    private lateinit var btnNextExercise: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToLandingIfSignedOut()) return

        workout = parseWorkoutFromIntent() ?: run {
            closeScreen()
            return
        }

        setContentView(R.layout.activity_workout_session)

        val root = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        bindViews()
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    requestClose()
                }
            }
        )
        renderWorkoutHeader()
        renderCurrentStep()
    }

    private fun bindViews() {
        findViewById<ImageView>(R.id.btnCloseSession).setOnClickListener { requestClose() }

        txtWorkoutTitle = findViewById(R.id.txtWorkoutTitle)
        txtWorkoutMeta = findViewById(R.id.txtWorkoutMeta)
        txtStepCounter = findViewById(R.id.txtStepCounter)
        txtProgressPercent = findViewById(R.id.txtProgressPercent)
        progressSession = findViewById(R.id.progressSession)
        txtExerciseName = findViewById(R.id.txtExerciseName)
        txtExerciseMeta = findViewById(R.id.txtExerciseMeta)
        txtExerciseInstruction = findViewById(R.id.txtExerciseInstruction)
        txtRestHint = findViewById(R.id.txtRestHint)
        btnPreviousExercise = findViewById(R.id.btnPreviousExercise)
        btnNextExercise = findViewById(R.id.btnNextExercise)

        btnPreviousExercise.setOnClickListener {
            if (isFinished) {
                isFinished = false
                currentIndex = workout.exercises.lastIndex.coerceAtLeast(0)
            } else {
                currentIndex = (currentIndex - 1).coerceAtLeast(0)
            }
            renderCurrentStep()
        }

        btnNextExercise.setOnClickListener {
            if (isFinished) {
                closeScreen()
                return@setOnClickListener
            }

            if (currentIndex >= workout.exercises.lastIndex) {
                isFinished = true
            } else {
                currentIndex += 1
            }
            renderCurrentStep()
        }
    }

    private fun renderWorkoutHeader() {
        txtWorkoutTitle.text = workout.title
        txtWorkoutMeta.text = "${workout.level} • ${workout.duration} • ${workout.category}"
    }

    private fun renderCurrentStep() {
        if (workout.exercises.isEmpty()) {
            renderEmptyState()
            return
        }

        if (isFinished) {
            renderFinishedState()
            return
        }

        val exercise = workout.exercises[currentIndex]
        val total = workout.exercises.size
        val completed = currentIndex + 1
        val progress = ((completed.toFloat() / total.toFloat()) * 100).toInt()

        txtStepCounter.text = getString(R.string.workout_session_counter, completed, total)
        txtProgressPercent.text = getString(R.string.workout_session_percent, progress)
        progressSession.progress = progress
        txtExerciseName.text = exercise.name
        txtExerciseMeta.text = exercise.meta.ifBlank { getString(R.string.workout_session_no_meta) }
        txtExerciseInstruction.text =
            exercise.instruction.ifBlank { getString(R.string.workout_session_default_instruction) }
        txtRestHint.text = getString(R.string.workout_session_rest_hint, workout.rest)

        btnPreviousExercise.isEnabled = currentIndex > 0
        btnPreviousExercise.alpha = if (btnPreviousExercise.isEnabled) 1f else 0.45f
        btnPreviousExercise.text = getString(R.string.workout_session_previous)
        btnNextExercise.text = getString(
            if (currentIndex == workout.exercises.lastIndex) {
                R.string.workout_session_finish
            } else {
                R.string.workout_session_next
            }
        )
    }

    private fun renderFinishedState() {
        txtStepCounter.text = getString(R.string.workout_session_complete_counter)
        txtProgressPercent.text = getString(R.string.workout_session_percent, 100)
        progressSession.progress = 100
        txtExerciseName.text = getString(R.string.workout_session_complete_title)
        txtExerciseMeta.text = getString(R.string.workout_session_complete_meta, workout.exercises.size)
        txtExerciseInstruction.text = getString(R.string.workout_session_complete_body, workout.title)
        txtRestHint.text = getString(R.string.workout_session_complete_hint)
        btnPreviousExercise.isEnabled = true
        btnPreviousExercise.alpha = 1f
        btnPreviousExercise.text = getString(R.string.workout_session_review)
        btnNextExercise.text = getString(R.string.workout_session_done)
    }

    private fun renderEmptyState() {
        txtStepCounter.text = getString(R.string.workout_session_empty_counter)
        txtProgressPercent.text = getString(R.string.workout_session_percent, 0)
        progressSession.progress = 0
        txtExerciseName.text = getString(R.string.workout_session_empty_title)
        txtExerciseMeta.text = getString(R.string.workout_session_no_meta)
        txtExerciseInstruction.text = getString(R.string.workout_session_empty_body)
        txtRestHint.text = getString(R.string.workout_session_complete_hint)
        btnPreviousExercise.isEnabled = false
        btnPreviousExercise.alpha = 0.45f
        btnNextExercise.text = getString(R.string.workout_session_done)
        btnNextExercise.setOnClickListener { closeScreen() }
    }

    private fun requestClose() {
        if (isFinished || currentIndex == 0) {
            closeScreen()
            return
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.workout_session_exit_title)
            .setMessage(R.string.workout_session_exit_message)
            .setPositiveButton(R.string.workout_session_exit_action) { _, _ -> closeScreen() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun parseWorkoutFromIntent(): Workout? {
        val workoutJson = intent.getStringExtra(EXTRA_WORKOUT_JSON).orEmpty()
        return runCatching {
            WorkoutJsonMapper.workoutFromJson(JSONObject(workoutJson))
        }.getOrNull()
    }

    companion object {
        const val EXTRA_WORKOUT_JSON = "workout_json"
    }
}
