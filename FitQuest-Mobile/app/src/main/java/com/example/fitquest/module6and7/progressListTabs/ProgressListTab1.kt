package com.example.fitquest.module6and7.progressListTabs

import android.os.Build
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.LoadingScreen
import com.example.fitquest.module6and7.functions.MuscleSpiderChart
import com.example.fitquest.module6and7.functions.ScoreCardsSection_Stacked
import com.example.fitquest.module6and7.functions.SetAttendanceGoalDialog
import com.example.fitquest.module6and7.functions.WeeklyAttendanceSection
import com.example.fitquest.module6and7.functions.WeeklyBarChart
import com.example.fitquest.module6and7.viewmodels.AnalyticsViewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.viewmodels.UserViewModel

@OptIn(UnstableApi::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeeklyProgressTab(
    user: User?,
    workoutViewModel: WorkoutViewModel,
    workoutLogViewModel: WorkoutLogViewModel,
    userViewModel: UserViewModel,
    analyticsViewModel: AnalyticsViewModel
) {
    //All UI components found in ProgressList1Components.kt
    //ScoreCard Components found in ScoreCardComponents.kt
    //All computations and helpers found in PorgressListHelper
    val context = LocalContext.current
    val workouts = workoutViewModel.workouts
    val workoutLogs = workoutLogViewModel.logs

    var showGoalDialog by remember { mutableStateOf(false) }

    // Compute analytics whenever workouts/logs/user change
    LaunchedEffect(workouts, workoutLogs, user?.attendanceGoal) {
        analyticsViewModel.computeAnalytics(
            workout = workouts,
            workoutLogs = workoutLogs,
            attendanceGoal = user?.attendanceGoal ?: 3,
            totalWeeksTracked = user?.totalWeeksTracked ?: 0,
            missedWorkoutWeeks = user?.missedWorkoutWeeks ?: 0,
            strengthScoresMap = user?.strengthScores ?: emptyMap()
        )
    }

    //collect data state from viewmodel
    val weeklyData by analyticsViewModel.weeklyData.collectAsState()
    val attendanceRate by analyticsViewModel.attendanceRate.collectAsState()
    val strengthScore by analyticsViewModel.strengthScore.collectAsState()
    val consistencyScore by analyticsViewModel.consistencyScore.collectAsState()
    val plateauScore by analyticsViewModel.plateauScore.collectAsState()

    val showLoading = remember { mutableStateOf(true) }
    if (showLoading.value) {
        LoadingScreen(
            loadingDuration = 2000L,
            onLoadingComplete = { showLoading.value = false }
        )
        return
    }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                Column {
                    //god tier abstraction  all frontend functions called in progressList1Components.kt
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
                            attendanceRate = attendanceRate,
                            strengthScore = strengthScore,
                            consistencyScore = consistencyScore,
                            plateauScore = plateauScore,
                            attendanceGoal = user?.attendanceGoal ?: 3,
                            completedDays = weeklyData.completedCount,
                            averageVolume = weeklyData.averageVolume.toInt(),
                            streakWeeks = user?.totalWeeksTracked ?: 0
                        )

                        Spacer(modifier = Modifier.padding(12.dp))

                        WeeklyBarChart(
                            weeklyData = analyticsViewModel.weeklyVolume.collectAsState().value
                        )

                        MuscleSpiderChart(
                            muscleScores = analyticsViewModel.muscleScores.collectAsState().value
                        )

                    }
                }
            }
        }
    }
