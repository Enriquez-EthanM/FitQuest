package com.example.fitquest.helpers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor

@Composable
fun DaySelectorMini(
    selectedDays: List<String>,
    onDaysSelected: (List<String>) -> Unit
) {
    val daysOfWeek = listOf(
        "S" to "Sunday",
        "M" to "Monday",
        "T" to "Tuesday",
        "W" to "Wednesday",
        "T" to "Thursday",
        "F" to "Friday",
        "S" to "Saturday"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // Section label
        Text(
            text = "Schedule",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TertiaryColor.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Days row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TertiaryColor.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            daysOfWeek.forEach { (abbreviation, fullDay) ->
                val isSelected = selectedDays.contains(fullDay)
                DayButtonMini(
                    abbreviation = abbreviation,
                    isSelected = isSelected,
                    onToggle = {
                        val updatedDays = if (isSelected) {
                            selectedDays - fullDay
                        } else {
                            selectedDays + fullDay
                        }
                        onDaysSelected(updatedDays)
                    }
                )
            }
        }

        // Selected days summary
        if (selectedDays.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = formatSelectedDays(selectedDays),
                    fontSize = 13.sp,
                    color = SecondaryColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


@Composable
private fun DayButtonMini(
    abbreviation: String,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) SecondaryColor else TertiaryColor.copy(alpha = 0.08f)
            )
            .clickable(onClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = abbreviation,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) Color.White else TertiaryColor.copy(alpha = 0.6f)
        )
    }
}
