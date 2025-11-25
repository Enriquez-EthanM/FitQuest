package com.example.fitquest.module6and7.progressListTabs

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.LoadingScreen
import com.example.fitquest.module6and7.functions.WorkoutLogItem
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun LoggedWorkoutHistoryTab(
    user: User?,
    workoutLogViewModel: WorkoutLogViewModel = viewModel()
) {
    val workoutLogs = workoutLogViewModel.logs.sortedBy { it.timestamp }
    val isLoading = workoutLogViewModel.isLoading.value
    val errorMessage = workoutLogViewModel.errorMessage.value

    LaunchedEffect(user?.id) {
        if (workoutLogs.isEmpty() && !user?.id.isNullOrBlank()) {
            if (user != null) {
                user.id?.let { workoutLogViewModel.fetchWorkoutLogs(it) }
            }
        }
    }

    val showLoading = remember { mutableStateOf(true) }
    if (showLoading.value) {
        LoadingScreen(
            loadingDuration = 2000L,
            onLoadingComplete = { showLoading.value = false }
        )
        return
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
        ) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SecondaryColor)
                    }
                }
                !errorMessage.isNullOrEmpty() -> {
                    Text(
                        text = errorMessage ?: "Unknown error",
                        color = TertiaryColor,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                workoutLogs.isEmpty() -> {
                    Text(
                        text = "No workout logs found.",
                        color = TertiaryColor,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        items(workoutLogs.reversed()) { log ->
                            WorkoutLogItem(workoutLog = log)
                        }
                    }
                }
            }
        }
    }
}