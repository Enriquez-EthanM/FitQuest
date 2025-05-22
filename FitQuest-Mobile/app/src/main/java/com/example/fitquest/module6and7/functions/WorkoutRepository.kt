package com.example.fitquest.module6and7.functions

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module6and7.dataclass.CompletedExercise
import com.example.fitquest.module6and7.dataclass.WorkoutLog


fun uploadWorkout(workout: Workout, context: Context, navController: NavHostController, user: User) {
    // Reference to the user's "workouts" node
    if(user.id != null){
        val userWorkoutsRef = FirebaseHelper.databaseReference.child("users").child(user.id).child("workouts").child(workout.id)  // Use workout.id as the key
        userWorkoutsRef.setValue(workout)// put workout data inside the user's workouts node
            .addOnSuccessListener {
                showToast(context, "Workout Successfully created")// success toast if successfully
                navController.navigate(Screens.WorkoutList.screen)
            }
            .addOnFailureListener { //failure toast if error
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

fun startWorkout(workout: Workout, navController: NavHostController) {
    navController.currentBackStackEntry?.savedStateHandle?.set("workoutToStart", workout)
    navController.navigate(Screens.WorkoutSession.screen)
}

fun logWorkoutSession(
    workout: Workout,
    completedSetsMap: Map<String, Int>,
    repsMap: Map<String, Int>,
    weightMap: Map<String, Double>,
    context: Context,
    navController: NavHostController,
    user: User,
    completed: Boolean
) {
    if (user.id != null) {
        val completedExercises = workout.exercises.map {
            val name = it.name
            CompletedExercise(
                name = name,
                setsCompleted = completedSetsMap[name] ?: 0,
                totalSets = it.sets,
                reps = repsMap[name] ?: it.reps,
                weight = weightMap[name] ?: it.weight.toDouble()
            )
        }

        val workoutLog = WorkoutLog(
            uid = user.id,
            workoutId = workout.id,
            workoutName = workout.name,
            completedExercises = completedExercises,
            completed = completed
        )

        val logRef = FirebaseHelper.databaseReference
            .child("users").child(user.id)
            .child("workoutLogs").child(workoutLog.id)

        logRef.setValue(workoutLog)
            .addOnSuccessListener {
                showToast(context, "Congratulations on completing your workout!")
                navController.navigate(Screens.WorkoutList.screen)
            }
            .addOnFailureListener {
                showToast(context, "Failed to log workout")
            }
    } else {
        showToast(context, "Failed to retrieve User Information")
    }
}

fun updateAttendanceGoalInDb(
    userId: String,
    newGoal: Int,
    context: Context,
    onSuccess: () -> Unit = {},
    onFailure: (Exception) -> Unit = {}
) {
    FirebaseHelper.databaseReference
        .child("users")
        .child(userId)
        .child("attendanceGoal")
        .setValue(newGoal)
        .addOnSuccessListener {
            showToast(context, "Attendance goal updated")
            onSuccess()
        }
        .addOnFailureListener { exception ->
            showToast(context, "Failed to update attendance goal")
            onFailure(exception)
        }
}