package com.example.fitquest.module5

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.helpers.DaySelectorMini
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module5.components.DifficultyBadge
import com.example.fitquest.module5.components.PremadeExerciseCard
import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.repo.PremadeWorkoutRepository
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.DividerColor
import com.example.fitquest.ui.theme.ErrorColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White


@Composable
fun PremadeWorkoutsDetails(
    premadeWorkoutId: String,
    navController: NavHostController,
    user: User?,
    workoutViewModel: WorkoutViewModel = viewModel()
) {
    //Another Ethan Feature MasterClass
    val context = LocalContext.current
    val workout = remember(premadeWorkoutId) {
        PremadeWorkoutRepository.getPremadeWorkoutById(premadeWorkoutId)
    }
    var showDayPicker by rememberSaveable { mutableStateOf(false) }
    var selectedDays by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var isAddingWorkout by remember { mutableStateOf(false) }

    if (workout == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(PrimaryColor),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.SearchOff,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Workout not found",
                    style = MaterialTheme.typography.titleLarge,
                    color = TertiaryColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { navController.navigateUp() }) {
                    Text("Go back", color = AccentColor)
                }
            }
        }
        return
    }

    Scaffold(
        containerColor = PrimaryColor,
        topBar = {
            CustomTopBar(
                title = "",
                navController = navController
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = workout.workout.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TertiaryColor
                )

                Spacer(modifier = Modifier.height(8.dp))

                DifficultyBadge(
                    difficulty = Difficulty.fromLabel(workout.difficulty)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = workout.workout.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }

            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = DividerColor)

            // Exercises Section
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Exercises",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TertiaryColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = SurfaceRaised
                    ) {
                        Text(
                            text = workout.workout.exercises.size.toString(),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                workout.workout.exercises.forEachIndexed { index, exercise ->
                    PremadeExerciseCard(exercise)
                    if (index < workout.workout.exercises.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            // Action Button
            Button(
                onClick = { showDayPicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
                    .height(56.dp),
                enabled = !isAddingWorkout,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SecondaryColor,
                    contentColor = White,
                    disabledContainerColor = SurfaceRaised,
                    disabledContentColor = TextSecondary
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    disabledElevation = 0.dp
                )
            ) {
                if (isAddingWorkout) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Adding...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Try this workout",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    // Day Picker Dialog
    if (showDayPicker) {
        AlertDialog(
            onDismissRequest = {
                if (!isAddingWorkout) showDayPicker = false
            },
            title = {
                Text(
                    text = "Choose workout days",
                    style = MaterialTheme.typography.titleLarge,
                    color = TertiaryColor
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Select the days you want to schedule this workout",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DaySelectorMini(
                        selectedDays = selectedDays,
                        onDaysSelected = { updated -> selectedDays = updated }
                    )

                    if (selectedDays.isEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please select at least one day",
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorColor
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedDays.isEmpty()) {
                            showToast(context, "Please select at least one day.")
                            return@Button
                        }

                        isAddingWorkout = true
                        addPremadeWorkout(
                            user = user,
                            workout = workout.workout,
                            selectedDays = selectedDays,
                            navController = navController,
                            context = context,
                            workoutViewModel = workoutViewModel
                        )
                        isAddingWorkout = false
                        showDayPicker = false
                    },
                    enabled = selectedDays.isNotEmpty() && !isAddingWorkout,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor, contentColor = White)
                ) {
                    Text("Add workout")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDayPicker = false },
                    enabled = !isAddingWorkout
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(20.dp)
        )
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
