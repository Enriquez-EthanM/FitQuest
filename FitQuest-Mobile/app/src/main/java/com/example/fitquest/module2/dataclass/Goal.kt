package com.example.fitquest.module2.dataclass

import java.util.*

data class Goal(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val type: GoalType = GoalType.WEIGHT_LOSS,
    val title: String = "",
    val description: String = "",
    val targetValue: Double = 0.0,
    val currentValue: Double = 0.0,
    val measurementType: String = "",
    val targetDate: Long = System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000L), // 30 days from now
    val createdDate: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val isArchived: Boolean = false,
    val milestones: List<GoalMilestone> = emptyList()
)

enum class GoalType(val displayName: String) {
    WEIGHT_LOSS("Weight Loss"),
    MUSCLE_GAIN("Muscle Gain"), 
    ENDURANCE("Endurance"),
    FLEXIBILITY("Flexibility"),
    STRENGTH("Strength"),
    GENERAL_FITNESS("General Fitness")
}

data class GoalProgress(
    val id: String = UUID.randomUUID().toString(),
    val goalId: String = "",
    val value: Double = 0.0,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class GoalMilestone(
    val id: String = UUID.randomUUID().toString(),
    val goalId: String = "",
    val title: String = "",
    val targetValue: Double = 0.0,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null
)