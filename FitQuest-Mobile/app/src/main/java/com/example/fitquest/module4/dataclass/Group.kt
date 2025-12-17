package com.example.fitquest.module4.dataclass

data class Group(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val createdBy: String = "",
    val members: List<String> = emptyList(), // List of user IDs (max 1 per user)
    val pendingRequests: List<String> = emptyList(), // Users requesting to join
    val pendingInvites: Map<String, Long> = emptyMap(), // userId -> inviteTime
    val isPublic: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val activeChallengeId: String = "", // Current active challenge ID
    val totalMembers: Int = 0 // Cache for UI
)
