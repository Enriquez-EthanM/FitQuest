package com.example.fitquest

//import com.example.fitquest.module2.SmartGoalSetting
//import com.example.fitquest.module2.CreateGoal
//import com.example.fitquest.module2.GoalDetails
//import com.example.fitquest.module2.EditGoal
//import com.example.fitquest.module3.LeaderboardScreen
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
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fitquest.module1.ForgotPassword
import com.example.fitquest.module1.LoginScreen
import com.example.fitquest.module1.Onboarding
import com.example.fitquest.module1.Personalization
import com.example.fitquest.module1.SignupScreen
import com.example.fitquest.module2.CreateGoal
import com.example.fitquest.module2.EditGoal
import com.example.fitquest.module2.GoalDetails
import com.example.fitquest.module2.SmartGoalSetting
import com.example.fitquest.module3.WorkoutStreakCelebration
import com.example.fitquest.module3.WorkoutStreakManager
import com.example.fitquest.module3.SquatCounterScreen
import com.example.fitquest.module3.SquatCalibrationScreen
import com.example.fitquest.module4.AddBuddyScreen
import com.example.fitquest.module4.BuddiesScreen
import com.example.fitquest.module4.GroupsTab
import com.example.fitquest.module4.viewmodels.BuddyViewModel
import com.example.fitquest.module6and7.CreateWorkout
import com.example.fitquest.module6and7.DetailWorkout
import com.example.fitquest.module6and7.EditWorkout
import com.example.fitquest.module6and7.ProgressList
import com.example.fitquest.module6and7.WorkoutList
import com.example.fitquest.module6and7.WorkoutSession
import com.example.fitquest.module6and7.WorkoutQuizChallenge
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.module5.ExerciseGuideDetails
import com.example.fitquest.module5.ExerciseGuideMenu
import com.example.fitquest.module5.repo.ExerciseGuideRepository
import com.example.fitquest.module5.LearningHubMenu
import com.example.fitquest.module5.PremadeWorkoutsDetails
import com.example.fitquest.module5.PremadeWorkoutsMenu
import com.example.fitquest.navigation.Home
import com.example.fitquest.ui.theme.FitQuestTheme
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.viewmodels.UserViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth


class MainActivity : ComponentActivity() {
    private lateinit var authStateListener: FirebaseAuth.AuthStateListener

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
            val buddy: BuddyViewModel = viewModel()

            // Add Firebase AuthStateListener to refresh user profile when auth state changes
            LaunchedEffect(Unit) {
                authStateListener = FirebaseAuth.AuthStateListener { auth ->
                    // Trigger user profile refresh whenever auth state changes (login/logout)
                    viewModel.fetchUserProfile()
                }
                FirebaseHelper.auth.addAuthStateListener(authStateListener)
            }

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
                        Screens.Onboarding.screen
                    }

                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                    ) {

                        //Main navigation
                        composable("home") {
                            Home(navController = navController, user = userProfile)
                        }

                        // Module 1
                        composable(Screens.Personalization.screen) { Personalization(navController) }
                        composable(Screens.ForgotPassword.screen){ ForgotPassword(
                            navController = navController,
                            onBack = { navController.popBackStack() },
                            viewModel = viewModel
                        ) }
                        // Onboarding
                        composable(Screens.Onboarding.screen) { Onboarding(navController) }
                        // Auth screens
                        composable(Screens.Login.screen) { LoginScreen(navController, viewModel) }
                        composable(Screens.SignUp.screen) { SignupScreen(navController) }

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

                        //Module 3
                        composable(Screens.WorkoutStreakCelebration.screen) {
                            WorkoutStreakCelebration(navController, user = userProfile)
                        }
                        composable(Screens.SquatCounter.screen) {
                            SquatCalibrationScreen(navController)
                        }
                        composable(Screens.SquatCalibration.screen) {
                            SquatCounterScreen(navController)
                        }
                        composable(Screens.Leaderboard.screen) {
                            com.example.fitquest.module3.LeaderboardScreen(navController)
                        }
                        composable(
                            route = Screens.WeeklyChallengeCompletion.screen,
                            arguments = listOf(
                                navArgument("squatCount") { type = NavType.IntType },
                                navArgument("xpEarned") { type = NavType.IntType },
                                navArgument("userRank") { type = NavType.IntType },
                                navArgument("previousLevel") { type = NavType.IntType },
                                navArgument("currentLevel") { type = NavType.IntType },
                                navArgument("totalUsers") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val squatCount = backStackEntry.arguments?.getInt("squatCount") ?: 0
                            val xpEarned = backStackEntry.arguments?.getInt("xpEarned") ?: 0
                            val userRank = backStackEntry.arguments?.getInt("userRank") ?: 1
                            val previousLevel = backStackEntry.arguments?.getInt("previousLevel") ?: 1
                            val currentLevel = backStackEntry.arguments?.getInt("currentLevel") ?: 1
                            val totalUsers = backStackEntry.arguments?.getInt("totalUsers") ?: 1
                            
                            com.example.fitquest.module3.WeeklyChallengeCompletionScreen(
                                navController = navController,
                                squatCount = squatCount,
                                xpEarned = xpEarned,
                                userRank = userRank,
                                previousLevel = previousLevel,
                                currentLevel = currentLevel,
                                totalUsersInLeaderboard = totalUsers
                            )
                        }

                        //Module 4 - Buddies
                        composable(Screens.Buddies.screen) {
                            BuddiesScreen(
                                navController = navController,
                                viewModel = buddy  // Use the Module4UserViewModel instance
                            )
                        }
                        composable(Screens.Groups.screen) {
                            GroupsTab(navController = navController)
                        }
                        composable(Screens.AddBuddyScreen.screen) {
                            AddBuddyScreen(
                                navController = navController,
                                user = userProfile, // Pass the current user
                                onAddBuddy = { buddy.addBuddy(it) }, // Use ViewModel's addBuddy method
                                onCancelBuddy = { buddy.cancelBuddy(it) } // Use ViewModel's cancelBuddy method
                            )
                        }
                        composable(
                            route = Screens.GroupDetails.screen,
                            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val groupId = backStackEntry.arguments?.getString("groupId") ?: return@composable
                            com.example.fitquest.module4.GroupDetailsScreen(navController, groupId)
                        }
                        composable(
                            route = Screens.GroupChallenge.screen,
                            arguments = listOf(navArgument("challengeId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val challengeId = backStackEntry.arguments?.getString("challengeId") ?: return@composable
                            com.example.fitquest.module4.GroupChallengeScreen(navController, challengeId)
                        }

                        //Module 5
                        // Learning Hub menu
                        composable(Screens.LearningHubMenu.screen) {
                            LearningHubMenu(navController)
                        }

                        // Exercise Guide menu (dynamic list)
                        composable(Screens.ExerciseGuideMenu.screen) {
                            ExerciseGuideMenu(navController)
                        }

                        // Exercise Guide details
                        composable(
                            route = Screens.ExerciseGuideDetails.screen,
                            arguments = listOf(navArgument("pageId") { type = NavType.StringType })
                        ) {
                            val pageId = it.arguments?.getString("pageId") ?: return@composable
                            val page = ExerciseGuideRepository.getPageById(pageId)

                            if (page != null) {
                                ExerciseGuideDetails(page = page, navController = navController)
                            } else {
                                Text("Page not found.")
                            }
                        }

                        //Premade Workouts
                        composable(Screens.PremadeWorkoutsMenu.screen){
                            PremadeWorkoutsMenu(navController)
                        }

                        composable(
                            route = Screens.PremadeWorkoutsDetails.screen,
                            arguments = listOf(navArgument("workoutId") { type = NavType.StringType })
                        ) { backStackEntry ->

                            val workoutId = backStackEntry.arguments?.getString("workoutId") ?: ""

                            PremadeWorkoutsDetails(
                                premadeWorkoutId = workoutId,
                                navController = navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            )
                        }


                        //Module 6 - Analytics and progress Tracking
                        composable(Screens.Progress.screen) {
                            ProgressList(
                                navController,
                                user = userProfile
                            )
                        }

                        //Module 7
                        composable(Screens.WorkoutList.screen) {
                            WorkoutList(
                                navController = navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            )
                        }
                        composable(Screens.CreateWorkout.screen) {
                            CreateWorkout(
                                navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            )
                        }
                        composable(Screens.DetailWorkout.screen) {
                            DetailWorkout(
                                navController = navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            )
                        }
                        composable(Screens.EditWorkout.screen) {
                            EditWorkout(
                                navController,
                                user = userProfile,
                                workoutViewModel = workoutViewModel
                            )
                        }
                        composable(Screens.WorkoutSession.screen) {
                            WorkoutSession(navController, user = userProfile)
                        }
                        
                        composable(
                            route = Screens.WorkoutQuizChallenge.screen,
                            arguments = listOf(
                                navArgument("workoutName") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val workoutName = backStackEntry.arguments?.getString("workoutName")
                            WorkoutQuizChallenge(
                                navController = navController,
                                workoutName = workoutName,
                                user = userProfile
                            )
                        }

                    }
                }
            }
        }
    }
}