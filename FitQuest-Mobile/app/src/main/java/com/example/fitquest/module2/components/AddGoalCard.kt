package com.example.fitquest.module2.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.ui.theme.TertiaryColor

@Composable
fun AddGoalCard(onAddGoalClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAddGoalClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Create New Goal",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TertiaryColor
                )
                Text(
                    text = "Set SMART fitness goals to track your progress",
                    fontSize = 14.sp,
                    color = TertiaryColor.copy(alpha = 0.7f)
                )
            }
            
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Goal",
                tint = TertiaryColor,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}