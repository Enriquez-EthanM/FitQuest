package com.example.fitquest.module5.Pages

import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.module5.dataclass.ExerciseVariant
import com.example.fitquest.module5.dataclass.MuscleGroup

//Kani need pani info
object chestFlyPage{
    val data = ExerciseGuidePage(
        id = "chest_fly",
        title = "Chest Fly",
        content = "The chest fly, also known as the pec fly, is an isolation exercise that primarily targets the " +
                "pectoralis major muscles by moving the arms horizontally toward the midline of the body. " +
                "The exercise is typically performed lying on a bench with dumbbells, but can also be done with cables, " +
                "a pec deck machine, or resistance bands. The movement involves opening the arms wide in an arc and " +
                "bringing them together above the chest.\n\n" +
                "When the shoulders are slightly internally rotated, the anterior deltoid assists in the movement. " +
                "Keeping the elbows slightly bent prevents joint strain and reduces unwanted biceps activation. " +
                "Chest flies are excellent for developing chest width, stretch, and muscle definition.",
        primaryMuscle = MuscleGroup.CHEST,//ilisi ang primary musclegroup sa unsay gi target
        secondaryMuscles = listOf(MuscleGroup.SHOULDERS),//Ilisi ang secondary musclegroup, if wala gani leave blank lng
        difficulty = Difficulty.BASIC,
        variants = listOf(
            ExerciseVariant(
                variantName  = "Dumbbell Chest Fly",
                description = "Performed lying on a flat bench with dumbbells held above the chest. " +
                        "The arms open wide in an arc until parallel to the floor, then return to the starting position. " +
                        "This variation provides a deep stretch and targets the entire pectoralis major.",
                muscleGroup = MuscleGroup.CHEST.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
            ExerciseVariant(
                variantName  = "Pec Deck Fly",
                description = "Done on a pec deck machine where the arms push padded levers together. " +
                        "Provides stability and constant tension throughout the movement. Ideal for beginners " +
                        "or for isolating the chest without needing to stabilize weights.",
                muscleGroup = MuscleGroup.CHEST.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
            ExerciseVariant(
                variantName  = "Cable Crossover Fly",
                description = "Performed standing between two cable towers, pulling the handles together in front of the body. " +
                        "The cables allow continuous tension and can be adjusted high, mid, or low to emphasize " +
                        "different areas of the chest. Leaning forward helps counterbalance the weight.",
                muscleGroup = MuscleGroup.CHEST.toString(),//e accurater pd
                difficulty = Difficulty.INTERMEDIATE//og kani sad
            ),
            ExerciseVariant(
                variantName  = "Incline Chest Fly",
                description = "Performed on an incline bench or using high-position cables. " +
                        "Targets the clavicular (upper) portion of the pectoralis major. " +
                        "The arms move upward as they adduct, increasing upper-chest activation.",
                muscleGroup = MuscleGroup.CHEST.toString(),//e accurater pd
                difficulty = Difficulty.INTERMEDIATE//og kani sad
            ),
            ExerciseVariant(
                variantName  = "Resistance Band Chest Fly",
                description = "Performed using resistance bands anchored behind the body. " +
                        "Allows for smooth resistance and is useful for home workouts or warm-up routines. " +
                        "The movement mimics cable fly mechanics but with increasing tension toward the end range.",
                muscleGroup = MuscleGroup.CHEST.toString(),//e accurater pd
                difficulty = Difficulty.BASIC//og kani sad
            ),
        )
    )
}