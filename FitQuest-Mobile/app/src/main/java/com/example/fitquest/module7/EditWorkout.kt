package com.example.fitquest.module7

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.fitquest.CustomTopBar
import com.example.fitquest.dataclass.User
import com.example.fitquest.dataclass.Workout
import com.example.fitquest.ui.theme.PrimaryColor

@Composable
fun EditWorkout(navController: NavHostController, user: User?){
    val workout = navController.previousBackStackEntry?.savedStateHandle?.get<Workout>("workouts")

    Scaffold(
        topBar = {
            CustomTopBar(
                title = workout?.name ?: "Edit Details",
                navController = navController
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PrimaryColor)
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {

        }
    }
}