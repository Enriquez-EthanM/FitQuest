package com.example.fitquest.viewmodels

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.module6and7.functions.updateAttendanceGoalInDb

class UserViewModel : ViewModel() {
    private val _userProfile = mutableStateOf<User?>(null)
    val userProfile: State<User?> get() = _userProfile

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> get() = _isLoading

    init {
        fetchUserProfile()
    }


    fun updateAttendanceGoal(newGoal: Int, context: Context) {
        val userId = _userProfile.value?.id ?: return
        updateAttendanceGoalInDb(
            userId = userId,
            newGoal = newGoal,
            context = context,
            onSuccess = {
                // Optionally update local user state
                _userProfile.value = _userProfile.value?.copy(attendanceGoal = newGoal)
            },
            onFailure = {
                // Handle failure if needed
            }
        )
    }

    fun fetchUserProfile() {
        val uid = FirebaseHelper.auth.currentUser?.uid
        if (uid != null) {
            _isLoading.value = true
            FirebaseHelper.databaseReference.child("users").child(uid).get()
                .addOnSuccessListener {
                    _userProfile.value = it.getValue(User::class.java)
                    _isLoading.value = false
                }
                .addOnFailureListener {
                    _isLoading.value = false
                }
        }
    }
}