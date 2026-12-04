package com.example.fitquest.module2.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module2.dataclass.Goal
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.SuccessColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.helpers.FqProgressBar
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun GoalItem(
    goal: Goal,
    onGoalClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onGoalClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with goal type and status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = goal.type.displayName,
                    fontSize = 12.sp,
                    color = AccentColor,
                    fontWeight = FontWeight.SemiBold
                )
                
                if (goal.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = SuccessColor,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "In Progress",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Goal title
            Text(
                text = goal.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TertiaryColor
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Goal description
            Text(
                text = goal.description,
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            val progress = if (goal.targetValue > 0) {
                (goal.currentValue / goal.targetValue).toFloat().coerceAtMost(1.0f)
            } else {
                0f
            }

            FqProgressBar(
                progress = progress,
                color = if (goal.isCompleted) SuccessColor else SecondaryColor,
                height = 8.dp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Progress text and target date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${goal.currentValue.toInt()}/${goal.targetValue.toInt()} ${goal.measurementType}",
                    fontSize = 12.sp,
                    color = TertiaryColor,
                    fontWeight = FontWeight.Medium
                )
                
                val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                Text(
                    text = "Target: ${dateFormat.format(Date(goal.targetDate))}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}