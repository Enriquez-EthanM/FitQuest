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
            description = "Beginner workout focused on the lower body, This workout primarily targets the major muscles in the legs, coupled with isolation exercises. The use of machines provides safety and allows beginners to familiarize themselves with the movements most common with leg exercises.",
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
            description = "Intermediate lower body workout that utilizes barbell, dumbbell, and machine exercises. The increase in weight allows for a simple linear progression with difficulty.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Barbell Back Squat", "Legs", weight = 20, reps = 8, sets = 4),
                Exercise("Romanian Deadlift", "Hamstrings", weight = 20, reps = 8, sets = 3),
                Exercise("Leg Press", "Legs", weight = 30, reps = 10, sets = 4),
                Exercise("Walking Lunges (Weighted)", "Legs", weight = 15, reps = 12, sets = 3),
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
            description = "Advanced lower body workout with heavy compound lifts and isolation for legs and calves. Heavier weights are used to simulate diffuculty and apply the concept of progressive overload.",
            days = listOf("Tuesday", "Friday"),
            exercises = listOf(
                Exercise("Barbell Back Squat", "Legs", weight = 40, reps = 6, sets = 4),
                Exercise("Romanian Deadlift", "Hamstrings", weight = 30, reps = 8, sets = 3),
                Exercise("Leg Press", "Legs", weight = 60, reps = 10, sets = 4),
                Exercise("Walking Lunges (Weighted)", "Legs", weight = 25, reps = 12, sets = 3),
                Exercise("Standing Calf Raises", "Calves", weight = 40, reps = 15, sets = 3)
            )
        ),
        difficulty = "Advanced"
    )

}