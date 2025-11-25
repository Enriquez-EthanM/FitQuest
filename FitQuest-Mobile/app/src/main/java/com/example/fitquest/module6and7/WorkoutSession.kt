package com.example.fitquest.module6and7

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.functions.ExerciseCard
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.module3.WorkoutStreakManager
import com.example.fitquest.module3.StreakData
import com.example.fitquest.module3.StreakCalendarDay
import com.example.fitquest.module3.WorkoutStreakCelebrationContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.sp



@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WorkoutSession(navController: NavHostController, user: User?) {
    val workout = navController.previousBackStackEntry?.savedStateHandle?.get<Workout>("workoutToStart")
    val exercises = workout?.exercises ?: emptyList()
    val repsMap = remember { mutableStateMapOf<String, Int>() }
    val weightMap = remember { mutableStateMapOf<String, Double>() }
    val completedSetsMap = remember { mutableStateMapOf<String, Int>() }
    var showStreakDialog by rememberSaveable { mutableStateOf(false) }
    var streakData by remember { mutableStateOf(StreakData()) }
    var calendarDays by remember { mutableStateOf(listOf<StreakCalendarDay>()) }
    val context = navController.context

    LaunchedEffect(workout) {
        exercises.forEach {
            repsMap[it.name] = it.reps
            weightMap[it.name] = it.weight.toDouble()
            completedSetsMap[it.name] = 0
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(title = "Workout Session", navController = navController)
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PrimaryColor)
                .padding(16.dp)
        ) {

            if (exercises.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(exercises) { exercise ->
                        ExerciseCard(
                            exercise = exercise,
                            reps = repsMap[exercise.name] ?: 0,
                            weight = weightMap[exercise.name] ?: 0.0,
                            completedSets = completedSetsMap[exercise.name] ?: 0,
                            onSetChecked = { index, checked ->
                                val current = completedSetsMap[exercise.name] ?: 0
                                if (checked && index == current + 1) {
                                    completedSetsMap[exercise.name] = current + 1
                                } else if (!checked && index == current) {
                                    completedSetsMap[exercise.name] = current - 1
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val allCompleted = exercises.all { (completedSetsMap[it.name] ?: 0) >= it.sets }

                Button(
                    onClick = {
                        if (user != null && workout != null) {
                            WorkoutStreakManager.updateStreak(context)
                            streakData = WorkoutStreakManager.getAllStreaks(context)
                            
                            user.id?.let { userId ->
                                WorkoutStreakManager.getCalendarData(context, userId) { days ->
                                    calendarDays = days
                                }
                                WorkoutStreakManager.markCalendarActivity(
                                    userId = userId,
                                    hasWorkout = true
                                )
                            }
                            
                            showStreakDialog = true

                            logWorkoutSession(
                                workout = workout,
                                completedSetsMap = completedSetsMap,
                                repsMap = repsMap,
                                weightMap = weightMap,
                                context = navController.context,
                                navController = navController,
                                user = user,
                                completed = true
                            )
                        }
                    },
                    enabled = allCompleted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SecondaryColor,
                        disabledContainerColor = CardBackground
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 8.dp
                    )
                ) {
                    Text(
                        "Finish Workout",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            } else {
                Text("No exercises found", color = TertiaryColor)
            }
            // Optional debug log
            LaunchedEffect(showStreakDialog) {
                if (showStreakDialog) {
                    println("🔥 Dialog is now shown")
                }
            }

            if (showStreakDialog) {
                BackHandler(enabled = true) {
                    // Optional: prevent hardware back from dismissing it
                }

                Dialog(onDismissRequest = { }) {
                    WorkoutStreakCelebrationContent(
                        streakData = streakData,
                        calendarDays = calendarDays,
                        earnedBadges = listOf(), // Replace with real badges if needed
                        onContinue = {
                            showStreakDialog = false
                        },
                        onViewGoals = {
                            showStreakDialog = false
                            navController.navigate(com.example.fitquest.Screens.SmartGoals.screen)
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    )
                }
            }

        }

    }
}