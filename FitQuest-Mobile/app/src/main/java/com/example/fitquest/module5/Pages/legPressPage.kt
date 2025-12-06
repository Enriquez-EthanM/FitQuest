package com.example.fitquest.module5.Pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

//kani need pani info
object legPressPage{
    val data = ExerciseGuidePage(
        id = "leg_press",
        title = "Leg Press",
        content = "",
        primaryMuscle = MuscleGroup.CHEST,
        secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName  = "Incline Bench Press",
                description = "Focuses on targetting the upper chest muscles. The execution stays the same. But the positiion of the bench is inclined at a 30-45 degree angle. " +
                        "The initial position of the weight is still above the chest with the arms fully extended, but the weight is lowered to the upper chest instead of the mid-chest.",
                muscleGroup = MuscleGroup.CHEST.toString(),
                difficulty = Difficulty.BASIC
            ),
        )
    )
}