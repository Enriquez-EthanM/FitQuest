package com.example.fitquest.module6and7

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import com.example.fitquest.module6and7.functions.EditableExerciseTable
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.White

@Composable
fun EditWorkout(
    navController: NavHostController,
    user: User?,
    workoutViewModel: WorkoutViewModel = viewModel()
){
    val context = LocalContext.current
    val workout by workoutViewModel.selectedWorkout.collectAsState()
    if (user == null || workout == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SecondaryColor)
        }
        return
    }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedDays = remember { mutableStateListOf<String>() }
    val exerciseList = remember { mutableStateListOf<Exercise>() }

    var exerciseName by remember { mutableStateOf("") }
    var exerciseRep by remember { mutableStateOf("") }
    var exerciseWeight by remember { mutableStateOf("") }
    var exerciseSet by remember { mutableStateOf("") }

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
                title = "Edit Workout",
                navController = navController
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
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
                        exerciseList = exerciseList,
                        onExerciseChange = { updatedList -> /* handle if needed */ }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable {
                                if (name.isNotEmpty() && description.isNotEmpty() && selectedDays.isNotEmpty() && exerciseList.isNotEmpty()) {
                                    val updatedWorkout = workout!!.copy(
                                        name = name,
                                        description = description,
                                        days = selectedDays,
                                        exercises = exerciseList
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
                            },
                        colors = CardDefaults.cardColors(containerColor = SecondaryColor),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Save Changes",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryColor
                            )
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Save",
                                tint = PrimaryColor,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


