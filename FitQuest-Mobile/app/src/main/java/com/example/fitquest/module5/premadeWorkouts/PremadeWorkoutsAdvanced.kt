package com.example.fitquest.module5.premadeWorkouts

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout

//I think gets na nimo unsay pattern, ang workouts ipa butang nako diri is agad sa name so kani is advanced
object PremadeWorkoutsAdvanced {

    val pushDayAdvanced = PremadeWorkout(
        Workout(
            id = "ppl_pushDay_advanced",
            uid = "static",
            name = "Push Day Advanced",
            description = "Advanced push workout for chest, shoulders, and triceps with heavy compound lifts and isolation work.",
            days = listOf("Monday", "Thursday"),
            exercises = listOf(
                Exercise("Barbell Bench Press", "Chest", weight = 60, reps = 6, sets = 4),
                Exercise("Incline Dumbbell Press", "Chest", weight = 25, reps = 8, sets = 3),
                Exercise("Standing Overhead Press", "Shoulders", weight = 40, reps = 6, sets = 4),
                Exercise("Dumbbell Lateral Raises", "Shoulders", weight = 12, reps = 12, sets = 3),
                Exercise("Weighted Tricep Dips", "Triceps", weight = 20, reps = 10, sets = 3)
            )
        ),
        difficulty = "Advanced"
    )

    val pullDayAdvanced = PremadeWorkout(
        Workout(
            id = "ppl_pullDay_advanced",
            uid = "static",
            name = "Pull Day Advanced",
            description = "Advanced back and biceps workout with heavy compound lifts and isolation exercises.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Deadlift", "Back", weight = 100, reps = 5, sets = 4),
                Exercise("Barbell Bent-Over Row", "Back", weight = 50, reps = 8, sets = 4),
                Exercise("Pull-Ups (Weighted)", "Back", weight = 15, reps = 8, sets = 3),
                Exercise("Seated Cable Row", "Back", weight = 40, reps = 10, sets = 3),
                Exercise("Barbell Bicep Curls", "Biceps", weight = 25, reps = 10, sets = 3)
            )
        ),
        difficulty = "Advanced"
    )

    val legDayAdvanced = PremadeWorkout(
        Workout(
            id = "ppl_legDay_advanced",
            uid = "static",
            name = "Leg Day Advanced",
            description = "Advanced leg workout focusing on strength, hypertrophy, and stability with compound lifts.",
            days = listOf("Wednesday", "Saturday"),
            exercises = listOf(
                Exercise("Barbell Back Squat", "Legs", weight = 80, reps = 6, sets = 4),
                Exercise("Romanian Deadlift", "Hamstrings", weight = 60, reps = 8, sets = 3),
                Exercise("Leg Press", "Legs", weight = 100, reps = 10, sets = 4),
                Exercise("Walking Lunges (Weighted)", "Legs", weight = 20, reps = 12, sets = 3),
                Exercise("Standing Calf Raises", "Calves", weight = 40, reps = 15, sets = 3)
            )
        ),
        difficulty = "Advanced"
    )

}