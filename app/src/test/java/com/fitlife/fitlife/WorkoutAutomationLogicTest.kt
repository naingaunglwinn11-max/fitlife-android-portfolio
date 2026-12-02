package com.fitlife.fitlife

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class WorkoutAutomationLogicTest {

    @Test
    fun `filterWorkouts returns matches for body part level and search query`() {
        val workouts = listOf(
            WorkoutsActivity.Workout(
                title = "Abs Starter",
                subtitle = "4 workouts • 12 min • Beginner",
                imageRes = 0,
                bodyPart = "Abs",
                level = "Beginner"
            ),
            WorkoutsActivity.Workout(
                title = "Chest Builder",
                subtitle = "5 workouts • 22 min • Intermediate",
                imageRes = 0,
                bodyPart = "Chest",
                level = "Intermediate"
            ),
            WorkoutsActivity.Workout(
                title = "Core Burner",
                subtitle = "5 workouts • 18 min • Intermediate",
                imageRes = 0,
                bodyPart = "Abs",
                level = "Intermediate"
            )
        )

        val filtered = WorkoutAutomationLogic.filterWorkouts(
            workouts = workouts,
            selectedBodyPart = "Abs",
            selectedLevel = "Intermediate",
            searchQuery = "core"
        )

        assertEquals(1, filtered.size)
        assertEquals("Core Burner", filtered.first().title)
    }

    @Test
    fun `filterWorkouts returns all matches when search query is blank`() {
        val workouts = listOf(
            WorkoutsActivity.Workout("Leg Starter", "5 workouts • 21 min • Beginner", 0, "Legs", "Beginner"),
            WorkoutsActivity.Workout("Leg Builder", "6 workouts • 24 min • Intermediate", 0, "Legs", "Intermediate")
        )

        val filtered = WorkoutAutomationLogic.filterWorkouts(
            workouts = workouts,
            selectedBodyPart = "Legs",
            selectedLevel = null,
            searchQuery = ""
        )

        assertEquals(2, filtered.size)
    }

    @Test
    fun `buildChecklistState deduplicates equipment and preserves saved state`() {
        val plannedWorkouts = listOf(
            samplePlannedWorkout("Yoga Flow", listOf("Mat", "Towel")),
            samplePlannedWorkout("Core Burn", listOf("Mat", "Dumbbell", " "))
        )

        val checklist = WorkoutAutomationLogic.buildChecklistState(
            plannedWorkouts = plannedWorkouts,
            previousState = emptyMap(),
            savedState = mapOf("Mat" to true)
        )

        assertEquals(listOf("Dumbbell", "Mat", "Towel"), checklist.map { it.first })
        assertTrue(checklist.first { it.first == "Mat" }.second)
    }

    @Test
    fun `buildChecklistState prefers previous in-memory checkbox state over saved state`() {
        val plannedWorkouts = listOf(samplePlannedWorkout("Abs Starter", listOf("Mat")))

        val checklist = WorkoutAutomationLogic.buildChecklistState(
            plannedWorkouts = plannedWorkouts,
            previousState = mapOf("Mat" to false),
            savedState = mapOf("Mat" to true)
        )

        assertEquals(false, checklist.single().second)
    }

    @Test
    fun `extractExerciseCount parses workout total from subtitle`() {
        val count = WorkoutAutomationLogic.extractExerciseCount("6 workouts • 18 min • Beginner")
        assertEquals(6, count)
    }

    @Test
    fun `extractExerciseCount falls back when subtitle has no count`() {
        val count = WorkoutAutomationLogic.extractExerciseCount("18 min • Beginner")
        assertEquals(4, count)
    }

    @Test
    fun `resolveScheduledDate calculates target day from current week`() {
        val baseCalendar = Calendar.getInstance().apply {
            set(2026, Calendar.APRIL, 10) // Friday
        }

        val date = WorkoutAutomationLogic.resolveScheduledDate(
            selectedDay = "Sunday",
            currentDayName = "Friday",
            baseCalendar = baseCalendar
        )

        assertEquals("2026-04-12", date)
    }

    @Test
    fun `normalizeCompletionState sets completedAt when all exercises are done`() {
        val plannedWorkout = samplePlannedWorkout("Abs Starter", listOf("Mat")).copy(
            workout = samplePlannedWorkout("Abs Starter", listOf("Mat")).workout.copy(
                exercises = mutableListOf(
                    Exercise(1, "Crunch", "2 x 10", "Keep core tight", isDone = true),
                    Exercise(2, "Plank", "30 sec", "Hold steady", isDone = true)
                )
            )
        )

        val normalized = WorkoutAutomationLogic.normalizeCompletionState(plannedWorkout, 123456789L)

        assertEquals(123456789L, normalized.completedAt)
    }

    @Test
    fun `normalizeCompletionState clears completedAt when exercises are not fully done`() {
        val plannedWorkout = samplePlannedWorkout("Abs Starter", listOf("Mat")).copy(
            completedAt = 123456789L
        )

        val normalized = WorkoutAutomationLogic.normalizeCompletionState(plannedWorkout, 999999999L)

        assertNull(normalized.completedAt)
    }

    private fun samplePlannedWorkout(title: String, equipment: List<String>): PlannedWorkout {
        return PlannedWorkout(
            planId = title,
            scheduledDay = "Monday",
            scheduledDate = "2026-04-10",
            reminderTime = "",
            repeatWeekly = false,
            contactName = "",
            workout = Workout(
                id = title.hashCode(),
                title = title,
                level = "Beginner",
                duration = "15 min",
                category = "Abs",
                exerciseCount = 2,
                description = "Test workout",
                goal = "Goal",
                calories = "120 kcal",
                rest = "30 sec",
                equipment = equipment,
                instructions = "Do the workout",
                expense = "$0",
                isCustom = false,
                exercises = mutableListOf(
                    Exercise(1, "Crunch", "2 x 10", "Keep core tight"),
                    Exercise(2, "Plank", "30 sec", "Hold steady")
                )
            )
        )
    }
}
