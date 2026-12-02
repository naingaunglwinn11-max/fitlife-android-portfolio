package com.fitlife.fitlife

object WorkoutAutomationLogic {

    fun filterWorkouts(
        workouts: List<WorkoutsActivity.Workout>,
        selectedBodyPart: String?,
        selectedLevel: String?,
        searchQuery: String
    ): List<WorkoutsActivity.Workout> {
        val normalizedQuery = searchQuery.trim().lowercase()

        return workouts.filter { workout ->
            val matchBody = selectedBodyPart == null || workout.bodyPart == selectedBodyPart
            val matchLevel = selectedLevel == null || workout.level == selectedLevel
            val matchSearch = normalizedQuery.isBlank() ||
                workout.title.lowercase().contains(normalizedQuery) ||
                workout.subtitle.lowercase().contains(normalizedQuery) ||
                workout.bodyPart.lowercase().contains(normalizedQuery) ||
                workout.level.lowercase().contains(normalizedQuery)

            matchBody && matchLevel && matchSearch
        }
    }

    fun buildChecklistState(
        plannedWorkouts: List<PlannedWorkout>,
        previousState: Map<String, Boolean>,
        savedState: Map<String, Boolean>
    ): List<Pair<String, Boolean>> {
        val groupedEquipment = plannedWorkouts
            .flatMap { it.workout.equipment }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()

        return groupedEquipment.map { equipment ->
            equipment to (previousState[equipment] ?: savedState[equipment] ?: false)
        }
    }

    fun resolveScheduledDate(
        selectedDay: String,
        currentDayName: String,
        baseCalendar: java.util.Calendar
    ): String {
        val calendar = baseCalendar.clone() as java.util.Calendar
        val todayOrder = dayOrder(currentDayName)
        val selectedOrder = dayOrder(selectedDay)
        if (selectedOrder <= 0) return ""
        val dayDifference = selectedOrder - todayOrder
        calendar.add(java.util.Calendar.DAY_OF_YEAR, dayDifference)
        return java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ENGLISH).format(calendar.time)
    }

    fun extractExerciseCount(subtitle: String): Int {
        val parts = subtitle.split("•").map { it.trim() }
        val countText = parts.find {
            it.contains("workout", ignoreCase = true) || it.contains("workouts", ignoreCase = true)
        }
        return countText?.substringBefore(" ")?.toIntOrNull() ?: 4
    }

    fun normalizeCompletionState(
        planned: PlannedWorkout,
        currentTimeMillis: Long
    ): PlannedWorkout {
        val allExercisesDone = planned.workout.exercises.isNotEmpty() &&
            planned.workout.exercises.all { it.isDone }
        return planned.copy(
            completedAt = if (allExercisesDone) {
                planned.completedAt ?: currentTimeMillis
            } else {
                null
            }
        )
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
}
