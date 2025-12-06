package com.example.fitquest.module5.Pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

//Kani need pani info
object legExtensionPage{
    val data = ExerciseGuidePage(
        id = "lunge",
        title = "Lunges",
        content = "need more content",
        primaryMuscle = MuscleGroup.CHEST,//ilisi ang primary musclegroup sa unsay gi target
        secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),//Ilisi ang secondary musclegroup, if wala gani leave blank lng
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName  = "need more content",
                description = "need more content",
                muscleGroup = MuscleGroup.CHEST.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
        )
    )
}