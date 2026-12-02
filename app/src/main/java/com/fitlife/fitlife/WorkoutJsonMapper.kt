package com.fitlife.fitlife

import org.json.JSONArray
import org.json.JSONObject

object WorkoutJsonMapper {
    fun workoutToJson(workout: Workout): JSONObject {
        return JSONObject()
            .put("id", workout.id)
            .put("title", workout.title)
            .put("level", workout.level)
            .put("duration", workout.duration)
            .put("category", workout.category)
            .put("exerciseCount", workout.exerciseCount)
            .put("description", workout.description)
            .put("goal", workout.goal)
            .put("calories", workout.calories)
            .put("rest", workout.rest)
            .put("equipment", JSONArray(workout.equipment))
            .put("instructions", workout.instructions)
            .put("expense", workout.expense)
            .put("isCustom", workout.isCustom)
            .put("imageUri", workout.imageUri)
            .put("exercises", JSONArray().apply {
                workout.exercises.forEach { put(exerciseToJson(it)) }
            })
    }

    fun workoutFromJson(json: JSONObject): Workout? {
        val exercises = json.optJSONArray("exercises")
            ?.let { array ->
                MutableList(array.length()) { index ->
                    exerciseFromJson(array.getJSONObject(index), index)
                }
            }
            ?.mapNotNull { it }
            ?.toMutableList()
            ?: mutableListOf()

        val title = json.optString("title").takeIf { it.isNotBlank() } ?: return null
        val id = json.optInt("id", title.hashCode())

        return Workout(
            id = id,
            title = title,
            level = json.optString("level", "Beginner"),
            duration = json.optString("duration", "15 min"),
            category = json.optString("category", "Workout"),
            exerciseCount = json.optInt("exerciseCount", exercises.size),
            description = json.optString("description"),
            goal = json.optString("goal"),
            calories = json.optString("calories", "100 - 150 kcal"),
            rest = json.optString("rest", "30 sec between exercises"),
            equipment = json.optJSONArray("equipment").toStringList(),
            instructions = json.optString("instructions"),
            expense = json.optString("expense"),
            isCustom = json.optBoolean("isCustom", true),
            exercises = exercises,
            imageUri = json.optString("imageUri").takeIf { it.isNotBlank() && it != "null" }
        )
    }

    fun plannedWorkoutToJson(item: PlannedWorkout): JSONObject {
        return JSONObject()
            .put("planId", item.planId)
            .put("scheduledDay", item.scheduledDay)
            .put("scheduledDate", item.scheduledDate)
            .put("reminderTime", item.reminderTime)
            .put("repeatWeekly", item.repeatWeekly)
            .put("contactName", item.contactName)
            .put("completedAt", item.completedAt)
            .put("workout", workoutToJson(item.workout))
    }

    fun plannedWorkoutFromJson(json: JSONObject): PlannedWorkout? {
        val workout = workoutFromJson(json.optJSONObject("workout") ?: return null) ?: return null
        return PlannedWorkout(
            planId = json.optString("planId").takeIf { it.isNotBlank() } ?: return null,
            scheduledDay = json.optString("scheduledDay", "Monday"),
            scheduledDate = json.optString("scheduledDate"),
            reminderTime = json.optString("reminderTime"),
            repeatWeekly = json.optBoolean("repeatWeekly"),
            contactName = json.optString("contactName"),
            completedAt = if (json.isNull("completedAt")) null else json.optLong("completedAt"),
            workout = workout
        )
    }

    private fun exerciseToJson(exercise: Exercise): JSONObject {
        return JSONObject()
            .put("id", exercise.id)
            .put("name", exercise.name)
            .put("meta", exercise.meta)
            .put("instruction", exercise.instruction)
            .put("isDone", exercise.isDone)
    }

    private fun exerciseFromJson(json: JSONObject, index: Int): Exercise? {
        val name = json.optString("name").takeIf { it.isNotBlank() } ?: return null
        return Exercise(
            id = json.optInt("id", index + 1),
            name = name,
            meta = json.optString("meta"),
            instruction = json.optString("instruction"),
            isDone = json.optBoolean("isDone")
        )
    }
}

fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return List(length()) { index -> optString(index) }.filter { it.isNotBlank() }
}
