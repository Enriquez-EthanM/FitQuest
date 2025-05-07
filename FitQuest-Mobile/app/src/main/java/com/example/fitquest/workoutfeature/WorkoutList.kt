package com.example.fitquest.workoutfeature

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.dataclass.Workout
import com.example.fitquest.ui.theme.White

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WorkoutList(navController: NavHostController, userProfile: MutableState<User?>){
    val allWorkouts = remember {mutableStateListOf<Workout>()} // user Workouts
    val user = userProfile.value
    LaunchedEffect(Unit){
        if (user != null) {
            FirebaseHelper.databaseReference.child("users").child(user.id.toString()).child("workouts").get()
                .addOnSuccessListener { snapshot ->
                    allWorkouts.clear()
                    for (workoutSnapshot in snapshot.children) {
                        val workout = workoutSnapshot.getValue(Workout::class.java)
                        if (workout != null) {
                            allWorkouts.add(workout)
                        }
                    }
                }.addOnFailureListener{
                    //Log Error
                    Log.e("Workouts Fetch", "Failed to load workouts, it")
                }
        }
    }

    Scaffold(){ innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
        ){
            // "Create new Workout+" item
            item {
                Text(
                    text = "Create new Workout+",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    modifier = Modifier
                        .padding(16.dp)
                        .clickable {
                            navController.navigate(Screens.CreateWorkout.screen)
                        }
                )
            }
            // Empty Workout list
            if (allWorkouts.isEmpty()) {
                item {
                    Text(
                        text = "No workouts available",
                        fontSize = 16.sp,
                        color = White,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }else{
                // List of workouts
                items(allWorkouts, key = { it.id }) { workout ->
                    WorkoutItem(workout = workout, navController = navController)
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
        color = White,
        modifier = Modifier
            .padding(16.dp)
            .clickable {
                navController.currentBackStackEntry?.savedStateHandle?.set("workouts", workout)
                navController.navigate(Screens.WorkoutDetailScreen.screen)
            }
    )
}