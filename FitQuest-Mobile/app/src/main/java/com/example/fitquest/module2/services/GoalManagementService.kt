package com.example.fitquest.module2.services

import android.util.Log
import com.example.fitquest.module2.dataclass.Goal
import com.example.fitquest.module2.dataclass.GoalProgress
import com.google.firebase.database.*
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import java.util.*

class GoalManagementService {
    private val database = FirebaseDatabase.getInstance()
    private val goalsRef = database.reference.child("goals")
    private val usersRef = database.reference.child("users")

    suspend fun getGoalProgress(userId: String, goalId: String): Result<List<GoalProgress>> {
        return try {
            Log.d("GoalManagementService", "Getting progress for user: $userId, goal: $goalId")
            
            val snapshot = usersRef
                .child(userId)
                .child("goalProgress")
                .orderByChild("goalId")
                .equalTo(goalId)
                .get()
                .await()

            val progressList = mutableListOf<GoalProgress>()
            
            snapshot.children.forEach { child ->
                child.getValue(GoalProgress::class.java)?.let { progress ->
                    progressList.add(progress)
                }
            }
            
            // Sort by timestamp
            progressList.sortBy { it.timestamp }
            
            Log.d("GoalManagementService", "Found ${progressList.size} progress entries")
            Result.success(progressList)
            
        } catch (e: Exception) {
            Log.e("GoalManagementService", "Error getting goal progress", e)
            Result.failure(e)
        }
    }

    suspend fun addProgress(progress: GoalProgress, userId: String): Result<String> {
        return try {
            val progressRef = usersRef
                .child(userId)
                .child("goalProgress")
                .push()
            
            val progressWithId = progress.copy(id = progressRef.key ?: "")
            progressRef.setValue(progressWithId).await()
            
            Result.success(progressRef.key ?: "")
        } catch (e: Exception) {
            Log.e("GoalManagementService", "Error adding progress", e)
            Result.failure(e)
        }
    }

    suspend fun createGoal(goal: Goal): Result<String> {
        return try {
            val goalsRef = usersRef
                .child(goal.userId)
                .child("goals")
                .push()
            
            val goalWithId = goal.copy(id = goalsRef.key ?: "")
            goalsRef.setValue(goalWithId).await()
            
            Result.success(goalsRef.key ?: "")
        } catch (e: Exception) {
            Log.e("GoalManagementService", "Error creating goal", e)
            Result.failure(e)
        }
    }

    suspend fun getUserGoals(userId: String): Result<List<Goal>> {
        return try {
            val snapshot = usersRef
                .child(userId)
                .child("goals")
                .get()
                .await()

            val goalsList = mutableListOf<Goal>()
            
            snapshot.children.forEach { child ->
                child.getValue(Goal::class.java)?.let { goal ->
                    goalsList.add(goal)
                }
            }
            
            Result.success(goalsList)
        } catch (e: Exception) {
            Log.e("GoalManagementService", "Error getting user goals", e)
            Result.failure(e)
        }
    }

    suspend fun getGoalById(userId: String, goalId: String): Goal? {
        Log.d("GoalManagementService", "Getting goal by ID: $goalId for user: $userId")
        return try {
            val database = FirebaseDatabase.getInstance()
            val goalRef = database.getReference("users/$userId/goals/$goalId")
            
            val snapshot = goalRef.get().await()
            
            if (snapshot.exists()) {
                val goal = snapshot.getValue<Goal>()?.copy(id = goalId)
                Log.d("GoalManagementService", "Goal found: ${goal?.title}")
                goal
            } else {
                Log.d("GoalManagementService", "Goal not found: $goalId")
                null
            }
        } catch (e: Exception) {
            Log.e("GoalManagementService", "Error getting goal by ID: ${e.message}")
            null
        }
    }

    suspend fun updateGoal(goal: Goal): Result<Unit> {
        return try {
            usersRef
                .child(goal.userId)
                .child("goals")
                .child(goal.id)
                .setValue(goal)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("GoalManagementService", "Error updating goal", e)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(userId: String, goalId: String): Result<Unit> {
        return try {
            usersRef
                .child(userId)
                .child("goals")
                .child(goalId)
                .removeValue()
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("GoalManagementService", "Error deleting goal", e)
            Result.failure(e)
        }
    }
}