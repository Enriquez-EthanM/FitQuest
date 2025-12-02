package com.example.fitquest.module5.dataclass.Pages

import com.example.fitquest.module5.dataclass.*

object BenchPressPage {

    val data = ExerciseGuidePage(
        id = "bench_press",
        title = "Barbell Bench Press",
        content = "The bench press is a compound chest exercise...",
        primaryMuscle = MuscleGroup.CHEST,
        secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
        variants = listOf(
            ExerciseVariant(
                variantName  = "Incline Bench Press",
                description = "Targets upper chest...",
                muscleGroup = MuscleGroup.CHEST.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Close-Grip Bench Press",
                description = "More triceps-focused...",
                muscleGroup = MuscleGroup.TRICEPS.toString()
            )
        )
    )
}
