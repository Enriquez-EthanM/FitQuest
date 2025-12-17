package com.example.fitquest.module6and7

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.module6and7.dataclass.QuizQuestion
import com.example.fitquest.module6and7.dataclass.QuizResult
import com.example.fitquest.module6and7.functions.QuizRepository
import com.example.fitquest.module3.XPManager
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.DarkSurface
import com.example.fitquest.ui.theme.superPixelFont
import com.example.fitquest.ui.theme.jetbrainsMonoFont

@Composable
fun WorkoutQuizChallenge(
    navController: NavHostController,
    workoutName: String?,
    user: User?
) {
    val decodedWorkoutName = workoutName?.replace("_", " ") ?: "Workout"
    val questions = remember { QuizRepository.getRandomQuestions(count = 3) }
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedAnswers by remember { mutableStateOf<MutableMap<String, String>>(mutableMapOf()) }
    var showResults by remember { mutableStateOf(false) }
    var totalXPEarned by remember { mutableStateOf(0) }
    var correctAnswersCount by remember { mutableStateOf(0) }

    if (questions.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor),
            contentAlignment = Alignment.Center
        ) {
            Text("Quiz unavailable", color = Color.White)
        }
        return
    }

    if (!showResults) {
        QuizQuestionScreen(
            question = questions[currentQuestionIndex],
            questionNumber = currentQuestionIndex + 1,
            totalQuestions = questions.size,
            onAnswerSelected = { answer ->
                selectedAnswers[questions[currentQuestionIndex].id] = answer
                
                if (currentQuestionIndex < questions.size - 1) {
                    currentQuestionIndex++
                } else {
                    // Quiz completed - calculate results
                    calculateQuizResults(
                        questions = questions,
                        selectedAnswers = selectedAnswers,
                        user = user,
                        onResultsCalculated = { xpEarned, correct ->
                            totalXPEarned = xpEarned
                            correctAnswersCount = correct
                            showResults = true
                        }
                    )
                }
            },
            selectedAnswer = selectedAnswers[questions[currentQuestionIndex].id],
            navController = navController
        )
    } else {
        QuizResultsScreen(
            correctAnswers = correctAnswersCount,
            totalQuestions = questions.size,
            xpEarned = totalXPEarned,
            onContinue = {
                navController.navigate(Screens.WorkoutList.screen) {
                    popUpTo(Screens.WorkoutQuizChallenge.screen) { inclusive = true }
                }
            },
            navController = navController
        )
    }
}

@Composable
private fun QuizQuestionScreen(
    question: QuizQuestion,
    questionNumber: Int,
    totalQuestions: Int,
    onAnswerSelected: (String) -> Unit,
    selectedAnswer: String?,
    navController: NavHostController
) {
    var expandedExplanation by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Progress
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Question $questionNumber of $totalQuestions",
                        fontSize = 14.sp,
                        color = SecondaryColor,
                        fontWeight = FontWeight.Bold
                    )
                    LinearProgressIndicator(
                        progress = questionNumber.toFloat() / totalQuestions.toFloat(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .height(6.dp),
                        color = SecondaryColor,
                        trackColor = DarkSurface
                    )
                }
            }

            // Muscle Group
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = DarkSurface
                ) {
                    Text(
                        text = "💪 ${question.muscleGroup}",
                        modifier = Modifier.padding(12.dp),
                        color = SecondaryColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // Question
            item {
                Text(
                    text = question.question,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    fontFamily = superPixelFont
                )
            }

            // Options
            items(question.options.size) { index ->
                val option = question.options[index]
                val isSelected = option == selectedAnswer
                val isCorrect = option == question.correctAnswer

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAnswerSelected(option) }
                        .border(
                            width = if (isSelected) 3.dp else 2.dp,
                            color = when {
                                isSelected && isCorrect -> Color(0xFF4CAF50)
                                isSelected && !isCorrect -> Color(0xFFFF6B6B)
                                else -> SecondaryColor.copy(alpha = 0.5f)
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                        .animateContentSize(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) {
                        if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.2f)
                        else Color(0xFFFF6B6B).copy(alpha = 0.2f)
                    } else {
                        DarkSurface
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = option,
                            fontSize = 16.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.SemiBold
                        )
                        
                        if (isSelected) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFFF6B6B),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Show explanation if selected
                if (isSelected && selectedAnswer != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurface
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "💡 Explanation",
                                fontSize = 12.sp,
                                color = SecondaryColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = question.explanation,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            // Next Button
            item {
                Button(
                    onClick = { onAnswerSelected(selectedAnswer ?: "") },
                    enabled = selectedAnswer != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(vertical = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SecondaryColor,
                        disabledContainerColor = DarkSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Next",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedAnswer != null) PrimaryColor else Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun QuizResultsScreen(
    correctAnswers: Int,
    totalQuestions: Int,
    xpEarned: Int,
    onContinue: () -> Unit,
    navController: NavHostController
) {
    val percentage = (correctAnswers.toFloat() / totalQuestions.toFloat()) * 100

    Scaffold(
        bottomBar = { BottomNavBar(navController = navController) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            item {
                Text(
                    text = "Quiz Complete!",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryColor,
                    fontFamily = superPixelFont,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            // Score Display
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurface,
                    border = BorderStroke(2.dp, SecondaryColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Score",
                            fontSize = 18.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$correctAnswers/$totalQuestions",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryColor,
                            fontFamily = jetbrainsMonoFont
                        )
                        Text(
                            text = "${percentage.toInt()}% Correct",
                            fontSize = 20.sp,
                            color = when {
                                percentage >= 80 -> Color(0xFF4CAF50)
                                percentage >= 60 -> Color(0xFFFFC107)
                                else -> Color(0xFFFF6B6B)
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // XP Reward
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF4CAF50).copy(alpha = 0.2f),
                    border = BorderStroke(2.dp, Color(0xFF4CAF50))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "⭐",
                            fontSize = 32.sp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "XP Earned",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.7f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "+$xpEarned XP",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50),
                                fontFamily = jetbrainsMonoFont
                            )
                        }
                    }
                }
            }

            // Performance Message
            item {
                Text(
                    text = when {
                        percentage >= 80 -> "🎉 Excellent knowledge!"
                        percentage >= 60 -> "👍 Great effort!"
                        else -> "💪 Keep learning!"
                    },
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }

            // Continue Button
            item {
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(top = 24.dp, bottom = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Back to Workouts",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryColor
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

private fun calculateQuizResults(
    questions: List<QuizQuestion>,
    selectedAnswers: Map<String, String>,
    user: User?,
    onResultsCalculated: (xpEarned: Int, correctAnswers: Int) -> Unit
) {
    var correctCount = 0
    var totalXP = 0

    questions.forEach { question ->
        val selected = selectedAnswers[question.id]
        if (selected == question.correctAnswer) {
            correctCount++
            // Award 25 XP per correct answer
            totalXP += 25
        }
    }

    // Award bonus XP for high scores
    val percentage = (correctCount.toFloat() / questions.size.toFloat()) * 100
    if (percentage >= 80) {
        totalXP += 50 // Bonus for 80%+
    } else if (percentage >= 60) {
        totalXP += 25 // Bonus for 60%+
    }

    // Update user XP in Firebase if available
    if (user != null && user.id != null && totalXP > 0) {
        XPManager.awardQuizXP(
            userId = user.id,
            xpAmount = totalXP,
            currentLevel = user.userLevel,
            currentXP = user.userXP
        )
    }

    onResultsCalculated(totalXP, correctCount)
}
