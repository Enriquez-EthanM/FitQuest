package com.example.fitquest.module3

import com.example.fitquest.FirebaseHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import java.util.*
import kotlin.math.floor

class XPManager {

    companion object {
        private const val MAX_XP_PER_LEVEL = 100
        private const val MAX_LEVEL = 20
        private const val BASE_XP_REWARD = 10
        private const val WEEKLY_BONUS_XP = 50

        // Level titles mapping
        private val levelTitles = mapOf(
            1 to "Gym Rookie",
            2 to "Warm-Up Warrior",
            3 to "Form Finder",
            4 to "Effort Explorer",
            5 to "Consistency Cadet",
            6 to "Momentum Mover",
            7 to "Strength Seeker",
            8 to "Repetition Ranger",
            9 to "Fitness Challenger",
            10 to "Iron Apprentice",
            11 to "Sweat Specialist",
            12 to "Power Practitioner",
            13 to "Endurance Expert",
            14 to "Tempo Technician",
            15 to "Iron Vanguard",
            16 to "Peak Performer",
            17 to "Muscle Master",
            18 to "Titan of Training",
            19 to "Alpha Athlete",
            20 to "Gym Legend"
        )

        fun getTitleByLevel(level: Int): String {
            return levelTitles[level] ?: "Gym Rookie"
        }

        fun getStreakMultiplier(streak: Int): Double {
            return when {
                streak in 1..5 -> 1.0
                streak in 6..10 -> 1.1
                streak in 11..15 -> 1.2
                streak in 16..20 -> 1.35
                streak in 21..30 -> 1.5
                else -> 1.75
            }
        }

        fun hasCompletedWeeklyChallengeThisWeek(lastWeeklyChallengeDate: Long): Boolean {
            if (lastWeeklyChallengeDate == 0L) return false
            
            val lastCompletionDate = Calendar.getInstance().apply {
                timeInMillis = lastWeeklyChallengeDate
            }
            
            val currentDate = Calendar.getInstance()
            
            // Check if both dates are in the same week
            val lastWeek = lastCompletionDate.get(Calendar.WEEK_OF_YEAR)
            val currentWeek = currentDate.get(Calendar.WEEK_OF_YEAR)
            val lastYear = lastCompletionDate.get(Calendar.YEAR)
            val currentYear = currentDate.get(Calendar.YEAR)
            
            return lastWeek == currentWeek && lastYear == currentYear
        }

        fun hasCompletedWeeklyChallengeThisWeek(userId: String, callback: (Boolean) -> Unit) {
            val userRef = FirebaseHelper.databaseReference.child("users").child(userId)
            userRef.child("lastWeeklyChallengeDate").get()
                .addOnSuccessListener { snapshot ->
                    val lastWeeklyChallengeDate = snapshot.value as? Long ?: 0L
                    callback(hasCompletedWeeklyChallengeThisWeek(lastWeeklyChallengeDate))
                }
                .addOnFailureListener {
                    callback(false)
                }
        }

        fun awardXPForSquatWorkout(
            userId: String,
            userStreak: Int,
            currentLevel: Int,
            currentXP: Int,
            lastWeeklyChallengeDate: Long,
            onXPAwarded: (Int, Boolean) -> Unit = { _, _ -> }
        ): Pair<Int, Boolean> {
            try {
                android.util.Log.d("XPManager", "=== Starting XP Award ===")
                android.util.Log.d("XPManager", "User: $userId, Streak: $userStreak, CurrentLevel: $currentLevel, CurrentXP: $currentXP")
                
                val streakMultiplier = getStreakMultiplier(userStreak)
                var finalXP = (BASE_XP_REWARD * streakMultiplier).toInt()
                var weeklyBonusAwarded = false

                // Check if weekly challenge bonus should be awarded
                if (!hasCompletedWeeklyChallengeThisWeek(lastWeeklyChallengeDate)) {
                    finalXP += WEEKLY_BONUS_XP
                    weeklyBonusAwarded = true
                }
                
                android.util.Log.d("XPManager", "Base XP: $BASE_XP_REWARD, Multiplier: $streakMultiplier, Final XP: $finalXP, Weekly Bonus: $weeklyBonusAwarded")

                // Update user XP in Firebase Realtime Database
                val userRef = FirebaseHelper.databaseReference.child("users").child(userId)
                var newXP = currentXP + finalXP
                var newLevel = currentLevel
                var newTitle = getTitleByLevel(currentLevel)

                // Handle level up
                while (newXP >= MAX_XP_PER_LEVEL && newLevel < MAX_LEVEL) {
                    newXP -= MAX_XP_PER_LEVEL
                    newLevel++
                    newTitle = getTitleByLevel(newLevel)
                }

                // Cap at max level
                if (newLevel > MAX_LEVEL) {
                    newLevel = MAX_LEVEL
                    newXP = 0
                }

                // Update Firebase using a single transaction
                android.util.Log.d("XPManager", "Computing XP Update: finalXP=$finalXP, currentXP=$currentXP, newXP=$newXP, currentLevel=$currentLevel, newLevel=$newLevel, newTitle=$newTitle")
                val updates = mutableMapOf<String, Any>(
                    "userXP" to newXP,
                    "userLevel" to newLevel,
                    "userTitle" to newTitle,
                    "totalXPEarned" to (currentXP + finalXP).toLong()
                )

                if (weeklyBonusAwarded) {
                    updates["lastWeeklyChallengeDate"] = System.currentTimeMillis()
                }

                userRef.updateChildren(updates)
                    .addOnSuccessListener {
                        android.util.Log.d("XPManager", "=== XP Award SUCCESS ===")
                        android.util.Log.d("XPManager", "Firebase Updated: userXP=$newXP, userLevel=$newLevel, userTitle=$newTitle")
                        android.util.Log.d("XPManager", "XP Awarded: $finalXP (Weekly Bonus: $weeklyBonusAwarded)")
                        onXPAwarded(finalXP, weeklyBonusAwarded)
                    }
                    .addOnFailureListener { e ->
                        android.util.Log.e("XPManager", "=== XP Award FAILED ===")
                        android.util.Log.e("XPManager", "Error awarding XP: ${e.message}", e)
                    }

                return Pair(finalXP, weeklyBonusAwarded)
            } catch (e: Exception) {
                android.util.Log.e("XPManager", "Exception in awardXP: ${e.message}", e)
                return Pair(0, false)
            }
        }

        fun awardXPForWeeklyChallenge(
            userId: String,
            userStreak: Int,
            currentLevel: Int,
            currentXP: Int,
            squatCount: Int = 0,
            totalXPReward: Int = 100,
            onXPAwarded: () -> Unit = {}
        ) {
            try {
                android.util.Log.d("XPManager", "=== Starting Weekly Challenge XP Award ===")
                android.util.Log.d("XPManager", "User: $userId, Streak: $userStreak, SquatCount: $squatCount")
                
                val streakMultiplier = getStreakMultiplier(userStreak)
                val baseXPPerSquat = 5
                val calculatedXP = if (squatCount > 0) {
                    (squatCount * baseXPPerSquat) + (squatCount * baseXPPerSquat * (streakMultiplier - 1.0)).toInt()
                } else {
                    totalXPReward
                }
                val finalXP = calculatedXP

                // Update user XP in Firebase Realtime Database
                val userRef = FirebaseHelper.databaseReference.child("users").child(userId)
                var newXP = currentXP + finalXP
                var newLevel = currentLevel
                var newTitle = getTitleByLevel(currentLevel)

                // Handle level up
                while (newXP >= MAX_XP_PER_LEVEL && newLevel < MAX_LEVEL) {
                    newXP -= MAX_XP_PER_LEVEL
                    newLevel++
                    newTitle = getTitleByLevel(newLevel)
                }

                // Cap at max level
                if (newLevel > MAX_LEVEL) {
                    newLevel = MAX_LEVEL
                    newXP = 0
                }

                val updates = mutableMapOf<String, Any>(
                    "userXP" to newXP,
                    "userLevel" to newLevel,
                    "userTitle" to newTitle,
                    "totalXPEarned" to ((currentXP + finalXP).toLong()),
                    "lastWeeklyChallengeDate" to System.currentTimeMillis(),
                    "lastWeeklyChallengeSquats" to squatCount
                )

                userRef.updateChildren(updates)
                    .addOnSuccessListener {
                        android.util.Log.d("XPManager", "=== Weekly Challenge XP Award SUCCESS ===")
                        android.util.Log.d("XPManager", "Firebase Updated: userXP=$newXP, userLevel=$newLevel, userTitle=$newTitle")
                        android.util.Log.d("XPManager", "XP Awarded: $finalXP")
                        onXPAwarded()
                    }
                    .addOnFailureListener { e ->
                        android.util.Log.e("XPManager", "=== Weekly Challenge XP Award FAILED ===")
                        android.util.Log.e("XPManager", "Error awarding weekly challenge XP: ${e.message}", e)
                    }
            } catch (e: Exception) {
                android.util.Log.e("XPManager", "Exception in awardXPForWeeklyChallenge: ${e.message}", e)
            }
        }

        fun awardQuizXP(
            userId: String,
            xpAmount: Int,
            currentLevel: Int,
            currentXP: Int
        ) {
            try {
                android.util.Log.d("XPManager", "=== Starting Quiz XP Award ===")
                android.util.Log.d("XPManager", "User: $userId, XP Amount: $xpAmount")

                val userRef = FirebaseHelper.databaseReference.child("users").child(userId)
                var newXP = currentXP + xpAmount
                var newLevel = currentLevel
                var newTitle = getTitleByLevel(currentLevel)

                // Handle level up
                while (newXP >= MAX_XP_PER_LEVEL && newLevel < MAX_LEVEL) {
                    newXP -= MAX_XP_PER_LEVEL
                    newLevel++
                    newTitle = getTitleByLevel(newLevel)
                }

                // Cap at max level
                if (newLevel > MAX_LEVEL) {
                    newLevel = MAX_LEVEL
                    newXP = 0
                }

                val updates = mutableMapOf<String, Any>(
                    "userXP" to newXP,
                    "userLevel" to newLevel,
                    "userTitle" to newTitle,
                    "totalXPEarned" to ((currentXP + xpAmount).toLong())
                )

                userRef.updateChildren(updates)
                    .addOnSuccessListener {
                        android.util.Log.d("XPManager", "=== Quiz XP Award SUCCESS ===")
                        android.util.Log.d("XPManager", "Firebase Updated: userXP=$newXP, userLevel=$newLevel")
                        android.util.Log.d("XPManager", "XP Awarded: $xpAmount")
                    }
                    .addOnFailureListener { e ->
                        android.util.Log.e("XPManager", "=== Quiz XP Award FAILED ===")
                        android.util.Log.e("XPManager", "Error awarding quiz XP: ${e.message}", e)
                    }
            } catch (e: Exception) {
                android.util.Log.e("XPManager", "Exception in awardQuizXP: ${e.message}", e)
            }
        }
    }
}
