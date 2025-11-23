package com.example.fitquest.module6and7.dataclass

import androidx.annotation.OptIn
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import com.example.fitquest.module6and7.functions.getCurrentWeekBounds
import com.patrykandpatrick.vico.core.extension.sumOf

data class WeeklyVolumeDataPoint(
    val weekLabel: String,
    val volume: Double,
    val workoutCount: Int
)


@OptIn(UnstableApi::class)
fun getWeeklyVolumeData(logs: List<WorkoutLog>): List<Float> {
    val (startOfWeek, endOfWeek) = getCurrentWeekBounds()

    // Filter to ONLY this week's completed workouts
    val thisWeeksLogs = logs.filter {
        it.completed && it.timestamp in startOfWeek..endOfWeek
    }

    // If no workouts this week, return empty list
    if (thisWeeksLogs.isEmpty()) {
        Log.d("WeeklyChart", "No workouts logged this week yet")
        return emptyList()
    }

    // Calculate volume for each workout
    val volumes = thisWeeksLogs.map { log ->
        log.completedExercises.sumOf {
            (it.weight * it.reps * it.setsCompleted).toFloat()
        }
    }

    Log.d("WeeklyChart", "This week: ${thisWeeksLogs.size} workouts, volumes: $volumes")
    return volumes
}