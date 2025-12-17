package com.example.fitquest.module5.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module5.dataclass.Difficulty

@Composable
fun DifficultyBadge(difficulty: Difficulty) {
    val (color, displayText) = when (difficulty) {
        Difficulty.BASIC -> Color(0xFF4CAF50) to "Basic"
        Difficulty.INTERMEDIATE -> Color(0xFFFFC107) to "Intermediate"
        Difficulty.ADVANCED -> Color(0xFFF44336) to "Advanced"
    }

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = displayText,
            color = color,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp
        )
    }
}