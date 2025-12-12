package com.example.fitquest.dataclass

data class User(
    val id: String? = "",
    val profileImageBase64: String? = "",
    val name: String? = "",
    val password: String? = "",
    val dob: String? = "",
    val email: String? = "",
    val gender: String? = "",
    val role: String? = "",
    val weight: Int = 0,
    val height: Int = 0,
    val userCreated: String? = "",

    // Badge streaks earned
    val badges: List<String> = emptyList(), // e.g., [2, 3, 7, 14, 30]

    //Fields for Consistency Score Tracking
    val lastConsistencyUpdateWeek: Int? = null, //Store the calendar Week number
    val attendanceGoal: Int = 4, //Default attendance goal is 4 workouts per week
    val totalWeeksTracked: Int = 0, //Incremental Tracker for each week a user has logged workouts
    val missedWorkoutWeeks: Int = 0, //incremental tracker for weeks a user fails to reach their attendance goal
    val strengthScores: Map<String, Int> = emptyMap(),
    //add more variables later for further improvements or changes to the alrgorithm
    //Add List of Workouts later val workoutsList: List<Workout>? = null

    val buddies: MutableList<String> = mutableListOf(), // List of buddy IDs
    val buddyRequests: MutableList<String> = mutableListOf(), // List of incoming buddy requests
    val groups: MutableList<String> = mutableListOf(), // List of group IDs the user belongs to
    val lastActive: Long = 0L, // Last active timestamp in milliseconds
    
    // Online status tracking
    val isOnline: Boolean = false, // Current online status
    
    // Shared activities tracking
    val workoutTypes: MutableList<String> = mutableListOf(), // e.g., ["Running", "Yoga", "Gym"]
    val preferredWorkoutTimes: MutableList<Int> = mutableListOf(), // Hours when user works out (0-23)
    val fitnessGoals: MutableList<String> = mutableListOf(), // e.g., ["Weight Loss", "Muscle Gain"]
    
    // Notification tracking
    val unreadBuddyRequests: Int = 0, // Count of unread buddy requests
    
    // Workout reminder notifications
    val workoutReminders: MutableList<String> = mutableListOf(), // List of reminder IDs
    val unreadWorkoutReminders: Int = 0, // Count of unread workout reminders
    
    // XP and Level System
    val userLevel: Int = 1,
    val userXP: Int = 0,
    val userTitle: String = "Gym Rookie",
    val totalXPEarned: Long = 0L,
    val lastWeeklyChallengeDate: Long = 0L
)