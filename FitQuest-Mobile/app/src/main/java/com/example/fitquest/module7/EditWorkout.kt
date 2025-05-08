package com.example.fitquest.module7

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.fitquest.CustomTopBar
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.Exercise
import com.example.fitquest.dataclass.User
import com.example.fitquest.dataclass.Workout
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.DaySelector
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module7.module7Helpers.EditableExerciseTable
import com.example.fitquest.module7.module7Helpers.ExerciseTable
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.White

@Composable
fun EditWorkout(navController: NavHostController, user: User?) {
    val context = LocalContext.current
    val workout = navController.previousBackStackEntry?.savedStateHandle?.get<Workout>("workoutToEdit")
    val exercises = remember { mutableStateListOf<Exercise>().apply {
        if (workout != null) {
            addAll(workout.exercises)
        }
    } }

    if (user == null || workout == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SecondaryColor)
        }
        return
    }

    var name by remember { mutableStateOf(workout.name) }
    var description by remember { mutableStateOf(workout.description) }
    val selectedDays = remember { mutableStateListOf(*workout.days.toTypedArray()) }
    val exerciseList = remember { mutableStateListOf(*workout.exercises.toTypedArray()) }

    var exerciseName by remember { mutableStateOf("") }
    var exerciseRep by remember { mutableStateOf("") }
    var exerciseWeight by remember { mutableStateOf("") }
    var exerciseSet by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "Edit Workout",
                navController = navController
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(innerPadding)
                .background(PrimaryColor),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(14.dp)
            ) {
                item {
                    CustomOutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Workout Name"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DaySelector(selectedDays = selectedDays) { updated ->
                        if (updated.isEmpty()) {
                            showToast(context, "Select at least one day")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    CustomOutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Description",
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            CustomOutlinedTextField(
                                value = exerciseName,
                                onValueChange = { exerciseName = it },
                                label = "Exercise Name",
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CustomOutlinedTextField(
                                    value = exerciseSet,
                                    onValueChange = { exerciseSet = it },
                                    label = "Sets",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                CustomOutlinedTextField(
                                    value = exerciseRep,
                                    onValueChange = { exerciseRep = it },
                                    label = "Reps",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                CustomOutlinedTextField(
                                    value = exerciseWeight,
                                    onValueChange = { exerciseWeight = it },
                                    label = "Weight",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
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
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SecondaryColor,
                                    contentColor = White
                                )
                            ) {
                                Text("Add Exercise")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    EditableExerciseTable(
                        exerciseList = exercises,
                        onExerciseChange = { updatedList -> /* handle if needed */ }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        modifier = Modifier
                            .height(70.dp)
                            .fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SecondaryColor,
                            contentColor = PrimaryColor
                        ),
                        onClick = {
                            if (name.isNotEmpty() && description.isNotEmpty() && selectedDays.isNotEmpty() && exerciseList.isNotEmpty()) {
                                val updatedWorkout = workout.copy(
                                    name = name,
                                    description = description,
                                    days = selectedDays,
                                    exercises = exerciseList
                                )

                                updateWorkout(user.id, workout.id, updatedWorkout, context, navController)

                            } else {
                                showToast(context, "Please fill all fields")
                            }
                        }
                    ) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}

fun updateWorkout(
    userId: String?,
    workoutId: String,
    updatedWorkout: Workout,
    context: Context,
    navController: NavController
) {
    if (userId.isNullOrEmpty()) {
        showToast(context, "User ID missing")
        return
    }

    FirebaseHelper.databaseReference
        .child("users")
        .child(userId)
        .child("workouts")
        .child(workoutId)
        .setValue(updatedWorkout)
        .addOnSuccessListener {
            showToast(context, "Workout updated!")
            navController.popBackStack()
        }
        .addOnFailureListener {
            showToast(context, "Update failed")
        }
}

