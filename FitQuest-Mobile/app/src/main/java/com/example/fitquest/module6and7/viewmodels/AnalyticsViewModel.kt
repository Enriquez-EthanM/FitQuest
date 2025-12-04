package com.example.fitquest.module6and7.viewmodels

import androidx.annotation.OptIn
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import com.example.fitquest.module6and7.dataclass.WeeklyWorkoutData
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import com.example.fitquest.module6and7.functions.getCurrentWeekBounds
import com.example.fitquest.module6and7.functions.getCurrentWeekId
import com.example.fitquest.module6and7.functions.getDayOfWeekFromTimestamp
import com.example.fitquest.module6and7.functions.millisToDayOfWeek
import com.example.fitquest.viewmodels.UserViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class AnalyticsUiState(
    val weeklyData: WeeklyWorkoutData = WeeklyWorkoutData.empty(),
    val weeklyVolume: List<Double> = emptyList(),
    val attendanceRate: Float = 0f,
    val strengthScore: Float = 0f,
    val consistencyScore: Float = 0f,
    val plateauScore: Float = 0f,
    val muscleScores: Map<String, Float> = emptyMap()
)

class AnalyticsViewModel(
    private val workoutLogViewModel: WorkoutLogViewModel,
    private val userViewModel: UserViewModel,
) : ViewModel() {

    //loading state
    private val _isLoadingAnalytics = MutableStateFlow(false)
    val isLoadingAnalytics: StateFlow<Boolean> = _isLoadingAnalytics.asStateFlow()

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState = _uiState.asStateFlow()

    //All weekly data used in strength scores and weekly strength score graph
    private val _weeklyData = MutableStateFlow(WeeklyWorkoutData.empty())
    val weeklyData = _weeklyData.asStateFlow()

    private fun getStartAndEndOfCurrentWeek(): Pair<Long, Long> {
        return getCurrentWeekBounds()
    }

    //periodic updates to these values
    // Call this periodically or whenever you fetch new logs
    //track week bounds and current week
    private val _currentWeekId = MutableStateFlow(getCurrentWeekId())
    val currentWeekId: StateFlow<String> = _currentWeekId.asStateFlow()

    private val _currentWeekBounds = MutableStateFlow(getCurrentWeekBounds())
    val currentWeekBounds: StateFlow<Pair<Long, Long>> = _currentWeekBounds.asStateFlow()

    fun updateWeek() {
        val newWeekId = getCurrentWeekId()
        if (newWeekId != _currentWeekId.value) {
            _currentWeekId.value = newWeekId
            _currentWeekBounds.value = getCurrentWeekBounds()
        }
    }

    //State holder for attendance Score
    private val _attendanceRate = MutableStateFlow(0f)
    val attendanceRate = _attendanceRate.asStateFlow()

    //state holder for metAttendanceGoal boolean
    private val _metAttendanceGoal = MutableStateFlow(false)
    val metAttendanceGoal: StateFlow<Boolean> = _metAttendanceGoal.asStateFlow()

    //State holder for Strength Score
    private val _strengthScore = MutableStateFlow(0f)
    val strengthScore = _strengthScore.asStateFlow()

    //state holder for consistency score
    private val _consistencyScore = MutableStateFlow(0f)
    val consistencyScore = _consistencyScore.asStateFlow()

    //state holder for plateau score
    private val _plateauScore = MutableStateFlow(0f)
    val plateauScore: StateFlow<Float> = _plateauScore.asStateFlow()

    //For Spider Chart
    private val _muscleScores = MutableStateFlow<Map<String, Float>>(emptyMap())
    val muscleScores: StateFlow<Map<String, Float>> = _muscleScores.asStateFlow()

    private val _muscleStrengthDistribution = MutableStateFlow<Map<String, Float>>(emptyMap())
    val muscleStrengthDistribution = _muscleStrengthDistribution.asStateFlow()

    //weeklyVolume state holder
    private val _weeklyVolume = MutableStateFlow<List<Float>>(emptyList())
    val weeklyVolume: StateFlow<List<Float>> = _weeklyVolume.asStateFlow()

    class AnalyticsViewModelFactory(
        private val workoutLogViewModel: WorkoutLogViewModel,
        private val userViewModel: UserViewModel
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AnalyticsViewModel(workoutLogViewModel, userViewModel) as T
        }
    }

    //here compute all analytics
    fun computeAnalytics(
        workout: List<Workout>,
        workoutLogs: List<WorkoutLog>,
        attendanceGoal: Int,
        totalWeeksTracked: Int,
        missedWorkoutWeeks: Int,
        strengthScoresMap: Map<String, Int>
    ) {
        viewModelScope.launch {
            _isLoadingAnalytics.value = true
            computeMuscleStrengthDistribution(workoutLogs)
            computeWeeklyWorkoutData(workoutLogs)
            updateAttendanceGoalStatus(workoutLogs, attendanceGoal)
            computeAttendanceRate(workoutLogs, attendanceGoal)
            computeStrengthScore(workout, workoutLogs)
            computeConsistencyScore(totalWeeksTracked, missedWorkoutWeeks)
            computePlateauScore(strengthScoresMap)
            computeWeeklyVolume(workoutLogs)
            //if I add more computations put them here
            //-ethan

            _isLoadingAnalytics.value = false
        }
    }
    //ALL COMPUTATION FUNCTIONS PUT HERE
    //Attendance Rate calculation function
    fun computeAttendanceRate(workoutLogs: List<WorkoutLog>, attendanceGoal: Int) {
        val (startOfWeek, endOfWeek) = _currentWeekBounds.value
        val completedDays = workoutLogs
            .filter { it.timestamp in startOfWeek..endOfWeek && it.completed }
            .map { millisToDayOfWeek(it.timestamp) }
            .distinct()

        val rate = if (attendanceGoal <= 0) 0f
        else (completedDays.size.toFloat() / attendanceGoal * 100f).coerceIn(0f, 100f)

        _attendanceRate.value = rate
    }

    //Strength Score calculation function
    //function to check the strength score every week and update it for changes
    fun computeStrengthScore(workouts: List<Workout>, workoutLogs: List<WorkoutLog>) {
        val (_, endOfWeek) = _currentWeekBounds.value
        val score = calculateStrengthScore(workouts, workoutLogs, endOfWeek)
        _strengthScore.value = score.toFloat()
    }

    //attendanceGoal checker function
    fun metAttendanceGoalThisWeek(workoutLogs: List<WorkoutLog>, attendanceGoal: Int): Boolean {
        val (startOfWeek, endOfWeek) = _currentWeekBounds.value

        val completedDays = workoutLogs
            .filter { it.timestamp in startOfWeek..endOfWeek && it.completed }
            .map { millisToDayOfWeek(it.timestamp) }
            .distinct()

        return completedDays.size >= attendanceGoal
    }

    //update attendance goal status function
    fun updateAttendanceGoalStatus(workoutLogs: List<WorkoutLog>, attendanceGoal: Int) {
        val (startOfWeek, endOfWeek) = _currentWeekBounds.value

        val completedDays = workoutLogs
            .filter { it.timestamp in startOfWeek..endOfWeek && it.completed }
            .map { millisToDayOfWeek(it.timestamp) }
            .distinct()

        _metAttendanceGoal.value = completedDays.size >= attendanceGoal
    }

    //Pure calculation fucntion
    private fun calculateStrengthScore(
        workouts: List<Workout>,
        workoutLogs: List<WorkoutLog>,
        endOfWeek: Long
    ): Int {
        val allCompletedLogs = workoutLogs.filter { it.timestamp <= endOfWeek && it.completed }

        var totalWeightLifted = 0.0
        var totalSets = 0

        allCompletedLogs.forEach { log ->
            val workout = workouts.find { it.id == log.workoutId } ?: return@forEach

            log.completedExercises.forEach { completed ->
                val exercise = workout.exercises.find { it.name.equals(completed.name, ignoreCase = true) }
                if (exercise != null) {
                    val volumeForSet = (completed.weight * completed.reps) * completed.setsCompleted
                    totalWeightLifted += volumeForSet
                    totalSets += completed.setsCompleted
                }
            }
        }

        if (totalSets == 0) return 0
        val averageVolumePerSet = totalWeightLifted / totalSets
        return (averageVolumePerSet / 1000f * 100).toInt().coerceIn(0, 100)
    }

    //Consistency Score calculation function
    fun computeConsistencyScore(totalWeeksTracked: Int, missedWorkoutWeeks: Int) {
        val score = if (totalWeeksTracked == 0) 0f
        else ((totalWeeksTracked - missedWorkoutWeeks).toFloat() / totalWeeksTracked * 100f)
            .coerceIn(0f, 100f)
        _consistencyScore.value = score
    }

    //plateau score calculation fucntino here
    fun computePlateauScore(strengthScores: Map<String, Int>) {
        val sortedWeeklyScores = strengthScores.toSortedMap().values.toList()
        if(sortedWeeklyScores .size == 0 ){
            _plateauScore.value = 0f
            return
        }

        val score = if (sortedWeeklyScores.size > 8) 100f
        else {
            val recentChanges = sortedWeeklyScores
                .takeLast(4)
                .zipWithNext()
                .map { (prev, next) ->
                    val change = ((next - prev).toFloat() / maxOf(prev, 1)) * 100f
                    change
                }

            val plateauDetected = recentChanges.all { it < 5f }
            if (plateauDetected) 0f else 100f
        }

        _plateauScore.value = score
    }

    //Weekly data
    fun computeWeeklyWorkoutData(workoutLogs: List<WorkoutLog>) {
        val (startOfWeek, endOfWeek) = _currentWeekBounds.value
        val weeklyData = getWeeklyWorkoutData(workoutLogs, startOfWeek, endOfWeek)
        _weeklyData.value = weeklyData
    }

    private fun getWeeklyWorkoutData(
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
            totalVolume / logsThisWeek.size   // Corrected version
        } else 0.0

        return WeeklyWorkoutData(
            completedDays = completedDays,
            completedCount = completedDays.size,
            totalVolume = totalVolume,
            averageVolume = averageVolume,
            logsThisWeek = logsThisWeek
        )
    }

    //weekly volume computation
    fun computeWeeklyVolume(workoutLogs: List<WorkoutLog>) {
        val (startOfWeek, endOfWeek) = _currentWeekBounds.value

        // Only logs completed this week
        val logsThisWeek =
            workoutLogs.filter { it.completed && it.timestamp in startOfWeek..endOfWeek }

        // Compute total volume for each log
        val weeklyVolumes = logsThisWeek.map { log ->
            log.completedExercises.sumOf { it.setsCompleted * it.reps * it.weight }.toFloat()
        }

        // Update your state (can be part of _weeklyData or a separate flow)
        _weeklyData.value = WeeklyWorkoutData(
            completedDays = logsThisWeek.map { millisToDayOfWeek(it.timestamp) }.distinct(),
            completedCount = logsThisWeek.size,
            totalVolume = weeklyVolumes.sum().toDouble(),
            averageVolume = if (weeklyVolumes.isNotEmpty()) weeklyVolumes.average() else 0.0,
            logsThisWeek = logsThisWeek
        )
        // Optional: you can expose just the weeklyVolumes list if WeeklyBarChart needs it
        _weeklyVolume.value = weeklyVolumes
    }

    //For Spider Chart
    private fun computeMuscleStrengthDistribution(workoutLogs: List<WorkoutLog>) {
        _muscleScores.value = getMuscleStrengthDistribution(workoutLogs)

        _uiState.update { old ->
            old.copy(muscleScores = _muscleScores.value)
        }
    }

    @OptIn(UnstableApi::class)
    private fun getMuscleStrengthDistribution(workoutLogs: List<WorkoutLog>): Map<String, Float> {
        // Define the muscles you want to track
        val muscleGroups = listOf("Back", "Chest", "Arms", "Shoulders", "Legs")
        // Sum total volume per muscle group
        val muscleVolumes = mutableMapOf<String, Double>() // Use Double for precision

        workoutLogs.forEach { log ->
            log.completedExercises.forEach { exercise ->
                val volume = exercise.setsCompleted * exercise.reps * exercise.weight
                val current = muscleVolumes.getOrDefault(exercise.muscleGroup, 0.0)
                muscleVolumes[exercise.muscleGroup] = current + volume
            }
        }

        // Avoid division by zero
        val maxVolume = muscleVolumes.values.maxOrNull() ?: 1.0

        val result = muscleGroups.associateWith { muscle ->
            val volume = muscleVolumes[muscle] ?: 0.0
            val percent = (volume / maxVolume) * 100.0
            percent.toFloat().coerceIn(0f, 100f)
        }

        return result
    }

}


