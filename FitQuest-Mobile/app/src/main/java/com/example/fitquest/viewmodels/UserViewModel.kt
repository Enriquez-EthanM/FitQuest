package com.example.fitquest.viewmodels

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.module6and7.updateAttendanceGoalInDb
import com.google.firebase.database.DatabaseReference

class UserViewModel : ViewModel() {
    private val _userProfile = mutableStateOf<User?>(null)
    val userProfile: State<User?> get() = _userProfile

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> get() = _isLoading

    init {
        fetchUserProfile()
    }

    fun updateUser(user: User) {
        _userProfile.value = user
    }

    fun editUserProfile(
        database: DatabaseReference,
        user: User,
        context: Context,
        onEditComplete: () -> Unit
    ) {
        user.id?.let { userId ->
            // Create a map with non-null values only
            val updates = mutableMapOf<String, Any>()

            // Add non-null fields to updates map
            user.firstname?.let { updates["firstname"] = it }
            user.lastname?.let { updates["lastname"] = it }
            user.email?.let { updates["email"] = it }
            updates["profileImageBase64"] = user.profileImageBase64 ?: ""

            // Only add password if not null or blank
            if (!user.password.isNullOrBlank()) {
                updates["password"] = user.password
            }

            // Update only specific fields
            database.child("users").child(userId)
                .updateChildren(updates)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Update local user state while preserving other fields
                        _userProfile.value = _userProfile.value?.copy(
                            firstname = user.firstname ?: _userProfile.value?.firstname ?: "",
                            lastname = user.lastname ?: _userProfile.value?.lastname ?: "",
                            email = user.email ?: _userProfile.value?.email ?: "",
                            password = if (user.password.isNullOrBlank()) _userProfile.value?.password else user.password,
                            profileImageBase64 = user.profileImageBase64 ?: _userProfile.value?.profileImageBase64
                        )
                        Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                        onEditComplete()
                    } else {
                        Toast.makeText(context, "Failed to Update Profile", Toast.LENGTH_SHORT).show()
                    }
                }
        }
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