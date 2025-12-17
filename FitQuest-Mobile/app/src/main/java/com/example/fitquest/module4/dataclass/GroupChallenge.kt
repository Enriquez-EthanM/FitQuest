package com.example.fitquest.module4.dataclass

data class GroupChallenge(
    val id: String = "",
    val groupId: String = "",
    val title: String = "Do As Many Push-Ups & Squats As Your Group",
    val description: String = "Compete with your group members to complete as many push-ups and squats as possible!",
    val targetCount: Int = 500, // e.g., 500 total squats/pushups
    val currentCount: Int = 0, // Running total
    val exerciseType: String = "both", // "squats", "pushups", or "both"
    val participants: Map<String, Int> = emptyMap(), // userId -> count completed
    val completed: Boolean = false,
    val completedBy: List<String> = emptyList(), // Who finished the challenge
    val xpRewardType: String = "CONTRIBUTION_BASED", // EQUAL or CONTRIBUTION_BASED
    val totalXPReward: Int = 500,
    val xpAwarded: Map<String, Int> = emptyMap(), // userId -> xp given
    val status: String = "ACTIVE", // ACTIVE, COMPLETED, CANCELLED
    val createdBy: String = "admin", // Only app admin creates challenges
    val isAdminCreated: Boolean = true, // System challenge flag
    val startDate: Long = System.currentTimeMillis(),
    val endDate: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000), // 1 week default
    val createdAt: Long = System.currentTimeMillis()
)
