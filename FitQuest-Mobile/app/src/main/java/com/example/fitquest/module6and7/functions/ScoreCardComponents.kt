package com.example.fitquest.module6and7.functions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.ErrorColor
import com.example.fitquest.ui.theme.GoldColor
import com.example.fitquest.ui.theme.SuccessColor
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.jakartaFont

// Main score card with customizable styling per metric
@Composable
fun ScoreCard(
    title: String,
    score: Float,
    modifier: Modifier = Modifier,
    icon: ImageVector,
    color: Color = SecondaryColor,
    description: String? = null
) {
    val clamped = score.coerceIn(0f, 100f).toInt()
    val progress = clamped / 100f

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left side: Icon and text
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon with colored background
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(color.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Title and description
                Column {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = jakartaFont,
                        color = TertiaryColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description ?: getScoreDescription(clamped),
                        fontSize = 12.sp,
                        color = TextSecondary,
                        fontFamily = jakartaFont
                    )
                }
            }

            // Right side: Circular progress
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background ring
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = SurfaceRaised,
                    strokeWidth = 6.dp,
                    trackColor = Color.Transparent
                )
                // Progress ring
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = color,
                    strokeWidth = 6.dp,
                    trackColor = Color.Transparent
                )
                // Score text
                Text(
                    text = "$clamped",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = jakartaFont,
                    color = color
                )
            }
        }
    }
}

// Specialized cards for each metric
@Composable
fun AttendanceScoreCard(score: Float, goal: Int, completedDays: Int) {
    ScoreCard(
        title = "Attendance rate",
        score = score,
        icon = Icons.Outlined.CalendarMonth,
        color = SuccessColor,
        description = "$completedDays of $goal days completed"
    )
}

@Composable
fun StrengthScoreCard(score: Float, averageVolume: Int) {
    ScoreCard(
        title = "Strength score",
        score = score,
        icon = Icons.Outlined.FitnessCenter,
        color = GoldColor,
        description = "${averageVolume}kg average volume"
    )
}

@Composable
fun ConsistencyScoreCard(score: Float, streakWeeks: Int) {
    ScoreCard(
        title = "Consistency score",
        score = score,
        icon = Icons.Outlined.TrendingUp,
        color = AccentColor,
        description = "$streakWeeks week${if (streakWeeks != 1) "s" else ""} tracked"
    )
}

@Composable
fun PlateauScoreCard(score: Float) {
    val (status, statusColor) = when {
        score >= 75f -> "Highly at risk" to ErrorColor
        score >= 65f -> "At risk" to ErrorColor.copy(alpha = 0.8f)
        score >= 50f -> "Stable" to GoldColor
        score >= 25f -> "Improvements" to GoldColor
        score == 0f -> "Ready to begin?" to AccentColor
        else -> "Good progress" to SuccessColor
    }

    ScoreCard(
        title = "Plateau risk",
        score = score,
        icon = Icons.Outlined.ShowChart,
        color = statusColor,
        description = status
    )
}

// Helper function for generic descriptions
private fun getScoreDescription(score: Int): String {
    return when {
        score >= 90 -> "Excellent performance"
        score >= 70 -> "Good progress"
        score >= 50 -> "Keep pushing"
        score >= 30 -> "Room to improve"
        else -> "Let's work on this"
    }
}

//full width stacked cards
@Composable
fun ScoreCardsSection_Stacked(
    attendanceRate: Float,
    strengthScore: Float,
    consistencyScore: Float,
    plateauScore: Float,
    attendanceGoal: Int,
    completedDays: Int,
    averageVolume: Int,
    streakWeeks: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AttendanceScoreCard(
            score = attendanceRate,
            goal = attendanceGoal,
            completedDays = completedDays
        )
        StrengthScoreCard(
            score = strengthScore,
            averageVolume = averageVolume
        )
        ConsistencyScoreCard(
            score = consistencyScore,
            streakWeeks = streakWeeks
        )
        PlateauScoreCard(score = plateauScore)
    }
}

//compact 2x2 grid
//@Composable
//fun ScoreCardsSection_Grid(
//    attendanceRate: Float,
//    strengthScore: Float,
//    consistencyScore: Float,
//    plateauScore: Float
//) {
//    Column(
//        modifier = Modifier.fillMaxWidth(),
//        verticalArrangement = Arrangement.spacedBy(12.dp)
//    ) {
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            CompactScoreCard(
//                title = "Attendance",
//                score = attendanceRate,
//                icon = Icons.Outlined.CalendarMonth,
//                color = Color(0xFF4CAF50),
//                modifier = Modifier.weight(1f)
//            )
//            CompactScoreCard(
//                title = "Strength",
//                score = strengthScore,
//                icon = Icons.Outlined.FitnessCenter,
//                color = Color(0xFFFF9800),
//                modifier = Modifier.weight(1f)
//            )
//        }
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            CompactScoreCard(
//                title = "Consistency",
//                score = consistencyScore,
//                icon = Icons.Outlined.TrendingUp,
//                color = Color(0xFF2196F3),
//                modifier = Modifier.weight(1f)
//            )
//            CompactScoreCard(
//                title = "Plateau Risk",
//                score = plateauScore,
//                icon = Icons.Outlined.ShowChart,
//                color = Color(0xFFF44336),
//                modifier = Modifier.weight(1f)
//            )
//        }
//    }
//}

// Compact grid layout<experimental>
//@Composable
//fun CompactScoreCard(
//    title: String,
//    score: Float,
//    icon: ImageVector,
//    color: Color,
//    modifier: Modifier = Modifier
//) {
//    val clamped = score.coerceIn(0f, 100f).toInt()
//    val progress = clamped / 100f
//
//    Card(
//        modifier = modifier,
//        shape = RoundedCornerShape(16.dp),
//        colors = CardDefaults.cardColors(containerColor = CardBackground),
//        elevation = CardDefaults.cardElevation(0.dp)
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            // Icon
//            Box(
//                modifier = Modifier
//                    .size(48.dp)
//                    .background(color.copy(alpha = 0.15f), CircleShape),
//                contentAlignment = Alignment.Center
//            ) {
//                Icon(
//                    imageVector = icon,
//                    contentDescription = null,
//                    tint = color,
//                    modifier = Modifier.size(24.dp)
//                )
//            }
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            // Progress circle
//            Box(
//                modifier = Modifier.size(56.dp),
//                contentAlignment = Alignment.Center
//            ) {
//                CircularProgressIndicator(
//                    progress = { 1f },
//                    modifier = Modifier.fillMaxSize(),
//                    color = color.copy(alpha = 0.15f),
//                    strokeWidth = 5.dp,
//                    trackColor = Color.Transparent
//                )
//                CircularProgressIndicator(
//                    progress = { progress },
//                    modifier = Modifier.fillMaxSize(),
//                    color = color,
//                    strokeWidth = 5.dp,
//                    trackColor = Color.Transparent
//                )
//                Text(
//                    text = "$clamped",
//                    fontSize = 16.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = color
//                )
//            }
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            Text(
//                text = title,
//                fontSize = 13.sp,
//                fontWeight = FontWeight.Medium,
//                color = TertiaryColor,
//                textAlign = TextAlign.Center,
//                maxLines = 2
//            )
//        }
//    }
//}