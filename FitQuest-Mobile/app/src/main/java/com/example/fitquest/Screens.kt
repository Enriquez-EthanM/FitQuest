package com.example.fitquest

sealed class Screens(val screen: String) {
    //Auth Screens & User management module 1
    data object Login : Screens("Login")
    data object SignUp : Screens("Signup")
    data object Personalization: Screens("Personalization")
    data object Onboarding: Screens("Onboarding")

    //Navbar screens
    data object Home: Screens("Home")

    //Streak screens module 3
    data object WorkoutStreakCelebration: Screens("WorkoutStreakCelebration")

    //Workout screens module 7.1
    //CRUD operations
    data object WorkoutList: Screens("WorkoutList")
    data object CreateWorkout: Screens("CreateWorkout")
    data object DetailWorkout: Screens("Workout Details")
    data object EditWorkout: Screens("EditWorkout")
    //workout Session Screen
    data object WorkoutSession: Screens("WorkoutSession")
    //Logs screens module 7.2
    //Analytics Screen
    data object Progress: Screens("Progress")
}