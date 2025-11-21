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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.module6and7.dataclass.Workout
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor

@Composable
fun ExerciseTable(exerciseList: List<Exercise>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        val nameWeight = 0.50f
        val setsWeight = 0.15f
        val repsWeight = 0.15f
        val weightWeight = 0.20f
        Column(modifier = Modifier.padding(12.dp)) {
            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Name", modifier = Modifier.weight(nameWeight), fontWeight = FontWeight.SemiBold, color = TertiaryColor)
                Text("Sets", modifier = Modifier.weight(setsWeight), fontWeight = FontWeight.SemiBold, color = TertiaryColor)
                Text("Reps", modifier = Modifier.weight(repsWeight), fontWeight = FontWeight.SemiBold, color = TertiaryColor)
                Text("Weight", modifier = Modifier.weight(weightWeight), fontWeight = FontWeight.SemiBold, color = TertiaryColor)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Table Content
            exerciseList.forEachIndexed { index, exercise ->
                val backgroundColor = if (index % 2 == 0) Color(0xFFF9F9F9) else Color(0xFFFFFFFF)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(backgroundColor)
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(exercise.name, modifier = Modifier.weight(nameWeight), color = TertiaryColor)
                    Text(exercise.sets.toString(), modifier = Modifier.weight(setsWeight), textAlign = TextAlign.Center, color = TertiaryColor)
                    Text(exercise.reps.toString(), modifier = Modifier.weight(repsWeight), textAlign = TextAlign.Center, color = TertiaryColor)
                    Text("${exercise.weight}", modifier = Modifier.weight(weightWeight), textAlign = TextAlign.Center, color = TertiaryColor, fontSize = 14.sp)
                }
            }

            if (exerciseList.isEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "No exercises added yet.",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun EditableExerciseTable(
    exerciseList: MutableList<Exercise>,
    onExerciseChange: (List<Exercise>) -> Unit
) {
    val nameWeight = 0.35f      // Reduced name width
    val setsWeight = 0.15f
    val repsWeight = 0.15f
    val weightWeight = 0.15f
    val deleteWeight = 0.10f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),  // Reduced vertical padding
        shape = RoundedCornerShape(8.dp), // Smaller corner radius
        elevation = CardDefaults.cardElevation(2.dp), // Reduced elevation
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(8.dp)) { // Reduced padding
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp), // Reduced vertical padding
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Name",
                    modifier = Modifier.weight(nameWeight),
                    fontWeight = FontWeight.SemiBold,
                    color = TertiaryColor,
                    fontSize = 12.sp // Smaller font size
                )
                Text("Sets",
                    modifier = Modifier.weight(setsWeight),
                    fontWeight = FontWeight.SemiBold,
                    color = TertiaryColor,
                    fontSize = 12.sp
                )
                Text("Reps",
                    modifier = Modifier.weight(repsWeight),
                    fontWeight = FontWeight.SemiBold,
                    color = TertiaryColor,
                    fontSize = 12.sp
                )
                Text("Kg",
                    modifier = Modifier.weight(weightWeight),
                    fontWeight = FontWeight.SemiBold,
                    color = TertiaryColor,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.weight(deleteWeight))
            }

            Spacer(modifier = Modifier.height(2.dp))

            exerciseList.forEachIndexed { index, exercise ->
                val backgroundColor = if (index % 2 == 0) Color(0xFFF9F9F9) else Color(0xFFFFFFFF)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(backgroundColor)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CustomOutlinedTextField(
                        value = exercise.name,
                        onValueChange = {
                            exerciseList[index] = exercise.copy(name = it)
                            onExerciseChange(exerciseList.toList())
                        },
                        label = "",
                        modifier = Modifier
                            .weight(nameWeight)
                            .padding(end = 2.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                    CustomOutlinedTextField(
                        value = exercise.sets.toString(),
                        onValueChange = {
                            val sets = it.toIntOrNull() ?: 0
                            exerciseList[index] = exercise.copy(sets = sets)
                            onExerciseChange(exerciseList.toList())
                        },
                        label = "",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(setsWeight)
                            .padding(horizontal = 2.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                    CustomOutlinedTextField(
                        value = exercise.reps.toString(),
                        onValueChange = {
                            val reps = it.toIntOrNull() ?: 0
                            exerciseList[index] = exercise.copy(reps = reps)
                            onExerciseChange(exerciseList.toList())
                        },
                        label = "",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(repsWeight)
                            .padding(horizontal = 2.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                    CustomOutlinedTextField(
                        value = exercise.weight.toString(),
                        onValueChange = {
                            val weight = it.toIntOrNull() ?: 0
                            exerciseList[index] = exercise.copy(weight = weight)
                            onExerciseChange(exerciseList.toList())
                        },
                        label = "",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(weightWeight)
                            .padding(horizontal = 2.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                    )
                    IconButton(
                        onClick = {
                            exerciseList.removeAt(index)
                            onExerciseChange(exerciseList.toList())
                        },
                        modifier = Modifier
                            .weight(deleteWeight)
                            .size(24.dp) // Smaller icon button
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete exercise",
                            tint = Color.Red,
                            modifier = Modifier.size(16.dp) // Smaller icon
                        )
                    }
                }
            }

            if (exerciseList.isEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "No exercises added yet.",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun WorkoutItem(
    workout: Workout,
    navController: NavHostController,
    modifier: Modifier = Modifier,
    workoutViewModel: WorkoutViewModel
) {
    Text(
        text = workout.name,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = TertiaryColor,
        modifier = Modifier
            .padding(16.dp)
            .clickable {
                workoutViewModel.selectWorkout(workout)
                navController.navigate(Screens.DetailWorkout.screen)
            }
    )
}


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
            // Header row with title and muscle group chip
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

                // Muscle group as a subtle chip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SecondaryColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = muscleGroup,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats row with icons
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatItem(icon = Icons.Outlined.Repeat, value = "${exercise.sets}", label = "sets")
                StatItem(icon = Icons.Outlined.FitnessCenter, value = "$reps", label = "reps")
                StatItem(icon = Icons.Outlined.Scale, value = "${weight}kg", label = "")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress indicator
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

                // Animated progress bar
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
                    isChecked -> TertiaryColor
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
                color = if (isChecked) TertiaryColor else TertiaryColor.copy(alpha = 0.9f)
            )
            Text(
                text = "$reps reps · ${weight}kg",
                fontSize = 12.sp,
                color = if (isChecked) TertiaryColor.copy(alpha = 0.7f) else TertiaryColor.copy(alpha = 0.5f)
            )
        }

        // Status indicator
        if (isChecked) {
            Text(
                text = "Done",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TertiaryColor.copy(alpha = 0.8f)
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

