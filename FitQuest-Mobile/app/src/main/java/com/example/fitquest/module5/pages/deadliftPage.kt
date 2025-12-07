package com.example.fitquest.module5.pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

object deadliftPage {
    val data = ExerciseGuidePage(
        id = "deadlift",
        title = "Deadlift",
        content =
        "The Deadlift is a fundamental compound lifting exercise that targets multiple major muscle groups and develops total-body strength. " +
                "It involves lifting a weighted barbell from the ground to a standing position using proper hip hinge mechanics. " +
                "The deadlift emphasizes powerful hip extension, making it one of the most effective exercises for building strength in the posterior chain.\n\n" +

                "This movement primarily targets the glutes, hamstrings, and lower back, while also engaging the upper back, forearms, and core for stabilization. " +
                "To perform the deadlift, the lifter stands with their feet shoulder-width apart, grips the bar just outside the legs, maintains a neutral spine, " +
                "and drives through the legs and hips to lift the bar smoothly to a standing lockout. Proper form involves keeping the bar close to the body, " +
                "engaging the core, and avoiding excessive rounding of the back.\n\n" +

                "Deadlifts can be performed with various equipment such as barbells, trap bars, dumbbells, and specialty bars. " +
                "Each variation offers unique benefits, such as reducing lower-back strain or emphasizing different parts of the posterior chain.",
        primaryMuscle = MuscleGroup.GLUTES,
        secondaryMuscles = listOf(
            MuscleGroup.HAMSTRINGS,
            MuscleGroup.BACK,
            MuscleGroup.CORE,
            MuscleGroup.FOREARMS
        ),
        difficulty = Difficulty.INTERMEDIATE,
        variants = listOf(
            ExerciseVariant(
                variantName = "Conventional Deadlift",
                description =
                "The standard version of the deadlift where the feet are hip- to shoulder-width apart and hands grip the bar outside the legs. " +
                        "This variation focuses on balanced posterior chain development, with strong engagement in the glutes, hamstrings, and lower back.",
                muscleGroup = MuscleGroup.GLUTES.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Sumo Deadlift",
                description =
                "Performed with a wide stance and hands gripping the bar inside the legs. " +
                        "This variation reduces the range of motion and places greater emphasis on the hips, inner thighs, and glutes while reducing stress on the lower back.",
                muscleGroup = MuscleGroup.GLUTES.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Romanian Deadlift (RDL)",
                description =
                "A hip-hinge variation performed by lowering the bar while keeping the legs slightly bent and the hips pushed back. " +
                        "This variation strongly targets the hamstrings and glutes and is excellent for developing posterior chain flexibility and strength.",
                muscleGroup = MuscleGroup.HAMSTRINGS.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Trap Bar Deadlift",
                description =
                "Performed using a hexagonal trap bar, allowing a neutral grip and a more upright torso. " +
                        "This variation reduces lower-back stress and is ideal for beginners or those focusing on safer lower-body strength development.",
                muscleGroup = MuscleGroup.GLUTES.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Stiff-Leg Deadlift",
                description =
                "Performed with minimal knee bend and a deep hip hinge to increase hamstring stretch. " +
                        "This variation places a strong emphasis on hamstrings and lower-back development.",
                muscleGroup = MuscleGroup.HAMSTRINGS.toString(),
                difficulty = Difficulty.INTERMEDIATE
            )
        )
    )
}
