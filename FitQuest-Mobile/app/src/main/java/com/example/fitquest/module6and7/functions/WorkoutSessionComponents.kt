package com.example.fitquest.module6and7.functions

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor

//Functions for Workout Session Screen
@Composable
fun ExerciseCard(
    exercise: Exercise,
    muscleGroup: String,
    reps: Int,
    weight: Double,
    completedSets: Int,
    onSetChecked: (setIndex: Int, checked: Boolean) -> Unit
) {
    val progress = completedSets.toFloat() / exercise.sets.toFloat()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            //headerrow with title and muscle group label
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = exercise.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TertiaryColor,
                    modifier = Modifier.weight(1f, fill = false)
                )

                //muscle group labvel
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SecondaryColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = exercise.muscleGroup,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            //ICONS for sets reps weightrs
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(icon = Icons.Outlined.Repeat, value = "${exercise.sets}", label = "sets")
                StatItem(icon = Icons.Outlined.FitnessCenter, value = "$reps", label = "reps")
                StatItem(icon = Icons.Outlined.Scale, value = "${weight}kg", label = "")
            }

            Spacer(modifier = Modifier.height(16.dp))

            //progress indicator
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Progress",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TertiaryColor.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "$completedSets / ${exercise.sets}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SecondaryColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                //simple animation progress bar
                val animatedProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(400, easing = FastOutSlowInEasing),
                    label = "progress"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(TertiaryColor.copy(alpha = 0.1f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(SecondaryColor, SecondaryColor.copy(alpha = 0.8f))
                                )
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Set buttons in a clean grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (i in 1..exercise.sets) {
                    val isChecked = i <= completedSets
                    val isNext = i == completedSets + 1
                    val isClickable = isNext || isChecked

                    SetRow(
                        setNumber = i,
                        reps = reps,
                        weight = weight,
                        isChecked = isChecked,
                        isNext = isNext,
                        isClickable = isClickable,
                        onClick = { onSetChecked(i, !isChecked) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatItem(icon: ImageVector, value: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SecondaryColor.copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = if (label.isNotEmpty()) "$value $label" else value,
            fontSize = 14.sp,
            color = TertiaryColor.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun SetRow(
    setNumber: Int,
    reps: Int,
    weight: Double,
    isChecked: Boolean,
    isNext: Boolean,
    isClickable: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isChecked -> SecondaryColor
            isNext -> SecondaryColor.copy(alpha = 0.1f)
            else -> TertiaryColor.copy(alpha = 0.05f)
        },
        animationSpec = tween(300),
        label = "bg_color"
    )

    val borderColor = if (isNext && !isChecked) SecondaryColor.copy(alpha = 0.4f) else Color.Transparent

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isNext && !isChecked) 1.5.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .background(backgroundColor)
            .clickable(enabled = isClickable, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        // Checkbox icon
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    if (isChecked) TertiaryColor.copy(alpha = 0.2f)
                    else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isChecked) Icons.Rounded.Check else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = when {
                    isChecked -> PrimaryColor
                    isNext -> SecondaryColor
                    else -> TertiaryColor.copy(alpha = 0.3f)
                },
                modifier = Modifier.size(if (isChecked) 16.dp else 22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Set info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Set $setNumber",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (isChecked) PrimaryColor else TertiaryColor.copy(alpha = 0.9f)
            )
            Text(
                text = "$reps reps · ${weight}kg",
                fontSize = 12.sp,
                color = if (isChecked) PrimaryColor.copy(alpha = 0.7f) else TertiaryColor.copy(alpha = 0.5f)
            )
        }

        // Status indicator
        if (isChecked) {
            Text(
                text = "Done",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryColor
            )
        } else if (isNext) {
            Text(
                text = "Tap to complete",
                fontSize = 12.sp,
                color = SecondaryColor.copy(alpha = 0.8f)
            )
        }
    }
}
