package com.example.fitquest.module6and7

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.functions.logWorkoutSession
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.TertiaryColor

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WorkoutSession(navController: NavHostController, user: User?) {
    val workout = navController.previousBackStackEntry?.savedStateHandle?.get<Workout>("workoutToStart")
    val completedSetsMap = remember(workout) { workout?.exercises?.associate { it.name to it.sets } ?: emptyMap() }
    val repsMap = remember { mutableStateMapOf<String, Int>() }
    val weightMap = remember { mutableStateMapOf<String, Double>() }
    val exercises = workout?.exercises ?: emptyList()
    var currentIndex by remember { mutableIntStateOf(0) }
    val currentExercise = exercises.getOrNull(currentIndex)

    var completedSets by remember { mutableIntStateOf(0) }

    LaunchedEffect(workout) {
        workout?.exercises?.forEach {
            repsMap[it.name] = it.reps
            weightMap[it.name] = it.weight.toDouble()
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "Workout Session",
                navController = navController
            )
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
            if (currentExercise != null) {
                Text(
                    text = "Exercise: ${currentExercise.name}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = TertiaryColor
                )

                Text(
                    text = "${currentExercise.sets} Sets, With ${currentExercise.reps} Reps at ${currentExercise.weight}kg",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp),
                    color = TertiaryColor
                )

                Text(
                    text = "Sets Completed: $completedSets / ${currentExercise.sets}",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp),
                    color = TertiaryColor
                )

                // Track individual set completion with checkboxes
                for (i in 1..currentExercise.sets) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = i <= completedSets,
                            onCheckedChange = {
                                if (i == completedSets + 1) completedSets++
                                else if (i == completedSets) completedSets--
                            },
                            enabled = i == completedSets + 1 || i == completedSets,
                            colors = CheckboxDefaults.colors(
                                checkedColor = TertiaryColor,
                                uncheckedColor = TertiaryColor
                            )
                        )
                        Text("Set $i", color = TertiaryColor)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (completedSets >= currentExercise.sets) {
                            currentIndex++
                            completedSets = 0
                        }
                    },
                    enabled = completedSets >= currentExercise.sets,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Next Exercise")
                }

            } else {
                Text(
                    text = "Workout Complete!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Button(
                    onClick = {
                        if (user != null && workout != null) {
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
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Finish Workout")
                }
            }
        }
    }
}