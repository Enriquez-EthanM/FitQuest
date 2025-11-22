package com.example.fitquest.module6and7

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.helpers.DaySelector
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.functions.DaySelectorSection
import com.example.fitquest.module6and7.functions.EditableExerciseTable
import com.example.fitquest.module6and7.functions.ExerciseInputCard
import com.example.fitquest.module6and7.functions.LoadingScreen
import com.example.fitquest.module6and7.functions.WorkoutDescriptionField
import com.example.fitquest.module6and7.functions.WorkoutNameField
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.White


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun EditWorkout(
    navController: NavHostController,
    user: User?,
    workoutViewModel: WorkoutViewModel = viewModel()
) {
    val context = LocalContext.current
    val workout by workoutViewModel.selectedWorkout.collectAsState()

    // Loading/null state
    if (user == null || workout == null) {
        LoadingScreen()
        return
    }

    // Workout fields
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedDays = remember { mutableStateListOf<String>() }
    val exerciseList = remember { mutableStateListOf<Exercise>() }

    // Exercise input fields
    var exerciseName by remember { mutableStateOf("") }
    var exerciseMuscleGroup by remember { mutableStateOf("") }
    var exerciseRep by remember { mutableStateOf("") }
    var exerciseWeight by remember { mutableStateOf("") }
    var exerciseSet by remember { mutableStateOf("") }

    // Populate fields from existing workout
    LaunchedEffect(workout) {
        workout?.let {
            name = it.name
            description = it.description
            selectedDays.clear()
            selectedDays.addAll(it.days)
            exerciseList.clear()
            exerciseList.addAll(it.exercises)
        }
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Header
            item {
                EditWorkoutHeader(workoutName = workout?.name ?: "")
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Workout name field
            item {
                WorkoutNameField(name) { name = it }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Day selector
            item {
                DaySelectorSection(
                    selectedDays = selectedDays,
                    onDaysSelected = { updatedDays ->
                        selectedDays.clear()
                        selectedDays.addAll(updatedDays)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Description field
            item {
                WorkoutDescriptionField(description) { description = it }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Exercise input card (reusing from CreateWorkout)
            item {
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
                        if (exerciseName.isNotEmpty() && exerciseMuscleGroup.isNotEmpty() &&
                            exerciseRep.isNotEmpty() && exerciseWeight.isNotEmpty() && exerciseSet.isNotEmpty()
                        ) {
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
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Exercise table
            item {
                EditableExerciseTable(
                    exerciseList = exerciseList,
                    onExerciseChange = {
                        exerciseList.clear()
                        exerciseList.addAll(it)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Save button
            item {
                SaveChangesButton(
                    onSaveClicked = {
                        if (name.isNotBlank() && description.isNotBlank() &&
                            selectedDays.isNotEmpty() && exerciseList.isNotEmpty()
                        ) {
                            val updatedWorkout = workout!!.copy(
                                name = name,
                                description = description,
                                days = selectedDays.toList(),
                                exercises = exerciseList.toList()
                            )
                            workoutViewModel.updateWorkout(
                                userId = user.id,
                                workoutId = workout!!.id,
                                updatedWorkout = updatedWorkout,
                                context = context,
                                navController = navController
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

@Composable
private fun EditWorkoutHeader(workoutName: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(SecondaryColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = SecondaryColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Edit Workout",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TertiaryColor
                )
                Text(
                    text = "Editing \"$workoutName\"",
                    fontSize = 14.sp,
                    color = TertiaryColor.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun SaveChangesButton(onSaveClicked: () -> Unit) {
    Button(
        onClick = onSaveClicked,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = PrimaryColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Save Changes",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryColor
        )
    }
}

