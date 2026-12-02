package com.fitlife.fitlife

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.bottomsheet.BottomSheetDialog

class CreateWorkoutActivity : AppCompatActivity() {

    private data class ExerciseTemplate(
        val bodyPart: String,
        val name: String,
        val instruction: String,
        val metaOptions: List<String>,
        val calorieWeight: Int
    )

    private data class SelectedExercise(
        val template: ExerciseTemplate,
        var meta: String
    )

    private lateinit var btnBack: ImageView
    private lateinit var spinnerWorkoutName: Spinner
    private lateinit var spinnerBodyPart: Spinner
    private lateinit var spinnerLevel: Spinner
    private lateinit var spinnerDuration: Spinner
    private lateinit var spinnerGoal: Spinner
    private lateinit var spinnerRest: Spinner
    private lateinit var spinnerOverview: Spinner
    private lateinit var spinnerInstructions: Spinner
    private lateinit var spinnerExpense: Spinner
    private lateinit var imgCoverPreview: ImageView
    private lateinit var txtCaloriesPreview: TextView
    private lateinit var txtCreateError: TextView
    private lateinit var txtEquipmentSelected: TextView
    private lateinit var txtExercisesSelected: TextView
    private lateinit var btnChooseCover: MaterialButton
    private lateinit var btnChooseEquipment: MaterialButton
    private lateinit var btnChooseExercises: MaterialButton
    private lateinit var btnCreateWorkout: MaterialButton
    private var existingWorkoutId: Int = -1

    private val workoutNameOptions = listOf(
        "Weekly Power Builder",
        "Morning Mobility Flow",
        "Core Stability Circuit",
        "Total Body Reset",
        "Strength And Sweat",
        "Recovery Tone Session"
    )

    private val bodyPartOptions = listOf(
        "Abs",
        "Chest",
        "Shoulders",
        "Back",
        "Arms",
        "Legs"
    )

    private val levelOptions = listOf("Beginner", "Intermediate", "Advanced")
    private val durationOptions = listOf("12 min", "18 min", "24 min", "30 min", "40 min")
    private val goalOptions = listOf(
        "Build consistency and confidence",
        "Improve core stability and control",
        "Increase full-body strength",
        "Boost cardio and endurance",
        "Support recovery and mobility"
    )
    private val restOptions = listOf(
        "20 sec between exercises",
        "25 sec between exercises",
        "30 sec between exercises",
        "40 sec between exercises"
    )
    private val overviewOptions = listOf(
        "A balanced routine that helps you train with structure and stay consistent through the week.",
        "A guided session designed to improve form, confidence, and workout momentum.",
        "A focused routine that mixes controlled strength work with steady conditioning.",
        "A practical training block for busy days when you still want a complete workout."
    )
    private val instructionOptions = listOf(
        "Warm up for 5 minutes, move with control, and rest only as needed to keep form clean.",
        "Follow each exercise in order, breathe steadily, and focus on good posture throughout.",
        "Complete all sets with controlled tempo, keep transitions short, and stretch after the session.",
        "Treat this as a guided weekly workout, using the checklist to prepare equipment before starting."
    )
    private val expenseOptions = listOf(
        "No extra expense",
        "Gym entry fee only",
        "Gym entry plus supplement budget",
        "Home workout with basic equipment cost"
    )
    private val equipmentOptions = listOf(
        "Yoga Mat",
        "Dumbbells",
        "Resistance Bands",
        "Bench",
        "Medicine Ball",
        "Barbell",
        "Foam Roller"
    )

    private val exerciseOptions = listOf(
        ExerciseTemplate("Abs", "Crunches", "Lift with your core and lower slowly.", listOf("2 x 10 reps", "3 x 12 reps", "4 x 15 reps"), 10),
        ExerciseTemplate("Abs", "Forearm Plank", "Keep your body straight and brace your abs.", listOf("2 x 20 sec", "3 x 25 sec", "4 x 30 sec"), 8),
        ExerciseTemplate("Abs", "Bicycle Crunch", "Twist through your core with steady control.", listOf("2 x 16 reps", "3 x 20 reps", "4 x 24 reps"), 11),
        ExerciseTemplate("Abs", "Leg Raises", "Lift with control and avoid swinging your lower back.", listOf("2 x 10 reps", "3 x 12 reps", "4 x 15 reps"), 11),
        ExerciseTemplate("Abs", "Russian Twist", "Rotate from your core and keep your chest tall.", listOf("2 x 16 reps", "3 x 20 reps", "4 x 24 reps"), 10),
        ExerciseTemplate("Abs", "Mountain Climbers", "Drive your knees in with a steady core brace.", listOf("2 x 20 sec", "3 x 30 sec", "4 x 35 sec"), 12),
        ExerciseTemplate("Chest", "Push-Ups", "Lower with control and drive through your palms.", listOf("2 x 10 reps", "3 x 12 reps", "4 x 15 reps"), 12),
        ExerciseTemplate("Chest", "Bench Press", "Press evenly and keep your shoulders stable.", listOf("3 x 8 reps", "3 x 10 reps", "4 x 10 reps"), 16),
        ExerciseTemplate("Chest", "Chest Fly", "Open wide and squeeze gently through the chest.", listOf("2 x 12 reps", "3 x 12 reps", "4 x 12 reps"), 12),
        ExerciseTemplate("Chest", "Incline Push-Ups", "Keep your body in one line and press smoothly.", listOf("2 x 10 reps", "3 x 12 reps", "4 x 12 reps"), 11),
        ExerciseTemplate("Chest", "Dumbbell Press", "Press straight up and keep your wrists stacked.", listOf("3 x 8 reps", "3 x 10 reps", "4 x 10 reps"), 15),
        ExerciseTemplate("Chest", "Chest Dips", "Lean slightly forward and lower with control.", listOf("2 x 8 reps", "3 x 10 reps", "4 x 10 reps"), 14),
        ExerciseTemplate("Shoulders", "Shoulder Press", "Press overhead without arching your back.", listOf("3 x 10 reps", "3 x 12 reps", "4 x 10 reps"), 14),
        ExerciseTemplate("Shoulders", "Lateral Raise", "Lift to shoulder height with soft elbows.", listOf("2 x 12 reps", "3 x 12 reps", "4 x 12 reps"), 10),
        ExerciseTemplate("Shoulders", "Front Raise", "Lift in front with control and avoid swinging.", listOf("2 x 12 reps", "3 x 12 reps", "4 x 10 reps"), 9),
        ExerciseTemplate("Shoulders", "Arnold Press", "Rotate smoothly as you press overhead.", listOf("2 x 10 reps", "3 x 10 reps", "4 x 10 reps"), 13),
        ExerciseTemplate("Shoulders", "Reverse Fly", "Open through the rear delts and squeeze gently.", listOf("2 x 12 reps", "3 x 12 reps", "4 x 12 reps"), 10),
        ExerciseTemplate("Shoulders", "Upright Row", "Pull up to chest height with controlled elbows.", listOf("2 x 10 reps", "3 x 12 reps", "4 x 12 reps"), 11),
        ExerciseTemplate("Back", "Bent-Over Row", "Pull elbows back and squeeze your upper back.", listOf("3 x 10 reps", "3 x 12 reps", "4 x 10 reps"), 15),
        ExerciseTemplate("Back", "Face Pull", "Pull toward your forehead with control.", listOf("2 x 12 reps", "3 x 12 reps", "4 x 12 reps"), 9),
        ExerciseTemplate("Back", "Back Extension", "Lift with upper-back control and avoid overextending.", listOf("2 x 12 reps", "3 x 15 reps", "4 x 15 reps"), 10),
        ExerciseTemplate("Back", "Lat Pulldown", "Pull to your upper chest and keep your neck relaxed.", listOf("3 x 10 reps", "3 x 12 reps", "4 x 12 reps"), 14),
        ExerciseTemplate("Back", "Seated Row", "Pull to your midsection and squeeze your shoulder blades.", listOf("3 x 10 reps", "3 x 12 reps", "4 x 12 reps"), 13),
        ExerciseTemplate("Back", "Superman Hold", "Lift your chest and legs lightly while keeping your neck long.", listOf("2 x 20 sec", "3 x 25 sec", "4 x 30 sec"), 8),
        ExerciseTemplate("Arms", "Bicep Curl", "Keep elbows tucked by your sides.", listOf("2 x 12 reps", "3 x 12 reps", "4 x 10 reps"), 9),
        ExerciseTemplate("Arms", "Chair Dips", "Lower slowly and keep shoulders supported.", listOf("2 x 10 reps", "3 x 12 reps", "4 x 12 reps"), 11),
        ExerciseTemplate("Arms", "Hammer Curl", "Keep wrists neutral and move with control.", listOf("2 x 12 reps", "3 x 12 reps", "4 x 10 reps"), 10),
        ExerciseTemplate("Arms", "Tricep Kickback", "Extend fully and keep your upper arm steady.", listOf("2 x 12 reps", "3 x 12 reps", "4 x 12 reps"), 10),
        ExerciseTemplate("Arms", "Concentration Curl", "Curl slowly and squeeze at the top.", listOf("2 x 10 reps", "3 x 12 reps", "4 x 12 reps"), 9),
        ExerciseTemplate("Arms", "Close-Grip Push-Ups", "Keep elbows close and press through the palms.", listOf("2 x 8 reps", "3 x 10 reps", "4 x 12 reps"), 12),
        ExerciseTemplate("Legs", "Squats", "Keep your chest up and push through your heels.", listOf("3 x 10 reps", "3 x 12 reps", "4 x 12 reps"), 16),
        ExerciseTemplate("Legs", "Lunges", "Step evenly and stay balanced.", listOf("2 x 10 each leg", "3 x 10 each leg", "4 x 12 each leg"), 15),
        ExerciseTemplate("Legs", "Romanian Deadlift", "Hinge at the hips and keep a neutral spine.", listOf("3 x 8 reps", "3 x 10 reps", "4 x 10 reps"), 17),
        ExerciseTemplate("Legs", "Glute Bridge", "Drive hips upward and squeeze at the top.", listOf("2 x 12 reps", "3 x 15 reps", "4 x 15 reps"), 10),
        ExerciseTemplate("Legs", "Step-Ups", "Drive through the front foot and stay balanced.", listOf("2 x 10 each leg", "3 x 10 each leg", "4 x 12 each leg"), 13),
        ExerciseTemplate("Legs", "Calf Raises", "Lift tall through the ankles and pause at the top.", listOf("2 x 15 reps", "3 x 18 reps", "4 x 20 reps"), 8),
        ExerciseTemplate("Legs", "Wall Sit", "Keep your knees stacked and hold with steady breathing.", listOf("2 x 20 sec", "3 x 30 sec", "4 x 40 sec"), 10)
    )

    private val selectedEquipment = BooleanArray(equipmentOptions.size)
    private val selectedExerciseConfigs = linkedMapOf<String, SelectedExercise>()
    private var selectedCoverUri: Uri? = null
    private val coverPickerLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                selectedCoverUri = uri
                imgCoverPreview.setImageURI(uri)
                imgCoverPreview.visibility = ImageView.VISIBLE
                clearValidationError()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToLandingIfSignedOut()) return
        setContentView(R.layout.activity_create_workout)
        btnBack = findViewById(R.id.btnBack)
        spinnerWorkoutName = findViewById(R.id.spinnerWorkoutName)
        spinnerBodyPart = findViewById(R.id.spinnerBodyPart)
        spinnerLevel = findViewById(R.id.spinnerLevel)
        spinnerDuration = findViewById(R.id.spinnerDuration)
        spinnerGoal = findViewById(R.id.spinnerGoal)
        spinnerRest = findViewById(R.id.spinnerRest)
        spinnerOverview = findViewById(R.id.spinnerOverview)
        spinnerInstructions = findViewById(R.id.spinnerInstructions)
        spinnerExpense = findViewById(R.id.spinnerExpense)
        imgCoverPreview = findViewById(R.id.imgCoverPreview)
        txtCaloriesPreview = findViewById(R.id.txtCaloriesPreview)
        txtCreateError = findViewById(R.id.txtCreateError)
        txtEquipmentSelected = findViewById(R.id.txtEquipmentSelected)
        txtExercisesSelected = findViewById(R.id.txtExercisesSelected)
        btnChooseCover = findViewById(R.id.btnChooseCover)
        btnChooseEquipment = findViewById(R.id.btnChooseEquipment)
        btnChooseExercises = findViewById(R.id.btnChooseExercises)
        btnCreateWorkout = findViewById(R.id.btnCreateWorkout)

        btnBack.setOnClickListener { closeScreen() }

        bindSpinner(spinnerWorkoutName, workoutNameOptions, R.string.create_workout_name_hint)
        bindSpinner(spinnerBodyPart, bodyPartOptions, R.string.create_workout_body_part_hint)
        bindSpinner(spinnerLevel, levelOptions, R.string.create_workout_level_hint)
        bindSpinner(spinnerDuration, durationOptions, R.string.create_workout_duration_hint)
        bindSpinner(spinnerGoal, goalOptions, R.string.create_workout_goal_hint)
        bindSpinner(spinnerRest, restOptions, R.string.create_workout_rest_hint)
        bindSpinner(spinnerOverview, overviewOptions, R.string.create_workout_overview_hint)
        bindSpinner(spinnerInstructions, instructionOptions, R.string.create_workout_instructions_hint)
        bindSpinner(spinnerExpense, expenseOptions, R.string.create_workout_expense_hint)
        setupBodyPartSelection()

        existingWorkoutId = intent.getIntExtra("edit_workout_id", -1)
        if (existingWorkoutId != -1) {
            prefillForEditing(existingWorkoutId)
            btnCreateWorkout.text = getString(R.string.create_workout_update_cta)
        }

        updateSelectionSummary()

        btnChooseCover.setOnClickListener { openCoverPicker() }
        btnChooseEquipment.setOnClickListener { showEquipmentDialog() }
        btnChooseExercises.setOnClickListener { showExerciseDialog() }
        btnCreateWorkout.setOnClickListener { createWorkout() }
    }

    private fun openCoverPicker() {
        coverPickerLauncher.launch(arrayOf("image/*"))
    }

    private fun bindSpinner(spinner: Spinner, items: List<String>, hintRes: Int) {
        val adapter = object : ArrayAdapter<String>(
            this,
            R.layout.item_spinner_selected,
            listOf("") + items
        ) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent)
                val textView = view.findViewById<TextView>(android.R.id.text1)
                bindSpinnerText(textView, getItem(position).orEmpty(), hintRes)
                return view
            }

            override fun getDropDownView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getDropDownView(position, convertView, parent)
                val textView = view.findViewById<TextView>(android.R.id.text1)
                val value = getItem(position).orEmpty()
                if (position == 0) {
                    textView.text = getString(hintRes)
                    textView.setTextColor(0xFF8A91A1.toInt())
                } else {
                    textView.text = value
                    textView.setTextColor(0xFF1F2430.toInt())
                }
                return view
            }
        }
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        spinner.adapter = adapter
        spinner.setSelection(0, false)
    }

    private fun bindSpinnerText(textView: TextView, value: String, hintRes: Int) {
        if (value.isBlank()) {
            textView.text = getString(hintRes)
            textView.setTextColor(0xFF8A91A1.toInt())
            textView.setTypeface(textView.typeface, android.graphics.Typeface.NORMAL)
        } else {
            textView.text = value
            textView.setTextColor(0xFF161A22.toInt())
            textView.setTypeface(textView.typeface, android.graphics.Typeface.BOLD)
        }
    }

    private fun selectedValue(spinner: Spinner): String? {
        return spinner.selectedItem?.toString()?.takeIf { it.isNotBlank() }
    }

    private fun setSpinnerSelection(spinner: Spinner, value: String?) {
        if (value.isNullOrBlank()) return
        val adapter = spinner.adapter ?: return
        for (index in 0 until adapter.count) {
            if (adapter.getItem(index)?.toString() == value) {
                spinner.setSelection(index, false)
                return
            }
        }
    }

    private fun setupBodyPartSelection() {
        spinnerBodyPart.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                syncExercisesForBodyPart()
                clearValidationError()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun prefillForEditing(workoutId: Int) {
        val workout = MyWorkoutManager.getWorkoutById(workoutId) ?: return

        setSpinnerSelection(spinnerWorkoutName, workout.title)
        setSpinnerSelection(spinnerBodyPart, workout.category)
        setSpinnerSelection(spinnerLevel, workout.level)
        setSpinnerSelection(spinnerDuration, workout.duration)
        setSpinnerSelection(spinnerGoal, workout.goal)
        setSpinnerSelection(spinnerRest, workout.rest)
        setSpinnerSelection(spinnerOverview, workout.description)
        setSpinnerSelection(spinnerInstructions, workout.instructions)
        setSpinnerSelection(spinnerExpense, workout.expense)

        workout.equipment.forEach { equipment ->
            val index = equipmentOptions.indexOf(equipment)
            if (index != -1) selectedEquipment[index] = true
        }

        workout.exercises.forEach { exercise ->
            val index = exerciseOptions.indexOfFirst { it.name == exercise.name }
            if (index != -1) {
                selectedExerciseConfigs[exercise.name] = SelectedExercise(
                    template = exerciseOptions[index],
                    meta = exercise.meta.ifBlank { exerciseOptions[index].metaOptions.first() }
                )
            }
        }

        if (!workout.imageUri.isNullOrBlank()) {
            selectedCoverUri = Uri.parse(workout.imageUri)
            imgCoverPreview.setImageURI(selectedCoverUri)
            imgCoverPreview.visibility = ImageView.VISIBLE
        }
    }

    private fun currentBodyPartExercises(): List<ExerciseTemplate> {
        val bodyPart = selectedValue(spinnerBodyPart)
        return if (bodyPart == null) {
            emptyList()
        } else {
            exerciseOptions.filter { it.bodyPart == bodyPart }
        }
    }

    private fun syncExercisesForBodyPart() {
        val validExerciseNames = currentBodyPartExercises().map { it.name }.toSet()
        selectedExerciseConfigs.keys.toList()
            .filterNot { validExerciseNames.contains(it) }
            .forEach { selectedExerciseConfigs.remove(it) }
        updateSelectionSummary()
    }

    private fun showEquipmentDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.create_workout_select_equipment)
            .setMultiChoiceItems(equipmentOptions.toTypedArray(), selectedEquipment) { _, which, checked ->
                selectedEquipment[which] = checked
            }
            .setPositiveButton(android.R.string.ok) { _, _ ->
                updateSelectionSummary()
                clearValidationError()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showExerciseDialog() {
        val filteredOptions = currentBodyPartExercises()
        if (filteredOptions.isEmpty()) {
            showValidationError(R.string.create_workout_exercises_body_part_required)
            spinnerBodyPart.performClick()
            return
        }

        val checkedItems = BooleanArray(filteredOptions.size) { index ->
            selectedExerciseConfigs.containsKey(filteredOptions[index].name)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.create_workout_select_exercises)
            .setMultiChoiceItems(filteredOptions.map { it.name }.toTypedArray(), checkedItems) { _, which, checked ->
                checkedItems[which] = checked
            }
            .setPositiveButton(android.R.string.ok) { _, _ ->
                syncSelectedExercises(filteredOptions, checkedItems)
                updateSelectionSummary()
                clearValidationError()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun syncSelectedExercises(filteredOptions: List<ExerciseTemplate>, checkedItems: BooleanArray) {
        val chosenTemplates = filteredOptions.filterIndexed { index, _ -> checkedItems[index] }
        val chosenNames = chosenTemplates.map { it.name }.toSet()
        val filteredNames = filteredOptions.map { it.name }.toSet()

        selectedExerciseConfigs.keys.toList()
            .filter { filteredNames.contains(it) && !chosenNames.contains(it) }
            .forEach { selectedExerciseConfigs.remove(it) }

        chosenTemplates.forEach { template ->
            val existing = selectedExerciseConfigs[template.name]
            if (existing == null) {
                selectedExerciseConfigs[template.name] =
                    SelectedExercise(template, template.metaOptions.first())
            }
        }
    }

    private fun showExerciseConfigDialog(exercise: SelectedExercise, onUpdated: (() -> Unit)? = null) {
        val options = exercise.template.metaOptions.toTypedArray()
        val selectedIndex = exercise.template.metaOptions.indexOf(exercise.meta).coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.create_workout_configure_exercise, exercise.template.name))
            .setSingleChoiceItems(options, selectedIndex) { dialog, which ->
                exercise.meta = exercise.template.metaOptions[which]
                dialog.dismiss()
                updateSelectionSummary()
                onUpdated?.invoke()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showExerciseCustomizationSheet(exercises: List<SelectedExercise>) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.sheet_customize_exercises, null)
        val listContainer = view.findViewById<LinearLayout>(R.id.layoutExerciseItems)
        val btnDone = view.findViewById<MaterialButton>(R.id.btnDoneCustomizing)

        fun renderRows() {
            listContainer.removeAllViews()
            exercises.forEach { exercise ->
                val row = LayoutInflater.from(this)
                    .inflate(R.layout.item_selected_exercise_config, listContainer, false)

                val txtName = row.findViewById<TextView>(R.id.txtExerciseName)
                val txtMeta = row.findViewById<TextView>(R.id.txtExerciseMeta)

                txtName.text = exercise.template.name
                txtMeta.text = exercise.meta

                row.setOnClickListener {
                    showExerciseConfigDialog(exercise) {
                        renderRows()
                    }
                }

                listContainer.addView(row)
            }
        }

        renderRows()

        btnDone.setOnClickListener {
            updateSelectionSummary()
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    private fun updateSelectionSummary() {
        val equipmentList = equipmentOptions.filterIndexed { index, _ -> selectedEquipment[index] }
        val exerciseList = selectedExerciseConfigs.values.toList()

        txtEquipmentSelected.text = if (equipmentList.isEmpty()) {
            getString(R.string.create_workout_none_selected)
        } else {
            equipmentList.joinToString(", ")
        }

        txtExercisesSelected.text = if (exerciseList.isEmpty()) {
            getString(R.string.create_workout_none_selected)
        } else {
            exerciseList.joinToString("\n") { "${it.template.name} • ${it.meta}" }
        }

        txtCaloriesPreview.text = if (exerciseList.isEmpty()) {
            getString(R.string.create_workout_calories_auto_hint)
        } else {
            calculateCalories(exerciseList)
        }
        txtExercisesSelected.setOnClickListener {
            if (exerciseList.isNotEmpty()) {
                showExerciseCustomizationSheet(exerciseList)
            }
        }
    }

    private fun calculateCalories(exercises: List<SelectedExercise>): String {
        val totalWeight = exercises.sumOf { it.template.calorieWeight }
        val min = totalWeight * 4
        val max = totalWeight * 6
        return "$min - $max kcal"
    }

    private fun showValidationError(messageRes: Int) {
        txtCreateError.text = getString(messageRes)
        txtCreateError.visibility = TextView.VISIBLE
    }

    private fun clearValidationError() {
        txtCreateError.text = ""
        txtCreateError.visibility = TextView.GONE
    }

    private fun createWorkout() {
        val workoutName = selectedValue(spinnerWorkoutName)
        val bodyPart = selectedValue(spinnerBodyPart)
        val level = selectedValue(spinnerLevel)
        val duration = selectedValue(spinnerDuration)
        val goal = selectedValue(spinnerGoal)
        val rest = selectedValue(spinnerRest)
        val overview = selectedValue(spinnerOverview)
        val instructions = selectedValue(spinnerInstructions)
        val expense = selectedValue(spinnerExpense)

        val chosenEquipment = equipmentOptions.filterIndexed { index, _ -> selectedEquipment[index] }
        val chosenExercises = selectedExerciseConfigs.values.toList()

        when {
            workoutName == null -> {
                showValidationError(R.string.create_workout_error_name)
                spinnerWorkoutName.performClick()
                return
            }
            selectedCoverUri == null -> {
                showValidationError(R.string.create_workout_error_cover)
                return
            }
            bodyPart == null -> {
                showValidationError(R.string.create_workout_error_body_part)
                spinnerBodyPart.performClick()
                return
            }
            level == null -> {
                showValidationError(R.string.create_workout_error_level)
                spinnerLevel.performClick()
                return
            }
            duration == null -> {
                showValidationError(R.string.create_workout_error_duration)
                spinnerDuration.performClick()
                return
            }
            goal == null -> {
                showValidationError(R.string.create_workout_error_goal)
                spinnerGoal.performClick()
                return
            }
            rest == null -> {
                showValidationError(R.string.create_workout_error_rest)
                spinnerRest.performClick()
                return
            }
            overview == null -> {
                showValidationError(R.string.create_workout_error_overview)
                spinnerOverview.performClick()
                return
            }
            instructions == null -> {
                showValidationError(R.string.create_workout_error_instructions)
                spinnerInstructions.performClick()
                return
            }
            expense == null -> {
                showValidationError(R.string.create_workout_error_expense)
                spinnerExpense.performClick()
                return
            }
            chosenEquipment.isEmpty() -> {
                showValidationError(R.string.create_workout_equipment_required)
                return
            }
            chosenExercises.isEmpty() -> {
                showValidationError(R.string.create_workout_exercises_required)
                return
            }
        }

        clearValidationError()

        val finalWorkoutName = workoutName ?: return
        val finalBodyPart = bodyPart ?: return
        val finalLevel = level ?: return
        val finalDuration = duration ?: return
        val finalGoal = goal ?: return
        val finalRest = rest ?: return
        val finalOverview = overview ?: return
        val finalInstructions = instructions ?: return
        val finalExpense = expense ?: return

        val userId = LocalAccountRepository.currentUserId()
        if (userId.isNullOrBlank()) {
            showValidationError(R.string.create_workout_error_sign_in)
            return
        }

        btnCreateWorkout.isEnabled = false

        val workoutId = if (existingWorkoutId != -1) {
            existingWorkoutId
        } else {
            (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        }
        val workout = Workout(
            id = workoutId,
            title = finalWorkoutName,
            level = finalLevel,
            duration = finalDuration,
            category = finalBodyPart,
            exerciseCount = chosenExercises.size,
            description = finalOverview,
            goal = finalGoal,
            calories = calculateCalories(chosenExercises),
            rest = finalRest,
            equipment = chosenEquipment,
            instructions = finalInstructions,
            expense = finalExpense,
            isCustom = true,
            exercises = chosenExercises.mapIndexed { index, template ->
                Exercise(
                    id = index + 1,
                    name = template.template.name,
                    meta = template.meta,
                    instruction = template.template.instruction
                )
            }.toMutableList(),
            imageUri = selectedCoverUri?.toString()
        )

        CustomWorkoutRepository.saveWorkout(
            userId = userId,
            workout = workout,
            onSuccess = {
                btnCreateWorkout.isEnabled = true
                MyWorkoutManager.saveWorkout(workout)
                val successMessage = if (existingWorkoutId != -1) {
                    getString(R.string.create_workout_updated)
                } else {
                    getString(R.string.create_workout_created)
                }
                val intent = Intent(this, WorkoutDetailsActivity::class.java).apply {
                    putExtra("workoutId", workout.id)
                    putExtra("title", workout.title)
                    putExtra("isCustom", true)
                    putExtra("success_message", successMessage)
                }
                openScreen(intent, finishCurrent = true)
            },
            onFailure = {
                btnCreateWorkout.isEnabled = true
                showValidationError(R.string.create_workout_error_save_failed)
            }
        )
    }
}
