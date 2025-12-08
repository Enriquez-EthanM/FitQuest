package com.example.fitquest.module5.premadeWorkouts

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout


//Kani dot ilisi ni og something basic na workout e cross ref sa ai og articles naa sa google
object PremadeWorkoutsBasic {

    val pushDayBasic = PremadeWorkout(
        Workout(
            id = "ppl_pushDay_basic",
            uid = "static",
            name = "Push Day Basic",
            description = "Beginner chest, shoulder, and triceps workout focused on safe pushing movements.",
            days = listOf("Monday", "Thursday"),
            exercises = listOf(
                Exercise("Incline Dumbbell Press", "Chest", weight = 0, reps = 10, sets = 3),
                Exercise("Machine Chest Press", "Chest", weight = 0, reps = 12, sets = 3),
                Exercise("Seated Shoulder Press Machine", "Shoulders", weight = 0, reps = 10, sets = 3),
                Exercise("Dumbbell Lateral Raises", "Shoulders", weight = 0, reps = 12, sets = 3),
                Exercise("Tricep Rope Pushdown", "Triceps", weight = 0, reps = 12, sets = 3)
            )
        ),
        difficulty = "Beginner"
    )

    val pullDayBasic = PremadeWorkout(
        Workout(
            id = "ppl_pullDay_basic",
            uid = "static",
            name = "Pull Day Basic",
            description = "Beginner back and biceps workout using safe, beginner-level pulling movements.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Lat Pulldown", "Back", weight = 0, reps = 12, sets = 3),
                Exercise("Seated Cable Row", "Back", weight = 0, reps = 12, sets = 3),
                Exercise("Machine Back Extension", "Back", weight = 0, reps = 12, sets = 3),
                Exercise("Dumbbell Bicep Curls", "Biceps", weight = 0, reps = 12, sets = 3),
                Exercise("Hammer Curls", "Biceps", weight = 0, reps = 12, sets = 3)
            )
        ),
        difficulty = "Beginner"
    )

    val legDayBasic = PremadeWorkout(
        Workout(
            id = "ppl_legDay_basic",
            uid = "static",
            name = "Leg Day Basic",
            description = "Beginner-friendly leg workout focusing on strength and stability with safe movements.",
            days = listOf("Wednesday", "Saturday"),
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

}
