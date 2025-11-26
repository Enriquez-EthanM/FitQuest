package com.example.fitquest.module2.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module2.dataclass.Goal
import com.example.fitquest.module2.dataclass.GoalProgress
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.CardBackground

@Composable
fun EnhancedProgressChart(
    goal: Goal,
    progressList: List<GoalProgress>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header with progress percentage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Progress Overview",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TertiaryColor
                )
                
                val progressPercentage = if (goal.targetValue > 0) {
                    ((goal.currentValue / goal.targetValue) * 100).toInt()
                } else {
                    0
                }
                
                Text(
                    text = "$progressPercentage%",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryColor
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress visualization
            if (progressList.isNotEmpty()) {
                ProgressChart(
                    progressList = progressList,
                    targetValue = goal.targetValue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "📊",
                            fontSize = 48.sp
                        )
                        Text(
                            text = "Start tracking your progress!",
                            color = TertiaryColor.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Goal stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    title = "Current",
                    value = "${goal.currentValue.toInt()}",
                    unit = goal.measurementType
                )
                StatCard(
                    title = "Target",
                    value = "${goal.targetValue.toInt()}",
                    unit = goal.measurementType
                )
                StatCard(
                    title = "Remaining",
                    value = "${(goal.targetValue - goal.currentValue).toInt()}",
                    unit = goal.measurementType
                )
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, unit: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            color = TertiaryColor.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TertiaryColor
        )
        Text(
            text = unit,
            fontSize = 10.sp,
            color = TertiaryColor.copy(alpha = 0.5f)
        )
    }
}