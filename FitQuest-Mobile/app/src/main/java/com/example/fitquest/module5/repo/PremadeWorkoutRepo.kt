package com.example.fitquest.module5.repo

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module5.premadeWorkouts.PremadeWorkoutsPPL

object PremadeWorkoutRepository {

    // Add more workouts here...
    private val workoutPlans = listOf(
        PremadeWorkoutsPPL.pushDayBasic,
        PremadeWorkoutsPPL.pullDayBasic,
        PremadeWorkoutsPPL.legDayBasic
        // add more later
        //classifications such as Beginners and Advanced
    )

    fun getAllPremadeWorkouts(): List<PremadeWorkout> = workoutPlans

    fun getPremadeWorkoutById(id: String): PremadeWorkout? =
        workoutPlans.find { it.workout.id == id }

}