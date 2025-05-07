package com.example.fitquest.Module7

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.CustomTopBar
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.dataclass.Workout
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import kotlinx.coroutines.delay

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WorkoutList(navController: NavHostController, userProfile: MutableState<User?>) {
    val allWorkouts = remember { mutableStateListOf<Workout>() } // user Workouts
    val user = userProfile.value
    var isLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        if (user != null) {
            FirebaseHelper.databaseReference.child("users").child(user.id.toString())
                .child("workouts").get()
                .addOnSuccessListener { snapshot ->
                    allWorkouts.clear()
                    for (workoutSnapshot in snapshot.children) {
                        val workout = workoutSnapshot.getValue(Workout::class.java)
                        if (workout != null) {
                            allWorkouts.add(workout)
                        }
                    }
                }.addOnFailureListener {
                    Toast.makeText(
                        navController.context,
                        "Failed to load workouts",
                        Toast.LENGTH_SHORT
                    ).show()
                }
        }
        delay(1500)
        isLoading = false
    }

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
                .padding()
                .background(PrimaryColor),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            LazyColumn(
                modifier = Modifier.fillMaxSize()
                    .padding(innerPadding),
            ) {
                item {
                    // Create new Workout+ item
                    Text(
                        text = "Create new Workout+",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TertiaryColor,
                        modifier = Modifier
                            .padding(16.dp)
                            .clickable {
                                navController.navigate(Screens.CreateWorkout.screen)
                            }
                    )
                }

                // Show loading indicator if isLoading is true
                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = TertiaryColor,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }
                }else{
                    if (allWorkouts.isEmpty() && !isLoading) { // Empty Workout list condition
                        item {
                            Text(
                                text = "No workouts available",
                                fontSize = 16.sp,
                                color = TertiaryColor,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(allWorkouts, key = { it.id }) { workout ->// If workouts are available, display them
                            WorkoutItem(workout = workout, navController = navController)
                        }
                    }
                }
            }
        }
    }
}
@Composable//Should move this manmade caveman function to a halper file unya
fun WorkoutItem(workout: Workout, navController: NavHostController) {
    Text(
        text = workout.name,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = TertiaryColor,
        modifier = Modifier
            .padding(16.dp)
            .clickable {
                navController.currentBackStackEntry?.savedStateHandle?.set("workouts", workout)
                navController.navigate(Screens.WorkoutDetailScreen.screen)
            }
    )
}