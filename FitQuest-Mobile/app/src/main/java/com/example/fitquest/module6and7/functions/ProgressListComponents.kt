package com.example.fitquest.module6and7.functions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import com.example.fitquest.ui.theme.NavBarColor
import com.example.fitquest.ui.theme.TertiaryColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun DayIndicator(day: String, completed: Boolean) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .border(
                width = 1.dp,
                color = TertiaryColor,
                shape = CircleShape
            )
            .background(
                color = if (completed) NavBarColor else Color.LightGray,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.take(1),
            color = if (completed) Color.White else TertiaryColor,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun SetAttendanceGoalDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var newGoal by remember { mutableStateOf(currentGoal) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Weekly Attendance Goal", fontSize = 18.sp) },
        text = {
            Column {
                Text("Choose how many times per week you aim to work out.")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$newGoal times/week")
                    Spacer(Modifier.width(16.dp))
                    Slider(
                        value = newGoal.toFloat(),
                        onValueChange = { newGoal = it.toInt() },
                        valueRange = 1f..7f,
                        steps = 5
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(newGoal) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ScoreCard(
    title: String,
    score: Int,
    modifier: Modifier = Modifier,
    progressColor: Color = NavBarColor,
    titleColor: Color = TertiaryColor
) {
    // clamp and animate progress<testing simple animation>
    val clamped = score.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Progress circle on the left <testing for user clarity>
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .padding(end = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                // background ring<behind  animated ring, testing phase yet>
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.matchParentSize(),
                    color = Color.LightGray.copy(alpha = 0.6f),
                    strokeWidth = 10.dp,
                )
                // animated progress ring
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.matchParentSize(),
                    color = progressColor,
                    strokeWidth = 10.dp,
                )
                // center percentage
                Text(
                    text = "$clamped%",
                    color = titleColor,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Text content to the right <testing for better user clarity>
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = TertiaryColor,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2
                )

                Spacer(Modifier.height(6.dp))

                // Descriptive text based on score<not final yet>
                Text(
                    text = when {
                        clamped >= 90 -> "Excellent"
                        clamped >= 70 -> "Good"
                        clamped >= 40 -> "Getting there"
                        else -> "Room for Improvement"
                    },
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
@Composable
fun WorkoutLogItem(workoutLog: WorkoutLog) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { expanded = !expanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(workoutLog.timestamp)),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TertiaryColor
            )
            Text(
                text = workoutLog.workoutName,
                fontSize = 16.sp,
                color = TertiaryColor
            )

            // Expandable Section
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Completed Exercises",
                        style = MaterialTheme.typography.titleMedium,
                        color = TertiaryColor,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    workoutLog.completedExercises.forEach { exercise ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFF5F5F5)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = exercise.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TertiaryColor,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.Start,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    NavBarColor,
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${exercise.setsCompleted}/${exercise.totalSets} sets",
                                                color = Color.White,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    NavBarColor,
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${exercise.reps} reps",
                                                color = Color.White,
                                                fontSize = 12.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    NavBarColor,
                                                    RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "${exercise.weight} kg",
                                                color = Color.White,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyBarChart(
    modifier: Modifier = Modifier,
    weeklyData: List<Float>,
    maxLabelCount: Int = 5, // number of Y-axis grid lines
    title: String = "Weekly Strength Chart"
) {
    val maxValue = weeklyData.maxOrNull()?.takeIf { it > 0 } ?: 1f
    val weeklyPercentages = weeklyData.map { (it / maxValue * 100f).coerceAtMost(100f) }
    val barColor = NavBarColor
    val weekLabels = weeklyData.indices.map { "Workout ${it + 1}" }

    // Animate bar height changes smoothly
    val animatedValues = weeklyPercentages.map { value ->
        animateFloatAsState(
            targetValue = value,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        ).value
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp, max = 380.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TertiaryColor
            )

            Spacer(Modifier.height(12.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 24.dp, top = 10.dp)
            ) {
                val chartWidth = constraints.maxWidth.toFloat()//Don't change this
                val chartHeight = constraints.maxHeight.toFloat()//Don't change this
                //Chart height and width calculation is for dynamic sizing
                val barCount = weeklyData.size
                val spacePerBar = chartWidth / (barCount * 1.4f)
                val barWidth = spacePerBar * 0.6f
                val gap = spacePerBar * 0.4f

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // horizontal gridlines & Y-axis labels (in %)
                    for (i in 0..maxLabelCount) {
                        val percentage = (i / maxLabelCount.toFloat()) * 100f
                        val y = chartHeight - (percentage / 100f) * chartHeight

                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            start = Offset(0f, y),
                            end = Offset(chartWidth, y),
                            strokeWidth = 1.dp.toPx()
                        )

                        drawContext.canvas.nativeCanvas.apply {
                            drawText(
                                "${percentage.toInt()}%",
                                8.dp.toPx(),
                                y - 4.dp.toPx(),
                                android.graphics.Paint().apply {
                                    color = android.graphics.Color.DKGRAY
                                    textSize = 15f
                                    textAlign = android.graphics.Paint.Align.LEFT
                                }
                            )
                        }
                    }

                    // Draw bars
                    animatedValues.forEachIndexed { index, value ->
                        val normalized = (value / 100f).coerceAtMost(1f)
                        val barHeight = normalized * chartHeight
                        val x = index * (barWidth + gap) + 60.dp.toPx()
                        val y = chartHeight - barHeight

                        // Bar
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(barColor.copy(alpha = 0.85f), barColor)
                            ),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )

                        // Value labels (%)
                        drawContext.canvas.nativeCanvas.apply {
                            drawText(
                                "${value.toInt()}%",
                                x + barWidth / 2f,
                                y - 8.dp.toPx(),
                                android.graphics.Paint().apply {
                                    color = android.graphics.Color.DKGRAY
                                    textSize = 15f
                                    textAlign = android.graphics.Paint.Align.CENTER
                                    isFakeBoldText = true
                                }
                            )

                            // X-axis labels (Workout #)
                            drawText(
                                weekLabels[index],
                                x + barWidth / 2f,
                                chartHeight + 20.dp.toPx(),
                                android.graphics.Paint().apply {
                                    color = android.graphics.Color.GRAY
                                    textSize = 15f
                                    textAlign = android.graphics.Paint.Align.CENTER
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable//Needs improvement after initial drawing of the graph
fun StrengthTrendLineChart(
    modifier: Modifier = Modifier,
    strengthScores: Map<String, Float>,
    title: String = "Strength Progress Trend"
) {
    if (strengthScores.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No data yet",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
        return
    }

    // Sort data by weekId (you can adapt this based on your week format)
    val sortedEntries = strengthScores.toSortedMap()
    val weekLabels = sortedEntries.keys.toList()
    val dataPoints = sortedEntries.values.toList()

    val maxValue = (dataPoints.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val animatedValues = dataPoints.map {
        animateFloatAsState(
            targetValue = it,
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        ).value
    }

    val lineColor = NavBarColor
    val pointColor = TertiaryColor

    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp, max = 340.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TertiaryColor,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                val chartWidth = constraints.maxWidth.toFloat()
                val chartHeight = constraints.maxHeight.toFloat()
                val spacing = with(LocalDensity.current) { 48.dp.toPx() }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val xStep = (chartWidth - spacing * 2) / (animatedValues.size - 1).coerceAtLeast(1)
                    val yScale = (chartHeight - spacing) / maxValue

                    // Draw grid lines (optional)
                    for (i in 0..4) {
                        val y = chartHeight - (i / 4f) * (chartHeight - spacing)
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            start = Offset(spacing, y),
                            end = Offset(chartWidth - spacing, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Draw line path
                    val path = Path()
                    animatedValues.forEachIndexed { index, value ->
                        val x = spacing + xStep * index
                        val y = chartHeight - (value * yScale)
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    drawPath(
                        path = path,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Fill area under curve (optional aesthetic)
                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(spacing + xStep * (animatedValues.size - 1), chartHeight)
                        lineTo(spacing, chartHeight)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(lineColor.copy(alpha = 0.25f), Color.Transparent)
                        )
                    )

                    // Draw data points and labels
                    animatedValues.forEachIndexed { index, value ->
                        val x = spacing + xStep * index
                        val y = chartHeight - (value * yScale)

                        // point
                        drawCircle(color = pointColor, radius = 5.dp.toPx(), center = Offset(x, y))

                        // value label
                        drawContext.canvas.nativeCanvas.drawText(
                            value.toInt().toString(),
                            x,
                            y - 10.dp.toPx(),
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.DKGRAY
                                textSize = 28f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isFakeBoldText = true
                            }
                        )
                    }

                    // X-axis labels
                    weekLabels.forEachIndexed { index, label ->
                        val x = spacing + xStep * index
                        drawContext.canvas.nativeCanvas.drawText(
                            label.takeLast(2), // show last digits (e.g., "W12")
                            x,
                            chartHeight - 4.dp.toPx(),
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.GRAY
                                textSize = 26f
                                textAlign = android.graphics.Paint.Align.CENTER
                            }
                        )
                    }
                }
            }
        }
    }
}


