package com.example.fitquest.Module7

import android.annotation.SuppressLint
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.fitquest.CustomTopBar
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.Exercise
import com.example.fitquest.dataclass.User
import com.example.fitquest.dataclass.Workout
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.DaySelector
import com.example.fitquest.helpers.ExerciseTable
import com.example.fitquest.helpers.showToast
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun CreateWorkout(navController: NavHostController, userProfile: MutableState<User?>) {
    val user = userProfile.value//passed logged in user
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedDays = remember { mutableStateListOf<String>() }
    val exerciseList = remember { mutableStateListOf<Exercise>() } // Exercise List

    var exerciseName by remember { mutableStateOf("") }//Exercise object Inputs
    var exerciseRep by remember { mutableStateOf("") }
    var exerciseWeight by remember { mutableStateOf("") }
    var exerciseSet by remember { mutableStateOf("") }

    if (user == null) {
        // Show a loading spinner while waiting for user data
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SecondaryColor)
        }
        return
    } else {
        Scaffold(
            topBar = {
                CustomTopBar(
                    title = "Create Workout",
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
                            .padding(innerPadding)
                    ) {
                        item { //Text Fields here
                            CustomOutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = "Workout Name",
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            DaySelector(selectedDays = selectedDays) { updatedDays ->
                                if (updatedDays.isEmpty()) {  //check cases for if the list is empty (can add debug logger later if mag error)
                                    showToast(context, "Please select at least one day")
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            CustomOutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = "Description",
                                maxLines = 5,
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
                                        modifier = Modifier.align(Alignment.End)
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

                            Spacer(modifier = Modifier.height(12.dp))


                            ExerciseTable(exerciseList)

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(//Create workout button
                                modifier = Modifier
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
                                            val workoutId = userWorkoutsRef.key

                                            if (workoutId != null) {
                                                val newWorkout = Workout(
                                                    id = workoutId,
                                                    uid = userId,
                                                    name = name,
                                                    description = description,
                                                    exercises = exerciseList,
                                                    days = selectedDays
                                                )
                                                uploadWorkout(
                                                    newWorkout,
                                                    context,
                                                    navController,
                                                    user
                                                )
                                            } else {
                                                showToast(
                                                    context,
                                                    "Failed to retrieve User Information"
                                                )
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

                        } //end of main content column
                    }//end of top level column

                }
            }

    }
}

fun uploadWorkout(workout: Workout, context: Context, navController: NavHostController, user: User) {
    // Reference to the user's "workouts" node
    if(user.id != null){
        val userWorkoutsRef = FirebaseHelper.databaseReference.child("users").child(user.id).child("workouts").child(workout.id)  // Use workout.id as the key
        userWorkoutsRef.setValue(workout)// put workout data inside the user's workouts node
            .addOnSuccessListener {
                showToast(context, "Workout Successfully created")// Show success toast when workout is uploaded successfully
                navController.navigate(Screens.WorkoutList.screen)// Navigate to the workout list screen
            }
            .addOnFailureListener {
                // Show failure toast if something goes wrong
                showToast(context, "Failed to create Workout")
            }
    }else{
        showToast(context, "Failed to retrieve User Information")
    }

}
