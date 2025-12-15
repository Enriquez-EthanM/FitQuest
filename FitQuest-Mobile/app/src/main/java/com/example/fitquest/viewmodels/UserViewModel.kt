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
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import java.util.Calendar

class UserViewModel : ViewModel() {
    //Backend file for creating and storing functions that talk ot the database
    //Fetching live data and asynchronously rendering it in background
    private val _userProfile = mutableStateOf<User?>(null)
    val userProfile: State<User?> get() = _userProfile

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> get() = _isLoading
    
    private var valueEventListener: ValueEventListener? = null

    init {
        fetchUserProfile()
        setupRealtimeUserListener()
    }

    fun clearUserData() {
        _userProfile.value = null
        _isLoading.value = false
        //try adding workouts and stuff later.
    }

    fun fetchUserProfile() {
        val uid = FirebaseHelper.auth.currentUser?.uid
        if (uid != null) {
            _isLoading.value = true
            FirebaseHelper.databaseReference.child("users").child(uid).get()
                .addOnSuccessListener {
                    _userProfile.value = it.getValue(User::class.java)
                    _isLoading.value = false
                    android.util.Log.d("UserViewModel", "User profile fetched: ${_userProfile.value?.userLevel}, ${_userProfile.value?.userXP}")
                }
                .addOnFailureListener {
                    _isLoading.value = false
                    android.util.Log.e("UserViewModel", "Failed to fetch user profile", it)
                }
        }
    }
    
    private fun setupRealtimeUserListener() {
        val uid = FirebaseHelper.auth.currentUser?.uid
        if (uid != null) {
            valueEventListener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        _userProfile.value = user
                        android.util.Log.d("UserViewModel", "Real-time update: Level=${user.userLevel}, XP=${user.userXP}, Title=${user.userTitle}")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    android.util.Log.e("UserViewModel", "Real-time listener cancelled", error.toException())
                }
            }
            // Set up the listener
            FirebaseHelper.databaseReference.child("users").child(uid)
                .addValueEventListener(valueEventListener!!)
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        // Remove the listener when ViewModel is destroyed
        val uid = FirebaseHelper.auth.currentUser?.uid
        if (uid != null && valueEventListener != null) {
            FirebaseHelper.databaseReference.child("users").child(uid)
                .removeEventListener(valueEventListener!!)
        }
    }

    fun updateUser(user: User) {
        _userProfile.value = user
    }

    fun editUserProfile(
        database: DatabaseReference,
        user: User,
        newPassword: String?,
        context: Context,
        onEditComplete: () -> Unit
    ) {
        val currentUser = FirebaseHelper.auth.currentUser
        val userId = user.id ?: return

        //map non null fields excluding passwords
        val updates = mutableMapOf<String, Any>()
        user.name?.let { updates["name"] = it }
        user.email?.let { updates["email"] = it }
        user.gender?.let { updates["gender"] = it }
        user.dob?.let { updates["dob"] = it }
        user.height.let{ updates["height"] = it }
        user.weight.let { updates["weight"] = it }
        updates["profileImageBase64"] = user.profileImageBase64 ?: ""

        // non sensitive fiedls in realtime db
        database.child("users").child(userId)
            .updateChildren(updates)
            .addOnCompleteListener { dbTask ->
                if (dbTask.isSuccessful) {
                    updateUser(user)
                    // user wants to update their password in personalization screen
                    if (!newPassword.isNullOrBlank() && currentUser != null) {
                        currentUser.updatePassword(newPassword)
                            .addOnCompleteListener { pwTask ->
                                if (pwTask.isSuccessful) {
                                    Toast.makeText(context, "Profile & Password Updated", Toast.LENGTH_SHORT).show()
                                    onEditComplete()
                                } else {
                                    Toast.makeText(context, "Profile updated, but failed to update password", Toast.LENGTH_SHORT).show()
                                }
                            }
                    } else {
                        Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                        onEditComplete()
                    }

                } else {
                    Toast.makeText(context, "Failed to Update Profile", Toast.LENGTH_SHORT).show()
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

    //Reset Password
    fun sendPasswordReset(email: String, onResult: (Boolean, String?) -> Unit) {
        FirebaseHelper.auth
            .sendPasswordResetEmail(email)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { e ->
                onResult(false, e.message)
            }
    }
}


//        fun updateWeeklyConsistency(metGoal: Boolean) {
//        updateWeeklyConsistencyInDb(
//            metGoal = metGoal,
//            onSuccess = { updatedUser ->
//                _userProfile.value = updatedUser
//            },
//            onFailure = {
//                // Handle error if necessary like toast or error screen?
//            }
//        )
//    }

//    fun updateStrengthScores(newScores: Map<String, Int>) {
//        val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: return
//        val userRef = FirebaseHelper.databaseReference.child("users").child(currentUserId)
//
//        userRef.child("strengthScores").setValue(newScores)
//            .addOnSuccessListener {
//                Log.d("UserViewModel", "Strength scores updated successfully")
//            }
//            .addOnFailureListener { e ->
//                Log.e("UserViewModel", "Failed to update strength scores", e)
//            }
//    }