package com.example.fitquest.module5.pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

object backRowPage{
    val data = ExerciseGuidePage(
        id = "back_row",
        title = "Back Row",
        content = "The Back Row is a compound pulling exercise that develops overall back thickness and strength by training multiple upper and mid-back muscle groups at once. Performed by hinging forward and pulling weight toward the torso, it challenges both the back muscles and core stability. " +
                "This movement can be done using a barbell, dumbbells, cables, or machines, but the barbell version is the classic strength-building variation. " +
                "Back Rows primarily work the latissimus dorsi, rhomboids, and trapezius muscles, while also engaging the rear deltoids and biceps, with the lower back and core acting as stabilizers throughout the movement. " +
                "To perform a Back Row, stand with your feet shoulder-width apart and hinge at the hips until your torso is angled around 45 degrees or lower while maintaining a flat back and tight core. " +
                "Grip the bar slightly wider than shoulder width and pull it toward your lower chest or upper abdomen, keeping your elbows close and the bar path tight to your body. After squeezing your back at the top, lower the bar slowly until your arms are fully extended, always avoiding rounding of the spine. " +
                "Hand placement can vary, overhand emphasizes upper back, while underhand shifts more focus to the lower lats. " +
                "Focus on pulling with your elbows rather than your hands to achieve better back activation and reduce biceps dominance. Limit body swing and momentum, as strict control leads to more effective muscle engagement and safer lifting mechanics. " +
                "This exercise is excellent for building mid-back density, improving posture, and strengthening the posterior chain.",
        primaryMuscle = MuscleGroup.BACK,
        secondaryMuscles = listOf(MuscleGroup.BICEPS, MuscleGroup.TRAPS),
        difficulty = Difficulty.ADVANCED,
        variants = listOf(
            ExerciseVariant(
                variantName  = "Dumbbell Bent-Over Row",
                description = "This variation uses dumbbells, allowing each arm to move independently for better symmetry and a larger range of motion. " +
                        "It also reduces spinal compression compared to the barbell version.",
                muscleGroup = MuscleGroup.BACK.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName  = "One-Arm Dumbbell Row",
                description = "Performed with one knee and hand on a bench, this row isolates each side of the back more effectively, providing strong lat engagement and stability.",
                muscleGroup = MuscleGroup.BACK.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName  = "T-Bar Row",
                description = "This variation allows a more upright torso and easier torso stabilization, making it great for building mid-back bulk. " +
                        "With the help of a chust support, it reduces lower-back strain and allows heavier loads and more support from equipment..",
                muscleGroup = MuscleGroup.BACK.toString(),
                difficulty = Difficulty.INTERMEDIATE
            ),
            ExerciseVariant(
                variantName = "Chest-Supported Row",
                description = "By using a machine or an incline bench, you eliminate momentum and lower-back effort, focusing purely on upper-back contraction. " +
                        "The full torso support prvoides a stable base, allowing for strict form and isolation as well as slightly heavier lifts ",
                muscleGroup = MuscleGroup.BACK.toString(),
                difficulty = Difficulty.INTERMEDIATE
            )
        )
    )
}