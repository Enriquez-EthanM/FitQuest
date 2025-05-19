package com.example.fitquest.module7.dataclass

import java.util.UUID

data class WorkoutLog(
    val id: String = UUID.randomUUID().toString(),
    val uid: String = "",
    val workoutId: String = "",
    val workoutName: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val completedExercises: List<CompletedExercise> = emptyList(),
    val isCompleted: Boolean = false
)

data class CompletedExercise(
    val name: String,
    val setsCompleted: Int,
    val totalSets: Int
)