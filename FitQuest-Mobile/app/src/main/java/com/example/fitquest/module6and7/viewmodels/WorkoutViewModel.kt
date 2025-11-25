package com.example.fitquest.module6and7.viewmodels

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module6and7.dataclass.Workout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WorkoutViewModel : ViewModel() {
    //Backend file for creating and storing functions that talk ot the database
    private val _workouts = mutableStateListOf<Workout>()
    val workouts: SnapshotStateList<Workout> = _workouts

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    // Upload workout and update the list
    fun uploadWorkout(
        workout: Workout,
        user: User,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = user.id
        if (userId == null) {
            onError("User ID not found")
            return
        }

        val userWorkoutsRef = FirebaseHelper.databaseReference
            .child("users")
            .child(userId)
            .child("workouts")
            .child(workout.id)

        userWorkoutsRef.setValue(workout)
            .addOnSuccessListener {
                // Add the new workout to the observable list
                _workouts.add(workout)
                onSuccess()
            }
            .addOnFailureListener {
                onError("Failed to create Workout")
            }
    }

    // Fetch workouts from Firebase and update the list
    fun fetchWorkouts(userId: String) {
        if (userId.isBlank()) return

        isLoading.value = true
        errorMessage.value = null

        FirebaseHelper.databaseReference
            .child("users")
            .child(userId)
            .child("workouts")
            .get()
            .addOnSuccessListener { snapshot ->
                viewModelScope.launch(Dispatchers.Default) {
                    val workoutsList = snapshot.children.mapNotNull {
                        it.getValue(Workout::class.java)
                    }
                    withContext(Dispatchers.Main) {
                        _workouts.clear()
                        _workouts.addAll(workoutsList)
                        isLoading.value = false
                    }
                }
            }
            .addOnFailureListener {
                isLoading.value = false
                errorMessage.value = "Failed to load workouts"
            }
    }

    private val _selectedWorkout = MutableStateFlow<Workout?>(null)
    val selectedWorkout: StateFlow<Workout?> = _selectedWorkout.asStateFlow()

    fun selectWorkout(workout: Workout) {
        _selectedWorkout.value = workout
    }

    fun updateSelectedWorkout(updatedWorkout: Workout) {
        _selectedWorkout.value = updatedWorkout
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
            .child("users").child(userId)
            .child("workouts").child(workoutId)
            .setValue(updatedWorkout)
            .addOnSuccessListener {
                showToast(context, "Workout updated!")
                updateSelectedWorkout(updatedWorkout)
                navController.popBackStack(Screens.WorkoutList.screen, false)
            }
            .addOnFailureListener {
                showToast(context, "Update failed")
            }
    }

    fun selectWorkout(workout: Workout, navController: NavHostController) {
        updateSelectedWorkout(workout)
        navController.navigate("editWorkout")
    }


    fun deleteWorkout(
        workout: Workout,
        user: User?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = user?.id
        if (userId == null) {
            onError("User not authenticated")
            return
        }

        val workoutId = workout.id
        if (workoutId.isEmpty()) {
            onError("Workout ID is empty")
            return
        }

        FirebaseHelper.databaseReference
            .child("users")
            .child(userId)
            .child("workouts")
            .child(workoutId)
            .removeValue()
            .addOnSuccessListener {
                // optional if want, remove from local list if you keep one
                _workouts.remove(workout)
                onSuccess()
            }
            .addOnFailureListener {
                onError("Failed to delete workout")
            }
    }

}
