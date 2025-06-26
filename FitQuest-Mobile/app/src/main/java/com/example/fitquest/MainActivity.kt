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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fitquest.navigation.Home
import com.example.fitquest.module1.LoginScreen
import com.example.fitquest.module1.Personalization
import com.example.fitquest.module1.SignupScreen
import com.example.fitquest.module6and7.CreateWorkout
import com.example.fitquest.module6and7.DetailWorkout
import com.example.fitquest.module6and7.EditWorkout
import com.example.fitquest.module6and7.ProgressList
import com.example.fitquest.module6and7.WorkoutList
import com.example.fitquest.module6and7.WorkoutSession
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.FitQuestTheme
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.viewmodels.UserViewModel
import com.google.firebase.FirebaseApp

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
            val workoutViewModel: WorkoutViewModel = viewModel()
            val workoutLogsViewModel: WorkoutLogViewModel = viewModel()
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
                        composable(Screens.WorkoutList.screen) {
                            WorkoutList(
                                navController = navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            )
                        }
                        composable(Screens.CreateWorkout.screen){
                            CreateWorkout(
                                navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            ) }
                        composable(Screens.DetailWorkout.screen) {
                            DetailWorkout(
                                navController = navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            )
                        }
                        composable(Screens.EditWorkout.screen){
                            EditWorkout(
                                navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            ) }
                        composable(Screens.WorkoutSession.screen) {WorkoutSession(navController, user = userProfile)}
                    }
                }
            }
        }
    }
}



