package com.example.fitquest.dataclass

data class User(
    val id: String? = "",
    val profileImageBase64: String? = "",
    val firstname: String? = "",
    val lastname: String? = "",
    val password: String? = "",
    val dob: String? = "",
    val email: String? = "",
    val gender: String? = "",
    val role: String? = "",

    // Badge streaks earned
    val badges: List<String> = emptyList(), // e.g., [2, 3, 7, 14, 30]

    //Fields for Consistency Score Tracking
    val lastConsistencyUpdateWeek: Int? = null, //Store the calendar Week number
    val attendanceGoal: Int = 4, //Default attendance goal is 4 workouts per week
    val totalWeeksTracked: Int = 0, //Incremental Tracker for each week a user has logged workouts
    val missedWorkoutWeeks: Int = 0, //incremental tracker for weeks a user fails to reach their attendance goal
    //Add List of Workouts later val workoutsList: List<Workout>? = null

    val buddies: MutableList<String> = mutableListOf(), // List of buddy IDs
    val buddyRequests: MutableList<String> = mutableListOf(), // List of incoming buddy requests
    val groups: MutableList<String> = mutableListOf() // List of group IDs the user belongs to

)