package com.example.fitquest.module5.premadeWorkouts

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout

object PremadeWorkoutsPPL {

    val pushDayBasic = PremadeWorkout(
        Workout(
            id = "ppl_pushDay",
            uid = "static",
            name = "Push Day",
            description = "Chest, shoulders, and triceps workout focused on pushing movements. Difficulty is based on user strength level. Change any bodyweight exercise to your own bodyweight",
            days = listOf("Monday", "Thursday"),
            exercises = listOf(
                Exercise("Bench Press", "Chest", weight = 20, reps = 10, sets = 4),
                Exercise("Overhead Press", "Shoulders", weight = 10, reps = 8, sets = 4),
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
            description = "Back and biceps strength day focusing on pulling movements. Difficulty is based on user strength level. Change any bodyweight exercise to your own bodyweight",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Deadlift", "Back", weight = 30, reps = 5, sets = 5),
                Exercise("Pull-Ups", "Back", weight = 0, reps = 10, sets = 3),
                Exercise("Bicep Curls", "Biceps", weight = 10, reps = 12, sets = 3)
            )
        ),
        difficulty = "Beginner"
    )

    val legDayBasic = PremadeWorkout(
        Workout(
            id = "ppl_legDay",
            uid = "static",
            name = "Leg Day",
            description = "Lower-body training to build strength and stability. Difficulty is based on user strength level. Change any bodyweight exercise to your own bodyweight",
            days = listOf("Wednesday", "Saturday"),
            exercises = listOf(
                Exercise("Squats", "Legs", weight = 30, reps = 8, sets = 4),
                Exercise("Walking Lunges", "Legs", weight = 10, reps = 12, sets = 3),
                Exercise("Leg Press", "Legs", weight = 30, reps = 10, sets = 4)
            )
        ),
        difficulty = "Beginner"
    )

}
