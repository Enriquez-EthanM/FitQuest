package com.example.fitquest.module6and7

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.helpers.DaySelector
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.functions.EditableExerciseTable
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.White

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun CreateWorkout(navController: NavHostController, user: User?) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedDays = remember { mutableStateListOf<String>() }
    val exerciseList = remember { mutableStateListOf<Exercise>() }

    var exerciseName by remember { mutableStateOf("") }
    var exerciseRep by remember { mutableStateOf("") }
    var exerciseWeight by remember { mutableStateOf("") }
    var exerciseSet by remember { mutableStateOf("") }

    if (user == null) {
        LoadingScreen()
        return
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "Create Workout",
                navController = navController
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) {  innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(innerPadding)
                    .padding(16.dp)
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
                        exerciseName, exerciseSet, exerciseRep, exerciseWeight,
                        onNameChange = { exerciseName = it },
                        onSetChange = { exerciseSet = it },
                        onRepChange = { exerciseRep = it },
                        onWeightChange = { exerciseWeight = it },
                        onAddExercise = {
                            if (exerciseName.isNotEmpty() && exerciseRep.isNotEmpty() && exerciseWeight.isNotEmpty() && exerciseSet.isNotEmpty()) {
                                exerciseList.add(
                                    Exercise(
                                        name = exerciseName,
                                        weight = exerciseWeight.toIntOrNull() ?: 0,
                                        reps = exerciseRep.toIntOrNull() ?: 0,
                                        sets = exerciseSet.toIntOrNull() ?: 0
                                    )
                                )
                                exerciseName = ""
                                exerciseRep = ""
                                exerciseWeight = ""
                                exerciseSet = ""
                            } else {
                                showToast(context, "Please fill all fields")
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    EditableExerciseTable(
                        exerciseList = exerciseList,
                        onExerciseChange = {
                            exerciseList.clear()
                            exerciseList.addAll(it)
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    CreateWorkoutButton(
                        name, description, selectedDays, exerciseList, user, context, navController
                    )
                }
            }

    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = SecondaryColor)
    }
}

@Composable
fun WorkoutNameField(value: String, onValueChange: (String) -> Unit) {
    CustomOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = "Workout Name"
    )
}

@Composable
fun DaySelectorSection(
    selectedDays: MutableList<String>,
    onDaysSelected: (List<String>) -> Unit,
    onInvalidSelection: (() -> Unit)? = null
) {
    val context = LocalContext.current
    DaySelector(
        selectedDays = selectedDays,
        onDaysSelected = { updatedDays ->
            if (updatedDays.isEmpty()) {
                onInvalidSelection?.invoke() ?: showToast(context, "Please select at least one day")
            } else {
                onDaysSelected(updatedDays)
            }
        }
    )
}

@Composable
fun WorkoutDescriptionField(value: String, onValueChange: (String) -> Unit) {
    CustomOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = "Description",
        maxLines = 5,
    )
}

@Composable
fun ExerciseInputCard(
    exerciseName: String,
    exerciseSet: String,
    exerciseRep: String,
    exerciseWeight: String,
    onNameChange: (String) -> Unit,
    onSetChange: (String) -> Unit,
    onRepChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onAddExercise: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            CustomOutlinedTextField(
                value = exerciseName,
                onValueChange = onNameChange,
                label = "Exercise Name"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomOutlinedTextField(
                    value = exerciseSet,
                    onValueChange = onSetChange,
                    label = "Sets",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                CustomOutlinedTextField(
                    value = exerciseRep,
                    onValueChange = onRepChange,
                    label = "Reps",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                CustomOutlinedTextField(
                    value = exerciseWeight,
                    onValueChange = onWeightChange,
                    label = "Weight",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onAddExercise,
                modifier = Modifier
                    .align(Alignment.End)
                    .fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SecondaryColor,
                    contentColor = White
                )
            ) {
                Text("Add Exercise")
            }
        }
    }
}

@Composable
fun CreateWorkoutButton(
    name: String,
    description: String,
    selectedDays: List<String>,
    exerciseList: List<Exercise>,
    user: User,
    context: Context,
    navController: NavHostController
) {
    Button(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .height(70.dp)
            .fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = SecondaryColor,
            contentColor = PrimaryColor
        ),
        onClick = {
            if (name.isNotEmpty() && description.isNotEmpty() && selectedDays.isNotEmpty() && exerciseList.isNotEmpty()) {
                val userId = user.id
                if (userId != null) {
                    val userWorkoutsRef = FirebaseHelper.databaseReference
                        .child("users")
                        .child(userId)
                        .child("workouts")
                    val newWorkoutRef = userWorkoutsRef.push()
                    val workoutId = newWorkoutRef.key

                    if (workoutId != null) {
                        val newWorkout = Workout(
                            id = workoutId,
                            uid = userId,
                            name = name,
                            description = description,
                            exercises = exerciseList,
                            days = selectedDays
                        )
                        uploadWorkout(newWorkout, context, navController, user)
                    } else {
                        showToast(context, "Failed to retrieve User Information")
                    }
                } else {
                    showToast(context, "Failed to create workout")
                }
            } else {
                showToast(context, "Please fill all fields")
            }
        }
    ) {
        Text("Create Workouts")
    }
}