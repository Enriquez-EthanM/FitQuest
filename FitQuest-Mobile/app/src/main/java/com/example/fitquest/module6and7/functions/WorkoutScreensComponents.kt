package com.example.fitquest.module6and7.functions

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor

//Functions for Edit Workout?>
@Composable
fun ExerciseTable(exerciseList: List<Exercise>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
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
    Column(modifier = Modifier.fillMaxWidth()) {
        //header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.List,
                    contentDescription = null,
                    tint = TertiaryColor.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Exercise List",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TertiaryColor.copy(alpha = 0.6f)
                )
            }

            if (exerciseList.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SecondaryColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "${exerciseList.size} exercise${if (exerciseList.size != 1) "s" else ""}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (exerciseList.isEmpty()) {
            EmptyExerciseState()
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                exerciseList.forEachIndexed { index, exercise ->
                    EditableExerciseCard(
                        exercise = exercise,
                        index = index,
                        onExerciseUpdate = { updatedExercise ->
                            exerciseList[index] = updatedExercise
                            onExerciseChange(exerciseList.toList())
                        },
                        onDelete = {
                            exerciseList.removeAt(index)
                            onExerciseChange(exerciseList.toList())
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EditableExerciseCard(
    exercise: Exercise,
    index: Int,
    onExerciseUpdate: (Exercise) -> Unit,
    onDelete: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMuscleGroupDialog by remember { mutableStateOf(false) }
    var setsInput by remember { mutableStateOf(exercise.sets.toString()) }
    var repsInput by remember { mutableStateOf(exercise.reps.toString()) }
    var weightInput by remember { mutableStateOf(exercise.weight.toString()) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column {
            //collapse view
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                //badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(SecondaryColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryColor
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                //info
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TertiaryColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MuscleGroupChip(muscleGroup = exercise.muscleGroup)
                        StatChip(text = "${exercise.sets}×${exercise.reps}")
                        StatChip(text = "${exercise.weight}kg")
                    }
                }

                //delete/xpand btn
                Row {
                    IconButton(
                        onClick = { isExpanded = !isExpanded },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded)
                                Icons.Rounded.KeyboardArrowUp
                            else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = TertiaryColor.copy(alpha = 0.5f)
                        )
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            //xpanded edit vieq
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TertiaryColor.copy(alpha = 0.03f))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Edit Exercise",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TertiaryColor.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    //exercise name
                    CustomOutlinedTextField(
                        value = exercise.name,
                        onValueChange = { onExerciseUpdate(exercise.copy(name = it)) },
                        label = "Exercise Name",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Muscle group (clickable to edit)
                    Text(
                        text = "Muscle Group",
                        fontSize = 12.sp,
                        color = TertiaryColor.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    MuscleGroupChip(
                        muscleGroup = exercise.muscleGroup,
                        onClick = { showMuscleGroupDialog = true },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Stats row
                    Text(
                        text = "Exercise Details",
                        fontSize = 12.sp,
                        color = TertiaryColor.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EditableStatField(
                            value = setsInput,
                            onValueChange = { input ->
                                setsInput = input       // ALLOW EMPTY
                                val num = input.toIntOrNull()
                                if (num != null) {
                                    onExerciseUpdate(exercise.copy(sets = num))
                                }
                            },
                            label = "Sets",
                            icon = Icons.Outlined.Repeat,
                            modifier = Modifier.weight(1f)
                        )
                        EditableStatField(
                            value = repsInput,
                            onValueChange = { input ->
                                repsInput = input       // ALLOW EMPTY
                                val num = input.toIntOrNull()
                                if (num != null) {
                                    onExerciseUpdate(exercise.copy(reps = num))
                                }
                            },
                            label = "Reps",
                            icon = Icons.Outlined.FitnessCenter,
                            modifier = Modifier.weight(1f)
                        )
                        EditableStatField(
                            value = weightInput,
                            onValueChange = { input ->
                                weightInput = input       // ALLOW EMPTY
                                val num = input.toIntOrNull()
                                if (num != null) {
                                    onExerciseUpdate(exercise.copy(weight = num))
                                }
                            },
                            label = "Weight",
                            icon = Icons.Outlined.Scale,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = CardBackground,
            title = {
                Text(
                    text = "Delete Exercise?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "\"${exercise.name}\" will be removed from this workout.",
                    color = TertiaryColor.copy(alpha = 0.8f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = TertiaryColor)
                }
            }
        )
    }

    // Muscle group dialog
    if (showMuscleGroupDialog) {
        EditMuscleGroupDialog(
            selectedGroup = exercise.muscleGroup,
            onGroupSelected = { newGroup ->
                onExerciseUpdate(exercise.copy(muscleGroup = newGroup))
                showMuscleGroupDialog = false
            },
            onDismiss = { showMuscleGroupDialog = false }
        )
    }
}

@Composable
private fun MuscleGroupChip(
    muscleGroup: String,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick ?: {},
        enabled = onClick != null,
        shape = RoundedCornerShape(6.dp),
        color = SecondaryColor.copy(alpha = 0.15f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = muscleGroup,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SecondaryColor
            )
            if (onClick != null) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit muscle group",
                    tint = SecondaryColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun StatChip(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = TertiaryColor.copy(alpha = 0.08f)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            color = TertiaryColor.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EditableStatField(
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
private fun EmptyExerciseState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(TertiaryColor.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(TertiaryColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.FitnessCenter,
                    contentDescription = null,
                    tint = TertiaryColor.copy(alpha = 0.4f),
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No exercises yet",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TertiaryColor.copy(alpha = 0.6f)
            )
            Text(
                text = "Add exercises using the form above",
                fontSize = 13.sp,
                color = TertiaryColor.copy(alpha = 0.4f)
            )
        }
    }
}

//
@Composable
private fun EditMuscleGroupDialog(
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
            colors = CardDefaults.cardColors(containerColor = CardBackground),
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



