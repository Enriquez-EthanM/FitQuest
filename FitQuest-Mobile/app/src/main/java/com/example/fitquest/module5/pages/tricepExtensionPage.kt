package com.example.fitquest.module5.pages

import com.example.fitquest.module5.dataclass.*

object tricepExtensionPage {
    val data = ExerciseGuidePage(
        id = "tricep_extension",
        title = "Tricep Extension",
        content =
        "The Tricep Extension is an isolation exercise that targets the triceps brachii, the muscle responsible for extending the elbow joint. " +
                "This exercise involves straightening the arm against resistance, making it one of the most effective movements for building tricep size, strength, and definition. " +
                "It is commonly performed with dumbbells, cables, or barbells, allowing lifters to choose the variation that best suits their comfort and training goals.\n\n" +

                "The movement primarily activates all three heads of the triceps—the long head, lateral head, and medial head—while the shoulders and core assist with stabilization. " +
                "To perform a standard tricep extension, the lifter bends at the elbow while keeping the upper arm fixed, then extends the elbow fully to contract the triceps. " +
                "Maintaining controlled form and avoiding unnecessary shoulder movement ensures maximum tricep engagement.\n\n" +

                "Tricep extensions can be done overhead, lying down, or using cables, each providing different angles of tension. " +
                "Proper technique emphasizes stable elbows, a smooth range of motion, and avoiding excessive arching or swinging for safety and optimal muscle activation.",
        primaryMuscle = MuscleGroup.TRICEPS,
        secondaryMuscles = listOf(
            MuscleGroup.SHOULDERS,
            MuscleGroup.CORE
        ),
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName = "Overhead Dumbbell Extension",
                description =
                "Performed by lifting a dumbbell overhead and lowering it behind the head by bending the elbows. " +
                        "This variation strongly targets the long head of the triceps due to the stretched overhead position.",
                muscleGroup = MuscleGroup.TRICEPS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Cable Tricep Extension (Rope or Bar)",
                description =
                "Performed using a cable machine while extending the elbows downward against resistance. " +
                        "The cable provides constant tension throughout the movement, making it excellent for hypertrophy and controlled reps.",
                muscleGroup = MuscleGroup.TRICEPS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Skull Crushers (Lying Tricep Extension)",
                description =
                "Done lying on a bench while lowering the weight toward the forehead or behind the head. " +
                        "This variation isolates the triceps heavily and allows for a deep stretch and strong contraction.",
                muscleGroup = MuscleGroup.TRICEPS.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Single-Arm Overhead Extension",
                description =
                "Performed with one arm at a time, allowing the lifter to focus on correcting imbalances and improving the mind-muscle connection. " +
                        "It emphasizes the long head due to the overhead mechanics and helps improve shoulder stability.",
                muscleGroup = MuscleGroup.TRICEPS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Resistance Band Tricep Extension",
                description =
                "Performed using a resistance band anchored overhead or at shoulder height. " +
                        "This variation is joint-friendly and ideal for warm-ups, home workouts, or high-rep endurance training.",
                muscleGroup = MuscleGroup.TRICEPS.toString(),
                difficulty = Difficulty.BASIC
            )
        )
    )
}
