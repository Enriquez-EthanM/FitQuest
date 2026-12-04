package com.example.fitquest.module6and7.functions
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module6and7.dataclass.CompletedExercise
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.GoldColor
import com.example.fitquest.ui.theme.GoldSurface
import com.example.fitquest.ui.theme.SuccessColor
import com.example.fitquest.ui.theme.SuccessSurface
import com.example.fitquest.ui.theme.SurfaceHigh
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutLogItem(workoutLog: WorkoutLog) {
    var expanded by remember { mutableStateOf(false) }

    val rotationAngle = if (expanded) 180f else 0f

    val dayOfMonth by remember(workoutLog.timestamp) {
        mutableStateOf(SimpleDateFormat("dd", Locale.getDefault()).format(Date(workoutLog.timestamp)))
    }
    val monthShort by remember(workoutLog.timestamp) {
        mutableStateOf(SimpleDateFormat("MMM", Locale.getDefault()).format(Date(workoutLog.timestamp)).uppercase())
    }
    val dayOfWeek by remember(workoutLog.timestamp) {
        mutableStateOf(SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(workoutLog.timestamp)))
    }

    val totalExercises by remember(workoutLog.completedExercises) { mutableStateOf(workoutLog.completedExercises.size) }
    val totalSetsCompleted by remember(workoutLog.completedExercises) {
        mutableStateOf(workoutLog.completedExercises.sumOf { it.setsCompleted })
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column {
            //header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                //date
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(SurfaceRaised, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = dayOfMonth,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TertiaryColor
                    )
                    Text(
                        text = monthShort,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AccentColor
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                //workout info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workoutLog.workoutName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TertiaryColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$dayOfWeek · $totalExercises exercises · $totalSetsCompleted sets",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                //expand icon
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = TextSecondary,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(rotationAngle)
                )
            }

            if (expanded) {
               //fade in animation
                val alphaAnim by animateFloatAsState(
                    targetValue = 1f,
                    animationSpec = tween(150),
                    label = "fade_in"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TertiaryColor.copy(alpha = 0.03f))
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 8.dp)
                        .alpha(alphaAnim)
                ) {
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
                            color = TertiaryColor
                        )
                        Text(
                            text = "$totalExercises total",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    //exercise list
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
    val completionRatio by remember(exercise) {
        mutableStateOf(exercise.setsCompleted.toFloat() / exercise.totalSets.toFloat())
    }
    val isFullyCompleted by remember(exercise) {
        mutableStateOf(exercise.setsCompleted == exercise.totalSets)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceRaised, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Completion indicator
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    color = if (isFullyCompleted) SuccessSurface
                    else GoldSurface,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isFullyCompleted) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint = SuccessColor,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = "${(completionRatio * 100).toInt()}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldColor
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
                // StatChips are lightweight but can be optimized with remember for text/icon
                StatChip(
                    text = remember(exercise) { "${exercise.setsCompleted}/${exercise.totalSets}" },
                    icon = Icons.Outlined.Repeat
                )
                StatChip(
                    text = remember(exercise) { "${exercise.reps} reps" },
                    icon = Icons.Outlined.FitnessCenter
                )
                StatChip(
                    text = remember(exercise) { "${exercise.weight}kg" },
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
            .background(SurfaceHigh, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = TertiaryColor
        )
    }
}