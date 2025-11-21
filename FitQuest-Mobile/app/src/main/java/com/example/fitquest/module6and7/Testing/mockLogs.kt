package com.example.fitquest.module6and7.Testing

import com.example.fitquest.module6and7.dataclass.WorkoutLog
import com.example.fitquest.module6and7.dataclass.CompletedExercise
import java.util.UUID
import kotlin.system.*

val mockWorkoutLogs = listOf(
    WorkoutLog(
        workoutName = "Push Day",
        completedExercises = listOf(
            CompletedExercise(
                name = "Bench Press",
                muscleGroup = "Chest",
                weight = 60.0,
                setsCompleted = 4,
                totalSets = 4,
                reps = 8
            ),
            CompletedExercise(
                name = "Shoulder Press",
                muscleGroup = "Shoulders",
                weight = 30.0,
                setsCompleted = 3,
                totalSets = 3,
                reps = 8
            ),
            CompletedExercise(
                name = "Tricep Pushdown",
                muscleGroup = "Arms",
                weight = 15.0,
                setsCompleted = 3,
                totalSets = 3,
                reps = 12
            )
        ),
        completed = true
    ),

    WorkoutLog(
        workoutName = "Pull Day",
        completedExercises = listOf(
            CompletedExercise(
                name = "Barbell Row",
                muscleGroup = "Back",
                weight = 55.0,
                setsCompleted = 4,
                totalSets = 4,
                reps = 8
            ),
            CompletedExercise(
                name = "Deadlift",
                muscleGroup = "Back",
                weight = 100.0,
                setsCompleted = 3,
                totalSets = 3,
                reps = 5
            ),
            CompletedExercise(
                name = "Bicep Curl",
                muscleGroup = "Arms",
                weight = 12.0,
                setsCompleted = 3,
                totalSets = 3,
                reps = 10
            )
        ),
        completed = true
    ),

    WorkoutLog(
        workoutName = "Leg Day",
        completedExercises = listOf(
            CompletedExercise(
                name = "Squat",
                muscleGroup = "Legs",
                weight = 80.0,
                setsCompleted = 4,
                totalSets = 4,
                reps = 6
            ),
            CompletedExercise(
                name = "Leg Press",
                muscleGroup = "Legs",
                weight = 150.0,
                setsCompleted = 3,
                totalSets = 3,
                reps = 10
            )
        ),
        completed = true
    )
)