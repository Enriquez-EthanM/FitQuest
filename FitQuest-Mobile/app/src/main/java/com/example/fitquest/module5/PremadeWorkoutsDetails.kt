package com.example.fitquest.module5

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.DaySelectorMini
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module5.components.DifficultyBadge
import com.example.fitquest.module5.components.PremadeExerciseCard
import com.example.fitquest.module5.repo.PremadeWorkoutRepository
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel


@Composable
fun PremadeWorkoutsDetails(
    premadeWorkoutId: String ,
    navController : NavHostController,
    user: User?,
    workoutViewModel: WorkoutViewModel = viewModel()
){
    //Another Ethan Feature MasterClass
    val context = LocalContext.current
    val workout = PremadeWorkoutRepository.getPremadeWorkoutById(premadeWorkoutId)
    var showDayPicker by remember { mutableStateOf(false) }
    var selectedDays by remember { mutableStateOf<List<String>>(emptyList()) }

    if (workout == null) {
        Text("Workout not found.")
        return
    }

    Scaffold{ padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = workout.workout.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            DifficultyBadge(
                try {
                    com.example.fitquest.module5.dataclass.Difficulty.valueOf(workout.difficulty)
                } catch (e: Exception) {
                    com.example.fitquest.module5.dataclass.Difficulty.BASIC
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text =  workout.workout.description,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(24.dp))


            //Exercises Section
            Text(
                "Exercises",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            workout.workout.exercises.forEach { exercise ->
                PremadeExerciseCard(exercise)
                Spacer(modifier = Modifier.height(12.dp))
            }


            //button to add this workout to user workout
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { showDayPicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Try This Workout")
            }

            if (showDayPicker) {
                AlertDialog(
                    onDismissRequest = { showDayPicker = false },
                    title = { Text("Choose Workout Days") },
                    text = {
                        Column(modifier = Modifier.fillMaxWidth()) {

                            DaySelectorMini(
                                selectedDays = selectedDays,
                                onDaysSelected = { updated ->
                                    selectedDays = updated
                                }
                            )

                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (selectedDays.isEmpty()) {
                                    showToast(context, "Please select at least one day.")
                                    return@Button
                                }

                                addPremadeWorkout(
                                    user = user,
                                    workout = workout.workout,
                                    selectedDays = selectedDays,
                                    navController = navController,
                                    context = context,
                                    workoutViewModel = workoutViewModel
                                )

                                showDayPicker = false
                            }
                        ) {
                            Text("Add Workout")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDayPicker = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

        }
    }
}

//simple function adapted from previous  module 6 and 7 create custom workout function
fun addPremadeWorkout(
    user: User?,
    workout: Workout,
    selectedDays: List<String>,
    navController: NavHostController,
    context: Context,
    workoutViewModel: WorkoutViewModel
) {
    if (user == null) return

    val workoutId = FirebaseHelper.databaseReference
        .child("users")
        .child(user.id!!)
        .child("workouts")
        .push().key ?: return

    val newWorkout = Workout(
        id = workoutId,
        uid = user.id,
        name = workout.name,
        description = workout.description,
        exercises = workout.exercises,
        days = selectedDays
    )

    workoutViewModel.uploadWorkout(
        workout = newWorkout,
        user = user,
        onSuccess = {
            showToast(context, "Workout added!")
            navController.popBackStack()
        },
        onError = { errorMsg -> showToast(context, errorMsg) }
    )
}
