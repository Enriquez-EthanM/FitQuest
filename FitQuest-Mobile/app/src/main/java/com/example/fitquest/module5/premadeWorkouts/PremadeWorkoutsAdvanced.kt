package com.example.fitquest.module5.premadeWorkouts

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout

//I think gets na nimo unsay pattern, ang workouts ipa butang nako diri is agad sa name so kani is advanced
object PremadeWorkoutsAdvanced {

    val pushDayBasic = PremadeWorkout(
        Workout(
            id = "ppl_pushDay",
            uid = "static",
            name = "Push Day",
            description = "Chest, shoulders, and triceps workout focused on pushing movements.",
            days = listOf("Monday", "Thursday"),
            exercises = listOf(
                Exercise("Bench Press", "Chest", weight = 0, reps = 10, sets = 4),
                Exercise("Overhead Press", "Shoulders", weight = 0, reps = 8, sets = 4),
                Exercise("Tricep Dips", "Triceps", weight = 0, reps = 12, sets = 3)
            )
        ),
        difficulty = "Beginner"
    )

    val pullDayBasic = PremadeWorkout(
        Workout(
            id = "ppl_pullDay",
            uid = "static",
            name = "Pull Day",
            description = "Back and biceps strength day focusing on pulling movements.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Deadlift", "Back", weight = 0, reps = 5, sets = 5),
                Exercise("Pull-Ups", "Back", weight = 0, reps = 10, sets = 3),
                Exercise("Bicep Curls", "Biceps", weight = 0, reps = 12, sets = 3)
            )
        ),
        difficulty = "Beginner"
    )

    val legDayBasic = PremadeWorkout(
        Workout(
            id = "ppl_legDay",
            uid = "static",
            name = "Leg Day",
            description = "Lower-body training to build strength and stability.",
            days = listOf("Wednesday", "Saturday"),
            exercises = listOf(
                Exercise("Squats", "Legs", weight = 0, reps = 8, sets = 4),
                Exercise("Walking Lunges", "Legs", weight = 0, reps = 12, sets = 3),
                Exercise("Leg Press", "Legs", weight = 0, reps = 10, sets = 4)
            )
        ),
        difficulty = "Beginner"
    )

}