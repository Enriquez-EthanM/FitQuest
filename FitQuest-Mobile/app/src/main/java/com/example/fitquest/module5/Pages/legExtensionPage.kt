package com.example.fitquest.module5.Pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

//Kani need pani info
object legExtensionPage{
    val data = ExerciseGuidePage(
        id = "leg_extension",
        title = "Leg Extension",
        content = "The leg extension is a resistance machine exercise that isolates and strengthens the quadriceps " +
                "muscles located on the front of the thigh. This exercise is performed on a leg extension machine, " +
                "where the user extends their legs against resistance by straightening the knees. It is primarily used " +
                "to build quadriceps strength, improve knee stability, and develop muscle definition.\n\n" +
                "Leg extensions are an isolation movement, meaning they target only one specific muscle group—the quadriceps—" +
                "with minimal assistance from other muscles. Proper seat and pad adjustment ensures correct knee alignment, " +
                "which is important for safety and maximizing muscle engagement.",
        primaryMuscle = MuscleGroup.QUADS,//ilisi ang primary musclegroup sa unsay gi target
        secondaryMuscles = listOf(),//Ilisi ang secondary musclegroup, if wala gani leave blank lng
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName  = "Machine Leg Extension",
                description = "Performed on a leg extension machine while seated. Extend the legs by straightening the knees " +
                        "and lift the weighted pad until the legs are nearly straight. Slowly lower back down under control. " +
                        "This variation isolates the quadriceps and is commonly used for strengthening, hypertrophy, and rehabilitation.",
                muscleGroup = MuscleGroup.QUADS.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
        )
    )
}