package com.example.fitquest.module5.premadeWorkouts

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout

//Kani kay twin ni sa Upper premade workouts
object PremadeWorkoutsLower {
    val lowerBasic = PremadeWorkout(
        Workout(
            id = "lower_basic",
            uid = "static",
            name = "Lower Body Basic",
            description = "Beginner lower body workout focusing on legs and calves with safe movements.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Bodyweight Squats", "Legs", weight = 0, reps = 12, sets = 3),
                Exercise("Leg Press Machine", "Legs", weight = 0, reps = 12, sets = 3),
                Exercise("Leg Curl Machine", "Hamstrings", weight = 0, reps = 12, sets = 3),
                Exercise("Leg Extension Machine", "Quads", weight = 0, reps = 12, sets = 3),
                Exercise("Calf Raises", "Calves", weight = 0, reps = 15, sets = 3)
            )
        ),
        difficulty = "Beginner"
    )

    val lowerIntermediate = PremadeWorkout(
        Workout(
            id = "lower_intermediate",
            uid = "static",
            name = "Lower Body Intermediate",
            description = "Intermediate lower body workout with barbell, dumbbell, and machine exercises.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Barbell Back Squat", "Legs", weight = 50, reps = 8, sets = 4),
                Exercise("Romanian Deadlift", "Hamstrings", weight = 40, reps = 8, sets = 3),
                Exercise("Leg Press", "Legs", weight = 80, reps = 10, sets = 4),
                Exercise("Walking Lunges (Weighted)", "Legs", weight = 20, reps = 12, sets = 3),
                Exercise("Standing Calf Raises", "Calves", weight = 20, reps = 15, sets = 3)
            )
        ),
        difficulty = "Intermediate"
    )

    val lowerAdvanced = PremadeWorkout(
        Workout(
            id = "lower_advanced",
            uid = "static",
            name = "Lower Body Advanced",
            description = "Advanced lower body workout with heavy compound lifts and isolation for legs and calves.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Barbell Back Squat", "Legs", weight = 80, reps = 6, sets = 4),
                Exercise("Romanian Deadlift", "Hamstrings", weight = 60, reps = 8, sets = 3),
                Exercise("Leg Press", "Legs", weight = 100, reps = 10, sets = 4),
                Exercise("Walking Lunges (Weighted)", "Legs", weight = 25, reps = 12, sets = 3),
                Exercise("Standing Calf Raises", "Calves", weight = 40, reps = 15, sets = 3)
            )
        ),
        difficulty = "Advanced"
    )

}