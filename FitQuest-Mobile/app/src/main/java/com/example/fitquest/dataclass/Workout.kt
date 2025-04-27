package com.example.fitquest.dataclass

data class Workout(
    val id: String = "",
    val uid: String = "",
    val name: String = "",
    val description: String = "",
    val exercises: List<Exercise> = emptyList(),
    val days: List<String> = emptyList()//Can only be 7 days of the week.
)