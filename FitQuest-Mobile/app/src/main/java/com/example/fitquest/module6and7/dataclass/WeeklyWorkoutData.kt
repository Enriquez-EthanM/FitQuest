package com.example.fitquest.module6and7.dataclass

data class WeeklyWorkoutData(
    val completedDays: List<String>,
    val completedCount: Int,
    val totalVolume: Double,
    val averageVolume: Double,
    val logsThisWeek: List<WorkoutLog>
){
    companion object {
        fun empty() = WeeklyWorkoutData(
            completedDays = emptyList(),
            completedCount = 0,
            totalVolume = 0.0,
            averageVolume = 0.0,
            logsThisWeek = emptyList()
        )
    }

    fun isEmpty(): Boolean = completedDays.isEmpty() && completedCount == 0 && logsThisWeek.isEmpty()
}

