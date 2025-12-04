package com.example.fitquest.module5

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.module5.components.PremadeWorkoutMenuItem
import com.example.fitquest.module5.repo.PremadeWorkoutRepository

@Composable
fun PremadeWorkoutsMenu(navController: NavHostController) {
    val premadeWorkouts = PremadeWorkoutRepository.getAllPremadeWorkouts()

    LazyColumn(modifier = Modifier.padding(16.dp)) {
        items(premadeWorkouts) { premade ->
            PremadeWorkoutMenuItem(
                workout = premade.workout,
                difficulty = premade.difficulty
            ) {
                navController.navigate(Screens.PremadeWorkoutsDetails.passId(premade.workout.id))
            }
        }
    }
}