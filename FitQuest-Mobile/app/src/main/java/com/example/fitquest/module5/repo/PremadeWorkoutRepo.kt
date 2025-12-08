package com.example.fitquest.module5.repo

import com.example.fitquest.module5.dataclass.PremadeWorkout
import com.example.fitquest.module5.premadeWorkouts.PremadeWorkoutsAdvanced
import com.example.fitquest.module5.premadeWorkouts.PremadeWorkoutsBasic
import com.example.fitquest.module5.premadeWorkouts.PremadeWorkoutsFullBody
import com.example.fitquest.module5.premadeWorkouts.PremadeWorkoutsIntermediate
import com.example.fitquest.module5.premadeWorkouts.PremadeWorkoutsLower
import com.example.fitquest.module5.premadeWorkouts.PremadeWorkoutsPPL
import com.example.fitquest.module5.premadeWorkouts.PremadeWorkoutsUpper

object PremadeWorkoutRepository {

    // Add more workouts here...
    private val workoutPlans = listOf(
        PremadeWorkoutsPPL.pushDayBasic,
        PremadeWorkoutsPPL.pullDayBasic,
        PremadeWorkoutsPPL.legDayBasic,
        PremadeWorkoutsFullBody.fullbodyBasic,
        PremadeWorkoutsFullBody.fullbodyIntermediate,
        PremadeWorkoutsFullBody.fullbodyAdvanced,
        PremadeWorkoutsLower.lowerBasic,
        PremadeWorkoutsLower.lowerIntermediate,
        PremadeWorkoutsLower.lowerAdvanced,
        PremadeWorkoutsUpper.upperBasic,
        PremadeWorkoutsUpper.upperIntermediate,
        PremadeWorkoutsUpper.upperAdvanced,
        PremadeWorkoutsAdvanced.legDayAdvanced,
        PremadeWorkoutsAdvanced.pushDayAdvanced,
        PremadeWorkoutsAdvanced.pullDayAdvanced,
        PremadeWorkoutsIntermediate.pullDayIntermediate,
        PremadeWorkoutsIntermediate.pushDayIntermediate,
        PremadeWorkoutsIntermediate.legDayIntermediate,
        PremadeWorkoutsBasic.pushDayBasic,
        PremadeWorkoutsBasic.pullDayBasic,
        PremadeWorkoutsBasic.legDayBasic

    )

    fun getAllPremadeWorkouts(): List<PremadeWorkout> = workoutPlans

    fun getPremadeWorkoutById(id: String): PremadeWorkout? =
        workoutPlans.find { it.workout.id == id }

}