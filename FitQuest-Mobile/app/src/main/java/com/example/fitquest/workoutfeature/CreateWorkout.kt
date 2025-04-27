package com.example.fitquest.workoutfeature

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.Exercise
import com.example.fitquest.dataclass.User
import com.example.fitquest.dataclass.Workout
import com.example.fitquest.helpers.DayDropdown
import com.example.fitquest.helpers.DaySelector
import com.example.fitquest.helpers.showToast
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.White
import com.google.firebase.database.DatabaseReference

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
        Scaffold() { innerPadding ->
            Column(
                modifier = Modifier
                    .background(PrimaryColor)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(0.dp)
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                        .background(White),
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
                            //Text Fields here
                            TextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Workout Name") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp)),
                                colors = TextFieldDefaults.textFieldColors(
                                    focusedIndicatorColor = SecondaryColor,
                                    unfocusedIndicatorColor = SecondaryColor,
                                    focusedLabelColor = TertiaryColor,
                                    unfocusedLabelColor = TertiaryColor
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            DaySelector(selectedDays = selectedDays) { updatedDays ->
                                //check cases for if the list is empty (can add debug logger later if mag error)
                                if (updatedDays.isEmpty()) {
                                    showToast(context, "Please select at least one day")
                                }
                            }


                            Spacer(modifier = Modifier.height(12.dp))

                            TextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description") },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .padding(0.dp),
                                maxLines = 10,
                                colors = TextFieldDefaults.textFieldColors(
                                    focusedIndicatorColor = SecondaryColor,
                                    unfocusedIndicatorColor = SecondaryColor,
                                    focusedLabelColor = SecondaryColor,
                                    unfocusedLabelColor = SecondaryColor
                                )
                            )


                            Spacer(modifier = Modifier.height(12.dp))
                            //Exercise Object inputs here
                            TextField(
                                value = exerciseName,
                                onValueChange = { exerciseName = it },
                                label = { Text("Name of Exercise") },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .fillMaxWidth()
                                    .height(70.dp)
                                    .padding(0.dp),
                                maxLines = 1,
                                colors = TextFieldDefaults.textFieldColors(
                                    focusedIndicatorColor = SecondaryColor,
                                    unfocusedIndicatorColor = SecondaryColor,
                                    focusedLabelColor = SecondaryColor,
                                    unfocusedLabelColor = SecondaryColor
                                )
                            )
                            TextField(
                                value = exerciseSet,
                                onValueChange = { exerciseSet = it },
                                label = { Text("Number of sets") },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .fillMaxWidth()
                                    .height(70.dp)
                                    .padding(0.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                maxLines = 1,
                                colors = TextFieldDefaults.textFieldColors(
                                    focusedIndicatorColor = SecondaryColor,
                                    unfocusedIndicatorColor = SecondaryColor,
                                    focusedLabelColor = SecondaryColor,
                                    unfocusedLabelColor = SecondaryColor
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            TextField(
                                value = exerciseWeight,
                                onValueChange = { exerciseWeight = it },
                                label = { Text("Weight of Exercise") },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .fillMaxWidth()
                                    .height(70.dp)
                                    .padding(0.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                maxLines = 1,
                                colors = TextFieldDefaults.textFieldColors(
                                    focusedIndicatorColor = SecondaryColor,
                                    unfocusedIndicatorColor = SecondaryColor,
                                    focusedLabelColor = SecondaryColor,
                                    unfocusedLabelColor = SecondaryColor
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            TextField(
                                value = exerciseRep,
                                onValueChange = { exerciseRep = it },
                                label = { Text("Number of Repetitions") },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .fillMaxWidth()
                                    .height(70.dp)
                                    .padding(0.dp),
                                maxLines = 1,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = TextFieldDefaults.textFieldColors(
                                    focusedIndicatorColor = SecondaryColor,
                                    unfocusedIndicatorColor = SecondaryColor,
                                    focusedLabelColor = SecondaryColor,
                                    unfocusedLabelColor = SecondaryColor
                                )
                            )

                            Button(
                                onClick = {
                                    if(exerciseName.isNotEmpty() && exerciseRep.isNotEmpty() && exerciseWeight.isNotEmpty() && exerciseSet.isNotEmpty()){
                                        exerciseList.add(
                                            Exercise(
                                                name = exerciseName,
                                                weight = exerciseWeight.toIntOrNull() ?: 0,
                                                reps = exerciseRep.toIntOrNull() ?: 0,
                                                sets = exerciseSet.toIntOrNull() ?: 0
                                            )
                                        )

                                        // Optionally: clear the input fields after adding
                                        exerciseName = ""
                                        exerciseRep = ""
                                        exerciseWeight = ""
                                        exerciseSet = ""
                                    }else{
                                        showToast(context, "Please fill all fields")
                                    }

                                },
                            ) {
                                Text("Add Exercise")
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            exerciseList.forEach { exercise ->
                                Text("• ${exercise.name}", fontSize = 14.sp, color = TertiaryColor)
                                Text("• ${exercise.weight}", fontSize = 14.sp, color = TertiaryColor)
                                Text("• ${exercise.sets}", fontSize = 14.sp, color = TertiaryColor)
                                Text("• ${exercise.reps}", fontSize = 14.sp, color = TertiaryColor)
                            }


                        }//End of lazy Column content
                    }//End of lazy column

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        modifier = Modifier
                            .height(70.dp)
                            .fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TertiaryColor,
                            contentColor = Color.White
                        ),
                        onClick = {
                            if (name.isNotEmpty() && description.isNotEmpty() && selectedDays.isNotEmpty() && exerciseList.isNotEmpty()) {
                                val userId = user.id//Clean call of passed down user id from userPRofile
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
                    Spacer(modifier = Modifier.height(16.dp))
                } //end of main content column
            }//end of top level column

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
