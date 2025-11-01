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
    data object WorkoutList: Screens("WorkoutList")
    data object CreateWorkout: Screens("CreateWorkout")
    data object DetailWorkout: Screens("Workout Details")
    data object EditWorkout: Screens("EditWorkout")
    data object WorkoutSession: Screens("WorkoutSession")
    //Logs screens module 7.2
    data object Progress: Screens("Progress")
}