package com.example.fitquest.module6and7.dataclass

import com.example.fitquest.module6and7.functions.getDayOfWeekFromTimestamp

data class WeeklyWorkoutData(
    val completedDays: List<String>,
    val completedCount: Int,
    val totalVolume: Double,
    val averageVolume: Double,
    val logsThisWeek: List<WorkoutLog>
)

fun getWeeklyWorkoutData(
    workoutLogs: List<WorkoutLog>,
    startOfWeek: Long,
    endOfWeek: Long
): WeeklyWorkoutData {
    val logsThisWeek = workoutLogs.filter {
        it.completed && it.timestamp in startOfWeek..endOfWeek
    }

    val completedDays = logsThisWeek
        .map { getDayOfWeekFromTimestamp(it.timestamp) }
        .distinct()

    val totalVolume = logsThisWeek.sumOf { log ->
        log.completedExercises.sumOf { exercise ->
            exercise.setsCompleted * exercise.reps * exercise.weight
        }
    }

    val averageVolume = if (logsThisWeek.isNotEmpty()) {
        totalVolume //logsThisWeek.size
    } else 0.0

    return WeeklyWorkoutData(
        completedDays = completedDays,
        completedCount = completedDays.size,
        totalVolume = totalVolume,
        averageVolume = averageVolume,
        logsThisWeek = logsThisWeek
    )
}