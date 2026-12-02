package com.fitlife.fitlife

import android.content.Context
import org.json.JSONArray

object BuiltInWorkoutCatalog {
    fun load(context: Context): List<WorkoutsActivity.Workout> {
        val raw = context.assets.open("workouts.json").bufferedReader().use { it.readText() }
        val array = JSONArray(raw)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            WorkoutsActivity.Workout(
                title = item.getString("title"),
                subtitle = item.getString("subtitle"),
                imageRes = imageResForName(item.getString("image")),
                bodyPart = item.getString("bodyPart"),
                level = item.getString("level")
            )
        }
    }

    private fun imageResForName(name: String): Int {
        return when (name) {
            "abs_workout_new" -> R.drawable.abs_workout_new
            "chest_workout_new" -> R.drawable.chest_workout_new
            "shoulder_workout_new" -> R.drawable.shoulder_workout_new
            "back_workout_new" -> R.drawable.back_workout_new
            "arms_workout_new" -> R.drawable.arms_workout_new
            "legs_workout_new" -> R.drawable.legs_workout_new
            else -> R.drawable.hero_img
        }
    }
}
