package com.example.fitquest.module6and7.functions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.graphics.Color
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
import com.example.fitquest.module6and7.dataclass.WorkoutLog
import com.example.fitquest.ui.theme.NavBarColor
import com.example.fitquest.ui.theme.TertiaryColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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


@OptIn(ExperimentalMaterial3Api::class)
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
fun WorkoutItem(workout: Workout, navController: NavHostController) {
    Text(
        text = workout.name,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = TertiaryColor,
        modifier = Modifier
            .padding(16.dp)
            .clickable {
                navController.currentBackStackEntry?.savedStateHandle?.set("workouts", workout)
                navController.navigate(Screens.DetailWorkout.screen)
            }
    )
}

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
        title = { Text("Set Weekly Attendance Goal") },
        text = {
            Column {
                Text("Choose how many times per week you aim to work out.")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Goal: $newGoal times/week")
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
fun AttendanceRateCard(attendanceRate: Int) {
    Card(
        modifier = Modifier
            .padding(14.dp)
            .size(165.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {//Cave man implementation of visualizing attendance
            Box(contentAlignment = Alignment.Center) { // Background grey circle
                CircularProgressIndicator(
                    progress = 1f,
                    strokeWidth = 10.dp,
                    modifier = Modifier.size(100.dp),
                    color = Color.LightGray
                )
                CircularProgressIndicator(// Progress circle
                    progress = { attendanceRate / 100f },
                    strokeWidth = 10.dp,
                    modifier = Modifier.size(100.dp),
                    color = NavBarColor
                )
                Text(
                    text = "$attendanceRate%",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TertiaryColor
                    )
                )
            }

            Text(
                text = "Attendance Score",
                style = MaterialTheme.typography.bodyLarge,
                color = TertiaryColor,
                fontSize = 13.sp
            )
        }
    }
}


@Composable
fun StrengthScoreCard(strengthScore: Int){
    Card(
        modifier = Modifier
            .padding(14.dp)
            .size(165.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {//Cave man implementation of visualizing attendance
            Box(contentAlignment = Alignment.Center) { // Background grey circle
                CircularProgressIndicator(
                    progress = 1f,
                    strokeWidth = 10.dp,
                    modifier = Modifier.size(100.dp),
                    color = Color.LightGray
                )
                CircularProgressIndicator(// Progress circle
                    progress = { strengthScore / 100f },
                    strokeWidth = 10.dp,
                    modifier = Modifier.size(100.dp),
                    color = NavBarColor
                )
                Text(
                    text = "$strengthScore%",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TertiaryColor
                    )
                )
            }

            Text(
                text = "Strength Score",
                style = MaterialTheme.typography.bodyLarge,
                color = TertiaryColor,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun ScoreCard(
    title: String,
    score: Int,
    modifier: Modifier = Modifier,
    progressColor: Color = NavBarColor,
    titleColor: Color = TertiaryColor
) {
    Card(
        modifier = modifier
            .padding(14.dp)
            .size(165.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = 1f,
                    strokeWidth = 10.dp,
                    modifier = Modifier.size(100.dp),
                    color = Color.LightGray
                )
                CircularProgressIndicator(
                    progress = { score / 100f },
                    strokeWidth = 10.dp,
                    modifier = Modifier.size(100.dp),
                    color = progressColor
                )
                Text(
                    text = "$score%",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = titleColor,
                fontSize = 13.sp
            )
        }
    }
}

//TODO CONSISTENCY SCORE CARD AND PLATEAU DETECTION CARD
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
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    workoutLog.completedExercises.forEach { exercise ->
                        Text(
                            text = "• ${exercise.name}: ${exercise.setsCompleted}/${exercise.totalSets} sets, ${exercise.reps} reps at ${exercise.weight} kg",
                            fontSize = 14.sp,
                            color = TertiaryColor
                        )
                    }
                }
            }
        }
    }
}