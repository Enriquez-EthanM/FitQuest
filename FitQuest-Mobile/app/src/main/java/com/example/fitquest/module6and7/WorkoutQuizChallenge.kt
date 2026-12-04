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
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.ErrorColor
import com.example.fitquest.ui.theme.ErrorSurface
import com.example.fitquest.ui.theme.GoldColor
import com.example.fitquest.ui.theme.GoldSurface
import com.example.fitquest.ui.theme.SuccessColor
import com.example.fitquest.ui.theme.SuccessSurface
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.jakartaFont
import com.example.fitquest.helpers.FqPrimaryButton
import com.example.fitquest.helpers.FqProgressBar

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
            Text("Quiz unavailable", color = TextSecondary, fontFamily = jakartaFont)
        }
        return
    }

    if (!showResults) {
        QuizQuestionScreen(
            question = questions[currentQuestionIndex],
            questionNumber = currentQuestionIndex + 1,
            totalQuestions = questions.size,
            onAnswerSelected = { answer ->
                // Save the answer. A new map is used so the screen redraws and shows
                // right/wrong and the explanation before moving on.
                selectedAnswers = selectedAnswers.toMutableMap().apply {
                    put(questions[currentQuestionIndex].id, answer)
                }
            },
            onNext = {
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
    navController: NavHostController,
    onNext: () -> Unit = {}
) {
    val answered = selectedAnswer != null
    var expandedExplanation by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = PrimaryColor,
        bottomBar = { BottomNavBar(navController = navController) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Progress
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FqProgressBar(
                        progress = questionNumber.toFloat() / totalQuestions.toFloat(),
                        color = SecondaryColor,
                        height = 8.dp
                    )
                    Text(
                        text = "Question $questionNumber of $totalQuestions",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        fontFamily = jakartaFont,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }

            // Muscle Group
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .background(SurfaceRaised, RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = AccentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = question.muscleGroup,
                            color = AccentColor,
                            fontFamily = jakartaFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Question
            item {
                Text(
                    text = question.question,
                    fontSize = 22.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TertiaryColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    fontFamily = jakartaFont
                )
            }

            // Options
            items(question.options.size) { index ->
                val option = question.options[index]
                val isSelected = option == selectedAnswer
                val isCorrect = option == question.correctAnswer
                // After answering, also show the right answer in green
                val showCorrect = answered && isCorrect

                Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !answered) { onAnswerSelected(option) }
                        .border(
                            width = if (isSelected || showCorrect) 2.dp else 1.dp,
                            color = when {
                                showCorrect -> SuccessColor
                                isSelected -> ErrorColor
                                else -> SurfaceRaised
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        .animateContentSize(),
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        showCorrect -> SuccessSurface
                        isSelected -> ErrorSurface
                        else -> CardBackground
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
                            color = TertiaryColor,
                            fontFamily = jakartaFont,
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.SemiBold
                        )
                        
                        if (isSelected || showCorrect) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (isCorrect) SuccessColor else ErrorColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Show the explanation under the chosen answer
                if (isSelected) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceRaised
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = GoldColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Explanation",
                                    fontSize = 13.sp,
                                    color = TertiaryColor,
                                    fontFamily = jakartaFont,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = question.explanation,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                fontFamily = jakartaFont,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
                }
            }

            // Next Button
            item {
                FqPrimaryButton(
                    text = if (questionNumber == totalQuestions) "See results" else "Next",
                    onClick = onNext,
                    enabled = answered,
                    modifier = Modifier.padding(top = 12.dp)
                )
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
        containerColor = PrimaryColor,
        bottomBar = { BottomNavBar(navController = navController) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            item {
                Text(
                    text = "Quiz complete!",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TertiaryColor,
                    fontFamily = jakartaFont,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Score Display
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = CardBackground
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
                            fontSize = 15.sp,
                            fontFamily = jakartaFont,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$correctAnswers/$totalQuestions",
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SuccessColor,
                            fontFamily = jakartaFont
                        )
                        Text(
                            text = "${percentage.toInt()}% Correct",
                            fontSize = 18.sp,
                            fontFamily = jakartaFont,
                            color = when {
                                percentage >= 80 -> SuccessColor
                                percentage >= 60 -> GoldColor
                                else -> ErrorColor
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
                    shape = RoundedCornerShape(20.dp),
                    color = GoldSurface,
                    border = BorderStroke(1.dp, GoldColor.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(GoldColor.copy(alpha = 0.16f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = GoldColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "XP earned",
                                fontSize = 14.sp,
                                fontFamily = jakartaFont,
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "+$xpEarned XP",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldColor,
                                fontFamily = jakartaFont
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
                    color = TertiaryColor,
                    fontFamily = jakartaFont,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            }

            // Continue Button
            item {
                FqPrimaryButton(
                    text = "Back to workouts",
                    onClick = onContinue,
                    modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
                )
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
