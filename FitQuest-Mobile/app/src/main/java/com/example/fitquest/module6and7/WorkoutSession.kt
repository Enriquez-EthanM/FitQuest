package com.example.fitquest.module6and7

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WorkoutSession(navController: NavHostController, user: User?) {
    val workout = navController.previousBackStackEntry?.savedStateHandle?.get<Workout>("workoutToStart")
    val exercises = workout?.exercises ?: emptyList()
    val repsMap = remember { mutableStateMapOf<String, Int>() }
    val muscleGroup = remember { mutableStateMapOf<String, String>() }
    val weightMap = remember { mutableStateMapOf<String, Double>() }
    val completedSetsMap = remember { mutableStateMapOf<String, Int>() }

    LaunchedEffect(workout) {
        exercises.forEach {
            repsMap[it.name] = it.reps
            muscleGroup[it.name] = it.muscleGroup
            weightMap[it.name] = it.weight.toDouble()
            completedSetsMap[it.name] = 0
        }
    }

    // Move allCompleted calculation here so it's accessible to the FAB
    val allCompleted = exercises.all { (completedSetsMap[it.name] ?: 0) >= it.sets }

    Scaffold(
        topBar = {
            CustomTopBar(title = "", navController = navController)
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        },
        floatingActionButton = {
            if (allCompleted && exercises.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (user != null && workout != null) {
                            logWorkoutSession(
                                workout = workout,
                                completedSetsMap = completedSetsMap,
                                muscleGroupMap = muscleGroup,
                                repsMap = repsMap,
                                weightMap = weightMap,
                                context = navController.context,
                                navController = navController,
                                user = user,
                                completed = true
                            )
                        }
                    },
                    containerColor = SecondaryColor,
                    contentColor = PrimaryColor,
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Finish Workout", fontWeight = FontWeight.Bold)
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End // Positions FAB above bottom bar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PrimaryColor)
                .padding(20.dp)
        ) {
            if (exercises.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(exercises) { exercise ->
                        ExerciseCard(
                            exercise = exercise,
                            muscleGroup = muscleGroup[exercise.muscleGroup] ?: "",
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
            } else {//error checking
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No exercises in this workout", color = TertiaryColor)
                }
            }
        }
    }
}
