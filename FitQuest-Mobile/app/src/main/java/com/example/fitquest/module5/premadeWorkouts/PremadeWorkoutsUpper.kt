package com.example.fitquest.module5.premadeWorkouts

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout

//Kani siya na workouts is twins sa PremadeWorkoutsLower, upper lower split ni siya
object PremadeWorkoutsUpper {

    val upperBasic = PremadeWorkout(
        Workout(
            id = "upper_basic",
            uid = "static",
            name = "Upper Body Basic",
            description = "Beginner upper body workout using machines and light dumbbells. Focuses on the major upper body muscle groups with a huge emphasis on safety through the majority of machine exercises.",
            days = listOf("Monday", "Thursday"),
            exercises = listOf(
                Exercise("Machine Chest Press", "Chest", weight = 10, reps = 12, sets = 3),
                Exercise("Seated Row Machine", "Back", weight = 10, reps = 12, sets = 3),
                Exercise("Seated Shoulder Press Machine", "Shoulders", weight = 10, reps = 10, sets = 3),
                Exercise("Dumbbell Bicep Curls", "Biceps", weight = 10, reps = 12, sets = 3),
                Exercise("Tricep Rope Pushdown", "Triceps", weight = 10, reps = 12, sets = 3)
            )
        ),
        difficulty = "Beginner"
    )

    val upperIntermediate = PremadeWorkout(
        Workout(
            id = "upper_intermediate",
            uid = "static",
            name = "Upper Body Intermediate",
            description = "Intermediate upper body workout with barbell and dumbbell lifts mixed with bodyweight exercises.",
            days = listOf("Monday", "Thursday"),
            exercises = listOf(
                Exercise("Barbell Bench Press", "Chest", weight = 20, reps = 8, sets = 4),
                Exercise("Barbell Bent-Over Row", "Back", weight = 20, reps = 8, sets = 4),
                Exercise("Standing Overhead Press", "Shoulders", weight = 20, reps = 8, sets = 3),
                Exercise("Dumbbell Bicep Curls", "Biceps", weight = 15, reps = 10, sets = 3),
                Exercise("Tricep Dips (Weighted Optional)", "Triceps", weight = 0, reps = 10, sets = 3)
            )
        ),
        difficulty = "Intermediate"
    )

    val upperAdvanced = PremadeWorkout(
        Workout(
            id = "upper_advanced",
            uid = "static",
            name = "Upper Body Advanced",
            description = "Advanced upper body workout with heavy compounds and isolation exercises. A balanced approach to upper body training by applying concepts of progressive overload in the compound exercises.",
            days = listOf("Monday", "Thursday"),
            exercises = listOf(
                Exercise("Barbell Bench Press", "Chest", weight = 40, reps = 6, sets = 4),
                Exercise("Barbell Bent-Over Row", "Back", weight = 30, reps = 6, sets = 4),
                Exercise("Standing Overhead Press", "Shoulders", weight = 25, reps = 6, sets = 4),
                Exercise("Barbell Bicep Curls", "Biceps", weight = 25, reps = 10, sets = 3),
                Exercise("Weighted Tricep Dips", "Triceps", weight = 20, reps = 10, sets = 3)
            )
        ),
        difficulty = "Advanced"
    )

}