package com.example.fitquest.helpers

import android.content.Context
import android.icu.text.SimpleDateFormat
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import java.util.Date
import java.util.Locale


fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).apply {
        view?.findViewById<ImageView>(android.R.id.icon)?.visibility = View.GONE
    }.show()
}

@Composable
fun DaySelector(
    selectedDays: List<String>,
    onDaysSelected: (List<String>) -> Unit,
    fontsize: TextUnit = 14.sp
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
                DayButton(
                    abbreviation = abbreviation,
                    fullDay = fullDay,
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
private fun DayButton(
    abbreviation: String,
    fullDay: String,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) SecondaryColor else Color.Transparent,
        animationSpec = tween(200),
        label = "bg_anim"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) PrimaryColor else TertiaryColor.copy(alpha = 0.6f),
        animationSpec = tween(200),
        label = "content_anim"
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "scale_anim"
    )

    Box(
        modifier = Modifier
            .size(40.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(
                width = if (isSelected) 0.dp else 1.5.dp,
                color = if (isSelected) Color.Transparent else TertiaryColor.copy(alpha = 0.15f),
                shape = CircleShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(bounded = true, radius = 20.dp),
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = abbreviation,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

//helper for formating days
fun formatSelectedDays(days: List<String>): String {
    val orderedDays = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val sorted = days.sortedBy { orderedDays.indexOf(it) }

    return when {
        sorted.size == 7 -> "Every day"
        sorted.size == 5 && sorted.containsAll(listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")) -> "Weekdays"
        sorted.size == 2 && sorted.containsAll(listOf("Saturday", "Sunday")) -> "Weekends"
        sorted.size <= 3 -> sorted.joinToString(", ")
        else -> "${sorted.size} days selected"
    }
}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(Date(millis))
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String = "",
    selectedDate: String,
    onDateSelected: (Long) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    OutlinedTextField(
        value = selectedDate,
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = { showDatePicker = !showDatePicker },)
            {
                Icon(Icons.Default.DateRange, contentDescription = "Select date")
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SecondaryColor,
            unfocusedBorderColor = SecondaryColor,
            focusedLabelColor = TertiaryColor,
            unfocusedLabelColor = TertiaryColor
        )
    )

    if (showDatePicker) {
        Popup(
            alignment = Alignment.Center,
            onDismissRequest = { showDatePicker = false }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(4.dp, RoundedCornerShape(8.dp))
                    .background(PrimaryColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            showDatePicker = false
                            datePickerState.selectedDateMillis?.let { onDateSelected(it) }
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

@Composable
fun CustomOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    maxLines: Int = 1,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null,
    height: Int = 54
) {
    val borderColor = SecondaryColor

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        textStyle = textStyle.copy(color = SecondaryColor),
        keyboardOptions = keyboardOptions,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        modifier = modifier
            .height(height.dp)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        decorationBox = { innerTextField ->
            Row(verticalAlignment = Alignment.CenterVertically) {

                if (leadingIcon != null) {
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        leadingIcon()
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Label shown only when empty
                    if (value.isEmpty()) {
                        Text(
                            text = label,
                            color = SecondaryColor.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }

                    innerTextField()
                }
            }
        }
    )
}


//
//fun getCurrentWeekId(): String {
//    val calendar = Calendar.getInstance()
//    val week = calendar.get(Calendar.WEEK_OF_YEAR)
//    val year = calendar.get(Calendar.YEAR)
//    return "$year-W$week"
//}
//
//fun getWeekIdFromTimestamp(timestamp: Long): String {
//    val calendar = Calendar.getInstance()
//    calendar.timeInMillis = timestamp
//    val week = calendar.get(Calendar.WEEK_OF_YEAR)
//    val year = calendar.get(Calendar.YEAR)
//    return "$year-W$week"
//}