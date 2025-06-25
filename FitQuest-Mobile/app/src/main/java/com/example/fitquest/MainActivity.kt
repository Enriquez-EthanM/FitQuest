package com.example.fitquest

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fitquest.navigation.Home
import com.example.fitquest.module1.LoginScreen
import com.example.fitquest.module1.Personalization
import com.example.fitquest.module1.SignupScreen
import com.example.fitquest.module3.WorkoutStreakManager
import com.example.fitquest.module6and7.CreateWorkout
import com.example.fitquest.module6and7.DetailWorkout
import com.example.fitquest.module6and7.EditWorkout
import com.example.fitquest.module6and7.ProgressList
import com.example.fitquest.module6and7.WorkoutList
import com.example.fitquest.module6and7.WorkoutSession
import com.example.fitquest.ui.theme.FitQuestTheme
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.viewmodels.UserViewModel
import com.google.firebase.FirebaseApp

import com.example.fitquest.module2.SmartGoalSetting
import com.example.fitquest.module2.CreateGoal
import com.example.fitquest.module2.GoalDetails
import com.example.fitquest.module2.EditGoal

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("SuspiciousIndentation")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()

        setContent {
            val viewModel: UserViewModel = viewModel()
            val userProfile by viewModel.userProfile
            val isLoading by viewModel.isLoading

            FitQuestTheme {
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PrimaryColor),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SecondaryColor)
                    }
                } else {
                    // Determine the start destination based on user profile availability
                    val startDestination = if (userProfile != null) {
                        WorkoutStreakManager.syncFromFirebase(this)
                        Screens.Home.screen  // or any other screen if the user is logged in
                    } else {
                        Screens.Login.screen
                    }

                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                    ) {
                        // Auth screens
                        composable(Screens.Login.screen) { LoginScreen(navController/*, ::refreshUserProfile*/) }
                        composable(Screens.SignUp.screen) { SignupScreen(navController) }

                        //Main navigation
                        composable(Screens.Home.screen){ Home(navController) }

                        // Module 1
                        composable(Screens.Personalization.screen) {  Personalization(navController)  }

                        //Module 6
                        composable(Screens.Progress.screen) { ProgressList(navController, user = userProfile) }

                        //Module 7
                        composable(Screens.WorkoutList.screen){ WorkoutList(navController, user = userProfile) }
                        composable(Screens.CreateWorkout.screen){ CreateWorkout(navController, user = userProfile) }
                        composable(Screens.DetailWorkout.screen){ DetailWorkout(navController, user = userProfile) }
                        composable(Screens.EditWorkout.screen){ EditWorkout(navController, user = userProfile) }
                        composable(Screens.WorkoutSession.screen) {WorkoutSession(navController, user = userProfile)}

                        //Module 2 - Goals
                        composable(Screens.SmartGoals.screen) { 
                            SmartGoalSetting(navController, user = userProfile) 
                        }
                        composable(Screens.CreateGoal.screen) { 
                            CreateGoal(navController, user = userProfile) 
                        }
                        composable(
                            route = Screens.GoalDetails.screen,
                            arguments = listOf(navArgument("goalId") { type = NavType.StringType })
                        ) {
                            GoalDetails(navController = navController, user = userProfile)
                        }
                        composable(
                            route = Screens.EditGoal.screen,
                            arguments = listOf(navArgument("goalId") { type = NavType.StringType })
                        ) {
                            EditGoal(navController = navController, user = userProfile)
                        }
                    }
                }
            }
        }
    }
}