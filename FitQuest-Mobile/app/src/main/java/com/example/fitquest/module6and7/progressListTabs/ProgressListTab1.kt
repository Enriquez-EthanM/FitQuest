package com.example.fitquest.module6and7.progressListTabs

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.getCurrentWeekId
import com.example.fitquest.module6and7.dataclass.WeeklyWorkoutData
import com.example.fitquest.module6and7.dataclass.getWeeklyVolumeData
import com.example.fitquest.module6and7.dataclass.getWeeklyWorkoutData
import com.example.fitquest.module6and7.functions.MuscleSpiderChart
import com.example.fitquest.module6and7.functions.ScoreCard
import com.example.fitquest.module6and7.functions.ScoreCardsSection_Grid
import com.example.fitquest.module6and7.functions.ScoreCardsSection_Stacked
import com.example.fitquest.module6and7.functions.SetAttendanceGoalDialog
import com.example.fitquest.module6and7.functions.WeeklyAttendanceSection
import com.example.fitquest.module6and7.functions.WeeklyBarChart
import com.example.fitquest.module6and7.functions.calculateAttendanceRate
import com.example.fitquest.module6and7.functions.calculateConsistencyScore
import com.example.fitquest.module6and7.functions.calculatePlateauScore
import com.example.fitquest.module6and7.functions.calculateStrengthScore
import com.example.fitquest.module6and7.functions.getCurrentWeekBounds
import com.example.fitquest.module6and7.functions.getMuscleStrengthDistribution
import com.example.fitquest.module6and7.functions.isEndOfWeek
import com.example.fitquest.module6and7.functions.metAttendanceGoalThisWeek
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.viewmodels.UserViewModel
import kotlinx.coroutines.delay

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeeklyProgressTab(
    user: User?,
    workoutViewModel: WorkoutViewModel,
    workoutLogViewModel: WorkoutLogViewModel,
    userViewModel: UserViewModel,
) {
    //All UI components found in ProgressList1Components.kt
    //ScoreCard Components found in ScoreCardComponents.kt
    //All computations and helpers found in PorgressListHelper
    val context = LocalContext.current
    val workouts = workoutViewModel.workouts
    val workoutLogs = workoutLogViewModel.logs
    var showGoalDialog by remember { mutableStateOf(false) }

    //week id tracker
    var currentWeekId by remember { mutableStateOf(getCurrentWeekId()) }

    //week boundaries
    val (startOfWeek, endOfWeek) = remember(currentWeekId) {
        getCurrentWeekBounds()
    }

    //tracker for week
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000) //checks by hte minute
            val newWeekId = getCurrentWeekId()
            if (newWeekId != currentWeekId) {
                Log.d("WeeklyChart", "Week changed from $currentWeekId to $newWeekId")
                currentWeekId = newWeekId
            }
        }
    }

    //computation of  weekly data(reset during sundays)
    val weeklyData by remember {
        derivedStateOf {
            if (workoutLogs.isNotEmpty()) {
                Log.d("WeeklyData", "Recomputing for week $currentWeekId")
                getWeeklyWorkoutData(workoutLogs, startOfWeek, endOfWeek)
            } else {
                WeeklyWorkoutData(
                    completedDays = emptyList(),
                    completedCount = 0,
                    totalVolume = 0.0,
                    averageVolume = 0.0,
                    logsThisWeek = emptyList()
                )
            }
        }
    }

    //weekly volume data(current week only)
    val weeklyVolumeData by remember {
        derivedStateOf {
            //refilert logs every week
            val thisWeeksLogs = workoutLogs.filter {
                it.completed && it.timestamp in startOfWeek..endOfWeek
            }

            if (thisWeeksLogs.isNotEmpty()) {
                Log.d("WeeklyChart", "Week $currentWeekId: ${thisWeeksLogs.size} workouts")
                getWeeklyVolumeData(workoutLogs) //manual filter to reset data every week
            } else {
                Log.d("WeeklyChart", "No workouts this week yet")
                emptyList()
            }
        }
    }

    //score computations here
    val attendanceRate = remember(workoutLogs, user?.attendanceGoal, currentWeekId) {
        calculateAttendanceRate(
            workouts,
            workoutLogs,
            startOfWeek,
            endOfWeek,
            user?.attendanceGoal ?: 3
        )
    }

    val strengthScore = remember(workoutLogs, currentWeekId) {
        calculateStrengthScore(workouts, workoutLogs, startOfWeek)
    }

    val consistencyScore = remember(user?.totalWeeksTracked, user?.missedWorkoutWeeks) {
        calculateConsistencyScore(
            user?.totalWeeksTracked ?: 0,
            user?.missedWorkoutWeeks ?: 0
        )
    }

    val plateauScore = remember(user?.strengthScores) {
        calculatePlateauScore(user?.strengthScores ?: emptyMap())
    }

    //computes muscle score for this week
    val muscleScores = remember(workoutLogs, currentWeekId) {
        val thisWeeksLogs = workoutLogs.filter {
            it.completed && it.timestamp in startOfWeek..endOfWeek
        }
        getMuscleStrengthDistribution(thisWeeksLogs)
    }

    //logging for debug purposes
    LaunchedEffect(weeklyVolumeData) {
        Log.d("WeeklyChart", "Chart updated: ${weeklyVolumeData.size} workouts, data: $weeklyVolumeData")
    }

    //consistency update every week
    LaunchedEffect(user?.id) {
        user?.id?.let { userId ->
            workoutViewModel.fetchWorkouts(userId)
            workoutLogViewModel.fetchWorkoutLogs(userId)

            if (isEndOfWeek()) {
                val metGoal = metAttendanceGoalThisWeek(
                    workoutLogs,
                    startOfWeek,
                    endOfWeek,
                    user.attendanceGoal
                )

                //consistency update
                userViewModel.updateWeeklyConsistency(metGoal)

                //snapshot strneght score
                val updatedStrengthScores = user.strengthScores.toMutableMap()
                updatedStrengthScores[currentWeekId] = strengthScore

                userViewModel.updateStrengthScores(updatedStrengthScores)
            }
        }
    }


    //weekly update the consistency
    LaunchedEffect(user?.id) {
        user?.id?.let { userId ->
            workoutViewModel.fetchWorkouts(userId)
            workoutLogViewModel.fetchWorkoutLogs(userId)

            if (isEndOfWeek()) {
                val metGoal = metAttendanceGoalThisWeek(
                    workoutLogs,
                    startOfWeek,
                    endOfWeek,
                    user.attendanceGoal
                )

                // Update consistency
                userViewModel.updateWeeklyConsistency(metGoal)

                // Snapshot strength score
                val currentWeekId = getCurrentWeekId()
                val updatedStrengthScores = user.strengthScores.toMutableMap()
                updatedStrengthScores[currentWeekId] = strengthScore

                userViewModel.updateStrengthScores(updatedStrengthScores)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Column {
                //god tier abstraction  all functions found in proglist components kt
                WeeklyAttendanceSection(
                    completedDaysThisWeek = weeklyData.completedDays,
                    attendanceGoal = user?.attendanceGoal ?: 3,
                    onEditGoalClick = { showGoalDialog = true }
                )

                if (showGoalDialog) {
                    SetAttendanceGoalDialog(
                        currentGoal = user?.attendanceGoal ?: 3,
                        onDismiss = { showGoalDialog = false },
                        onSave = { newGoal ->
                            showGoalDialog = false
                            userViewModel.updateAttendanceGoal(newGoal, context)
                        }
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 26.dp)
                ) {
                    Text(
                        "Progress Score and Analytics",
                        style = MaterialTheme.typography.titleLarge,
                        color = TertiaryColor,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    ScoreCardsSection_Stacked(
                        attendanceRate = attendanceRate.toFloat(),
                        strengthScore = strengthScore.toFloat(),
                        consistencyScore = consistencyScore.toFloat(),
                        plateauScore = plateauScore.toFloat(),
                        attendanceGoal = user?.attendanceGoal ?: 3,
                        completedDays = weeklyData.completedCount,
                        totalVolume = weeklyData.totalVolume.toInt(),
                        streakWeeks = user?.totalWeeksTracked ?: 0
                    )

                    Spacer(modifier = Modifier.padding(12.dp))

                    WeeklyBarChart(
                        weeklyData = weeklyVolumeData,
                    )

                    MuscleSpiderChart(
                        muscleScores = muscleScores
                    )

                }
            }
        }
    }
}