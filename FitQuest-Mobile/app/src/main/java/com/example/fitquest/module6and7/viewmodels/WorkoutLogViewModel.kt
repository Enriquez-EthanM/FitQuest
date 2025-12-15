package com.example.fitquest.module6and7.viewmodels

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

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

        viewModelScope.launch {
            try {
                // moving fetches to background threads
                val snapshot = withContext(Dispatchers.IO) {
                    FirebaseHelper.databaseReference
                        .child("users")
                        .child(userId)
                        .child("workoutLogs")
                        .get()
                        .await()
                }

                val logsList = snapshot.children.mapNotNull { it.getValue(WorkoutLog::class.java) }

                _workoutLogs.clear()
                _workoutLogs.addAll(logsList)
                isLoading.value = false

            } catch (e: Exception) {
                isLoading.value = false
                errorMessage.value = "Failed to load workout logs: ${e.message}"
            }
        }
    }

}