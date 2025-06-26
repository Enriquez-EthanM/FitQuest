package com.example.fitquest.viewmodels

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.module6and7.updateAttendanceGoalInDb
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class UserViewModel : ViewModel() {
    private val _userProfile = mutableStateOf<User?>(null)
    val userProfile: State<User?> get() = _userProfile

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> get() = _isLoading

    private val _buddies = MutableStateFlow<List<String>>(emptyList())
    val buddies: StateFlow<List<String>> get() = _buddies

    private val _buddyRequests = MutableStateFlow<List<String>>(emptyList())
    val buddyRequests: StateFlow<List<String>> get() = _buddyRequests

    private val _groups = MutableStateFlow<List<String>>(emptyList())
    val groups: StateFlow<List<String>> get() = _groups

    val allUsers = mutableListOf<User>() // Add this in UserViewModel
    init {
        fetchUserProfile()
        fetchBuddies()
        fetchBuddyRequests()
        fetchGroups()

    }
//Module 4

    fun fetchBuddies() {
        viewModelScope.launch {
            val uid = FirebaseHelper.auth.currentUser?.uid ?: return@launch
            FirebaseHelper.databaseReference.child("users").child(uid).child("buddies").get()
                .addOnSuccessListener { snapshot ->
                    val buddyList = snapshot.children.mapNotNull { it.getValue(String::class.java) }
                    _buddies.value = buddyList
                }
        }
    }

    fun fetchBuddyRequests() {
        viewModelScope.launch {
            val uid = FirebaseHelper.auth.currentUser?.uid ?: return@launch
            FirebaseHelper.databaseReference.child("users").child(uid).child("buddyRequests").get()
                .addOnSuccessListener { snapshot ->
                    val requestList = snapshot.children.mapNotNull { it.getValue(String::class.java) }
                    _buddyRequests.value = requestList
                }
        }
    }

    fun fetchGroups() {
        viewModelScope.launch {
            val uid = FirebaseHelper.auth.currentUser?.uid ?: return@launch
            FirebaseHelper.databaseReference.child("users").child(uid).child("groups").get()
                .addOnSuccessListener { snapshot ->
                    val groupList = snapshot.children.mapNotNull { it.getValue(String::class.java) }
                    _groups.value = groupList
                }
        }
    }

    fun handleBuddyRequest(
        buddyId: String,
        accept: Boolean,
        onSuccess: () -> Unit,
        onFailure: () -> Unit
    ) {
        val uid = FirebaseHelper.auth.currentUser?.uid ?: return
        val userRef = FirebaseHelper.databaseReference.child("users").child(uid)

        userRef.child("buddyRequests").child(buddyId).removeValue()
            .addOnSuccessListener {
                if (accept) {
                    userRef.child("buddies").child(buddyId).setValue(true)
                        .addOnSuccessListener { onSuccess() }
                        .addOnFailureListener { onFailure() }
                } else {
                    onSuccess()
                }
            }
            .addOnFailureListener { onFailure() }
    }

    //Module 4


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
                            profileImageBase64 = user.profileImageBase64
                                ?: _userProfile.value?.profileImageBase64
                        )
                        Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                        onEditComplete()
                    } else {
                        Toast.makeText(context, "Failed to Update Profile", Toast.LENGTH_SHORT)
                            .show()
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

    private fun updateWeeklyConsistencyInDb(
        metGoal: Boolean,
        onSuccess: (User) -> Unit,
        onFailure: () -> Unit
    ) {
        val uid = FirebaseHelper.auth.currentUser?.uid ?: return
        val userRef = FirebaseHelper.databaseReference.child("users").child(uid)

        userRef.get()
            .addOnSuccessListener { snapshot ->
                val currentUser = snapshot.getValue(User::class.java)
                if (currentUser != null) {
                    val calendar = Calendar.getInstance()
                    val currentWeek = calendar.get(Calendar.WEEK_OF_YEAR)

                    if (currentUser.lastConsistencyUpdateWeek != currentWeek) {
                        val updatedTotalWeeks = (currentUser.totalWeeksTracked ?: 0) + 1
                        val updatedMissedWeeks = if (!metGoal) (currentUser.missedWorkoutWeeks
                            ?: 0) + 1 else currentUser.missedWorkoutWeeks

                        val updates = mapOf(
                            "totalWeeksTracked" to updatedTotalWeeks,
                            "missedWorkoutWeeks" to updatedMissedWeeks,
                            "lastConsistencyUpdateWeek" to currentWeek
                        )

                        userRef.updateChildren(updates)
                            .addOnSuccessListener {
                                val updatedUser = currentUser.copy(
                                    totalWeeksTracked = updatedTotalWeeks,
                                    missedWorkoutWeeks = updatedMissedWeeks,
                                    lastConsistencyUpdateWeek = currentWeek
                                )
                                onSuccess(updatedUser)
                            }
                            .addOnFailureListener {
                                onFailure()
                            }
                    } else {
                        onSuccess(currentUser)
                    }
                } else {
                    onFailure()
                }
            }
            .addOnFailureListener {
                onFailure()
            }
    }

        fun updateWeeklyConsistency(metGoal: Boolean) {
        updateWeeklyConsistencyInDb(
            metGoal = metGoal,
            onSuccess = { updatedUser ->
                _userProfile.value = updatedUser
            },
            onFailure = {
                // Handle error if necessary like toast or error screen?
            }
        )
    }

    fun updateStrengthScores(newScores: Map<String, Int>) {
        val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: return
        val userRef = FirebaseHelper.databaseReference.child("users").child(currentUserId)

        userRef.child("strengthScores").setValue(newScores)
            .addOnSuccessListener {
                Log.d("UserViewModel", "Strength scores updated successfully")
            }
            .addOnFailureListener { e ->
                Log.e("UserViewModel", "Failed to update strength scores", e)
            }
    }
}