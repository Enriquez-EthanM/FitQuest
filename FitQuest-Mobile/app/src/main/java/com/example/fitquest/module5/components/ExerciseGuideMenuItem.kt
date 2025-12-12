package com.example.fitquest.module5.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module5.dataclass.ExerciseGuidePage
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.SecondaryColor

@Composable
fun ExerciseGuideMenuItem(page: ExerciseGuidePage, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Exercise icon
            Icon(
                imageVector = Icons.Default.FitnessCenter,
                contentDescription = page.title,
                modifier = Modifier.height(28.dp),
                tint = SecondaryColor
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Exercise details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Text(
                    text = page.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Primary: ${page.primaryMuscle.name.lowercase().replace("_", " ")}",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                if (page.secondaryMuscles.isNotEmpty()) {
                    Text(
                        text = "Secondary: ${page.secondaryMuscles.take(2).joinToString(", ") { it.name.lowercase().replace("_", " ") }}",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Difficulty badge
            DifficultyBadge(difficulty = page.difficulty)
        }
    }
}