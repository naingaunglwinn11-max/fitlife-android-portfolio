package com.fitlife.fitlife

import org.json.JSONObject

object CustomWorkoutRepository {
    private val dao by lazy { FitLifeDatabase.instance.customWorkoutDao() }

    fun saveWorkout(
        userId: String,
        workout: Workout,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching {
            dao.save(
                CustomWorkoutEntity(
                    userId = userId,
                    workoutId = workout.id,
                    workoutJson = WorkoutJsonMapper.workoutToJson(workout).toString()
                )
            )
        }.onSuccess { onSuccess() }
            .onFailure { onFailure(it as Exception) }
    }

    fun deleteWorkout(
        userId: String,
        workoutId: Int,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching { dao.delete(userId, workoutId) }
            .onSuccess { onSuccess() }
            .onFailure { onFailure(it as Exception) }
    }

    fun fetchWorkouts(
        userId: String,
        onSuccess: (List<Workout>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching {
            dao.fetchForUser(userId).mapNotNull {
                WorkoutJsonMapper.workoutFromJson(JSONObject(it.workoutJson))
            }
        }.onSuccess { onSuccess(it) }
            .onFailure { onFailure(it as Exception) }
    }
}
