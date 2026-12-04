package com.example.fitquest.module2.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module2.dataclass.GoalType
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.DarkSurface
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White

@Composable
fun GoalTypeSelection(
    selectedType: GoalType?,
    onTypeSelected: (GoalType) -> Unit
) {
    Column {
        Text(
            text = "Choose your goal type",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TertiaryColor,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "What fitness goal would you like to achieve?",
            fontSize = 16.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        GoalType.values().forEach { goalType ->
            GoalTypeCard(
                goalType = goalType,
                isSelected = selectedType == goalType,
                onSelected = { onTypeSelected(goalType) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun GoalTypeCard(
    goalType: GoalType,
    isSelected: Boolean,
    onSelected: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                onClick = onSelected
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SecondaryColor else CardBackground
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onSelected,
                colors = RadioButtonDefaults.colors(
                    selectedColor = White,
                    unselectedColor = TextSecondary
                )
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                text = goalType.displayName,
                fontSize = 18.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) White else TertiaryColor
            )
        }
    }
}