package com.example.fitquest.module5.Pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

//Kani need pani info
object calfRaisePage{
    val data = ExerciseGuidePage(
        id = "calf_raise",
        title = "Calf Raise",
        content = "Calf raises are isolation exercises that target the calf muscles, primarily the gastrocnemius and soleus. " +
                "They are performed by lifting your heels off the ground through plantarflexion. " +
                "Calf raises help improve lower-leg strength, stability, and explosiveness. " +
                "They can be done using bodyweight, dumbbells, barbells, or machines.",
        primaryMuscle = MuscleGroup.CALVES,//ilisi ang primary musclegroup sa unsay gi target
        secondaryMuscles = listOf(),//Ilisi ang secondary musclegroup, if wala gani leave blank lng
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName = "Standing Calf Raise",
                description = "Performed by rising onto the toes while standing. " +
                        "This variation primarily targets the gastrocnemius muscle. " +
                        "Can be done using bodyweight, dumbbells, barbells, or a standing calf raise machine.",
                muscleGroup = MuscleGroup.CALVES.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
            ExerciseVariant(
                variantName = "Seated Calf Raise",
                description = "Performed by sitting with a weight on your knees and lifting your heels. " +
                        "This variation emphasizes the soleus muscle due to the bent-knee position. " +
                        "Commonly done using a seated calf raise machine or barbell.",
                muscleGroup = MuscleGroup.CALVES.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
        )
    )
}