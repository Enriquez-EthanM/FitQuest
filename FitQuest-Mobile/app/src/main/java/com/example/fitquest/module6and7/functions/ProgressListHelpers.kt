package com.example.fitquest.module6and7.functions

import android.icu.text.SimpleDateFormat
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import com.patrykandpatrick.vico.core.extension.sumOf
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

fun getStartOfWeekMillis(): Long {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return calendar.timeInMillis
}

fun getEndOfWeekMillis(): Long {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        add(Calendar.DAY_OF_WEEK, 6)
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }
    return calendar.timeInMillis
}

fun millisToDayOfWeek(millis: Long): String {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = millis
    }
    return SimpleDateFormat("EEEE", Locale.getDefault()).format(calendar.time)
}

fun getCurrentWeekBounds(): Pair<Long, Long> {
    val calendar = Calendar.getInstance()
    calendar.firstDayOfWeek = Calendar.SUNDAY
    calendar.timeZone = TimeZone.getTimeZone("Asia/Manila")

    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
    val startOfWeek = calendar.timeInMillis

    calendar.add(Calendar.DAY_OF_WEEK, 6)
    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    calendar.set(Calendar.SECOND, 59)
    calendar.set(Calendar.MILLISECOND, 999)
    val endOfWeek = calendar.timeInMillis

    return Pair(startOfWeek, endOfWeek)
}

fun getDayOfWeekFromTimestamp(timestamp: Long): String {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Manila"))
    calendar.timeInMillis = timestamp
    return SimpleDateFormat("EEEE", Locale.getDefault()).format(calendar.time)
}


fun calculateAttendanceRate(
    workouts: List<Workout>,
    workoutLogs: List<WorkoutLog>,
    startOfWeek: Long,
    endOfWeek: Long,
    attendanceGoal: Int
): Int {
    val completedDays = workoutLogs
        .filter { it.timestamp in startOfWeek..endOfWeek && it.completed }
        .map { millisToDayOfWeek(it.timestamp) }
        .distinct()

    if (attendanceGoal <= 0) return 0

    return ((completedDays.size.toFloat() / attendanceGoal) * 100).toInt().coerceIn(0, 100)
}

fun calculateStrengthScore(
    workouts: List<Workout>,
    workoutLogs: List<WorkoutLog>,
    endOfWeek: Long
): Int {
    // Get all completed logs up to current week's end
    val allCompletedLogs = workoutLogs.filter { it.timestamp <= endOfWeek && it.completed }

    var totalWeightLifted = 0.0
    var totalSets = 0

    allCompletedLogs.forEach { log ->
        val workout = workouts.find { it.id == log.workoutId } ?: return@forEach

        log.completedExercises.forEach { completed ->
            val exercise = workout.exercises.find { it.name.equals(completed.name, ignoreCase = true) }
            if (exercise != null) {
                // progression tracking by volume lifted
                //calculate the volume by weight multiplied by how many reps and multiply it by sets(weght * reps) * sets
                val volumeForSet = (completed.weight * completed.reps) * completed.setsCompleted
                totalWeightLifted += volumeForSet
                totalSets += completed.setsCompleted
            }
        }
    }

    if (totalSets == 0) return 0

    // calculate average volume per set
    val averageVolumePerSet = totalWeightLifted / totalSets
    // 1000 volume per set should? be a good benchmark for 100% I think
    val strengthScore = (averageVolumePerSet / 1000f) * 100

    return strengthScore.toInt().coerceIn(0, 100)
}

fun calculateConsistencyScore(
    totalWeeksTracked: Int,
    missedWorkoutWeeks: Int
): Int {
    if (totalWeeksTracked == 0) return 0

    val weeksMet = totalWeeksTracked - missedWorkoutWeeks
    val consistency = (weeksMet.toFloat() / totalWeeksTracked) * 100

    return consistency.toInt().coerceIn(0, 100)
}

fun metAttendanceGoalThisWeek(//Tracker for attendance goal and actual attendance
    workoutLogs: List<WorkoutLog>,
    startOfWeek: Long,
    endOfWeek: Long,
    attendanceGoal: Int
): Boolean {
    val completedDays = workoutLogs
        .filter { it.timestamp in startOfWeek..endOfWeek && it.completed }
        .map { millisToDayOfWeek(it.timestamp) }
        .distinct()

    return completedDays.size >= attendanceGoal
}

fun calculatePlateauScore(strengthScores: Map<String, Int>): Int {
    val sortedWeeklyScores = strengthScores.toSortedMap().values.toList()

    if (sortedWeeklyScores.size < 4) return 100 // not enough data

    val recentChanges = sortedWeeklyScores
        .takeLast(4)
        .zipWithNext()
        .map { (prev, next) ->
            val change = ((next - prev).toFloat() / maxOf(prev, 1)) * 100f
            change
        }

    val plateauDetected = recentChanges.all { it < 5f }

    return if (plateauDetected) 0 else 100
}


fun getWeeklyVolumeData(logs: List<WorkoutLog>): List<Float> {
    val calendar = Calendar.getInstance()
    val volumeByWeek = mutableMapOf<Int, Float>()

    logs.filter { it.completed }.forEach { log ->
        calendar.timeInMillis = log.timestamp
        val weekNumber = calendar.get(Calendar.WEEK_OF_YEAR)
        val volume = log.completedExercises.sumOf {
            (it.weight * it.reps * it.setsCompleted).toFloat()
        }
        volumeByWeek[weekNumber] = volumeByWeek.getOrDefault(weekNumber, 0f) + volume
    }

    // Sorted by week number
    return volumeByWeek.toSortedMap().values.toList()
}

fun findStrongestMuscleGroup(workoutLogs: List<WorkoutLog>):String? {
    val muscleGroupTotals = mutableMapOf<String, Double>()

    workoutLogs.forEach { logs ->
        logs.completedExercises.forEach { exercise ->
            val totalWeightForExercise = exercise.weight * exercise.setsCompleted
            muscleGroupTotals[exercise.muscleGroup] =
                (muscleGroupTotals[exercise.muscleGroup] ?: 0.0) + totalWeightForExercise
        }
    }
        return muscleGroupTotals.maxByOrNull { it.value }?.key
}

fun getMuscleStrengthDistribution(workoutLogs: List<WorkoutLog>): Map<String, Float> {
    val totals = mutableMapOf<String, Float>()

    workoutLogs.forEach { log ->
        log.completedExercises.forEach { ex ->
            totals[ex.muscleGroup] =
                (totals[ex.muscleGroup] ?: 0f) + (ex.weight * ex.setsCompleted).toFloat()
        }
    }

    // Normalize to 100%
    val maxVal = totals.maxOfOrNull { it.value } ?: 1f
    return totals.mapValues { (it.value / maxVal) * 100f }
}