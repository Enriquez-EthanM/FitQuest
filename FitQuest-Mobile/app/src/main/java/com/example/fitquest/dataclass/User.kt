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
    val attendanceGoal: Int = 4
    //Add List of Workouts later val workoutsList: List<Workout>? = null
)