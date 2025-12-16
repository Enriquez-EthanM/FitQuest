package com.example.fitquest.module6and7

import android.content.Context
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module6and7.dataclass.CompletedExercise
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import com.example.fitquest.module3.XPManager
import com.example.fitquest.module3.WorkoutStreakManager

fun startWorkout(workout: Workout, navController: NavHostController) {
    navController.currentBackStackEntry?.savedStateHandle?.set("workoutToStart", workout)
    navController.navigate(Screens.WorkoutSession.screen)
}

fun logWorkoutSession(
    workout: Workout,
    completedSetsMap: Map<String, Int>,
    muscleGroupMap: Map<String, String>,
    repsMap: Map<String, Int>,
    weightMap: Map<String, Double>,
    context: Context,
    navController: NavHostController,
    user: User,
    completed: Boolean
) {
    if (user.id != null) {
        val completedExercises = workout.exercises.map {
            val name = it.name
            CompletedExercise(
                name = name,
                muscleGroup = muscleGroupMap[name] ?: it.muscleGroup,
                setsCompleted = completedSetsMap[name] ?: 0,
                totalSets = it.sets,
                reps = repsMap[name] ?: it.reps,
                weight = weightMap[name] ?: it.weight.toDouble()
            )
        }

        val workoutLog = WorkoutLog(
            uid = user.id,
            workoutId = workout.id,
            workoutName = workout.name,
            completedExercises = completedExercises,
            completed = completed
        )

        val logRef = FirebaseHelper.databaseReference
            .child("users").child(user.id)
            .child("workoutLogs").child(workoutLog.id)

        logRef.setValue(workoutLog)
            .addOnSuccessListener {
                showToast(context, "Congratulations on completing your workout!")
                
                // Award XP for the completed workout
                if (completed) {
                    android.util.Log.d("WorkoutRepository", "Logging workout for user: ${user.id}")
                    val currentStreak = WorkoutStreakManager.getCurrentStreak(context)
                    
                    XPManager.awardXPForSquatWorkout(
                        userId = user.id,
                        userStreak = currentStreak,
                        currentLevel = user.userLevel,
                        currentXP = user.userXP,
                        lastWeeklyChallengeDate = user.lastWeeklyChallengeDate
                    ) { xpGained, weeklyBonusAwarded ->
                        android.util.Log.d("WorkoutRepository", "XP Awarded: $xpGained (Weekly: $weeklyBonusAwarded)")
                        if (weeklyBonusAwarded) {
                            showToast(context, "Weekly Challenge Complete! +$xpGained XP")
                        }
                    }
                }
                
                // Navigate to quiz challenge
                navController.navigate(Screens.WorkoutQuizChallenge.createRoute(workout.name)) {
                    popUpTo(Screens.WorkoutSession.screen) { inclusive = true }
                }
            }
            .addOnFailureListener {
                showToast(context, "Failed to log workout")
            }
    } else {
        showToast(context, "Failed to retrieve User Information")
    }
}

fun updateAttendanceGoalInDb(
    userId: String,
    newGoal: Int,
    context: Context,
    onSuccess: () -> Unit = {},
    onFailure: (Exception) -> Unit = {}
) {
    FirebaseHelper.databaseReference
        .child("users")
        .child(userId)
        .child("attendanceGoal")
        .setValue(newGoal)
        .addOnSuccessListener {
            showToast(context, "Attendance goal updated")
            onSuccess()
        }
        .addOnFailureListener { exception ->
            showToast(context, "Failed to update attendance goal")
            onFailure(exception)
        }
}
