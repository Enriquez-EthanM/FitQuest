package com.example.fitquest.module4

import com.example.fitquest.FirebaseHelper
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener

object PresenceManager {
    
    /**
     * Sets up online presence tracking for the current user.
     * Automatically sets user as offline when they disconnect.
     */
    fun setupPresence(userId: String) {
        val userStatusRef = FirebaseHelper.databaseReference.child("users").child(userId)
        val connectedRef = FirebaseHelper.databaseReference.child(".info/connected")
        
        connectedRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val connected = snapshot.getValue(Boolean::class.java) ?: false
                
                if (connected) {
                    // User is online
                    userStatusRef.child("isOnline").setValue(true)
                    userStatusRef.child("lastActive").setValue(ServerValue.TIMESTAMP)
                    
                    // Set up disconnect handler to mark as offline
                    userStatusRef.child("isOnline").onDisconnect().setValue(false)
                    userStatusRef.child("lastActive").onDisconnect().setValue(ServerValue.TIMESTAMP)
                }
            }
            
            override fun onCancelled(error: DatabaseError) {
                println("Presence listener cancelled: ${error.message}")
            }
        })
    }
    
    /**
     * Manually set user as offline (call on logout)
     */
    fun setOffline(userId: String) {
        val userStatusRef = FirebaseHelper.databaseReference.child("users").child(userId)
        userStatusRef.child("isOnline").setValue(false)
        userStatusRef.child("lastActive").setValue(System.currentTimeMillis())
    }
    
    /**
     * Update user's workout types for shared activity tracking
     */
    fun updateWorkoutTypes(userId: String, workoutTypes: List<String>) {
        FirebaseHelper.databaseReference
            .child("users")
            .child(userId)
            .child("workoutTypes")
            .setValue(workoutTypes)
    }
    
    /**
     * Update user's preferred workout times
     */
    fun updateWorkoutTimes(userId: String, hours: List<Int>) {
        FirebaseHelper.databaseReference
            .child("users")
            .child(userId)
            .child("preferredWorkoutTimes")
            .setValue(hours)
    }
    
    /**
     * Update user's fitness goals
     */
    fun updateFitnessGoals(userId: String, goals: List<String>) {
        FirebaseHelper.databaseReference
            .child("users")
            .child(userId)
            .child("fitnessGoals")
            .setValue(goals)
    }
    
    /**
     * Calculate compatibility score between two users (0-100%)
     */
    fun calculateCompatibility(user1WorkoutTypes: List<String>, user1Times: List<Int>, user1Goals: List<String>,
                               user2WorkoutTypes: List<String>, user2Times: List<Int>, user2Goals: List<String>): Int {
        var score = 0
        
        // Shared workout types (0-40 points)
        val sharedWorkouts = user1WorkoutTypes.intersect(user2WorkoutTypes.toSet())
        score += (sharedWorkouts.size * 10).coerceAtMost(40)
        
        // Similar workout times (0-30 points)
        val sharedTimes = user1Times.intersect(user2Times.toSet())
        score += (sharedTimes.size * 5).coerceAtMost(30)
        
        // Similar fitness goals (0-30 points)
        val sharedGoals = user1Goals.intersect(user2Goals.toSet())
        score += (sharedGoals.size * 10).coerceAtMost(30)
        
        return score.coerceIn(0, 100)
    }
    
    /**
     * Update unread buddy requests count
     */
    fun updateUnreadRequestsCount(userId: String, count: Int) {
        FirebaseHelper.databaseReference
            .child("users")
            .child(userId)
            .child("unreadBuddyRequests")
            .setValue(count)
    }
    
    /**
     * Mark buddy requests as read
     */
    fun markRequestsAsRead(userId: String) {
        updateUnreadRequestsCount(userId, 0)
    }
}
