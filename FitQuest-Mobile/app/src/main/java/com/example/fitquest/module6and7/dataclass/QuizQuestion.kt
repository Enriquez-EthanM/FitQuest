package com.example.fitquest.module6and7.dataclass

data class QuizQuestion(
    val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val explanation: String = "",
    val muscleGroup: String = "",
    val difficulty: String = "Easy"
)

data class QuizResult(
    val questionId: String = "",
    val selectedAnswer: String = "",
    val isCorrect: Boolean = false,
    val xpEarned: Int = 0
)
