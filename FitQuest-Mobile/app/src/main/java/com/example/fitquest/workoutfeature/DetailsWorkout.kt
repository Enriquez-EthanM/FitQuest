package com.example.fitquest.workoutfeature

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.Workout

@Composable
fun DetailsWorkout(navController: NavHostController) {
    val workouts = navController.previousBackStackEntry?.savedStateHandle?.get<Workout>("workouts")
}