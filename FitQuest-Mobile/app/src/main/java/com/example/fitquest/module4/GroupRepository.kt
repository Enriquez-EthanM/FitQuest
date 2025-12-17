package com.example.fitquest.module4

import android.util.Log
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.module4.dataclass.Group
import com.example.fitquest.module4.dataclass.GroupChallenge
import kotlinx.coroutines.tasks.await

object GroupRepository {

    /**
     * Create a new group (user can only have 1 group)
     */
    fun createGroup(
        name: String,
        description: String,
        isPublic: Boolean = true,
        userId: String,
        onSuccess: (groupId: String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val groupId = FirebaseHelper.databaseReference.child("groups").push().key ?: return
        val challengeId = FirebaseHelper.databaseReference.child("groupChallenges").push().key ?: return
        
        val newGroup = Group(
            id = groupId,
            name = name,
            description = description,
            createdBy = userId,
            members = listOf(userId),
            isPublic = isPublic,
            activeChallengeId = challengeId // Set challenge ID during group creation
        )

        FirebaseHelper.databaseReference.child("groups").child(groupId).setValue(newGroup)
            .addOnSuccessListener {
                // Create default challenge for the group
                val defaultChallenge = GroupChallenge(
                    id = challengeId,
                    groupId = groupId,
                    title = "Do as many push ups as you can",
                    description = "Compete with your group members to complete as many push-ups as possible!",
                    targetCount = 500,
                    currentCount = 0,
                    exerciseType = "pushups",
                    participants = mutableMapOf(),
                    xpRewardType = "CONTRIBUTION_BASED",
                    totalXPReward = 500,
                    status = "ACTIVE",
                    createdBy = "admin",
                    isAdminCreated = true
                )
                
                FirebaseHelper.databaseReference.child("groupChallenges").child(challengeId)
                    .setValue(defaultChallenge)
                    .addOnSuccessListener {
                        // Update user's group reference (only 1 group)
                        FirebaseHelper.databaseReference.child("users").child(userId)
                            .child("userGroup").setValue(groupId)
                            .addOnSuccessListener {
                                Log.d("GroupRepository", "Group created: $groupId with challenge: $challengeId")
                                onSuccess(groupId)
                            }
                            .addOnFailureListener { e ->
                                onFailure(e.message ?: "Failed to link group to user")
                            }
                    }
                    .addOnFailureListener { e ->
                        onFailure(e.message ?: "Failed to create challenge")
                    }
            }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to create group")
            }
    }

    /**
     * Get user's single group (or null if no group)
     */
    fun getUserGroup(
        userId: String,
        onSuccess: (group: Group?) -> Unit,
        onFailure: (String) -> Unit
    ) {
        FirebaseHelper.databaseReference.child("users").child(userId).child("userGroup").get()
            .addOnSuccessListener { snapshot ->
                val groupId = snapshot.value as? String
                if (!groupId.isNullOrEmpty()) {
                    FirebaseHelper.databaseReference.child("groups").child(groupId).get()
                        .addOnSuccessListener { groupSnapshot ->
                            val group = groupSnapshot.getValue(Group::class.java)
                            onSuccess(group)
                        }
                        .addOnFailureListener { e ->
                            onFailure(e.message ?: "Failed to fetch group")
                        }
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to get user group")
            }
    }

    /**
     * Get all public groups for suggestions
     */
    fun getPublicGroups(
        onSuccess: (groups: List<Group>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        FirebaseHelper.databaseReference.child("groups").get()
            .addOnSuccessListener { snapshot ->
                val groups = mutableListOf<Group>()
                snapshot.children.forEach { child ->
                    try {
                        val group = child.getValue(Group::class.java)
                        if (group != null && group.isPublic) {
                            groups.add(group)
                        }
                    } catch (e: Exception) {
                        Log.e("GroupRepository", "Failed to parse group: ${e.message}")
                    }
                }
                onSuccess(groups)
            }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to fetch public groups")
            }
    }

    /**
     * Request to join a group
     */
    fun requestToJoinGroup(
        groupId: String,
        userId: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val groupRef = FirebaseHelper.databaseReference.child("groups").child(groupId)
        
        groupRef.get().addOnSuccessListener { snapshot ->
            try {
                val group = snapshot.getValue(Group::class.java)
                if (group != null) {
                    val updatedRequests = group.pendingRequests.toMutableList()
                    if (!updatedRequests.contains(userId)) {
                        updatedRequests.add(userId)
                        groupRef.child("pendingRequests").setValue(updatedRequests)
                            .addOnSuccessListener { onSuccess() }
                            .addOnFailureListener { e -> onFailure(e.message ?: "Failed") }
                    } else {
                        onFailure("Already requested")
                    }
                }
            } catch (e: Exception) {
                Log.e("GroupRepository", "Failed to parse group: ${e.message}")
                onFailure(e.message ?: "Failed to parse group")
            }
        }.addOnFailureListener { e ->
            onFailure(e.message ?: "Failed to get group")
        }
    }

    /**
     * Accept user into group
     */
    fun acceptGroupRequest(
        groupId: String,
        requestingUserId: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val groupRef = FirebaseHelper.databaseReference.child("groups").child(groupId)
        
        groupRef.get().addOnSuccessListener { snapshot ->
            try {
                val group = snapshot.getValue(Group::class.java)
                if (group != null) {
                    val updatedMembers = group.members.toMutableList()
                    val updatedRequests = group.pendingRequests.toMutableList()
                    
                    updatedRequests.remove(requestingUserId)
                    updatedMembers.add(requestingUserId)
                    
                    groupRef.updateChildren(mapOf(
                        "members" to updatedMembers,
                        "pendingRequests" to updatedRequests,
                        "totalMembers" to updatedMembers.size
                    )).addOnSuccessListener {
                        // Update user's group reference
                        FirebaseHelper.databaseReference.child("users").child(requestingUserId)
                            .child("userGroup").setValue(groupId)
                            .addOnSuccessListener { onSuccess() }
                            .addOnFailureListener { e -> onFailure(e.message ?: "Failed") }
                    }
                        .addOnFailureListener { e -> onFailure(e.message ?: "Failed") }
                }
            } catch (e: Exception) {
                Log.e("GroupRepository", "Failed to parse group: ${e.message}")
                onFailure(e.message ?: "Failed to parse group")
            }
        }.addOnFailureListener { e ->
            onFailure(e.message ?: "Failed to get group")
        }
    }

    /**
     * Create a new group challenge
     */
    fun createGroupChallenge(
        groupId: String,
        title: String,
        description: String,
        targetCount: Int,
        totalXPReward: Int,
        onSuccess: (challengeId: String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val challengeId = FirebaseHelper.databaseReference.child("groupChallenges").push().key ?: return
        
        val newChallenge = GroupChallenge(
            id = challengeId,
            groupId = groupId,
            title = title,
            description = description,
            targetCount = targetCount,
            totalXPReward = totalXPReward
        )

        FirebaseHelper.databaseReference.child("groupChallenges").child(challengeId).setValue(newChallenge)
            .addOnSuccessListener {
                // Set as active challenge for group
                FirebaseHelper.databaseReference.child("groups").child(groupId)
                    .child("activeChallengeId").setValue(challengeId)
                    .addOnSuccessListener { onSuccess(challengeId) }
                    .addOnFailureListener { e -> onFailure(e.message ?: "Failed") }
            }
            .addOnFailureListener { e ->
                onFailure(e.message ?: "Failed to create challenge")
            }
    }

    /**
     * Get active challenge for a group
     */
    fun getActiveChallenge(
        groupId: String,
        onSuccess: (challenge: GroupChallenge?) -> Unit,
        onFailure: (String) -> Unit
    ) {
        FirebaseHelper.databaseReference.child("groups").child(groupId).child("activeChallengeId").get()
            .addOnSuccessListener { snapshot ->
                val challengeId = snapshot.value as? String
                if (challengeId != null) {
                    FirebaseHelper.databaseReference.child("groupChallenges").child(challengeId).get()
                        .addOnSuccessListener { challengeSnapshot ->
                            val challenge = challengeSnapshot.getValue(GroupChallenge::class.java)
                            onSuccess(challenge)
                        }
                        .addOnFailureListener { e -> onFailure(e.message ?: "Failed") }
                } else {
                    onSuccess(null)
                }
            }
            .addOnFailureListener { e -> onFailure(e.message ?: "Failed") }
    }

    /**
     * Log squats to group challenge
     */
    fun logSquatsToChallenge(
        challengeId: String,
        userId: String,
        squatCount: Int,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val challengeRef = FirebaseHelper.databaseReference.child("groupChallenges").child(challengeId)
        
        challengeRef.get().addOnSuccessListener { snapshot ->
            try {
                val challenge = snapshot.getValue(GroupChallenge::class.java)
                if (challenge != null) {
                    val updatedParticipants = challenge.participants.toMutableMap()
                    val currentCount = updatedParticipants[userId] ?: 0
                    updatedParticipants[userId] = currentCount + squatCount
                    
                    val newTotal = challenge.participants.values.sum() + squatCount
                    val isCompleted = newTotal >= challenge.targetCount
                    
                    challengeRef.updateChildren(mapOf(
                        "participants" to updatedParticipants,
                        "currentCount" to newTotal,
                        "completed" to isCompleted,
                        "status" to if (isCompleted) "COMPLETED" else "ACTIVE"
                    )).addOnSuccessListener { onSuccess() }
                        .addOnFailureListener { e -> onFailure(e.message ?: "Failed") }
                } else {
                    onFailure("Challenge not found")
                }
            } catch (e: Exception) {
                Log.e("GroupRepository", "Failed to parse challenge: ${e.message}")
                onFailure(e.message ?: "Failed to parse challenge")
            }
        }.addOnFailureListener { e ->
            onFailure(e.message ?: "Failed to get challenge")
        }
    }

    /**
     * Award XP for completed group challenge
     */
    fun awardGroupChallengeXP(
        challengeId: String,
        groupId: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val challengeRef = FirebaseHelper.databaseReference.child("groupChallenges").child(challengeId)
        
        challengeRef.get().addOnSuccessListener { snapshot ->
            val challenge = snapshot.getValue(GroupChallenge::class.java)
            if (challenge != null && challenge.status == "COMPLETED") {
                val totalContribution = challenge.participants.values.sum()
                val xpAwarded = mutableMapOf<String, Int>()
                
                challenge.participants.forEach { (userId, squats) ->
                    val userXP = if (challenge.xpRewardType == "CONTRIBUTION_BASED") {
                        // XP proportional to contribution
                        (squats.toDouble() / totalContribution * challenge.totalXPReward).toInt()
                    } else {
                        // Equal XP for all participants
                        challenge.totalXPReward / challenge.participants.size
                    }
                    xpAwarded[userId] = userXP
                    
                    // Award XP to user
                    FirebaseHelper.databaseReference.child("users").child(userId).get()
                        .addOnSuccessListener { userSnapshot ->
                            val user = userSnapshot.getValue(com.example.fitquest.dataclass.User::class.java)
                            if (user != null) {
                                val newXP = user.userXP + userXP
                                FirebaseHelper.databaseReference.child("users").child(userId)
                                    .updateChildren(mapOf("userXP" to newXP))
                            }
                        }
                }
                
                challengeRef.child("xpAwarded").setValue(xpAwarded)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { e -> onFailure(e.message ?: "Failed") }
            }
        }
    }

    /**
     * Leave/remove user from a group
     */
    fun leaveGroup(
        groupId: String,
        userId: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val groupRef = FirebaseHelper.databaseReference.child("groups").child(groupId)
        groupRef.get().addOnSuccessListener { snapshot ->
            try {
                val group = snapshot.getValue(Group::class.java)
                if (group != null) {
                    val updatedMembers = group.members.filter { it != userId }
                    
                    // If no members left, delete the group
                    if (updatedMembers.isEmpty()) {
                        groupRef.removeValue().addOnSuccessListener {
                            FirebaseHelper.databaseReference.child("users").child(userId)
                                .child("userGroup").setValue("")
                                .addOnSuccessListener {
                                    Log.d("GroupRepository", "User $userId left group $groupId. Group deleted (no members remaining)")
                                    onSuccess()
                                }
                                .addOnFailureListener { e ->
                                    onFailure(e.message ?: "Failed to remove user from group")
                                }
                        }.addOnFailureListener { e ->
                            onFailure(e.message ?: "Failed to delete empty group")
                        }
                    } else {
                        // Update group with new members and admin
                        val newAdmin = if (group.createdBy == userId) {
                            updatedMembers.first()
                        } else {
                            group.createdBy
                        }
                        groupRef.updateChildren(mapOf(
                            "members" to updatedMembers,
                            "createdBy" to newAdmin
                        )).addOnSuccessListener {
                            FirebaseHelper.databaseReference.child("users").child(userId)
                                .child("userGroup").setValue("")
                                .addOnSuccessListener {
                                    Log.d("GroupRepository", "User $userId left group $groupId")
                                    onSuccess()
                                }
                                .addOnFailureListener { e ->
                                    onFailure(e.message ?: "Failed to remove user from group")
                                }
                        }.addOnFailureListener { e ->
                            onFailure(e.message ?: "Failed to update group")
                        }
                    }
                } else {
                    onFailure("Group not found")
                }
            } catch (e: Exception) {
                Log.e("GroupRepository", "Failed to parse group: ${e.message}")
                onFailure(e.message ?: "Failed to parse group")
            }
        }.addOnFailureListener { e ->
            onFailure(e.message ?: "Failed to get group")
        }
    }
}
