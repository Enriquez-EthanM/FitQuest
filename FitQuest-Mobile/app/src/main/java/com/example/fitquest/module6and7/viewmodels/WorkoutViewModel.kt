package com.example.fitquest.module6and7.viewmodels

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.module6and7.dataclass.Workout

class WorkoutViewModel : ViewModel() {
    private val _workouts = mutableStateListOf<Workout>()
    val workouts: List<Workout> = _workouts

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun fetchWorkouts(userId: String) {
        if (userId.isBlank()) return

        isLoading.value = true
        errorMessage.value = null

        FirebaseHelper.databaseReference.child("users").child(userId)
            .child("workouts").get()
            .addOnSuccessListener { snapshot ->
                _workouts.clear()
                for (workoutSnapshot in snapshot.children) {
                    val workout = workoutSnapshot.getValue(Workout::class.java)
                    if (workout != null) {
                        _workouts.add(workout)
                    }
                }
                isLoading.value = false
            }
            .addOnFailureListener {
                isLoading.value = false
                errorMessage.value = "Failed to load workouts"
            }
    }
}