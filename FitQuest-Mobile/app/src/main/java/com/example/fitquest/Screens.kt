package com.example.fitquest

sealed class Screens(val screen: String) {
    //Auth Screens
    data object Login : Screens("Login")
    data object SignUp : Screens("Signup")

    //Navbar screens
    data object Home: Screens("Home")

    //Workout screens
    data object WorkoutList: Screens("WorkoutList")
    data object CreateWorkout: Screens("CreateWorkout")
    data object WorkoutDetailScreen: Screens("Workout Details")
}