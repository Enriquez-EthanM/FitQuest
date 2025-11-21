package com.example.fitquest.module6and7.viewmodels

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.module6and7.dataclass.WorkoutLog

class WorkoutLogViewModel : ViewModel() {
    //Backend file for creating and storing functions that talk ot the database
    private val _workoutLogs = mutableStateListOf<WorkoutLog>()
    val logs: List<WorkoutLog> = _workoutLogs

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun fetchWorkoutLogs(userId: String) {
        if (userId.isBlank()) return

        isLoading.value = true
        errorMessage.value = null

        FirebaseHelper.databaseReference.child("users").child(userId)
            .child("workoutLogs").get()
            .addOnSuccessListener { snapshot ->
                _workoutLogs.clear()
                for (logSnapshot in snapshot.children) {
                    val logEntry = logSnapshot.getValue(WorkoutLog::class.java)
                    if (logEntry != null) {
                        _workoutLogs.add(logEntry)
                    }
                }
                isLoading.value = false
            }
            .addOnFailureListener {
                isLoading.value = false
                errorMessage.value = "Failed to load workout logs"
            }
    }
}