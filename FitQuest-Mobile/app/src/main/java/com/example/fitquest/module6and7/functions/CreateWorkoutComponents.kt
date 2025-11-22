package com.example.fitquest.module6and7.functions

import android.content.Context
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.DaySelector
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.White

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = SecondaryColor)
    }
}

@Composable
fun WorkoutNameField(value: String, onValueChange: (String) -> Unit) {
    CustomOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = "Workout Name"
    )
}

@Composable
fun DaySelectorSection(
    selectedDays: MutableList<String>,
    onDaysSelected: (List<String>) -> Unit,
    onInvalidSelection: (() -> Unit)? = null
) {
    val context = LocalContext.current
    DaySelector(
        selectedDays = selectedDays,
        onDaysSelected = { updatedDays ->
            if (updatedDays.isEmpty()) {
                onInvalidSelection?.invoke() ?: showToast(context, "Please select at least one day")
            } else {
                onDaysSelected(updatedDays)
            }
        }
    )
}

@Composable
fun WorkoutDescriptionField(value: String, onValueChange: (String) -> Unit) {
    CustomOutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = "Description",
        maxLines = 5,
    )
}

@Composable
fun ExerciseInputCard(
    exerciseName: String,
    exerciseSet: String,
    exerciseRep: String,
    exerciseWeight: String,
    muscleGroup: String,
    onMuscleGroupChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onSetChange: (String) -> Unit,
    onRepChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onAddExercise: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
    ) {

        var showDialog by remember { mutableStateOf(false) }

        Column(modifier = Modifier.padding(12.dp)) {

            CustomOutlinedTextField(
                value = exerciseName,
                onValueChange = onNameChange,
                label = "Exercise Name"
            )

            Spacer(modifier = Modifier.height(12.dp))

            CustomOutlinedTextField(
                value = muscleGroup,
                onValueChange = {},
                label = "Muscle Group",
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomOutlinedTextField(
                    value = exerciseSet,
                    onValueChange = onSetChange,
                    label = "Sets",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                CustomOutlinedTextField(
                    value = exerciseRep,
                    onValueChange = onRepChange,
                    label = "Reps",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                CustomOutlinedTextField(
                    value = exerciseWeight,
                    onValueChange = onWeightChange,
                    label = "Weight",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onAddExercise,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SecondaryColor,
                    contentColor = White
                )
            ) {
                Text("Add Exercise")
            }

            if (showDialog) {
                Dialog(
                    onDismissRequest = { showDialog = false },
                ) {
                    val groups = listOf(
                        "Back", "Chest", "Arms", "Legs", "Shoulders"
                    )

                    Card(//Change dialog UI Later
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ){
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Select Muscle Group",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            groups.forEach { group ->
                                Text(
                                    text = group,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onMuscleGroupChange(group)
                                            showDialog = false
                                        }
                                        .padding(vertical = 14.dp),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CreateWorkoutButton(
    name: String,
    description: String,
    selectedDays: List<String>,
    exerciseList: List<Exercise>,
    user: User,
    context: Context,
    onCreateClicked: () -> Unit
) {
    Surface(
        modifier = Modifier
            .wrapContentWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .height(48.dp)
            .clickable { onCreateClicked() },
        color = SecondaryColor,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add Workout",
                tint = White,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = "Create Workout",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = White
                )
            )
        }
    }
}