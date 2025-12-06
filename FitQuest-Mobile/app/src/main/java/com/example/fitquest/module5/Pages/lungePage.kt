package com.example.fitquest.module5.Pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

//Kani need pani info
object lungePage{
    val data = ExerciseGuidePage(
        id = "lunge",
        title = "Lunges",
        content = "The lunge is a lower-body exercise where one leg steps forward (or backward) with the knee bent " +
                "and foot flat on the ground while the other leg is positioned behind. Lunges strengthen, sculpt, " +
                "and build the quadriceps, gluteus maximus, and hamstrings. The long lunge emphasizes glute activation, " +
                "while a shorter step emphasizes the quadriceps. It is a simple but highly effective movement suitable for beginners and advanced athletes alike.\n\n" +
                "Lunges can be performed using bodyweight alone or with additional resistance such as dumbbells, kettlebells, or a barbell on the shoulders. " +
                "Plyometric variations (split squat jumps) add an explosive component, improving power and agility. Care must be taken with forward lunges under heavy resistance to avoid shear stress on the rear knee.",
        primaryMuscle = MuscleGroup.QUADS,//ilisi ang primary musclegroup sa unsay gi target
        secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS),//Ilisi ang secondary musclegroup, if wala gani leave blank lng
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName  = "Bodyweight Lunge",
                description = "Performed using only the body's weight. Step forward into a lunge, lower the back knee toward the ground, " +
                        "then return to the starting position. Focuses on proper form and balance.",
                muscleGroup = MuscleGroup.QUADS.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
            ExerciseVariant(
                variantName  = "Barbell Lunge",
                description = "Performed with a barbell on the shoulders, stepping forward or backward into a lunge. " +
                        "Allows for heavier resistance while maintaining upright torso. Emphasizes lower-body strength and stability.",
                muscleGroup = MuscleGroup.QUADS.toString(),//e accurater pd
                difficulty = Difficulty.INTERMEDIATE//og kani sad
            ),
            ExerciseVariant(
                variantName  = "Plyometric Lunge",
                description = "Performed explosively by jumping and switching legs in mid-air between lunge positions. " +
                        "Enhances power, agility, and cardiovascular endurance. Requires strong control and experience with bodyweight lunges.",
                muscleGroup = MuscleGroup.QUADS.toString(),//e accurater pd
                difficulty = Difficulty.ADVANCED//og kani sad
            ),
        )
    )
}