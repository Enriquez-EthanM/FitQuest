package com.example.fitquest.module5.pages

import com.example.fitquest.module5.dataclass.*

object benchPressPage {

    val data = ExerciseGuidePage(
        id = "bench_press",
        title = "Barbell Bench Press",
        content = "The Bench Press is a compound chest exercise that primarily targets the Pectoralis Major(Chest muscles),Anterior Deltoids(Front Delts) and Triceps Brachii." +
                " The execution of this exercise is pressing weight upwards while in a lying position, the placement of the hands are within shoulder length. A barbell or dumbells can be used for this exercise," +
                " the movement starts from an initial position where the weight is held above the chest with arms fully extended, " +
                "then lowering the weight to the chest and pressing it back up to the starting position. Lifting with a spotter is highly recommended for safety purposes, Especially on heavier lifts",
        primaryMuscle = MuscleGroup.CHEST,
        secondaryMuscles = listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName  = "Incline Bench Press",
                description = "Focuses on targetting the upper chest muscles. The execution stays the same. But the positiion of the bench is inclined at a 30-45 degree angle. " +
                        "The initial position of the weight is still above the chest with the arms fully extended, but the weight is lowered to the upper chest instead of the mid-chest.",
                muscleGroup = MuscleGroup.CHEST.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Close-Grip Bench Press",
                description = "A more triceps-focused variation. The position of the hands is moved closer together on the barbell, usually closer than shoulder width. " +
                        "The initial position of the weight stays the same, above chest level, with arms fully extended. The weight is lowered to the mid-chest as in the standard bench press.",
                muscleGroup = MuscleGroup.TRICEPS.toString(),
                difficulty = Difficulty.BASIC
            ),
            ExerciseVariant(
                variantName = "Decline Bench Press",
                description = "Focuses on targetting the lower chest muscles. The execution stays the same, and the hand placement stays teh same. " +
                    "But the position of the bench is lowered to a decline angle of 15-30 degrees. " +
                    "The initial position of the weight is still above the chest with the arms fully extended, and the weight is lowered to the lower chest instead of the mid-chest.",
                muscleGroup = MuscleGroup.CHEST.toString(),
                difficulty = Difficulty.BASIC
        ),
            ExerciseVariant(
                variantName = "Machine-Assisted Bench Press",
                description = "A safer variation for beginners and advanced lifters alike. Execution and Hand Placement stays the same. But the use of a machine provides superior safety, " +
                        "as lifting to failure is less riskier than with a barbell or dumbell falling on to the lifter. The initial position of the weight is still above the chest with the arms fully extended, and the weight is lowered to the mid-chest. ",
                muscleGroup = MuscleGroup.CHEST.toString(),
                difficulty = Difficulty.BASIC
            )
        )
    )
}
