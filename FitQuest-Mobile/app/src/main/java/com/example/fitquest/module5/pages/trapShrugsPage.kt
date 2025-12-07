package com.example.fitquest.module5.pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

//Kani need pani info
object trapShrugsPage{
    val data = ExerciseGuidePage(
        id = "trap_Shrugs",
        title = "Trap Shrugs",
        content = "The shoulder shrug is a weight training exercise designed to strengthen and develop the upper trapezius muscles. " +
                "The lifter stands erect, hands about shoulder-width apart, and raises the shoulders as high as possible, then slowly lowers them. " +
                "Elbows should remain straight, and the torso should not move. Proper form maintains a horizontal slope of the shoulders at peak contraction.\n\n" +
                "Shoulder shrugs can be performed using a variety of equipment, including barbells, dumbbells, kettlebells, a trap bar, resistance bands, " +
                "Smith machine, parallel bars, or even standing calf raise machines where the pads rest on the shoulders.",
        primaryMuscle = MuscleGroup.TRAPS,//ilisi ang primary musclegroup sa unsay gi target
        secondaryMuscles = listOf(),//Ilisi ang secondary musclegroup, if wala gani leave blank lng
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName = "Barbell Shrug",
                description = "Performed standing with a barbell held in front of the thighs or behind on the hamstrings. " +
                        "Use overhand, underhand, inside, outside, or mixed grip. Keep elbows straight and lift shoulders toward ears, then slowly lower.",
                muscleGroup = MuscleGroup.TRAPS.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
            ExerciseVariant(
                variantName = "Dumbbell Shrug",
                description = "Performed holding one dumbbell in each hand at the sides or in front of the thighs. " +
                        "Lift shoulders toward ears without bending elbows, then slowly lower. Can be done unilaterally or bilaterally.",
                muscleGroup = MuscleGroup.TRAPS.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
            ExerciseVariant(
                variantName = "Trap Bar Shrug",
                description = "Performed using a trap bar, gripping inside the handles. This variation allows a neutral grip and can reduce strain on the wrists. Lift shoulders fully, then lower slowly.",
                muscleGroup = MuscleGroup.TRAPS.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
            ExerciseVariant(
                variantName = "Smith Machine Shrug",
                description = "Performed on a Smith machine with the bar resting on the shoulders. Provides stability and controlled range of motion. Lift shoulders as high as possible, then lower.",
                muscleGroup = MuscleGroup.TRAPS.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
            ExerciseVariant(
                variantName = "Resistance Band Shrug",
                description = "Performed standing on a resistance band while holding the handles at the sides. Lift shoulders toward ears, then slowly lower. Suitable for home workouts or warm-ups.",
                muscleGroup = MuscleGroup.TRAPS.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
        )
    )
}