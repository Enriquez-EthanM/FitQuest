package com.example.fitquest.module6and7

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.module6and7.functions.DeleteConfirmationDialog
import com.example.fitquest.module6and7.functions.ExerciseListItem
import com.example.fitquest.module6and7.functions.ExercisesSectionHeader
import com.example.fitquest.module6and7.functions.WorkoutDescription
import com.example.fitquest.module6and7.functions.WorkoutHero
import com.example.fitquest.module6and7.functions.WorkoutNotFound
import com.example.fitquest.module6and7.functions.WorkoutQuickStats
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.PrimaryColor

@Composable
fun DetailWorkout(
    navController: NavHostController,
    user: User?,
    workoutViewModel: WorkoutViewModel = viewModel()
) {
    val workout by workoutViewModel.selectedWorkout.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    //condition for dialogs
    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            workoutName = workout?.name ?: "",
            onConfirm = {
                workout?.let {
                    workoutViewModel.deleteWorkout(
                        workout = it,
                        user = user,
                        onSuccess = { navController.popBackStack() },
                        onError = { }
                    )
                }
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            CustomTopBar(title = "", navController = navController)
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        },
    ) { innerPadding ->//nagka verbose maning loops or gi tapol ko
        workout?.let { w ->//we getting lazer now its letters instead of complete words na
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryColor)
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    //header
                    item {
                        WorkoutHero(
                            workout = w,
                            onStartClick = { startWorkout(w, navController) },
                            onEditClick = { workoutViewModel.selectWorkout(w, navController) },
                            onDeleteClick = { showDeleteDialog = true }
                        )
                    }

                    //qucik stats
                    item {
                        WorkoutQuickStats(workout = w)
                    }

                    //descirption
                    if (w.description.isNotEmpty()) {
                        item {
                            WorkoutDescription(workout = w)
                        }
                    }

                    //exercises section
                    item {
                        ExercisesSectionHeader(exerciseCount = w.exercises.size)
                    }

                    itemsIndexed(w.exercises) { index, exercise ->
                        ExerciseListItem(
                            exercise = exercise,
                            index = index + 1,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

            }
        } ?: WorkoutNotFound()
    }
}





