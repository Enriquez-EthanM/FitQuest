package com.example.fitquest.module5.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module5.dataclass.Difficulty
import com.example.fitquest.ui.theme.ErrorColor
import com.example.fitquest.ui.theme.GoldColor
import com.example.fitquest.ui.theme.SuccessColor
import com.example.fitquest.ui.theme.jakartaFont

@Composable
fun DifficultyBadge(difficulty: Difficulty) {
    val (color, displayText) = when (difficulty) {
        Difficulty.BASIC -> SuccessColor to "Basic"
        Difficulty.INTERMEDIATE -> GoldColor to "Intermediate"
        Difficulty.ADVANCED -> ErrorColor to "Advanced"
    }

    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.14f), shape = RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = displayText,
            color = color,
            fontWeight = FontWeight.Bold,
            fontFamily = jakartaFont,
            fontSize = 11.sp
        )
    }
}
