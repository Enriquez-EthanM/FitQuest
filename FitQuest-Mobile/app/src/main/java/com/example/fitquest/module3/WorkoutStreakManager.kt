package com.example.fitquest.module3

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

data class StreakData(
    val workoutStreak: Int = 0,
    val goalProgressStreak: Int = 0,
    val achievementStreak: Int = 0,
    val lastWorkoutDate: String? = null,
    val lastGoalProgressDate: String? = null,
    val lastAchievementDate: String? = null
)

data class StreakCalendarDay(
    val date: String,
    val hasWorkout: Boolean = false,
    val hasGoalProgress: Boolean = false,
    val hasAchievement: Boolean = false
)

object WorkoutStreakManager {
    private const val PREFS_NAME = "WorkoutPrefs"
    private const val STREAK_COUNT_KEY = "streak_count"
    private const val LAST_WORKOUT_DATE_KEY = "last_workout_date"
    private const val GOAL_PROGRESS_STREAK_KEY = "goal_progress_streak"
    private const val LAST_GOAL_PROGRESS_DATE_KEY = "last_goal_progress_date"
    private const val ACHIEVEMENT_STREAK_KEY = "achievement_streak"
    private const val LAST_ACHIEVEMENT_DATE_KEY = "last_achievement_date"
    
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().reference

    private val milestoneBadges = listOf(2, 3, 7, 14, 30, 60, 90, 180, 365)

    fun updateStreak(context: Context): Int {
        val userId = auth.currentUser?.uid ?: return 0
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)

        val today = Calendar.getInstance()
        val todayStr = formatter.format(today.time)

        val lastDateStr = prefs.getString(LAST_WORKOUT_DATE_KEY, null)
        val lastDate = lastDateStr?.let {
            val cal = Calendar.getInstance()
            cal.time = formatter.parse(it) ?: return@let null
            cal
        }

        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        val newStreak = when {
            lastDate == null -> 1
            isSameDay(lastDate, yesterday) -> prefs.getInt(STREAK_COUNT_KEY, 0) + 1
            isSameDay(lastDate, today) -> prefs.getInt(STREAK_COUNT_KEY, 0)
            else -> 1
        }

        // Save locally (per-user)
        prefs.edit()
            .putInt(STREAK_COUNT_KEY, newStreak)
            .putString(LAST_WORKOUT_DATE_KEY, todayStr)
            .apply()

        // Save to Firebase
        val userRef = db.child("users").child(userId).child("streakData")
        userRef.setValue(
            mapOf(
                "streakCount" to newStreak,
                "lastCompletedDate" to todayStr
            )
        )

        // Award badge if milestone
        if (newStreak in milestoneBadges) {
            val badgeName = "${newStreak}-day"
            val badgeRef = userRef.child("badges").child(badgeName)

            badgeRef.get().addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    badgeRef.setValue(true)
                }
            }
        }

        return newStreak
    }


    // Explicit update with badge saving and userId passed
    fun updateStreakAndSaveToFirebase(context: Context, userId: String): Int {
        val newStreakCount = updateStreak(context)
        db.child("users").child(userId).child("streakData").child("streakCount").setValue(newStreakCount)
        return newStreakCount
    }

    fun getCurrentStreak(context: Context): Int {
        val userId = auth.currentUser?.uid ?: return 0
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)
        return prefs.getInt(STREAK_COUNT_KEY, 0)
    }


    fun syncFromFirebase(context: Context, onComplete: (() -> Unit)? = null) {
        val userId = auth.currentUser?.uid ?: return
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)

        db.child("users").child(userId).child("streakData").get()
            .addOnSuccessListener { snapshot ->
                val workoutStreak = snapshot.child("workoutStreak").getValue(Int::class.java) ?: 0
                val goalProgressStreak = snapshot.child("goalProgressStreak").getValue(Int::class.java) ?: 0
                val achievementStreak = snapshot.child("achievementStreak").getValue(Int::class.java) ?: 0
                val lastDate = snapshot.child("lastCompletedDate").getValue(String::class.java)

                prefs.edit()
                    .putInt(STREAK_COUNT_KEY, workoutStreak)
                    .putInt(GOAL_PROGRESS_STREAK_KEY, goalProgressStreak)
                    .putInt(ACHIEVEMENT_STREAK_KEY, achievementStreak)
                    .putString(LAST_WORKOUT_DATE_KEY, lastDate ?: "")
                    .apply()

                onComplete?.invoke()
            }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun getEarnedBadgesFromFirebase(userId: String, onResult: (List<Int>) -> Unit) {
        val badgeRef = FirebaseDatabase.getInstance().reference
            .child("users").child(userId).child("streakData").child("badges")

        badgeRef.get().addOnSuccessListener { snapshot ->
            val badges = mutableListOf<Int>()
            for (badge in snapshot.children) {
                val name = badge.key // e.g., "7-day"
                val day = name?.removeSuffix("-day")?.toIntOrNull()
                if (day != null) {
                    badges.add(day)
                }
            }
            onResult(badges.sorted())
        }.addOnFailureListener {
            onResult(emptyList()) // fallback if error
        }
    }

    // Goal Progress Streak Management
    fun updateGoalProgressStreak(context: Context): Int {
        val userId = auth.currentUser?.uid ?: return 0
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)

        val today = Calendar.getInstance()
        val todayStr = formatter.format(today.time)

        val lastDateStr = prefs.getString(LAST_GOAL_PROGRESS_DATE_KEY, null)
        val lastDate = lastDateStr?.let {
            val cal = Calendar.getInstance()
            cal.time = formatter.parse(it) ?: return@let null
            cal
        }

        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        val newStreak = when {
            lastDate == null -> 1
            isSameDay(lastDate, yesterday) -> prefs.getInt(GOAL_PROGRESS_STREAK_KEY, 0) + 1
            isSameDay(lastDate, today) -> prefs.getInt(GOAL_PROGRESS_STREAK_KEY, 0)
            else -> 1
        }

        prefs.edit()
            .putInt(GOAL_PROGRESS_STREAK_KEY, newStreak)
            .putString(LAST_GOAL_PROGRESS_DATE_KEY, todayStr)
            .apply()

        // Save to Firebase
        val userRef = db.child("users").child(userId).child("streakData")
        userRef.child("goalProgressStreak").setValue(newStreak)
        userRef.child("lastGoalProgressDate").setValue(todayStr)

        // Award badges
        if (newStreak in milestoneBadges) {
            val badgeName = "goal-progress-${newStreak}-day"
            userRef.child("badges").child(badgeName).setValue(true)
        }

        return newStreak
    }

    fun getGoalProgressStreak(context: Context): Int {
        val userId = auth.currentUser?.uid ?: return 0
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)
        return prefs.getInt(GOAL_PROGRESS_STREAK_KEY, 0)
    }

    // Achievement Streak Management
    fun updateAchievementStreak(context: Context): Int {
        val userId = auth.currentUser?.uid ?: return 0
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)

        val today = Calendar.getInstance()
        val todayStr = formatter.format(today.time)

        val lastDateStr = prefs.getString(LAST_ACHIEVEMENT_DATE_KEY, null)
        val lastDate = lastDateStr?.let {
            val cal = Calendar.getInstance()
            cal.time = formatter.parse(it) ?: return@let null
            cal
        }

        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        val newStreak = when {
            lastDate == null -> 1
            isSameDay(lastDate, yesterday) -> prefs.getInt(ACHIEVEMENT_STREAK_KEY, 0) + 1
            isSameDay(lastDate, today) -> prefs.getInt(ACHIEVEMENT_STREAK_KEY, 0)
            else -> 1
        }

        prefs.edit()
            .putInt(ACHIEVEMENT_STREAK_KEY, newStreak)
            .putString(LAST_ACHIEVEMENT_DATE_KEY, todayStr)
            .apply()

        // Save to Firebase
        val userRef = db.child("users").child(userId).child("streakData")
        userRef.child("achievementStreak").setValue(newStreak)
        userRef.child("lastAchievementDate").setValue(todayStr)

        // Award badges
        if (newStreak in milestoneBadges) {
            val badgeName = "achievement-${newStreak}-day"
            userRef.child("badges").child(badgeName).setValue(true)
        }

        return newStreak
    }

    fun getAchievementStreak(context: Context): Int {
        val userId = auth.currentUser?.uid ?: return 0
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)
        return prefs.getInt(ACHIEVEMENT_STREAK_KEY, 0)
    }

    // Get all streaks combined
    fun getAllStreaks(context: Context): StreakData {
        return StreakData(
            workoutStreak = getCurrentStreak(context),
            goalProgressStreak = getGoalProgressStreak(context),
            achievementStreak = getAchievementStreak(context),
            lastWorkoutDate = getLastWorkoutDate(context),
            lastGoalProgressDate = getLastGoalProgressDate(context),
            lastAchievementDate = getLastAchievementDate(context)
        )
    }

    private fun getLastWorkoutDate(context: Context): String? {
        val userId = auth.currentUser?.uid ?: return null
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)
        return prefs.getString(LAST_WORKOUT_DATE_KEY, null)
    }

    private fun getLastGoalProgressDate(context: Context): String? {
        val userId = auth.currentUser?.uid ?: return null
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)
        return prefs.getString(LAST_GOAL_PROGRESS_DATE_KEY, null)
    }

    private fun getLastAchievementDate(context: Context): String? {
        val userId = auth.currentUser?.uid ?: return null
        val prefs = context.getSharedPreferences("${PREFS_NAME}_$userId", Context.MODE_PRIVATE)
        return prefs.getString(LAST_ACHIEVEMENT_DATE_KEY, null)
    }

    // Get calendar data for last 30 days
    fun getCalendarData(context: Context, userId: String, onResult: (List<StreakCalendarDay>) -> Unit) {
        val calendar = Calendar.getInstance()
        val days = mutableListOf<StreakCalendarDay>()
        
        // Get last 30 days
        for (i in 29 downTo 0) {
            val date = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
            }
            val dateStr = formatter.format(date.time)
            days.add(StreakCalendarDay(dateStr))
        }

        // Fetch workout history from Firebase
        db.child("users").child(userId).child("streakData").child("calendar")
            .get().addOnSuccessListener { snapshot ->
                val updatedDays = days.map { day ->
                    val dayData = snapshot.child(day.date)
                    day.copy(
                        hasWorkout = dayData.child("workout").getValue(Boolean::class.java) ?: false,
                        hasGoalProgress = dayData.child("goalProgress").getValue(Boolean::class.java) ?: false,
                        hasAchievement = dayData.child("achievement").getValue(Boolean::class.java) ?: false
                    )
                }
                onResult(updatedDays)
            }.addOnFailureListener {
                onResult(days) // Return empty calendar on error
            }
    }

    // Mark calendar activity
    fun markCalendarActivity(
        userId: String,
        date: String = formatter.format(Date()),
        hasWorkout: Boolean = false,
        hasGoalProgress: Boolean = false,
        hasAchievement: Boolean = false
    ) {
        val calendarRef = db.child("users").child(userId).child("streakData").child("calendar").child(date)
        
        if (hasWorkout) calendarRef.child("workout").setValue(true)
        if (hasGoalProgress) calendarRef.child("goalProgress").setValue(true)
        if (hasAchievement) calendarRef.child("achievement").setValue(true)
    }


}