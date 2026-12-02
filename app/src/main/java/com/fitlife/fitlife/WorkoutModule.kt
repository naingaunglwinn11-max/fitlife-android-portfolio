package com.fitlife.fitlife

import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// =========================
// DATA MODELS
// =========================

data class Workout(
    val id: Int,
    val title: String,
    val level: String,
    val duration: String,
    val category: String,
    val exerciseCount: Int,
    val description: String,
    val goal: String,
    val calories: String,
    val rest: String,
    val equipment: List<String>,
    val instructions: String,
    val expense: String,
    val isCustom: Boolean,
    val exercises: MutableList<Exercise>,
    val imageUri: String? = null
)

data class Exercise(
    val id: Int,
    val name: String,
    val meta: String,
    val instruction: String,
    var isDone: Boolean = false
)

data class WorkoutDetailData(
    val title: String,
    val level: String,
    val duration: String,
    val category: String,
    val exerciseCount: Int,
    val description: String,
    val goal: String,
    val calories: String,
    val rest: String,
    val equipment: List<String>,
    val instructions: String,
    val expense: String,
    val exercises: MutableList<Exercise>
)

// =========================
// SIMPLE MY WORKOUTS MANAGER
// =========================

object MyWorkoutManager {
    private val savedWorkouts = mutableListOf<Workout>()

    fun saveWorkout(workout: Workout) {
        savedWorkouts.removeAll { it.id == workout.id }
        savedWorkouts.add(workout)
    }

    fun getMyWorkouts(): List<Workout> {
        return savedWorkouts
    }

    fun replaceWorkouts(workouts: List<Workout>) {
        savedWorkouts.clear()
        savedWorkouts.addAll(workouts)
    }

    fun getWorkoutById(workoutId: Int): Workout? {
        return savedWorkouts.firstOrNull { it.id == workoutId }
    }

    fun removeWorkout(workoutId: Int) {
        savedWorkouts.removeAll { it.id == workoutId }
    }
}

// =========================
// WORKOUT DETAILS REPOSITORY
// =========================

object WorkoutDetailsRepository {

    val workoutDetails = mapOf(

        // =========================
        // ABS - BEGINNER
        // =========================
        "Abs Starter" to WorkoutDetailData(
            title = "Abs Starter",
            level = "Beginner",
            duration = "12 min",
            category = "Abs",
            exerciseCount = 4,
            description = "A simple beginner ab routine focused on learning proper core activation and breathing.",
            goal = "Core activation and basic endurance",
            calories = "70 - 100 kcal",
            rest = "30 sec between exercises",
            equipment = listOf("Yoga Mat"),
            instructions = "Warm up for 3 minutes. Keep your lower back supported. Move slowly and focus on control.",
            expense = "No extra expense",
            exercises = mutableListOf(
                Exercise(1, "Crunches", "3 x 12 reps", "Lift shoulders slowly using your core."),
                Exercise(2, "Plank", "3 x 20 sec", "Keep body straight and core tight."),
                Exercise(3, "Leg Raises", "3 x 10 reps", "Lower legs slowly without arching back."),
                Exercise(4, "Dead Bug", "3 x 10 reps", "Alternate arm and leg with control.")
            )
        ),

        "Core Basics" to WorkoutDetailData(
            title = "Core Basics",
            level = "Beginner",
            duration = "15 min",
            category = "Abs",
            exerciseCount = 5,
            description = "A balanced core session for beginners to improve stability and posture.",
            goal = "Core stability and posture",
            calories = "85 - 115 kcal",
            rest = "30 sec between exercises",
            equipment = listOf("Yoga Mat"),
            instructions = "Maintain steady breathing and keep movements slow. Rest if form breaks.",
            expense = "No extra expense",
            exercises = mutableListOf(
                Exercise(1, "Forearm Plank", "3 x 25 sec", "Press forearms into mat."),
                Exercise(2, "Heel Taps", "3 x 16 reps", "Keep lower back close to mat."),
                Exercise(3, "Knee Tucks", "3 x 12 reps", "Bring knees in slowly."),
                Exercise(4, "Bird Dog", "3 x 10 reps", "Reach long without twisting."),
                Exercise(5, "Crunch Hold", "3 x 15 sec", "Hold tension at the top.")
            )
        ),

        "Flat Belly Flow" to WorkoutDetailData(
            title = "Flat Belly Flow",
            level = "Beginner",
            duration = "18 min",
            category = "Abs",
            exerciseCount = 6,
            description = "A light-flow abdominal workout aimed at improving endurance and toning.",
            goal = "Ab endurance and toning",
            calories = "100 - 135 kcal",
            rest = "30 sec between exercises",
            equipment = listOf("Yoga Mat"),
            instructions = "Move continuously with good rhythm. Focus on gentle but consistent contraction.",
            expense = "No extra expense",
            exercises = mutableListOf(
                Exercise(1, "Toe Reaches", "3 x 15 reps", "Reach toward your toes."),
                Exercise(2, "Bicycle Crunch", "3 x 16 reps", "Alternate sides evenly."),
                Exercise(3, "Plank Shoulder Tap", "3 x 12 reps", "Minimize hip movement."),
                Exercise(4, "Reverse Crunch", "3 x 12 reps", "Lift hips slightly."),
                Exercise(5, "Flutter Kicks", "3 x 20 sec", "Keep legs low and tight."),
                Exercise(6, "Hollow Hold", "3 x 15 sec", "Keep back pressed into mat.")
            )
        ),

        // =========================
        // ABS - INTERMEDIATE
        // =========================
        "Core Burner" to WorkoutDetailData(
            title = "Core Burner",
            level = "Intermediate",
            duration = "18 min",
            category = "Abs",
            exerciseCount = 5,
            description = "An intermediate ab circuit that increases time under tension for deeper core fatigue.",
            goal = "Core endurance and burn",
            calories = "100 - 140 kcal",
            rest = "25 sec between exercises",
            equipment = listOf("Yoga Mat"),
            instructions = "Minimize rest and keep your abs braced throughout each movement.",
            expense = "No extra expense",
            exercises = mutableListOf(
                Exercise(1, "Crunch Pulse", "3 x 20 reps", "Small pulses at top position."),
                Exercise(2, "Plank Reach", "3 x 12 reps", "Reach one arm forward."),
                Exercise(3, "Leg Raise Hold", "3 x 10 reps", "Pause at the top."),
                Exercise(4, "Russian Twist", "3 x 20 reps", "Rotate from torso."),
                Exercise(5, "Mountain Climbers", "3 x 30 sec", "Drive knees fast but controlled.")
            )
        ),

        "Ab Sculpt" to WorkoutDetailData(
            title = "Ab Sculpt",
            level = "Intermediate",
            duration = "20 min",
            category = "Abs",
            exerciseCount = 6,
            description = "A sculpting routine targeting upper abs, lower abs, and obliques.",
            goal = "Ab definition",
            calories = "110 - 145 kcal",
            rest = "25 sec between exercises",
            equipment = listOf("Yoga Mat", "Light Dumbbell"),
            instructions = "Focus on squeezing your abs at the top of every rep.",
            expense = "Optional light dumbbell",
            exercises = mutableListOf(
                Exercise(1, "Weighted Crunch", "3 x 15 reps", "Hold dumbbell at chest."),
                Exercise(2, "V-Ups", "3 x 12 reps", "Lift legs and torso together."),
                Exercise(3, "Side Plank", "3 x 20 sec each", "Keep hips high."),
                Exercise(4, "Bicycle Crunch", "3 x 20 reps", "Control each twist."),
                Exercise(5, "Reverse Crunch", "3 x 15 reps", "Lift from lower abs."),
                Exercise(6, "Plank Hold", "3 x 30 sec", "Brace hard.")
            )
        ),

        "Midsection Power" to WorkoutDetailData(
            title = "Midsection Power",
            level = "Intermediate",
            duration = "24 min",
            category = "Abs",
            exerciseCount = 7,
            description = "A stronger core workout combining stability, twisting, and lower-ab work.",
            goal = "Powerful core control",
            calories = "130 - 170 kcal",
            rest = "25 sec between exercises",
            equipment = listOf("Yoga Mat"),
            instructions = "Stay controlled during twisting movements and avoid pulling your neck.",
            expense = "No extra expense",
            exercises = mutableListOf(
                Exercise(1, "Hollow Rock", "3 x 15 reps", "Stay tight through the core."),
                Exercise(2, "Toe Touches", "3 x 16 reps", "Reach up with control."),
                Exercise(3, "Side Crunch", "3 x 14 reps each", "Lift from the side waist."),
                Exercise(4, "Plank Knee Drive", "3 x 16 reps", "Bring knee under chest."),
                Exercise(5, "Scissor Kicks", "3 x 20 sec", "Keep legs extended."),
                Exercise(6, "Russian Twist", "3 x 24 reps", "Twist through midsection."),
                Exercise(7, "Forearm Plank", "3 x 35 sec", "Keep neutral spine.")
            )
        ),

        // =========================
        // ABS - ADVANCED
        // =========================
        "Six Pack Pro" to WorkoutDetailData(
            title = "Six Pack Pro",
            level = "Advanced",
            duration = "26 min",
            category = "Abs",
            exerciseCount = 7,
            description = "An intense advanced workout built for full-core strength and visible definition.",
            goal = "Six-pack definition",
            calories = "140 - 180 kcal",
            rest = "20 sec between exercises",
            equipment = listOf("Yoga Mat"),
            instructions = "Push through the burn while keeping excellent form. Do not rush.",
            expense = "No extra expense",
            exercises = mutableListOf(
                Exercise(1, "V-Ups", "4 x 12 reps", "Stay explosive but controlled."),
                Exercise(2, "Hollow Hold", "4 x 20 sec", "Flatten lower back."),
                Exercise(3, "Plank to Pike", "4 x 12 reps", "Lift hips high."),
                Exercise(4, "Bicycle Crunch", "4 x 24 reps", "Strong twist each side."),
                Exercise(5, "Leg Raise Pulse", "4 x 14 reps", "Pulse at the top."),
                Exercise(6, "Side Plank Reach", "3 x 12 reps each", "Rotate under body."),
                Exercise(7, "Mountain Climbers", "3 x 35 sec", "Keep pace high.")
            )
        ),

        "Core Extreme" to WorkoutDetailData(
            title = "Core Extreme",
            level = "Advanced",
            duration = "30 min",
            category = "Abs",
            exerciseCount = 8,
            description = "A long, intense core session for athletes who want endurance and strength.",
            goal = "Extreme core endurance",
            calories = "160 - 210 kcal",
            rest = "20 sec between exercises",
            equipment = listOf("Yoga Mat", "Medicine Ball"),
            instructions = "Maintain full tension and reduce rest. Use the medicine ball only if form stays clean.",
            expense = "Optional medicine ball",
            exercises = mutableListOf(
                Exercise(1, "Medicine Ball Crunch", "4 x 15 reps", "Hold weight secure."),
                Exercise(2, "V-Ups", "4 x 14 reps", "Lift with power."),
                Exercise(3, "Plank Walkout", "4 x 10 reps", "Walk hands out slowly."),
                Exercise(4, "Russian Twist", "4 x 24 reps", "Keep feet raised if possible."),
                Exercise(5, "Flutter Kicks", "4 x 25 sec", "Stay low."),
                Exercise(6, "Leg Raise Hold", "4 x 12 reps", "Pause each rep."),
                Exercise(7, "Side Plank", "3 x 25 sec each", "Keep hips stacked."),
                Exercise(8, "Burpee Tuck", "3 x 10 reps", "Finish strong.")
            )
        ),

        "Elite Abs Challenge" to WorkoutDetailData(
            title = "Elite Abs Challenge",
            level = "Advanced",
            duration = "35 min",
            category = "Abs",
            exerciseCount = 9,
            description = "A full advanced ab challenge with high volume and intense core tension.",
            goal = "Elite abs conditioning",
            calories = "185 - 235 kcal",
            rest = "15 - 20 sec between exercises",
            equipment = listOf("Yoga Mat", "Medicine Ball"),
            instructions = "Treat this as a challenge workout. Focus on clean reps before speed.",
            expense = "Optional medicine ball",
            exercises = mutableListOf(
                Exercise(1, "Weighted Sit-Up", "4 x 15 reps", "Lift through the core."),
                Exercise(2, "Toe Reach Crunch", "4 x 18 reps", "Reach high."),
                Exercise(3, "Plank Jacks", "4 x 20 reps", "Keep shoulders stable."),
                Exercise(4, "Hollow Rock", "4 x 18 reps", "Stay rounded."),
                Exercise(5, "Oblique Twist", "4 x 20 reps each", "Turn through torso."),
                Exercise(6, "Leg Raises", "4 x 15 reps", "Lower with control."),
                Exercise(7, "Mountain Climbers", "4 x 35 sec", "Fast pace."),
                Exercise(8, "Side Plank Dips", "3 x 15 reps each", "Dip hips gently."),
                Exercise(9, "Plank Hold", "1 x 60 sec", "Finish strong.")
            )
        ),

        // =========================
        // CHEST
        // =========================
        "Chest Basic" to chestDetail("Chest Basic", "Beginner", "14 min", 4, "Basic chest activation for beginners."),
        "Push Start" to chestDetail("Push Start", "Beginner", "16 min", 5, "A starter push workout for chest strength."),
        "Chest Starter" to chestDetail("Chest Starter", "Beginner", "18 min", 6, "Build confidence with beginner chest work."),
        "Chest Builder" to chestDetail("Chest Builder", "Intermediate", "22 min", 5, "Build upper body pressing strength."),
        "Power Chest" to chestDetail("Power Chest", "Intermediate", "28 min", 6, "A stronger chest routine for power and volume."),
        "Push Strength" to chestDetail("Push Strength", "Intermediate", "30 min", 7, "Focused push training for chest development."),
        "Chest Power Max" to chestDetail("Chest Power Max", "Advanced", "32 min", 7, "High-intensity chest power session."),
        "Upper Chest Blast" to chestDetail("Upper Chest Blast", "Advanced", "36 min", 8, "Targets upper chest with harder pressing work."),
        "Elite Push Day" to chestDetail("Elite Push Day", "Advanced", "40 min", 9, "Elite push session for chest and upper-body dominance."),

        // =========================
        // SHOULDERS
        // =========================
        "Shoulder Easy" to shoulderDetail("Shoulder Easy", "Beginner", "12 min", 4, "Easy shoulder activation for first-time users."),
        "Shoulder Start" to shoulderDetail("Shoulder Start", "Beginner", "15 min", 5, "Starter shoulder workout for mobility and strength."),
        "Light Shoulder Flow" to shoulderDetail("Light Shoulder Flow", "Beginner", "18 min", 6, "Light-flow shoulder routine with posture focus."),
        "Shoulder Sculpt" to shoulderDetail("Shoulder Sculpt", "Intermediate", "25 min", 5, "Improve definition and control in all shoulder heads."),
        "Shoulder Build" to shoulderDetail("Shoulder Build", "Intermediate", "22 min", 6, "Progressive shoulder strength workout."),
        "Upper Body Balance" to shoulderDetail("Upper Body Balance", "Intermediate", "26 min", 7, "Balanced upper-body support with shoulder focus."),
        "Shoulder Max" to shoulderDetail("Shoulder Max", "Advanced", "30 min", 7, "High-load shoulder workout for strength and stability."),
        "Delts Destroyer" to shoulderDetail("Delts Destroyer", "Advanced", "34 min", 8, "Advanced delt-focused challenge."),
        "Elite Shoulder Power" to shoulderDetail("Elite Shoulder Power", "Advanced", "38 min", 9, "Elite pressing and raising sequence for powerful shoulders."),

        // =========================
        // BACK
        // =========================
        "Back Starter" to backDetail("Back Starter", "Beginner", "13 min", 4, "Beginner back training to improve posture and support."),
        "Posture Fix" to backDetail("Posture Fix", "Beginner", "16 min", 5, "Back routine focused on posture correction."),
        "Back Basics" to backDetail("Back Basics", "Beginner", "18 min", 6, "Simple pulling and back activation."),
        "Back Strength" to backDetail("Back Strength", "Intermediate", "30 min", 4, "Build stronger lats and middle back."),
        "Back Builder" to backDetail("Back Builder", "Intermediate", "24 min", 6, "Balanced back workout for strength and muscle growth."),
        "Pull Power" to backDetail("Pull Power", "Intermediate", "28 min", 7, "Pull-focused workout for back power."),
        "Back Beast" to backDetail("Back Beast", "Advanced", "32 min", 7, "Advanced back challenge with heavier pulling."),
        "Elite Pull Day" to backDetail("Elite Pull Day", "Advanced", "36 min", 8, "Elite-level pull day session."),
        "Back Strength Max" to backDetail("Back Strength Max", "Advanced", "40 min", 9, "Maximum back strength and endurance."),

        // =========================
        // ARMS
        // =========================
        "Arm Start" to armDetail("Arm Start", "Beginner", "12 min", 4, "Beginner arm routine for biceps and triceps activation."),
        "Biceps Basics" to armDetail("Biceps Basics", "Beginner", "15 min", 5, "Basic curl-focused arm workout."),
        "Toned Arms" to armDetail("Toned Arms", "Beginner", "18 min", 6, "Light toning session for slimmer, stronger arms."),
        "Arm Blast" to armDetail("Arm Blast", "Intermediate", "24 min", 6, "Mid-level arm training for size and burn."),
        "Arm Builder" to armDetail("Arm Builder", "Intermediate", "26 min", 7, "Biceps and triceps growth session."),
        "Biceps and Triceps" to armDetail("Biceps and Triceps", "Intermediate", "28 min", 8, "Balanced direct arm workout."),
        "Arm Power Max" to armDetail("Arm Power Max", "Advanced", "32 min", 7, "Heavy arm workout for strength."),
        "Elite Arms" to armDetail("Elite Arms", "Advanced", "35 min", 8, "Elite arm hypertrophy and pump."),
        "Heavy Arm Challenge" to armDetail("Heavy Arm Challenge", "Advanced", "38 min", 9, "High-volume advanced arm challenge."),

        // =========================
        // LEGS
        // =========================
        "Leg Starter" to legDetail("Leg Starter", "Beginner", "21 min", 5, "Starter lower-body routine for strength and balance."),
        "Leg Start" to legDetail("Leg Start", "Beginner", "14 min", 4, "Simple leg training for new users."),
        "Lower Body Basics" to legDetail("Lower Body Basics", "Beginner", "18 min", 6, "Beginner lower-body fundamentals."),
        "Leg Builder" to legDetail("Leg Builder", "Intermediate", "24 min", 6, "Progressive leg workout for size and strength."),
        "Leg Strength" to legDetail("Leg Strength", "Intermediate", "26 min", 7, "Stronger lower-body session with power moves."),
        "Lower Body Burn" to legDetail("Lower Body Burn", "Intermediate", "30 min", 8, "Leg conditioning and endurance workout."),
        "Leg Power" to legDetail("Leg Power", "Advanced", "30 min", 4, "Explosive lower-body training."),
        "Leg Destroyer" to legDetail("Leg Destroyer", "Advanced", "34 min", 8, "Heavy advanced leg day session."),
        "Elite Leg Day" to legDetail("Elite Leg Day", "Advanced", "40 min", 9, "Elite-level lower-body workout for strength and volume.")
    )

    private fun chestDetail(
        title: String,
        level: String,
        duration: String,
        count: Int,
        description: String
    ) = WorkoutDetailData(
        title = title,
        level = level,
        duration = duration,
        category = "Chest",
        exerciseCount = count,
        description = description,
        goal = when (level) {
            "Beginner" -> "Chest activation and pressing confidence"
            "Intermediate" -> "Chest strength and pressing power"
            else -> "Chest power and upper-body dominance"
        },
        calories = caloriesFromDuration(duration),
        rest = if (level == "Advanced") "30 sec between exercises" else "40 sec between exercises",
        equipment = listOf("Dumbbells", "Bench"),
        instructions = when (level) {
            "Beginner" -> "Keep shoulder blades stable and use a slow lowering phase."
            "Intermediate" -> "Control each press and keep elbows at a safe angle."
            else -> "Use strong pressing form and maintain tension throughout each set."
        },
        expense = "Optional gym bench or dumbbells",
        exercises = mutableListOf(
            Exercise(1, "Push-Ups", "3 x 12 reps", "Keep body aligned."),
            Exercise(2, "Bench Press", "3 x 10 reps", "Lower weight with control."),
            Exercise(3, "Chest Fly", "3 x 12 reps", "Open arms wide but safe."),
            Exercise(4, "Incline Press", "3 x 10 reps", "Target upper chest."),
            Exercise(5, "Push-Up Hold", "3 x 20 sec", "Hold halfway position."),
            Exercise(6, "Decline Push-Up", "3 x 10 reps", "Shift more load to chest."),
            Exercise(7, "Dumbbell Press", "3 x 12 reps", "Drive evenly through both arms."),
            Exercise(8, "Chest Pulse", "3 x 15 reps", "Short controlled range."),
            Exercise(9, "Burnout Push-Up", "1 x max reps", "Finish the session strong.")
        ).take(count).toMutableList()
    )

    private fun shoulderDetail(
        title: String,
        level: String,
        duration: String,
        count: Int,
        description: String
    ) = WorkoutDetailData(
        title = title,
        level = level,
        duration = duration,
        category = "Shoulders",
        exerciseCount = count,
        description = description,
        goal = when (level) {
            "Beginner" -> "Shoulder mobility and stability"
            "Intermediate" -> "Shoulder strength, shape, and control"
            else -> "Powerful delts and pressing endurance"
        },
        calories = caloriesFromDuration(duration),
        rest = if (level == "Advanced") "25 sec between exercises" else "35 sec between exercises",
        equipment = listOf("Dumbbells", "Resistance Bands"),
        instructions = "Lift with control and avoid shrugging shoulders toward your ears.",
        expense = "Optional dumbbells or resistance bands",
        exercises = mutableListOf(
            Exercise(1, "Shoulder Press", "3 x 10 reps", "Press upward with control."),
            Exercise(2, "Lateral Raise", "3 x 12 reps", "Raise arms just above shoulder height."),
            Exercise(3, "Front Raise", "3 x 10 reps", "Avoid swinging."),
            Exercise(4, "Arnold Press", "3 x 8 reps", "Rotate palms as you press."),
            Exercise(5, "Reverse Fly", "3 x 12 reps", "Squeeze shoulder blades."),
            Exercise(6, "Band Pull Apart", "3 x 15 reps", "Keep chest lifted."),
            Exercise(7, "Upright Row", "3 x 10 reps", "Lift elbows high."),
            Exercise(8, "Shoulder Hold", "3 x 20 sec", "Hold lateral raise position."),
            Exercise(9, "Press Burnout", "1 x max reps", "Finish with controlled speed.")
        ).take(count).toMutableList()
    )

    private fun backDetail(
        title: String,
        level: String,
        duration: String,
        count: Int,
        description: String
    ) = WorkoutDetailData(
        title = title,
        level = level,
        duration = duration,
        category = "Back",
        exerciseCount = count,
        description = description,
        goal = when (level) {
            "Beginner" -> "Posture improvement and back activation"
            "Intermediate" -> "Back strength and pulling control"
            else -> "Strong lats, traps, and endurance"
        },
        calories = caloriesFromDuration(duration),
        rest = if (level == "Advanced") "30 sec between exercises" else "40 sec between exercises",
        equipment = listOf("Resistance Bands", "Pull-up Bar"),
        instructions = "Focus on pulling through your elbows and squeezing your back muscles.",
        expense = "Optional pull-up bar",
        exercises = mutableListOf(
            Exercise(1, "Band Rows", "3 x 12 reps", "Pull elbows backward."),
            Exercise(2, "Superman Hold", "3 x 20 sec", "Lift chest and legs."),
            Exercise(3, "Lat Pull", "3 x 12 reps", "Control the return phase."),
            Exercise(4, "Bent Over Row", "3 x 10 reps", "Keep back neutral."),
            Exercise(5, "Face Pull", "3 x 12 reps", "Pull toward forehead."),
            Exercise(6, "Reverse Snow Angel", "3 x 12 reps", "Move arms with control."),
            Exercise(7, "Pull-Up Negative", "3 x 6 reps", "Lower slowly."),
            Exercise(8, "Back Extension", "3 x 15 reps", "Lift from upper back."),
            Exercise(9, "Isometric Row Hold", "3 x 20 sec", "Hold squeeze at end range.")
        ).take(count).toMutableList()
    )

    private fun armDetail(
        title: String,
        level: String,
        duration: String,
        count: Int,
        description: String
    ) = WorkoutDetailData(
        title = title,
        level = level,
        duration = duration,
        category = "Arms",
        exerciseCount = count,
        description = description,
        goal = when (level) {
            "Beginner" -> "Biceps and triceps activation"
            "Intermediate" -> "Arm strength and visible definition"
            else -> "Heavy arm strength and high-volume pump"
        },
        calories = caloriesFromDuration(duration),
        rest = if (level == "Advanced") "25 sec between exercises" else "35 sec between exercises",
        equipment = listOf("Dumbbells"),
        instructions = "Use slow lowering tempo and keep elbows stable.",
        expense = "Optional dumbbells",
        exercises = mutableListOf(
            Exercise(1, "Bicep Curl", "3 x 12 reps", "Keep elbows close."),
            Exercise(2, "Hammer Curl", "3 x 12 reps", "Use neutral grip."),
            Exercise(3, "Tricep Extension", "3 x 10 reps", "Extend fully overhead."),
            Exercise(4, "Chair Dips", "3 x 12 reps", "Lower with control."),
            Exercise(5, "Concentration Curl", "3 x 10 reps", "Squeeze at top."),
            Exercise(6, "Kickback", "3 x 12 reps", "Lock out elbow fully."),
            Exercise(7, "Close Grip Push-Up", "3 x 10 reps", "Keep elbows tucked."),
            Exercise(8, "Curl Hold", "3 x 20 sec", "Hold halfway."),
            Exercise(9, "Burnout Set", "1 x max reps", "Use perfect form.")
        ).take(count).toMutableList()
    )

    private fun legDetail(
        title: String,
        level: String,
        duration: String,
        count: Int,
        description: String
    ) = WorkoutDetailData(
        title = title,
        level = level,
        duration = duration,
        category = "Legs",
        exerciseCount = count,
        description = description,
        goal = when (level) {
            "Beginner" -> "Lower-body control and balance"
            "Intermediate" -> "Lower-body strength and muscle endurance"
            else -> "Explosive lower-body power and volume"
        },
        calories = caloriesFromDuration(duration),
        rest = if (level == "Advanced") "30 sec between exercises" else "40 sec between exercises",
        equipment = listOf("Dumbbells", "Barbell"),
        instructions = "Drive through your heels and maintain strong posture during every rep.",
        expense = "Optional gym equipment",
        exercises = mutableListOf(
            Exercise(1, "Squats", "3 x 12 reps", "Keep chest up."),
            Exercise(2, "Lunges", "3 x 10 each leg", "Step evenly."),
            Exercise(3, "Romanian Deadlift", "3 x 10 reps", "Hinge at hips."),
            Exercise(4, "Glute Bridge", "3 x 15 reps", "Squeeze at top."),
            Exercise(5, "Calf Raises", "3 x 18 reps", "Use full range."),
            Exercise(6, "Step-Ups", "3 x 12 reps", "Drive through front foot."),
            Exercise(7, "Sumo Squat", "3 x 12 reps", "Keep knees aligned."),
            Exercise(8, "Wall Sit", "3 x 30 sec", "Keep back flat."),
            Exercise(9, "Jump Squat", "3 x 10 reps", "Land softly.")
        ).take(count).toMutableList()
    )

    private fun caloriesFromDuration(duration: String): String {
        return when {
            duration.contains("12") -> "70 - 100 kcal"
            duration.contains("13") -> "75 - 105 kcal"
            duration.contains("14") -> "80 - 110 kcal"
            duration.contains("15") -> "85 - 115 kcal"
            duration.contains("16") -> "90 - 120 kcal"
            duration.contains("18") -> "100 - 135 kcal"
            duration.contains("20") -> "110 - 145 kcal"
            duration.contains("21") -> "115 - 150 kcal"
            duration.contains("22") -> "120 - 155 kcal"
            duration.contains("24") -> "130 - 170 kcal"
            duration.contains("25") -> "135 - 175 kcal"
            duration.contains("26") -> "140 - 180 kcal"
            duration.contains("28") -> "150 - 190 kcal"
            duration.contains("30") -> "160 - 210 kcal"
            duration.contains("32") -> "170 - 220 kcal"
            duration.contains("34") -> "180 - 230 kcal"
            duration.contains("35") -> "185 - 235 kcal"
            duration.contains("36") -> "190 - 245 kcal"
            duration.contains("38") -> "200 - 255 kcal"
            duration.contains("40") -> "210 - 270 kcal"
            else -> "100 - 150 kcal"
        }
    }
}

// =========================
// EXERCISE ADAPTER
// =========================

class ExerciseAdapter(
    private val exercises: MutableList<Exercise>,
    private val showCompletionCheckbox: Boolean,
    private val isCustomWorkout: Boolean,
    private val onCheckedChanged: ((Exercise, Boolean) -> Unit)? = null,
    private val onEditClick: (Exercise) -> Unit,
    private val onDeleteClick: (Exercise) -> Unit
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    inner class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbDone: CheckBox = itemView.findViewById(R.id.cbDone)
        val tvName: TextView = itemView.findViewById(R.id.tvExerciseName)
        val tvMeta: TextView = itemView.findViewById(R.id.tvExerciseMeta)
        val tvInstruction: TextView = itemView.findViewById(R.id.tvExerciseInstruction)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEditExercise)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDeleteExercise)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val item = exercises[position]

        holder.tvName.text = item.name
        holder.tvMeta.text = item.meta
        holder.tvInstruction.text = item.instruction

        holder.cbDone.setOnCheckedChangeListener(null)
        holder.cbDone.isChecked = item.isDone
        holder.cbDone.visibility = if (showCompletionCheckbox) View.VISIBLE else View.GONE

        if (showCompletionCheckbox) {
            holder.cbDone.setOnCheckedChangeListener { _, isChecked ->
                item.isDone = isChecked
                onCheckedChanged?.invoke(item, isChecked)
            }
        }

        if (isCustomWorkout) {
            holder.btnEdit.visibility = View.VISIBLE
            holder.btnDelete.visibility = View.VISIBLE
        } else {
            holder.btnEdit.visibility = View.GONE
            holder.btnDelete.visibility = View.GONE
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(item)
        }

        holder.btnDelete.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                onDeleteClick(item)
                exercises.removeAt(currentPosition)
                notifyItemRemoved(currentPosition)
            }
        }
    }

    override fun getItemCount(): Int = exercises.size
}

// =========================
// WORKOUT DETAILS ACTIVITY
// =========================

class WorkoutDetailsActivity : AppCompatActivity() {

    private lateinit var workout: Workout
    private lateinit var exerciseAdapter: ExerciseAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToLandingIfSignedOut()) return

        setContentView(R.layout.activity_workout_details)

        val root = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            view.setPadding(0, topInset, 0, 0)
            insets
        }

        workout = getWorkoutFromIntent()

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val imgWorkout = findViewById<ImageView>(R.id.imgWorkout)
        val tvWorkoutTitle = findViewById<TextView>(R.id.tvWorkoutTitle)
        val tvWorkoutMeta = findViewById<TextView>(R.id.tvWorkoutMeta)
        val tvWorkoutSource = findViewById<TextView>(R.id.tvWorkoutSource)

        val tvDescription = findViewById<TextView>(R.id.tvDescription)
        val tvGoal = findViewById<TextView>(R.id.tvGoal)
        val tvCalories = findViewById<TextView>(R.id.tvCalories)
        val tvRest = findViewById<TextView>(R.id.tvRest)
        val tvEquipmentList = findViewById<TextView>(R.id.tvEquipmentList)
        val tvInstructions = findViewById<TextView>(R.id.tvInstructions)
        val tvExpense = findViewById<TextView>(R.id.tvExpense)

        val btnEditWorkout = findViewById<ImageView>(R.id.btnEditWorkout)
        val btnDeleteWorkout = findViewById<ImageView>(R.id.btnDeleteWorkout)

        val btnAddThisWeek = findViewById<MaterialButton>(R.id.btnAddThisWeek)
        val btnStartWorkoutSession = findViewById<MaterialButton>(R.id.btnStartWorkoutSession)
        val btnPickReminderTime = findViewById<View>(R.id.btnPickReminderTime)
        val txtReminderTimeValue = findViewById<TextView>(R.id.txtReminderTimeValue)
        val chipMonday = findViewById<TextView>(R.id.chipMonday)
        val chipTuesday = findViewById<TextView>(R.id.chipTuesday)
        val chipWednesday = findViewById<TextView>(R.id.chipWednesday)
        val chipThursday = findViewById<TextView>(R.id.chipThursday)
        val chipFriday = findViewById<TextView>(R.id.chipFriday)
        val chipSaturday = findViewById<TextView>(R.id.chipSaturday)
        val chipSunday = findViewById<TextView>(R.id.chipSunday)

        val cbRepeatWeekly = findViewById<CheckBox>(R.id.cbRepeatWeekly)

        val rvExercises = findViewById<RecyclerView>(R.id.rvExercises)
        val dayChips = linkedMapOf(
            "Monday" to chipMonday,
            "Tuesday" to chipTuesday,
            "Wednesday" to chipWednesday,
            "Thursday" to chipThursday,
            "Friday" to chipFriday,
            "Saturday" to chipSaturday,
            "Sunday" to chipSunday
        )
        var selectedDay = SimpleDateFormat("EEEE", Locale.ENGLISH).format(Calendar.getInstance().time)
        var selectedReminderTime = ""
        val todayOrder = dayOrder(selectedDay)

        btnBack.setOnClickListener { closeScreen() }
        btnStartWorkoutSession.setOnClickListener {
            openScreen(
                Intent(this, WorkoutSessionActivity::class.java).apply {
                    putExtra(
                        WorkoutSessionActivity.EXTRA_WORKOUT_JSON,
                        WorkoutJsonMapper.workoutToJson(workout).toString()
                    )
                }
            )
        }

        val imageRes = intent.getIntExtra("imageRes", R.drawable.abs_workout_new)
        if (!workout.imageUri.isNullOrEmpty()) {
            imgWorkout.setImageURI(Uri.parse(workout.imageUri))
        } else {
            imgWorkout.setImageResource(imageRes)
        }

        tvWorkoutTitle.text = workout.title
        tvWorkoutMeta.text =
            "${workout.level} • ${workout.duration} • ${workout.category} • ${workout.exerciseCount} exercises"
        tvWorkoutSource.text = getString(
            if (workout.isCustom) R.string.workout_source_custom else R.string.workout_source_app
        )

        tvDescription.text = workout.description
        tvGoal.text = getString(R.string.workout_detail_goal_format, workout.goal)
        tvCalories.text = getString(R.string.workout_detail_calories_format, workout.calories)
        tvRest.text = getString(R.string.workout_detail_rest_format, workout.rest)
        tvEquipmentList.text = workout.equipment.joinToString(", ")
        tvInstructions.text = workout.instructions
        tvExpense.text = workout.expense

        if (workout.isCustom) {
            btnEditWorkout.visibility = View.VISIBLE
            btnDeleteWorkout.visibility = View.VISIBLE
        } else {
            btnEditWorkout.visibility = View.GONE
            btnDeleteWorkout.visibility = View.GONE
        }

        fun styleDayChip(view: TextView, isSelected: Boolean, isDisabled: Boolean) {
            if (isDisabled) {
                view.setBackgroundResource(R.drawable.bg_my_calendar_disabled)
                view.setTextColor(0xFFA2A8B6.toInt())
                view.alpha = 0.7f
            } else if (isSelected) {
                view.setBackgroundResource(R.drawable.bg_my_calendar_day_selected)
                view.setTextColor(0xFFFFFFFF.toInt())
                view.alpha = 1.0f
            } else {
                view.setBackgroundResource(R.drawable.bg_my_calendar_today)
                view.setTextColor(0xFF161A22.toInt())
                view.alpha = 1.0f
            }
        }

        fun updateDaySelection() {
            dayChips.forEach { (day, chip) ->
                val isDisabled = dayOrder(day) < todayOrder
                styleDayChip(chip, day == selectedDay, isDisabled)
            }
        }

        dayChips.forEach { (day, chip) ->
            chip.setOnClickListener {
                if (dayOrder(day) < todayOrder) {
                    showTopBanner(getString(R.string.workout_detail_error_past_day))
                    return@setOnClickListener
                }
                selectedDay = day
                updateDaySelection()
            }
        }
        updateDaySelection()

        btnPickReminderTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    val timeCalendar = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, hourOfDay)
                        set(Calendar.MINUTE, minute)
                    }
                    selectedReminderTime = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(timeCalendar.time)
                    txtReminderTimeValue.text = selectedReminderTime
                    txtReminderTimeValue.setTextColor(0xFF161A22.toInt())
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()
        }

        exerciseAdapter = ExerciseAdapter(
            exercises = workout.exercises,
            showCompletionCheckbox = false,
            isCustomWorkout = workout.isCustom,
            onEditClick = { exercise ->
                showTopBanner(getString(R.string.workout_detail_edit_exercise_placeholder, exercise.name))
            },
            onDeleteClick = { exercise ->
                showTopBanner(getString(R.string.workout_detail_delete_exercise_placeholder, exercise.name))
            }
        )

        rvExercises.layoutManager = LinearLayoutManager(this)
        rvExercises.adapter = exerciseAdapter

        btnAddThisWeek.setOnClickListener {
            if (dayOrder(selectedDay) < todayOrder) {
                showTopBanner(getString(R.string.workout_detail_error_past_day))
                return@setOnClickListener
            }
            if (selectedReminderTime.isNotBlank() && isPastTimeForToday(selectedDay, selectedReminderTime)) {
                showTopBanner(getString(R.string.workout_detail_error_past_time))
                return@setOnClickListener
            }
            addWorkoutToPlan(
                selectedDay = selectedDay,
                reminderTime = selectedReminderTime,
                repeatWeekly = cbRepeatWeekly.isChecked,
                contactName = "",
                openMyWorkouts = true
            )
        }

        btnEditWorkout.setOnClickListener {
            val intent = Intent(this, CreateWorkoutActivity::class.java).apply {
                putExtra("edit_workout_id", workout.id)
            }
            openScreen(intent)
        }

        btnDeleteWorkout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.workout_detail_delete_workout)
                .setMessage(R.string.workout_detail_delete_workout_message)
                .setPositiveButton(R.string.workout_detail_delete_action) { _, _ ->
                    deleteCustomWorkout()
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        intent.getStringExtra("success_message")?.let { successMessage ->
            showInAppMessage(successMessage)
            intent.removeExtra("success_message")
        }

    }

    private fun showInAppMessage(message: String) {
        showTopBanner(message, durationMs = 3200L)
    }

    private fun currentDayName(): String {
        return SimpleDateFormat("EEEE", Locale.ENGLISH).format(Calendar.getInstance().time)
    }

    private fun dayOrder(day: String): Int {
        return when (day) {
            "Monday" -> 1
            "Tuesday" -> 2
            "Wednesday" -> 3
            "Thursday" -> 4
            "Friday" -> 5
            "Saturday" -> 6
            "Sunday" -> 7
            else -> 0
        }
    }

    private fun isPastTimeForToday(day: String, timeText: String): Boolean {
        if (day != currentDayName()) return false
        return try {
            val parsedDate = SimpleDateFormat("h:mm a", Locale.ENGLISH).parse(timeText) ?: return false
            val now = Calendar.getInstance()
            val selectedCalendar = Calendar.getInstance().apply {
                time = parsedDate
                set(Calendar.YEAR, now.get(Calendar.YEAR))
                set(Calendar.DAY_OF_YEAR, now.get(Calendar.DAY_OF_YEAR))
            }
            selectedCalendar.before(now)
        } catch (_: Exception) {
            false
        }
    }

    private fun addWorkoutToPlan(
        selectedDay: String,
        reminderTime: String,
        repeatWeekly: Boolean,
        contactName: String,
        openMyWorkouts: Boolean
    ) {
        val userId = LocalAccountRepository.currentUserId()
        if (userId.isNullOrBlank()) {
            showTopBanner(getString(R.string.create_workout_error_sign_in))
            return
        }

        val plannedWorkout = PlannedWorkout(
            planId = "${workout.id}_${selectedDay}_${System.currentTimeMillis()}",
            scheduledDay = selectedDay,
            scheduledDate = resolveScheduledDate(selectedDay),
            reminderTime = reminderTime,
            repeatWeekly = repeatWeekly,
            contactName = contactName,
            workout = workout.copy(
                exercises = workout.exercises.map { it.copy() }.toMutableList()
            )
        )

        PlannedWorkoutRepository.savePlannedWorkout(
            userId = userId,
            plannedWorkout = plannedWorkout,
            onSuccess = {
                PlannedWorkoutManager.saveWorkout(plannedWorkout)
                val message = if (reminderTime.isNotBlank()) {
                    getString(R.string.my_workouts_plan_saved_with_time, workout.title, selectedDay, reminderTime)
                } else {
                    getString(R.string.my_workouts_plan_saved_without_time, workout.title, selectedDay)
                }
                if (openMyWorkouts) {
                    val rootView = findViewById<View>(android.R.id.content)
                    showTopBanner(message, durationMs = 1200L)
                    rootView.postDelayed({
                        openScreen(
                            Intent(this@WorkoutDetailsActivity, MyWorkoutsActivity::class.java).apply {
                                putExtra("success_message", message)
                                putExtra("selected_day", selectedDay)
                            }
                        )
                    }, 1200)
                } else {
                    showTopBanner(message, durationMs = 3200L)
                }
            },
            onFailure = {
                showTopBanner(getString(R.string.my_workouts_plan_save_failed))
            }
        )
    }

    private fun deleteCustomWorkout() {
        val userId = LocalAccountRepository.currentUserId()
        if (userId.isNullOrBlank()) {
            showTopBanner(getString(R.string.create_workout_error_sign_in))
            return
        }

        CustomWorkoutRepository.deleteWorkout(
            userId = userId,
            workoutId = workout.id,
            onSuccess = {
                MyWorkoutManager.removeWorkout(workout.id)
                showTopBanner(getString(R.string.custom_workout_deleted))
                closeScreen()
            },
            onFailure = {
                showTopBanner(getString(R.string.custom_workout_delete_failed))
            }
        )
    }

    private fun getWorkoutFromIntent(): Workout {
        val title = intent.getStringExtra("title") ?: getString(R.string.workout_fallback_title)
        val workoutId = intent.getIntExtra("workoutId", -1)
        val fallbackSubtitle = intent.getStringExtra("subtitle") ?: getString(R.string.workout_fallback_subtitle)
        val fallbackBodyPart = intent.getStringExtra("bodyPart") ?: getString(R.string.workout_fallback_title)
        val fallbackLevel = intent.getStringExtra("level") ?: getString(R.string.level_beginner)
        val isCustom = intent.getBooleanExtra("isCustom", false)

        if (isCustom && workoutId != -1) {
            val customWorkout = MyWorkoutManager.getWorkoutById(workoutId)
            if (customWorkout != null) {
                return customWorkout.copy(exercises = customWorkout.exercises.toMutableList())
            }
        }

        val detail = WorkoutDetailsRepository.workoutDetails[title]

        return if (detail != null) {
            Workout(
                id = title.hashCode(),
                title = detail.title,
                level = detail.level,
                duration = detail.duration,
                category = detail.category,
                exerciseCount = detail.exerciseCount,
                description = detail.description,
                goal = detail.goal,
                calories = detail.calories,
                rest = detail.rest,
                equipment = detail.equipment,
                instructions = detail.instructions,
                expense = detail.expense,
                isCustom = isCustom,
                exercises = detail.exercises.toMutableList()
            )
        } else {
            Workout(
                id = title.hashCode(),
                title = title,
                level = fallbackLevel,
                duration = extractDuration(fallbackSubtitle),
                category = fallbackBodyPart,
                exerciseCount = extractExerciseCount(fallbackSubtitle),
                description = getString(R.string.workout_fallback_description),
                goal = getString(R.string.workout_fallback_goal),
                calories = getString(R.string.workout_fallback_calories),
                rest = getString(R.string.workout_fallback_rest),
                equipment = listOf(getString(R.string.workout_fallback_equipment)),
                instructions = getString(R.string.workout_fallback_instructions),
                expense = getString(R.string.workout_fallback_expense),
                isCustom = isCustom,
                exercises = mutableListOf(
                    Exercise(1, getString(R.string.workout_fallback_exercise_warmup), "5 min", getString(R.string.workout_fallback_instruction_light)),
                    Exercise(2, getString(R.string.workout_fallback_exercise_main), "3 x 10", getString(R.string.workout_fallback_instruction_controlled)),
                    Exercise(3, getString(R.string.workout_fallback_exercise_cooldown), "5 min", getString(R.string.workout_fallback_instruction_stretch))
                )
            )
        }
    }

    private fun resolveScheduledDate(selectedDay: String): String {
        return WorkoutAutomationLogic.resolveScheduledDate(
            selectedDay = selectedDay,
            currentDayName = currentDayName(),
            baseCalendar = Calendar.getInstance()
        )
    }

    private fun extractDuration(subtitle: String): String {
        val parts = subtitle.split("•").map { it.trim() }
        return parts.find { it.contains("min", ignoreCase = true) } ?: "15 min"
    }

    private fun extractExerciseCount(subtitle: String): Int {
        return WorkoutAutomationLogic.extractExerciseCount(subtitle)
    }
}

// =========================
// OPTIONAL MY WORKOUTS ACTIVITY
// =========================

class MyWorkoutsActivity : AppCompatActivity() {

    private data class WeeklyChecklistItem(
        val label: String,
        var isChecked: Boolean = false
    )

    private lateinit var txtBrand: TextView
    private lateinit var txtSelectedDay: TextView
    private lateinit var txtCalendarMonth: TextView
    private lateinit var txtWeekRange: TextView
    private lateinit var txtProgressDone: TextView
    private lateinit var txtProgressPlanned: TextView
    private lateinit var txtProgressRate: TextView
    private lateinit var cardWeekPlanner: View
    private lateinit var cardWeeklyChecklist: View
    private lateinit var txtSwipeHint: TextView
    private lateinit var txtChecklistSummary: TextView
    private lateinit var txtChecklistEmpty: TextView
    private lateinit var layoutChecklistToggle: View
    private lateinit var layoutChecklistContent: View
    private lateinit var txtChecklistToggle: TextView
    private lateinit var imgChecklistToggle: ImageView
    private lateinit var layoutCalendarDays: ViewGroup
    private lateinit var layoutEmptyState: View
    private lateinit var recyclerPlannedWorkouts: RecyclerView
    private lateinit var recyclerWeeklyChecklist: RecyclerView
    private lateinit var txtEmptyState: TextView
    private lateinit var navHome: View
    private lateinit var navWorkouts: View
    private lateinit var navMyWorkouts: View
    private lateinit var navProfile: View
    private lateinit var iconHome: ImageView
    private lateinit var iconWorkouts: ImageView
    private lateinit var iconMyWorkouts: ImageView
    private lateinit var iconProfile: ImageView
    private lateinit var labelHome: TextView
    private lateinit var labelWorkouts: TextView
    private lateinit var labelMyWorkouts: TextView
    private lateinit var labelProfile: TextView
    private lateinit var labelAdd: TextView
    private lateinit var fabAdd: View
    private lateinit var plannedAdapter: PlannedWorkoutAdapter
    private lateinit var checklistAdapter: WeeklyChecklistAdapter
    private var isChecklistExpanded: Boolean = false
    private var pendingSuccessMessage: String? = null
    private var selectedDay: String = currentDayName()
    private var plannerExpandedHeight: Int = 0
    private var swipeHintExpandedHeight: Int = 0
    private var isPlannerCollapsed: Boolean = false
    private val allPlannedWorkouts = mutableListOf<PlannedWorkout>()
    private val visiblePlannedWorkouts = mutableListOf<PlannedWorkout>()
    private val weeklyChecklistItems = mutableListOf<WeeklyChecklistItem>()
    private val checklistState = mutableMapOf<String, Boolean>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (redirectToLandingIfSignedOut()) return
        intent.getStringExtra("selected_day")?.let { dayFromIntent ->
            selectedDay = dayFromIntent
        }
        setContentView(R.layout.activity_my_workouts)

        initViews()
        setupCalendarHeader()
        setupRecycler()
        setupBottomNav()
        selectBottomTab()
    }

    override fun onStart() {
        super.onStart()
        loadPlannedWorkouts()
        pendingSuccessMessage?.let { message ->
            findViewById<View>(android.R.id.content).post {
                showTopBanner(message, durationMs = 3200L)
            }
            pendingSuccessMessage = null
            intent.removeExtra("success_message")
        }
    }

    private fun initViews() {
        txtBrand = findViewById(R.id.txtBrand)
        txtSelectedDay = findViewById(R.id.txtSelectedDay)
        txtCalendarMonth = findViewById(R.id.txtCalendarMonth)
        txtWeekRange = findViewById(R.id.txtWeekRange)
        txtProgressDone = findViewById(R.id.txtProgressDone)
        txtProgressPlanned = findViewById(R.id.txtProgressPlanned)
        txtProgressRate = findViewById(R.id.txtProgressRate)
        cardWeekPlanner = findViewById(R.id.cardWeekPlanner)
        cardWeeklyChecklist = findViewById(R.id.cardWeeklyChecklist)
        txtSwipeHint = findViewById(R.id.txtSwipeHint)
        txtChecklistSummary = findViewById(R.id.txtChecklistSummary)
        txtChecklistEmpty = findViewById(R.id.txtChecklistEmpty)
        layoutChecklistToggle = findViewById(R.id.layoutChecklistToggle)
        layoutChecklistContent = findViewById(R.id.layoutChecklistContent)
        txtChecklistToggle = findViewById(R.id.txtChecklistToggle)
        imgChecklistToggle = findViewById(R.id.imgChecklistToggle)
        layoutCalendarDays = findViewById(R.id.layoutCalendarDays)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        recyclerPlannedWorkouts = findViewById(R.id.recyclerPlannedWorkouts)
        recyclerWeeklyChecklist = findViewById(R.id.recyclerWeeklyChecklist)
        txtEmptyState = findViewById(R.id.txtEmptyState)
        navHome = findViewById(R.id.nav_home)
        navWorkouts = findViewById(R.id.nav_workouts)
        navMyWorkouts = findViewById(R.id.nav_my_workouts)
        navProfile = findViewById(R.id.nav_profile)
        iconHome = findViewById(R.id.iconHome)
        iconWorkouts = findViewById(R.id.iconWorkouts)
        iconMyWorkouts = findViewById(R.id.iconMyWorkouts)
        iconProfile = findViewById(R.id.iconProfile)
        labelHome = findViewById(R.id.labelHome)
        labelWorkouts = findViewById(R.id.labelWorkouts)
        labelMyWorkouts = findViewById(R.id.labelMyWorkouts)
        labelProfile = findViewById(R.id.labelProfile)
        labelAdd = findViewById(R.id.labelAdd)
        fabAdd = findViewById(R.id.fabAdd)
        txtBrand.setBrandedSectionTitle(getString(R.string.my_workouts_brand_label))
        layoutChecklistToggle.setOnClickListener {
            isChecklistExpanded = !isChecklistExpanded
            updateChecklistSection()
        }
        pendingSuccessMessage = intent.getStringExtra("success_message")
    }

    private fun setupCalendarHeader() {
        val weekStart = startOfCurrentWeek()
        val weekEnd = weekStart.clone() as Calendar
        weekEnd.add(Calendar.DAY_OF_MONTH, 6)
        txtCalendarMonth.text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Calendar.getInstance().time)
        txtWeekRange.text = getString(
            R.string.my_workouts_week_range,
            SimpleDateFormat("d", Locale.getDefault()).format(weekStart.time),
            SimpleDateFormat("d", Locale.getDefault()).format(weekEnd.time)
        )
        renderCalendarDays()
    }

    private fun renderCalendarDays() {
        layoutCalendarDays.removeAllViews()
        val calendar = startOfCurrentWeek()
        val todayKey = dayKey(Calendar.getInstance())

        val shortFormat = SimpleDateFormat("EEE", Locale.ENGLISH)
        val numberFormat = SimpleDateFormat("d", Locale.getDefault())
        val fullFormat = SimpleDateFormat("EEEE", Locale.ENGLISH)

        repeat(7) {
            val dayView = LayoutInflater.from(this).inflate(R.layout.item_calendar_day, layoutCalendarDays, false)
            val txtDayShort = dayView.findViewById<TextView>(R.id.txtDayShort)
            val txtDayNumber = dayView.findViewById<TextView>(R.id.txtDayNumber)
            val cardDay = dayView.findViewById<View>(R.id.cardCalendarDay)
            val todayDot = dayView.findViewById<View>(R.id.viewTodayDot)
            val dayName = fullFormat.format(calendar.time)
            val isSelected = dayName == selectedDay
            val isToday = dayKey(calendar) == todayKey

            txtDayShort.text = shortFormat.format(calendar.time)
            txtDayNumber.text = numberFormat.format(calendar.time)
            todayDot.visibility = if (isToday && !isSelected) View.VISIBLE else View.GONE

            if (isSelected) {
                cardDay.setBackgroundResource(R.drawable.bg_my_calendar_day_selected)
                txtDayShort.setTextColor(0xFFFFFFFF.toInt())
                txtDayNumber.setTextColor(0xFFFFFFFF.toInt())
            } else if (isToday) {
                cardDay.setBackgroundResource(R.drawable.bg_my_calendar_today)
                txtDayShort.setTextColor(0xFF6F49F6.toInt())
                txtDayNumber.setTextColor(0xFF161A22.toInt())
            } else {
                cardDay.setBackgroundResource(R.drawable.bg_my_calendar_day)
                txtDayShort.setTextColor(0xFF7D8595.toInt())
                txtDayNumber.setTextColor(0xFF161A22.toInt())
            }

            dayView.setOnClickListener {
                selectedDay = dayName
                txtSelectedDay.text = getString(R.string.my_workouts_selected_day_format, selectedDay)
                renderCalendarDays()
                filterPlannedWorkouts()
            }

            layoutCalendarDays.addView(dayView)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        txtSelectedDay.text = getString(R.string.my_workouts_selected_day_format, selectedDay)
    }

    private fun setupRecycler() {
        checklistAdapter = WeeklyChecklistAdapter(
            items = weeklyChecklistItems,
            onCheckedChanged = { item, isChecked ->
                item.isChecked = isChecked
                checklistState[item.label] = isChecked
                saveChecklistState(item.label, isChecked)
            }
        )
        recyclerWeeklyChecklist.layoutManager = LinearLayoutManager(this)
        recyclerWeeklyChecklist.adapter = checklistAdapter
        recyclerWeeklyChecklist.isNestedScrollingEnabled = false

        plannedAdapter = PlannedWorkoutAdapter(
            items = visiblePlannedWorkouts,
            onOpenDetails = { planned ->
                if (planned.workout.isCustom) {
                    MyWorkoutManager.saveWorkout(planned.workout)
                }
                val intent = Intent(this, WorkoutDetailsActivity::class.java).apply {
                    putExtra("workoutId", planned.workout.id)
                    putExtra("title", planned.workout.title)
                    putExtra("subtitle", "${planned.workout.exerciseCount} exercises • ${planned.workout.duration} • ${planned.workout.level}")
                    putExtra("bodyPart", planned.workout.category)
                    putExtra("level", planned.workout.level)
                    putExtra("isCustom", planned.workout.isCustom)
                }
                openScreen(intent)
            },
            onExerciseChanged = { planned, _, _ ->
                persistPlannedWorkout(planned)
            },
            onSendSms = { planned ->
                val contact = planned.contactName.ifBlank { getString(R.string.my_workouts_sms_friend) }
                val message = getString(
                    R.string.my_workouts_sms_template,
                    contact,
                    planned.workout.title,
                    planned.workout.equipment.joinToString(", ")
                )
                sendSms(message)
            },
            onLongPress = { anchor, planned ->
                showWorkoutActionMenu(anchor, planned)
            }
        )
        recyclerPlannedWorkouts.layoutManager = LinearLayoutManager(this)
        recyclerPlannedWorkouts.adapter = plannedAdapter
        setupPlannerCollapseOnScroll()

        val touchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val swipeProgress = (kotlin.math.abs(dX) / recyclerView.width).coerceIn(0f, 1f)
                val cornerRadius = 28f

                if (dX != 0f) {
                    val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (dX > 0) {
                            Color.parseColor("#2BB673")
                        } else {
                            Color.parseColor("#E55C51")
                        }
                    }
                    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE
                        textSize = 34f
                        textAlign = Paint.Align.CENTER
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                    }

                    val background = if (dX > 0) {
                        RectF(
                            itemView.left.toFloat(),
                            itemView.top.toFloat(),
                            itemView.left + dX,
                            itemView.bottom.toFloat()
                        )
                    } else {
                        RectF(
                            itemView.right + dX,
                            itemView.top.toFloat(),
                            itemView.right.toFloat(),
                            itemView.bottom.toFloat()
                        )
                    }

                    c.drawRoundRect(background, cornerRadius, cornerRadius, backgroundPaint)

                    val label = if (dX > 0) {
                        getString(R.string.my_workouts_swipe_done_label)
                    } else {
                        getString(R.string.my_workouts_swipe_remove_label)
                    }
                    val centerX = if (dX > 0) itemView.left + 110f else itemView.right - 120f
                    val centerY = itemView.top + itemView.height / 2f - ((labelPaint.descent() + labelPaint.ascent()) / 2f)
                    c.drawText(label, centerX, centerY, labelPaint)
                }

                itemView.alpha = 1f - (0.22f * swipeProgress)
                itemView.scaleY = 1f - (0.04f * swipeProgress)
                itemView.rotation = (dX / recyclerView.width) * 3.5f

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                viewHolder.itemView.alpha = 1f
                viewHolder.itemView.scaleY = 1f
                viewHolder.itemView.rotation = 0f
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                val planned = visiblePlannedWorkouts[position]
                if (direction == ItemTouchHelper.LEFT) {
                    queueDeletePlannedWorkout(planned, position)
                } else {
                    planned.workout.exercises.forEach { it.isDone = true }
                    persistPlannedWorkout(planned)
                    notifyItemChangedSafe(position)
                    showTopBanner(getString(R.string.my_workouts_marked_done))
                }
            }
        })
        touchHelper.attachToRecyclerView(recyclerPlannedWorkouts)
    }

    private fun notifyItemChangedSafe(position: Int) {
        if (position in 0 until plannedAdapter.itemCount) {
            plannedAdapter.notifyItemChanged(position)
        } else {
            plannedAdapter.notifyDataSetChanged()
        }
    }

    private fun setupPlannerCollapseOnScroll() {
        cardWeekPlanner.post {
            if (plannerExpandedHeight == 0) {
                plannerExpandedHeight = cardWeekPlanner.height
            }
            if (swipeHintExpandedHeight == 0) {
                swipeHintExpandedHeight = txtSwipeHint.height
            }

            cardWeekPlanner.alpha = 1f
            cardWeekPlanner.translationY = 0f
            cardWeekPlanner.visibility = View.VISIBLE
            txtSwipeHint.alpha = 1f
            txtSwipeHint.translationY = 0f
            txtSwipeHint.visibility = View.VISIBLE

            recyclerPlannedWorkouts.clearOnScrollListeners()
            recyclerPlannedWorkouts.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val scrollOffset = recyclerView.computeVerticalScrollOffset().coerceAtLeast(0)
                    if (!isPlannerCollapsed && dy > 6 && scrollOffset > 24) {
                        animatePlannerCollapse(collapse = true)
                    } else if (isPlannerCollapsed && (dy < -6 || scrollOffset == 0)) {
                        animatePlannerCollapse(collapse = false)
                    }
                }
            })
        }
    }

    private fun animatePlannerCollapse(collapse: Boolean) {
        if (isPlannerCollapsed == collapse) return
        if (plannerExpandedHeight == 0 || swipeHintExpandedHeight == 0) return
        isPlannerCollapsed = collapse

        if (!collapse) {
            cardWeekPlanner.visibility = View.VISIBLE
            txtSwipeHint.visibility = View.VISIBLE
        }

        val currentPlannerHeight = cardWeekPlanner.height.takeIf { it > 0 } ?: plannerExpandedHeight
        val currentHintHeight = txtSwipeHint.height.takeIf { it > 0 } ?: swipeHintExpandedHeight
        val targetPlannerHeight = if (collapse) 0 else plannerExpandedHeight
        val targetHintHeight = if (collapse) 0 else swipeHintExpandedHeight

        ValueAnimator.ofInt(currentPlannerHeight, targetPlannerHeight).apply {
            duration = 220L
            addUpdateListener { animator ->
                val animatedHeight = animator.animatedValue as Int
                cardWeekPlanner.layoutParams = cardWeekPlanner.layoutParams.apply {
                    height = animatedHeight
                }
                cardWeekPlanner.requestLayout()
            }
            start()
        }

        ValueAnimator.ofInt(currentHintHeight, targetHintHeight).apply {
            duration = 180L
            addUpdateListener { animator ->
                val animatedHeight = animator.animatedValue as Int
                txtSwipeHint.layoutParams = txtSwipeHint.layoutParams.apply {
                    height = animatedHeight
                }
                txtSwipeHint.requestLayout()
            }
            start()
        }

        cardWeekPlanner.animate()
            .alpha(if (collapse) 0f else 1f)
            .translationY(if (collapse) -20f else 0f)
            .setDuration(180L)
            .withEndAction {
                if (collapse) {
                    cardWeekPlanner.visibility = View.GONE
                }
            }
            .start()

        txtSwipeHint.animate()
            .alpha(if (collapse) 0f else 1f)
            .translationY(if (collapse) -8f else 0f)
            .setDuration(150L)
            .withEndAction {
                if (collapse) {
                    txtSwipeHint.visibility = View.GONE
                }
            }
            .start()
    }

    private fun loadPlannedWorkouts() {
        val userId = LocalAccountRepository.currentUserId() ?: run {
            allPlannedWorkouts.clear()
            visiblePlannedWorkouts.clear()
            weeklyChecklistItems.clear()
            checklistState.clear()
            plannedAdapter.notifyDataSetChanged()
            checklistAdapter.notifyDataSetChanged()
            updateEmptyState()
            updateProgressSummary()
            updateWeeklyChecklist()
            return
        }

        PlannedWorkoutRepository.fetchPlannedWorkouts(
            userId = userId,
            onSuccess = { items ->
                PlannedWorkoutManager.replaceWorkouts(items)
                allPlannedWorkouts.clear()
                allPlannedWorkouts.addAll(items)
                updateProgressSummary()
                loadChecklistState(userId)
            },
            onFailure = {
                showTopBanner(getString(R.string.my_workouts_load_failed))
            }
        )
    }

    private fun filterPlannedWorkouts() {
        visiblePlannedWorkouts.clear()
        visiblePlannedWorkouts.addAll(allPlannedWorkouts.filter { it.scheduledDay == selectedDay })
        plannedAdapter.notifyDataSetChanged()
        updateEmptyState()
        updateProgressSummary()
    }

    private fun updateProgressSummary() {
        val total = allPlannedWorkouts.size
        val done = allPlannedWorkouts.count { it.completedAt != null }
        val rate = if (total == 0) 0 else ((done.toDouble() / total.toDouble()) * 100).toInt()
        txtProgressDone.text = done.toString()
        txtProgressPlanned.text = total.toString()
        txtProgressRate.text = "$rate%"
    }

    private fun updateEmptyState() {
        val hasItems = visiblePlannedWorkouts.isNotEmpty()
        layoutEmptyState.visibility = if (hasItems) View.GONE else View.VISIBLE
        recyclerPlannedWorkouts.visibility = if (hasItems) View.VISIBLE else View.GONE
    }

    private fun updateWeeklyChecklist() {
        val previousState = weeklyChecklistItems.associate { it.label to it.isChecked }
        weeklyChecklistItems.clear()
        weeklyChecklistItems.addAll(
            WorkoutAutomationLogic.buildChecklistState(
                plannedWorkouts = allPlannedWorkouts,
                previousState = previousState,
                savedState = checklistState
            ).map { (equipment, isChecked) ->
                WeeklyChecklistItem(
                    label = equipment,
                    isChecked = isChecked
                )
            }
        )

        checklistAdapter.notifyDataSetChanged()
        updateChecklistSection()
    }

    private fun loadChecklistState(userId: String) {
        ChecklistStateRepository.fetchState(
            userId = userId,
            onSuccess = { savedState ->
                checklistState.clear()
                checklistState.putAll(savedState)
                filterPlannedWorkouts()
                updateWeeklyChecklist()
            },
            onFailure = {
                checklistState.clear()
                filterPlannedWorkouts()
                updateWeeklyChecklist()
            }
        )
    }

    private fun updateChecklistSection() {
        val count = weeklyChecklistItems.count()
        txtChecklistSummary.text = if (count == 0) {
            getString(R.string.my_workouts_weekly_checklist_subtitle)
        } else {
            getString(R.string.my_workouts_weekly_checklist_count, count)
        }

        val hasItems = count > 0
        layoutChecklistContent.visibility = if (isChecklistExpanded) View.VISIBLE else View.GONE
        txtChecklistToggle.text = getString(
            if (isChecklistExpanded) R.string.my_workouts_hide_equipment else R.string.my_workouts_show_equipment
        )
        imgChecklistToggle.animate()
            .rotation(if (isChecklistExpanded) 270f else 90f)
            .setDuration(180)
            .start()
        txtChecklistEmpty.visibility = if (isChecklistExpanded && !hasItems) View.VISIBLE else View.GONE
        recyclerWeeklyChecklist.visibility = if (isChecklistExpanded && hasItems) View.VISIBLE else View.GONE
    }

    private fun persistPlannedWorkout(planned: PlannedWorkout) {
        val userId = LocalAccountRepository.currentUserId() ?: return
        val normalizedPlannedWorkout = normalizeCompletionState(planned)
        PlannedWorkoutRepository.savePlannedWorkout(
            userId = userId,
            plannedWorkout = normalizedPlannedWorkout,
            onSuccess = {
                replacePlannedWorkoutLocally(normalizedPlannedWorkout)
                PlannedWorkoutManager.saveWorkout(normalizedPlannedWorkout)
            },
            onFailure = {
                showTopBanner(getString(R.string.my_workouts_update_failed))
            }
        )
    }

    private fun normalizeCompletionState(planned: PlannedWorkout): PlannedWorkout {
        return WorkoutAutomationLogic.normalizeCompletionState(
            planned = planned,
            currentTimeMillis = System.currentTimeMillis()
        )
    }

    private fun replacePlannedWorkoutLocally(updated: PlannedWorkout) {
        val allIndex = allPlannedWorkouts.indexOfFirst { it.planId == updated.planId }
        if (allIndex != -1) {
            allPlannedWorkouts[allIndex] = updated
        }

        val visibleIndex = visiblePlannedWorkouts.indexOfFirst { it.planId == updated.planId }
        if (visibleIndex != -1) {
            visiblePlannedWorkouts[visibleIndex] = updated
        }
    }

    private fun deletePlannedWorkout(planned: PlannedWorkout, onFailureRestore: (() -> Unit)? = null) {
        val userId = LocalAccountRepository.currentUserId() ?: return
        PlannedWorkoutRepository.deletePlannedWorkout(
            userId = userId,
            planId = planned.planId,
            onSuccess = {
                PlannedWorkoutManager.remove(planned.planId)
                allPlannedWorkouts.removeAll { it.planId == planned.planId }
                filterPlannedWorkouts()
                updateWeeklyChecklist()
                showTopBanner(getString(R.string.my_workouts_removed))
            },
            onFailure = {
                onFailureRestore?.invoke()
                plannedAdapter.notifyDataSetChanged()
                showTopBanner(getString(R.string.my_workouts_remove_failed))
            }
        )
    }

    private fun queueDeletePlannedWorkout(planned: PlannedWorkout, visiblePosition: Int) {
        val allIndex = allPlannedWorkouts.indexOfFirst { it.planId == planned.planId }
        if (allIndex == -1) {
            plannedAdapter.notifyDataSetChanged()
            return
        }

        allPlannedWorkouts.removeAt(allIndex)
        visiblePlannedWorkouts.removeAt(visiblePosition)
        PlannedWorkoutManager.remove(planned.planId)
        plannedAdapter.notifyItemRemoved(visiblePosition)
        updateEmptyState()
        updateWeeklyChecklist()

        var undone = false
        showTopBanner(
            message = getString(R.string.my_workouts_remove_pending),
            durationMs = 3200L,
            actionLabel = getString(R.string.my_workouts_undo),
            onAction = {
                undone = true
                allPlannedWorkouts.add(allIndex, planned)
                PlannedWorkoutManager.saveWorkout(planned)
                filterPlannedWorkouts()
                updateWeeklyChecklist()
            },
            onDismissed = {
                if (!undone) {
                    deletePlannedWorkout(planned) {
                        allPlannedWorkouts.add(allIndex, planned)
                        PlannedWorkoutManager.saveWorkout(planned)
                        filterPlannedWorkouts()
                        updateWeeklyChecklist()
                    }
                }
            }
        )
    }

    private fun saveChecklistState(label: String, isChecked: Boolean) {
        val userId = LocalAccountRepository.currentUserId() ?: return
        ChecklistStateRepository.saveItemState(
            userId = userId,
            label = label,
            isChecked = isChecked,
            onFailure = {
                showTopBanner(getString(R.string.my_workouts_update_failed))
            }
        )
    }

    private fun sendSms(message: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("sms:")
            putExtra("sms_body", message)
        }
        openScreen(intent)
    }

    private fun showWorkoutActionMenu(anchor: View, planned: PlannedWorkout) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(getString(R.string.my_workouts_view_details))
        popup.menu.add(getString(R.string.my_workouts_mark_done_action))
        popup.menu.add(getString(R.string.my_workouts_send_sms))
        popup.menu.add(getString(R.string.my_workouts_remove_action))

        popup.setOnMenuItemClickListener { menuItem: MenuItem ->
            when (menuItem.title.toString()) {
                getString(R.string.my_workouts_view_details) -> {
                    if (planned.workout.isCustom) {
                        MyWorkoutManager.saveWorkout(planned.workout)
                    }
                    val intent = Intent(this, WorkoutDetailsActivity::class.java).apply {
                        putExtra("workoutId", planned.workout.id)
                        putExtra("title", planned.workout.title)
                        putExtra("subtitle", "${planned.workout.exerciseCount} exercises • ${planned.workout.duration} • ${planned.workout.level}")
                        putExtra("bodyPart", planned.workout.category)
                        putExtra("level", planned.workout.level)
                        putExtra("isCustom", planned.workout.isCustom)
                    }
                    openScreen(intent)
                }

                getString(R.string.my_workouts_mark_done_action) -> {
                    planned.workout.exercises.forEach { it.isDone = true }
                    persistPlannedWorkout(planned)
                    plannedAdapter.notifyDataSetChanged()
                    showTopBanner(getString(R.string.my_workouts_marked_done))
                }

                getString(R.string.my_workouts_send_sms) -> {
                    val contact = planned.contactName.ifBlank { getString(R.string.my_workouts_sms_friend) }
                    val message = getString(
                        R.string.my_workouts_sms_template,
                        contact,
                        planned.workout.title,
                        planned.workout.equipment.joinToString(", ")
                    )
                    sendSms(message)
                }

                getString(R.string.my_workouts_remove_action) -> {
                    deletePlannedWorkout(planned)
                }
            }
            true
        }

        popup.show()
    }

    private fun setupBottomNav() {
        navHome.setOnClickListener {
            openScreen(Intent(this, HomeActivity::class.java), finishCurrent = true)
        }
        navWorkouts.setOnClickListener {
            openScreen(Intent(this, WorkoutsActivity::class.java), finishCurrent = true)
        }
        navMyWorkouts.setOnClickListener {
            selectBottomTab()
        }
        navProfile.setOnClickListener {
            openScreen(Intent(this, ProfileActivity::class.java), finishCurrent = true)
        }
        fabAdd.setOnClickListener {
            openScreen(Intent(this, CreateWorkoutActivity::class.java))
        }
        labelAdd.setOnClickListener {
            openScreen(Intent(this, CreateWorkoutActivity::class.java))
        }
    }

    private fun selectBottomTab() {
        val activeColor = 0xFF6F49F6.toInt()
        val inactiveColor = 0xFF8C8C96.toInt()
        setTabState(iconHome, labelHome, false, activeColor, inactiveColor)
        setTabState(iconWorkouts, labelWorkouts, false, activeColor, inactiveColor)
        setTabState(iconMyWorkouts, labelMyWorkouts, true, activeColor, inactiveColor)
        setTabState(iconProfile, labelProfile, false, activeColor, inactiveColor)
        labelAdd.setTextColor(activeColor)
    }

    private fun setTabState(icon: ImageView, label: TextView, isSelected: Boolean, activeColor: Int, inactiveColor: Int) {
        val color = if (isSelected) activeColor else inactiveColor
        icon.setColorFilter(color)
        label.setTextColor(color)
    }

    private fun currentDayName(): String {
        return SimpleDateFormat("EEEE", Locale.ENGLISH).format(Calendar.getInstance().time)
    }

    private fun startOfCurrentWeek(): Calendar {
        return Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            while (get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
                add(Calendar.DAY_OF_MONTH, -1)
            }
        }
    }

    private fun dayKey(calendar: Calendar): String {
        return SimpleDateFormat("yyyyMMdd", Locale.ENGLISH).format(calendar.time)
    }

    private class PlannedWorkoutAdapter(
        private val items: MutableList<PlannedWorkout>,
        private val onOpenDetails: (PlannedWorkout) -> Unit,
        private val onExerciseChanged: (PlannedWorkout, Exercise, Boolean) -> Unit,
        private val onSendSms: (PlannedWorkout) -> Unit,
        private val onLongPress: (View, PlannedWorkout) -> Unit
    ) : RecyclerView.Adapter<PlannedWorkoutAdapter.PlannedWorkoutViewHolder>() {

        private var expandedPlanId: String? = null

        inner class PlannedWorkoutViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val layoutWorkoutCardContent: View = itemView.findViewById(R.id.layoutWorkoutCardContent)
            val imgWorkout: ImageView = itemView.findViewById(R.id.imgWorkout)
            val txtWorkoutLevel: TextView = itemView.findViewById(R.id.txtWorkoutLevel)
            val txtWorkoutTitle: TextView = itemView.findViewById(R.id.txtWorkoutTitle)
            val txtWorkoutSubtitle: TextView = itemView.findViewById(R.id.txtWorkoutSubtitle)
            val txtSchedule: TextView = itemView.findViewById(R.id.txtSchedule)
            val layoutExpandToggle: View = itemView.findViewById(R.id.layoutExpandToggle)
            val txtExpandLabel: TextView = itemView.findViewById(R.id.txtExpandLabel)
            val imgExpandIndicator: ImageView = itemView.findViewById(R.id.imgExpandIndicator)
            val btnWorkoutDetails: MaterialButton = itemView.findViewById(R.id.btnWorkoutDetails)
            val btnSendEquipmentSms: MaterialButton = itemView.findViewById(R.id.btnSendEquipmentSms)
            val layoutChecklistSection: View = itemView.findViewById(R.id.layoutChecklistSection)
            val recyclerExercises: RecyclerView = itemView.findViewById(R.id.recyclerExercises)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlannedWorkoutViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_planned_workout_card, parent, false)
            return PlannedWorkoutViewHolder(view)
        }

        override fun onBindViewHolder(holder: PlannedWorkoutViewHolder, position: Int) {
            val item = items[position]
            if (!item.workout.imageUri.isNullOrBlank()) {
                holder.imgWorkout.setImageURI(Uri.parse(item.workout.imageUri))
            } else {
                holder.imgWorkout.setImageResource(defaultImageForCategory(item.workout.category))
            }
            holder.txtWorkoutLevel.text = item.workout.level
            holder.txtWorkoutTitle.text = item.workout.title
            holder.txtWorkoutSubtitle.text = "${item.workout.exerciseCount} exercises • ${item.workout.duration} • ${item.workout.category}"
            holder.txtSchedule.text = buildString {
                append(item.scheduledDay)
                if (item.reminderTime.isNotBlank()) {
                    append(" • ")
                    append(item.reminderTime)
                }
                if (item.repeatWeekly) {
                    append(" • Weekly")
                }
            }
            val isExpanded = expandedPlanId == item.planId
            holder.layoutChecklistSection.visibility = if (isExpanded) View.VISIBLE else View.GONE
            holder.txtExpandLabel.text = holder.itemView.context.getString(
                if (isExpanded) R.string.my_workouts_hide_checklist else R.string.my_workouts_show_checklist
            )
            holder.imgExpandIndicator.rotation = if (isExpanded) 180f else 0f

            val toggleExpansion = expansion@{
                val currentPosition = holder.bindingAdapterPosition
                if (currentPosition == RecyclerView.NO_POSITION) return@expansion
                val previousExpanded = expandedPlanId
                expandedPlanId = if (isExpanded) null else item.planId
                previousExpanded?.let { prevId ->
                    val previousIndex = items.indexOfFirst { planned -> planned.planId == prevId }
                    if (previousIndex != -1) notifyItemChanged(previousIndex)
                }
                notifyItemChanged(currentPosition)
            }

            holder.layoutWorkoutCardContent.setOnClickListener { toggleExpansion() }
            holder.layoutWorkoutCardContent.setOnLongClickListener {
                onLongPress(it, item)
                true
            }
            holder.layoutExpandToggle.setOnClickListener { toggleExpansion() }
            holder.btnWorkoutDetails.setOnClickListener { onOpenDetails(item) }
            holder.btnSendEquipmentSms.setOnClickListener { onSendSms(item) }

            holder.recyclerExercises.layoutManager = LinearLayoutManager(holder.itemView.context)
            holder.recyclerExercises.isNestedScrollingEnabled = false
            holder.recyclerExercises.adapter = ExerciseAdapter(
                exercises = item.workout.exercises,
                showCompletionCheckbox = true,
                isCustomWorkout = false,
                onCheckedChanged = { exercise, isChecked ->
                    onExerciseChanged(item, exercise, isChecked)
                },
                onEditClick = {},
                onDeleteClick = {}
            )
        }

        override fun getItemCount(): Int = items.size

        private fun defaultImageForCategory(category: String): Int {
            return when (category) {
                "Abs" -> R.drawable.abs_workout_new
                "Chest" -> R.drawable.chest_workout_new
                "Shoulders" -> R.drawable.shoulder_workout_new
                "Back" -> R.drawable.back_workout_new
                "Arms" -> R.drawable.arms_workout_new
                "Legs" -> R.drawable.legs_workout_new
                else -> R.drawable.hero_img
            }
        }
    }

    private class WeeklyChecklistAdapter(
        private val items: MutableList<WeeklyChecklistItem>,
        private val onCheckedChanged: (WeeklyChecklistItem, Boolean) -> Unit
    ) : RecyclerView.Adapter<WeeklyChecklistAdapter.ChecklistViewHolder>() {

        class ChecklistViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val checkBox: CheckBox = itemView.findViewById(R.id.cbChecklistItem)
            val label: TextView = itemView.findViewById(R.id.txtChecklistItem)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChecklistViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_weekly_checklist, parent, false)
            return ChecklistViewHolder(view)
        }

        override fun onBindViewHolder(holder: ChecklistViewHolder, position: Int) {
            val item = items[position]
            holder.checkBox.setOnCheckedChangeListener(null)
            holder.checkBox.isChecked = item.isChecked
            holder.label.text = item.label
            holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
                item.isChecked = isChecked
                onCheckedChanged(item, isChecked)
            }
            holder.itemView.setOnClickListener {
                holder.checkBox.isChecked = !holder.checkBox.isChecked
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
