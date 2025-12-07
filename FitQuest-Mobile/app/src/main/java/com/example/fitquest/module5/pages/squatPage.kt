package com.example.fitquest.module5.pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

//Kani need pani info
object squatPage{
    val data = ExerciseGuidePage(
        id = "squat",
        title = "Squat",
        content = "The squat is a fundamental lower-body strength exercise where the trainee lowers the hips from a standing position " +
                "and returns to standing. During the descent, the hip and knee joints flex while the ankle dorsiflexes; during ascent, " +
                "the hips and knees extend and the ankle plantarflexes.\n\n" +
                "Squats are essential for building strength and size in the quadriceps, gluteus maximus, and adductor magnus, " +
                "while also developing core strength via the erector spinae and abdominal muscles. Squats can be performed " +
                "with bodyweight or with additional resistance such as a barbell, dumbbells, or kettlebells. Barbell placement " +
                "can be high-bar (upper trapezius) or low-bar (rear deltoids). Depth varies from shallow to deep, with full/deep squats " +
                "requiring the hip crease to drop below the knee for maximal range of motion. Proper form is crucial to prevent injury, " +
                "avoiding excessive forward torso lean, valgus knee position, or heel lift.",
        primaryMuscle = MuscleGroup.QUADS,//ilisi ang primary musclegroup sa unsay gi target
        secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS),//Ilisi ang secondary musclegroup, if wala gani leave blank lng
        difficulty = Difficulty.INTERMEDIATE,
        variants = listOf(
            ExerciseVariant(
                variantName = "Bodyweight Squat",
                description = "Performed without external weights. Focus on proper form, keeping torso upright, knees tracking over toes, and heels on the ground. Ideal for beginners.",
                muscleGroup = MuscleGroup.QUADS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Barbell Back Squat (High Bar)",
                description = "Performed with a barbell resting on the upper trapezius. Emphasizes quadriceps and allows for a more upright torso. Requires proper core bracing and shoulder flexibility.",
                muscleGroup = MuscleGroup.QUADS.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Barbell Back Squat (Low Bar)",
                description = "Performed with a barbell resting lower on the back across the rear deltoids. Slight forward torso lean shifts emphasis to glutes and hamstrings. Requires solid technique for safety.",
                muscleGroup = MuscleGroup.GLUTES.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Dumbbell/Kettlebell Squat",
                description = "Performed holding dumbbells at the sides or kettlebells at the chest. Provides resistance without needing a barbell. Suitable for beginners to intermediate lifters.",
                muscleGroup = MuscleGroup.QUADS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Front Squat",
                description = "Performed with a barbell held on the front shoulders. Encourages upright torso position and emphasizes quadriceps more than low-bar squats. Requires good mobility in wrists and thoracic spine.",
                muscleGroup = MuscleGroup.QUADS.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
        )
    )
}