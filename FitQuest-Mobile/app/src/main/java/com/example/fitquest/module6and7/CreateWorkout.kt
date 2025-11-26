package com.example.fitquest.module6and7

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.helpers.LoadingScreen
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.functions.CreateWorkoutButton
import com.example.fitquest.module6and7.functions.DaySelectorSection
import com.example.fitquest.module6and7.functions.EditableExerciseTable
import com.example.fitquest.module6and7.functions.ExerciseInputCard
import com.example.fitquest.module6and7.functions.WorkoutDescriptionField
import com.example.fitquest.module6and7.functions.WorkoutNameField
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.PrimaryColor

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun CreateWorkout(
    navController: NavHostController,
    user: User?,
    workoutViewModel: WorkoutViewModel = viewModel()
) {
    val context = LocalContext.current

    //For Entire Workout
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedDays = remember { mutableStateListOf<String>() }
    val exerciseList = remember { mutableStateListOf<Exercise>() }

    //For exercises
    var exerciseName by remember { mutableStateOf("") }
    var exerciseMuscleGroup by remember { mutableStateOf("") }
    var exerciseRep by remember { mutableStateOf("") }
    var exerciseWeight by remember { mutableStateOf("") }
    var exerciseSet by remember { mutableStateOf("") }

    val showLoading = remember { mutableStateOf(true) }

    if (user == null || showLoading.value) {
        LoadingScreen(
            loadingDuration = 4000L,
            onLoadingComplete = { showLoading.value = false }
        )
        return
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "",
                navController = navController
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { innerPadding ->
        if (showLoading.value) {
            LoadingScreen(
                loadingDuration = 2000L,
                onLoadingComplete = { showLoading.value = false }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    WorkoutNameField(name) { name = it }
                    Spacer(modifier = Modifier.height(12.dp))

                    DaySelectorSection(
                        selectedDays = selectedDays,
                        onDaysSelected = { updatedDays ->
                            selectedDays.clear()
                            selectedDays.addAll(updatedDays)
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    WorkoutDescriptionField(description) { description = it }
                    Spacer(modifier = Modifier.height(12.dp))

                    ExerciseInputCard(
                        exerciseName = exerciseName,
                        exerciseSet = exerciseSet,
                        exerciseRep = exerciseRep,
                        exerciseWeight = exerciseWeight,
                        muscleGroup = exerciseMuscleGroup,
                        onNameChange = { exerciseName = it },
                        onMuscleGroupChange = { exerciseMuscleGroup = it },
                        onSetChange = { exerciseSet = it },
                        onRepChange = { exerciseRep = it },
                        onWeightChange = { exerciseWeight = it },
                        onAddExercise = {
                            if (exerciseName.isNotEmpty() && exerciseMuscleGroup.isNotEmpty() && exerciseRep.isNotEmpty() && exerciseWeight.isNotEmpty() && exerciseSet.isNotEmpty()) {
                                exerciseList.add(
                                    Exercise(
                                        name = exerciseName,
                                        muscleGroup = exerciseMuscleGroup,
                                        weight = exerciseWeight.toIntOrNull() ?: 0,
                                        reps = exerciseRep.toIntOrNull() ?: 0,
                                        sets = exerciseSet.toIntOrNull() ?: 0
                                    )
                                )
                                exerciseName = ""
                                exerciseMuscleGroup = ""
                                exerciseRep = ""
                                exerciseWeight = ""
                                exerciseSet = ""
                            } else {
                                showToast(context, "Please fill all fields")
                            }
                        },
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    EditableExerciseTable(
                        exerciseList = exerciseList,
                        onExerciseChange = {
                            exerciseList.clear()
                            exerciseList.addAll(it)
                        }
                    )

                    Spacer(modifier = Modifier.height(1.dp))

                    CreateWorkoutButton(
                        name = name,
                        description = description,
                        selectedDays = selectedDays,
                        exerciseList = exerciseList,
                        user = user,
                        context = context,
                        onCreateClicked = {
                            if (name.isNotBlank() && description.isNotBlank()
                                && selectedDays.isNotEmpty() && exerciseList.isNotEmpty()
                            ) {
                                val workoutId = FirebaseHelper.databaseReference
                                    .child("users")
                                    .child(user.id!!)
                                    .child("workouts")
                                    .push().key ?: return@CreateWorkoutButton

                                val newWorkout = Workout(
                                    id = workoutId,
                                    uid = user.id,
                                    name = name,
                                    description = description,
                                    exercises = exerciseList,
                                    days = selectedDays
                                )

                                workoutViewModel.uploadWorkout(
                                    workout = newWorkout,
                                    user = user,
                                    onSuccess = {
                                        showToast(context, "Workout created!")
                                        navController.popBackStack()
                                    },
                                    onError = { errorMsg ->
                                        showToast(context, errorMsg)
                                    }
                                )
                            } else {
                                showToast(context, "Please fill all fields")
                            }
                        }
                    )
                }
            }
        }
    }
}

