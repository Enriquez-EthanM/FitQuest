package com.example.fitquest.module2.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.module2.dataclass.GoalType
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.TextSecondary

@Composable
fun MeasurableGoalSection(
    targetValue: String,
    measurementType: String,
    onTargetValueChange: (String) -> Unit,
    onMeasurementTypeChange: (String) -> Unit,
    goalType: GoalType?
) {
    Column {
        Text(
            text = "Make it measurable",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TertiaryColor,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Define how you'll track progress toward your goal",
            fontSize = 16.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Target Value Input - This is probably line 48, remove any placeholder parameter
        CustomOutlinedTextField(
            value = targetValue,
            onValueChange = onTargetValueChange,
            label = "Target value (e.g. 10)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Measurement Type based on Goal Type
        val suggestedMeasurements = getSuggestedMeasurements(goalType)

        Text(
            text = "How will you measure success?",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TertiaryColor,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Measurement type selector
        Column {
            suggestedMeasurements.forEach { measurement ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = measurementType == measurement,
                        onClick = { onMeasurementTypeChange(measurement) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = SecondaryColor,
                            unselectedColor = TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = measurement,
                        fontSize = 16.sp,
                        color = TertiaryColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tips Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Measurable goal tips",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TertiaryColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Use specific numbers, amounts, or dates\n• Consider how you'll know when you've reached the goal\n• Break larger goals into smaller measurable milestones",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

private fun getSuggestedMeasurements(goalType: GoalType?): List<String> {
    return when (goalType) {
        GoalType.WEIGHT_LOSS -> listOf("Kilograms", "Pounds", "Body Fat %")
        GoalType.MUSCLE_GAIN -> listOf("Kilograms", "Pounds", "Body Measurements")
        GoalType.ENDURANCE -> listOf("Minutes", "Distance (km)", "Heart Rate")
        GoalType.FLEXIBILITY -> listOf("Degrees", "Stretches Completed", "Time Held")
        GoalType.STRENGTH -> listOf("Weight Lifted", "Reps Completed", "Sets Completed")
        GoalType.GENERAL_FITNESS -> listOf("Workouts per Week", "Active Minutes", "Steps")
        null -> listOf("Custom Measurement")
    }
}