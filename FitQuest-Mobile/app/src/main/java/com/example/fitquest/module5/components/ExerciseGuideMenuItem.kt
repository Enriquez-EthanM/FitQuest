package com.example.fitquest.module5.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.jakartaFont

@Composable
fun ExerciseGuideMenuItem(page: ExerciseGuidePage, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CardBackground)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Exercise icon tile
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(SurfaceRaised, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = page.title,
                modifier = Modifier.size(22.dp),
                tint = AccentColor
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Exercise details
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Text(
                text = page.title,
                fontWeight = FontWeight.Bold,
                fontFamily = jakartaFont,
                fontSize = 15.sp,
                color = TertiaryColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Primary: ${page.primaryMuscle.name.lowercase().replace("_", " ")}",
                fontSize = 12.sp,
                fontFamily = jakartaFont,
                color = TextSecondary
            )
            if (page.secondaryMuscles.isNotEmpty()) {
                Text(
                    text = "Secondary: ${page.secondaryMuscles.take(2).joinToString(", ") { it.name.lowercase().replace("_", " ") }}",
                    fontSize = 11.sp,
                    fontFamily = jakartaFont,
                    color = TextSecondary.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Difficulty badge
        DifficultyBadge(difficulty = page.difficulty)
    }
}
