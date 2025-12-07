package com.example.fitquest.module5.pages

import com.example.fitquest.module5.dataclass.*

object bicepCurlPage {
    val data = ExerciseGuidePage(
        id = "bicep_curl",
        title = "Bicep Curl",
        content =
        "The Bicep Curl is a classic isolation exercise designed to strengthen and build the biceps brachii, the primary muscle responsible for elbow flexion. " +
                "This exercise involves lifting weight by bending the elbow while keeping the upper arm stable, allowing the lifter to focus purely on bicep contraction. " +
                "It is one of the most popular arm exercises due to its simplicity, effectiveness, and versatility.\n\n" +

                "The movement primarily targets the biceps while also engaging the forearms as secondary stabilizers. " +
                "To perform a standard bicep curl, the lifter stands tall with their elbows close to their torso, holds the weight with an underhand (supinated) grip, " +
                "and curls the weight upward by flexing the elbow until the biceps are fully contracted. The weight is then lowered under control to maintain tension and proper form.\n\n" +

                "Bicep curls can be executed using dumbbells, barbells, cables, or resistance bands, with each variation offering unique challenges. " +
                "Maintaining proper posture, stable elbows, and a controlled range of motion ensures maximum muscle engagement and minimizes risk of injury.",
        primaryMuscle = MuscleGroup.BICEPS,
        secondaryMuscles = listOf(
            MuscleGroup.FOREARMS
        ),
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName = "Dumbbell Bicep Curl",
                description =
                "Performed using dumbbells, allowing each arm to work independently for balanced muscle development. " +
                        "This variation offers a natural range of motion and helps correct strength imbalances between arms.",
                muscleGroup = MuscleGroup.BICEPS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Barbell Bicep Curl",
                description =
                "Performed using a barbell with both hands gripping the bar shoulder-width apart. " +
                        "This variation allows for heavier loading and strong overall bicep development but requires stable wrists and controlled form.",
                muscleGroup = MuscleGroup.BICEPS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Hammer Curl",
                description =
                "Executed with a neutral (thumbs-up) grip, focusing more on the brachialis and brachioradialis. " +
                        "This variation increases forearm engagement and contributes to thicker, more well-rounded arm development.",
                muscleGroup = MuscleGroup.BICEPS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Incline Dumbbell Curl",
                description =
                "Performed while lying back on an incline bench, allowing a deeper stretch at the bottom of the movement. " +
                        "This variation emphasizes the long head of the biceps and enhances peak contraction.",
                muscleGroup = MuscleGroup.BICEPS.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Cable Curl",
                description =
                "Done using a cable machine for constant tension throughout the entire range of motion. " +
                        "This variation is excellent for controlled hypertrophy and increases time under tension.",
                muscleGroup = MuscleGroup.BICEPS.toString(),
                difficulty = Difficulty.BASIC
            )
        )
    )
}

