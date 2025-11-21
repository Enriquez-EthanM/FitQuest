package com.example.fitquest.module6and7.progressListTabs

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.getCurrentWeekId
import com.example.fitquest.module6and7.functions.DayIndicator
import com.example.fitquest.module6and7.functions.MuscleSpiderChart
import com.example.fitquest.module6and7.functions.ScoreCard
import com.example.fitquest.module6and7.functions.SetAttendanceGoalDialog
import com.example.fitquest.module6and7.functions.StrengthTrendLineChart
import com.example.fitquest.module6and7.functions.WeeklyBarChart
import com.example.fitquest.module6and7.functions.calculateAttendanceRate
import com.example.fitquest.module6and7.functions.calculateConsistencyScore
import com.example.fitquest.module6and7.functions.calculatePlateauScore
import com.example.fitquest.module6and7.functions.calculateStrengthScore
import com.example.fitquest.module6and7.functions.getCurrentWeekBounds
import com.example.fitquest.module6and7.functions.getDayOfWeekFromTimestamp
import com.example.fitquest.module6and7.functions.getMuscleStrengthDistribution
import com.example.fitquest.module6and7.functions.getWeeklyVolumeData
import com.example.fitquest.module6and7.functions.metAttendanceGoalThisWeek
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.viewmodels.UserViewModel
import java.util.Calendar

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeeklyProgressTab(
    user: User?,
    workoutViewModel: WorkoutViewModel,
    workoutLogViewModel: WorkoutLogViewModel,
    userViewModel: UserViewModel,
) {
    val daysOfWeek =
        listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val workouts = workoutViewModel.workouts
    val workoutLogs = workoutLogViewModel.logs
    var showGoalDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    // Manually count the week boundaries because idk how to setup proper timezones change later
    val (startOfWeek, endOfWeek) = getCurrentWeekBounds()//Find where the week starts and ends based on the current date
    val plateauScore = calculatePlateauScore(
        user?.strengthScores ?: emptyMap()
    )//calculate plateau score based on user's historical strength scores
    val completedDaysThisWeek =
        workoutLogViewModel.logs// fetch and filter completed workouts to this week only
            .filter { it.completed && it.timestamp in startOfWeek..endOfWeek }
            .map { getDayOfWeekFromTimestamp(it.timestamp) }
            .distinct()

    // Calculate scores plateau, strength, attendance, and consistency
    val attendanceRate = calculateAttendanceRate(
        workouts,
        workoutLogs,
        startOfWeek,
        endOfWeek,
        user?.attendanceGoal ?: 3
    )

    val strengthScore = calculateStrengthScore(workouts, workoutLogs, startOfWeek)
    val totalWeeksTracked = user?.totalWeeksTracked ?: 0
    val missedWeeks = user?.missedWorkoutWeeks ?: 0
    val consistencyScore = calculateConsistencyScore(totalWeeksTracked, missedWeeks)

    val weeklyData by remember {
        derivedStateOf {
            if (workoutLogs.isNotEmpty()) {
                Log.d("WeeklyChart", "Computing weekly data from ${workoutLogs.size} logs")
                getWeeklyVolumeData(workoutLogs)
            } else {
                Log.d("WeeklyChart", "No logs available yet")
                emptyList()
            }
        }
    }
    //For spider chart(experimental)
    val muscleScores = getMuscleStrengthDistribution(workoutLogs)//replace with WorkoutLogs later for true data

    LaunchedEffect(workoutLogs) {
        Log.d("WeeklyChart", "Weekly logs observed: ${workoutLogs.size}")
    }
    if(user != null) {
        LaunchedEffect(user.id) {
            user.id?.let {
                workoutViewModel.fetchWorkouts(it)
                workoutLogViewModel.fetchWorkoutLogs(it)

                // Checker if we're at the end of the week (e.g., Sunday or Monday)
                val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
                if (currentDay == Calendar.SUNDAY || currentDay == Calendar.MONDAY) {
                    val metGoal = metAttendanceGoalThisWeek(
                        workoutLogViewModel.logs,
                        startOfWeek,
                        endOfWeek,
                        user.attendanceGoal
                    )

                    // Update consistency fields
                    userViewModel.updateWeeklyConsistency(metGoal)
                }
                if (currentDay == Calendar.SUNDAY || currentDay == Calendar.MONDAY) {
                    val metGoal = metAttendanceGoalThisWeek(
                        workoutLogViewModel.logs,
                        startOfWeek,
                        endOfWeek,
                        user.attendanceGoal
                    )

                    // update consistency
                    userViewModel.updateWeeklyConsistency(metGoal)

                    //snapshot this week's strength score
                    val currentWeekId = getCurrentWeekId()
                    val updatedStrengthScores = user.strengthScores.toMutableMap()
                    updatedStrengthScores[currentWeekId] = strengthScore

                    userViewModel.updateStrengthScores(updatedStrengthScores)
                }
            } ?: Log.d("ProgressTab", "User ID is null — skipping fetch.")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Weekly Attendance",
                        style = MaterialTheme.typography.titleLarge,
                        color = TertiaryColor,
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { showGoalDialog = true },
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .height(36.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SecondaryColor,
                            contentColor = PrimaryColor
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 2.dp,
                            pressedElevation = 4.dp
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Goal",
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Goal: ${user?.attendanceGoal ?: 3}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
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

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    daysOfWeek.forEach { day ->
                        val completed = completedDaysThisWeek.contains(day)
                        DayIndicator(day = day, completed = completed)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp)
                ) {
                    Text(
                        "Progress Score and Analytics",
                        style = MaterialTheme.typography.titleLarge,
                        color = TertiaryColor,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    )  {
                        ScoreCard(title = "Attendance Rate", score = attendanceRate)
                        ScoreCard(title = "Strength Score", score = strengthScore)
                        ScoreCard(title = "Consistency Score", score = consistencyScore)
                        ScoreCard(title = "Plateau Score", score = plateauScore)
                    }

                    WeeklyBarChart(
                        weeklyData = weeklyData,
                    )

                    StrengthTrendLineChart(
                        strengthScores = user?.strengthScores?.mapValues {it.value.toFloat()} ?: emptyMap()
                    )
                    MuscleSpiderChart(
                        muscleScores = muscleScores
                    )

                }
            }
        }
    }
}