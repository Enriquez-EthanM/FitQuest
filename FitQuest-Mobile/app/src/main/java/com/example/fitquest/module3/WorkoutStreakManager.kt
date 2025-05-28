package com.example.fitquest.module3

import android.content.Context
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

object WorkoutStreakManager {
    private const val PREFS_NAME = "WorkoutPrefs"
    private const val STREAK_COUNT_KEY = "streak_count"
    private const val LAST_WORKOUT_DATE_KEY = "last_workout_date"
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().reference

    fun updateStreak(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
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
            isSameDay(lastDate, today) -> prefs.getInt(STREAK_COUNT_KEY, 0) // same day, no change
            else -> 1 // missed a day
        }

        // Save locally
        prefs.edit()
            .putInt(STREAK_COUNT_KEY, newStreak)
            .putString(LAST_WORKOUT_DATE_KEY, todayStr)
            .apply()

        // ✅ Save to Firebase under correct path: users → [userId] → streakData
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.child("users").child(userId).child("streakData").setValue(
                mapOf(
                    "streakCount" to newStreak,
                    "lastCompletedDate" to todayStr
                )
            )
        }

        // Optional milestone toast
        if (newStreak == 3 || newStreak == 7 || newStreak == 14 || newStreak == 30) {
            Toast.makeText(context, "🏆 Congrats! $newStreak-day streak!", Toast.LENGTH_LONG).show()
        }

        return newStreak
    }


    // New function for explicit update + saving streakCount in another node
    fun updateStreakAndSaveToFirebase(context: Context, userId: String): Int {
        val newStreakCount = updateStreak(context)
        db.child("users").child(userId).child("streakData").child("streakCount").setValue(newStreakCount)
        return newStreakCount
    }

    fun getCurrentStreak(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(STREAK_COUNT_KEY, 0)
    }

    fun syncFromFirebase(context: Context, onComplete: (() -> Unit)? = null) {
        val userId = auth.currentUser?.uid ?: return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        db.child("users").child(userId).child("streakData").get()
            .addOnSuccessListener { snapshot ->
                val streak = snapshot.child("streakCount").getValue(Int::class.java) ?: 0
                val lastDate = snapshot.child("lastCompletedDate").getValue(String::class.java)

                if (lastDate != null) {
                    prefs.edit()
                        .putInt(STREAK_COUNT_KEY, streak)
                        .putString(LAST_WORKOUT_DATE_KEY, lastDate)
                        .apply()
                }

                onComplete?.invoke()
            }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}
