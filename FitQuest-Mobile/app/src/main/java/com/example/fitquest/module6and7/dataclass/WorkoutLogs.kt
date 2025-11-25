package com.example.fitquest.module6and7.dataclass

import java.util.UUID


data class WorkoutLog(
    val id: String = UUID.randomUUID().toString(),
    val uid: String = "",
    val workoutId: String = "",
    val workoutName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val completedExercises: List<CompletedExercise> = emptyList(),
    val completed: Boolean = false
)

data class CompletedExercise(
    val name: String = "",
    val muscleGroup: String = "",
    val setsCompleted: Int = 0,
    val totalSets: Int = 0,
    val reps: Int = 0,
    val weight: Double = 0.0
)
