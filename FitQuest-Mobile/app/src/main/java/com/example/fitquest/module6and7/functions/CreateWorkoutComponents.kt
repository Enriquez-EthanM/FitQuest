package com.example.fitquest.module6and7.functions

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.DaySelector
import com.example.fitquest.helpers.showToast
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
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
    var showDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(SecondaryColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        tint = SecondaryColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Add Exercise",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TertiaryColor
                    )
                    Text(
                        text = "Fill in the details below",
                        fontSize = 12.sp,
                        color = TertiaryColor.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Exercise name
            CustomOutlinedTextField(
                value = exerciseName,
                onValueChange = onNameChange,
                label = "Exercise Name"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Muscle group selector with icon
            Surface(
                onClick = { showDialog = true },
                shape = RoundedCornerShape(12.dp),
                color = if (muscleGroup.isEmpty())
                    TertiaryColor.copy(alpha = 0.05f)
                else SecondaryColor.copy(alpha = 0.1f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.FitnessCenter,
                            contentDescription = null,
                            tint = if (muscleGroup.isEmpty())
                                TertiaryColor.copy(alpha = 0.4f)
                            else SecondaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = muscleGroup.ifEmpty { "Select Muscle Group" },
                            fontSize = 15.sp,
                            color = if (muscleGroup.isEmpty())
                                TertiaryColor.copy(alpha = 0.5f)
                            else TertiaryColor
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = TertiaryColor.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats row with labels
            Text(
                text = "Exercise Details",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TertiaryColor.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatInputField(
                    value = exerciseSet,
                    onValueChange = onSetChange,
                    label = "Sets",
                    icon = Icons.Outlined.Repeat,
                    modifier = Modifier.weight(1f)
                )
                StatInputField(
                    value = exerciseRep,
                    onValueChange = onRepChange,
                    label = "Reps",
                    icon = Icons.Outlined.FitnessCenter,
                    modifier = Modifier.weight(1f)
                )
                StatInputField(
                    value = exerciseWeight,
                    onValueChange = onWeightChange,
                    label = "Weight (kg)",
                    icon = Icons.Outlined.Scale,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add button with icon
            Button(
                onClick = onAddExercise,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SecondaryColor,
                    contentColor = PrimaryColor
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Exercise",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    //muscle group dialog
    if (showDialog) {
        MuscleGroupDialog(
            selectedGroup = muscleGroup,
            onGroupSelected = { group ->
                onMuscleGroupChange(group)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun StatInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TertiaryColor.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = TertiaryColor.copy(alpha = 0.6f)
            )
        }
        CustomOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = "",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun MuscleGroupDialog(
    selectedGroup: String,
    onGroupSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val muscleGroups = listOf(
        "Back" to Icons.Outlined.FitnessCenter,
        "Chest" to Icons.Outlined.FitnessCenter,
        "Arms" to Icons.Outlined.FitnessCenter,
        "Legs" to Icons.Outlined.FitnessCenter,
        "Shoulders" to Icons.Outlined.FitnessCenter
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Dialog header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Select Muscle Group",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TertiaryColor
                        )
                        Text(
                            text = "Choose the primary muscle",
                            fontSize = 13.sp,
                            color = TertiaryColor.copy(alpha = 0.6f)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .background(TertiaryColor.copy(alpha = 0.08f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = TertiaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Muscle group options
                muscleGroups.forEach { (group, icon) ->
                    val isSelected = group == selectedGroup

                    Surface(
                        onClick = { onGroupSelected(group) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected)
                            SecondaryColor.copy(alpha = 0.15f)
                        else TertiaryColor.copy(alpha = 0.05f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            if (isSelected)
                                                SecondaryColor.copy(alpha = 0.2f)
                                            else TertiaryColor.copy(alpha = 0.1f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) SecondaryColor else TertiaryColor.copy(alpha = 0.6f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = group,
                                    fontSize = 16.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) SecondaryColor else TertiaryColor
                                )
                            }

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = SecondaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (group != muscleGroups.last().first) {
                        Spacer(modifier = Modifier.height(8.dp))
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