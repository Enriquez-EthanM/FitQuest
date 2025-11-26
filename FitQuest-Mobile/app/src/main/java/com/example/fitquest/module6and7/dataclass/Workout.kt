package com.example.fitquest.module6and7.dataclass

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Workout(
    val id: String = "",
    val uid: String = "",
    val name: String = "",
    val description: String = "",
    val exercises: List<Exercise> = emptyList(),
    val days: List<String> = emptyList()//Can only be 7 days of the week.
): Parcelable

@Parcelize
data class Exercise (
    val name: String = "",
    val muscleGroup: String = "",
    val weight: Int = 0,
    val reps: Int = 0,
    val sets: Int = 0
): Parcelable