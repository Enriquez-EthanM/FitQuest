package com.example.fitquest.module2.viewmodels

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitquest.module2.dataclass.Goal
import com.example.fitquest.module2.dataclass.GoalProgress
import com.example.fitquest.module2.services.GoalManagementService
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GoalViewModel : ViewModel() {
    
    private val goalManagementService = GoalManagementService()
    
    private val _goals = MutableStateFlow<List<Goal>>(emptyList())
    val goals: StateFlow<List<Goal>> = _goals.asStateFlow()
    
    private val _selectedGoal = MutableStateFlow<Goal?>(null)
    val selectedGoal: StateFlow<Goal?> = _selectedGoal.asStateFlow()
    
    private val _goalProgress = MutableStateFlow<List<GoalProgress>>(emptyList())
    val goalProgress: StateFlow<List<GoalProgress>> = _goalProgress.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadUserGoals(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            goalManagementService.getUserGoals(userId).fold(
                onSuccess = { goalsList ->
                    _goals.value = goalsList
                },
                onFailure = { exception ->
                    Log.e("GoalViewModel", "Failed to load goals", exception)
                    _goals.value = emptyList()
                }
            )
            _isLoading.value = false
        }
    }

    fun createGoal(goal: Goal, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            goalManagementService.createGoal(goal).fold(
                onSuccess = { goalId ->
                    Toast.makeText(context, "Goal created successfully!", Toast.LENGTH_SHORT).show()
                    loadUserGoals(goal.userId)
                    onSuccess()
                },
                onFailure = { exception ->
                    Log.e("GoalViewModel", "Failed to create goal", exception)
                    Toast.makeText(context, "Failed to create goal", Toast.LENGTH_SHORT).show()
                }
            )
            _isLoading.value = false
        }
    }

    fun updateGoal(goal: Goal, context: Context) {
        viewModelScope.launch {
            goalManagementService.updateGoal(goal).fold(
                onSuccess = {
                    Toast.makeText(context, "Goal updated successfully!", Toast.LENGTH_SHORT).show()
                    loadUserGoals(goal.userId)
                    _selectedGoal.value = goal // Update selected goal
                },
                onFailure = { exception ->
                    Log.e("GoalViewModel", "Failed to update goal", exception)
                    Toast.makeText(context, "Failed to update goal", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    fun deleteGoal(userId: String, goalId: String, context: Context) {
        viewModelScope.launch {
            goalManagementService.deleteGoal(userId, goalId).fold(
                onSuccess = {
                    Toast.makeText(context, "Goal deleted successfully!", Toast.LENGTH_SHORT).show()
                    loadUserGoals(userId)
                    // Clear selected goal if it was deleted
                    if (_selectedGoal.value?.id == goalId) {
                        _selectedGoal.value = null
                    }
                },
                onFailure = { exception ->
                    Log.e("GoalViewModel", "Failed to delete goal", exception)
                    Toast.makeText(context, "Failed to delete goal", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    fun addProgress(progress: GoalProgress, userId: String, context: Context) {
        viewModelScope.launch {
            goalManagementService.addProgress(progress, userId).fold(
                onSuccess = { progressId ->
                    Toast.makeText(context, "Progress added!", Toast.LENGTH_SHORT).show()
                    loadGoalProgress(userId, progress.goalId)
                    // Update the goal's current value
                    _selectedGoal.value?.let { goal ->
                        val updatedGoal = goal.copy(currentValue = progress.value)
                        updateGoal(updatedGoal, context)
                    }
                },
                onFailure = { exception ->
                    Log.e("GoalViewModel", "Failed to add progress", exception)
                    Toast.makeText(context, "Failed to add progress", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    fun loadGoalProgress(userId: String, goalId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d("GoalViewModel", "Starting to load progress for goal: $goalId")
            
            try {
                val result = goalManagementService.getGoalProgress(userId, goalId)
                result.onSuccess { progressList ->
                    Log.d("GoalViewModel", "Progress loaded successfully: ${progressList.size} entries")
                    _goalProgress.value = progressList
                }.onFailure { exception ->
                    Log.e("GoalViewModel", "Failed to load progress", exception)
                    _goalProgress.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("GoalViewModel", "Exception loading progress", e)
                _goalProgress.value = emptyList()
            } finally {
                _isLoading.value = false
                Log.d("GoalViewModel", "Loading complete, isLoading = false")
            }
        }
    }

    fun selectGoal(goal: Goal) {
        Log.d("GoalViewModel", "Selecting goal: ${goal.id} - ${goal.title}")
        _selectedGoal.value = goal
        
        // Load progress for this goal
        val currentUser = FirebaseAuth.getInstance().currentUser
        currentUser?.uid?.let { userId ->
            Log.d("GoalViewModel", "Loading progress for goal: ${goal.id}")
            loadGoalProgress(userId, goal.id)
        } ?: run {
            Log.e("GoalViewModel", "No current user found")
            _isLoading.value = false // Make sure loading is false if no user
        }
    }

    fun calculateProgress(goal: Goal): Float {
        return if (goal.targetValue > 0) {
            (goal.currentValue / goal.targetValue).toFloat().coerceAtMost(1.0f)
        } else {
            0f
        }
    }

    fun clearSelectedGoal() {
        _selectedGoal.value = null
        _goalProgress.value = emptyList()
    }
    fun loadSpecificGoal(userId: String, goalId: String) {
        Log.d("GoalViewModel", "Loading specific goal: $goalId for user: $userId")
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val goal = goalManagementService.getGoalById(userId, goalId)
                if (goal != null) {
                    Log.d("GoalViewModel", "Goal loaded: ${goal.title}")
                    _selectedGoal.value = goal
                } else {
                    Log.e("GoalViewModel", "Goal not found: $goalId")
                }
            } catch (e: Exception) {
                Log.e("GoalViewModel", "Error loading goal: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}