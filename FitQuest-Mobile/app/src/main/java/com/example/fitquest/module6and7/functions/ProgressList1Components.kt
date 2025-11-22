package com.example.fitquest.module6and7.functions

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.ui.theme.NavBarColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import org.chromium.base.Flag
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeeklyAttendanceSection(
    completedDaysThisWeek: List<String>,
    attendanceGoal: Int,
    onEditGoalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val daysOfWeek = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val completedCount = completedDaysThisWeek.size
    val progressPercent = (completedCount.toFloat() / attendanceGoal.toFloat() * 100).coerceAtMost(100f)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Attendance",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TertiaryColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$completedCount of $attendanceGoal day goal",
                        fontSize = 13.sp,
                        color = TertiaryColor.copy(alpha = 0.6f)
                    )
                }

                // Goal edit chip
                Surface(
                    onClick = onEditGoalClick,
                    shape = RoundedCornerShape(10.dp),
                    color = SecondaryColor.copy(alpha = 0.1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = null,
                            tint = SecondaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$attendanceGoal days",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SecondaryColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Day indicators row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TertiaryColor.copy(alpha = 0.04f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                daysOfWeek.forEach { day ->
                    DayIndicatorWithLabel(
                        day = day,
                        completed = completedDaysThisWeek.contains(day)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar toward goal
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Goal Progress",
                        fontSize = 12.sp,
                        color = TertiaryColor.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "${progressPercent.toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (completedCount >= attendanceGoal) SecondaryColor else TertiaryColor.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Animated progress bar
                val animatedProgress by animateFloatAsState(
                    targetValue = progressPercent / 100f,
                    animationSpec = tween(600, easing = FastOutSlowInEasing),
                    label = "progress"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(TertiaryColor.copy(alpha = 0.1f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        SecondaryColor,
                                        SecondaryColor.copy(alpha = 0.8f)
                                    )
                                )
                            )
                    )
                }

                // Goal achieved message
                if (completedCount >= attendanceGoal) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SecondaryColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = SecondaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Goal achieved! Great work! 🎉",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SecondaryColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayIndicator(
    day: String,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (completed) SecondaryColor else TertiaryColor.copy(alpha = 0.08f),
        animationSpec = tween(300),
        label = "bg_anim"
    )
    val contentColor by animateColorAsState(
        targetValue = if (completed) PrimaryColor else TertiaryColor.copy(alpha = 0.5f),
        animationSpec = tween(300),
        label = "content_anim"
    )
    val scale by animateFloatAsState(
        targetValue = if (completed) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "scale_anim"
    )

    Box(
        modifier = modifier
            .size(38.dp)
            .scale(scale)
            .shadow(
                elevation = if (completed) 4.dp else 0.dp,
                shape = CircleShape,
                ambientColor = SecondaryColor.copy(alpha = 0.3f),
                spotColor = SecondaryColor.copy(alpha = 0.3f)
            )
            .background(backgroundColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (completed) {
            // Show checkmark for completed days
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Completed",
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
        } else {
            // Show day letter for incomplete days
            Text(
                text = day.take(1).uppercase(),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

//lavbeled day indicator
@Composable
fun DayIndicatorWithLabel(
    day: String,
    completed: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (completed) SecondaryColor else TertiaryColor.copy(alpha = 0.08f),
        animationSpec = tween(300),
        label = "bg_anim"
    )
    val contentColor by animateColorAsState(
        targetValue = if (completed) PrimaryColor else TertiaryColor.copy(alpha = 0.4f),
        animationSpec = tween(300),
        label = "content_anim"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Day circle
        Box(
            modifier = Modifier
                .size(34.dp)
                .shadow(
                    elevation = if (completed) 4.dp else 0.dp,
                    shape = CircleShape,
                    ambientColor = SecondaryColor.copy(alpha = 0.3f),
                    spotColor = SecondaryColor.copy(alpha = 0.3f)
                )
                .background(backgroundColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Text(
                    text = day.take(1).uppercase(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        //
        Text(
            text = day.take(3),
            fontSize = 10.sp,
            color = if (completed) SecondaryColor else TertiaryColor.copy(alpha = 0.4f),
            fontWeight = if (completed) FontWeight.Medium else FontWeight.Normal
        )
    }
}

//week view
@Composable
fun WeekProgressIndicator(
    completedDays: List<String>, // e.g., ["Monday", "Wednesday"]
    modifier: Modifier = Modifier
) {
    val daysOfWeek = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "This Week",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TertiaryColor.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(TertiaryColor.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            daysOfWeek.forEach { day ->
                DayIndicator(
                    day = day,
                    completed = completedDays.contains(day)
                )
            }
        }

        //summary
        val completedCount = completedDays.size
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$completedCount of 7 days",
                fontSize = 13.sp,
                color = TertiaryColor.copy(alpha = 0.6f)
            )
            Text(
                text = "${(completedCount * 100 / 7)}% complete",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = SecondaryColor
            )
        }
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
            )  {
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

@Composable
fun MuscleSpiderChart(
    muscleScores: Map<String, Float>,
    modifier: Modifier = Modifier,
    title: String = "Strength Distribution",
    primaryColor: Color = SecondaryColor,
    backgroundColor: Color = Color.White
) {
    val labels = listOf("Back", "Chest", "Arms", "Shoulders", "Legs")
    val orderedValues = labels.map { muscleScores[it] ?: 0f }

    val animatedValues = orderedValues.map { target ->
        animateFloatAsState(
            targetValue = target.coerceIn(0f, 100f),
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            label = "muscle_anim"
        ).value
    }

    val labelPaint = remember {
        android.graphics.Paint().apply {
            color = Color.Black.toArgb()
            textSize = 28f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT
            isAntiAlias = true
        }
    }
    val valuePaint = remember {
        android.graphics.Paint().apply {
            color = Color.Gray.toArgb()
            textSize = 26f
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ){
        Column(
            modifier = modifier
                .background(backgroundColor, RoundedCornerShape(24.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = title,
                fontSize = 20.sp,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.Black.copy(alpha = 0.85f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension / 2.8f  // Smaller to give labels more room
                val angleStep = (2 * PI / labels.size).toFloat()
                val minFraction = 0.12f

                fun scaledRadius(percent: Float) =
                    if (percent <= 0f) 0f else maxRadius * (percent / 100f).coerceAtLeast(minFraction)

                fun pointAt(index: Int, percent: Float): Offset {
                    val angle = angleStep * index - PI.toFloat() / 2
                    return Offset(
                        x = center.x + scaledRadius(percent) * cos(angle),
                        y = center.y + scaledRadius(percent) * sin(angle)
                    )
                }

                //web rings
                listOf(20f, 40f, 60f, 80f, 100f).forEach { level ->
                    val path = Path().apply {
                        moveTo(pointAt(0, level).x, pointAt(0, level).y)
                        for (i in 1 until labels.size) lineTo(pointAt(i, level).x, pointAt(i, level).y)
                        close()
                    }
                    drawPath(
                        path,
                        color = Color.Black.copy(alpha = if (level == 100f) 0.15f else 0.06f),
                        style = Stroke(if (level == 100f) 2f else 1.2f)
                    )
                }

                // Axis lines
                for (i in labels.indices) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.1f),
                        start = center,
                        end = pointAt(i, 100f),
                        strokeWidth = 1f
                    )
                }

                //data polygon
                val dataPoints = List(labels.size) { i -> pointAt(i, animatedValues[i]) }
                val dataPath = Path().apply {
                    moveTo(dataPoints[0].x, dataPoints[0].y)
                    for (i in 1 until dataPoints.size) lineTo(dataPoints[i].x, dataPoints[i].y)
                    close()
                }

                //gradient fill
                drawPath(
                    path = dataPath,
                    brush = Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.5f), primaryColor.copy(alpha = 0.2f)),
                        center = center,
                        radius = maxRadius
                    )
                )

                //outlein
                drawPath(
                    path = dataPath,
                    color = primaryColor,
                    style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // glwoing nodes
                dataPoints.forEach { pt ->
                    drawCircle(color = primaryColor.copy(alpha = 0.3f), radius = 10f, center = pt)
                    drawCircle(color = primaryColor, radius = 6f, center = pt)
                    drawCircle(color = Color.White, radius = 2.5f, center = pt)
                }

                val labelRadius = maxRadius * 1.35f
                labels.forEachIndexed { i, label ->
                    val angle = angleStep * i - PI.toFloat() / 2
                    val labelPos = Offset(
                        x = center.x + labelRadius * cos(angle),
                        y = center.y + labelRadius * sin(angle)
                    )
                    val value = animatedValues[i].toInt()

                    val verticalAdjust = when {
                        i == 0 -> -12f      // top la el
                        i == 2 || i == 3 -> 8f  // botom labels
                        else -> 0f
                    }

                    drawContext.canvas.nativeCanvas.apply {
                        drawText(label, labelPos.x, labelPos.y + verticalAdjust, labelPaint)
                        drawText("$value%", labelPos.x, labelPos.y + verticalAdjust + 28f, valuePaint)
                    }
                }
            }
        }
    }
}
