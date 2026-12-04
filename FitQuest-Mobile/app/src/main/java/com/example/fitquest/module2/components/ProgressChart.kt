package com.example.fitquest.module2.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module2.dataclass.GoalProgress
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.TextSecondary
import kotlin.math.max

@Composable
fun ProgressChart(
    progressList: List<GoalProgress>,
    targetValue: Double,
    modifier: Modifier = Modifier
) {
    if (progressList.isEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No progress data available",
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Column(modifier = modifier) {
        // Chart
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            drawProgressChart(
                progressList = progressList,
                targetValue = targetValue,
                canvasWidth = size.width,
                canvasHeight = size.height
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            LegendItem(color = SecondaryColor, label = "Progress")
            LegendItem(color = TextSecondary, label = "Target")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, androidx.compose.foundation.shape.CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary
        )
    }
}

private fun DrawScope.drawProgressChart(
    progressList: List<GoalProgress>,
    targetValue: Double,
    canvasWidth: Float,
    canvasHeight: Float
) {
    if (progressList.isEmpty()) return

    val padding = 40f
    val chartWidth = canvasWidth - (padding * 2)
    val chartHeight = canvasHeight - (padding * 2)

    val maxValue = max(targetValue, progressList.maxOf { it.value })
    val minValue = progressList.minOf { it.value }.coerceAtMost(0.0)
    val valueRange = maxValue - minValue

    if (valueRange <= 0) return

    // Draw target line
    val targetY = padding + chartHeight - (((targetValue - minValue) / valueRange) * chartHeight).toFloat()
    drawLine(
        color = TextSecondary.copy(alpha = 0.6f),
        start = Offset(padding, targetY),
        end = Offset(padding + chartWidth, targetY),
        strokeWidth = 2.dp.toPx(),
        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 5f))
    )

    // Draw progress line
    if (progressList.size > 1) {
        val path = Path()
        val points = progressList.mapIndexed { index, progress ->
            val x = padding + (index.toFloat() / (progressList.size - 1)) * chartWidth
            val y = padding + chartHeight - (((progress.value - minValue) / valueRange) * chartHeight).toFloat()
            Offset(x, y)
        }

        path.moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            path.lineTo(points[i].x, points[i].y)
        }

        drawPath(
            path = path,
            color = SecondaryColor,
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw progress points
        points.forEach { point ->
            drawCircle(
                color = AccentColor,
                radius = 4.dp.toPx(),
                center = point
            )
        }
    }
}