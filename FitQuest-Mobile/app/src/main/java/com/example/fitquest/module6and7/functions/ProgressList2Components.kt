package com.example.fitquest.module6and7.functions
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module6and7.dataclass.CompletedExercise
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutLogItem(workoutLog: WorkoutLog) {
    var expanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(300),
        label = "chevron_rotation"
    )

    val dateFormatted = remember(workoutLog.timestamp) {
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(workoutLog.timestamp))
    }
    val dayOfWeek = remember(workoutLog.timestamp) {
        SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(workoutLog.timestamp))
    }

    // Calculate summary stats
    val totalExercises = workoutLog.completedExercises.size
    val totalSetsCompleted = workoutLog.completedExercises.sumOf { it.setsCompleted }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Header - always visible
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(SecondaryColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = SimpleDateFormat("dd", Locale.getDefault()).format(Date(workoutLog.timestamp)),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryColor
                    )
                    Text(
                        text = SimpleDateFormat("MMM", Locale.getDefault()).format(Date(workoutLog.timestamp)).uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryColor.copy(alpha = 0.8f)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Workout info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workoutLog.workoutName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TertiaryColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$dayOfWeek · $totalExercises exercises · $totalSetsCompleted sets",
                        fontSize = 13.sp,
                        color = TertiaryColor.copy(alpha = 0.6f)
                    )
                }

                // Expand indicator
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = TertiaryColor.copy(alpha = 0.4f),
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotationAngle)
                )
            }

            // Expandable content
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(300)) + fadeIn(),
                exit = shrinkVertically(animationSpec = tween(300)) + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFAFAFA))
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp)
                ) {
                    // Section header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Exercises",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TertiaryColor.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "${workoutLog.completedExercises.size} total",
                            fontSize = 12.sp,
                            color = TertiaryColor.copy(alpha = 0.5f)
                        )
                    }

                    // Exercise list
                    workoutLog.completedExercises.forEachIndexed { index, exercise ->
                        ExerciseLogRow(exercise = exercise)
                        if (index < workoutLog.completedExercises.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseLogRow(exercise: CompletedExercise) {
    val completionRatio = exercise.setsCompleted.toFloat() / exercise.totalSets.toFloat()
    val isFullyCompleted = exercise.setsCompleted == exercise.totalSets

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Completion indicator
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = if (isFullyCompleted) SecondaryColor.copy(alpha = 0.15f)
                    else Color(0xFFFFF3E0),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isFullyCompleted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint = SecondaryColor,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = "${(completionRatio * 100).toInt()}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF9800)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Exercise details
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = exercise.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TertiaryColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatChip(
                    text = "${exercise.setsCompleted}/${exercise.totalSets}",
                    icon = Icons.Outlined.Repeat
                )
                StatChip(
                    text = "${exercise.reps} reps",
                    icon = Icons.Outlined.FitnessCenter
                )
                StatChip(
                    text = "${exercise.weight}kg",
                    icon = Icons.Outlined.Scale
                )
            }
        }
    }
}

@Composable
private fun StatChip(text: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(TertiaryColor.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TertiaryColor.copy(alpha = 0.6f),
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = TertiaryColor.copy(alpha = 0.8f)
        )
    }
}