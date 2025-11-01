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

    //Module 2 - SMART Goals
    data object SmartGoals: Screens("SmartGoals")
    data object CreateGoal: Screens("CreateGoal")
    data object GoalDetails: Screens("goal_details/{goalId}") {
        fun createRoute(goalId: String) = "goal_details/$goalId"
    }
    data object EditGoal: Screens("edit_goal/{goalId}") {
        fun createRoute(goalId: String) = "edit_goal/$goalId"
    }
    //Workout screens module 7.1
    data object WorkoutList: Screens("WorkoutList")
    data object CreateWorkout: Screens("CreateWorkout")
    data object DetailWorkout: Screens("Workout Details")
    data object EditWorkout: Screens("EditWorkout")
    data object WorkoutSession: Screens("WorkoutSession")
    //Logs screens module 7.2
    data object Progress: Screens("Progress")

    //Module 4 - Buddies
    data object Buddies: Screens("Buddies")
    data object AddBuddyScreen: Screens("AddBuddyScreen")

}