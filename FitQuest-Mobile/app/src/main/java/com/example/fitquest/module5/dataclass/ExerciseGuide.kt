package com.example.fitquest.module5.dataclass


data class ExerciseGuidePage(
    val id: String = "",
    val title: String,
    val content: String,
    val primaryMuscle: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val variants: List<ExerciseVariant> = emptyList(),
    val difficulty: Difficulty = Difficulty.INTERMEDIATE,
    val images: List<String> = emptyList() //later nalang ning images
)

data class ExerciseVariant(
    val variantName: String,
    val description: String,
    val muscleGroup: String,
    val difficulty: Difficulty = Difficulty.INTERMEDIATE
)

enum class MuscleGroup {
    CHEST, BACK, SHOULDERS, BICEPS, TRICEPS,
    QUADS, HAMSTRINGS, GLUTES, CALVES,
    CORE, FOREARMS, FULL_BODY, TRAPS,
}

enum class Difficulty {
    BASIC, INTERMEDIATE, ADVANCED;

    companion object {
        /**
         * Reads a difficulty label from workout data. The premade data says
         * "Beginner" while the app calls that level "Basic", so both map to BASIC.
         * Unknown labels fall back to BASIC.
         */
        fun fromLabel(label: String?): Difficulty = when (label?.trim()?.lowercase()) {
            "basic", "beginner" -> BASIC
            "intermediate" -> INTERMEDIATE
            "advanced" -> ADVANCED
            else -> BASIC
        }
    }
}