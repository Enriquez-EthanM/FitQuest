package com.example.fitquest.module5.premadeWorkouts

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout

//Kani pud dot ilisi ni og intermediate na workout e cross ref sa ai og articles naa sa google
object PremadeWorkoutsIntermediate {

    val pushDayIntermediate = PremadeWorkout(
        Workout(
            id = "ppl_pushDay_intermediate",
            uid = "static",
            name = "Push Day Intermediate",
            description = "Intermediate push workout for chest, shoulders, and triceps with barbell and dumbbell lifts.",
            days = listOf("Monday", "Thursday"),
            exercises = listOf(
                Exercise("Barbell Bench Press", "Chest", weight = 20, reps = 8, sets = 4),
                Exercise("Standing Overhead Press", "Shoulders", weight = 220, reps = 6, sets = 4),
                Exercise("Incline Dumbbell Press", "Chest", weight = 25, reps = 10, sets = 3),
                Exercise("Dumbbell Lateral Raises", "Shoulders", weight = 10, reps = 12, sets = 3),
                Exercise("Tricep Dips (Weighted Optional)", "Triceps", weight = 0, reps = 10, sets = 3)
            )
        ),
        difficulty = "Intermediate"
    )

    val pullDayIntermediate = PremadeWorkout(
        Workout(
            id = "ppl_pullDay_intermediate",
            uid = "static",
            name = "Pull Day Intermediate",
            description = "Intermediate back and biceps workout with heavier compound lifts.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Barbell Bent-Over Row", "Back", weight = 20, reps = 8, sets = 4),
                Exercise("Lat Pulldown", "Back", weight = 25, reps = 10, sets = 3),
                Exercise("Seated Cable Row", "Back", weight = 20, reps = 10, sets = 3),
                Exercise("Barbell Bicep Curls", "Biceps", weight = 0, reps = 10, sets = 3)
            )
        ),
        difficulty = "Intermediate"
    )

    val legDayIntermediate = PremadeWorkout(
        Workout(
            id = "ppl_legDay_intermediate",
            uid = "static",
            name = "Leg Day Intermediate",
            description = "Intermediate leg workout with more compound lifts and added volume.",
            days = listOf("Wednesday", "Saturday"),
            exercises = listOf(
                Exercise("Barbell Back Squat", "Legs", weight = 30, reps = 6, sets = 4),
                Exercise("Hip Hinge", "Hamstrings", weight = 20, reps = 8, sets = 3),
                Exercise("Leg Press", "Legs", weight = 40, reps = 12, sets = 3),
                Exercise("Walking Lunges (Weighted)", "Legs", weight = 10, reps = 12, sets = 3),
                Exercise("Standing Calf Raises", "Calves", weight = 40, reps = 15, sets = 3)
            )
        ),
        difficulty = "Intermediate"
    )

}