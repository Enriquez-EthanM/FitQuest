package com.example.fitquest.module6and7.progressListTabs

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel

@Composable
fun LoggedWorkoutHistoryTab(
    workoutLogViewModel: WorkoutLogViewModel = viewModel()
    ){
    val workoutLogs = workoutLogViewModel.logs
    Scaffold(){ innerPadding->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
        ) {
            item {
                //TODO add Log item and loop function to get all of users logged workouts
            }
        }
    }
}