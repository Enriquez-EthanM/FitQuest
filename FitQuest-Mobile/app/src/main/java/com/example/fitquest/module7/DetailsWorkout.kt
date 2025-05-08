package com.example.fitquest.module7

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.CustomTopBar
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.dataclass.Workout
import com.example.fitquest.module7.module7Helpers.ExerciseTable
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.TertiaryColor

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DetailWorkout(navController: NavHostController, user: User?) {
    val workout = navController.previousBackStackEntry?.savedStateHandle?.get<Workout>("workouts")
    // Pass the workout object along with the navController to the functions
    Scaffold(
        topBar = {
            CustomTopBar(
                title = workout?.name ?: "Workout Details",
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
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(14.dp)
            ) {
                item {
                    //Butang diri start workout button
                    workout?.let {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Exercises",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TertiaryColor
                            )

                            workout.let {
                                Row {
                                    IconButton(onClick = { editWorkout(it, navController) }) {
                                        Icon(
                                            Icons.Default.Edit,
                                            contentDescription = "Edit",
                                            tint = TertiaryColor
                                        )
                                    }
                                    IconButton(onClick = {
                                        deleteWorkout(
                                            it,
                                            navController,
                                            user
                                        )
                                    }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color.Red
                                        )
                                    }
                                }
                            }
                        }
                        ExerciseTable(exerciseList = it.exercises)
                    } ?: Text(
                        text = "Workout data not found.",
                        color = Color.Red
                    )
                }
            }
        }
    }
}

fun deleteWorkout(workout: Workout, navController: NavHostController, user: User?) {
    val context = navController.context
    if (user?.id != null) {
        val workoutId = workout.id
        if (workoutId.isNotEmpty()) {
            FirebaseHelper.databaseReference.child("users").child(user.id).child("workouts")
                .child(workoutId)
                .removeValue()
                .addOnSuccessListener {
                    navController.popBackStack()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Failed to delete workout", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(context, "Workout ID is empty", Toast.LENGTH_SHORT).show()
        }
    }
}

fun editWorkout(workout: Workout, navController: NavHostController) {
    navController.currentBackStackEntry?.savedStateHandle?.set("workoutToEdit", workout)
    navController.navigate(Screens.EditWorkout.screen)
}