package com.example.fitquest.module3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WorkoutStreakCelebration(
    streakCount: Int,
    startDaysAgo: Int = 0,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = (streakCount % 30) / 30f
    val progressColor = when {
        progress >= 0.75f -> Color(0xFF00E676) // Green
        progress >= 0.5f -> Color(0xFFFFC107) // Amber
        else -> Color.White
    }

    Column(
        modifier = modifier
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Title
        Text(
            text = "🎉 You're on Fire! 🎉",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        // Progress Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFF6B00), RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WORKOUT STREAK",
                fontSize = 16.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Started $startDaysAgo days ago",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 6.dp)
            )
            Text(
                text = "$streakCount Days 🔥",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LinearProgressIndicator(
                progress = progress,
                color = progressColor,
                trackColor = Color.White.copy(alpha = 0.3f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )
        }

        // Motivational Text
        Text(
            text = "Keep going! You're building a powerful habit. 💪",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Close Button
        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Close", color = Color.Black, fontWeight = FontWeight.Medium)
        }
    }
}
