package com.example.fitquest.module7

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.BottomNavBar
import com.example.fitquest.CustomTopBar
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.module7.functions.WorkoutItem
import com.example.fitquest.module7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.TertiaryColor

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WorkoutList(navController: NavHostController, user: User?) {
    val viewModel: WorkoutViewModel = viewModel()

    val workouts = viewModel.workouts
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage

    LaunchedEffect(user?.id) {
        if (workouts.isEmpty() && !user?.id.isNullOrBlank()) {
            user!!.id?.let { viewModel.fetchWorkouts(it) }
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "Workouts",
                navController = navController,
                showBackButton = false,
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
                .padding(innerPadding),
        ) {
            item {
                Text(
                    text = "Create new Workout",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TertiaryColor,
                    modifier = Modifier
                        .padding(16.dp)
                        .clickable {
                            navController.navigate(Screens.CreateWorkout.screen)
                        }
                )
            }

            when {
                isLoading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = TertiaryColor,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }
                }

                workouts.isEmpty() -> {
                    item {
                        Text(
                            text = "No workouts available",
                            fontSize = 16.sp,
                            color = TertiaryColor,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                else -> {
                    items(workouts, key = { it.id }) { workout ->
                        WorkoutItem(workout = workout, navController = navController)
                    }
                }
            }
        }
    }
}
