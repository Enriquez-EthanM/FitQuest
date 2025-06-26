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
import com.example.fitquest.module3.WorkoutStreakManager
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
    var streakCount by remember { mutableIntStateOf(0) }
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
                            val updatedStreak = WorkoutStreakManager.updateStreak(context)
                            streakCount = updatedStreak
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
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TertiaryColor)
                ) {
                    Text("Finish Workout", fontWeight = FontWeight.Bold, color = PrimaryColor)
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
                        streakCount = streakCount,
                        startDaysAgo = streakCount,
                        earnedBadges = listOf(), // Replace with real badges if needed
                        onClose = {
                            showStreakDialog = false // This closes the dialog when "Close" button is tapped
                        },
                        onNavigateToLeaderboard = { navController.navigate("leaderboard") }, // added leaderboard
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    )
                }
            }

        }

    }
}