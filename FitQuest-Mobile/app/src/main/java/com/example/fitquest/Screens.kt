package com.example.fitquest

sealed class Screens(val screen: String) {

    //Navbar screens
    data object Home: Screens("Home")

    //Auth Screens & User management module 1
    data object Login : Screens("Login")
    data object SignUp : Screens("Signup")
    data object Personalization: Screens("Personalization")
    data object Onboarding: Screens("Onboarding")
    data object ForgotPassword: Screens("ForgotPassword")

    //Module 2 - SMART Goals
    data object SmartGoals: Screens("SmartGoals")
    data object CreateGoal: Screens("CreateGoal")
    data object GoalDetails: Screens("goal_details/{goalId}") {
        fun createRoute(goalId: String) = "goal_details/$goalId"
    }
    data object EditGoal: Screens("edit_goal/{goalId}") {
        fun createRoute(goalId: String) = "edit_goal/$goalId"
    }

    //Streak screens module 3
    data object WorkoutStreakCelebration: Screens("WorkoutStreakCelebration")
    data object SquatCalibration: Screens("SquatCalibration")
    data object SquatCounter: Screens("SquatCounter")
    data object WeeklyChallengeCompletion: Screens("WeeklyChallengeCompletion/{squatCount}/{xpEarned}/{userRank}/{previousLevel}/{currentLevel}/{totalUsers}") {
        fun createRoute(squatCount: Int, xpEarned: Int, userRank: Int, previousLevel: Int, currentLevel: Int, totalUsers: Int) =
            "WeeklyChallengeCompletion/$squatCount/$xpEarned/$userRank/$previousLevel/$currentLevel/$totalUsers"
    }
    data object Leaderboard: Screens("Leaderboard")

    //Module 4 - Buddies
    data object Buddies: Screens("Buddies")
    data object Groups: Screens("Groups")
    data object AddBuddyScreen: Screens("AddBuddyScreen")
    data object WorkoutReminders: Screens("WorkoutReminders")
    data object GroupDetails: Screens("GroupDetails/{groupId}") {
        fun createRoute(groupId: String) = "GroupDetails/$groupId"
    }
    data object GroupChallenge: Screens("GroupChallenge/{challengeId}") {
        fun createRoute(challengeId: String) = "GroupChallenge/$challengeId"
    }

    //Module 5 - Learning Hub
    data object LearningHubMenu: Screens("LearningHubMenu")
    //Exercise Guide screens
    data object ExerciseGuideMenu: Screens("ExerciseGuideMenu")
    data object ExerciseGuideDetails : Screens("ExerciseGuideDetails/{pageId}") {
        fun passId(pageId: String) = "ExerciseGuideDetails/$pageId"
    }
    //Premade Workout Screens
    data object PremadeWorkoutsMenu: Screens("PremadeWorkoutsMenu")
    data object PremadeWorkoutsDetails : Screens("PremadeWorkoutsDetails/{workoutId}") {
        fun passId(workoutId: String) = "PremadeWorkoutsDetails/$workoutId"
    }

    //Logs screens module 6
    //Analytics Screen
    data object Progress: Screens("Progress")

    //Workout screens module 7
    //CRUD operations
    data object WorkoutList: Screens("WorkoutList")
    data object CreateWorkout: Screens("CreateWorkout")
    data object DetailWorkout: Screens("Workout Details")
    data object EditWorkout: Screens("EditWorkout")
    //workout Session Screen
    data object WorkoutSession: Screens("WorkoutSession")
    //Quiz Challenge Screen
    data object WorkoutQuizChallenge: Screens("WorkoutQuizChallenge/{workoutName}") {
        fun createRoute(workoutName: String) = "WorkoutQuizChallenge/${workoutName.replace(" ", "_")}"
    }
}