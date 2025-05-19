package com.example.fitquest

sealed class Screens(val screen: String) {
    //Auth Screens
    data object Login : Screens("Login")
    data object SignUp : Screens("Signup")

    //Navbar screens
    data object Home: Screens("Home")

    //Workout screens module 7.1
    data object WorkoutList: Screens("WorkoutList")
    data object CreateWorkout: Screens("CreateWorkout")
    data object DetailWorkout: Screens("Workout Details")
    data object EditWorkout: Screens("EditWorkout")
    data object WorkoutSession: Screens("WorkoutSession")

    data object Personalization: Screens("Personalization")
    data object Progress: Screens("Progress")
}