package com.fitlife.fitlife

import org.json.JSONObject

data class PlannedWorkout(
    val planId: String,
    val scheduledDay: String,
    val scheduledDate: String = "",
    val reminderTime: String,
    val repeatWeekly: Boolean,
    val contactName: String,
    val completedAt: Long? = null,
    val workout: Workout
)

object PlannedWorkoutManager {
    private val plannedWorkouts = mutableListOf<PlannedWorkout>()

    fun replaceWorkouts(items: List<PlannedWorkout>) {
        plannedWorkouts.clear()
        plannedWorkouts.addAll(items)
    }

    fun saveWorkout(item: PlannedWorkout) {
        plannedWorkouts.removeAll { it.planId == item.planId }
        plannedWorkouts.add(item)
    }

    fun getAll(): List<PlannedWorkout> = plannedWorkouts.toList()

    fun remove(planId: String) {
        plannedWorkouts.removeAll { it.planId == planId }
    }
}

object PlannedWorkoutRepository {
    private val dao by lazy { FitLifeDatabase.instance.plannedWorkoutDao() }

    fun savePlannedWorkout(
        userId: String,
        plannedWorkout: PlannedWorkout,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching {
            dao.save(
                PlannedWorkoutEntity(
                    userId = userId,
                    planId = plannedWorkout.planId,
                    scheduledDay = plannedWorkout.scheduledDay,
                    reminderTime = plannedWorkout.reminderTime,
                    plannedWorkoutJson = WorkoutJsonMapper.plannedWorkoutToJson(plannedWorkout).toString()
                )
            )
        }.onSuccess { onSuccess() }
            .onFailure { onFailure(it as Exception) }
    }

    fun deletePlannedWorkout(
        userId: String,
        planId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching { dao.delete(userId, planId) }
            .onSuccess { onSuccess() }
            .onFailure { onFailure(it as Exception) }
    }

    fun fetchPlannedWorkouts(
        userId: String,
        onSuccess: (List<PlannedWorkout>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        runCatching {
            dao.fetchForUser(userId)
                .mapNotNull { WorkoutJsonMapper.plannedWorkoutFromJson(JSONObject(it.plannedWorkoutJson)) }
                .sortedWith(compareBy({ dayOrder(it.scheduledDay) }, { it.reminderTime }))
        }.onSuccess { onSuccess(it) }
            .onFailure { onFailure(it as Exception) }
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
            else -> 8
        }
    }
}
