package com.example.fitquest.module6and7.functions

import android.icu.text.SimpleDateFormat
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import java.util.Calendar
import java.util.Date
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
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.SUNDAY
        timeZone = TimeZone.getTimeZone("Asia/Manila")

        // Start of week (Sunday 00:00:00)
        set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val startOfWeek = calendar.timeInMillis

    // End of week (Saturday 23:59:59)
    calendar.add(Calendar.DAY_OF_WEEK, 6)
    calendar.set(Calendar.HOUR_OF_DAY, 23)
    calendar.set(Calendar.MINUTE, 59)
    calendar.set(Calendar.SECOND, 59)
    calendar.set(Calendar.MILLISECOND, 999)
    val endOfWeek = calendar.timeInMillis

    return Pair(startOfWeek, endOfWeek)
}

fun getDayOfWeekFromTimestamp(millis: Long): String {
    return SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(millis))
}

fun getCurrentWeekId(): String {
    val calendar = Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.SUNDAY
    }
    val year = calendar.get(Calendar.YEAR)
    val week = calendar.get(Calendar.WEEK_OF_YEAR)
    return "$year-W$week"
}

fun isEndOfWeek(): Boolean {
    val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    return currentDay == Calendar.SUNDAY || currentDay == Calendar.MONDAY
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

fun getMuscleStrengthDistribution(workoutLogs: List<WorkoutLog>): Map<String, Float> {
    val muscleGroups = listOf("Back", "Chest", "Arms", "Shoulders", "Legs")
    val muscleVolumes = mutableMapOf<String, Int>()

    workoutLogs.forEach { log ->
        log.completedExercises.forEach { exercise ->
            val volume = exercise.setsCompleted * exercise.reps * exercise.weight
            muscleVolumes[exercise.muscleGroup] =
                (muscleVolumes.getOrDefault(exercise.muscleGroup, 0) + volume).toInt()
        }
    }

    // Find max volume to normalize
    val maxVolume = muscleVolumes.values.maxOrNull()?.toFloat() ?: 1f

    // Return normalized scores (0-100)
    return muscleGroups.associateWith { muscle ->
        val volume = muscleVolumes[muscle]?.toFloat() ?: 0f
        (volume / maxVolume * 100f).coerceIn(0f, 100f)
    }
}