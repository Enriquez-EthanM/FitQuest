package com.example.fitquest.module5.premadeWorkouts

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout

//Kani siya full body workout ni
object PremadeWorkoutsFullBody {
    val fullbodyBasic = PremadeWorkout(
        Workout(
            id = "fullbody_basic",
            uid = "static",
            name = "Full Body Basic",
            description = "Beginner full-body workout primarily using machines and bodyweight movements.",
            days = listOf("Monday", "Wednesday", "Friday"),
            exercises = listOf(
                Exercise("Bodyweight Squats", "Legs", weight = 0, reps = 12, sets = 3),
                Exercise("Machine Chest Press", "Chest", weight = 0, reps = 12, sets = 3),
                Exercise("Seated Row Machine", "Back", weight = 0, reps = 12, sets = 3),
                Exercise("Seated Shoulder Press Machine", "Shoulders", weight = 0, reps = 10, sets = 3),
                Exercise("Tricep Rope Pushdown", "Triceps", weight = 0, reps = 12, sets = 3)
            )
        ),
        difficulty = "Beginner"
    )

    val fullbodyIntermediate = PremadeWorkout(
        Workout(
            id = "fullbody_intermediate",
            uid = "static",
            name = "Full Body Intermediate",
            description = "Intermediate full-body workout with barbell, dumbbell, and machine exercises. A step above basic exercises, this utilizes common compound exercises for optimal training of all major muscles",
            days = listOf("Monday", "Wednesday", "Friday"),
            exercises = listOf(
                Exercise("Barbell Squat", "Legs", weight = 50, reps = 8, sets = 4),
                Exercise("Barbell Bench Press", "Chest", weight = 40, reps = 8, sets = 4),
                Exercise("Bent-Over Dumbbell Row", "Back", weight = 20, reps = 10, sets = 3),
                Exercise("Standing Overhead Press", "Shoulders", weight = 30, reps = 8, sets = 3),
                Exercise("Tricep Dips (Weighted Optional)", "Triceps", weight = 0, reps = 10, sets = 3)
            )
        ),
        difficulty = "Intermediate"
    )

    val fullbodyAdvanced = PremadeWorkout(
        Workout(
            id = "fullbody_advanced",
            uid = "static",
            name = "Fullbody Advanced",
            description = "Advanced full-body workout combining heavy compound lifts and isolation exercises. A balanced approach to target all major muscle groups for strength and hypertrophy.",
            days = listOf("Monday", "Wednesday", "Friday"),
            exercises = listOf(
                Exercise("Barbell Back Squat", "Legs", weight = 80, reps = 6, sets = 4),
                Exercise("Deadlift", "Back", weight = 100, reps = 5, sets = 4),
                Exercise("Barbell Bench Press", "Chest", weight = 60, reps = 6, sets = 4),
                Exercise("Standing Overhead Press", "Shoulders", weight = 40, reps = 6, sets = 4),
                Exercise("Weighted Tricep Dips", "Triceps", weight = 20, reps = 10, sets = 3)
            )
        ),
        difficulty = "Advanced"
    )
}