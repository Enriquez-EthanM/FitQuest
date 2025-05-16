package com.example.fitquest.module7.functions

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.module7.dataclass.Workout
import com.example.fitquest.helpers.showToast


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


fun updateWorkout(
    userId: String?,
    workoutId: String,
    updatedWorkout: Workout,
    context: Context,
    navController: NavController
) {
    if (userId.isNullOrEmpty()) { showToast(context, "User ID missing")
        return
    }

    FirebaseHelper.databaseReference.child("users").child(userId).child("workouts").child(workoutId)
        .setValue(updatedWorkout)
        .addOnSuccessListener {
            showToast(context, "Workout updated!")
            navController.popBackStack()
        }
        .addOnFailureListener {
            showToast(context, "Update failed")
        }
}