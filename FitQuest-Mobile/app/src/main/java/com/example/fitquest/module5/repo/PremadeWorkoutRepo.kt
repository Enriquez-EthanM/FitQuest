package com.example.fitquest.module5.repo

import com.example.fitquest.module5.PremadeWorkouts.PremadeWorkouts_PPL
import com.example.fitquest.module5.dataclass.PremadeWorkout

object PremadeWorkoutRepository {

    // Add more workouts here...
    private val workoutPlans = listOf(
        PremadeWorkouts_PPL.pushDayBasic,
        PremadeWorkouts_PPL.pullDayBasic,
        PremadeWorkouts_PPL.legDayBasic
        // add more later
        //classifications such as Beginners and Advanced
    )

    fun getAllPremadeWorkouts(): List<PremadeWorkout> = workoutPlans

    fun getPremadeWorkoutById(id: String): PremadeWorkout? =
        workoutPlans.find { it.workout.id == id }

}