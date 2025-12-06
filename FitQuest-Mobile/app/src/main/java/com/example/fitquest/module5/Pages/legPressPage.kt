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
        content = "The leg press is a compound lower-body exercise where an individual pushes a weighted platform " +
                "or resistance away from the body using the legs. It primarily targets the quadriceps, glutes, and hamstrings. " +
                "The exercise is commonly performed on a leg press machine, which allows controlled movement and makes it a " +
                "safer alternative to free-weight squats while still allowing heavy loading.\n\n" +
                "Leg press machines are also used to evaluate overall lower-body strength, from the gluteus maximus down to the calves. " +
                "When performed correctly, especially on an incline sled machine, the exercise helps develop knee stability and " +
                "strength for heavier free-weight lifts. However, improper form—particularly locking out the knees—can cause " +
                "serious injury due to the potential backward bending of the leg under load.\n\n" +
                "There are two primary types of leg press machines: the inclined sled-type leg press, where the user pushes a weighted " +
                "sled upward on rails; and the seated cable-type leg press, commonly found in multigyms, where the user pushes a " +
                "footplate connected to a weight stack via a cable.",
        primaryMuscle = MuscleGroup.QUADS,
        secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS, MuscleGroup.CALVES),
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName  = "Incline (Sled) Leg Press",
                description = "Performed on a diagonal or vertical sled machine where the user pushes a weighted platform " +
                        "upward along rails. This is the most common type and allows heavy loading. Adjustable safety stops prevent " +
                        "the weight from descending too far.",
                muscleGroup = MuscleGroup.QUADS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Seated Cable Leg Press",
                description = "Performed on a multi-gym machine where the user sits upright and pushes a footplate connected " +
                        "to a weight stack by a cable. This version provides controlled, smooth resistance and is suitable " +
                        "for beginners or rehabilitation.",
                muscleGroup = MuscleGroup.QUADS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Single-Leg Press",
                description = "Done on either sled or cable leg press machines using one leg at a time. This helps correct " +
                        "muscle imbalances, increases unilateral strength, and improves stability.",
                muscleGroup = MuscleGroup.QUADS.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
        )
    )
}